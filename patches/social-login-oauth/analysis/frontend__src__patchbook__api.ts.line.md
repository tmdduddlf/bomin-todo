L1: import statement
L2: blank line
L3: code: // [PATCH:insurance-premium-period-sheet] patchbook API helpers for closed-network handoff UI
L4: blank line
L5: export statement
L6: code: slug: string;
L7: code: displayTitle: string;
L8: code: title: string;
L9: code: request: string;
L10: code: date: string;
L11: code: tags: string[];
L12: code: demoRoute: string;
L13: code: };
L14: blank line
L15: export statement
L16: code: path: string;
L17: code: content: string;
L18: code: };
L19: blank line
L20: export statement
L21: code: manifest: Record<string, unknown>;
L22: code: summary: string;
L23: code: applyGuide: string;
L24: code: fileList: string;
L25: code: diff: string;
L26: code: files: PatchFileEntry[];
L27: code: analysis: PatchFileEntry[];
L28: code: };
L29: blank line
L30: block start: type PatchbookDebug = {
L31: code: at: string;
L32: code: primaryUrl: string;
L33: code: fallbackUrl: string;
L34: code: primaryStatus?: number;
L35: code: fallbackStatus?: number;
L36: code: primaryError?: string;
L37: code: fallbackError?: string;
L38: code: usedFallback: boolean;
L39: code: };
L40: blank line
L41: variable definition: let lastDebug: PatchbookDebug | null = null;
L42: blank line
L43: export statement
L44: blank line
L45: variable definition: const ensureOk = async (res: Response, url: string) => {
L46: block start: if (!res.ok) {
L47: variable definition: const body = await res.text();
L48: code: throw new Error(`HTTP ${res.status} ${res.statusText} url=${url} body=${body}`);
L49: block end
L50: code: return res.json();
L51: code: };
L52: blank line
L53: variable definition: const buildUrl = (base: string, path: string) => {
L54: code: if (!base) return path;
L55: code: return `${base}${path}`;
L56: code: };
L57: blank line
L58: variable definition: const fetchJson = async (path: string) => {
L59: variable definition: const primaryUrl = buildUrl(API_BASE, path);
L60: variable definition: const fallbackBase = `${window.location.protocol}//${window.location.hostname}:8080`;
L61: variable definition: const fallbackUrl = buildUrl(fallbackBase, path);
L62: variable definition: const debug: PatchbookDebug = {
L63: code: at: new Date().toISOString(),
L64: code: primaryUrl,
L65: code: fallbackUrl,
L66: code: usedFallback: false,
L67: code: };
L68: block start: try {
L69: variable definition: const res = await fetch(primaryUrl, {
L70: code: cache: "no-store",
L71: code: headers: { Accept: "application/json" },
L72: code: });
L73: code: debug.primaryStatus = res.status;
L74: variable definition: const data = await ensureOk(res, primaryUrl);
L75: code: lastDebug = debug;
L76: code: return data;
L77: block start: } catch (error) {
L78: code: debug.primaryError = error instanceof Error ? error.message : String(error);
L79: block start: try {
L80: variable definition: const res = await fetch(fallbackUrl, {
L81: code: cache: "no-store",
L82: code: headers: { Accept: "application/json" },
L83: code: });
L84: code: debug.fallbackStatus = res.status;
L85: code: debug.usedFallback = true;
L86: variable definition: const data = await ensureOk(res, fallbackUrl);
L87: code: lastDebug = debug;
L88: code: return data;
L89: block start: } catch (fallbackError) {
L90: code: debug.usedFallback = true;
L91: code: debug.fallbackError =
L92: code: fallbackError instanceof Error ? fallbackError.message : String(fallbackError);
L93: code: lastDebug = debug;
L94: code: throw fallbackError;
L95: block end
L96: block end
L97: code: };
L98: blank line
L99: export statement
L100: code: return fetchJson("/__patchbook/patches");
L101: code: };
L102: blank line
L103: export statement
L104: code: return fetchJson(`/__patchbook/patches/${slug}`);
L105: code: };
L106: blank line