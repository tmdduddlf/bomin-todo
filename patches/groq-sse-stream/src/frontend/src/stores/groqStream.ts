import { defineStore } from "pinia";

type StreamState = "idle" | "streaming" | "done" | "error";

export const useGroqStreamStore = defineStore("groqStream", {
  state: () => ({
    prompt: "Streaming test. Reply in one short sentence.",
    output: "",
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
      this.error = "";
      this.state = "streaming";

      const ac = new AbortController();
      this._abort = ac;

      try {
        const res = await fetch("/api/groq/stream", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            prompt: this.prompt,
            temperature: 0.2,
            maxTokens: 80,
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

        while (true) {
          const { value, done } = await reader.read();
          if (done) break;

          buf += decoder.decode(value, { stream: true });

          const lines = buf.split("\n");
          buf = lines.pop() ?? "";

          for (const line of lines) {
            if (!line.startsWith("data:")) continue;
            const payload = line.slice(5).trim();

            if (payload === "[DONE]") {
              this.state = "done";
              this._abort = null;
              return;
            }

            this.output += payload;
          }
        }

        if (this.state === "streaming") this.state = "done";
        this._abort = null;
      } catch (e: any) {
        if (e?.name === "AbortError") return;
        this.state = "error";
        this.error = String(e?.message ?? e);
        this._abort = null;
      }
    },
  },
});
