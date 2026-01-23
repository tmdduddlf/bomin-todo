L1: code: <template>
L2: code: <section class="panel patchbook-detail">
L3: code: <div v-if="state.loading" class="muted">불러오는 중...</div>
L4: code: <div v-else-if="state.error" class="alert error">
L5: code: <strong>불러오기 실패</strong>
L6: code: <div>{{ state.error }}</div>
L7: code: <button class="btn primary" @click="load">재시도</button>
L8: code: <details class="debug-panel" open>
L9: code: <summary>Debug info</summary>
L10: code: <pre>{{ debugPayload }}</pre>
L11: code: </details>
L12: code: </div>
L13: code: <div v-else-if="!state.detail" class="empty">상세 정보를 찾지 못했습니다.</div>
L14: code: <div v-else>
L15: code: <header class="patchbook-detail-header">
L16: code: <div>
L17: code: <h2>{{ displayTitle }}</h2>
L18: code: <div class="patchbook-meta">
L19: code: <span>{{ manifest.date }}</span>
L20: code: <span v-if="tags.length">{{ tags.join(", ") }}</span>
L21: code: </div>
L22: code: </div>
L23: code: <button class="btn primary demo-btn" @click="goDemo">구현 화면 보기</button>
L24: code: </header>
L25: blank line
L26: code: <div
L27: code: ref="tabContainerRef"
L28: code: class="patchbook-tabs"
L29: code: :class="{ 'tabs-scroll': tabLayoutMode === 'scroll' }"
L30: code: >
L31: code: <button
L32: code: v-for="tab in tabs"
L33: code: :key="tab.key"
L34: code: class="tab"
L35: code: :class="{ active: tab.key === currentTab }"
L36: annotation: @click="currentTab = tab.key"
L37: code: >
L38: code: <span class="tab-label">{{ tab.label }}</span>
L39: code: </button>
L40: code: </div>
L41: blank line
L42: code: <details v-if="showTabDebug" class="debug-panel" open>
L43: code: <summary class="debug-summary">
L44: code: <button class="btn ghost debug-copy small" @click.stop="copyTabDebug($event)">
L45: code: Copy
L46: code: </button>
L47: code: <span>Tab Debug</span>
L48: code: </summary>
L49: code: <pre>{{ tabDebugPayload }}</pre>
L50: code: </details>
L51: blank line
L52: code: <div class="patchbook-body">
L53: code: <pre v-if="currentTab === 'summary'">{{ state.detail.summary }}</pre>
L54: code: <pre v-else-if="currentTab === 'apply'">{{ state.detail.applyGuide }}</pre>
L55: code: <pre v-else-if="currentTab === 'filelist'">{{ state.detail.fileList }}</pre>
L56: code: <pre v-else-if="currentTab === 'diff'">{{ state.detail.diff }}</pre>
L57: code: <div v-else-if="currentTab === 'interpretation'" class="analysis">
L58: code: <div v-if="analysisIndex" class="analysis-section">
L59: code: <div class="analysis-header">
L60: code: <strong>INDEX</strong>
L61: code: <button class="btn ghost small" @click="copyAnalysis(analysisIndex, $event)">
L62: code: Copy
L63: code: </button>
L64: code: </div>
L65: code: <pre>{{ analysisIndex }}</pre>
L66: code: </div>
L67: code: <div v-if="analysisKeys.length" class="analysis-files">
L68: code: <div class="analysis-file-list">
L69: code: <button
L70: code: v-for="key in analysisKeys"
L71: code: :key="key"
L72: code: class="tab"
L73: code: :class="{ active: key === selectedAnalysisKey }"
L74: annotation: @click="selectedAnalysisKey = key"
L75: code: >
L76: code: <span class="tab-label">{{ key }}</span>
L77: code: </button>
L78: code: </div>
L79: code: <div class="analysis-section">
L80: code: <div class="analysis-header">
L81: code: <strong>Line-by-line</strong>
L82: code: <button class="btn ghost small" @click="copyAnalysis(lineAnalysis, $event)">
L83: code: Copy
L84: code: </button>
L85: code: </div>
L86: code: <pre>{{ lineAnalysis }}</pre>
L87: code: </div>
L88: code: <div class="analysis-section">
L89: code: <div class="analysis-header">
L90: code: <strong>Focus</strong>
L91: code: <button class="btn ghost small" @click="copyAnalysis(focusAnalysis, $event)">
L92: code: Copy
L93: code: </button>
L94: code: </div>
L95: code: <pre>{{ focusAnalysis }}</pre>
L96: code: </div>
L97: code: </div>
L98: code: <div v-if="!analysisIndex && analysisKeys.length === 0" class="muted">
L99: code: 해석 결과물이 없습니다. patches/<code>&lt;slug&gt;</code>/analysis를 확인하세요.
L100: code: </div>
L101: code: </div>
L102: code: <div v-else-if="currentTab === 'highlights'" class="highlight-grid">
L103: code: <div class="highlight-intro">
L104: code: 핵심 로직만 뽑아서 자연어 요약과 함께 강조합니다. 이 탭만 보면 전체 흐름을 빠르게 파악할 수 있습니다.
L105: code: </div>
L106: code: <article v-for="item in highlightItems" :key="item.file" class="highlight-card">
L107: code: <div class="highlight-head">
L108: code: <strong>{{ item.title }}</strong>
L109: code: <span class="highlight-path">{{ item.file }}</span>
L110: code: </div>
L111: code: <p class="highlight-summary">{{ item.summary }}</p>
L112: code: <pre class="highlight-code" v-html="item.snippet"></pre>
L113: code: </article>
L114: code: </div>
L115: code: <div v-else>
L116: code: <div class="patchbook-files-actions">
L117: code: <button
L118: code: class="btn ghost small"
L119: code: :class="{ copied: copiedAll }"
L120: annotation: @click="copyAll($event)"
L121: code: >
L122: code: {{ copiedAll ? "Copied" : "Copy all" }}
L123: code: </button>
L124: code: </div>
L125: code: <div v-for="file in state.detail.files" :key="file.path" class="patchbook-file">
L126: code: <div class="patchbook-file-header">
L127: code: <span>{{ file.path }}</span>
L128: code: <button
L129: code: class="btn ghost small"
L130: code: :class="{ copied: copiedFilePath === file.path }"
L131: annotation: @click="copyFile(file, $event)"
L132: code: >
L133: code: {{ copiedFilePath === file.path ? "Copied" : "Copy file" }}
L134: code: </button>
L135: code: </div>
L136: code: <pre>{{ file.content }}</pre>
L137: code: </div>
L138: code: </div>
L139: code: </div>
L140: code: </div>
L141: code: <teleport to="body">
L142: code: <div class="app-toast-stack">
L143: code: <div
L144: code: v-for="toast in toasts"
L145: code: :key="toast.id"
L146: code: class="app-toast"
L147: code: :class="toast.type"
L148: code: :style="{ left: `${toast.x}px`, top: `${toast.y}px` }"
L149: code: >
L150: code: <strong>{{ toast.title }}</strong>
L151: code: <span>{{ toast.message }}</span>
L152: code: </div>
L153: code: </div>
L154: code: </teleport>
L155: code: </section>
L156: code: </template>
L157: blank line
L158: code: <script setup lang="ts">
L159: import statement
L160: import statement
L161: code: fetchPatchDetail,
L162: code: getPatchbookDebug,
L163: code: type PatchDetail,
L164: code: type PatchFileEntry,
L165: code: } from "../../patchbook/api";
L166: import statement
L167: blank line
L168: code: // [PATCH:insurance-premium-period-sheet] patchbook detail view for copy-ready artifacts
L169: blank line
L170: variable definition: const props = defineProps<{ slug: string }>();
L171: blank line
L172: variable definition: const state = reactive<{ loading: boolean; error: string; detail: PatchDetail | null }>(
L173: block start: {
L174: code: loading: false,
L175: code: error: "",
L176: code: detail: null,
L177: block end
L178: code: );
L179: blank line
L180: variable definition: const currentTab = ref("summary");
L181: variable definition: const copiedAll = ref(false);
L182: variable definition: const copiedFilePath = ref("");
L183: variable definition: const lastFailedAt = ref("");
L184: variable definition: const tabContainerRef = ref<HTMLElement | null>(null);
L185: variable definition: const showTabDebug = ref(false);
L186: variable definition: const tabMetrics = ref<Record<string, unknown> | null>(null);
L187: variable definition: const tabLayoutMode = ref<"grid" | "scroll">("grid");
L188: variable definition: const toasts = ref<
L189: block start: {
L190: code: id: number;
L191: code: title: string;
L192: code: message: string;
L193: code: type: "success" | "error";
L194: code: x: number;
L195: code: y: number;
L196: code: }[]
L197: code: >([]);
L198: blank line
L199: variable definition: let copyTimer: number | undefined;
L200: variable definition: let toastCounter = 0;
L201: variable definition: let resizeObserver: ResizeObserver | null = null;
L202: blank line
L203: variable definition: const tabs = [
L204: code: { key: "summary", label: "SUMMARY" },
L205: code: { key: "apply", label: "APPLY GUIDE" },
L206: code: { key: "filelist", label: "FILE LIST" },
L207: code: { key: "diff", label: "DIFF" },
L208: code: { key: "interpretation", label: "INTERPRETATION" },
L209: code: { key: "highlights", label: "HIGHLIGHTS" },
L210: code: { key: "files", label: "FILES" },
L211: code: ];
L212: blank line
L213: variable definition: const load = async () => {
L214: code: state.loading = true;
L215: code: state.error = "";
L216: block start: try {
L217: code: // [PATCH:insurance-premium-period-sheet] load patchbook detail
L218: code: state.detail = await fetchPatchDetail(props.slug);
L219: block start: } catch (error) {
L220: code: state.error = error instanceof Error ? error.message : String(error);
L221: code: lastFailedAt.value = new Date().toISOString();
L222: block start: } finally {
L223: code: state.loading = false;
L224: block end
L225: code: };
L226: blank line
L227: variable definition: const manifest = computed(() => state.detail?.manifest ?? {});
L228: variable definition: const displayTitle = computed(() => String(manifest.value.display_title ?? ""));
L229: variable definition: const tags = computed(() => {
L230: variable definition: const value = manifest.value.tags;
L231: code: return Array.isArray(value) ? value.map(String) : [];
L232: code: });
L233: blank line
L234: variable definition: const debugPayload = computed(() => {
L235: variable definition: const payload = {
L236: code: at: lastFailedAt.value,
L237: code: slug: props.slug,
L238: code: path: window.location.pathname,
L239: code: href: window.location.href,
L240: code: origin: window.location.origin,
L241: code: userAgent: navigator.userAgent,
L242: code: online: navigator.onLine,
L243: code: transport: getPatchbookDebug(),
L244: code: };
L245: code: return JSON.stringify(payload, null, 2);
L246: code: });
L247: blank line
L248: variable definition: const tabDebugPayload = computed(() => JSON.stringify(tabMetrics.value, null, 2));
L249: blank line
L250: variable definition: const updateTabMetrics = () => {
L251: variable definition: const container = tabContainerRef.value;
L252: code: if (!container) return;
L253: variable definition: const containerRect = container.getBoundingClientRect();
L254: variable definition: const containerStyle = window.getComputedStyle(container);
L255: variable definition: const tabNodes = Array.from(container.querySelectorAll<HTMLButtonElement>(".tab"));
L256: variable definition: const tabsSnapshot = tabNodes.map((tab) => {
L257: variable definition: const rect = tab.getBoundingClientRect();
L258: variable definition: const style = window.getComputedStyle(tab);
L259: block start: return {
L260: code: label: tab.textContent?.trim() ?? "",
L261: block start: rect: {
L262: code: width: Math.round(rect.width),
L263: code: height: Math.round(rect.height),
L264: code: left: Math.round(rect.left),
L265: code: top: Math.round(rect.top),
L266: code: },
L267: block start: box: {
L268: code: offsetWidth: tab.offsetWidth,
L269: code: scrollWidth: tab.scrollWidth,
L270: code: clientWidth: tab.clientWidth,
L271: code: },
L272: block start: style: {
L273: code: display: style.display,
L274: code: width: style.width,
L275: code: maxWidth: style.maxWidth,
L276: code: flex: style.flex,
L277: code: whiteSpace: style.whiteSpace,
L278: code: },
L279: code: };
L280: code: });
L281: variable definition: const uniqueRows = new Set(tabsSnapshot.map((tab) => tab.rect.top)).size;
L282: variable definition: const tooWide = tabsSnapshot.some(
L283: code: (tab) => tab.rect.width >= containerRect.width * 0.92
L284: code: );
L285: variable definition: const nextLayout =
L286: code: tabsSnapshot.length > 3 && (uniqueRows <= 1 || tooWide) ? "scroll" : "grid";
L287: block start: if (tabLayoutMode.value !== nextLayout) {
L288: code: tabLayoutMode.value = nextLayout;
L289: block end
L290: block start: if (!showTabDebug.value && nextLayout === "scroll") {
L291: code: showTabDebug.value = true;
L292: block end
L293: block start: tabMetrics.value = {
L294: code: at: new Date().toISOString(),
L295: code: layoutMode: tabLayoutMode.value,
L296: code: rowCount: uniqueRows,
L297: block start: viewport: {
L298: code: width: window.innerWidth,
L299: code: height: window.innerHeight,
L300: code: dpr: window.devicePixelRatio,
L301: code: },
L302: block start: container: {
L303: block start: rect: {
L304: code: width: Math.round(containerRect.width),
L305: code: height: Math.round(containerRect.height),
L306: code: left: Math.round(containerRect.left),
L307: code: },
L308: code: scrollWidth: container.scrollWidth,
L309: code: clientWidth: container.clientWidth,
L310: code: display: containerStyle.display,
L311: code: gridTemplateColumns: containerStyle.gridTemplateColumns,
L312: code: gap: containerStyle.gap,
L313: code: flexWrap: containerStyle.flexWrap,
L314: code: },
L315: code: tabs: tabsSnapshot,
L316: code: };
L317: code: console.info("[patchbook tabs] metrics", tabMetrics.value);
L318: code: };
L319: blank line
L320: variable definition: const escapeHtml = (value: string) =>
L321: code: value
L322: code: .replace(/&/g, "&amp;")
L323: code: .replace(/</g, "&lt;")
L324: code: .replace(/>/g, "&gt;")
L325: code: .replace(/"/g, "&quot;")
L326: code: .replace(/'/g, "&#039;");
L327: blank line
L328: variable definition: const escapeRegExp = (value: string) => value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
L329: blank line
L330: variable definition: const fileMap = computed(() => {
L331: variable definition: const entries = state.detail?.files ?? [];
L332: code: return new Map(entries.map((file) => [file.path, file.content]));
L333: code: });
L334: blank line
L335: code: // [PATCH:social-login-oauth] interpretation tab sources from analysis files
L336: variable definition: const analysisEntries = computed(() =>
L337: code: [...(state.detail?.analysis ?? [])].sort((a, b) => a.path.localeCompare(b.path))
L338: code: );
L339: blank line
L340: variable definition: const analysisIndex = computed(() => {
L341: variable definition: const entry = analysisEntries.value.find((item) => item.path === "INDEX.md");
L342: code: return entry?.content ?? "";
L343: code: });
L344: blank line
L345: variable definition: const analysisMap = computed(() => {
L346: variable definition: const map = new Map<string, { line?: string; focus?: string }>();
L347: block start: for (const entry of analysisEntries.value) {
L348: code: if (entry.path === "INDEX.md") continue;
L349: variable definition: const isLine = entry.path.endsWith(".line.md");
L350: variable definition: const isFocus = entry.path.endsWith(".focus.md");
L351: code: if (!isLine && !isFocus) continue;
L352: variable definition: const base = entry.path
L353: code: .replace(/\.line\.md$/, "")
L354: code: .replace(/\.focus\.md$/, "")
L355: code: .replace(/__/g, "/");
L356: variable definition: const current = map.get(base) ?? {};
L357: code: if (isLine) current.line = entry.content;
L358: code: if (isFocus) current.focus = entry.content;
L359: code: map.set(base, current);
L360: block end
L361: code: return map;
L362: code: });
L363: blank line
L364: variable definition: const analysisKeys = computed(() => Array.from(analysisMap.value.keys()));
L365: variable definition: const selectedAnalysisKey = ref("");
L366: blank line
L367: variable definition: const lineAnalysis = computed(() => {
L368: code: if (!selectedAnalysisKey.value) return "";
L369: code: return analysisMap.value.get(selectedAnalysisKey.value)?.line ?? "";
L370: code: });
L371: blank line
L372: variable definition: const focusAnalysis = computed(() => {
L373: code: if (!selectedAnalysisKey.value) return "";
L374: code: return analysisMap.value.get(selectedAnalysisKey.value)?.focus ?? "";
L375: code: });
L376: blank line
L377: variable definition: const buildSnippet = (content: string, target: string, contextLines = 4) => {
L378: variable definition: const lines = content.split("\n");
L379: variable definition: const hitIndex = lines.findIndex((line) => line.includes(target));
L380: variable definition: const start = hitIndex >= 0 ? Math.max(0, hitIndex - contextLines) : 0;
L381: variable definition: const end = hitIndex >= 0 ? Math.min(lines.length, hitIndex + contextLines + 1) : Math.min(lines.length, 12);
L382: variable definition: const snippet = lines.slice(start, end).join("\n");
L383: variable definition: const escapedSnippet = escapeHtml(snippet);
L384: block start: if (hitIndex < 0) {
L385: code: return escapedSnippet;
L386: block end
L387: variable definition: const escapedTarget = escapeHtml(target);
L388: code: return escapedSnippet.replace(new RegExp(escapeRegExp(escapedTarget)), `<mark>${escapedTarget}</mark>`);
L389: code: };
L390: blank line
L391: variable definition: const highlightItems = computed(() => {
L392: variable definition: const getFile = (path: string) => fileMap.value.get(path) ?? "";
L393: variable definition: const items: Array<{ title: string; summary: string; file: string; snippet: string }> = [];
L394: blank line
L395: variable definition: const addItem = (file: string, title: string, summary: string, target: string) => {
L396: variable definition: const content = getFile(file);
L397: code: if (!content) return;
L398: block start: items.push({
L399: code: title,
L400: code: summary,
L401: code: file,
L402: code: snippet: buildSnippet(content, target),
L403: code: });
L404: code: };
L405: blank line
L406: code: addItem(
L407: code: "frontend/src/api.ts",
L408: code: "API 기본 포트",
L409: code: "프론트의 기본 API 포트를 8080으로 고정해 patchbook 호출이 즉시 동작하도록 맞췄습니다.",
L410: code: "const defaultApiPort = \"8080\";"
L411: code: );
L412: code: addItem(
L413: code: "frontend/src/components/patchbook/PatchbookDetail.vue",
L414: code: "복사 성공/실패 토스트",
L415: code: "복사 성공 여부를 실제로 판정해 성공/실패 토스트와 버튼 상태를 갱신합니다.",
L416: code: "const copyText = async (text: string) => {"
L417: code: );
L418: code: addItem(
L419: code: "frontend/src/components/insurance/InsurancePremiumDemo.vue",
L420: code: "mock API 호출",
L421: code: "보험료 납입기간 목록은 mock API에서 가져오며 실패 시 에러 상태로 전환합니다.",
L422: code: "fetch(`${API_BASE}/api/mock/payment-periods`)"
L423: code: );
L424: code: addItem(
L425: code: "frontend/src/components/insurance/PaymentPeriodSheet.vue",
L426: code: "bottom sheet 상태 UI",
L427: code: "로딩/에러/빈값/성공 상태를 분리해 하단 시트가 실수 없이 동작합니다.",
L428: code: "state.status === 'error'"
L429: code: );
L430: code: addItem(
L431: code: "backend/src/main/java/com/bomin/todo/insurance/MockInsuranceController.java",
L432: code: "납입기간 mock API",
L433: code: "보험료 납입기간 선택 리스트를 목데이터로 내려주는 백엔드 엔드포인트입니다.",
L434: code: "@GetMapping(\"/payment-periods\")"
L435: code: );
L436: code: addItem(
L437: code: "backend/src/main/java/com/bomin/todo/patchbook/PatchbookController.java",
L438: code: "Patchbook API 노출",
L439: code: "패치 목록/상세를 제공하는 관리자용 API 엔드포인트입니다.",
L440: code: "@RequestMapping(\"/__patchbook\")"
L441: code: );
L442: code: addItem(
L443: code: "backend/src/main/java/com/bomin/todo/patchbook/PatchbookService.java",
L444: code: "패치 묶음 읽기",
L445: code: "manifest/SUMMARY/FILES 등 패치 묶음을 읽어 관리자 UI로 전달합니다.",
L446: code: "readManifest"
L447: code: );
L448: code: addItem(
L449: code: "backend/src/main/java/com/bomin/todo/config/WebConfig.java",
L450: code: "Patchbook CORS 허용",
L451: code: "관리자 페이지에서 patchbook API 호출이 차단되지 않도록 CORS를 열었습니다.",
L452: code: "registry.addMapping(\"/__patchbook/**\")"
L453: code: );
L454: blank line
L455: code: return items;
L456: code: });
L457: blank line
L458: variable definition: const goDemo = () => {
L459: variable definition: const route = String(manifest.value.demo_route ?? "");
L460: code: if (route) setPath(route);
L461: code: };
L462: blank line
L463: variable definition: const getToastPosition = (event?: MouseEvent) => {
L464: variable definition: const fallbackX = window.innerWidth - 340;
L465: variable definition: const fallbackY = window.innerHeight - 120;
L466: block start: if (!event) {
L467: code: return { x: Math.max(16, fallbackX), y: Math.max(16, fallbackY) };
L468: block end
L469: variable definition: const width = 320;
L470: variable definition: const height = 72;
L471: variable definition: const offset = 14;
L472: variable definition: const rawX = event.clientX + offset;
L473: variable definition: const rawY = event.clientY + offset;
L474: variable definition: const x = Math.min(Math.max(16, rawX), window.innerWidth - width - 16);
L475: variable definition: const y = Math.min(Math.max(16, rawY), window.innerHeight - height - 16);
L476: code: return { x, y };
L477: code: };
L478: blank line
L479: variable definition: const pushToast = (
L480: code: title: string,
L481: code: message: string,
L482: code: type: "success" | "error",
L483: code: event?: MouseEvent
L484: block start: ) => {
L485: variable definition: const id = ++toastCounter;
L486: variable definition: const position = getToastPosition(event);
L487: code: toasts.value = [...toasts.value, { id, title, message, type, ...position }];
L488: block start: window.setTimeout(() => {
L489: code: toasts.value = toasts.value.filter((item) => item.id !== id);
L490: code: }, 2200);
L491: code: };
L492: blank line
L493: variable definition: const clearCopyState = () => {
L494: code: copiedAll.value = false;
L495: code: copiedFilePath.value = "";
L496: block start: if (copyTimer) {
L497: code: window.clearTimeout(copyTimer);
L498: code: copyTimer = undefined;
L499: block end
L500: code: };
L501: blank line
L502: variable definition: const setCopied = (path?: string) => {
L503: code: clearCopyState();
L504: block start: if (path) {
L505: code: copiedFilePath.value = path;
L506: block start: } else {
L507: code: copiedAll.value = true;
L508: block end
L509: block start: copyTimer = window.setTimeout(() => {
L510: code: clearCopyState();
L511: code: }, 1200);
L512: code: };
L513: blank line
L514: variable definition: const copyText = async (text: string) => {
L515: block start: try {
L516: code: await navigator.clipboard.writeText(text);
L517: code: return true;
L518: block start: } catch {
L519: block start: try {
L520: variable definition: const textarea = document.createElement("textarea");
L521: code: textarea.value = text;
L522: code: document.body.appendChild(textarea);
L523: code: textarea.select();
L524: variable definition: const ok = document.execCommand("copy");
L525: code: textarea.remove();
L526: code: return ok;
L527: block start: } catch {
L528: code: return false;
L529: block end
L530: block end
L531: code: };
L532: blank line
L533: variable definition: const copyFile = async (file: PatchFileEntry, event?: MouseEvent) => {
L534: variable definition: const ok = await copyText(file.content);
L535: block start: if (ok) {
L536: code: setCopied(file.path);
L537: code: pushToast("Copy OK", "파일이 클립보드에 복사되었습니다.", "success", event);
L538: block start: } else {
L539: code: clearCopyState();
L540: code: pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
L541: block end
L542: code: };
L543: blank line
L544: variable definition: const copyAll = async (event?: MouseEvent) => {
L545: variable definition: const all = state.detail?.files
L546: code: .map((file) => `# ${file.path}\n${file.content}`)
L547: code: .join("\n\n");
L548: block start: if (all) {
L549: variable definition: const ok = await copyText(all);
L550: block start: if (ok) {
L551: code: setCopied();
L552: code: pushToast("Copy OK", "전체 파일이 클립보드에 복사되었습니다.", "success", event);
L553: block start: } else {
L554: code: clearCopyState();
L555: code: pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
L556: block end
L557: block end
L558: code: };
L559: blank line
L560: variable definition: const copyTabDebug = async (event?: MouseEvent) => {
L561: variable definition: const payload = tabDebugPayload.value ?? "";
L562: code: if (!payload) return;
L563: variable definition: const ok = await copyText(payload);
L564: block start: if (ok) {
L565: code: pushToast("Copy OK", "탭 디버그 로그가 복사되었습니다.", "success", event);
L566: block start: } else {
L567: code: pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
L568: block end
L569: code: };
L570: blank line
L571: variable definition: const copyAnalysis = async (content: string, event?: MouseEvent) => {
L572: block start: if (!content) {
L573: code: pushToast("Copy Failed", "복사할 내용이 없습니다.", "error", event);
L574: code: return;
L575: block end
L576: variable definition: const ok = await copyText(content);
L577: block start: if (ok) {
L578: code: pushToast("Copy OK", "해석 결과가 복사되었습니다.", "success", event);
L579: block start: } else {
L580: code: pushToast("Copy Failed", "복사에 실패했습니다. 다시 시도하세요.", "error", event);
L581: block end
L582: code: };
L583: blank line
L584: block start: onMounted(() => {
L585: code: showTabDebug.value = new URLSearchParams(window.location.search).has("debugTabs");
L586: code: void load();
L587: code: setTimeout(updateTabMetrics, 0);
L588: code: window.addEventListener("resize", updateTabMetrics);
L589: code: window.addEventListener("orientationchange", updateTabMetrics);
L590: block start: if ("ResizeObserver" in window && tabContainerRef.value) {
L591: code: resizeObserver = new ResizeObserver(() => updateTabMetrics());
L592: code: resizeObserver.observe(tabContainerRef.value);
L593: block end
L594: code: });
L595: blank line
L596: block start: onUnmounted(() => {
L597: code: window.removeEventListener("resize", updateTabMetrics);
L598: code: window.removeEventListener("orientationchange", updateTabMetrics);
L599: block start: if (resizeObserver) {
L600: code: resizeObserver.disconnect();
L601: code: resizeObserver = null;
L602: block end
L603: code: });
L604: blank line
L605: block start: watch(currentTab, async () => {
L606: code: await nextTick();
L607: code: updateTabMetrics();
L608: code: });
L609: blank line
L610: block start: watch(analysisKeys, (keys) => {
L611: block start: if (!selectedAnalysisKey.value && keys.length > 0) {
L612: code: selectedAnalysisKey.value = keys[0];
L613: block end
L614: code: });
L615: code: </script>
L616: blank line