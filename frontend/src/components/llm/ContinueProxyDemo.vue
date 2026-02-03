<template>
  <section class="panel llm-demo">
    <header class="llm-header">
      <div>
        <span class="eyebrow">LLM Proxy</span>
        <h2>Continue 스트리밍 데모</h2>
        <p class="panel-sub">
          프롬프트를 입력하고 토큰 스트리밍이 즉시 출력되는지 확인합니다.
        </p>
      </div>
      <div class="llm-actions">
        <button class="btn primary" :disabled="isStreaming" @click="startStreaming">
          스트리밍 시작
        </button>
        <button class="btn ghost" :disabled="!isStreaming" @click="stopStreaming">
          중지
        </button>
      </div>
    </header>

    <div class="llm-grid">
      <label class="field">
        <span>엔드포인트</span>
        <select v-model="endpoint">
          <option value="continue">/api/continue/chat (권장)</option>
          <option value="openai">/v1/chat/completions (OpenAI 호환)</option>
        </select>
      </label>
      <label class="field">
        <span>모델</span>
        <input v-model.trim="model" placeholder="llama-3.1-8b-instant" />
      </label>
      <label class="field">
        <span>API Key (옵션)</span>
        <input v-model.trim="apiKey" placeholder="X-API-KEY" />
      </label>
      <label class="field llm-prompt">
        <span>프롬프트</span>
        <textarea
          v-model="prompt"
          rows="4"
          placeholder="스트리밍 응답을 확인할 프롬프트를 입력하세요."
        />
      </label>
    </div>

    <div class="llm-status">
      <span class="status-pill" :class="statusClass">{{ statusLabel }}</span>
      <span class="llm-hint">
        Mock 모드 여부는 서버 설정에 따라 결정됩니다.
      </span>
    </div>

    <section class="llm-debug">
      <header>
        <strong>연동 상태</strong>
        <span v-if="statusInfo">{{ statusInfo.at }}</span>
      </header>
      <div class="llm-debug-grid">
        <div>
          <span class="label">모드</span>
          <strong>{{ statusInfo?.mode ?? "-" }}</strong>
        </div>
        <div>
          <span class="label">업스트림</span>
          <strong>{{ statusInfo?.upstreamBaseUrl ?? "-" }}</strong>
        </div>
        <div>
          <span class="label">경로</span>
          <strong>{{ statusInfo?.upstreamChatPath ?? "-" }}</strong>
        </div>
        <div>
          <span class="label">이벤트</span>
          <strong>{{ statusInfo?.lastEvent ?? "-" }}</strong>
        </div>
        <div>
          <span class="label">상태 코드</span>
          <strong>{{ statusInfo?.lastStatusCode ?? "-" }}</strong>
        </div>
        <div>
          <span class="label">오류</span>
          <strong>{{ statusInfo?.lastError ?? "-" }}</strong>
        </div>
      </div>
      <div v-if="statusError" class="muted">
        상태 조회 실패: {{ statusError }}
      </div>
    </section>

    <section class="llm-output">
      <header>
        <strong>응답 스트림</strong>
        <span>{{ output.length }} chars</span>
      </header>
      <pre>{{ output || "(대기 중)" }}</pre>
    </section>

    <div v-if="error" class="alert error">
      <strong>오류</strong>
      <div>{{ error }}</div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";

// [PATCH:continue-llm-proxy] demo page for streaming proxy
const prompt = ref("간단한 요약을 3줄로 작성해줘.");
const endpoint = ref<"continue" | "openai">("continue");
const apiKey = ref("");
const model = ref("llama-3.1-8b-instant");
const output = ref("");
const error = ref("");
const isStreaming = ref(false);
const abortController = ref<AbortController | null>(null);
const statusInfo = ref<{
  at: string;
  mode: string;
  upstreamBaseUrl: string;
  upstreamChatPath: string;
  lastStatusCode: number | null;
  lastError: string | null;
  lastEvent: string;
} | null>(null);
const statusError = ref("");
let statusTimer: number | null = null;

const backendBase = () => {
  const origin = window.location.origin;
  const hostname = window.location.hostname;
  const protocol = window.location.protocol;
  if (origin.includes(":5175")) {
    // Use Vite proxy in dev to avoid CORS/host reachability issues.
    return "";
  }
  return origin;
};

const statusLabel = computed(() => {
  if (isStreaming.value) return "스트리밍 중";
  if (error.value) return "실패";
  return "대기";
});

const statusClass = computed(() => {
  if (isStreaming.value) return "status-live";
  if (error.value) return "status-error";
  return "status-idle";
});

const startStreaming = async () => {
  if (!prompt.value.trim()) {
    error.value = "프롬프트를 입력하세요.";
    return;
  }
  output.value = "";
  error.value = "";
  isStreaming.value = true;

  const controller = new AbortController();
  abortController.value = controller;

  const url =
    endpoint.value === "openai"
      ? `${backendBase()}/v1/chat/completions`
      : `${backendBase()}/api/continue/chat`;

  const normalizedModel = model.value.trim() || "llama-3.1-8b-instant";
  const payload =
    endpoint.value === "openai"
      ? {
          model: normalizedModel,
          stream: true,
          messages: [{ role: "user", content: prompt.value.trim() }],
        }
      : {
          model: normalizedModel,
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
      signal: controller.signal,
    });

    if (!res.ok || !res.body) {
      let detail = "";
      try {
        detail = await res.text();
      } catch {
        // ignore body parse errors
      }
      const suffix = detail ? `: ${detail}` : "";
      throw new Error(`HTTP ${res.status}${suffix}`);
    }

    const reader = res.body.getReader();
    const decoder = new TextDecoder();
    let buffer = "";

    while (true) {
      const { value, done } = await reader.read();
      if (done) break;
      buffer += decoder.decode(value, { stream: true });
      const lines = buffer.split(/\r?\n/);
      buffer = lines.pop() ?? "";
      for (const line of lines) {
        const trimmed = line.trim();
        if (!trimmed.startsWith("data:")) continue;
        const data = trimmed.replace(/^data:\s*/, "");
        if (data === "[DONE]") {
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
  } finally {
    isStreaming.value = false;
    await loadStatus();
  }
};

const appendToken = (data: string) => {
  if (!data || data === "[DONE]") {
    return;
  }
  try {
    const parsed = JSON.parse(data);
    const delta = parsed?.choices?.[0]?.delta?.content;
    if (delta) {
      output.value += delta;
    }
    return;
  } catch {
    // fallthrough
  }
  output.value += data;
};

const stopStreaming = () => {
  abortController.value?.abort();
  abortController.value = null;
  isStreaming.value = false;
};

const loadStatus = async () => {
  statusError.value = "";
  try {
    const res = await fetch(`${backendBase()}/api/continue/status`, {
      headers: { Accept: "application/json" },
    });
    if (!res.ok) {
      throw new Error(`HTTP ${res.status}`);
    }
    statusInfo.value = await res.json();
  } catch (err) {
    statusError.value = (err as Error).message || "상태 조회 실패";
  }
};

onMounted(() => {
  loadStatus();
  statusTimer = window.setInterval(loadStatus, 2000);
});

onBeforeUnmount(() => {
  if (statusTimer) {
    window.clearInterval(statusTimer);
    statusTimer = null;
  }
});
</script>
