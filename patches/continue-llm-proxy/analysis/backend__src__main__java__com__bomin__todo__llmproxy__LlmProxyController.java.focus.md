## Segment 1 (L28-L38)

```
            @RequestBody ChatCompletionRequest request,
            HttpServletRequest httpRequest
    ) {
        if (!isAuthorized(httpRequest)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        StreamingResponseBody body = outputStream -> service.streamOpenAi(request, outputStream);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .body(body);
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 2 (L43-L66)

```
            @RequestBody ContinueChatRequest request,
            HttpServletRequest httpRequest
    ) {
        if (!isAuthorized(httpRequest)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        StreamingResponseBody body = outputStream -> service.streamContinue(request, outputStream);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .body(body);
    }

    private boolean isAuthorized(HttpServletRequest request) {
        if (!properties.getAuth().isEnabled()) {
            return true;
        }
        String expected = properties.getAuth().getApiKey();
        if (expected == null || expected.isBlank()) {
            return false;
        }
        String actual = request.getHeader("X-API-KEY");
        return expected.equals(actual);
    }
```

설명: 핵심 흐름을 구성하는 로직입니다.
