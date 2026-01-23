L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: import statement
L6: import statement
L7: import statement
L8: import statement
L9: blank line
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
L22: blank line
L23: annotation: @Service
L24: declaration: public class PatchbookService {
L25: code: // [PATCH:insurance-premium-period-sheet] read patch artifacts for closed-network handoff
L26: declaration: private final PatchbookProperties properties;
L27: declaration: private final ObjectMapper objectMapper;
L28: blank line
L29: declaration: public PatchbookService(PatchbookProperties properties, ObjectMapper objectMapper) {
L30: code: this.properties = properties;
L31: code: this.objectMapper = objectMapper;
L32: block end
L33: blank line
L34: declaration: public List<PatchbookListItem> listPatches() throws IOException {
L35: code: Path root = Path.of(properties.getRoot());
L36: block start: if (!Files.exists(root)) {
L37: code: return Collections.emptyList();
L38: block end
L39: blank line
L40: block start: try (Stream<Path> paths = Files.list(root)) {
L41: code: return paths
L42: code: .filter(Files::isDirectory)
L43: code: .map(this::readListItem)
L44: code: .flatMap(Optional::stream)
L45: code: .sorted(Comparator.comparing(PatchbookListItem::getDate, Comparator.nullsLast(String::compareTo)).reversed())
L46: code: .collect(Collectors.toList());
L47: block end
L48: block end
L49: blank line
L50: declaration: public PatchbookDetailResponse getDetail(String slug) throws IOException {
L51: code: Path base = Path.of(properties.getRoot()).resolve(slug);
L52: code: Map<String, Object> manifest = readManifest(base);
L53: code: String summary = readOptional(base.resolve("SUMMARY.md"));
L54: code: String applyGuide = readOptional(base.resolve("APPLY_GUIDE.md"));
L55: code: String fileList = readOptional(base.resolve("FILELIST.md"));
L56: code: String diff = readOptional(base.resolve("DIFF.patch"));
L57: code: List<PatchbookFileEntry> files = readFiles(base.resolve("src"));
L58: code: // [PATCH:social-login-oauth] include analysis artifacts for interpretation tab
L59: code: List<PatchbookFileEntry> analysis = readFiles(base.resolve("analysis"));
L60: blank line
L61: code: return new PatchbookDetailResponse(manifest, summary, applyGuide, fileList, diff, files, analysis);
L62: block end
L63: blank line
L64: declaration: private Optional<PatchbookListItem> readListItem(Path patchDir) {
L65: block start: try {
L66: code: Map<String, Object> manifest = readManifest(patchDir);
L67: code: return Optional.of(new PatchbookListItem(
L68: code: String.valueOf(manifest.getOrDefault("slug", patchDir.getFileName().toString())),
L69: code: String.valueOf(manifest.getOrDefault("display_title", "")),
L70: code: String.valueOf(manifest.getOrDefault("title", "")),
L71: code: String.valueOf(manifest.getOrDefault("request", "")),
L72: code: String.valueOf(manifest.getOrDefault("date", "")),
L73: code: toStringList(manifest.get("tags")),
L74: code: String.valueOf(manifest.getOrDefault("demo_route", ""))
L75: code: ));
L76: block start: } catch (IOException ex) {
L77: code: return Optional.empty();
L78: block end
L79: block end
L80: blank line
L81: declaration: private Map<String, Object> readManifest(Path patchDir) throws IOException {
L82: code: Path manifestPath = patchDir.resolve("manifest.json");
L83: code: byte[] bytes = Files.readAllBytes(manifestPath);
L84: code: return objectMapper.readValue(bytes, new TypeReference<>() {});
L85: block end
L86: blank line
L87: declaration: private String readOptional(Path path) throws IOException {
L88: block start: if (!Files.exists(path)) {
L89: code: return "";
L90: block end
L91: code: return Files.readString(path, StandardCharsets.UTF_8);
L92: block end
L93: blank line
L94: declaration: private List<PatchbookFileEntry> readFiles(Path root) throws IOException {
L95: block start: if (!Files.exists(root)) {
L96: code: return Collections.emptyList();
L97: block end
L98: code: List<PatchbookFileEntry> files = new ArrayList<>();
L99: block start: try (Stream<Path> paths = Files.walk(root)) {
L100: block start: for (Path path : paths.filter(Files::isRegularFile).toList()) {
L101: code: String relative = root.relativize(path).toString().replace("\\", "/");
L102: code: files.add(new PatchbookFileEntry(relative, Files.readString(path, StandardCharsets.UTF_8)));
L103: block end
L104: block end
L105: code: return files;
L106: block end
L107: blank line
L108: declaration: private List<String> toStringList(Object value) {
L109: block start: if (value instanceof List<?> list) {
L110: code: return list.stream().map(String::valueOf).collect(Collectors.toList());
L111: block end
L112: code: return Collections.emptyList();
L113: block end
L114: block end
L115: blank line