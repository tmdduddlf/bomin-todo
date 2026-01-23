package com.bomin.todo.auth;

public enum SocialProvider {
    KAKAO,
    NAVER;

    public static SocialProvider from(String value) {
        return SocialProvider.valueOf(value.toUpperCase());
    }
}
