package com.bomin.todo.premiumccsf.service;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum TreatyEnum {
    T0(0, "BASE"),
    T1(1, "BASE"),
    T2(2, "BRAIN_HEART"),
    T3(3, "BRAIN_HEART"),
    T10(10, "CANCER_PACK"),
    T11(11, "CANCER_PACK"),
    T20(20, "CARE_PACK"),
    T30(30, "GROUP_30"),
    T31(31, "GROUP_30"),
    T32(32, "GROUP_30"),
    T40(40, "AMOUNT_DEP"),
    T41(41, "AMOUNT_DEP"),
    T42(42, "AMOUNT_DEP");

    private static final Map<Integer, TreatyEnum> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(TreatyEnum::getId, Function.identity()));

    private final int id;
    private final String planSimpleName;

    TreatyEnum(int id, String planSimpleName) {
        this.id = id;
        this.planSimpleName = planSimpleName;
    }

    public int getId() {
        return id;
    }

    public String getPlanSimpleName() {
        return planSimpleName;
    }

    public static TreatyEnum getById(int id) {
        return BY_ID.get(id);
    }
}
