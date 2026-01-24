import { defineStore } from "pinia";

type StreamState = "idle" | "streaming" | "done" | "error";
type UsagePayload = {
  promptTokens?: number;
  completionTokens?: number;
  totalTokens?: number;
};

export const useGroqStreamStore = defineStore("groqStream", {
  state: () => ({
    prompt: "Streaming test. Reply in one short sentence.",
    model: "qwen/qwen3-32b",
    temperature: 0.2,
    maxTokens: 8000,
    output: "",
    usagePromptTokens: null as number | null,
    usageCompletionTokens: null as number | null,
    usageTotalTokens: null as number | null,
    requestCount: 0,
    lastDurationMs: null as number | null,
    recentPrompts: [] as string[],
    state: "idle" as StreamState,
    error: "" as string,
    _abort: null as AbortController | null,
  }),

  actions: {
    stop() {
      this._abort?.abort();
      this._abort = null;
      if (this.state === "streaming") this.state = "idle";
    },

    async start() {
      this.stop();
      this.output = "";
      this.usagePromptTokens = null;
      this.usageCompletionTokens = null;
      this.usageTotalTokens = null;
      this.lastDurationMs = null;
      this.error = "";
      this.state = "streaming";

      const ac = new AbortController();
      this._abort = ac;
      const startedAt = performance.now();
      this.requestCount += 1;
      this.recentPrompts = updateRecentPrompts(this.recentPrompts, this.prompt);

      try {
        const res = await fetch("/api/groq/stream", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            prompt: this.prompt,
            model: this.model,
            temperature: this.temperature,
            maxTokens: this.maxTokens,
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
              this.state = "done";
              this._abort = null;
              this.lastDurationMs = performance.now() - startedAt;
              return;
            }

            if (currentEvent === "usage") {
              const usage = safeParseUsage(payload);
              if (usage) {
                this.usagePromptTokens =
                  typeof usage.promptTokens === "number" ? usage.promptTokens : this.usagePromptTokens;
                this.usageCompletionTokens =
                  typeof usage.completionTokens === "number"
                    ? usage.completionTokens
                    : this.usageCompletionTokens;
                this.usageTotalTokens =
                  typeof usage.totalTokens === "number" ? usage.totalTokens : this.usageTotalTokens;
              }
              continue;
            }

            this.output += payload;
          }
        }

        if (this.state === "streaming") this.state = "done";
        if (this.state === "done") this.lastDurationMs = performance.now() - startedAt;
        this._abort = null;
      } catch (e: any) {
        if (e?.name === "AbortError") return;
        this.state = "error";
        this.error = String(e?.message ?? e);
        this.lastDurationMs = performance.now() - startedAt;
        this._abort = null;
      }
    },
  },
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
