package com.bomin.todo.recommend;

import com.bomin.todo.recommend.dto.RecommendDto.PlanResponse;
import com.bomin.todo.recommend.dto.RecommendDto.SearchRequest;
import com.bomin.todo.recommend.mapper.RecommendMapper;
import com.bomin.todo.recommend.model.RecommendPlan;
import com.bomin.todo.recommend.service.RecommendService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecommendServiceTest {
    @Test
    void productTypeUsesExactAgeBoundary() {
        RecommendMapper mapper = mock(RecommendMapper.class);
        RecommendService service = new RecommendService(mapper);

        assertEquals("106", service.getProductType(40));
        assertEquals("109", service.getProductType(41));
        assertThrows(IllegalArgumentException.class, () -> service.getProductType(14));
        assertThrows(IllegalArgumentException.class, () -> service.getProductType(81));
    }

    @Test
    void customerGenderRowsAreUsedWithoutMixingAllGenderRows() {
        RecommendMapper mapper = mock(RecommendMapper.class);
        RecommendService service = new RecommendService(mapper);
        SearchRequest request = createRequest();
        List<RecommendPlan> rows = createCase("M");

        when(mapper.listMatch("109", "M", 41, "MID", "CANCER")).thenReturn(rows);

        PlanResponse response = service.getPlan(request);

        assertEquals("109", response.getProductType());
        assertEquals(2, response.getPlanList().size());
        assertEquals(2, response.getPlanList().get(0).getTreatyList().size());
        verify(mapper, never()).listMatch("109", "A", 41, "MID", "CANCER");
    }

    @Test
    void allGenderRowsAreUsedOnlyWhenCustomerGenderHasNoRows() {
        RecommendMapper mapper = mock(RecommendMapper.class);
        RecommendService service = new RecommendService(mapper);
        SearchRequest request = createRequest();

        when(mapper.listMatch("109", "M", 41, "MID", "CANCER")).thenReturn(new ArrayList<RecommendPlan>());
        when(mapper.listMatch("109", "A", 41, "MID", "CANCER")).thenReturn(createCase("A"));

        PlanResponse response = service.getPlan(request);

        assertEquals(2, response.getPlanList().size());
        verify(mapper).listMatch("109", "A", 41, "MID", "CANCER");
    }

    @Test
    void birthAgeIsUsedBeforeClientAge() {
        RecommendMapper mapper = mock(RecommendMapper.class);
        RecommendService service = new RecommendService(mapper);
        SearchRequest request = createRequest();
        LocalDate birthDate = LocalDate.now().minusYears(40);
        String birth = birthDate.format(DateTimeFormatter.BASIC_ISO_DATE);
        request.setBirth(birth);
        request.setAge(41);
        List<RecommendPlan> rows = createCase("M", "106", 40, 40);

        when(mapper.listMatch("106", "M", 40, "MID", "CANCER")).thenReturn(rows);

        PlanResponse response = service.getPlan(request);

        assertEquals("106", response.getProductType());
        verify(mapper, never()).listMatch("109", "M", 41, "MID", "CANCER");
    }

    private SearchRequest createRequest() {
        SearchRequest request = new SearchRequest();
        request.setAge(41);
        request.setGender("M");
        request.setPayType("MID");
        request.setFocusType("CANCER");
        return request;
    }

    private List<RecommendPlan> createCase(String gender) {
        return createCase(gender, "109", 41, 45);
    }

    private List<RecommendPlan> createCase(String gender, String productType, int ageFrom, int ageTo) {
        List<RecommendPlan> rows = new ArrayList<RecommendPlan>();
        rows.add(createRow(gender, productType, ageFrom, ageTo, 1, 1, "MAIN", 10000000L));
        rows.add(createRow(gender, productType, ageFrom, ageTo, 1, 2, "CANCER", 20000000L));
        rows.add(createRow(gender, productType, ageFrom, ageTo, 2, 1, "MAIN", 10000000L));
        rows.add(createRow(gender, productType, ageFrom, ageTo, 2, 2, "CANCER", 40000000L));
        return rows;
    }

    private RecommendPlan createRow(String gender,
                                    String productType,
                                    int ageFrom,
                                    int ageTo,
                                    int planNo,
                                    int sortNo,
                                    String code,
                                    long amount) {
        RecommendPlan row = new RecommendPlan();
        row.setVersionNo("TEST_V1");
        row.setUseYn("Y");
        row.setProductType(productType);
        row.setGender(gender);
        row.setAgeFrom(ageFrom);
        row.setAgeTo(ageTo);
        row.setPayType("MID");
        row.setFocusType("CANCER");
        row.setPlanNo(planNo);
        row.setPlanName(planNo == 1 ? "기본형" : "강화형");
        row.setSortNo(sortNo);
        row.setTreatyCode(code);
        row.setTreatyName(code);
        row.setJoinAmount(amount);
        return row;
    }
}
