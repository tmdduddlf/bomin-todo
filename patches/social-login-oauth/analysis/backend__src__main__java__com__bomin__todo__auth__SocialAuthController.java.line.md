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
L13: blank line
L14: import statement
L15: import statement
L16: blank line
L17: annotation: @RestController
L18: annotation: @RequestMapping("/api/auth")
L19: declaration: public class SocialAuthController {
L20: code: // [PATCH:social-login-oauth] social login endpoints with mock fallback
L21: declaration: private final SocialAuthService authService;
L22: declaration: private final AuthProperties properties;
L23: blank line
L24: declaration: public SocialAuthController(SocialAuthService authService, AuthProperties properties) {
L25: code: this.authService = authService;
L26: code: this.properties = properties;
L27: block end
L28: blank line
L29: annotation: @GetMapping("/{provider}/login")
L30: declaration: public ResponseEntity<Void> login(
L31: annotation: @PathVariable String provider,
L32: annotation: @RequestParam(name = "redirect", required = false) String redirect,
L33: code: HttpSession session
L34: block start: ) {
L35: block start: try {
L36: code: SocialProvider resolved = SocialProvider.from(provider);
L37: code: String next = authService.startLogin(resolved, redirect, session);
L38: code: return ResponseEntity.status(302)
L39: code: .header(HttpHeaders.LOCATION, next)
L40: code: .build();
L41: block start: } catch (IllegalArgumentException ex) {
L42: code: return ResponseEntity.badRequest().build();
L43: block start: } catch (AuthException ex) {
L44: code: String fallback = authService.sanitizeRedirect(redirect)
L45: code: .orElse(properties.getDefaultRedirect());
L46: code: return ResponseEntity.status(302)
L47: code: .header(HttpHeaders.LOCATION, appendQuery(fallback, "login", "failed", "reason", ex.getMessage()))
L48: code: .build();
L49: block end
L50: block end
L51: blank line
L52: annotation: @GetMapping("/{provider}/callback")
L53: declaration: public ResponseEntity<Void> callback(
L54: annotation: @PathVariable String provider,
L55: annotation: @RequestParam(name = "code", required = false) String code,
L56: annotation: @RequestParam(name = "state", required = false) String state,
L57: annotation: @RequestParam(name = "error", required = false) String error,
L58: code: HttpSession session
L59: block start: ) {
L60: code: SocialProvider resolved;
L61: block start: try {
L62: code: resolved = SocialProvider.from(provider);
L63: block start: } catch (IllegalArgumentException ex) {
L64: code: return ResponseEntity.badRequest().build();
L65: block end
L66: code: String redirect = authService.consumeRedirect(resolved, session)
L67: code: .orElse(properties.getDefaultRedirect());
L68: blank line
L69: block start: if (error != null && !error.isBlank()) {
L70: code: return ResponseEntity.status(302)
L71: code: .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "failed", "reason", error))
L72: code: .build();
L73: block end
L74: blank line
L75: block start: if (code == null || code.isBlank() || state == null || state.isBlank()) {
L76: code: return ResponseEntity.status(302)
L77: code: .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "failed", "reason", "invalid_callback"))
L78: code: .build();
L79: block end
L80: blank line
L81: block start: try {
L82: code: authService.handleCallback(resolved, code, state, session);
L83: code: return ResponseEntity.status(302)
L84: code: .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "success", "provider", resolved.name()))
L85: code: .build();
L86: block start: } catch (AuthException ex) {
L87: code: return ResponseEntity.status(302)
L88: code: .header(HttpHeaders.LOCATION, appendQuery(redirect, "login", "failed", "reason", ex.getMessage()))
L89: code: .build();
L90: block end
L91: block end
L92: blank line
L93: annotation: @GetMapping("/me")
L94: declaration: public Map<String, Object> me(HttpSession session) {
L95: code: Optional<SocialUser> user = authService.getSessionUser(session);
L96: block start: if (user.isEmpty()) {
L97: code: return Map.of("loggedIn", false);
L98: block end
L99: code: SocialUser value = user.get();
L100: code: String nickname = value.getNickname() == null ? "" : value.getNickname();
L101: code: String email = value.getEmail() == null ? "" : value.getEmail();
L102: code: return Map.of(
L103: code: "loggedIn", true,
L104: code: "user", Map.of(
L105: code: "id", value.getId(),
L106: code: "provider", value.getProvider().name(),
L107: code: "providerUserId", value.getProviderUserId(),
L108: code: "nickname", nickname,
L109: code: "email", email,
L110: code: "updatedAt", value.getUpdatedAt().toString()
L111: code: )
L112: code: );
L113: block end
L114: blank line
L115: annotation: @PostMapping("/logout")
L116: declaration: public Map<String, Object> logout(HttpSession session) {
L117: code: authService.clearSession(session);
L118: code: return Map.of("loggedIn", false);
L119: block end
L120: blank line
L121: declaration: private String appendQuery(String base, String key, String value, String key2, String value2) {
L122: code: return UriComponentsBuilder.fromUriString(base)
L123: code: .queryParam(key, value)
L124: code: .queryParam(key2, value2)
L125: code: .build(true)
L126: code: .toUriString();
L127: block end
L128: block end
L129: blank line