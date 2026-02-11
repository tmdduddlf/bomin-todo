import { defineStore } from "pinia";
import { ref } from "vue";

type StreamState = "idle" | "streaming" | "done" | "error";
type UsagePayload = {
  promptTokens?: number;
  completionTokens?: number;
  totalTokens?: number;
};

export const useGroqStreamStore = defineStore("groqStream", () => {
  const prompt = ref("Streaming test. Reply in one short sentence.");
  const model = ref("qwen/qwen3-32b");
  const temperature = ref(0.2);
  const maxTokens = ref(8000);
  const output = ref("");
  const usagePromptTokens = ref<number | null>(null);
  const usageCompletionTokens = ref<number | null>(null);
  const usageTotalTokens = ref<number | null>(null);
  const requestCount = ref(0);
  const lastDurationMs = ref<number | null>(null);
  const recentPrompts = ref<string[]>([]);
  const state = ref<StreamState>("idle");
  const error = ref("");
  const abortController = ref<AbortController | null>(null);

  const stop = () => {
    abortController.value?.abort();
    abortController.value = null;
    if (state.value === "streaming") state.value = "idle";
  };

  const start = async () => {
    stop();
    output.value = "";
    usagePromptTokens.value = null;
    usageCompletionTokens.value = null;
    usageTotalTokens.value = null;
    lastDurationMs.value = null;
    error.value = "";
    state.value = "streaming";

    const ac = new AbortController();
    abortController.value = ac;
    const startedAt = performance.now();
    requestCount.value += 1;
    recentPrompts.value = updateRecentPrompts(recentPrompts.value, prompt.value);

    try {
      const res = await fetch("/api/groq/stream", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          prompt: prompt.value,
          model: model.value,
          temperature: temperature.value,
          maxTokens: maxTokens.value,
        }),
        signal: ac.signal,
      });

      if (!res.ok || !res.body) {
        const t = await res.text().catch(() => "");
        throw new Error(`HTTP ${res.status} ${t}`);
      }

      const reader = res.body.getReader();
      const decoder = new TextDecoder("utf-8");
      let buf = "";
      let currentEvent = "message";

      while (true) {
        const { value, done } = await reader.read();
        if (done) break;

        buf += decoder.decode(value, { stream: true });

        const lines = buf.split("\n");
        buf = lines.pop() ?? "";

        for (const rawLine of lines) {
          const line = rawLine.trimEnd();
          if (line === "") {
            currentEvent = "message";
            continue;
          }
          if (line.startsWith("event:")) {
            currentEvent = line.slice(6).trim() || "message";
            continue;
          }
          if (!line.startsWith("data:")) continue;
          const payload = line.slice(5).trim();

          if (payload === "[DONE]" || currentEvent === "done") {
            state.value = "done";
            abortController.value = null;
            lastDurationMs.value = performance.now() - startedAt;
            return;
          }

          if (currentEvent === "usage") {
            const usage = safeParseUsage(payload);
            if (usage) {
              usagePromptTokens.value =
                typeof usage.promptTokens === "number" ? usage.promptTokens : usagePromptTokens.value;
              usageCompletionTokens.value =
                typeof usage.completionTokens === "number"
                  ? usage.completionTokens
                  : usageCompletionTokens.value;
              usageTotalTokens.value =
                typeof usage.totalTokens === "number" ? usage.totalTokens : usageTotalTokens.value;
            }
            continue;
          }

          output.value += payload;
        }
      }

      if (state.value === "streaming") state.value = "done";
      if (state.value === "done") lastDurationMs.value = performance.now() - startedAt;
      abortController.value = null;
    } catch (e: any) {
      if (e?.name === "AbortError") return;
      state.value = "error";
      error.value = String(e?.message ?? e);
      lastDurationMs.value = performance.now() - startedAt;
      abortController.value = null;
    }
  };

  return {
    prompt,
    model,
    temperature,
    maxTokens,
    output,
    usagePromptTokens,
    usageCompletionTokens,
    usageTotalTokens,
    requestCount,
    lastDurationMs,
    recentPrompts,
    state,
    error,
    stop,
    start,
  };
});

function safeParseUsage(payload: string): UsagePayload | null {
  try {
    return JSON.parse(payload) as UsagePayload;
  } catch {
    return null;
  }
}

function updateRecentPrompts(list: string[], prompt: string): string[] {
  const trimmed = prompt.trim();
  if (!trimmed) return list;
  const next = [trimmed, ...list.filter((item) => item !== trimmed)];
  return next.slice(0, 5);
}
