package com.bomin.todo.recommend.service;

import com.bomin.todo.recommend.dto.RecommendDto.PlanItem;
import com.bomin.todo.recommend.dto.RecommendDto.PlanResponse;
import com.bomin.todo.recommend.dto.RecommendDto.SearchRequest;
import com.bomin.todo.recommend.dto.RecommendDto.TreatyInput;
import com.bomin.todo.recommend.mapper.RecommendMapper;
import com.bomin.todo.recommend.model.RecommendPlan;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RecommendService {
    private final RecommendMapper mapper;

    public RecommendService(RecommendMapper mapper) {
        this.mapper = mapper;
    }

    public PlanResponse getPlan(SearchRequest request) {
        validateRequest(request);
        int age = getRequestAge(request);
        String productType = getProductType(age);
        String gender = upper(request.getGender());
        String payType = upper(request.getPayType());
        String focusType = upper(request.getFocusType());

        List<RecommendPlan> rows = mapper.listMatch(productType, gender, age, payType, focusType);
        if (rows.isEmpty() && !"A".equals(gender)) {
            rows = mapper.listMatch(productType, "A", age, payType, focusType);
        }
        return buildResponse(productType, rows);
    }

    public String getProductType(int age) {
        if (age >= 15 && age <= 40) {
            return "106";
        }
        if (age >= 41 && age <= 80) {
            return "109";
        }
        throw new IllegalArgumentException("가입 가능한 나이는 15세~80세입니다.");
    }

    private PlanResponse buildResponse(String productType, List<RecommendPlan> rows) {
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("조건에 맞는 추천 데이터가 없습니다.");
        }
        Set<String> cases = new LinkedHashSet<String>();
        for (RecommendPlan row : rows) {
            cases.add(getCaseKey(row));
        }
        if (cases.size() != 1) {
            throw new IllegalStateException("추천 데이터가 " + cases.size() + "개 케이스에 중복 매칭됩니다.");
        }

        Map<Integer, PlanItem> planMap = new LinkedHashMap<Integer, PlanItem>();
        for (RecommendPlan row : rows) {
            PlanItem plan = planMap.get(row.getPlanNo());
            if (plan == null) {
                plan = new PlanItem();
                plan.setPlanNo(row.getPlanNo());
                plan.setPlanName(row.getPlanName());
                planMap.put(row.getPlanNo(), plan);
            }
            TreatyInput treaty = new TreatyInput();
            treaty.setTreatyCode(row.getTreatyCode());
            treaty.setJoinAmount(row.getJoinAmount());
            plan.getTreatyList().add(treaty);
        }
        if (!planMap.containsKey(1) || !planMap.containsKey(2)) {
            throw new IllegalStateException("추천 케이스에 설계 1과 2가 모두 필요합니다.");
        }
        if (planMap.get(1).getTreatyList().isEmpty() || planMap.get(2).getTreatyList().isEmpty()) {
            throw new IllegalStateException("추천 설계에는 특약이 한 건 이상 필요합니다.");
        }

        RecommendPlan first = rows.get(0);
        PlanResponse response = new PlanResponse();
        response.setVersionNo(first.getVersionNo());
        response.setProductType(productType);
        response.setGender(first.getGender());
        response.setAgeFrom(first.getAgeFrom());
        response.setAgeTo(first.getAgeTo());
        response.setPayType(first.getPayType());
        response.setFocusType(first.getFocusType());
        response.setPlanList(new ArrayList<PlanItem>(planMap.values()));
        return response;
    }

    private int getRequestAge(SearchRequest request) {
        String birth = request.getBirth();
        if (birth != null && !birth.isBlank()) {
            return getInsuranceAge(birth, LocalDate.now());
        }
        return request.getAge();
    }

    private int getInsuranceAge(String birthText, LocalDate today) {
        try {
            LocalDate birth = LocalDate.parse(birthText, DateTimeFormatter.BASIC_ISO_DATE);
            int year = today.getYear();
            int month = today.getMonthValue();
            boolean monthEnd = today.getDayOfMonth() == today.lengthOfMonth();
            if (today.getDayOfMonth() < birth.getDayOfMonth() && !monthEnd) {
                month -= 1;
            }
            if (month <= 0) {
                month += 12;
                year -= 1;
            }
            int monthDiff = month - birth.getMonthValue();
            if (monthDiff < 0) {
                year -= 1;
                monthDiff += 12;
            }
            int age = year - birth.getYear();
            if (monthDiff > 5) {
                age += 1;
            }
            return age;
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("생년월일은 yyyyMMdd 형식이어야 합니다.");
        }
    }

    private void validateRequest(SearchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("고객 입력값이 필요합니다.");
        }
        String gender = upper(request.getGender());
        if (!"M".equals(gender) && !"F".equals(gender)) {
            throw new IllegalArgumentException("고객 성별은 M 또는 F여야 합니다.");
        }
        String payType = upper(request.getPayType());
        if (!"LOW".equals(payType) && !"MID".equals(payType) && !"HIGH".equals(payType)) {
            throw new IllegalArgumentException("보험료 구간을 확인해주세요.");
        }
        String focusType = upper(request.getFocusType());
        if (!"CANCER".equals(focusType) && !"BRAIN_HEART".equals(focusType)
                && !"CARE".equals(focusType) && !"BALANCED".equals(focusType)) {
            throw new IllegalArgumentException("집중 보장 값을 확인해주세요.");
        }
        if (request.getAge() == null && (request.getBirth() == null || request.getBirth().isBlank())) {
            throw new IllegalArgumentException("생년월일이 필요합니다.");
        }
    }

    private String getCaseKey(RecommendPlan row) {
        return row.getVersionNo() + "|" + row.getProductType() + "|" + row.getGender() + "|"
                + row.getAgeFrom() + "|" + row.getAgeTo() + "|" + row.getPayType() + "|" + row.getFocusType();
    }

    private String upper(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }
}
