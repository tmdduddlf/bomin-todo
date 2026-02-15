package com.bomin.todo.premiumcalc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:premiumCalcControllerTest;MODE=Oracle;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
class PremiumCalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void 초기계산시_추천설계_3개를_반환한다() throws Exception {
        String designKey = "test-key-" + System.nanoTime();
        String body = "{\"designInputKey\":\"" + designKey + "\",\"selectedRecommendationIndex\":0}";

        MvcResult result = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(root.path("selectedRecommendationIndex").asInt()).isEqualTo(0);
        assertThat(root.path("recommendationResults").isArray()).isTrue();
        assertThat(root.path("recommendationResults").size()).isEqualTo(3);
    }

    @Test
    void 선택된_추천설계만_재계산되어_세션에_교체된다() throws Exception {
        String designKey = "test-key-" + System.nanoTime();
        MockHttpSession session = new MockHttpSession();

        String firstBody = "{\"designInputKey\":\"" + designKey + "\",\"selectedRecommendationIndex\":0}";
        MvcResult first = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(firstBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode firstJson = objectMapper.readTree(first.getResponse().getContentAsString());
        int beforePack0Premium = firstJson.path("recommendationResults").get(0).path("monthlyPremium").asInt();
        int beforePack1Premium = firstJson.path("recommendationResults").get(1).path("monthlyPremium").asInt();

        String secondBody = "{"
                + "\"designInputKey\":\"" + designKey + "\","
                + "\"selectedRecommendationIndex\":1,"
                + "\"treatyJoinAmounts\":["
                + "{\"cd\":\"cd1\",\"joinAmount\":0},"
                + "{\"cd\":\"cd2\",\"joinAmount\":0},"
                + "{\"cd\":\"cd3\",\"joinAmount\":0},"
                + "{\"cd\":\"cd4\",\"joinAmount\":0},"
                + "{\"cd\":\"cd5\",\"joinAmount\":0},"
                + "{\"cd\":\"cd6\",\"joinAmount\":0}"
                + "]"
                + "}";

        MvcResult second = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(secondBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode secondJson = objectMapper.readTree(second.getResponse().getContentAsString());
        int afterPack0Premium = secondJson.path("recommendationResults").get(0).path("monthlyPremium").asInt();
        int afterPack1Premium = secondJson.path("recommendationResults").get(1).path("monthlyPremium").asInt();
        JsonNode pack1Input = secondJson.path("recommendationResults").get(1).path("inputTreatyJoinAmounts");

        assertThat(secondJson.path("selectedRecommendationIndex").asInt()).isEqualTo(1);
        assertThat(afterPack0Premium).isEqualTo(beforePack0Premium);
        assertThat(afterPack1Premium).isNotEqualTo(beforePack1Premium);
        assertThat(pack1Input.isArray()).isTrue();
        assertThat(pack1Input.size()).isEqualTo(6);
        assertThat(pack1Input.get(0).path("cd").asText()).isEqualTo("cd1");
        assertThat(pack1Input.get(0).path("joinAmount").asInt()).isEqualTo(0);
    }

    @Test
    void 타임스탬프로_입력조회시_해당추천설계를_복원해_계산한다() throws Exception {
        String designKey = "test-key-" + System.nanoTime();
        MockHttpSession session = new MockHttpSession();

        String seedBody = "{"
                + "\"designInputKey\":\"" + designKey + "\","
                + "\"selectedRecommendationIndex\":2,"
                + "\"treatyJoinAmounts\":["
                + "{\"cd\":\"cd1\",\"joinAmount\":1500},"
                + "{\"cd\":\"cd2\",\"joinAmount\":1500},"
                + "{\"cd\":\"cd3\",\"joinAmount\":3000},"
                + "{\"cd\":\"cd4\",\"joinAmount\":5000},"
                + "{\"cd\":\"cd5\",\"joinAmount\":5000},"
                + "{\"cd\":\"cd6\",\"joinAmount\":7000}"
                + "]"
                + "}";

        MvcResult seed = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(seedBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode seedJson = objectMapper.readTree(seed.getResponse().getContentAsString());
        long timestamp = seedJson.path("recommendationResults").get(2).path("inputTimestamp").asLong();

        MvcResult restored = mockMvc.perform(get("/api/premium-calculator/calculate/by-input")
                        .param("timestamp", Long.toString(timestamp)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode restoredJson = objectMapper.readTree(restored.getResponse().getContentAsString());
        assertThat(restoredJson.path("selectedRecommendationIndex").asInt()).isEqualTo(2);
        assertThat(restoredJson.path("recommendationResults").size()).isEqualTo(3);
    }

    @Test
    void 빈입력_초기계산요청은_항상_기본3팩으로_재계산한다() throws Exception {
        String designKey = "test-key-" + System.nanoTime();
        MockHttpSession session = new MockHttpSession();

        String changedBody = "{"
                + "\"designInputKey\":\"" + designKey + "\","
                + "\"selectedRecommendationIndex\":1,"
                + "\"treatyJoinAmounts\":["
                + "{\"cd\":\"cd1\",\"joinAmount\":0},"
                + "{\"cd\":\"cd2\",\"joinAmount\":0},"
                + "{\"cd\":\"cd3\",\"joinAmount\":0},"
                + "{\"cd\":\"cd4\",\"joinAmount\":0},"
                + "{\"cd\":\"cd5\",\"joinAmount\":0},"
                + "{\"cd\":\"cd6\",\"joinAmount\":0}"
                + "]"
                + "}";

        mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(changedBody))
                .andExpect(status().isOk());

        String resetBody = "{"
                + "\"designInputKey\":\"" + designKey + "\","
                + "\"selectedRecommendationIndex\":2"
                + "}";

        MvcResult resetResult = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(resetBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode resetJson = objectMapper.readTree(resetResult.getResponse().getContentAsString());
        JsonNode standardPack = resetJson.path("recommendationResults").get(1);

        assertThat(resetJson.path("selectedRecommendationIndex").asInt()).isEqualTo(2);
        assertThat(standardPack.path("monthlyPremium").asInt()).isEqualTo(2160000);
        assertThat(standardPack.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(3000);
    }

    @Test
    void post_calculate_플래그와_timestamp로_공유설계를_복원한다() throws Exception {
        String designKey = "test-key-" + System.nanoTime();
        MockHttpSession session = new MockHttpSession();

        String seedBody = "{"
                + "\"designInputKey\":\"" + designKey + "\","
                + "\"selectedRecommendationIndex\":2,"
                + "\"treatyJoinAmounts\":["
                + "{\"cd\":\"cd1\",\"joinAmount\":1500},"
                + "{\"cd\":\"cd2\",\"joinAmount\":1500},"
                + "{\"cd\":\"cd3\",\"joinAmount\":3000}"
                + "]"
                + "}";

        MvcResult seed = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(seedBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode seedJson = objectMapper.readTree(seed.getResponse().getContentAsString());
        long timestamp = seedJson.path("recommendationResults").get(2).path("inputTimestamp").asLong();

        String restoreBody = "{"
                + "\"restoreByTimestamp\":true,"
                + "\"timestamp\":" + timestamp
                + "}";

        MvcResult restored = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(restoreBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode restoredJson = objectMapper.readTree(restored.getResponse().getContentAsString());
        JsonNode pack0 = restoredJson.path("recommendationResults").get(0);
        JsonNode pack1 = restoredJson.path("recommendationResults").get(1);
        JsonNode pack2 = restoredJson.path("recommendationResults").get(2);

        assertThat(restoredJson.path("selectedRecommendationIndex").asInt()).isEqualTo(2);
        assertThat(pack0.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(1000);
        assertThat(pack1.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(3000);
        assertThat(pack2.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(1500);
    }

    @Test
    void TEMPLATE_모드는_요청입력이_있어도_기본3팩으로_계산한다() throws Exception {
        String designKey = "test-key-" + System.nanoTime();
        MockHttpSession session = new MockHttpSession();

        String body = "{"
                + "\"calculationMode\":\"TEMPLATE\","
                + "\"designInputKey\":\"" + designKey + "\","
                + "\"selectedRecommendationIndex\":1,"
                + "\"treatyJoinAmounts\":["
                + "{\"cd\":\"cd1\",\"joinAmount\":0},"
                + "{\"cd\":\"cd2\",\"joinAmount\":0},"
                + "{\"cd\":\"cd3\",\"joinAmount\":0},"
                + "{\"cd\":\"cd4\",\"joinAmount\":0},"
                + "{\"cd\":\"cd5\",\"joinAmount\":0},"
                + "{\"cd\":\"cd6\",\"joinAmount\":0}"
                + "]"
                + "}";

        MvcResult result = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        JsonNode pack1 = json.path("recommendationResults").get(1);

        assertThat(json.path("selectedRecommendationIndex").asInt()).isEqualTo(1);
        assertThat(pack1.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(3000);
    }

    @Test
    void COMPOUND_모드는_timestamp_입력과_기본2팩으로_계산한다() throws Exception {
        String designKey = "test-key-" + System.nanoTime();
        MockHttpSession session = new MockHttpSession();

        String seedBody = "{"
                + "\"designInputKey\":\"" + designKey + "\","
                + "\"selectedRecommendationIndex\":2,"
                + "\"treatyJoinAmounts\":["
                + "{\"cd\":\"cd1\",\"joinAmount\":1500},"
                + "{\"cd\":\"cd2\",\"joinAmount\":1500},"
                + "{\"cd\":\"cd3\",\"joinAmount\":3000}"
                + "]"
                + "}";

        MvcResult seed = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(seedBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode seedJson = objectMapper.readTree(seed.getResponse().getContentAsString());
        long timestamp = seedJson.path("recommendationResults").get(2).path("inputTimestamp").asLong();

        String compoundBody = "{"
                + "\"calculationMode\":\"COMPOUND\","
                + "\"timestamp\":" + timestamp
                + "}";

        MvcResult restored = mockMvc.perform(post("/api/premium-calculator/calculate")
                        .session(session)
                        .contentType("application/json")
                        .content(compoundBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode restoredJson = objectMapper.readTree(restored.getResponse().getContentAsString());
        JsonNode pack0 = restoredJson.path("recommendationResults").get(0);
        JsonNode pack1 = restoredJson.path("recommendationResults").get(1);
        JsonNode pack2 = restoredJson.path("recommendationResults").get(2);

        assertThat(restoredJson.path("selectedRecommendationIndex").asInt()).isEqualTo(2);
        assertThat(pack0.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(1000);
        assertThat(pack1.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(3000);
        assertThat(pack2.path("inputTreatyJoinAmounts").get(0).path("joinAmount").asInt()).isEqualTo(1500);
    }
}
