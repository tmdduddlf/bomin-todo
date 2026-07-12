package com.bomin.todo.recommend;

import com.bomin.todo.recommend.mapper.RecommendMapper;
import com.bomin.todo.recommend.model.RecommendPlan;
import com.bomin.todo.recommend.service.RecommendAdminService;
import com.bomin.todo.recommend.service.RecommendExcelService;
import com.bomin.todo.recommend.service.RecommendValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecommendAdminServiceTest {
    @Test
    void deleteRemovesRowWhenAnotherTreatyRemains() {
        RecommendMapper mapper = mock(RecommendMapper.class);
        RecommendAdminService service = createService(mapper);
        RecommendPlan plan = createPlan();
        when(mapper.findById(10L)).thenReturn(plan);
        when(mapper.countPlanRow(plan)).thenReturn(2);

        service.deletePlan(10L);

        verify(mapper).delete(10L);
    }

    @Test
    void deleteStopsWhenLastTreatyWouldBeRemoved() {
        RecommendMapper mapper = mock(RecommendMapper.class);
        RecommendAdminService service = createService(mapper);
        RecommendPlan plan = createPlan();
        when(mapper.findById(10L)).thenReturn(plan);
        when(mapper.countPlanRow(plan)).thenReturn(1);

        assertThrows(IllegalStateException.class, () -> service.deletePlan(10L));

        verify(mapper, never()).delete(10L);
    }

    private RecommendAdminService createService(RecommendMapper mapper) {
        RecommendValidator validator = new RecommendValidator();
        RecommendExcelService excelService = new RecommendExcelService();
        return new RecommendAdminService(mapper, validator, excelService);
    }

    private RecommendPlan createPlan() {
        RecommendPlan plan = new RecommendPlan();
        plan.setPlanRowId(10L);
        plan.setVersionNo("TEST_V1");
        plan.setProductType("109");
        plan.setGender("M");
        plan.setAgeFrom(41);
        plan.setAgeTo(45);
        plan.setPayType("MID");
        plan.setFocusType("CANCER");
        plan.setPlanNo(1);
        return plan;
    }
}
