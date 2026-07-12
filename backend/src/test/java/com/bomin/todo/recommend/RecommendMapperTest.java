package com.bomin.todo.recommend;

import com.bomin.todo.recommend.mapper.RecommendMapper;
import com.bomin.todo.recommend.model.RecommendPlan;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:recommendMapperTest;MODE=Oracle;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always"
})
class RecommendMapperTest {
    @Autowired
    private RecommendMapper mapper;

    @Test
    void insertAndFindTwoPlansWithOracleModeSequence() {
        insert(1, 1, "MAIN", 10000000L);
        insert(1, 2, "CANCER", 20000000L);
        insert(2, 1, "MAIN", 10000000L);
        insert(2, 2, "CANCER", 40000000L);

        List<RecommendPlan> rows = mapper.listMatch("109", "M", 41, "MID", "CANCER");

        assertEquals(4, rows.size());
        assertEquals(1, rows.get(0).getPlanNo());
        assertEquals(2, rows.get(2).getPlanNo());
    }

    private void insert(int planNo, int sortNo, String treatyCode, long joinAmount) {
        RecommendPlan row = new RecommendPlan();
        row.setVersionNo("TEST_V1");
        row.setUseYn("Y");
        row.setProductType("109");
        row.setGender("M");
        row.setAgeFrom(41);
        row.setAgeTo(45);
        row.setPayType("MID");
        row.setFocusType("CANCER");
        row.setPlanNo(planNo);
        row.setPlanName(planNo == 1 ? "기본형" : "강화형");
        row.setSortNo(sortNo);
        row.setTreatyCode(treatyCode);
        row.setTreatyName(treatyCode);
        row.setJoinAmount(joinAmount);
        mapper.insert(row);
        assertNotNull(row.getPlanRowId());
    }
}
