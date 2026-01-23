L1: code: <template>
L2: code: <div class="app">
L3: code: <header class="topbar">
L4: code: <div class="brand" aria-label="Console">
L5: code: <span class="brand-wordmark">just do it</span>
L6: code: <span class="brand-meta">소스 최종 변경 {{ buildLabel }}</span>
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
L23: code: <PatchbookList v-else-if="normalizedPath === '/patchbook'" />
L24: code: <PatchbookDetail
L25: code: v-else-if="normalizedPath.startsWith('/patchbook/')"
L26: code: :slug="patchSlug"
L27: code: />
L28: code: <EntryPage v-else @select="onSelect" />
L29: code: </main>
L30: code: </div>
L31: code: </template>
L32: blank line
L33: code: <script setup lang="ts">
L34: import statement
L35: import statement
L36: import statement
L37: import statement
L38: import statement
L39: import statement
L40: import statement
L41: import statement
L42: import statement
L43: import statement
L44: blank line
L45: variable definition: const manualStore = useManualOrderStore();
L46: code: // [PATCH:insurance-premium-period-sheet] demo route for new insurance flow
L47: variable definition: const demoRoute = "/demo/insurance-premium-period";
L48: code: // [PATCH:social-login-oauth] demo route for social login flow
L49: variable definition: const socialDemoRoute = "/demo/social-login";
L50: blank line
L51: variable definition: const normalizedPath = computed(() => {
L52: code: if (currentPath.value === "/") return "/";
L53: code: return currentPath.value.endsWith("/")
L54: code: ? currentPath.value.slice(0, -1)
L55: code: : currentPath.value;
L56: code: });
L57: blank line
L58: variable definition: const basePriceLabel = computed(() =>
L59: code: manualStore.form.basePriceType === "current" ? "현재가 기준" : "종가 기준"
L60: code: );
L61: blank line
L62: variable definition: const buildLabel = computed(() => {
L63: code: if (!__BUILD_TIME__) return "unknown";
L64: variable definition: const date = new Date(__BUILD_TIME__);
L65: code: if (Number.isNaN(date.getTime())) return __BUILD_TIME__;
L66: code: return date.toLocaleString();
L67: code: });
L68: blank line
L69: variable definition: const goEntry = () => {
L70: code: // [PATCH:insurance-premium-period-sheet] navigation fallback to entry
L71: code: setPath("/");
L72: code: };
L73: blank line
L74: variable definition: const onSelect = (view: "manual" | "todo" | "admin") => {
L75: block start: if (view === "manual") {
L76: code: setPath("/manual");
L77: code: return;
L78: block end
L79: block start: if (view === "todo") {
L80: code: setPath("/todo");
L81: code: return;
L82: block end
L83: code: setPath("/patchbook");
L84: code: };
L85: blank line
L86: variable definition: const isManual = computed(() => normalizedPath.value === "/manual");
L87: variable definition: const patchSlug = computed(() => normalizedPath.value.replace("/patchbook/", ""));
L88: code: </script>
L89: blank line
L90: code: <style>
L91: block start: :global(:root) {
L92: code: --ink: #1d1d1f;
L93: code: --muted: #6e6e73;
L94: code: --accent: #0071e3;
L95: code: --accent-dark: #0056b3;
L96: code: --panel: #ffffff;
L97: code: --shadow: 0 12px 30px rgba(0, 0, 0, 0.08);
L98: code: --border: rgba(0, 0, 0, 0.12);
L99: code: --font-sans: -apple-system, BlinkMacSystemFont, "SF Pro Text", "SF Pro Display",
L100: code: "Helvetica Neue", Arial, sans-serif;
L101: code: --font-mono: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas,
L102: code: "Liberation Mono", "Courier New", monospace;
L103: block end
L104: blank line
L105: code: :global(*),
L106: code: :global(*::before),
L107: block start: :global(*::after) {
L108: code: box-sizing: border-box;
L109: block end
L110: blank line
L111: code: :global(html),
L112: code: :global(body),
L113: block start: :global(#app) {
L114: code: width: 100%;
L115: code: height: 100%;
L116: block end
L117: blank line
L118: block start: :global(body) {
L119: code: margin: 0;
L120: code: font-family: var(--font-sans);
L121: code: color: var(--ink);
L122: code: background: #f5f5f7;
L123: code: overflow-x: hidden;
L124: block end
L125: blank line
L126: block start: .app {
L127: code: min-height: 100vh;
L128: code: min-height: 100dvh;
L129: code: min-height: 100svh;
L130: code: min-height: -webkit-fill-available;
L131: code: width: 100%;
L132: code: max-width: 100vw;
L133: code: padding: 32px 48px 80px;
L134: code: position: relative;
L135: code: overflow-x: hidden;
L136: block end
L137: blank line
L138: block start: .app::before {
L139: code: content: "";
L140: code: position: absolute;
L141: code: inset: 0;
L142: code: background: radial-gradient(circle at top, rgba(255, 255, 255, 0.7), transparent 60%);
L143: code: z-index: -1;
L144: block end
L145: blank line
L146: block start: .app::after {
L147: code: content: "";
L148: code: position: absolute;
L149: code: inset: 0;
L150: code: background: none;
L151: code: opacity: 0;
L152: code: z-index: -2;
L153: block end
L154: blank line
L155: block start: .topbar {
L156: code: display: flex;
L157: code: align-items: center;
L158: code: justify-content: space-between;
L159: code: gap: 16px;
L160: code: margin-bottom: 32px;
L161: code: padding: 10px 0 14px;
L162: code: position: sticky;
L163: code: top: 0;
L164: code: z-index: 20;
L165: code: background: rgba(245, 245, 247, 0.92);
L166: code: backdrop-filter: blur(14px);
L167: code: border-bottom: 1px solid rgba(210, 210, 215, 0.8);
L168: block end
L169: blank line
L170: block start: .brand {
L171: code: display: flex;
L172: code: flex-direction: column;
L173: code: align-items: center;
L174: code: gap: 4px;
L175: code: flex: 1;
L176: code: justify-content: center;
L177: block end
L178: blank line
L179: block start: .brand-wordmark {
L180: code: font-size: 14px;
L181: code: font-weight: 600;
L182: code: letter-spacing: 0.16em;
L183: code: text-transform: none;
L184: code: color: var(--ink);
L185: block end
L186: blank line
L187: block start: .brand-meta {
L188: code: font-size: 11px;
L189: code: letter-spacing: 0.04em;
L190: code: text-transform: none;
L191: code: color: var(--muted);
L192: block end
L193: blank line
L194: block start: .top-actions {
L195: code: display: inline-flex;
L196: code: align-items: center;
L197: code: gap: 12px;
L198: code: margin-left: auto;
L199: block end
L200: blank line
L201: block start: .nav-btn {
L202: code: border: 1px solid rgba(29, 29, 31, 0.2);
L203: code: border-radius: 999px;
L204: code: padding: 8px 18px;
L205: code: font-weight: 600;
L206: code: cursor: pointer;
L207: code: background: #ffffff;
L208: code: color: var(--ink);
L209: code: box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
L210: code: transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease,
L211: code: border-color 0.2s ease;
L212: block end
L213: blank line
L214: block start: .nav-btn:hover {
L215: code: transform: translateY(-1px);
L216: code: box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
L217: code: background: #f5f5f7;
L218: code: border-color: rgba(29, 29, 31, 0.3);
L219: block end
L220: blank line
L221: block start: .nav-btn:active {
L222: code: transform: translateY(0);
L223: code: box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
L224: block end
L225: blank line
L226: block start: .context-card {
L227: code: display: inline-flex;
L228: code: flex-direction: column;
L229: code: gap: 4px;
L230: code: padding: 12px 16px;
L231: code: background: #ffffff;
L232: code: border: 1px solid var(--border);
L233: code: border-radius: 14px;
L234: code: box-shadow: 0 8px 16px rgba(0, 0, 0, 0.06);
L235: code: font-size: 12px;
L236: code: text-transform: none;
L237: code: letter-spacing: 0.02em;
L238: block end
L239: blank line
L240: block start: .context-card strong {
L241: code: font-size: 13px;
L242: code: text-transform: none;
L243: code: letter-spacing: 0;
L244: block end
L245: blank line
L246: block start: .layout {
L247: code: display: grid;
L248: code: grid-template-columns: minmax(0, 1.1fr) minmax(0, 0.9fr);
L249: code: gap: 24px;
L250: code: width: 100%;
L251: code: min-width: 0;
L252: block end
L253: blank line
L254: block start: .layout.single {
L255: code: grid-template-columns: 1fr;
L256: block end
L257: blank line
L258: block start: .panel {
L259: code: background: var(--panel);
L260: code: border-radius: 20px;
L261: code: padding: 24px;
L262: code: border: 1px solid var(--border);
L263: code: box-shadow: var(--shadow);
L264: code: animation: floatIn 0.6s ease both;
L265: code: min-width: 0;
L266: block end
L267: blank line
L268: code: .panel.patchbook,
L269: block start: .panel.patchbook-detail {
L270: code: background: #ffffff;
L271: code: border: 1px solid var(--border);
L272: code: box-shadow: 0 18px 40px rgba(0, 0, 0, 0.1);
L273: code: backdrop-filter: none;
L274: code: max-width: 1080px;
L275: code: margin: 0 auto;
L276: code: padding: 28px 28px 32px;
L277: block end
L278: blank line
L279: block start: .panel h2 {
L280: code: margin: 0 0 8px;
L281: code: font-size: 20px;
L282: block end
L283: blank line
L284: block start: .panel-sub {
L285: code: margin: 0 0 18px;
L286: code: color: var(--muted);
L287: code: font-size: 14px;
L288: block end
L289: blank line
L290: block start: .entry {
L291: code: display: grid;
L292: code: gap: 16px;
L293: code: align-items: start;
L294: block end
L295: blank line
L296: block start: .entry-grid {
L297: code: display: grid;
L298: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L299: code: gap: 18px;
L300: block end
L301: blank line
L302: block start: .entry-card {
L303: code: border: none;
L304: code: text-align: left;
L305: code: padding: 22px;
L306: code: border-radius: 20px;
L307: code: background: #fff;
L308: code: box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
L309: code: cursor: pointer;
L310: code: display: grid;
L311: code: gap: 10px;
L312: code: transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
L313: code: border: 1px solid var(--border);
L314: code: position: relative;
L315: code: overflow: hidden;
L316: code: appearance: none;
L317: code: -webkit-appearance: none;
L318: code: font: inherit;
L319: block end
L320: blank line
L321: block start: .entry-card:hover {
L322: code: transform: translateY(-2px);
L323: code: box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
L324: code: border-color: rgba(0, 0, 0, 0.18);
L325: block end
L326: blank line
L327: block start: .entry-eyebrow {
L328: code: font-size: 11px;
L329: code: text-transform: uppercase;
L330: code: letter-spacing: 0.22em;
L331: code: color: var(--muted);
L332: block end
L333: blank line
L334: block start: .entry-card strong {
L335: code: font-size: 20px;
L336: block end
L337: blank line
L338: block start: .entry-desc {
L339: code: color: var(--muted);
L340: code: font-size: 13px;
L341: block end
L342: blank line
L343: block start: .entry-manual {
L344: code: border-top: 3px solid rgba(29, 29, 31, 0.65);
L345: block end
L346: blank line
L347: block start: .entry-todo {
L348: code: border-top: 3px solid rgba(0, 113, 227, 0.75);
L349: block end
L350: blank line
L351: block start: .entry-admin {
L352: code: border-top: 3px solid rgba(94, 92, 230, 0.75);
L353: block end
L354: blank line
L355: block start: .entry-admin {
L356: code: background: linear-gradient(135deg, rgba(231, 233, 255, 0.92), rgba(255, 255, 255, 0.92));
L357: block end
L358: blank line
L359: block start: .entry-card::after {
L360: code: content: "";
L361: code: position: absolute;
L362: code: inset: 0;
L363: code: background: none;
L364: code: opacity: 0;
L365: code: pointer-events: none;
L366: block end
L367: blank line
L368: block start: .field-grid {
L369: code: display: grid;
L370: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L371: code: gap: 16px;
L372: block end
L373: blank line
L374: block start: .field {
L375: code: display: flex;
L376: code: flex-direction: column;
L377: code: gap: 6px;
L378: code: font-size: 13px;
L379: code: color: #475569;
L380: block end
L381: blank line
L382: code: .field input,
L383: code: .field select,
L384: code: .todo-new,
L385: code: .todo-title,
L386: code: .todo-priority,
L387: block start: .todo-date input {
L388: code: padding: 10px 12px;
L389: code: border-radius: 12px;
L390: code: border: 1px solid rgba(210, 210, 215, 0.9);
L391: code: font-size: 14px;
L392: code: font-family: var(--font-mono);
L393: code: background: #ffffff;
L394: block end
L395: blank line
L396: block start: .field small {
L397: code: color: #94a3b8;
L398: code: font-size: 11px;
L399: block end
L400: blank line
L401: block start: .block {
L402: code: margin-top: 18px;
L403: code: padding: 16px;
L404: code: border-radius: 14px;
L405: code: background: rgba(248, 250, 252, 0.9);
L406: code: border: 1px solid rgba(148, 163, 184, 0.2);
L407: block end
L408: blank line
L409: block start: .block-title {
L410: code: font-weight: 600;
L411: code: margin-bottom: 10px;
L412: code: font-size: 13px;
L413: block end
L414: blank line
L415: block start: .radio-row {
L416: code: display: flex;
L417: code: flex-wrap: wrap;
L418: code: gap: 12px;
L419: code: margin-bottom: 12px;
L420: block end
L421: blank line
L422: block start: .radio {
L423: code: display: inline-flex;
L424: code: align-items: center;
L425: code: gap: 8px;
L426: code: font-size: 13px;
L427: code: color: #334155;
L428: block end
L429: blank line
L430: block start: .alerts {
L431: code: margin-top: 16px;
L432: code: display: grid;
L433: code: gap: 10px;
L434: block end
L435: blank line
L436: block start: .alert {
L437: code: padding: 12px 14px;
L438: code: border-radius: 12px;
L439: code: font-size: 13px;
L440: code: display: grid;
L441: code: gap: 6px;
L442: code: border: 1px solid rgba(210, 210, 215, 0.9);
L443: code: background: #ffffff;
L444: block end
L445: blank line
L446: block start: .alert ul {
L447: code: margin: 0;
L448: code: padding-left: 18px;
L449: block end
L450: blank line
L451: block start: .alert.error {
L452: code: background: rgba(255, 237, 237, 0.95);
L453: code: color: #b42318;
L454: code: border-color: rgba(248, 205, 201, 0.9);
L455: block end
L456: blank line
L457: block start: .alert.warn {
L458: code: background: rgba(255, 244, 229, 0.95);
L459: code: color: #b45309;
L460: code: border-color: rgba(252, 223, 170, 0.9);
L461: block end
L462: blank line
L463: block start: .btn {
L464: code: --bs-btn-color: var(--ink);
L465: code: --bs-btn-bg: #ffffff;
L466: code: --bs-btn-border-color: rgba(210, 210, 215, 0.9);
L467: code: --bs-btn-hover-bg: #f5f5f7;
L468: code: --bs-btn-hover-border-color: rgba(210, 210, 215, 0.9);
L469: code: --bs-btn-active-bg: #eaeaed;
L470: code: --bs-btn-active-border-color: rgba(210, 210, 215, 0.9);
L471: code: border: 1px solid rgba(210, 210, 215, 0.9);
L472: code: border-radius: 12px;
L473: code: padding: 10px 16px;
L474: code: font-weight: 600;
L475: code: cursor: pointer;
L476: code: background: #ffffff;
L477: code: color: var(--bs-btn-color);
L478: code: -webkit-text-fill-color: var(--bs-btn-color);
L479: code: background-color: var(--bs-btn-bg);
L480: code: border-color: var(--bs-btn-border-color);
L481: code: box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
L482: code: transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease,
L483: code: border-color 0.2s ease;
L484: block end
L485: blank line
L486: block start: .btn.small {
L487: code: padding: 6px 12px;
L488: code: font-size: 11px;
L489: code: border-radius: 10px;
L490: code: letter-spacing: 0.02em;
L491: block end
L492: blank line
L493: block start: .btn.primary {
L494: code: --bs-btn-color: #fff;
L495: code: --bs-btn-bg: var(--accent);
L496: code: --bs-btn-border-color: var(--accent);
L497: code: --bs-btn-hover-bg: #0062c2;
L498: code: --bs-btn-hover-border-color: #0062c2;
L499: code: --bs-btn-active-bg: #0059b3;
L500: code: --bs-btn-active-border-color: #0059b3;
L501: code: background: var(--accent);
L502: code: color: #fff !important;
L503: code: -webkit-text-fill-color: #fff !important;
L504: code: border-color: var(--accent) !important;
L505: code: background-color: var(--bs-btn-bg) !important;
L506: code: border-color: var(--bs-btn-border-color) !important;
L507: code: box-shadow: 0 10px 20px rgba(0, 113, 227, 0.3);
L508: block end
L509: blank line
L510: block start: .btn.ghost {
L511: code: background: #f5f5f7;
L512: code: color: var(--ink);
L513: code: border-color: rgba(210, 210, 215, 0.9);
L514: code: box-shadow: none;
L515: block end
L516: blank line
L517: block start: .btn.copied {
L518: code: background: #1d1d1f;
L519: code: color: #fff;
L520: code: border-color: #1d1d1f;
L521: block end
L522: blank line
L523: block start: .app-toast-stack {
L524: code: position: fixed;
L525: code: inset: 0;
L526: code: z-index: 80;
L527: code: pointer-events: none;
L528: block end
L529: blank line
L530: block start: .app-toast {
L531: code: position: absolute;
L532: code: min-width: 220px;
L533: code: max-width: 320px;
L534: code: padding: 12px 14px;
L535: code: border-radius: 14px;
L536: code: background: rgba(255, 255, 255, 0.92);
L537: code: border: 1px solid rgba(15, 23, 42, 0.12);
L538: code: box-shadow: 0 18px 36px rgba(15, 23, 42, 0.18);
L539: code: display: grid;
L540: code: gap: 4px;
L541: code: font-size: 12px;
L542: code: animation: toastIn 0.2s ease both;
L543: block end
L544: blank line
L545: block start: .app-toast strong {
L546: code: font-size: 12px;
L547: code: letter-spacing: 0.08em;
L548: code: text-transform: uppercase;
L549: block end
L550: blank line
L551: block start: .app-toast.success {
L552: code: border-color: rgba(16, 185, 129, 0.35);
L553: code: background: linear-gradient(135deg, rgba(209, 250, 229, 0.96), rgba(255, 255, 255, 0.94));
L554: block end
L555: blank line
L556: block start: .app-toast.error {
L557: code: border-color: rgba(239, 68, 68, 0.35);
L558: code: background: linear-gradient(135deg, rgba(254, 226, 226, 0.96), rgba(255, 255, 255, 0.94));
L559: block end
L560: blank line
L561: block start: .summary {
L562: code: display: grid;
L563: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L564: code: gap: 12px;
L565: code: margin-bottom: 18px;
L566: block end
L567: blank line
L568: block start: .summary-item {
L569: code: background: #f8fafc;
L570: code: border-radius: 12px;
L571: code: padding: 12px;
L572: code: display: grid;
L573: code: gap: 6px;
L574: block end
L575: blank line
L576: block start: .summary-item span {
L577: code: font-size: 12px;
L578: code: color: var(--muted);
L579: block end
L580: blank line
L581: block start: .summary-item strong {
L582: code: font-size: 16px;
L583: block end
L584: blank line
L585: block start: .order-list {
L586: code: display: grid;
L587: code: gap: 14px;
L588: block end
L589: blank line
L590: block start: .order-card {
L591: code: background: #fff;
L592: code: border-radius: 16px;
L593: code: padding: 16px;
L594: code: box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
L595: block end
L596: blank line
L597: block start: .order-head {
L598: code: display: flex;
L599: code: align-items: center;
L600: code: justify-content: space-between;
L601: code: gap: 12px;
L602: block end
L603: blank line
L604: block start: .tag-row {
L605: code: display: inline-flex;
L606: code: gap: 6px;
L607: block end
L608: blank line
L609: block start: .tag {
L610: code: padding: 4px 10px;
L611: code: border-radius: 999px;
L612: code: font-size: 11px;
L613: code: background: rgba(15, 23, 42, 0.08);
L614: code: text-transform: uppercase;
L615: block end
L616: blank line
L617: block start: .tag.ghost {
L618: code: background: rgba(15, 23, 42, 0.04);
L619: block end
L620: blank line
L621: block start: .order-grid {
L622: code: display: grid;
L623: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L624: code: gap: 12px;
L625: code: margin-top: 12px;
L626: code: font-size: 13px;
L627: block end
L628: blank line
L629: block start: .order-grid span {
L630: code: color: var(--muted);
L631: code: font-size: 12px;
L632: block end
L633: blank line
L634: block start: .empty {
L635: code: padding: 16px;
L636: code: border-radius: 12px;
L637: code: background: rgba(148, 163, 184, 0.12);
L638: code: color: #64748b;
L639: code: font-size: 13px;
L640: block end
L641: blank line
L642: block start: .checklist {
L643: code: margin-top: 20px;
L644: code: padding: 16px;
L645: code: border-radius: 14px;
L646: code: background: rgba(15, 23, 42, 0.05);
L647: block end
L648: blank line
L649: block start: .checklist h3 {
L650: code: margin: 0 0 8px;
L651: code: font-size: 14px;
L652: block end
L653: blank line
L654: block start: .checklist ol {
L655: code: margin: 0;
L656: code: padding-left: 18px;
L657: code: color: #475569;
L658: code: font-size: 13px;
L659: block end
L660: blank line
L661: block start: .manual-order-view {
L662: code: display: contents;
L663: block end
L664: blank line
L665: block start: .todo-header {
L666: code: display: flex;
L667: code: justify-content: space-between;
L668: code: align-items: center;
L669: code: gap: 12px;
L670: code: margin-bottom: 16px;
L671: block end
L672: blank line
L673: block start: .todo-date {
L674: code: display: grid;
L675: code: gap: 6px;
L676: code: font-size: 12px;
L677: code: color: var(--muted);
L678: block end
L679: blank line
L680: block start: .todo-inputs {
L681: code: display: grid;
L682: code: grid-template-columns: 1fr 140px auto;
L683: code: gap: 12px;
L684: code: margin-bottom: 16px;
L685: block end
L686: blank line
L687: block start: .todo-list {
L688: code: list-style: none;
L689: code: padding: 0;
L690: code: margin: 0;
L691: code: display: grid;
L692: code: gap: 12px;
L693: block end
L694: blank line
L695: block start: .todo-item {
L696: code: display: grid;
L697: code: grid-template-columns: auto 1fr auto auto;
L698: code: gap: 12px;
L699: code: align-items: center;
L700: code: background: #fff;
L701: code: border-radius: 12px;
L702: code: padding: 12px;
L703: code: border: 1px solid var(--border);
L704: code: box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
L705: block end
L706: blank line
L707: block start: .todo-title {
L708: code: border: none;
L709: code: background: transparent;
L710: code: font-family: var(--font-sans);
L711: block end
L712: blank line
L713: code: /* [PATCH:social-login-oauth] social login demo styles */
L714: block start: .social-login {
L715: code: display: grid;
L716: code: gap: 18px;
L717: block end
L718: blank line
L719: block start: .social-hero {
L720: code: display: grid;
L721: code: gap: 6px;
L722: block end
L723: blank line
L724: block start: .social-status {
L725: code: display: grid;
L726: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L727: code: gap: 12px;
L728: block end
L729: blank line
L730: block start: .status-card {
L731: code: background: #ffffff;
L732: code: border: 1px solid var(--border);
L733: code: border-radius: 16px;
L734: code: padding: 14px;
L735: code: box-shadow: 0 10px 22px rgba(0, 0, 0, 0.08);
L736: code: display: grid;
L737: code: gap: 6px;
L738: block end
L739: blank line
L740: block start: .status-label {
L741: code: font-size: 11px;
L742: code: letter-spacing: 0.08em;
L743: code: text-transform: uppercase;
L744: code: color: var(--muted);
L745: block end
L746: blank line
L747: block start: .status-desc {
L748: code: font-size: 12px;
L749: code: color: var(--muted);
L750: block end
L751: blank line
L752: block start: .social-actions {
L753: code: display: flex;
L754: code: flex-wrap: wrap;
L755: code: gap: 12px;
L756: block end
L757: blank line
L758: block start: .social-btn.kakao {
L759: code: background: #fee500 !important;
L760: code: background-color: #fee500 !important;
L761: code: color: #181600 !important;
L762: code: -webkit-text-fill-color: #181600 !important;
L763: code: border-color: #f1d900 !important;
L764: code: box-shadow: 0 10px 20px rgba(254, 229, 0, 0.35);
L765: block end
L766: blank line
L767: block start: .social-btn.naver {
L768: code: background: #03c75a !important;
L769: code: background-color: #03c75a !important;
L770: code: color: #ffffff !important;
L771: code: -webkit-text-fill-color: #ffffff !important;
L772: code: border-color: #03b652 !important;
L773: code: box-shadow: 0 10px 20px rgba(3, 199, 90, 0.3);
L774: block end
L775: blank line
L776: block start: .muted {
L777: code: color: var(--muted);
L778: code: font-size: 13px;
L779: block end
L780: blank line
L781: block start: .patchbook-header {
L782: code: display: flex;
L783: code: justify-content: space-between;
L784: code: align-items: center;
L785: code: gap: 16px;
L786: code: margin-bottom: 16px;
L787: block end
L788: blank line
L789: block start: .patchbook-header h2 {
L790: code: font-size: 28px;
L791: code: letter-spacing: -0.01em;
L792: block end
L793: blank line
L794: block start: .patchbook-header .panel-sub {
L795: code: font-size: 14px;
L796: code: color: var(--muted);
L797: block end
L798: blank line
L799: block start: .patchbook-search {
L800: code: min-width: 240px;
L801: code: border-radius: 999px;
L802: code: border: 1px solid rgba(210, 210, 215, 0.9);
L803: code: background: #ffffff;
L804: code: padding: 10px 16px;
L805: code: box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
L806: block end
L807: blank line
L808: block start: .patchbook-list {
L809: code: display: grid;
L810: code: gap: 18px;
L811: block end
L812: blank line
L813: block start: .patchbook-card {
L814: code: padding: 20px 22px;
L815: code: border-radius: 20px;
L816: code: background: #ffffff;
L817: code: border: 1px solid var(--border);
L818: code: box-shadow: 0 14px 32px rgba(0, 0, 0, 0.1);
L819: code: cursor: pointer;
L820: code: display: grid;
L821: code: gap: 6px;
L822: code: transition: transform 0.2s ease, box-shadow 0.2s ease;
L823: block end
L824: blank line
L825: block start: .patchbook-card:hover {
L826: code: transform: translateY(-2px);
L827: code: box-shadow: 0 18px 36px rgba(0, 0, 0, 0.14);
L828: block end
L829: blank line
L830: block start: .patchbook-title {
L831: code: font-weight: 600;
L832: code: font-size: 16px;
L833: block end
L834: blank line
L835: block start: .patchbook-meta {
L836: code: display: flex;
L837: code: gap: 12px;
L838: code: color: var(--muted);
L839: code: font-size: 11px;
L840: code: text-transform: none;
L841: code: letter-spacing: 0.02em;
L842: block end
L843: blank line
L844: block start: .patchbook-detail-header {
L845: code: display: flex;
L846: code: justify-content: space-between;
L847: code: align-items: flex-end;
L848: code: gap: 16px;
L849: code: margin-bottom: 16px;
L850: block end
L851: blank line
L852: block start: .patchbook-detail-header .btn.primary {
L853: code: background: var(--accent);
L854: code: color: #fff;
L855: code: border-color: var(--accent);
L856: code: box-shadow: 0 10px 20px rgba(0, 113, 227, 0.3);
L857: block end
L858: blank line
L859: block start: .patchbook-detail-header .demo-btn {
L860: code: background: #ffffff !important;
L861: code: color: #1d1d1f !important;
L862: code: -webkit-text-fill-color: #1d1d1f !important;
L863: code: border-color: rgba(0, 0, 0, 0.18) !important;
L864: code: background-color: #ffffff !important;
L865: code: box-shadow: 0 10px 18px rgba(0, 0, 0, 0.12) !important;
L866: block end
L867: blank line
L868: block start: .patchbook-detail-header h2 {
L869: code: font-size: 26px;
L870: code: letter-spacing: -0.01em;
L871: block end
L872: blank line
L873: block start: .patchbook-tabs {
L874: code: display: grid;
L875: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L876: code: gap: 8px;
L877: code: margin-bottom: 16px;
L878: code: width: 100%;
L879: code: max-width: 100%;
L880: block end
L881: blank line
L882: block start: .patchbook-tabs.tabs-scroll {
L883: code: display: flex;
L884: code: flex-wrap: nowrap;
L885: code: overflow-x: auto;
L886: code: -webkit-overflow-scrolling: touch;
L887: code: padding-bottom: 4px;
L888: block end
L889: blank line
L890: block start: .patchbook-tabs.tabs-scroll .tab {
L891: code: flex: 0 0 auto;
L892: code: width: auto;
L893: code: min-width: 94px;
L894: block end
L895: blank line
L896: block start: .patchbook-tabs.tabs-scroll .tab-label {
L897: code: white-space: nowrap;
L898: block end
L899: blank line
L900: block start: .tab {
L901: code: border: 1px solid rgba(210, 210, 215, 0.9);
L902: code: padding: 8px 10px;
L903: code: border-radius: 12px;
L904: code: background: #f5f5f7;
L905: code: cursor: pointer;
L906: code: font-weight: 600;
L907: code: text-transform: none;
L908: code: letter-spacing: 0.02em;
L909: code: font-size: 11px;
L910: code: display: inline-flex;
L911: code: align-items: center;
L912: code: justify-content: center;
L913: code: line-height: 1;
L914: code: width: 100%;
L915: code: min-width: 0;
L916: code: overflow: hidden;
L917: block end
L918: blank line
L919: block start: .tab-label {
L920: code: display: block;
L921: code: width: 100%;
L922: code: overflow: hidden;
L923: code: text-overflow: ellipsis;
L924: code: white-space: nowrap;
L925: block end
L926: blank line
L927: block start: .tab.active {
L928: code: background: #1d1d1f;
L929: code: color: #fff;
L930: code: border-color: #1d1d1f;
L931: block end
L932: blank line
L933: block start: .patchbook-body pre {
L934: code: white-space: pre;
L935: code: background: #f5f5f7;
L936: code: padding: 12px;
L937: code: border-radius: 12px;
L938: code: border: 1px solid rgba(210, 210, 215, 0.9);
L939: code: font-size: 12px;
L940: code: line-height: 1.5;
L941: code: overflow-x: auto;
L942: code: -webkit-overflow-scrolling: touch;
L943: code: font-family: var(--font-mono);
L944: code: max-width: 100%;
L945: code: display: block;
L946: code: width: 100%;
L947: block end
L948: blank line
L949: block start: .patchbook-body {
L950: code: overflow-x: auto;
L951: block end
L952: blank line
L953: block start: .analysis {
L954: code: display: grid;
L955: code: gap: 16px;
L956: block end
L957: blank line
L958: block start: .analysis-files {
L959: code: display: grid;
L960: code: gap: 16px;
L961: block end
L962: blank line
L963: block start: .analysis-file-list {
L964: code: display: grid;
L965: code: grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
L966: code: gap: 8px;
L967: block end
L968: blank line
L969: block start: .analysis-section {
L970: code: display: grid;
L971: code: gap: 8px;
L972: block end
L973: blank line
L974: block start: .analysis-header {
L975: code: display: flex;
L976: code: align-items: center;
L977: code: justify-content: space-between;
L978: code: gap: 12px;
L979: block end
L980: blank line
L981: block start: .highlight-intro {
L982: code: font-size: 13px;
L983: code: color: var(--muted);
L984: code: padding: 12px 14px;
L985: code: border-radius: 12px;
L986: code: background: #f5f5f7;
L987: block end
L988: blank line
L989: block start: .highlight-grid {
L990: code: display: grid;
L991: code: gap: 16px;
L992: block end
L993: blank line
L994: block start: .highlight-card {
L995: code: background: #ffffff;
L996: code: border-radius: 16px;
L997: code: padding: 16px;
L998: code: border: 1px solid var(--border);
L999: code: box-shadow: 0 12px 24px rgba(0, 0, 0, 0.08);
L1000: code: display: grid;
L1001: code: gap: 10px;
L1002: block end
L1003: blank line
L1004: block start: .highlight-head {
L1005: code: display: flex;
L1006: code: justify-content: space-between;
L1007: code: gap: 12px;
L1008: code: align-items: baseline;
L1009: block end
L1010: blank line
L1011: block start: .highlight-path {
L1012: code: font-size: 11px;
L1013: code: color: var(--muted);
L1014: block end
L1015: blank line
L1016: block start: .highlight-summary {
L1017: code: margin: 0;
L1018: code: color: var(--ink);
L1019: code: font-size: 13px;
L1020: block end
L1021: blank line
L1022: block start: .highlight-code {
L1023: code: white-space: pre;
L1024: code: background: #f5f5f7;
L1025: code: color: var(--ink);
L1026: code: padding: 12px;
L1027: code: border-radius: 12px;
L1028: code: font-size: 12px;
L1029: code: line-height: 1.5;
L1030: code: border: 1px solid rgba(210, 210, 215, 0.9);
L1031: code: overflow-x: auto;
L1032: code: -webkit-overflow-scrolling: touch;
L1033: code: max-width: 100%;
L1034: code: width: 100%;
L1035: code: font-family: var(--font-mono);
L1036: block end
L1037: blank line
L1038: block start: .highlight-code mark {
L1039: code: background: rgba(250, 204, 21, 0.5);
L1040: code: color: #0f172a;
L1041: code: padding: 0 2px;
L1042: code: border-radius: 4px;
L1043: block end
L1044: blank line
L1045: block start: .debug-panel {
L1046: code: margin-top: 12px;
L1047: code: padding: 10px 12px;
L1048: code: border-radius: 12px;
L1049: code: background: #f5f5f7;
L1050: code: border: 1px solid rgba(210, 210, 215, 0.9);
L1051: code: font-size: 12px;
L1052: block end
L1053: blank line
L1054: block start: .debug-panel summary {
L1055: code: cursor: pointer;
L1056: code: font-weight: 600;
L1057: code: margin-bottom: 8px;
L1058: code: display: flex;
L1059: code: align-items: center;
L1060: code: gap: 8px;
L1061: block end
L1062: blank line
L1063: block start: .debug-panel summary::marker {
L1064: code: font-size: 0.85em;
L1065: block end
L1066: blank line
L1067: block start: .debug-panel .debug-copy {
L1068: code: padding: 4px 10px;
L1069: code: font-size: 11px;
L1070: code: text-transform: none;
L1071: code: letter-spacing: 0.02em;
L1072: block end
L1073: blank line
L1074: block start: .debug-panel pre {
L1075: code: white-space: pre-wrap;
L1076: code: margin: 0;
L1077: block end
L1078: blank line
L1079: block start: .patchbook-files-actions {
L1080: code: display: flex;
L1081: code: justify-content: flex-end;
L1082: code: margin-bottom: 10px;
L1083: block end
L1084: blank line
L1085: block start: .patchbook-file {
L1086: code: margin-bottom: 16px;
L1087: block end
L1088: blank line
L1089: block start: .patchbook-file-header {
L1090: code: display: flex;
L1091: code: justify-content: space-between;
L1092: code: align-items: center;
L1093: code: margin-bottom: 6px;
L1094: code: font-size: 12px;
L1095: code: color: var(--muted);
L1096: block end
L1097: blank line
L1098: block start: .sheet-backdrop {
L1099: code: position: fixed;
L1100: code: inset: 0;
L1101: code: background: rgba(15, 23, 42, 0.35);
L1102: code: display: flex;
L1103: code: align-items: flex-end;
L1104: code: justify-content: center;
L1105: code: z-index: 50;
L1106: block end
L1107: blank line
L1108: block start: .sheet {
L1109: code: width: min(520px, 92vw);
L1110: code: background: #ffffff;
L1111: code: border-radius: 20px 20px 0 0;
L1112: code: padding: 18px;
L1113: code: box-shadow: 0 -18px 40px rgba(0, 0, 0, 0.18);
L1114: code: display: grid;
L1115: code: gap: 12px;
L1116: block end
L1117: blank line
L1118: block start: .sheet-header {
L1119: code: display: flex;
L1120: code: justify-content: space-between;
L1121: code: align-items: center;
L1122: block end
L1123: blank line
L1124: block start: .sheet-actions {
L1125: code: display: flex;
L1126: code: gap: 10px;
L1127: code: margin-top: 10px;
L1128: block end
L1129: blank line
L1130: block start: .sheet-list {
L1131: code: list-style: none;
L1132: code: padding: 0;
L1133: code: margin: 0;
L1134: code: display: grid;
L1135: code: gap: 10px;
L1136: block end
L1137: blank line
L1138: block start: .sheet-item {
L1139: code: width: 100%;
L1140: code: border: 1px solid rgba(210, 210, 215, 0.9);
L1141: code: border-radius: 12px;
L1142: code: padding: 12px;
L1143: code: background: #f5f5f7;
L1144: code: text-align: left;
L1145: code: cursor: pointer;
L1146: code: font-weight: 600;
L1147: block end
L1148: blank line
L1149: block start: .result-grid {
L1150: code: display: grid;
L1151: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1152: code: gap: 12px;
L1153: code: margin-bottom: 16px;
L1154: block end
L1155: blank line
L1156: block start: .insurance-demo {
L1157: code: display: grid;
L1158: code: gap: 16px;
L1159: block end
L1160: blank line
L1161: block start: @keyframes floatIn {
L1162: block start: from {
L1163: code: opacity: 0;
L1164: code: transform: translateY(12px);
L1165: block end
L1166: block start: to {
L1167: code: opacity: 1;
L1168: code: transform: translateY(0);
L1169: block end
L1170: block end
L1171: blank line
L1172: block start: @keyframes toastIn {
L1173: block start: from {
L1174: code: opacity: 0;
L1175: code: transform: translateY(10px) scale(0.98);
L1176: block end
L1177: block start: to {
L1178: code: opacity: 1;
L1179: code: transform: translateY(0) scale(1);
L1180: block end
L1181: block end
L1182: blank line
L1183: block start: @media (max-width: 960px) {
L1184: block start: .layout {
L1185: code: grid-template-columns: 1fr;
L1186: block end
L1187: blank line
L1188: block start: .entry-grid {
L1189: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1190: block end
L1191: blank line
L1192: block start: .summary {
L1193: code: grid-template-columns: 1fr;
L1194: block end
L1195: blank line
L1196: block start: .order-grid {
L1197: code: grid-template-columns: 1fr;
L1198: block end
L1199: blank line
L1200: block start: .todo-inputs {
L1201: code: grid-template-columns: 1fr;
L1202: block end
L1203: blank line
L1204: block start: .todo-item {
L1205: code: grid-template-columns: auto 1fr;
L1206: block end
L1207: blank line
L1208: block start: .social-status {
L1209: code: grid-template-columns: 1fr;
L1210: block end
L1211: block end
L1212: blank line
L1213: block start: @media (max-width: 720px) {
L1214: block start: .app {
L1215: code: padding: calc(20px + env(safe-area-inset-top))
L1216: code: calc(16px + env(safe-area-inset-right))
L1217: code: calc(56px + env(safe-area-inset-bottom))
L1218: code: calc(16px + env(safe-area-inset-left));
L1219: block end
L1220: blank line
L1221: block start: .panel {
L1222: code: padding: 18px;
L1223: block end
L1224: blank line
L1225: code: .panel.patchbook,
L1226: block start: .panel.patchbook-detail {
L1227: code: padding: 22px 18px 24px;
L1228: code: width: calc(100% - 16px);
L1229: code: max-width: calc(100% - 16px);
L1230: code: margin: 0 auto;
L1231: block end
L1232: blank line
L1233: block start: .patchbook-tabs {
L1234: code: display: grid;
L1235: code: grid-template-columns: repeat(3, minmax(0, 1fr));
L1236: code: grid-auto-rows: minmax(32px, auto);
L1237: code: margin-left: 0;
L1238: code: margin-right: 0;
L1239: code: padding-left: 0;
L1240: code: padding-right: 0;
L1241: code: gap: 8px;
L1242: code: overflow: visible;
L1243: block end
L1244: blank line
L1245: block start: .topbar {
L1246: code: flex-direction: row;
L1247: code: align-items: center;
L1248: code: justify-content: flex-end;
L1249: block end
L1250: blank line
L1251: block start: .field-grid {
L1252: code: grid-template-columns: 1fr;
L1253: block end
L1254: blank line
L1255: block start: .entry-grid {
L1256: code: grid-template-columns: 1fr;
L1257: block end
L1258: blank line
L1259: block start: .patchbook-detail-header {
L1260: code: flex-direction: column;
L1261: code: align-items: flex-start;
L1262: block end
L1263: blank line
L1264: block start: .patchbook-file-header {
L1265: code: flex-direction: column;
L1266: code: align-items: flex-start;
L1267: code: gap: 6px;
L1268: block end
L1269: blank line
L1270: code: .patchbook-body pre,
L1271: code: .highlight-code,
L1272: block start: .analysis pre {
L1273: code: font-size: 9px;
L1274: code: line-height: 1.6;
L1275: code: padding: 10px;
L1276: block end
L1277: blank line
L1278: block start: .tab {
L1279: code: padding: 6px 6px;
L1280: code: font-size: 10px;
L1281: code: text-align: center;
L1282: code: min-width: 0;
L1283: code: min-height: 30px;
L1284: code: letter-spacing: 0.01em;
L1285: code: text-transform: none;
L1286: code: overflow: visible;
L1287: code: width: auto;
L1288: code: max-width: none;
L1289: code: flex: initial;
L1290: block end
L1291: blank line
L1292: block start: .tab-label {
L1293: code: white-space: normal;
L1294: code: word-break: break-word;
L1295: code: text-overflow: clip;
L1296: code: line-height: 1.2;
L1297: code: overflow: visible;
L1298: block end
L1299: blank line
L1300: block start: .analysis-file-list {
L1301: code: grid-template-columns: repeat(2, minmax(0, 1fr));
L1302: block end
L1303: blank line
L1304: block start: .patchbook-card {
L1305: code: padding: 14px;
L1306: block end
L1307: blank line
L1308: block start: .app-toast {
L1309: code: max-width: calc(100vw - 32px);
L1310: block end
L1311: block end
L1312: code: </style>
L1313: blank line