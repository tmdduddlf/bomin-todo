package com.bomin.todo.premiumccsf;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
    void calculatesTemplateSingleAndCompoundFlow() throws Exception {
        MvcResult templateResult = mockMvc.perform(post("/api/premium-ccsf/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "planType", "template",
                                "selectedPackageTab", "cc"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amountOptions[0]").value(0))
                .andExpect(jsonPath("$.amountOptions[4]").value(2000))
                .andExpect(jsonPath("$.planTabList.length()").value(1))
                .andExpect(jsonPath("$.planTabList[0].planType").value("template"))
                .andExpect(jsonPath("$.planTabList[0].inputObj.selectedPackageTab").value("cc"))
                .andExpect(jsonPath("$.planTabList[0].inputObj.selectedCcIndex").isEmpty())
                .andExpect(jsonPath("$.planTabList[0].treatyList[0].joinAmount").value(1500))
                .andReturn();

        MvcResult singleResult = mockMvc.perform(post("/api/premium-ccsf/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "planType", "single",
                                "selectedPackageTab", "sf",
                                "selectedCcIndex", 1,
                                "treatyRequestList", List.of(
                                        treaty("treatyCd1", 5_000_000L),
                                        treaty("treatyCd2", 10_000_000L),
                                        treaty("treatyCd3", 15_000_000L),
                                        treaty("treatyCd4", 20_000_000L),
                                        treaty("treatyCd5", 15_000_000L)
                                )
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planTabList.length()").value(1))
                .andExpect(jsonPath("$.planTabList[0].planType").value("single"))
                .andExpect(jsonPath("$.planTabList[0].inputObj.selectedPackageTab").value("sf"))
                .andExpect(jsonPath("$.planTabList[0].inputObj.selectedCcIndex").value(1))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd1").value(500))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd2").value(1000))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd3").value(1500))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd4").value(2000))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd5").value(1500))
                .andExpect(jsonPath("$.savedTimestamp").isNumber())
                .andReturn();

        JsonNode singleNode = objectMapper.readTree(singleResult.getResponse().getContentAsString());
        long savedTimestamp = singleNode.path("savedTimestamp").asLong();
        int singleMonthlyPremium = singleNode.path("planTabList").path(0).path("premiumSummary").path("monthlyPremium").asInt();

        MvcResult compoundResult = mockMvc.perform(post("/api/premium-ccsf/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "planType", "compound",
                                "timestamp", savedTimestamp
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planTabList.length()").value(1))
                .andExpect(jsonPath("$.planTabList[0].planType").value("compound"))
                .andExpect(jsonPath("$.planTabList[0].inputObj.selectedPackageTab").value("sf"))
                .andExpect(jsonPath("$.planTabList[0].inputObj.selectedCcIndex").value(1))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd1").value(500))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd4").value(2000))
                .andExpect(jsonPath("$.planTabList[0].inputObj.treatyCd5").value(1500))
                .andReturn();

        JsonNode compoundNode = objectMapper.readTree(compoundResult.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertEquals(singleMonthlyPremium,
                compoundNode.path("planTabList").path(0).path("premiumSummary").path("monthlyPremium").asInt());
    }

    private Map<String, Object> treaty(String id, Long joinAmount) {
        return Map.of(
                "id", id,
                "joinAmount", joinAmount
        );
    }
}
