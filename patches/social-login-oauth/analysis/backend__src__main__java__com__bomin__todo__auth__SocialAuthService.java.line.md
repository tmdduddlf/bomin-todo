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
L14: import statement
L15: blank line
L16: import statement
L17: import statement
L18: import statement
L19: import statement
L20: import statement
L21: import statement
L22: blank line
L23: annotation: @Service
L24: declaration: public class SocialAuthService {
L25: code: // [PATCH:social-login-oauth] auth service for social login and mock flow
L26: declaration: private static final String SESSION_USER_KEY = "AUTH_USER";
L27: declaration: private static final String STATE_PREFIX = "OAUTH_STATE_";
L28: declaration: private static final String REDIRECT_PREFIX = "OAUTH_REDIRECT_";
L29: blank line
L30: declaration: private final AuthProperties properties;
L31: declaration: private final SocialUserRepository repository;
L32: declaration: private final ObjectMapper objectMapper;
L33: declaration: private final RestTemplate restTemplate;
L34: blank line
L35: declaration: public SocialAuthService(
L36: code: AuthProperties properties,
L37: code: SocialUserRepository repository,
L38: code: ObjectMapper objectMapper,
L39: code: RestTemplateBuilder restTemplateBuilder
L40: block start: ) {
L41: code: this.properties = properties;
L42: code: this.repository = repository;
L43: code: this.objectMapper = objectMapper;
L44: code: this.restTemplate = restTemplateBuilder
L45: code: .setConnectTimeout(Duration.ofSeconds(5))
L46: code: .setReadTimeout(Duration.ofSeconds(5))
L47: code: .build();
L48: block end
L49: blank line
L50: declaration: public String startLogin(SocialProvider provider, String redirect, HttpSession session) {
L51: code: String safeRedirect = sanitizeRedirect(redirect).orElse(properties.getDefaultRedirect());
L52: block start: if (properties.getMock().isEnabled()) {
L53: code: SocialUser user = mockUser(provider);
L54: code: session.setAttribute(SESSION_USER_KEY, user);
L55: code: return appendQuery(safeRedirect, "login", "success", "provider", provider.name(), "mode", "mock");
L56: block end
L57: blank line
L58: code: AuthProperties.Provider config = getProviderConfig(provider);
L59: code: validateProvider(config);
L60: blank line
L61: code: String state = UUID.randomUUID().toString();
L62: code: session.setAttribute(stateKey(provider), state);
L63: code: session.setAttribute(redirectKey(provider), safeRedirect);
L64: blank line
L65: code: UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(config.getAuthUrl())
L66: code: .queryParam("response_type", "code")
L67: code: .queryParam("client_id", config.getClientId())
L68: code: .queryParam("redirect_uri", config.getRedirectUri())
L69: code: .queryParam("state", state);
L70: blank line
L71: block start: if (!config.getScope().isBlank()) {
L72: code: builder.queryParam("scope", config.getScope());
L73: block end
L74: blank line
L75: code: return builder.build(true).toUriString();
L76: block end
L77: blank line
L78: declaration: public SocialUser handleCallback(
L79: code: SocialProvider provider,
L80: code: String code,
L81: code: String state,
L82: code: HttpSession session
L83: block start: ) {
L84: code: String storedState = Optional.ofNullable(session.getAttribute(stateKey(provider)))
L85: code: .map(Object::toString)
L86: code: .orElse("");
L87: block start: if (storedState.isBlank() || !storedState.equals(state)) {
L88: code: throw new AuthException("state 검증 실패");
L89: block end
L90: blank line
L91: code: AuthProperties.Provider config = getProviderConfig(provider);
L92: code: validateProvider(config);
L93: blank line
L94: code: String accessToken = exchangeToken(provider, config, code, state);
L95: code: OAuthProfile profile = fetchProfile(provider, config, accessToken);
L96: code: SocialUser user = repository.upsert(provider, profile.providerUserId(), profile.nickname(), profile.email());
L97: code: session.setAttribute(SESSION_USER_KEY, user);
L98: code: session.removeAttribute(stateKey(provider));
L99: code: return user;
L100: block end
L101: blank line
L102: declaration: public Optional<SocialUser> getSessionUser(HttpSession session) {
L103: code: Object value = session.getAttribute(SESSION_USER_KEY);
L104: block start: if (value instanceof SocialUser user) {
L105: code: return Optional.of(user);
L106: block end
L107: code: return Optional.empty();
L108: block end
L109: blank line
L110: declaration: public void clearSession(HttpSession session) {
L111: code: session.invalidate();
L112: block end
L113: blank line
L114: declaration: public Optional<String> consumeRedirect(SocialProvider provider, HttpSession session) {
L115: code: Object value = session.getAttribute(redirectKey(provider));
L116: code: session.removeAttribute(redirectKey(provider));
L117: block start: if (value == null) {
L118: code: return Optional.empty();
L119: block end
L120: code: return Optional.of(value.toString());
L121: block end
L122: blank line
L123: declaration: public Optional<String> sanitizeRedirect(String redirect) {
L124: block start: if (redirect == null || redirect.isBlank()) {
L125: code: return Optional.empty();
L126: block end
L127: block start: if (redirect.startsWith("/")) {
L128: code: return Optional.of(redirect);
L129: block end
L130: code: List<String> allowed = properties.getAllowedRedirects();
L131: block start: if (allowed != null) {
L132: block start: for (String entry : allowed) {
L133: block start: if (!entry.isBlank() && redirect.startsWith(entry)) {
L134: code: return Optional.of(redirect);
L135: block end
L136: block end
L137: block end
L138: code: return Optional.empty();
L139: block end
L140: blank line
L141: declaration: private SocialUser mockUser(SocialProvider provider) {
L142: code: String providerUserId = "mock-" + provider.name().toLowerCase() + "-user";
L143: code: String nickname = provider == SocialProvider.KAKAO ? "카카오 목 사용자" : "네이버 목 사용자";
L144: code: String email = provider == SocialProvider.KAKAO ? "mock-kakao@example.com" : "mock-naver@example.com";
L145: code: return repository.upsert(provider, providerUserId, nickname, email);
L146: block end
L147: blank line
L148: declaration: private AuthProperties.Provider getProviderConfig(SocialProvider provider) {
L149: code: return provider == SocialProvider.KAKAO ? properties.getKakao() : properties.getNaver();
L150: block end
L151: blank line
L152: declaration: private void validateProvider(AuthProperties.Provider provider) {
L153: code: if (provider.getClientId().isBlank()
L154: code: || provider.getClientSecret().isBlank()
L155: code: || provider.getRedirectUri().isBlank()
L156: code: || provider.getAuthUrl().isBlank()
L157: code: || provider.getTokenUrl().isBlank()
L158: block start: || provider.getUserInfoUrl().isBlank()) {
L159: code: throw new AuthException("OAuth 설정이 누락되었습니다");
L160: block end
L161: block end
L162: blank line
L163: declaration: private String exchangeToken(SocialProvider provider, AuthProperties.Provider config, String code, String state) {
L164: code: MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
L165: code: form.add("grant_type", "authorization_code");
L166: code: form.add("client_id", config.getClientId());
L167: code: form.add("client_secret", config.getClientSecret());
L168: code: form.add("redirect_uri", config.getRedirectUri());
L169: code: form.add("code", code);
L170: block start: if (provider == SocialProvider.NAVER) {
L171: code: form.add("state", state);
L172: block end
L173: blank line
L174: code: HttpHeaders headers = new HttpHeaders();
L175: code: headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
L176: blank line
L177: code: HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);
L178: code: String response = restTemplate.postForObject(config.getTokenUrl(), request, String.class);
L179: code: Map<String, Object> payload = parseJsonMap(response);
L180: code: Object token = payload.get("access_token");
L181: block start: if (token == null) {
L182: code: throw new AuthException("토큰 응답에 access_token이 없습니다");
L183: block end
L184: code: return token.toString();
L185: block end
L186: blank line
L187: declaration: private OAuthProfile fetchProfile(SocialProvider provider, AuthProperties.Provider config, String accessToken) {
L188: code: HttpHeaders headers = new HttpHeaders();
L189: code: headers.set("Authorization", "Bearer " + accessToken);
L190: code: HttpEntity<Void> request = new HttpEntity<>(headers);
L191: code: String response = restTemplate.exchange(
L192: code: config.getUserInfoUrl(),
L193: code: org.springframework.http.HttpMethod.GET,
L194: code: request,
L195: code: String.class
L196: code: ).getBody();
L197: code: Map<String, Object> payload = parseJsonMap(response);
L198: blank line
L199: block start: if (provider == SocialProvider.KAKAO) {
L200: code: Object id = payload.get("id");
L201: code: Map<String, Object> account = asMap(payload.get("kakao_account"));
L202: code: Map<String, Object> properties = asMap(payload.get("properties"));
L203: code: String nickname = asString(properties.get("nickname"));
L204: code: String email = asString(account.get("email"));
L205: block start: if (id == null) {
L206: code: throw new AuthException("카카오 사용자 id를 찾을 수 없습니다");
L207: block end
L208: code: return new OAuthProfile(id.toString(), nickname, email);
L209: block end
L210: blank line
L211: code: Map<String, Object> responseMap = asMap(payload.get("response"));
L212: code: Object id = responseMap.get("id");
L213: code: String nickname = asString(responseMap.get("nickname"));
L214: code: String email = asString(responseMap.get("email"));
L215: block start: if (id == null) {
L216: code: throw new AuthException("네이버 사용자 id를 찾을 수 없습니다");
L217: block end
L218: code: return new OAuthProfile(id.toString(), nickname, email);
L219: block end
L220: blank line
L221: declaration: private Map<String, Object> parseJsonMap(String body) {
L222: block start: if (body == null || body.isBlank()) {
L223: code: throw new AuthException("OAuth 응답이 비어 있습니다");
L224: block end
L225: block start: try {
L226: code: return objectMapper.readValue(body, new TypeReference<>() {});
L227: block start: } catch (Exception ex) {
L228: code: throw new AuthException("OAuth 응답 파싱 실패");
L229: block end
L230: block end
L231: blank line
L232: declaration: private Map<String, Object> asMap(Object value) {
L233: block start: if (value instanceof Map<?, ?> map) {
L234: annotation: @SuppressWarnings("unchecked")
L235: code: Map<String, Object> cast = (Map<String, Object>) map;
L236: code: return cast;
L237: block end
L238: code: return Map.of();
L239: block end
L240: blank line
L241: declaration: private String asString(Object value) {
L242: code: return value == null ? "" : value.toString();
L243: block end
L244: blank line
L245: declaration: private String stateKey(SocialProvider provider) {
L246: code: return STATE_PREFIX + provider.name();
L247: block end
L248: blank line
L249: declaration: private String redirectKey(SocialProvider provider) {
L250: code: return REDIRECT_PREFIX + provider.name();
L251: block end
L252: blank line
L253: declaration: private String appendQuery(String base, String... pairs) {
L254: code: UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(base);
L255: block start: for (int i = 0; i + 1 < pairs.length; i += 2) {
L256: code: builder.queryParam(pairs[i], pairs[i + 1]);
L257: block end
L258: code: URI uri = builder.build(true).toUri();
L259: code: return uri.toString();
L260: block end
L261: blank line
L262: declaration: private record OAuthProfile(String providerUserId, String nickname, String email) {}
L263: block end
L264: blank line