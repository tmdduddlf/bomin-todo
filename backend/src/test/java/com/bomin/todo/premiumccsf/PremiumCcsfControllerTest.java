package com.bomin.todo.premiumccsf;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:premiumCcsfTest;MODE=Oracle;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
class PremiumCcsfControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void bootsSelectsAndRestoresCcsfBoard() throws Exception {
        Map<String, Object> bootRequest = Map.of(
                "ccPresetList", List.of(
                        ccPreset("cc-0", "암 든든형", Map.of("treatyCd1", 1000, "treatyCd2", 500, "treatyCd4", 1000)),
                        ccPreset("cc-1", "표준 균형형", Map.of("treatyCd1", 1500, "treatyCd2", 1000, "treatyCd4", 1500)),
                        ccPreset("cc-2", "집중 보장형", Map.of("treatyCd1", 2000, "treatyCd2", 1500, "treatyCd4", 2000))
                )
        );

        MvcResult bootResult = mockMvc.perform(post("/api/premium-ccsf/boot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bootRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeTab").value("cc"))
                .andExpect(jsonPath("$.selectedCcIndex").value(0))
                .andExpect(jsonPath("$.amountOptions[0]").value(0))
                .andExpect(jsonPath("$.amountOptions[4]").value(2000))
                .andExpect(jsonPath("$.ccPlanTabList.length()").value(3))
                .andExpect(jsonPath("$.ccPlanTabList[0].planType").value("cc"))
                .andExpect(jsonPath("$.ccPlanTabList[0].treatyList").isArray())
                .andExpect(jsonPath("$.sfPlan.planType").value("sf"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) bootResult.getRequest().getSession(false);

        JsonNode bootNode = objectMapper.readTree(bootResult.getResponse().getContentAsString());
        JsonNode ccPlan = bootNode.path("ccPlanTabList").get(1);
        int originalCcPremium = ccPlan.path("premiumSummary").path("monthlyPremium").asInt();

        mockMvc.perform(post("/api/premium-ccsf/cc/select")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedCcIndex", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.selectedCcIndex").value(1));

        MvcResult sfResult = mockMvc.perform(post("/api/premium-ccsf/sf/recalculate")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "sourceCcIndex", 1,
                                "inputObj", Map.of("treatyCd1", 500, "treatyCd2", 0, "treatyCd4", 2000),
                                "ccPresetList", bootRequest.get("ccPresetList")
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeTab").value("sf"))
                .andExpect(jsonPath("$.selectedCcIndex").value(1))
                .andExpect(jsonPath("$.sfPlan.planType").value("sf"))
                .andExpect(jsonPath("$.sfPlan.inputObj.treatyCd4").value(2000))
                .andExpect(jsonPath("$.savedTimestamp").isNumber())
                .andReturn();

        JsonNode sfNode = objectMapper.readTree(sfResult.getResponse().getContentAsString());
        long savedTimestamp = sfNode.path("savedTimestamp").asLong();

        mockMvc.perform(post("/api/premium-ccsf/boot")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "timestamp", savedTimestamp,
                                "ccPresetList", bootRequest.get("ccPresetList")
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeTab").value("sf"))
                .andExpect(jsonPath("$.selectedCcIndex").value(1))
                .andExpect(jsonPath("$.sfPlan.inputObj.treatyCd4").value(2000))
                .andExpect(jsonPath("$.ccPlanTabList[1].premiumSummary.monthlyPremium").value(originalCcPremium));

        mockMvc.perform(post("/api/premium-ccsf/boot")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bootRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeTab").value("cc"))
                .andExpect(jsonPath("$.selectedCcIndex").value(0))
                .andExpect(jsonPath("$.ccPlanTabList[0].inputObj.treatyCd1").value(1000))
                .andExpect(jsonPath("$.ccPlanTabList[0].inputObj.treatyCd2").value(500))
                .andExpect(jsonPath("$.sfPlan.planType").value("sf"));
    }

    private Map<String, Object> ccPreset(String ccCode, String ccName, Map<String, Object> inputObj) {
        return Map.of(
                "ccCode", ccCode,
                "ccName", ccName,
                "badge", "추천",
                "inputObj", inputObj
        );
    }
}
