L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: blank line
L6: annotation: @Component
L7: annotation: @ConfigurationProperties(prefix = "llm.proxy")
L8: declaration: public class LlmProxyProperties {
L9: code: // [PATCH:continue-llm-proxy] configuration for LLM proxy streaming
L10: declaration: private final Upstream upstream = new Upstream();
L11: declaration: private final Auth auth = new Auth();
L12: declaration: private final Mock mock = new Mock();
L13: declaration: private final Timeout timeout = new Timeout();
L14: blank line
L15: declaration: public Upstream getUpstream() {
L16: code: return upstream;
L17: block end
L18: blank line
L19: declaration: public Auth getAuth() {
L20: code: return auth;
L21: block end
L22: blank line
L23: declaration: public Mock getMock() {
L24: code: return mock;
L25: block end
L26: blank line
L27: declaration: public Timeout getTimeout() {
L28: code: return timeout;
L29: block end
L30: blank line
L31: declaration: public static class Upstream {
L32: declaration: private String baseUrl = "";
L33: declaration: private String chatPath = "/v1/chat/completions";
L34: declaration: private String apiKey = "";
L35: declaration: private String model = "gpt-oss-120b";
L36: blank line
L37: declaration: public String getBaseUrl() {
L38: code: return baseUrl;
L39: block end
L40: blank line
L41: declaration: public void setBaseUrl(String baseUrl) {
L42: code: this.baseUrl = baseUrl;
L43: block end
L44: blank line
L45: declaration: public String getChatPath() {
L46: code: return chatPath;
L47: block end
L48: blank line
L49: declaration: public void setChatPath(String chatPath) {
L50: code: this.chatPath = chatPath;
L51: block end
L52: blank line
L53: declaration: public String getApiKey() {
L54: code: return apiKey;
L55: block end
L56: blank line
L57: declaration: public void setApiKey(String apiKey) {
L58: code: this.apiKey = apiKey;
L59: block end
L60: blank line
L61: declaration: public String getModel() {
L62: code: return model;
L63: block end
L64: blank line
L65: declaration: public void setModel(String model) {
L66: code: this.model = model;
L67: block end
L68: block end
L69: blank line
L70: declaration: public static class Auth {
L71: declaration: private boolean enabled = false;
L72: declaration: private String apiKey = "";
L73: blank line
L74: declaration: public boolean isEnabled() {
L75: code: return enabled;
L76: block end
L77: blank line
L78: declaration: public void setEnabled(boolean enabled) {
L79: code: this.enabled = enabled;
L80: block end
L81: blank line
L82: declaration: public String getApiKey() {
L83: code: return apiKey;
L84: block end
L85: blank line
L86: declaration: public void setApiKey(String apiKey) {
L87: code: this.apiKey = apiKey;
L88: block end
L89: block end
L90: blank line
L91: declaration: public static class Mock {
L92: declaration: private boolean enabled = false;
L93: declaration: private long tokenIntervalMs = 120;
L94: blank line
L95: declaration: public boolean isEnabled() {
L96: code: return enabled;
L97: block end
L98: blank line
L99: declaration: public void setEnabled(boolean enabled) {
L100: code: this.enabled = enabled;
L101: block end
L102: blank line
L103: declaration: public long getTokenIntervalMs() {
L104: code: return tokenIntervalMs;
L105: block end
L106: blank line
L107: declaration: public void setTokenIntervalMs(long tokenIntervalMs) {
L108: code: this.tokenIntervalMs = tokenIntervalMs;
L109: block end
L110: block end
L111: blank line
L112: declaration: public static class Timeout {
L113: declaration: private long connectMs = 5000;
L114: declaration: private long readMs = 30000;
L115: blank line
L116: declaration: public long getConnectMs() {
L117: code: return connectMs;
L118: block end
L119: blank line
L120: declaration: public void setConnectMs(long connectMs) {
L121: code: this.connectMs = connectMs;
L122: block end
L123: blank line
L124: declaration: public long getReadMs() {
L125: code: return readMs;
L126: block end
L127: blank line
L128: declaration: public void setReadMs(long readMs) {
L129: code: this.readMs = readMs;
L130: block end
L131: block end
L132: block end
L133: blank line