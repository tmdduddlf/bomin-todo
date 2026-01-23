L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: blank line
L6: declaration: public class SocialUser {
L7: code: // [PATCH:social-login-oauth] minimal social user model for session/auth
L8: declaration: private final String id;
L9: declaration: private final SocialProvider provider;
L10: declaration: private final String providerUserId;
L11: declaration: private String nickname;
L12: declaration: private String email;
L13: declaration: private final Instant createdAt;
L14: declaration: private Instant updatedAt;
L15: blank line
L16: declaration: public SocialUser(SocialProvider provider, String providerUserId) {
L17: code: this.id = UUID.randomUUID().toString();
L18: code: this.provider = provider;
L19: code: this.providerUserId = providerUserId;
L20: code: this.createdAt = Instant.now();
L21: code: this.updatedAt = this.createdAt;
L22: block end
L23: blank line
L24: declaration: public String getId() {
L25: code: return id;
L26: block end
L27: blank line
L28: declaration: public SocialProvider getProvider() {
L29: code: return provider;
L30: block end
L31: blank line
L32: declaration: public String getProviderUserId() {
L33: code: return providerUserId;
L34: block end
L35: blank line
L36: declaration: public String getNickname() {
L37: code: return nickname;
L38: block end
L39: blank line
L40: declaration: public void setNickname(String nickname) {
L41: code: this.nickname = nickname;
L42: code: this.updatedAt = Instant.now();
L43: block end
L44: blank line
L45: declaration: public String getEmail() {
L46: code: return email;
L47: block end
L48: blank line
L49: declaration: public void setEmail(String email) {
L50: code: this.email = email;
L51: code: this.updatedAt = Instant.now();
L52: block end
L53: blank line
L54: declaration: public Instant getCreatedAt() {
L55: code: return createdAt;
L56: block end
L57: blank line
L58: declaration: public Instant getUpdatedAt() {
L59: code: return updatedAt;
L60: block end
L61: block end
L62: blank line