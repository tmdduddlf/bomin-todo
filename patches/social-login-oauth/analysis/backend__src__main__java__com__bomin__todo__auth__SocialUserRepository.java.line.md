L1: package declaration
L2: blank line
L3: import statement
L4: blank line
L5: import statement
L6: import statement
L7: import statement
L8: blank line
L9: annotation: @Repository
L10: declaration: public class SocialUserRepository {
L11: code: // [PATCH:social-login-oauth] in-memory repository for social users
L12: declaration: private final Map<String, SocialUser> store = new ConcurrentHashMap<>();
L13: blank line
L14: declaration: public SocialUser upsert(SocialProvider provider, String providerUserId, String nickname, String email) {
L15: code: String key = toKey(provider, providerUserId);
L16: code: SocialUser user = store.computeIfAbsent(key, k -> new SocialUser(provider, providerUserId));
L17: block start: if (nickname != null && !nickname.isBlank()) {
L18: code: user.setNickname(nickname);
L19: block end
L20: block start: if (email != null && !email.isBlank()) {
L21: code: user.setEmail(email);
L22: block end
L23: code: return user;
L24: block end
L25: blank line
L26: declaration: public Optional<SocialUser> findByProvider(SocialProvider provider, String providerUserId) {
L27: code: return Optional.ofNullable(store.get(toKey(provider, providerUserId)));
L28: block end
L29: blank line
L30: declaration: private String toKey(SocialProvider provider, String providerUserId) {
L31: code: return provider.name() + ":" + providerUserId;
L32: block end
L33: block end
L34: blank line