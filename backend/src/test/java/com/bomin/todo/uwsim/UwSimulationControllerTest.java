package com.bomin.todo.uwsim;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:uwSimulationControllerTest;MODE=Oracle;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
class UwSimulationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void runTransferLowersThenRemovesLimitExceededTreaties() throws Exception {
        mockMvc.perform(post("/api/uw-sim/run-transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "scenarioId", "TRANSFER_SCENARIO_001",
                                "processName", "타상품 전환",
                                "uwInput", Map.of(
                                        "contractId", "T-PROD-001",
                                        "age", 38,
                                        "coverageAmount", 240000,
                                        "treatyCodes", List.of("TREATY_BASE", "TREATY_B", "TREATY_CANCER"),
                                        "treatyDesigns", List.of(
                                                treatyDesign("TREATY_BASE", 10_000_000, 10_000_000),
                                                treatyDesign("TREATY_B", 50_000_000, 10_000_000),
                                                treatyDesign("TREATY_CANCER", 50_000_000, 10_000_000)
                                        )
                                ),
                                "uwData", Map.of(
                                        "riskGrade", "MEDIUM",
                                        "diseaseHistoryCode", "TRANSFER",
                                        "underwritingStage", "REVIEW"
                                )
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finalCode").value("UW_APPROVED"))
                .andExpect(jsonPath("$.reducedTreatyCodes[0]").value("TREATY_B"))
                .andExpect(jsonPath("$.reducedTreatyCodes[1]").value("TREATY_CANCER"))
                .andExpect(jsonPath("$.removedTreatyCodes[0]").value("TREATY_CANCER"))
                .andExpect(jsonPath("$.iterationCount").value(3))
                .andExpect(jsonPath("$.iterations[0].actionApplied").value("NONE@INITIAL"))
                .andExpect(jsonPath("$.iterations[1].actionApplied").value("LOWER:TREATY_B,LOWER:TREATY_CANCER@REINVOKE"))
                .andExpect(jsonPath("$.iterations[2].actionApplied").value("REMOVE:TREATY_CANCER@REINVOKE"))
                .andExpect(jsonPath("$.transferredInput.treatyCodes[0]").value("TREATY_B"))
                .andExpect(jsonPath("$.transferredInput.treatyCodes[1]").value("TREATY_BASE"))
                .andExpect(jsonPath("$.transferredInput.treatyDesigns[?(@.treatyCode=='TREATY_CANCER')].joinAmount").value(0));
    }

    private Map<String, Object> treatyDesign(String treatyCode, int joinAmount, int minJoinAmount) {
        return Map.of(
                "treatyCode", treatyCode,
                "joinAmount", joinAmount,
                "minJoinAmount", minJoinAmount
        );
    }
}
