L1: code: <template>
L2: code: <section class="panel llm-demo">
L3: code: <header class="llm-header">
L4: code: <div>
L5: code: <span class="eyebrow">LLM Proxy</span>
L6: code: <h2>Continue 스트리밍 데모</h2>
L7: code: <p class="panel-sub">
L8: code: 프롬프트를 입력하고 토큰 스트리밍이 즉시 출력되는지 확인합니다.
L9: code: </p>
L10: code: </div>
L11: code: <div class="llm-actions">
L12: code: <button class="btn primary" :disabled="isStreaming" @click="startStreaming">
L13: code: 스트리밍 시작
L14: code: </button>
L15: code: <button class="btn ghost" :disabled="!isStreaming" @click="stopStreaming">
L16: code: 중지
L17: code: </button>
L18: code: </div>
L19: code: </header>
L20: blank line
L21: code: <div class="llm-grid">
L22: code: <label class="field">
L23: code: <span>엔드포인트</span>
L24: code: <select v-model="endpoint">
L25: code: <option value="continue">/api/continue/chat (권장)</option>
L26: code: <option value="openai">/v1/chat/completions (OpenAI 호환)</option>
L27: code: </select>
L28: code: </label>
L29: code: <label class="field">
L30: code: <span>API Key (옵션)</span>
L31: code: <input v-model.trim="apiKey" placeholder="X-API-KEY" />
L32: code: </label>
L33: code: <label class="field llm-prompt">
L34: code: <span>프롬프트</span>
L35: code: <textarea
L36: code: v-model="prompt"
L37: code: rows="4"
L38: code: placeholder="스트리밍 응답을 확인할 프롬프트를 입력하세요."
L39: code: />
L40: code: </label>
L41: code: </div>
L42: blank line
L43: code: <div class="llm-status">
L44: code: <span class="status-pill" :class="statusClass">{{ statusLabel }}</span>
L45: code: <span class="llm-hint">
L46: code: Mock 모드 여부는 서버 설정에 따라 결정됩니다.
L47: code: </span>
L48: code: </div>
L49: blank line
L50: code: <section class="llm-output">
L51: code: <header>
L52: code: <strong>응답 스트림</strong>
L53: code: <span>{{ output.length }} chars</span>
L54: code: </header>
L55: code: <pre>{{ output || "(대기 중)" }}</pre>
L56: code: </section>
L57: blank line
L58: code: <div v-if="error" class="alert error">
L59: code: <strong>오류</strong>
L60: code: <div>{{ error }}</div>
L61: code: </div>
L62: code: </section>
L63: code: </template>
L64: blank line
L65: code: <script setup lang="ts">
L66: import statement
L67: blank line
L68: code: // [PATCH:continue-llm-proxy] demo page for streaming proxy
L69: variable definition: const prompt = ref("간단한 요약을 3줄로 작성해줘.");
L70: variable definition: const endpoint = ref<"continue" | "openai">("continue");
L71: variable definition: const apiKey = ref("");
L72: variable definition: const output = ref("");
L73: variable definition: const error = ref("");
L74: variable definition: const isStreaming = ref(false);
L75: variable definition: const abortController = ref<AbortController | null>(null);
L76: blank line
L77: variable definition: const backendBase = () => {
L78: variable definition: const origin = window.location.origin;
L79: variable definition: const hostname = window.location.hostname;
L80: variable definition: const protocol = window.location.protocol;
L81: block start: if (origin.includes(":5173")) {
L82: code: return `${protocol}//${hostname}:8080`;
L83: block end
L84: code: return origin;
L85: code: };
L86: blank line
L87: variable definition: const statusLabel = computed(() => {
L88: code: if (isStreaming.value) return "스트리밍 중";
L89: code: if (error.value) return "실패";
L90: code: return "대기";
L91: code: });
L92: blank line
L93: variable definition: const statusClass = computed(() => {
L94: code: if (isStreaming.value) return "status-live";
L95: code: if (error.value) return "status-error";
L96: code: return "status-idle";
L97: code: });
L98: blank line
L99: variable definition: const startStreaming = async () => {
L100: block start: if (!prompt.value.trim()) {
L101: code: error.value = "프롬프트를 입력하세요.";
L102: code: return;
L103: block end
L104: code: output.value = "";
L105: code: error.value = "";
L106: code: isStreaming.value = true;
L107: blank line
L108: variable definition: const controller = new AbortController();
L109: code: abortController.value = controller;
L110: blank line
L111: variable definition: const url =
L112: code: endpoint.value === "openai"
L113: code: ? `${backendBase()}/v1/chat/completions`
L114: code: : `${backendBase()}/api/continue/chat`;
L115: blank line
L116: variable definition: const payload =
L117: code: endpoint.value === "openai"
L118: block start: ? {
L119: code: model: "gpt-oss-120b",
L120: code: stream: true,
L121: code: messages: [{ role: "user", content: prompt.value.trim() }],
L122: block end
L123: block start: : {
L124: code: model: "gpt-oss-120b",
L125: code: stream: true,
L126: code: prompt: prompt.value.trim(),
L127: code: };
L128: blank line
L129: block start: try {
L130: variable definition: const res = await fetch(url, {
L131: code: method: "POST",
L132: block start: headers: {
L133: code: "Content-Type": "application/json",
L134: code: ...(apiKey.value ? { "X-API-KEY": apiKey.value } : {}),
L135: code: },
L136: code: body: JSON.stringify(payload),
L137: code: signal: controller.signal,
L138: code: });
L139: blank line
L140: block start: if (!res.ok || !res.body) {
L141: code: throw new Error(`HTTP ${res.status}`);
L142: block end
L143: blank line
L144: variable definition: const reader = res.body.getReader();
L145: variable definition: const decoder = new TextDecoder();
L146: variable definition: let buffer = "";
L147: blank line
L148: block start: while (true) {
L149: variable definition: const { value, done } = await reader.read();
L150: code: if (done) break;
L151: code: buffer += decoder.decode(value, { stream: true });
L152: variable definition: const lines = buffer.split(/\r?\n/);
L153: code: buffer = lines.pop() ?? "";
L154: block start: for (const line of lines) {
L155: variable definition: const trimmed = line.trim();
L156: code: if (!trimmed.startsWith("data:")) continue;
L157: variable definition: const data = trimmed.replace(/^data:\s*/, "");
L158: block start: if (data === "[DONE]") {
L159: code: isStreaming.value = false;
L160: code: return;
L161: block end
L162: code: appendToken(data);
L163: block end
L164: block end
L165: block start: } catch (err) {
L166: block start: if ((err as Error).name !== "AbortError") {
L167: code: error.value = (err as Error).message || "스트리밍 실패";
L168: block end
L169: block start: } finally {
L170: code: isStreaming.value = false;
L171: block end
L172: code: };
L173: blank line
L174: variable definition: const appendToken = (data: string) => {
L175: block start: try {
L176: variable definition: const parsed = JSON.parse(data);
L177: variable definition: const delta = parsed?.choices?.[0]?.delta?.content;
L178: block start: if (delta) {
L179: code: output.value += delta;
L180: code: return;
L181: block end
L182: block start: } catch {
L183: code: // fallthrough
L184: block end
L185: code: output.value += data;
L186: code: };
L187: blank line
L188: variable definition: const stopStreaming = () => {
L189: code: abortController.value?.abort();
L190: code: abortController.value = null;
L191: code: isStreaming.value = false;
L192: code: };
L193: code: </script>
L194: blank line