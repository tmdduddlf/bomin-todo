L1: code: <template>
L2: code: <div class="app">
L3: code: <header class="topbar">
L4: code: <div class="brand" aria-label="Console">
L5: code: <span class="brand-wordmark">just do it</span>
L6: code: <span class="brand-meta">현재 시각(기기) {{ refreshLabel }}</span>
L7: code: </div>
L8: code: <div class="top-actions">
L9: code: <div v-if="isManual" class="context-card">
L10: code: <span>기준</span>
L11: code: <strong>{{ basePriceLabel }}</strong>
L12: code: </div>
L13: code: <button class="nav-btn" @click="goEntry">서비스 선택</button>
L14: code: </div>
L15: code: </header>
L16: blank line
L17: code: <main :class="['layout', { single: !isManual }]">
L18: code: <EntryPage v-if="normalizedPath === '/'" @select="onSelect" />
L19: code: <ManualOrderView v-else-if="isManual" />
L20: code: <TodoView v-else-if="normalizedPath === '/todo'" />
L21: code: <InsurancePremiumDemo v-else-if="normalizedPath === demoRoute" />
L22: code: <SocialLoginDemo v-else-if="normalizedPath === socialDemoRoute" />
L23: code: <ContinueProxyDemo v-else-if="normalizedPath === llmDemoRoute" />
L24: code: <PatchbookList v-else-if="normalizedPath === '/patchbook'" />
L25: code: <PatchbookDetail
L26: code: v-else-if="normalizedPath.startsWith('/patchbook/')"
L27: code: :slug="patchSlug"
L28: code: />
L29: code: <EntryPage v-else @select="onSelect" />
L30: code: </main>
L31: code: </div>
L32: code: </template>
L33: blank line
L34: code: <script setup lang="ts">
L35: import statement
L36: import statement
L37: import statement
L38: import statement
L39: import statement
L40: import statement
L41: import statement
L42: import statement
L43: import statement
L44: import statement
L45: import statement
L46: blank line
L47: variable definition: const manualStore = useManualOrderStore();
L48: code: // [PATCH:insurance-premium-period-sheet] demo route for new insurance flow
L49: variable definition: const demoRoute = "/demo/insurance-premium-period";
L50: code: // [PATCH:social-login-oauth] demo route for social login flow
L51: variable definition: const socialDemoRoute = "/demo/social-login";
L52: code: // [PATCH:continue-llm-proxy] demo route for Continue streaming proxy
L53: variable definition: const llmDemoRoute = "/demo/continue-proxy";
L54: blank line
L55: variable definition: const normalizedPath = computed(() => {
L56: code: if (currentPath.value === "/") return "/";
L57: code: return currentPath.value.endsWith("/")
L58: code: ? currentPath.value.slice(0, -1)
L59: code: : currentPath.value;
L60: code: });
L61: blank line
L62: variable definition: const basePriceLabel = computed(() =>
L63: code: manualStore.form.basePriceType === "current" ? "현재가 기준" : "종가 기준"
L64: code: );
L65: blank line
L66: variable definition: const refreshLabel = ref("");
L67: variable definition: let refreshTimer: number | undefined;
L68: blank line
L69: variable definition: const updateRefreshLabel = () => {
L70: variable definition: const now = new Date();
L71: block start: refreshLabel.value = now.toLocaleTimeString("ko-KR", {
L72: code: hour: "2-digit",
L73: code: minute: "2-digit",
L74: code: second: "2-digit",
L75: code: });
L76: code: };
L77: blank line
L78: block start: onMounted(() => {
L79: code: updateRefreshLabel();
L80: code: refreshTimer = window.setInterval(updateRefreshLabel, 1000);
L81: block start: if (import.meta.hot) {
L82: code: import.meta.hot.on("vite:beforeUpdate", updateRefreshLabel);
L83: block end
L84: code: document.addEventListener("visibilitychange", updateRefreshLabel);
L85: code: });
L86: blank line
L87: block start: onBeforeUnmount(() => {
L88: block start: if (refreshTimer) {
L89: code: window.clearInterval(refreshTimer);
L90: block end
L91: code: document.removeEventListener("visibilitychange", updateRefreshLabel);
L92: code: });
L93: blank line
L94: variable definition: const goEntry = () => {
L95: code: // [PATCH:insurance-premium-period-sheet] navigation fallback to entry
L96: code: setPath("/");
L97: code: };
L98: blank line
L99: variable definition: const onSelect = (view: "manual" | "todo" | "admin" | "llm") => {
L100: block start: if (view === "manual") {
L101: code: setPath("/manual");
L102: code: return;
L103: block end
L104: block start: if (view === "todo") {
L105: code: setPath("/todo");
L106: code: return;
L107: block end
L108: block start: if (view === "llm") {
L109: code: setPath(llmDemoRoute);
L110: code: return;
L111: block end
L112: code: setPath("/patchbook");
L113: code: };
L114: blank line
L115: variable definition: const isManual = computed(() => normalizedPath.value === "/manual");
L116: variable definition: const patchSlug = computed(() => normalizedPath.value.replace("/patchbook/", ""));
L117: code: </script>
L118: blank line
L119: code: <style>
L120: block start: :global(:root) {
L121: code: --ink: #1d1d1f;
L122: code: --muted: #6e6e73;
L123: code: --accent: #0071e3;
L124: code: --accent-dark: #0056b3;
L125: code: --panel: #ffffff;
L126: code: --shadow: 0 12px 30px rgba(0, 0, 0, 0.08);
L127: code: --border: rgba(0, 0, 0, 0.12);
L128: code: --font-sans: -apple-system, BlinkMacSystemFont, "SF Pro Text", "SF Pro Display",
L129: code: "Helvetica Neue", Arial, sans-serif;
L130: code: --font-mono: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas,
L131: code: "Liberation Mono", "Courier New", monospace;
L132: block end
L133: blank line
L134: code: :global(*),
L135: code: :global(*::before),
L136: block start: :global(*::after) {
L137: code: box-sizing: border-box;
L138: block end
L139: blank line
L140: code: :global(html),
L141: code: :global(body),
L142: block start: :global(#app) {
L143: code: width: 100%;
L144: code: height: 100%;
L145: block end
L146: blank line
L147: block start: :global(body) {
L148: code: margin: 0;
L149: code: font-family: var(--font-sans);
L150: code: color: var(--ink);
L151: code: background: #f5f5f7;
L152: code: overflow-x: hidden;
L153: block end
L154: blank line
L155: block start: .app {
L156: code: min-height: 100vh;
L157: code: min-height: 100dvh;
L158: code: min-height: 100svh;
L159: code: min-height: -webkit-fill-available;
L160: code: width: 100%;
L161: code: max-width: 100vw;
L162: code: padding: 32px 48px 80px;
L163: code: position: relative;
L164: code: overflow-x: hidden;
L165: block end
L166: blank line
L167: block start: .app::before {
L168: code: content: "";
L169: code: position: absolute;
L170: code: inset: 0;
L171: code: background: radial-gradient(circle at top, rgba(255, 255, 255, 0.7), transparent 60%);
L172: code: z-index: -1;
L173: block end
L174: blank line
L175: block start: .app::after {
L176: code: content: "";
L177: code: position: absolute;
L178: code: inset: 0;
L179: code: background: none;
L180: code: opacity: 0;
L181: code: z-index: -2;
L182: block end
L183: blank line
L184: block start: .topbar {
L185: code: display: flex;
L186: code: align-items: center;
L187: code: justify-content: space-between;
L188: code: gap: 16px;
L189: code: margin-bottom: 32px;
L190: code: padding: 10px 0 14px;
L191: code: position: sticky;
L192: code: top: 0;
L193: code: z-index: 20;
L194: code: background: rgba(245, 245, 247, 0.92);
L195: code: backdrop-filter: blur(14px);
L196: code: border-bottom: 1px solid rgba(210, 210, 215, 0.8);
L197: block end
L198: blank line
L199: block start: .brand {
L200: code: display: flex;
L201: code: flex-direction: column;
L202: code: align-items: center;
L203: code: gap: 4px;
L204: code: flex: 1;
L205: code: justify-content: center;
L206: block end
L207: blank line
L208: block start: .brand-wordmark {
L209: code: font-size: 14px;
L210: code: font-weight: 600;
L211: code: letter-spacing: 0.16em;
L212: code: text-transform: none;
L213: code: color: var(--ink);
L214: block end
L215: blank line
L216: block start: .brand-meta {
L217: code: font-size: 11px;
L218: code: letter-spacing: 0.04em;
L219: code: text-transform: none;
L220: code: color: var(--muted);
L221: block end
L222: blank line
L223: block start: .top-actions {
L224: code: display: inline-flex;
L225: code: align-items: center;
L226: code: gap: 12px;
L227: code: margin-left: auto;
L228: block end
L229: blank line
L230: block start: .nav-btn {
L231: code: border: 1px solid rgba(29, 29, 31, 0.2);
L232: code: border-radius: 999px;
L233: code: padding: 8px 18px;
L234: code: font-weight: 600;
L235: code: cursor: pointer;
L236: code: background: #ffffff;
L237: code: color: var(--ink);
L238: code: box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
L239: code: transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease,
L240: code: border-color 0.2s ease;
L241: block end
L242: blank line
L243: block start: .nav-btn:hover {
L244: code: transform: translateY(-1px);
L245: code: box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
L246: code: background: #f5f5f7;
L247: code: border-color: rgba(29, 29, 31, 0.3);
L248: block end
L249: blank line
L250: block start: .nav-btn:active {
L251: code: transform: translateY(0);
L252: code: box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
L253: block end
L254: blank line
L255: block start: .context-card {
L256: code: display: inline-flex;
L257: code: flex-direction: column;
L258: code: gap: 4px;
L259: code: padding: 12px 16px;
L260: code: background: #ffffff;
L261: code: border: 1px solid var(--border);
L262: code: border-radius: 14px;
L263: code: box-shadow: 0 8px 16px rgba(0, 0, 0, 0.06);
L264: code: font-size: 12px;
L265: code: text-transform: none;
L266: code: letter-spacing: 0.02em;
L267: block end
L268: blank line
L269: block start: .context-card strong {
L270: code: font-size: 13px;
L271: code: text-transform: none;
L272: code: letter-spacing: 0;
L273: block end
L274: blank line
L275: block start: .layout {
L276: code: display: grid;
L277: code: grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
L278: code: gap: 24px;
L279: code: width: 100%;
L280: code: min-width: 0;
L281: block end
L282: blank line
L283: block start: .layout.single {
L284: code: grid-template-columns: 1fr;
L285: block end
L286: blank line
L287: block start: .panel {
L288: code: background: var(--panel);
L289: code: border-radius: 20px;
L290: code: padding: 24px;
L291: code: border: 1px solid var(--border);
L292: code: box-shadow: var(--shadow);
L293: code: animation: floatIn 0.6s ease both;
L294: code: min-width: 0;
L295: block end
L296: blank line
L297: code: .panel.patchbook,
L298: block start: .panel.patchbook-detail {
L299: code: background: #ffffff;
L300: code: border: 1px solid var(--border);
L301: code: box-shadow: 0 18px 40px rgba(0, 0, 0, 0.1);
L302: code: backdrop-filter: none;
L303: code: max-width: 1080px;
L304: code: margin: 0 auto;
L305: code: padding: 28px 28px 32px;
L306: block end
L307: blank line
L308: block start: .panel h2 {
L309: code: margin: 0 0 8px;
L310: code: font-size: 20px;
L311: block end
L312: blank line
L313: block start: .panel-sub {
L314: code: margin: 0 0 18px;
L315: code: color: var(--muted);
L316: code: font-size: 14px;
L317: block end
L318: blank line
L319: block start: .entry {
L320: code: display: grid;
L321: code: gap: 16px;
L322: code: align-items: start;
L323: block end
L324: blank line
L325: block start: .entry-grid {
L326: code: display: grid;
L327: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L328: code: gap: 18px;
L329: block end
L330: blank line
L331: block start: .entry-card {
L332: code: border: none;
L333: code: text-align: left;
L334: code: padding: 22px;
L335: code: border-radius: 20px;
L336: code: background: #fff;
L337: code: box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
L338: code: cursor: pointer;
L339: code: display: grid;
L340: code: gap: 10px;
L341: code: transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
L342: code: border: 1px solid var(--border);
L343: code: position: relative;
L344: code: overflow: hidden;
L345: code: appearance: none;
L346: code: -webkit-appearance: none;
L347: code: font: inherit;
L348: block end
L349: blank line
L350: block start: .entry-card:hover {
L351: code: transform: translateY(-2px);
L352: code: box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
L353: code: border-color: rgba(0, 0, 0, 0.18);
L354: block end
L355: blank line
L356: block start: .entry-eyebrow {
L357: code: font-size: 11px;
L358: code: text-transform: uppercase;
L359: code: letter-spacing: 0.22em;
L360: code: color: var(--muted);
L361: block end
L362: blank line
L363: block start: .entry-card strong {
L364: code: font-size: 20px;
L365: block end
L366: blank line
L367: block start: .entry-desc {
L368: code: color: var(--muted);
L369: code: font-size: 13px;
L370: block end
L371: blank line
L372: block start: .entry-manual {
L373: code: border-top: 3px solid rgba(29, 29, 31, 0.65);
L374: block end
L375: blank line
L376: block start: .entry-todo {
L377: code: border-top: 3px solid rgba(0, 113, 227, 0.75);
L378: block end
L379: blank line
L380: block start: .entry-admin {
L381: code: border-top: 3px solid rgba(94, 92, 230, 0.75);
L382: block end
L383: blank line
L384: block start: .entry-admin {
L385: code: background: linear-gradient(135deg, rgba(231, 233, 255, 0.92), rgba(255, 255, 255, 0.92));
L386: block end
L387: blank line
L388: block start: .entry-card::after {
L389: code: content: "";
L390: code: position: absolute;
L391: code: inset: 0;
L392: code: background: none;
L393: code: opacity: 0;
L394: code: pointer-events: none;
L395: block end
L396: blank line
L397: block start: .field-grid {
L398: code: display: grid;
L399: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L400: code: gap: 16px;
L401: block end
L402: blank line
L403: block start: .field {
L404: code: display: flex;
L405: code: flex-direction: column;
L406: code: gap: 6px;
L407: code: font-size: 13px;
L408: code: color: #475569;
L409: block end
L410: blank line
L411: code: .field input,
L412: code: .field select,
L413: code: .todo-new,
L414: code: .todo-title,
L415: code: .todo-priority,
L416: block start: .todo-date input {
L417: code: padding: 10px 12px;
L418: code: border-radius: 12px;
L419: code: border: 1px solid rgba(210, 210, 215, 0.9);
L420: code: font-size: 14px;
L421: code: font-family: var(--font-mono);
L422: code: background: #ffffff;
L423: block end
L424: blank line
L425: block start: .field small {
L426: code: color: #94a3b8;
L427: code: font-size: 11px;
L428: block end
L429: blank line
L430: block start: .block {
L431: code: margin-top: 18px;
L432: code: padding: 16px;
L433: code: border-radius: 14px;
L434: code: background: rgba(248, 250, 252, 0.9);
L435: code: border: 1px solid rgba(148, 163, 184, 0.2);
L436: block end
L437: blank line
L438: block start: .block-title {
L439: code: font-weight: 600;
L440: code: margin-bottom: 10px;
L441: code: font-size: 13px;
L442: block end
L443: blank line
L444: block start: .radio-row {
L445: code: display: flex;
L446: code: flex-wrap: wrap;
L447: code: gap: 12px;
L448: code: margin-bottom: 12px;
L449: block end
L450: blank line
L451: block start: .radio {
L452: code: display: inline-flex;
L453: code: align-items: center;
L454: code: gap: 8px;
L455: code: font-size: 13px;
L456: code: color: #334155;
L457: block end
L458: blank line
L459: block start: .alerts {
L460: code: margin-top: 16px;
L461: code: display: grid;
L462: code: gap: 10px;
L463: block end
L464: blank line
L465: block start: .alert {
L466: code: padding: 12px 14px;
L467: code: border-radius: 12px;
L468: code: font-size: 13px;
L469: code: display: grid;
L470: code: gap: 6px;
L471: code: border: 1px solid rgba(210, 210, 215, 0.9);
L472: code: background: #ffffff;
L473: block end
L474: blank line
L475: block start: .alert ul {
L476: code: margin: 0;
L477: code: padding-left: 18px;
L478: block end
L479: blank line
L480: block start: .alert.error {
L481: code: background: rgba(255, 237, 237, 0.95);
L482: code: color: #b42318;
L483: code: border-color: rgba(248, 205, 201, 0.9);
L484: block end
L485: blank line
L486: block start: .alert.warn {
L487: code: background: rgba(255, 244, 229, 0.95);
L488: code: color: #b45309;
L489: code: border-color: rgba(252, 223, 170, 0.9);
L490: block end
L491: blank line
L492: block start: .btn {
L493: code: --bs-btn-color: var(--ink);
L494: code: --bs-btn-bg: #ffffff;
L495: code: --bs-btn-border-color: rgba(210, 210, 215, 0.9);
L496: code: --bs-btn-hover-bg: #f5f5f7;
L497: code: --bs-btn-hover-border-color: rgba(210, 210, 215, 0.9);
L498: code: --bs-btn-active-bg: #eaeaed;
L499: code: --bs-btn-active-border-color: rgba(210, 210, 215, 0.9);
L500: code: border: 1px solid rgba(210, 210, 215, 0.9);
L501: code: border-radius: 12px;
L502: code: padding: 10px 16px;
L503: code: font-weight: 600;
L504: code: cursor: pointer;
L505: code: background: #ffffff;
L506: code: color: var(--bs-btn-color);
L507: code: -webkit-text-fill-color: var(--bs-btn-color);
L508: code: background-color: var(--bs-btn-bg);
L509: code: border-color: var(--bs-btn-border-color);
L510: code: box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
L511: code: transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease,
L512: code: border-color 0.2s ease;
L513: block end
L514: blank line
L515: block start: .btn.small {
L516: code: padding: 6px 12px;
L517: code: font-size: 11px;
L518: code: border-radius: 10px;
L519: code: letter-spacing: 0.02em;
L520: block end
L521: blank line
L522: block start: .btn.primary {
L523: code: --bs-btn-color: #fff;
L524: code: --bs-btn-bg: var(--accent);
L525: code: --bs-btn-border-color: var(--accent);
L526: code: --bs-btn-hover-bg: #0062c2;
L527: code: --bs-btn-hover-border-color: #0062c2;
L528: code: --bs-btn-active-bg: #0059b3;
L529: code: --bs-btn-active-border-color: #0059b3;
L530: code: background: var(--accent);
L531: code: color: #fff !important;
L532: code: -webkit-text-fill-color: #fff !important;
L533: code: border-color: var(--accent) !important;
L534: code: background-color: var(--bs-btn-bg) !important;
L535: code: border-color: var(--bs-btn-border-color) !important;
L536: code: box-shadow: 0 10px 20px rgba(0, 113, 227, 0.3);
L537: block end
L538: blank line
L539: block start: .btn.ghost {
L540: code: background: #f5f5f7;
L541: code: color: var(--ink);
L542: code: border-color: rgba(210, 210, 215, 0.9);
L543: code: box-shadow: none;
L544: block end
L545: blank line
L546: block start: .btn.copied {
L547: code: background: #1d1d1f;
L548: code: color: #fff;
L549: code: border-color: #1d1d1f;
L550: block end
L551: blank line
L552: block start: .app-toast-stack {
L553: code: position: fixed;
L554: code: inset: 0;
L555: code: z-index: 80;
L556: code: pointer-events: none;
L557: block end
L558: blank line
L559: block start: .app-toast {
L560: code: position: absolute;
L561: code: min-width: 220px;
L562: code: max-width: 320px;
L563: code: padding: 12px 14px;
L564: code: border-radius: 14px;
L565: code: background: rgba(255, 255, 255, 0.92);
L566: code: border: 1px solid rgba(15, 23, 42, 0.12);
L567: code: box-shadow: 0 18px 36px rgba(15, 23, 42, 0.18);
L568: code: display: grid;
L569: code: gap: 4px;
L570: code: font-size: 12px;
L571: code: animation: toastIn 0.2s ease both;
L572: block end
L573: blank line
L574: block start: .app-toast strong {
L575: code: font-size: 12px;
L576: code: letter-spacing: 0.08em;
L577: code: text-transform: uppercase;
L578: block end
L579: blank line
L580: block start: .app-toast.success {
L581: code: border-color: rgba(16, 185, 129, 0.35);
L582: code: background: linear-gradient(135deg, rgba(209, 250, 229, 0.96), rgba(255, 255, 255, 0.94));
L583: block end
L584: blank line
L585: block start: .app-toast.error {
L586: code: border-color: rgba(239, 68, 68, 0.35);
L587: code: background: linear-gradient(135deg, rgba(254, 226, 226, 0.96), rgba(255, 255, 255, 0.94));
L588: block end
L589: blank line
L590: block start: .summary {
L591: code: display: grid;
L592: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L593: code: gap: 12px;
L594: code: margin-bottom: 18px;
L595: block end
L596: blank line
L597: block start: .summary-item {
L598: code: background: #f8fafc;
L599: code: border-radius: 12px;
L600: code: padding: 12px;
L601: code: display: grid;
L602: code: gap: 6px;
L603: block end
L604: blank line
L605: block start: .summary-item span {
L606: code: font-size: 12px;
L607: code: color: var(--muted);
L608: block end
L609: blank line
L610: block start: .summary-item strong {
L611: code: font-size: 16px;
L612: block end
L613: blank line
L614: block start: .order-list {
L615: code: display: grid;
L616: code: gap: 14px;
L617: block end
L618: blank line
L619: block start: .order-card {
L620: code: background: #fff;
L621: code: border-radius: 16px;
L622: code: padding: 16px;
L623: code: box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
L624: block end
L625: blank line
L626: block start: .order-head {
L627: code: display: flex;
L628: code: align-items: center;
L629: code: justify-content: space-between;
L630: code: gap: 12px;
L631: block end
L632: blank line
L633: block start: .tag-row {
L634: code: display: inline-flex;
L635: code: gap: 6px;
L636: block end
L637: blank line
L638: block start: .tag {
L639: code: padding: 4px 10px;
L640: code: border-radius: 999px;
L641: code: font-size: 11px;
L642: code: background: rgba(15, 23, 42, 0.08);
L643: code: text-transform: uppercase;
L644: block end
L645: blank line
L646: block start: .tag.ghost {
L647: code: background: rgba(15, 23, 42, 0.04);
L648: block end
L649: blank line
L650: block start: .order-grid {
L651: code: display: grid;
L652: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L653: code: gap: 12px;
L654: code: margin-top: 12px;
L655: code: font-size: 13px;
L656: block end
L657: blank line
L658: block start: .order-grid span {
L659: code: color: var(--muted);
L660: code: font-size: 12px;
L661: block end
L662: blank line
L663: block start: .empty {
L664: code: padding: 16px;
L665: code: border-radius: 12px;
L666: code: background: rgba(148, 163, 184, 0.12);
L667: code: color: #64748b;
L668: code: font-size: 13px;
L669: block end
L670: blank line
L671: block start: .checklist {
L672: code: margin-top: 20px;
L673: code: padding: 16px;
L674: code: border-radius: 14px;
L675: code: background: rgba(15, 23, 42, 0.05);
L676: block end
L677: blank line
L678: block start: .checklist h3 {
L679: code: margin: 0 0 8px;
L680: code: font-size: 14px;
L681: block end
L682: blank line
L683: block start: .checklist ol {
L684: code: margin: 0;
L685: code: padding-left: 18px;
L686: code: color: #475569;
L687: code: font-size: 13px;
L688: block end
L689: blank line
L690: block start: .manual-order-view {
L691: code: display: contents;
L692: block end
L693: blank line
L694: block start: .todo-header {
L695: code: display: flex;
L696: code: justify-content: space-between;
L697: code: align-items: center;
L698: code: gap: 12px;
L699: code: margin-bottom: 16px;
L700: block end
L701: blank line
L702: block start: .todo-date {
L703: code: display: grid;
L704: code: gap: 6px;
L705: code: font-size: 12px;
L706: code: color: var(--muted);
L707: block end
L708: blank line
L709: block start: .todo-inputs {
L710: code: display: grid;
L711: code: grid-template-columns: 1fr 140px auto;
L712: code: gap: 12px;
L713: code: margin-bottom: 16px;
L714: block end
L715: blank line
L716: block start: .todo-list {
L717: code: list-style: none;
L718: code: padding: 0;
L719: code: margin: 0;
L720: code: display: grid;
L721: code: gap: 12px;
L722: block end
L723: blank line
L724: block start: .todo-item {
L725: code: display: grid;
L726: code: grid-template-columns: auto 1fr auto auto;
L727: code: gap: 12px;
L728: code: align-items: center;
L729: code: background: #fff;
L730: code: border-radius: 12px;
L731: code: padding: 12px;
L732: code: border: 1px solid var(--border);
L733: code: box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
L734: block end
L735: blank line
L736: block start: .todo-title {
L737: code: border: none;
L738: code: background: transparent;
L739: code: font-family: var(--font-sans);
L740: block end
L741: blank line
L742: code: /* [PATCH:social-login-oauth] social login demo styles */
L743: block start: .social-login {
L744: code: display: grid;
L745: code: gap: 18px;
L746: block end
L747: blank line
L748: block start: .social-hero {
L749: code: display: grid;
L750: code: gap: 6px;
L751: block end
L752: blank line
L753: block start: .social-status {
L754: code: display: grid;
L755: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L756: code: gap: 12px;
L757: block end
L758: blank line
L759: block start: .status-card {
L760: code: background: #ffffff;
L761: code: border: 1px solid var(--border);
L762: code: border-radius: 16px;
L763: code: padding: 14px;
L764: code: box-shadow: 0 10px 22px rgba(0, 0, 0, 0.08);
L765: code: display: grid;
L766: code: gap: 6px;
L767: block end
L768: blank line
L769: block start: .status-label {
L770: code: font-size: 11px;
L771: code: letter-spacing: 0.08em;
L772: code: text-transform: uppercase;
L773: code: color: var(--muted);
L774: block end
L775: blank line
L776: block start: .status-desc {
L777: code: font-size: 12px;
L778: code: color: var(--muted);
L779: block end
L780: blank line
L781: block start: .social-actions {
L782: code: display: flex;
L783: code: flex-wrap: wrap;
L784: code: gap: 12px;
L785: block end
L786: blank line
L787: block start: .social-btn.kakao {
L788: code: background: #fee500 !important;
L789: code: background-color: #fee500 !important;
L790: code: color: #181600 !important;
L791: code: -webkit-text-fill-color: #181600 !important;
L792: code: border-color: #f1d900 !important;
L793: code: box-shadow: 0 10px 20px rgba(254, 229, 0, 0.35);
L794: block end
L795: blank line
L796: block start: .social-btn.naver {
L797: code: background: #03c75a !important;
L798: code: background-color: #03c75a !important;
L799: code: color: #ffffff !important;
L800: code: -webkit-text-fill-color: #ffffff !important;
L801: code: border-color: #03b652 !important;
L802: code: box-shadow: 0 10px 20px rgba(3, 199, 90, 0.3);
L803: block end
L804: blank line
L805: block start: .muted {
L806: code: color: var(--muted);
L807: code: font-size: 13px;
L808: block end
L809: blank line
L810: block start: .patchbook-header {
L811: code: display: flex;
L812: code: justify-content: space-between;
L813: code: align-items: center;
L814: code: gap: 16px;
L815: code: margin-bottom: 16px;
L816: block end
L817: blank line
L818: block start: .patchbook-header h2 {
L819: code: font-size: 28px;
L820: code: letter-spacing: -0.01em;
L821: block end
L822: blank line
L823: block start: .patchbook-header .panel-sub {
L824: code: font-size: 14px;
L825: code: color: var(--muted);
L826: block end
L827: blank line
L828: block start: .patchbook-search {
L829: code: min-width: 240px;
L830: code: border-radius: 999px;
L831: code: border: 1px solid rgba(210, 210, 215, 0.9);
L832: code: background: #ffffff;
L833: code: padding: 10px 16px;
L834: code: box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
L835: block end
L836: blank line
L837: block start: .patchbook-list {
L838: code: display: grid;
L839: code: gap: 18px;
L840: block end
L841: blank line
L842: block start: .patchbook-card {
L843: code: padding: 20px 22px;
L844: code: border-radius: 20px;
L845: code: background: #ffffff;
L846: code: border: 1px solid var(--border);
L847: code: box-shadow: 0 14px 32px rgba(0, 0, 0, 0.1);
L848: code: cursor: pointer;
L849: code: display: grid;
L850: code: gap: 6px;
L851: code: transition: transform 0.2s ease, box-shadow 0.2s ease;
L852: block end
L853: blank line
L854: block start: .patchbook-card:hover {
L855: code: transform: translateY(-2px);
L856: code: box-shadow: 0 18px 36px rgba(0, 0, 0, 0.14);
L857: block end
L858: blank line
L859: block start: .patchbook-title {
L860: code: font-weight: 600;
L861: code: font-size: 16px;
L862: block end
L863: blank line
L864: block start: .patchbook-meta {
L865: code: display: flex;
L866: code: gap: 12px;
L867: code: color: var(--muted);
L868: code: font-size: 11px;
L869: code: text-transform: none;
L870: code: letter-spacing: 0.02em;
L871: block end
L872: blank line
L873: block start: .patchbook-detail-header {
L874: code: display: flex;
L875: code: justify-content: space-between;
L876: code: align-items: flex-end;
L877: code: gap: 16px;
L878: code: margin-bottom: 16px;
L879: block end
L880: blank line
L881: block start: .patchbook-detail-header .btn.primary {
L882: code: background: var(--accent);
L883: code: color: #fff;
L884: code: border-color: var(--accent);
L885: code: box-shadow: 0 10px 20px rgba(0, 113, 227, 0.3);
L886: block end
L887: blank line
L888: block start: .patchbook-detail-header .demo-btn {
L889: code: background: #ffffff !important;
L890: code: color: #1d1d1f !important;
L891: code: -webkit-text-fill-color: #1d1d1f !important;
L892: code: border-color: rgba(0, 0, 0, 0.18) !important;
L893: code: background-color: #ffffff !important;
L894: code: box-shadow: 0 10px 18px rgba(0, 0, 0, 0.12) !important;
L895: block end
L896: blank line
L897: block start: .patchbook-detail-header h2 {
L898: code: font-size: 26px;
L899: code: letter-spacing: -0.01em;
L900: block end
L901: blank line
L902: block start: .patchbook-tabs {
L903: code: display: grid;
L904: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L905: code: gap: 8px;
L906: code: margin-bottom: 16px;
L907: code: width: 100%;
L908: code: max-width: 100%;
L909: block end
L910: blank line
L911: block start: .patchbook-tabs.tabs-scroll {
L912: code: display: flex;
L913: code: flex-wrap: nowrap;
L914: code: overflow-x: auto;
L915: code: -webkit-overflow-scrolling: touch;
L916: code: padding-bottom: 4px;
L917: block end
L918: blank line
L919: block start: .patchbook-tabs.tabs-scroll .tab {
L920: code: flex: 0 0 auto;
L921: code: width: auto;
L922: code: min-width: 94px;
L923: block end
L924: blank line
L925: block start: .patchbook-tabs.tabs-scroll .tab-label {
L926: code: white-space: nowrap;
L927: block end
L928: blank line
L929: block start: .tab {
L930: code: border: 1px solid rgba(210, 210, 215, 0.9);
L931: code: padding: 8px 10px;
L932: code: border-radius: 12px;
L933: code: background: #f5f5f7;
L934: code: cursor: pointer;
L935: code: font-weight: 600;
L936: code: text-transform: none;
L937: code: letter-spacing: 0.02em;
L938: code: font-size: 11px;
L939: code: display: inline-flex;
L940: code: align-items: center;
L941: code: justify-content: center;
L942: code: line-height: 1;
L943: code: width: 100%;
L944: code: min-width: 0;
L945: code: overflow: hidden;
L946: block end
L947: blank line
L948: block start: .tab-label {
L949: code: display: block;
L950: code: width: 100%;
L951: code: overflow: hidden;
L952: code: text-overflow: ellipsis;
L953: code: white-space: nowrap;
L954: block end
L955: blank line
L956: block start: .tab.active {
L957: code: background: #1d1d1f;
L958: code: color: #fff;
L959: code: border-color: #1d1d1f;
L960: block end
L961: blank line
L962: block start: .patchbook-body pre {
L963: code: white-space: pre;
L964: code: background: #f5f5f7;
L965: code: padding: 12px;
L966: code: border-radius: 12px;
L967: code: border: 1px solid rgba(210, 210, 215, 0.9);
L968: code: font-size: 12px;
L969: code: line-height: 1.5;
L970: code: overflow-x: auto;
L971: code: -webkit-overflow-scrolling: touch;
L972: code: font-family: var(--font-mono);
L973: code: max-width: 100%;
L974: code: display: block;
L975: code: width: 100%;
L976: block end
L977: blank line
L978: block start: .patchbook-body {
L979: code: overflow-x: auto;
L980: block end
L981: blank line
L982: block start: .analysis {
L983: code: display: grid;
L984: code: gap: 16px;
L985: block end
L986: blank line
L987: block start: .analysis-files {
L988: code: display: grid;
L989: code: gap: 16px;
L990: block end
L991: blank line
L992: block start: .analysis-file-list {
L993: code: display: grid;
L994: code: grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
L995: code: gap: 8px;
L996: block end
L997: blank line
L998: block start: .analysis-section {
L999: code: display: grid;
L1000: code: gap: 8px;
L1001: block end
L1002: blank line
L1003: block start: .analysis-header {
L1004: code: display: flex;
L1005: code: align-items: center;
L1006: code: justify-content: space-between;
L1007: code: gap: 12px;
L1008: block end
L1009: blank line
L1010: block start: .highlight-intro {
L1011: code: font-size: 13px;
L1012: code: color: var(--muted);
L1013: code: padding: 12px 14px;
L1014: code: border-radius: 12px;
L1015: code: background: #f5f5f7;
L1016: block end
L1017: blank line
L1018: block start: .highlight-grid {
L1019: code: display: grid;
L1020: code: gap: 16px;
L1021: block end
L1022: blank line
L1023: block start: .highlight-card {
L1024: code: background: #ffffff;
L1025: code: border-radius: 16px;
L1026: code: padding: 16px;
L1027: code: border: 1px solid var(--border);
L1028: code: box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
L1029: code: display: grid;
L1030: code: gap: 10px;
L1031: block end
L1032: blank line
L1033: block start: .highlight-head {
L1034: code: display: flex;
L1035: code: justify-content: space-between;
L1036: code: gap: 12px;
L1037: code: align-items: baseline;
L1038: block end
L1039: blank line
L1040: block start: .highlight-path {
L1041: code: font-size: 11px;
L1042: code: color: var(--muted);
L1043: block end
L1044: blank line
L1045: block start: .highlight-summary {
L1046: code: margin: 0;
L1047: code: color: var(--ink);
L1048: code: font-size: 13px;
L1049: block end
L1050: blank line
L1051: block start: .highlight-code {
L1052: code: white-space: pre;
L1053: code: background: #f5f5f7;
L1054: code: color: var(--ink);
L1055: code: padding: 12px;
L1056: code: border-radius: 12px;
L1057: code: font-size: 12px;
L1058: code: line-height: 1.5;
L1059: code: border: 1px solid rgba(210, 210, 215, 0.9);
L1060: code: overflow-x: auto;
L1061: code: -webkit-overflow-scrolling: touch;
L1062: code: max-width: 100%;
L1063: code: width: 100%;
L1064: code: font-family: var(--font-mono);
L1065: block end
L1066: blank line
L1067: block start: .highlight-code mark {
L1068: code: background: rgba(250, 204, 21, 0.5);
L1069: code: color: #0f172a;
L1070: code: padding: 0 2px;
L1071: code: border-radius: 4px;
L1072: block end
L1073: blank line
L1074: block start: .debug-panel {
L1075: code: margin-top: 12px;
L1076: code: padding: 10px 12px;
L1077: code: border-radius: 12px;
L1078: code: background: #f5f5f7;
L1079: code: border: 1px solid rgba(210, 210, 215, 0.9);
L1080: code: font-size: 12px;
L1081: block end
L1082: blank line
L1083: block start: .debug-panel summary {
L1084: code: cursor: pointer;
L1085: code: font-weight: 600;
L1086: code: margin-bottom: 8px;
L1087: code: display: flex;
L1088: code: align-items: center;
L1089: code: gap: 8px;
L1090: block end
L1091: blank line
L1092: block start: .debug-panel summary::marker {
L1093: code: font-size: 0.85em;
L1094: block end
L1095: blank line
L1096: block start: .debug-panel .debug-copy {
L1097: code: padding: 4px 10px;
L1098: code: font-size: 11px;
L1099: code: text-transform: none;
L1100: code: letter-spacing: 0.02em;
L1101: block end
L1102: blank line
L1103: block start: .debug-panel pre {
L1104: code: white-space: pre-wrap;
L1105: code: margin: 0;
L1106: block end
L1107: blank line
L1108: block start: .patchbook-files-actions {
L1109: code: display: flex;
L1110: code: justify-content: flex-end;
L1111: code: margin-bottom: 10px;
L1112: block end
L1113: blank line
L1114: block start: .patchbook-file {
L1115: code: margin-bottom: 16px;
L1116: block end
L1117: blank line
L1118: block start: .patchbook-file-header {
L1119: code: display: flex;
L1120: code: justify-content: space-between;
L1121: code: align-items: center;
L1122: code: margin-bottom: 6px;
L1123: code: font-size: 12px;
L1124: code: color: var(--muted);
L1125: block end
L1126: blank line
L1127: block start: .sheet-backdrop {
L1128: code: position: fixed;
L1129: code: inset: 0;
L1130: code: background: rgba(15, 23, 42, 0.35);
L1131: code: display: flex;
L1132: code: align-items: flex-end;
L1133: code: justify-content: center;
L1134: code: z-index: 50;
L1135: block end
L1136: blank line
L1137: block start: .premium-sheet-backdrop {
L1138: code: align-items: center;
L1139: code: padding: 24px;
L1140: block end
L1141: blank line
L1142: block start: .sheet {
L1143: code: width: min(560px, 92vw);
L1144: code: background: #ffffff;
L1145: code: border-radius: 22px 22px 0 0;
L1146: code: padding: 20px;
L1147: code: box-shadow: 0 -22px 48px rgba(0, 0, 0, 0.2);
L1148: code: display: flex;
L1149: code: flex-direction: column;
L1150: code: gap: 12px;
L1151: code: min-height: 160px;
L1152: code: color: var(--ink);
L1153: block end
L1154: blank line
L1155: block start: .premium-sheet {
L1156: code: border-radius: 22px;
L1157: code: max-height: min(70vh, 520px);
L1158: code: overflow: hidden;
L1159: block end
L1160: blank line
L1161: block start: .sheet-header {
L1162: code: display: flex;
L1163: code: justify-content: space-between;
L1164: code: align-items: center;
L1165: block end
L1166: blank line
L1167: block start: .sheet-title {
L1168: code: display: block;
L1169: code: font-size: 16px;
L1170: code: font-weight: 700;
L1171: block end
L1172: blank line
L1173: block start: .sheet-sub {
L1174: code: font-size: 12px;
L1175: code: color: var(--muted);
L1176: code: margin-top: 4px;
L1177: block end
L1178: blank line
L1179: block start: .sheet-body {
L1180: code: display: grid;
L1181: code: gap: 12px;
L1182: code: flex: 1;
L1183: code: min-height: 0;
L1184: code: overflow: auto;
L1185: block end
L1186: blank line
L1187: block start: .sheet-actions {
L1188: code: display: flex;
L1189: code: gap: 10px;
L1190: code: margin-top: 10px;
L1191: block end
L1192: blank line
L1193: block start: .sheet-list {
L1194: code: list-style: none;
L1195: code: padding: 0;
L1196: code: margin: 0;
L1197: code: display: grid;
L1198: code: gap: 10px;
L1199: block end
L1200: blank line
L1201: block start: .sheet-item {
L1202: code: display: flex;
L1203: code: justify-content: space-between;
L1204: code: align-items: center;
L1205: code: width: 100%;
L1206: code: border: 1px solid rgba(210, 210, 215, 0.9);
L1207: code: border-radius: 12px;
L1208: code: padding: 12px 14px;
L1209: code: background: #f9f9fb;
L1210: code: text-align: left;
L1211: code: cursor: pointer;
L1212: code: font-weight: 600;
L1213: block end
L1214: blank line
L1215: block start: .sheet-item.active {
L1216: code: border-color: rgba(0, 113, 227, 0.4);
L1217: code: background: rgba(0, 113, 227, 0.08);
L1218: code: box-shadow: inset 0 0 0 1px rgba(0, 113, 227, 0.2);
L1219: block end
L1220: blank line
L1221: block start: .sheet-item-label {
L1222: code: font-size: 14px;
L1223: block end
L1224: blank line
L1225: block start: .sheet-item-meta {
L1226: code: font-size: 12px;
L1227: code: color: var(--muted);
L1228: block end
L1229: blank line
L1230: block start: .insurance-header {
L1231: code: display: flex;
L1232: code: justify-content: space-between;
L1233: code: align-items: center;
L1234: code: gap: 16px;
L1235: block end
L1236: blank line
L1237: block start: .insurance-layout {
L1238: code: display: grid;
L1239: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1240: code: gap: 16px;
L1241: block end
L1242: blank line
L1243: block start: .premium-header {
L1244: code: display: flex;
L1245: code: align-items: flex-start;
L1246: code: justify-content: space-between;
L1247: code: gap: 12px;
L1248: block end
L1249: blank line
L1250: block start: .result-grid {
L1251: code: display: grid;
L1252: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1253: code: gap: 12px;
L1254: code: margin-bottom: 16px;
L1255: block end
L1256: blank line
L1257: block start: .result-card {
L1258: code: display: grid;
L1259: code: gap: 6px;
L1260: code: padding: 14px;
L1261: code: border-radius: 14px;
L1262: code: background: rgba(15, 23, 42, 0.04);
L1263: code: border: 1px solid rgba(15, 23, 42, 0.08);
L1264: block end
L1265: blank line
L1266: block start: .result-label {
L1267: code: font-size: 12px;
L1268: code: text-transform: uppercase;
L1269: code: letter-spacing: 0.08em;
L1270: code: color: var(--muted);
L1271: block end
L1272: blank line
L1273: block start: .result-value {
L1274: code: font-size: 18px;
L1275: block end
L1276: blank line
L1277: block start: .result-meta {
L1278: code: font-size: 12px;
L1279: code: color: var(--muted);
L1280: block end
L1281: blank line
L1282: block start: .period-form {
L1283: code: display: grid;
L1284: code: gap: 16px;
L1285: block end
L1286: blank line
L1287: block start: .form-header {
L1288: code: display: flex;
L1289: code: justify-content: space-between;
L1290: code: align-items: center;
L1291: code: gap: 16px;
L1292: block end
L1293: blank line
L1294: block start: .form-note {
L1295: code: padding: 8px 12px;
L1296: code: border-radius: 999px;
L1297: code: background: rgba(0, 113, 227, 0.12);
L1298: code: color: var(--accent-dark);
L1299: code: font-size: 12px;
L1300: code: font-weight: 600;
L1301: block end
L1302: blank line
L1303: block start: .form-grid {
L1304: code: display: grid;
L1305: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1306: code: gap: 12px;
L1307: block end
L1308: blank line
L1309: block start: .field {
L1310: code: display: grid;
L1311: code: gap: 6px;
L1312: code: font-size: 12px;
L1313: code: color: var(--muted);
L1314: block end
L1315: blank line
L1316: block start: .field input {
L1317: code: padding: 12px 14px;
L1318: code: border-radius: 12px;
L1319: code: border: 1px solid rgba(15, 23, 42, 0.12);
L1320: code: font-size: 14px;
L1321: code: font-family: var(--font-sans);
L1322: code: background: #fff;
L1323: block end
L1324: blank line
L1325: block start: .field input:focus {
L1326: code: outline: none;
L1327: code: border-color: rgba(0, 113, 227, 0.5);
L1328: code: box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.15);
L1329: block end
L1330: blank line
L1331: block start: .field-error {
L1332: code: color: #c7253e;
L1333: code: font-size: 12px;
L1334: block end
L1335: blank line
L1336: block start: .form-grid .btn {
L1337: code: grid-column: 1 / -1;
L1338: block end
L1339: blank line
L1340: block start: .form-preview {
L1341: code: display: flex;
L1342: code: justify-content: space-between;
L1343: code: align-items: center;
L1344: code: padding: 12px 14px;
L1345: code: border-radius: 14px;
L1346: code: background: rgba(15, 23, 42, 0.03);
L1347: code: border: 1px dashed rgba(15, 23, 42, 0.18);
L1348: block end
L1349: blank line
L1350: block start: .preview-label {
L1351: code: display: block;
L1352: code: font-size: 12px;
L1353: code: color: var(--muted);
L1354: block end
L1355: blank line
L1356: block start: .preview-meta {
L1357: code: font-size: 12px;
L1358: code: color: var(--muted);
L1359: block end
L1360: blank line
L1361: block start: .eyebrow {
L1362: code: display: inline-flex;
L1363: code: font-size: 11px;
L1364: code: letter-spacing: 0.2em;
L1365: code: text-transform: uppercase;
L1366: code: color: var(--muted);
L1367: code: margin-bottom: 6px;
L1368: block end
L1369: blank line
L1370: block start: .insurance-demo {
L1371: code: display: grid;
L1372: code: gap: 16px;
L1373: code: animation: none;
L1374: code: transform: none;
L1375: block end
L1376: blank line
L1377: block start: .llm-demo {
L1378: code: display: grid;
L1379: code: gap: 18px;
L1380: block end
L1381: blank line
L1382: block start: .llm-header {
L1383: code: display: flex;
L1384: code: justify-content: space-between;
L1385: code: align-items: flex-start;
L1386: code: gap: 16px;
L1387: block end
L1388: blank line
L1389: block start: .llm-actions {
L1390: code: display: inline-flex;
L1391: code: gap: 10px;
L1392: code: flex-wrap: wrap;
L1393: block end
L1394: blank line
L1395: block start: .llm-grid {
L1396: code: display: grid;
L1397: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1398: code: gap: 12px;
L1399: block end
L1400: blank line
L1401: code: .llm-grid .field textarea,
L1402: code: .llm-grid .field input,
L1403: block start: .llm-grid .field select {
L1404: code: width: 100%;
L1405: code: min-height: 42px;
L1406: block end
L1407: blank line
L1408: block start: .llm-prompt {
L1409: code: grid-column: 1 / -1;
L1410: block end
L1411: blank line
L1412: block start: .llm-status {
L1413: code: display: flex;
L1414: code: align-items: center;
L1415: code: gap: 12px;
L1416: code: flex-wrap: wrap;
L1417: block end
L1418: blank line
L1419: block start: .status-pill {
L1420: code: padding: 6px 12px;
L1421: code: border-radius: 999px;
L1422: code: font-size: 12px;
L1423: code: font-weight: 600;
L1424: code: border: 1px solid transparent;
L1425: block end
L1426: blank line
L1427: block start: .status-idle {
L1428: code: background: rgba(15, 23, 42, 0.08);
L1429: code: color: #1f2937;
L1430: block end
L1431: blank line
L1432: block start: .status-live {
L1433: code: background: rgba(16, 185, 129, 0.14);
L1434: code: color: #047857;
L1435: code: border-color: rgba(16, 185, 129, 0.3);
L1436: block end
L1437: blank line
L1438: block start: .status-error {
L1439: code: background: rgba(239, 68, 68, 0.12);
L1440: code: color: #b91c1c;
L1441: code: border-color: rgba(239, 68, 68, 0.3);
L1442: block end
L1443: blank line
L1444: block start: .llm-hint {
L1445: code: font-size: 12px;
L1446: code: color: var(--muted);
L1447: block end
L1448: blank line
L1449: block start: .llm-output {
L1450: code: border: 1px solid rgba(15, 23, 42, 0.12);
L1451: code: border-radius: 16px;
L1452: code: padding: 16px;
L1453: code: background: rgba(255, 255, 255, 0.9);
L1454: code: display: grid;
L1455: code: gap: 8px;
L1456: block end
L1457: blank line
L1458: block start: .llm-output header {
L1459: code: display: flex;
L1460: code: justify-content: space-between;
L1461: code: align-items: center;
L1462: code: font-size: 12px;
L1463: code: color: var(--muted);
L1464: block end
L1465: blank line
L1466: block start: .llm-output pre {
L1467: code: margin: 0;
L1468: code: white-space: pre-wrap;
L1469: code: font-family: var(--font-mono);
L1470: code: font-size: 12px;
L1471: code: line-height: 1.6;
L1472: block end
L1473: blank line
L1474: block start: @keyframes floatIn {
L1475: block start: from {
L1476: code: opacity: 0;
L1477: code: transform: translateY(12px);
L1478: block end
L1479: block start: to {
L1480: code: opacity: 1;
L1481: code: transform: translateY(0);
L1482: block end
L1483: block end
L1484: blank line
L1485: block start: @keyframes toastIn {
L1486: block start: from {
L1487: code: opacity: 0;
L1488: code: transform: translateY(10px) scale(0.98);
L1489: block end
L1490: block start: to {
L1491: code: opacity: 1;
L1492: code: transform: translateY(0) scale(1);
L1493: block end
L1494: block end
L1495: blank line
L1496: block start: @media (max-width: 960px) {
L1497: block start: .layout {
L1498: code: grid-template-columns: 1fr;
L1499: block end
L1500: blank line
L1501: block start: .entry-grid {
L1502: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1503: block end
L1504: blank line
L1505: block start: .summary {
L1506: code: grid-template-columns: 1fr;
L1507: block end
L1508: blank line
L1509: block start: .order-grid {
L1510: code: grid-template-columns: 1fr;
L1511: block end
L1512: blank line
L1513: block start: .todo-inputs {
L1514: code: grid-template-columns: 1fr;
L1515: block end
L1516: blank line
L1517: block start: .todo-item {
L1518: code: grid-template-columns: auto 1fr;
L1519: block end
L1520: blank line
L1521: block start: .social-status {
L1522: code: grid-template-columns: 1fr;
L1523: block end
L1524: blank line
L1525: block start: .insurance-layout {
L1526: code: grid-template-columns: 1fr;
L1527: block end
L1528: blank line
L1529: block start: .result-grid {
L1530: code: grid-template-columns: 1fr;
L1531: block end
L1532: blank line
L1533: block start: .form-grid {
L1534: code: grid-template-columns: 1fr;
L1535: block end
L1536: blank line
L1537: code: .insurance-header,
L1538: code: .premium-header,
L1539: block start: .form-header {
L1540: code: flex-direction: column;
L1541: code: align-items: flex-start;
L1542: block end
L1543: blank line
L1544: block start: .llm-grid {
L1545: code: grid-template-columns: 1fr;
L1546: block end
L1547: blank line
L1548: block start: .llm-header {
L1549: code: flex-direction: column;
L1550: code: align-items: flex-start;
L1551: block end
L1552: block end
L1553: blank line
L1554: block start: @media (max-width: 720px) {
L1555: block start: .app {
L1556: code: padding: calc(20px + env(safe-area-inset-top))
L1557: code: calc(16px + env(safe-area-inset-right))
L1558: code: calc(56px + env(safe-area-inset-bottom))
L1559: code: calc(16px + env(safe-area-inset-left));
L1560: block end
L1561: blank line
L1562: block start: .panel {
L1563: code: padding: 18px;
L1564: block end
L1565: blank line
L1566: code: .panel.patchbook,
L1567: block start: .panel.patchbook-detail {
L1568: code: padding: 22px 18px 24px;
L1569: code: width: calc(100% - 16px);
L1570: code: max-width: calc(100% - 16px);
L1571: code: margin: 0 auto;
L1572: block end
L1573: blank line
L1574: block start: .patchbook-tabs {
L1575: code: display: grid;
L1576: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L1577: code: grid-auto-rows: minmax(32px, auto);
L1578: code: margin-left: 0;
L1579: code: margin-right: 0;
L1580: code: padding-left: 0;
L1581: code: padding-right: 0;
L1582: code: gap: 8px;
L1583: code: overflow: visible;
L1584: block end
L1585: blank line
L1586: block start: .topbar {
L1587: code: flex-direction: row;
L1588: code: align-items: center;
L1589: code: justify-content: flex-end;
L1590: block end
L1591: blank line
L1592: block start: .field-grid {
L1593: code: grid-template-columns: 1fr;
L1594: block end
L1595: blank line
L1596: block start: .entry-grid {
L1597: code: grid-template-columns: 1fr;
L1598: block end
L1599: blank line
L1600: block start: .patchbook-detail-header {
L1601: code: flex-direction: column;
L1602: code: align-items: flex-start;
L1603: block end
L1604: blank line
L1605: block start: .patchbook-file-header {
L1606: code: flex-direction: column;
L1607: code: align-items: flex-start;
L1608: code: gap: 6px;
L1609: block end
L1610: blank line
L1611: code: .patchbook-body pre,
L1612: code: .highlight-code,
L1613: block start: .analysis pre {
L1614: code: font-size: 9px;
L1615: code: line-height: 1.6;
L1616: code: padding: 10px;
L1617: block end
L1618: blank line
L1619: block start: .tab {
L1620: code: padding: 6px 6px;
L1621: code: font-size: 10px;
L1622: code: text-align: center;
L1623: code: min-width: 0;
L1624: code: min-height: 30px;
L1625: code: letter-spacing: 0.01em;
L1626: code: text-transform: none;
L1627: code: overflow: visible;
L1628: code: width: auto;
L1629: code: max-width: none;
L1630: code: flex: initial;
L1631: block end
L1632: blank line
L1633: block start: .tab-label {
L1634: code: white-space: normal;
L1635: code: word-break: break-word;
L1636: code: text-overflow: clip;
L1637: code: line-height: 1.2;
L1638: code: overflow: visible;
L1639: block end
L1640: blank line
L1641: block start: .analysis-file-list {
L1642: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1643: block end
L1644: blank line
L1645: block start: .patchbook-card {
L1646: code: padding: 14px;
L1647: block end
L1648: blank line
L1649: block start: .app-toast {
L1650: code: max-width: calc(100vw - 32px);
L1651: block end
L1652: block end
L1653: code: </style>
L1654: blank line