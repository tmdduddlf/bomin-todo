## Segment 1 (L43-L52)

```
    <div class="llm-status">
      <span class="status-pill" :class="statusClass">{{ statusLabel }}</span>
      <span class="llm-hint">
        Mock 모드 여부는 서버 설정에 따라 결정됩니다.
      </span>
    </div>

    <section class="llm-output">
      <header>
        <strong>응답 스트림</strong>
```

설명: Mock 모드에서 가짜 로그인 흐름을 만드는 구간입니다.

## Segment 2 (L118-L136)

```
      ? {
          model: "gpt-oss-120b",
          stream: true,
          messages: [{ role: "user", content: prompt.value.trim() }],
        }
      : {
          model: "gpt-oss-120b",
          stream: true,
          prompt: prompt.value.trim(),
        };

  try {
    const res = await fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        ...(apiKey.value ? { "X-API-KEY": apiKey.value } : {}),
      },
      body: JSON.stringify(payload),
```

설명: 외부 API 호출 또는 토큰 교환 처리 구간입니다.

## Segment 3 (L159-L168)

```
          isStreaming.value = false;
          return;
        }
        appendToken(data);
      }
    }
  } catch (err) {
    if ((err as Error).name !== "AbortError") {
      error.value = (err as Error).message || "스트리밍 실패";
    }
```

설명: 외부 API 호출 또는 토큰 교환 처리 구간입니다.

## Segment 4 (L171-L180)

```
  }
};

const appendToken = (data: string) => {
  try {
    const parsed = JSON.parse(data);
    const delta = parsed?.choices?.[0]?.delta?.content;
    if (delta) {
      output.value += delta;
      return;
```

설명: 외부 API 호출 또는 토큰 교환 처리 구간입니다.
