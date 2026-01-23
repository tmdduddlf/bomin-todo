L1: code: // [PATCH:social-login-oauth] auto-generate analysis files for patchbook interpretation tab
L2: import statement
L3: import statement
L4: blank line
L5: variable definition: const [patchRoot, ...files] = process.argv.slice(2);
L6: blank line
L7: block start: if (!patchRoot || files.length === 0) {
L8: code: console.error("Usage: node tools/generate_analysis.mjs <patchRoot> <file...>");
L9: code: process.exit(1);
L10: block end
L11: blank line
L12: variable definition: const analysisDir = path.join(patchRoot, "analysis");
L13: code: fs.mkdirSync(analysisDir, { recursive: true });
L14: blank line
L15: variable definition: const toAnalysisName = (filePath, suffix) => {
L16: variable definition: const encoded = filePath.replace(/[\\/]/g, "__");
L17: code: return `${encoded}.${suffix}.md`;
L18: code: };
L19: blank line
L20: variable definition: const describeLine = (line) => {
L21: variable definition: const trimmed = line.trim();
L22: code: if (!trimmed) return "blank line";
L23: code: if (trimmed.startsWith("import ")) return "import statement";
L24: code: if (trimmed.startsWith("export ")) return "export statement";
L25: code: if (trimmed.startsWith("package ")) return "package declaration";
L26: block start: if (trimmed.startsWith("public ") || trimmed.startsWith("private ") || trimmed.startsWith("class ")) {
L27: code: return `declaration: ${trimmed}`;
L28: block end
L29: block start: if (trimmed.startsWith("const ") || trimmed.startsWith("let ") || trimmed.startsWith("var ")) {
L30: code: return `variable definition: ${trimmed}`;
L31: block end
L32: code: if (trimmed.endsWith("{")) return `block start: ${trimmed}`;
L33: code: if (trimmed === "}") return "block end";
L34: code: if (trimmed.startsWith("@")) return `annotation: ${trimmed}`;
L35: code: return `code: ${trimmed}`;
L36: code: };
L37: blank line
L38: variable definition: const keywords = [
L39: code: "login",
L40: code: "callback",
L41: code: "mock",
L42: code: "redirect",
L43: code: "session",
L44: code: "state",
L45: code: "oauth",
L46: code: "auth",
L47: code: "token",
L48: code: "user",
L49: code: "analysis",
L50: code: "patchbook",
L51: code: "route",
L52: code: "fetch",
L53: code: "copy",
L54: code: ];
L55: blank line
L56: variable definition: const analyzeFocus = (lines) => {
L57: variable definition: const hits = [];
L58: block start: lines.forEach((line, idx) => {
L59: variable definition: const lower = line.toLowerCase();
L60: block start: if (keywords.some((keyword) => lower.includes(keyword))) {
L61: code: hits.push(idx);
L62: block end
L63: code: });
L64: variable definition: const segments = [];
L65: variable definition: let current = null;
L66: block start: hits.forEach((idx) => {
L67: variable definition: const start = Math.max(0, idx - 3);
L68: variable definition: const end = Math.min(lines.length - 1, idx + 6);
L69: block start: if (!current) {
L70: code: current = { start, end };
L71: code: return;
L72: block end
L73: block start: if (start <= current.end + 1) {
L74: code: current.end = Math.max(current.end, end);
L75: block start: } else {
L76: code: segments.push(current);
L77: code: current = { start, end };
L78: block end
L79: code: });
L80: code: if (current) segments.push(current);
L81: blank line
L82: block start: return segments.map((segment) => {
L83: variable definition: const snippet = lines.slice(segment.start, segment.end + 1).join("\n");
L84: variable definition: const reason = lines.slice(segment.start, segment.end + 1).join(" ").toLowerCase();
L85: variable definition: let explanation = "핵심 흐름을 구성하는 로직입니다.";
L86: block start: if (reason.includes("state")) {
L87: code: explanation = "OAuth state를 검증해 CSRF를 방지하는 구간입니다.";
L88: block start: } else if (reason.includes("session")) {
L89: code: explanation = "세션에 로그인 상태를 저장하거나 해제하는 구간입니다.";
L90: block start: } else if (reason.includes("redirect")) {
L91: code: explanation = "로그인 성공/실패 후 리다이렉트를 제어하는 구간입니다.";
L92: block start: } else if (reason.includes("mock")) {
L93: code: explanation = "Mock 모드에서 가짜 로그인 흐름을 만드는 구간입니다.";
L94: block start: } else if (reason.includes("analysis")) {
L95: code: explanation = "해석 탭/분석 파일을 노출하는 구간입니다.";
L96: block start: } else if (reason.includes("fetch") || reason.includes("token")) {
L97: code: explanation = "외부 API 호출 또는 토큰 교환 처리 구간입니다.";
L98: block end
L99: code: return { ...segment, snippet, explanation };
L100: code: });
L101: code: };
L102: blank line
L103: variable definition: const summaryLines = [];
L104: blank line
L105: block start: files.forEach((filePath) => {
L106: variable definition: const content = fs.readFileSync(filePath, "utf8");
L107: variable definition: const lines = content.split(/\r?\n/);
L108: variable definition: const lineOutput = lines.map((line, idx) => `L${idx + 1}: ${describeLine(line)}`).join("\n");
L109: variable definition: const focusSegments = analyzeFocus(lines);
L110: blank line
L111: variable definition: const focusOutput = focusSegments.length
L112: code: ? focusSegments
L113: block start: .map((segment, idx) => {
L114: variable definition: const header = `## Segment ${idx + 1} (L${segment.start + 1}-L${segment.end + 1})`;
L115: code: return `${header}\n\n\`\`\`\n${segment.snippet}\n\`\`\`\n\n설명: ${segment.explanation}\n`;
L116: code: })
L117: code: .join("\n")
L118: code: : "## Segment 1\n\n```\n(핵심 구간을 찾지 못했습니다)\n```\n\n설명: 자동 분석 기준에 맞는 키워드가 없어 기본 안내만 제공합니다.\n";
L119: blank line
L120: variable definition: const relative = filePath.replace(process.cwd() + path.sep, "").replace(/\\/g, "/");
L121: variable definition: const lineName = toAnalysisName(relative, "line");
L122: variable definition: const focusName = toAnalysisName(relative, "focus");
L123: blank line
L124: code: fs.writeFileSync(path.join(analysisDir, lineName), lineOutput, "utf8");
L125: code: fs.writeFileSync(path.join(analysisDir, focusName), focusOutput, "utf8");
L126: blank line
L127: code: summaryLines.push(`- ${relative} -> ${lineName}, ${focusName}`);
L128: code: });
L129: blank line
L130: variable definition: const indexBody = `# Analysis Index\n\n대상 파일 목록:\n${summaryLines.join("\n")}\n`;
L131: code: fs.writeFileSync(path.join(analysisDir, "INDEX.md"), indexBody, "utf8");
L132: blank line
L133: code: console.log(`Analysis generated: ${analysisDir}`);
L134: blank line