L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: import statement
L6: blank line
L7: annotation: @Configuration
L8: declaration: public class WebConfig implements WebMvcConfigurer {
L9: annotation: @Override
L10: declaration: public void addCorsMappings(CorsRegistry registry) {
L11: code: registry.addMapping("/api/**")
L12: code: .allowedOriginPatterns(
L13: code: "http://localhost:*",
L14: code: "http://127.0.0.1:*",
L15: code: "http://172.28.*.*:*",
L16: code: "http://100.*.*.*:*")
L17: code: .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
L18: code: .allowedHeaders("*")
L19: code: .allowCredentials(false);
L20: code: // [PATCH:continue-llm-proxy] allow browser demo to call OpenAI-compatible endpoint
L21: code: registry.addMapping("/v1/**")
L22: code: .allowedOriginPatterns(
L23: code: "http://localhost:*",
L24: code: "http://127.0.0.1:*",
L25: code: "http://172.28.*.*:*",
L26: code: "http://100.*.*.*:*")
L27: code: .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
L28: code: .allowedHeaders("*")
L29: code: .allowCredentials(false);
L30: code: // [PATCH:insurance-premium-period-sheet] allow patchbook UI to call patchbook API
L31: code: registry.addMapping("/__patchbook/**")
L32: code: .allowedOriginPatterns("*")
L33: code: .allowedMethods("GET")
L34: code: .allowedHeaders("*")
L35: code: .allowCredentials(false);
L36: block end
L37: block end
L38: blank line