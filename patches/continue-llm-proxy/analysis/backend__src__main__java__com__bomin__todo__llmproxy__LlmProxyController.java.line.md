L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: import statement
L6: import statement
L7: import statement
L8: import statement
L9: import statement
L10: import statement
L11: import statement
L12: import statement
L13: import statement
L14: blank line
L15: annotation: @RestController
L16: declaration: public class LlmProxyController {
L17: code: // [PATCH:continue-llm-proxy] controller for Continue/OpenAI-compatible streaming
L18: declaration: private final LlmProxyService service;
L19: declaration: private final LlmProxyProperties properties;
L20: blank line
L21: declaration: public LlmProxyController(LlmProxyService service, LlmProxyProperties properties) {
L22: code: this.service = service;
L23: code: this.properties = properties;
L24: block end
L25: blank line
L26: annotation: @PostMapping(path = "/v1/chat/completions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
L27: declaration: public ResponseEntity<StreamingResponseBody> openAiStream(
L28: annotation: @RequestBody ChatCompletionRequest request,
L29: code: HttpServletRequest httpRequest
L30: block start: ) {
L31: block start: if (!isAuthorized(httpRequest)) {
L32: code: return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
L33: block end
L34: code: StreamingResponseBody body = outputStream -> service.streamOpenAi(request, outputStream);
L35: code: return ResponseEntity.ok()
L36: code: .header(HttpHeaders.CACHE_CONTROL, "no-cache")
L37: code: .contentType(MediaType.TEXT_EVENT_STREAM)
L38: code: .body(body);
L39: block end
L40: blank line
L41: annotation: @PostMapping(path = "/api/continue/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
L42: declaration: public ResponseEntity<StreamingResponseBody> continueStream(
L43: annotation: @RequestBody ContinueChatRequest request,
L44: code: HttpServletRequest httpRequest
L45: block start: ) {
L46: block start: if (!isAuthorized(httpRequest)) {
L47: code: return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
L48: block end
L49: code: StreamingResponseBody body = outputStream -> service.streamContinue(request, outputStream);
L50: code: return ResponseEntity.ok()
L51: code: .header(HttpHeaders.CACHE_CONTROL, "no-cache")
L52: code: .contentType(MediaType.TEXT_EVENT_STREAM)
L53: code: .body(body);
L54: block end
L55: blank line
L56: declaration: private boolean isAuthorized(HttpServletRequest request) {
L57: block start: if (!properties.getAuth().isEnabled()) {
L58: code: return true;
L59: block end
L60: code: String expected = properties.getAuth().getApiKey();
L61: block start: if (expected == null || expected.isBlank()) {
L62: code: return false;
L63: block end
L64: code: String actual = request.getHeader("X-API-KEY");
L65: code: return expected.equals(actual);
L66: block end
L67: block end
L68: blank line