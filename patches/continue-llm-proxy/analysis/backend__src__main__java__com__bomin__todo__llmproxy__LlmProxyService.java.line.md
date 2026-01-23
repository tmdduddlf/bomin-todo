L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: import statement
L6: import statement
L7: import statement
L8: blank line
L9: import statement
L10: import statement
L11: import statement
L12: import statement
L13: import statement
L14: import statement
L15: import statement
L16: import statement
L17: import statement
L18: import statement
L19: import statement
L20: import statement
L21: import statement
L22: import statement
L23: import statement
L24: blank line
L25: annotation: @Service
L26: declaration: public class LlmProxyService {
L27: code: // [PATCH:continue-llm-proxy] relay streaming responses from upstream LLM
L28: declaration: private static final String DONE_SIGNAL = "[DONE]";
L29: blank line
L30: declaration: private final LlmProxyProperties properties;
L31: declaration: private final ObjectMapper objectMapper;
L32: declaration: private final HttpClient httpClient;
L33: blank line
L34: declaration: public LlmProxyService(LlmProxyProperties properties, ObjectMapper objectMapper) {
L35: code: this.properties = properties;
L36: code: this.objectMapper = objectMapper;
L37: code: this.httpClient = HttpClient.newBuilder()
L38: code: .connectTimeout(Duration.ofMillis(properties.getTimeout().getConnectMs()))
L39: code: .build();
L40: block end
L41: blank line
L42: declaration: public void streamOpenAi(ChatCompletionRequest request, OutputStream outputStream) {
L43: code: ChatCompletionRequest payload = normalizeChatRequest(request);
L44: code: streamUpstream(payload, outputStream, true);
L45: block end
L46: blank line
L47: declaration: public void streamContinue(ContinueChatRequest request, OutputStream outputStream) {
L48: code: ChatCompletionRequest payload = normalizeContinueRequest(request);
L49: code: streamUpstream(payload, outputStream, false);
L50: block end
L51: blank line
L52: declaration: private ChatCompletionRequest normalizeChatRequest(ChatCompletionRequest request) {
L53: code: String model = request.model();
L54: block start: if (model == null || model.isBlank()) {
L55: code: model = properties.getUpstream().getModel();
L56: block end
L57: code: Boolean stream = request.stream();
L58: block start: if (stream == null) {
L59: code: stream = true;
L60: block end
L61: code: List<ChatMessage> messages = request.messages();
L62: block start: if (messages == null) {
L63: code: messages = List.of(new ChatMessage("user", ""));
L64: block end
L65: code: return new ChatCompletionRequest(model, messages, stream, request.temperature());
L66: block end
L67: blank line
L68: declaration: private ChatCompletionRequest normalizeContinueRequest(ContinueChatRequest request) {
L69: code: String prompt = request.prompt() == null ? "" : request.prompt();
L70: code: String model = request.model();
L71: block start: if (model == null || model.isBlank()) {
L72: code: model = properties.getUpstream().getModel();
L73: block end
L74: code: List<ChatMessage> messages = List.of(new ChatMessage("user", prompt));
L75: code: Boolean stream = request.stream();
L76: block start: if (stream == null) {
L77: code: stream = true;
L78: block end
L79: code: return new ChatCompletionRequest(model, messages, stream, null);
L80: block end
L81: blank line
L82: declaration: private void streamUpstream(ChatCompletionRequest payload, OutputStream outputStream, boolean openAiMode) {
L83: block start: if (properties.getMock().isEnabled()) {
L84: code: streamMock(outputStream, openAiMode);
L85: code: return;
L86: block end
L87: blank line
L88: code: String baseUrl = properties.getUpstream().getBaseUrl();
L89: block start: if (baseUrl == null || baseUrl.isBlank()) {
L90: code: streamMockOrError(outputStream, "upstream baseUrl missing", openAiMode);
L91: code: return;
L92: block end
L93: blank line
L94: code: HttpRequest request = buildRequest(payload);
L95: block start: try {
L96: code: HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
L97: block start: if (response.statusCode() >= 400) {
L98: code: streamMockOrError(outputStream, "upstream error", openAiMode);
L99: code: return;
L100: block end
L101: code: relayStream(response.body(), outputStream);
L102: block start: } catch (Exception ex) {
L103: code: streamMockOrError(outputStream, "upstream request failed", openAiMode);
L104: block end
L105: block end
L106: blank line
L107: declaration: private HttpRequest buildRequest(ChatCompletionRequest payload) {
L108: code: String baseUrl = properties.getUpstream().getBaseUrl();
L109: code: String path = properties.getUpstream().getChatPath();
L110: code: String target = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
L111: code: String fullPath = path.startsWith("/") ? path : "/" + path;
L112: blank line
L113: code: HttpRequest.Builder builder = HttpRequest.newBuilder()
L114: code: .uri(URI.create(target + fullPath))
L115: code: .timeout(Duration.ofMillis(properties.getTimeout().getReadMs()))
L116: code: .header("Content-Type", "application/json")
L117: code: .header("Accept", "text/event-stream");
L118: blank line
L119: code: String apiKey = properties.getUpstream().getApiKey();
L120: block start: if (apiKey != null && !apiKey.isBlank()) {
L121: code: builder.header("Authorization", "Bearer " + apiKey);
L122: block end
L123: blank line
L124: code: String json = "{}";
L125: block start: try {
L126: code: json = objectMapper.writeValueAsString(payload);
L127: block start: } catch (Exception ignored) {
L128: block end
L129: blank line
L130: code: return builder.POST(HttpRequest.BodyPublishers.ofString(json)).build();
L131: block end
L132: blank line
L133: declaration: private void relayStream(InputStream inputStream, OutputStream outputStream) {
L134: code: try (
L135: code: BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
L136: code: BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))
L137: block start: ) {
L138: code: String line;
L139: code: boolean doneSent = false;
L140: block start: while ((line = reader.readLine()) != null) {
L141: block start: if (line.isBlank()) {
L142: code: continue;
L143: block end
L144: code: String payload = line.startsWith("data:") ? line.substring(5).trim() : line.trim();
L145: block start: if (payload.isBlank()) {
L146: code: continue;
L147: block end
L148: block start: if (DONE_SIGNAL.equals(payload)) {
L149: code: writeSse(writer, DONE_SIGNAL);
L150: code: doneSent = true;
L151: code: break;
L152: block end
L153: code: writeSse(writer, payload);
L154: block end
L155: block start: if (!doneSent) {
L156: code: writeSse(writer, DONE_SIGNAL);
L157: block end
L158: block start: } catch (Exception ignored) {
L159: block end
L160: block end
L161: blank line
L162: declaration: private void streamMockOrError(OutputStream outputStream, String message, boolean openAiMode) {
L163: block start: if (properties.getMock().isEnabled()) {
L164: code: streamMock(outputStream, openAiMode);
L165: code: return;
L166: block end
L167: block start: try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
L168: code: writeSse(writer, objectMapper.writeValueAsString(Map.of("error", message)));
L169: code: writeSse(writer, DONE_SIGNAL);
L170: block start: } catch (Exception ignored) {
L171: block end
L172: block end
L173: blank line
L174: declaration: private void streamMock(OutputStream outputStream, boolean openAiMode) {
L175: code: String sentence = "Mock streaming response from gpt-oss-120b";
L176: code: String[] parts = sentence.split(" ");
L177: code: List<String> tokens = new ArrayList<>();
L178: block start: for (String part : parts) {
L179: code: tokens.add(part + " ");
L180: block end
L181: blank line
L182: block start: try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
L183: block start: for (String token : tokens) {
L184: code: String payload = openAiMode
L185: code: ? buildOpenAiDelta(token)
L186: code: : token;
L187: code: writeSse(writer, payload);
L188: code: Thread.sleep(Math.max(60, properties.getMock().getTokenIntervalMs()));
L189: block end
L190: code: writeSse(writer, DONE_SIGNAL);
L191: block start: } catch (Exception ignored) {
L192: block end
L193: block end
L194: blank line
L195: declaration: private String buildOpenAiDelta(String token) {
L196: block start: try {
L197: code: return objectMapper.writeValueAsString(
L198: code: Map.of(
L199: code: "choices",
L200: code: List.of(
L201: code: Map.of(
L202: code: "delta",
L203: code: Map.of("content", token)
L204: code: )
L205: code: )
L206: code: )
L207: code: );
L208: block start: } catch (Exception ex) {
L209: code: return token;
L210: block end
L211: block end
L212: blank line
L213: declaration: private void writeSse(BufferedWriter writer, String payload) throws Exception {
L214: code: writer.write("data: " + payload);
L215: code: writer.write("\n\n");
L216: code: writer.flush();
L217: block end
L218: block end
L219: blank line