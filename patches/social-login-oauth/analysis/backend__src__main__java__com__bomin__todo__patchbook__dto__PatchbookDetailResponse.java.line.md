L1: package declaration
L2: blank line
L3: import statement
L4: import statement
L5: blank line
L6: declaration: public class PatchbookDetailResponse {
L7: code: // [PATCH:insurance-premium-period-sheet] detail DTO for patchbook UI
L8: declaration: private final Map<String, Object> manifest;
L9: declaration: private final String summary;
L10: declaration: private final String applyGuide;
L11: declaration: private final String fileList;
L12: declaration: private final String diff;
L13: declaration: private final List<PatchbookFileEntry> files;
L14: code: // [PATCH:social-login-oauth] analysis files for interpretation tab
L15: declaration: private final List<PatchbookFileEntry> analysis;
L16: blank line
L17: declaration: public PatchbookDetailResponse(
L18: code: Map<String, Object> manifest,
L19: code: String summary,
L20: code: String applyGuide,
L21: code: String fileList,
L22: code: String diff,
L23: code: List<PatchbookFileEntry> files,
L24: code: List<PatchbookFileEntry> analysis
L25: block start: ) {
L26: code: this.manifest = manifest;
L27: code: this.summary = summary;
L28: code: this.applyGuide = applyGuide;
L29: code: this.fileList = fileList;
L30: code: this.diff = diff;
L31: code: this.files = files;
L32: code: this.analysis = analysis;
L33: block end
L34: blank line
L35: declaration: public Map<String, Object> getManifest() {
L36: code: return manifest;
L37: block end
L38: blank line
L39: declaration: public String getSummary() {
L40: code: return summary;
L41: block end
L42: blank line
L43: declaration: public String getApplyGuide() {
L44: code: return applyGuide;
L45: block end
L46: blank line
L47: declaration: public String getFileList() {
L48: code: return fileList;
L49: block end
L50: blank line
L51: declaration: public String getDiff() {
L52: code: return diff;
L53: block end
L54: blank line
L55: declaration: public List<PatchbookFileEntry> getFiles() {
L56: code: return files;
L57: block end
L58: blank line
L59: declaration: public List<PatchbookFileEntry> getAnalysis() {
L60: code: return analysis;
L61: block end
L62: block end
L63: blank line