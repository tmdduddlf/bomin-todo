## Segment 1 (L27-L37)

```
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false);
        // [PATCH:insurance-premium-period-sheet] allow patchbook UI to call patchbook API
        registry.addMapping("/__patchbook/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET")
                .allowedHeaders("*")
                .allowCredentials(false);
    }
}
```

설명: 핵심 흐름을 구성하는 로직입니다.
