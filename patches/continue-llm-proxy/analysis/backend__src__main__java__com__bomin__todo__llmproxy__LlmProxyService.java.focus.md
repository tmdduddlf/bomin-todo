## Segment 1 (L60-L69)

```
        }
        List<ChatMessage> messages = request.messages();
        if (messages == null) {
            messages = List.of(new ChatMessage("user", ""));
        }
        return new ChatCompletionRequest(model, messages, stream, request.temperature());
    }

    private ChatCompletionRequest normalizeContinueRequest(ContinueChatRequest request) {
        String prompt = request.prompt() == null ? "" : request.prompt();
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 2 (L71-L109)

```
        if (model == null || model.isBlank()) {
            model = properties.getUpstream().getModel();
        }
        List<ChatMessage> messages = List.of(new ChatMessage("user", prompt));
        Boolean stream = request.stream();
        if (stream == null) {
            stream = true;
        }
        return new ChatCompletionRequest(model, messages, stream, null);
    }

    private void streamUpstream(ChatCompletionRequest payload, OutputStream outputStream, boolean openAiMode) {
        if (properties.getMock().isEnabled()) {
            streamMock(outputStream, openAiMode);
            return;
        }

        String baseUrl = properties.getUpstream().getBaseUrl();
        if (baseUrl == null || baseUrl.isBlank()) {
            streamMockOrError(outputStream, "upstream baseUrl missing", openAiMode);
            return;
        }

        HttpRequest request = buildRequest(payload);
        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                streamMockOrError(outputStream, "upstream error", openAiMode);
                return;
            }
            relayStream(response.body(), outputStream);
        } catch (Exception ex) {
            streamMockOrError(outputStream, "upstream request failed", openAiMode);
        }
    }

    private HttpRequest buildRequest(ChatCompletionRequest payload) {
        String baseUrl = properties.getUpstream().getBaseUrl();
        String path = properties.getUpstream().getChatPath();
```

설명: Mock 모드에서 가짜 로그인 흐름을 만드는 구간입니다.

## Segment 3 (L118-L127)

```

        String apiKey = properties.getUpstream().getApiKey();
        if (apiKey != null && !apiKey.isBlank()) {
            builder.header("Authorization", "Bearer " + apiKey);
        }

        String json = "{}";
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception ignored) {
```

설명: 핵심 흐름을 구성하는 로직입니다.

## Segment 4 (L159-L215)

```
        }
    }

    private void streamMockOrError(OutputStream outputStream, String message, boolean openAiMode) {
        if (properties.getMock().isEnabled()) {
            streamMock(outputStream, openAiMode);
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            writeSse(writer, objectMapper.writeValueAsString(Map.of("error", message)));
            writeSse(writer, DONE_SIGNAL);
        } catch (Exception ignored) {
        }
    }

    private void streamMock(OutputStream outputStream, boolean openAiMode) {
        String sentence = "Mock streaming response from gpt-oss-120b";
        String[] parts = sentence.split(" ");
        List<String> tokens = new ArrayList<>();
        for (String part : parts) {
            tokens.add(part + " ");
        }

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            for (String token : tokens) {
                String payload = openAiMode
                        ? buildOpenAiDelta(token)
                        : token;
                writeSse(writer, payload);
                Thread.sleep(Math.max(60, properties.getMock().getTokenIntervalMs()));
            }
            writeSse(writer, DONE_SIGNAL);
        } catch (Exception ignored) {
        }
    }

    private String buildOpenAiDelta(String token) {
        try {
            return objectMapper.writeValueAsString(
                    Map.of(
                            "choices",
                            List.of(
                                    Map.of(
                                            "delta",
                                            Map.of("content", token)
                                    )
                            )
                    )
            );
        } catch (Exception ex) {
            return token;
        }
    }

    private void writeSse(BufferedWriter writer, String payload) throws Exception {
        writer.write("data: " + payload);
        writer.write("\n\n");
```

설명: Mock 모드에서 가짜 로그인 흐름을 만드는 구간입니다.
