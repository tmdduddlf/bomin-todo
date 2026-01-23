L1: code: <template>
L2: code: <section class="panel social-login">
L3: code: <div class="social-hero">
L4: code: <h2>소셜 로그인 데모</h2>
L5: code: <p class="panel-sub">카카오/네이버 OAuth + 자동회원가입 + Mock 모드</p>
L6: code: </div>
L7: blank line
L8: code: <div class="social-status">
L9: code: <div class="status-card">
L10: code: <span class="status-label">상태</span>
L11: code: <strong>{{ state.loggedIn ? "로그인됨" : "로그아웃" }}</strong>
L12: code: <span class="status-desc">{{ state.statusMessage }}</span>
L13: code: </div>
L14: code: <div v-if="state.loggedIn && state.user" class="status-card">
L15: code: <span class="status-label">프로필</span>
L16: code: <strong>{{ state.user.nickname || "이름 없음" }}</strong>
L17: code: <span class="status-desc">{{ state.user.provider }} · {{ state.user.email || "이메일 없음" }}</span>
L18: code: </div>
L19: code: </div>
L20: blank line
L21: code: <div class="social-actions">
L22: code: <button class="btn primary social-btn kakao" @click="startLogin('kakao')">
L23: code: 카카오로 시작하기
L24: code: </button>
L25: code: <button class="btn primary social-btn naver" @click="startLogin('naver')">
L26: code: 네이버로 시작하기
L27: code: </button>
L28: code: <button v-if="state.loggedIn" class="btn ghost" @click="logout">로그아웃</button>
L29: code: </div>
L30: blank line
L31: code: <div v-if="state.error" class="alert error">
L32: code: <strong>로그인 실패</strong>
L33: code: <div>{{ state.error }}</div>
L34: code: </div>
L35: code: </section>
L36: code: </template>
L37: blank line
L38: code: <script setup lang="ts">
L39: import statement
L40: import statement
L41: blank line
L42: code: // [PATCH:social-login-oauth] social login demo page
L43: block start: type AuthUser = {
L44: code: id: string;
L45: code: provider: string;
L46: code: providerUserId: string;
L47: code: nickname: string;
L48: code: email: string;
L49: code: updatedAt: string;
L50: code: };
L51: blank line
L52: variable definition: const state = reactive<{
L53: code: loggedIn: boolean;
L54: code: user: AuthUser | null;
L55: code: statusMessage: string;
L56: code: error: string;
L57: block start: }>({
L58: code: loggedIn: false,
L59: code: user: null,
L60: code: statusMessage: "로그인 버튼을 눌러 시작하세요.",
L61: code: error: "",
L62: code: });
L63: blank line
L64: variable definition: const buildApiUrl = (path: string) => {
L65: code: if (!API_BASE) return path;
L66: code: return `${API_BASE}${path}`;
L67: code: };
L68: blank line
L69: variable definition: const loadMe = async () => {
L70: block start: try {
L71: variable definition: const res = await fetch(buildApiUrl("/api/auth/me"), {
L72: code: headers: { Accept: "application/json" },
L73: code: credentials: "include",
L74: code: });
L75: block start: if (!res.ok) {
L76: code: throw new Error("로그인 상태 조회 실패");
L77: block end
L78: variable definition: const data = (await res.json()) as { loggedIn: boolean; user?: AuthUser };
L79: code: state.loggedIn = Boolean(data.loggedIn);
L80: code: state.user = data.user ?? null;
L81: code: state.statusMessage = state.loggedIn
L82: code: ? "현재 로그인된 상태입니다."
L83: code: : "현재 로그아웃 상태입니다.";
L84: block start: } catch (error) {
L85: code: state.error = error instanceof Error ? error.message : "알 수 없는 오류";
L86: block end
L87: code: };
L88: blank line
L89: variable definition: const startLogin = (provider: "kakao" | "naver") => {
L90: variable definition: const redirect = `${window.location.origin}/demo/social-login`;
L91: code: window.location.href = buildApiUrl(
L92: code: `/api/auth/${provider}/login?redirect=${encodeURIComponent(redirect)}`
L93: code: );
L94: code: };
L95: blank line
L96: variable definition: const logout = async () => {
L97: code: state.error = "";
L98: block start: try {
L99: block start: await fetch(buildApiUrl("/api/auth/logout"), {
L100: code: method: "POST",
L101: code: headers: { Accept: "application/json" },
L102: code: credentials: "include",
L103: code: });
L104: code: state.loggedIn = false;
L105: code: state.user = null;
L106: code: state.statusMessage = "로그아웃 완료";
L107: block start: } catch (error) {
L108: code: state.error = error instanceof Error ? error.message : "로그아웃 실패";
L109: block end
L110: code: };
L111: blank line
L112: block start: onMounted(() => {
L113: variable definition: const params = new URLSearchParams(window.location.search);
L114: block start: if (params.get("login") === "failed") {
L115: code: state.error = params.get("reason") || "로그인 실패";
L116: block start: } else if (params.get("login") === "success") {
L117: code: state.statusMessage = "로그인 성공! 상태 정보를 갱신합니다.";
L118: block end
L119: code: void loadMe();
L120: code: });
L121: code: </script>
L122: blank line