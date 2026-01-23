L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: blank line
L6: import statement
L7: import statement
L8: blank line
L9: annotation: @Component
L10: annotation: @ConfigurationProperties(prefix = "auth")
L11: declaration: public class AuthProperties {
L12: code: // [PATCH:social-login-oauth] auth configuration for social login flow
L13: declaration: private final Mock mock = new Mock();
L14: declaration: private final Provider kakao = new Provider();
L15: declaration: private final Provider naver = new Provider();
L16: declaration: private List<String> allowedRedirects = new ArrayList<>();
L17: declaration: private String defaultRedirect = "/";
L18: blank line
L19: declaration: public Mock getMock() {
L20: code: return mock;
L21: block end
L22: blank line
L23: declaration: public Provider getKakao() {
L24: code: return kakao;
L25: block end
L26: blank line
L27: declaration: public Provider getNaver() {
L28: code: return naver;
L29: block end
L30: blank line
L31: declaration: public List<String> getAllowedRedirects() {
L32: code: return allowedRedirects;
L33: block end
L34: blank line
L35: declaration: public void setAllowedRedirects(List<String> allowedRedirects) {
L36: code: this.allowedRedirects = allowedRedirects;
L37: block end
L38: blank line
L39: declaration: public String getDefaultRedirect() {
L40: code: return defaultRedirect;
L41: block end
L42: blank line
L43: declaration: public void setDefaultRedirect(String defaultRedirect) {
L44: code: this.defaultRedirect = defaultRedirect;
L45: block end
L46: blank line
L47: declaration: public static class Mock {
L48: declaration: private boolean enabled = false;
L49: blank line
L50: declaration: public boolean isEnabled() {
L51: code: return enabled;
L52: block end
L53: blank line
L54: declaration: public void setEnabled(boolean enabled) {
L55: code: this.enabled = enabled;
L56: block end
L57: block end
L58: blank line
L59: declaration: public static class Provider {
L60: declaration: private String clientId = "";
L61: declaration: private String clientSecret = "";
L62: declaration: private String redirectUri = "";
L63: declaration: private String authUrl = "";
L64: declaration: private String tokenUrl = "";
L65: declaration: private String userInfoUrl = "";
L66: declaration: private String scope = "";
L67: blank line
L68: declaration: public String getClientId() {
L69: code: return clientId;
L70: block end
L71: blank line
L72: declaration: public void setClientId(String clientId) {
L73: code: this.clientId = clientId;
L74: block end
L75: blank line
L76: declaration: public String getClientSecret() {
L77: code: return clientSecret;
L78: block end
L79: blank line
L80: declaration: public void setClientSecret(String clientSecret) {
L81: code: this.clientSecret = clientSecret;
L82: block end
L83: blank line
L84: declaration: public String getRedirectUri() {
L85: code: return redirectUri;
L86: block end
L87: blank line
L88: declaration: public void setRedirectUri(String redirectUri) {
L89: code: this.redirectUri = redirectUri;
L90: block end
L91: blank line
L92: declaration: public String getAuthUrl() {
L93: code: return authUrl;
L94: block end
L95: blank line
L96: declaration: public void setAuthUrl(String authUrl) {
L97: code: this.authUrl = authUrl;
L98: block end
L99: blank line
L100: declaration: public String getTokenUrl() {
L101: code: return tokenUrl;
L102: block end
L103: blank line
L104: declaration: public void setTokenUrl(String tokenUrl) {
L105: code: this.tokenUrl = tokenUrl;
L106: block end
L107: blank line
L108: declaration: public String getUserInfoUrl() {
L109: code: return userInfoUrl;
L110: block end
L111: blank line
L112: declaration: public void setUserInfoUrl(String userInfoUrl) {
L113: code: this.userInfoUrl = userInfoUrl;
L114: block end
L115: blank line
L116: declaration: public String getScope() {
L117: code: return scope;
L118: block end
L119: blank line
L120: declaration: public void setScope(String scope) {
L121: code: this.scope = scope;
L122: block end
L123: block end
L124: block end
L125: blank line