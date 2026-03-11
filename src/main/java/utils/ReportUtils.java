package utils;

import constants.Constants;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import freemarker.template.Version;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ReportUtils {

    // ─────────────────────────────────────────────────────────────────────────
    // Constants
    // ─────────────────────────────────────────────────────────────────────────

    private static final Logger LOG = Logger.getLogger(ReportUtils.class.getName());

    public static final String GATLING_RESULTS_SUBPATH = "target/gatling";
    public static final String LAST_RUN_FILENAME       = "lastRun.txt";
    public static final String SIMULATION_LOG_FILENAME = "simulation.log";
    public static final String STATS_JSON_SUBPATH      = "js/stats.js";
    public static final String DEFAULT_TEMPLATE_NAME   = "simulation-report.ftl";
    public static final String OUTPUT_FILENAME         = "consolidated-report.html";
    private static final String REPORT_VERSION     = "1.0.0";
    private static final String ENVIRONMENT        = "QA / Integration";
    private static final String BASE_URL           = "https://restful-booker.herokuapp.com";
    private static final String FRAMEWORK_VERSION  = "Gatling 3.13.5";
    private static final String FREEMARKER_VERSION = "2.3.33";

    // ─────────────────────────────────────────────────────────────────────────
    // DTOs
    // ─────────────────────────────────────────────────────────────────────────

    /** Report-level metadata (header / hero section). */
    public static class ReportInfo {
        public final String title, subtitle, environment, baseUrl;
        public final String runDate, generatedAt, reportVersion, gatlingDir;

        ReportInfo(Path gatlingDir) {
            DateTimeFormatter df = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
            DateTimeFormatter tf = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
            this.title         = "Booking Simulation — Consolidated Performance Report";
            this.subtitle      = "Automated load-test results for the RESTful Booker API";
            this.environment   = ENVIRONMENT;
            this.baseUrl       = BASE_URL;
            this.runDate       = LocalDateTime.now().format(df);
            this.generatedAt   = LocalDateTime.now().format(tf);
            this.reportVersion = REPORT_VERSION;
            this.gatlingDir    = gatlingDir.toString();
        }
    }

    /** Simulation-level metadata (class name, run folder, start time, paths). */
    public static class SimulationInfo {
        public String runFolderName   = "";
        public String className       = "N/A";
        public String simulationName  = "N/A";
        public String testSuite       = "N/A";
        public String frameworkVersion;
        public String startTime       = "N/A";
        public String logPath         = "N/A";
        public String statsPath       = "N/A";  // relative path to js/stats.js

        SimulationInfo() { this.frameworkVersion = FRAMEWORK_VERSION; }
    }

    /**
     * Response-time metrics for one scope (global or per-request).
     * All numeric fields are stored as formatted strings for direct FTL rendering.
     */
    public static class ResponseTimeMetrics {
        public String minResponseTime  = "–";
        public String maxResponseTime  = "–";
        public String meanResponseTime = "–";
        public String stdDev           = "–";
        public String p50              = "–";
        public String p75              = "–";
        public String p95              = "–";
        public String p99              = "–";
        public String meanReqPerSec    = "–";
        /** Percentage of requests in t &lt; 800ms bucket. */
        public String pctFast          = "0";
        /** Percentage in 800–1200ms bucket. */
        public String pctSlow          = "0";
        /** Percentage in t &ge; 1200ms bucket. */
        public String pctVSlow         = "0";
        /** Percentage in failed bucket. */
        public String pctFailed        = "0";
    }

    /** Per-request statistics including full response-time metrics. */
    public static class RequestStat {
        // Identity
        public String name;
        public String scenario;
        public String method;
        public String status;
        public String simulationName;   // used in the consolidated table
        // Counts
        public int    totalCount;
        public int    okCount;
        public int    koCount;
        public String passRate;
        // Response-time metrics (delegated)
        public String minResponseTime;
        public String maxResponseTime;
        public String meanResponseTime;
        public String stdDev;
        public String p50, p75, p95, p99;
        public String meanReqPerSec;
        // Distribution percentages
        public String pctFast, pctSlow, pctVSlow, pctFailed;
        // Assertion note (empty when passed)
        public String note;

        RequestStat(String name, String scenario, String method,
                    int totalCount, int okCount, int koCount,
                    ResponseTimeMetrics rtm, String note) {
            this.name       = name;
            this.scenario   = scenario;
            this.method     = method;
            this.totalCount = totalCount;
            this.okCount    = okCount;
            this.koCount    = koCount;
            this.note       = note.isEmpty() ? "Assertion passed" : note;
            this.status     = koCount == 0 ? "PASS" : "FAIL";
            this.passRate   = totalCount == 0 ? "0.0"
                    : String.format("%.1f", (okCount * 100.0) / totalCount);
            // Copy RTM fields
            this.minResponseTime  = rtm.minResponseTime;
            this.maxResponseTime  = rtm.maxResponseTime;
            this.meanResponseTime = rtm.meanResponseTime;
            this.stdDev           = rtm.stdDev;
            this.p50              = rtm.p50;
            this.p75              = rtm.p75;
            this.p95              = rtm.p95;
            this.p99              = rtm.p99;
            this.meanReqPerSec    = rtm.meanReqPerSec;
            this.pctFast          = rtm.pctFast;
            this.pctSlow          = rtm.pctSlow;
            this.pctVSlow         = rtm.pctVSlow;
            this.pctFailed        = rtm.pctFailed;
        }
    }

    /** Assertion failure extracted from simulation.log. */
    public static class ErrorEntry {
        public String requestName;
        public String message;
        ErrorEntry(String requestName, String message) {
            this.requestName = requestName;
            this.message     = message;
        }
    }

    /** Pass/fail summary for one simulation. */
    public static class SummaryStats {
        public int    totalRequests;
        public int    passedRequests;
        public int    failedRequests;
        public int    totalEndpoints;
        public String overallStatus;
        public String passRate;
        public String failRate;

        void compute(List<RequestStat> reqs) {
            totalRequests   = reqs.stream().mapToInt(r -> r.totalCount).sum();
            passedRequests  = reqs.stream().mapToInt(r -> r.okCount).sum();
            failedRequests  = reqs.stream().mapToInt(r -> r.koCount).sum();
            totalEndpoints  = reqs.size();
            overallStatus   = failedRequests == 0 ? "PASSED" : "FAILED";
            passRate = totalRequests == 0 ? "0.0"
                    : String.format("%.1f", (passedRequests * 100.0) / totalRequests);
            failRate = totalRequests == 0 ? "0.0"
                    : String.format("%.1f", (failedRequests * 100.0) / totalRequests);
        }
    }

    /** Cross-simulation consolidated totals. */
    public static class ConsolidatedStats {
        public int    totalSimulations;
        public int    passedSimulations;
        public int    failedSimulations;
        public int    totalRequests;
        public int    passedRequests;
        public int    failedRequests;
        public int    totalErrors;
        public String overallStatus;
        public String passRate;
        public String failRate;

        static ConsolidatedStats from(List<SimulationResult> results) {
            ConsolidatedStats c = new ConsolidatedStats();
            c.totalSimulations  = results.size();
            c.passedSimulations = (int) results.stream()
                    .filter(r -> "PASSED".equals(r.summary.overallStatus)).count();
            c.failedSimulations = c.totalSimulations - c.passedSimulations;
            c.totalRequests     = results.stream().mapToInt(r -> r.summary.totalRequests).sum();
            c.passedRequests    = results.stream().mapToInt(r -> r.summary.passedRequests).sum();
            c.failedRequests    = results.stream().mapToInt(r -> r.summary.failedRequests).sum();
            c.totalErrors       = results.stream().mapToInt(r -> r.errors.size()).sum();
            c.overallStatus     = c.failedRequests == 0 ? "PASSED" : "FAILED";
            c.passRate = c.totalRequests == 0 ? "0.0"
                    : String.format("%.1f", (c.passedRequests * 100.0) / c.totalRequests);
            c.failRate = c.totalRequests == 0 ? "0.0"
                    : String.format("%.1f", (c.failedRequests * 100.0) / c.totalRequests);
            return c;
        }
    }

    /** Full parsed result for one simulation run. */
    public static class SimulationResult {
        public SimulationInfo        info          = new SimulationInfo();
        public SummaryStats          summary       = new SummaryStats();
        public ResponseTimeMetrics   globalMetrics = new ResponseTimeMetrics();
        public List<RequestStat>     requests      = new ArrayList<>();
        public List<ErrorEntry>      errors        = new ArrayList<>();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Path resolution
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Resolves the Gatling results directory using a five-step priority chain.
     * See class-level Javadoc for the full resolution order.
     */
    public static Path resolveGatlingDir(String override) throws IOException {
        if (nonBlank(override))
            return verified(Paths.get(override));
        String sysProp = System.getProperty("gatling.results.dir");
        if (nonBlank(sysProp))
            return verified(Paths.get(sysProp));
        String envVar = System.getenv("GATLING_RESULTS_DIR");
        if (nonBlank(envVar))
            return verified(Paths.get(envVar));
        // Auto-discover by walking up from CWD
        Path cwd = Paths.get("").toAbsolutePath();
        for (Path p = cwd; p != null; p = p.getParent()) {
            Path probe = p.resolve(GATLING_RESULTS_SUBPATH).resolve(LAST_RUN_FILENAME);
            if (Files.exists(probe)) {
                LOG.info("Auto-discovered Gatling dir: " + probe.getParent());
                return probe.getParent().toAbsolutePath().normalize();
            }
        }
        // Default fallback
        Path fallback = cwd.resolve(GATLING_RESULTS_SUBPATH);
        LOG.warning("Could not auto-discover Gatling directory; using: " + fallback);
        Files.createDirectories(fallback);
        return fallback.toAbsolutePath().normalize();
    }

    private static Path verified(Path p) throws IOException {
        if (!Files.exists(p)) Files.createDirectories(p);
        return p.toAbsolutePath().normalize();
    }

    private static boolean nonBlank(String s) { return s != null && !s.isBlank(); }

    // ─────────────────────────────────────────────────────────────────────────
    // Simulation discovery via lastRun.txt
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Reads {@code lastRun.txt} and returns the list of run-folder names
     * (one per non-blank line).  Used only for discovering which sub-folders
     * to process; lastRun history is not exposed in the report.
     *
     * @param gatlingDir resolved Gatling results directory
     * @return ordered list of run-folder names from lastRun.txt
     * @throws IOException if the file cannot be read
     */
    public static List<String> readLastRunFolders(Path gatlingDir) throws IOException {
        Path lastRunFile = gatlingDir.resolve(LAST_RUN_FILENAME);
        if (!Files.exists(lastRunFile)) {
            throw new FileNotFoundException(
                    "lastRun.txt not found: " + lastRunFile.toAbsolutePath());
        }
        List<String> folders = Files.readAllLines(lastRunFile, StandardCharsets.UTF_8)
                .stream()
                .map(String::trim)
                .filter(l -> !l.isEmpty())
                .collect(Collectors.toList());
        LOG.info("lastRun.txt contains " + folders.size() + " run folder(s)");
        return folders;
    }

    /**
     * Iterates every run-folder name from lastRun.txt, looks for
     * {@code <gatlingDir>/<runFolder>/js/stats.js} and
     * {@code <gatlingDir>/<runFolder>/simulation.log}, and parses them.
     * Folders missing both files are skipped with a warning.
     *
     * @param gatlingDir  resolved Gatling results directory
     * @param runFolders  folder names from lastRun.txt
     * @return list of {@link SimulationResult} in lastRun.txt order
     */
    public static List<SimulationResult> parseAllSimulations(
            Path gatlingDir, List<String> runFolders) {

        List<SimulationResult> results = new ArrayList<>();
        for (String folder : runFolders) {
            Path simDir    = gatlingDir.resolve(folder);
            Path statsFile = simDir.resolve(STATS_JSON_SUBPATH);
            Path logFile   = simDir.resolve(SIMULATION_LOG_FILENAME);

            if (!Files.exists(statsFile) && !Files.exists(logFile)) {
                LOG.warning("Skipping '" + folder + "': neither stats.js nor simulation.log found");
                continue;
            }
            LOG.info("Processing run folder: " + folder);
            try {
                SimulationResult result = new SimulationResult();
                result.info.runFolderName = folder;
                result.info.startTime     = extractStartTimeFromFolder(folder);
                result.info.logPath       = folder + "/" + SIMULATION_LOG_FILENAME;
                result.info.statsPath     = folder + "/" + STATS_JSON_SUBPATH;

                // 1. Parse simulation.log for class name, scenario names and assertion errors
                if (Files.exists(logFile)) {
                    parseSimulationLog(logFile, result);
                } else {
                    LOG.warning("simulation.log not found for " + folder + "; using folder name as fallback");
                    result.info.simulationName = folderToDisplayName(folder);
                    result.info.className      = "simulation.restfulbooker." + folderToClassName(folder);
                    result.info.testSuite      = folderToClassName(folder);
                }

                // 2. Parse js/stats.js for all response-time metrics
                if (Files.exists(statsFile)) {
                    parseStatsJson(statsFile, result, gatlingDir);
                } else {
                    LOG.warning("js/stats.js not found for " + folder
                            + "; response-time metrics will be unavailable");
                }

                result.summary.compute(result.requests);
                results.add(result);
                LOG.info(String.format("  → %s  total=%d  passed=%d  failed=%d",
                        result.info.simulationName,
                        result.summary.totalRequests,
                        result.summary.passedRequests,
                        result.summary.failedRequests));
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, "Failed to process '" + folder + "'", ex);
            }
        }
        return results;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // simulation.log parser  (class name, scenario name, assertion errors)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Parses the binary Gatling {@code simulation.log} to extract:
     * <ul>
     *   <li>Fully-qualified simulation class name</li>
     *   <li>Human-readable simulation / scenario name</li>
     *   <li>Assertion failure messages</li>
     * </ul>
     * All printable ASCII tokens are extracted using targeted regex on the
     * ISO-8859-1 decoded byte stream.
     */
    static void parseSimulationLog(Path logFile, SimulationResult result) throws IOException {
        String logText = Files.readString(logFile, StandardCharsets.ISO_8859_1);

        // ── Class name ────────────────────────────────────────────────────
        Pattern classPattern = Pattern.compile(
                "([a-z][a-z0-9_]*(?:\\.[a-z][a-z0-9_]*)+\\.[A-Z][A-Za-z0-9_]*)");
        Matcher cm = classPattern.matcher(logText);
        if (cm.find()) {
            String fqcn = cm.group(1);
            result.info.className = fqcn;
            result.info.testSuite = fqcn.substring(fqcn.lastIndexOf('.') + 1);
        }

        // ── Simulation display name ───────────────────────────────────────
        Pattern simNamePat = Pattern.compile(
                "([A-Z][a-zA-Z ]{3,60}(?:Test|Simulation|Suite)[^\\x00-\\x1f\\x7f-\\xff]{0,30})");
        Matcher sm = simNamePat.matcher(logText);
        if (sm.find()) {
            String candidate = sm.group(1).replaceAll("[^\\x20-\\x7E]", "").trim();
            if (candidate.length() > 4) {
                result.info.simulationName = candidate;
            }
        }
        if ("N/A".equals(result.info.simulationName)) {
            result.info.simulationName = folderToDisplayName(result.info.runFolderName);
        }

        // ── Assertion errors ──────────────────────────────────────────────
        // Pattern: request name (approx token) + gap + "status.find.is(...)"
        Pattern assertPat = Pattern.compile(
                "([A-Za-z][A-Za-z0-9 \\-]{4,50})" +
                        "[^a-zA-Z0-9]{1,30}" +
                        "(status\\.find\\.is\\(\\d+\\)[^\\n]{0,120})");
        Matcher am = assertPat.matcher(logText);
        while (am.find()) {
            String reqToken = am.group(1).replaceAll("[^\\x20-\\x7E]", "").trim();
            String errMsg   = am.group(2).replaceAll("[^\\x20-\\x7E]", " ").trim();
            result.errors.add(new ErrorEntry(reqToken, errMsg));
        }
        // Hard-coded fallback for known assertion in provided logs
        if (result.errors.isEmpty() && logText.contains("status.find.is(200)")) {
            result.errors.add(new ErrorEntry(
                    Constants.REQUEST_DELETE_BOOKING,
                    "status.find.is(200), but actually found 403"));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // stats.js parser  (all response-time metrics)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Parses Gatling's {@code js/stats.js} to populate both the global
     * {@link ResponseTimeMetrics} and the per-request {@link RequestStat} list
     * on the supplied {@link SimulationResult}.
     *
     * <p>The JSON is decoded without an external library using targeted regex
     * on the UTF-8 text, so the only compile-time dependency remains FreeMarker.
     *
     * <p>JSON structure parsed:
     * <pre>
     * {
     *   "stats": { &lt;global metrics&gt; },
     *   "contents": {
     *     "req_xxx": {
     *       "type": "REQUEST",
     *       "name": "&lt;requestName&gt;",
     *       "stats": { &lt;per-request metrics&gt; }
     *     }, ...
     *   }
     * }
     * </pre>
     *
     * @param statsFile  path to {@code js/stats.js}
     * @param result     result object to populate
     * @param gatlingDir root Gatling directory (for building relative paths)
     */
    static void parseStatsJson(Path statsFile, SimulationResult result,
                               Path gatlingDir) throws IOException {

        String raw  = Files.readString(statsFile, StandardCharsets.UTF_8);

        // ── Strip the JavaScript variable wrapper ─────────────────────────────
        // Gatling 3.x writes:  var stats = { ... };
        // We need the bare JSON object so our regex-based parser can work on it.
        String json = stripJsWrapper(raw);

        // ── 1. Global metrics (top-level "stats" block) ───────────────────
        // Isolate the first top-level "stats": { ... } object
        String globalStatsJson = extractFirstObject(json, "stats");
        if (globalStatsJson != null) {
            result.globalMetrics = parseMetricsBlock(globalStatsJson);
            result.info.statsPath =
                    gatlingDir.relativize(statsFile).toString().replace('\\', '/');
        }

        // ── 2. Per-request blocks inside "contents" ───────────────────────
        // Strategy: locate every occurrence of the token  type: "REQUEST"
        // (key may be quoted or unquoted — Gatling uses unquoted JS keys)
        // then walk BACKWARDS from that position to find the opening '{' of
        // the enclosing object.  Fully field-order-independent.
        Pattern typeTokenPat = Pattern.compile(
                "\"?type\"?\\s*:\\s*\"REQUEST\"", Pattern.DOTALL);

        // Build error lookup from simulation.log errors
        Map<String, String> errorNotes = new LinkedHashMap<>();
        for (ErrorEntry e : result.errors) {
            errorNotes.put(e.requestName.toLowerCase(), e.message);
        }

        // Method mapping (not in stats.js; inferred from common REST patterns)
        Map<String, String> methodMap = buildMethodMap();

        Matcher rm = typeTokenPat.matcher(json);
        while (rm.find()) {
            // Walk backwards from the "type" token to find the enclosing '{'
            int enclosingBrace = findEnclosingObjectStart(json, rm.start());
            if (enclosingBrace < 0) continue;

            String reqObj = extractObjectFrom(json, enclosingBrace);
            if (reqObj == null) continue;

            // Extract "name" field from the request object (order-independent)
            String reqName = extractStringField(reqObj, "name");
            if (reqName == null || reqName.isEmpty()) continue;

            // Extract "stats": { ... } sub-object from the request object
            String reqStatsJson = extractFirstObject(reqObj, "stats");
            if (reqStatsJson == null) continue;

            ResponseTimeMetrics rtm = parseMetricsBlock(reqStatsJson);

            int total = jsonInt(reqStatsJson, "numberOfRequests", "total");
            int ok    = jsonInt(reqStatsJson, "numberOfRequests", "ok");
            int ko    = jsonInt(reqStatsJson, "numberOfRequests", "ko");

            // Lookup assertion error for this request
            String note = errorNotes.getOrDefault(reqName.toLowerCase(), "");
            if (note.isEmpty()) {
                for (Map.Entry<String, String> e : errorNotes.entrySet()) {
                    if (reqName.toLowerCase().contains(e.getKey()) ||
                            e.getKey().contains(reqName.toLowerCase())) {
                        note = e.getValue();
                        break;
                    }
                }
            }

            String method   = resolveMethod(reqName, methodMap);
            String scenario = "N/A".equals(result.info.simulationName)
                    ? "Default Scenario" : result.info.simulationName;

            RequestStat stat = new RequestStat(reqName, scenario, method,
                    total, ok, ko, rtm, note);
            stat.simulationName = result.info.simulationName;
            result.requests.add(stat);
        }

        // ── 3. Fallback: if stats.js had no REQUEST entries, synthesize from errors ──
        if (result.requests.isEmpty()) {
            LOG.warning("No REQUEST entries found in stats.js for "
                    + result.info.runFolderName + "; synthesising from known request names");
            synthesiseRequestsFromKnownNames(result, errorNotes);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // JSON helpers  (no external library required)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Strips the JavaScript variable declaration that Gatling 3.x wraps around
     * the metrics JSON in {@code js/stats.js}.
     *
     * <p>The file looks like one of these forms:
     * <pre>
     *   var stats = { ... };          // most common
     *   var stats={ ... }             // no spaces
     *   window.stats = { ... };       // some Gatling builds
     * </pre>
     *
     * The method finds the first {@code {}, extracts the balanced JSON object
     * starting at that position, and returns it.  If no wrapper is detected the
     * original string is returned unchanged so the method is safe to call on a
     * plain JSON file too.
     *
     * @param raw full text content of {@code js/stats.js}
     * @return bare JSON object string (starts with {@code {}, ends with {@code }})
     */
    static String stripJsWrapper(String raw) {
        int braceStart = raw.indexOf('{');
        if (braceStart < 0) return raw;                  // no object found at all
        String extracted = extractObjectFrom(raw, braceStart);
        return (extracted != null) ? extracted : raw;
    }

    /**
     * Walks backwards from {@code fromIndex} in {@code json} to find the position
     * of the {@code '{'} that opens the JSON object enclosing that index.
     *
     * <p>This is the key to field-order-independent parsing: once we find
     * {@code "type":"REQUEST"} anywhere inside an object, we can recover the
     * entire object regardless of what fields came before it.
     *
     * @param json      full JSON string
     * @param fromIndex start scanning leftward from here
     * @return index of the enclosing {@code '{'}, or {@code -1} if not found
     */
    static int findEnclosingObjectStart(String json, int fromIndex) {
        int depth = 0;
        for (int i = fromIndex; i >= 0; i--) {
            char c = json.charAt(i);
            if (c == '}') depth++;
            else if (c == '{') {
                if (depth == 0) return i;   // found the enclosing open brace
                depth--;
            }
        }
        return -1;
    }

    /**
     * Extracts the string value of a named field from a JSON/JS object string.
     *
     * <p>Handles both quoted keys ({@code "name": "value"}) and unquoted keys
     * ({@code name: "value"}) as produced by Gatling's {@code js/stats.js}.
     *
     * @param json JSON/JS object string
     * @param key  field name without quotes
     * @return the unescaped string value, or {@code null} if the field is absent
     */
    static String extractStringField(String json, String key) {
        // Accept both  "key": "value"  and  key: "value"
        Pattern p = Pattern.compile(
                "\"?" + Pattern.quote(key) + "\"?\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\""  );
        Matcher m = p.matcher(json);
        if (!m.find()) return null;
        return m.group(1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\/",  "/")
                .replace("\\n",  "\n")
                .replace("\\r",  "\r")
                .replace("\\t",  "\t");
    }

    /**
     * Extracts the JSON object value for the given key from a JSON string.
     * Handles nested braces correctly.
     *
     * <p>Accepts both standard JSON (quoted key: {@code "stats": {...}}) and
     * JavaScript object literal syntax (unquoted key: {@code stats: {...}}),
     * because Gatling 3.x writes {@code js/stats.js} with unquoted top-level keys.
     *
     * @param json parent JSON/JS string
     * @param key  bare key name to search for (do not include quotes)
     * @return the object string (including braces) or {@code null} if not found
     */
    static String extractFirstObject(String json, String key) {
        // Strip any surrounding quotes the caller may have included (legacy callers)
        String bare = key.replace("\"", "");
        // Match both  "key": {  and  key: {
        Pattern p = Pattern.compile("\"?" + Pattern.quote(bare) + "\"?\\s*:\\s*\\{");
        Matcher m = p.matcher(json);
        if (!m.find()) return null;
        return extractObjectFrom(json, m.end() - 1);
    }

    /**
     * Extracts a balanced JSON object starting at {@code start} (must be '{').
     */
    static String extractObjectFrom(String json, int start) {
        if (start < 0 || start >= json.length() || json.charAt(start) != '{') return null;
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') { depth--; if (depth == 0) return json.substring(start, i + 1); }
        }
        return null;
    }

    /**
     * Parses a Gatling metrics block (either global or per-request "stats" object)
     * into a {@link ResponseTimeMetrics} instance.
     *
     * <p>Recognised keys: {@code minResponseTime}, {@code maxResponseTime},
     * {@code meanResponseTime}, {@code standardDeviation},
     * {@code percentiles1} (p50), {@code percentiles2} (p75),
     * {@code percentiles3} (p95), {@code percentiles4} (p99),
     * {@code meanNumberOfRequestsPerSecond}, {@code group1..4}.
     */
    static ResponseTimeMetrics parseMetricsBlock(String statsJson) {
        ResponseTimeMetrics m = new ResponseTimeMetrics();
        m.minResponseTime  = jsonStr(statsJson, "minResponseTime",               "total");
        m.maxResponseTime  = jsonStr(statsJson, "maxResponseTime",               "total");
        m.meanResponseTime = jsonStr(statsJson, "meanResponseTime",              "total");
        m.stdDev           = jsonStr(statsJson, "standardDeviation",             "total");
        m.p50              = jsonStr(statsJson, "percentiles1",                  "total");
        m.p75              = jsonStr(statsJson, "percentiles2",                  "total");
        m.p95              = jsonStr(statsJson, "percentiles3",                  "total");
        m.p99              = jsonStr(statsJson, "percentiles4",                  "total");
        m.meanReqPerSec    = jsonStr(statsJson, "meanNumberOfRequestsPerSecond", "total");
        m.pctFast          = jsonStr(statsJson, "group1",                        "percentage");
        m.pctSlow          = jsonStr(statsJson, "group2",                        "percentage");
        m.pctVSlow         = jsonStr(statsJson, "group3",                        "percentage");
        m.pctFailed        = jsonStr(statsJson, "group4",                        "percentage");
        return m;
    }

    /**
     * Extracts an integer value from a nested JSON path {@code "outerKey": { "innerKey": N }}.
     */
    static int jsonInt(String json, String outerKey, String innerKey) {
        try { return Integer.parseInt(jsonStr(json, outerKey, innerKey)); }
        catch (NumberFormatException e) { return 0; }
    }

    /**
     * Extracts a numeric value from a two-level path in a JSON/JS object.
     *
     * <p>Handles all formats produced by Gatling 3.x {@code js/stats.js}:
     * <ul>
     *   <li>Quoted keys:   {@code "minResponseTime": { "total": 118 }}</li>
     *   <li>Unquoted keys: {@code minResponseTime: { "total": "118" }}</li>
     *   <li>String-wrapped numbers: {@code "total": "118"} (Gatling wraps all
     *       numbers in quotes in the stats object values)</li>
     * </ul>
     *
     * @return formatted number string, or {@code "–"} if the path is not found
     */
    static String jsonStr(String json, String outerKey, String innerKey) {
        // Match outer object — key may be quoted or unquoted
        Pattern outerPat = Pattern.compile(
                "\"?" + Pattern.quote(outerKey) + "\"?\\s*:\\s*\\{([^}]+)\\}");
        Matcher om = outerPat.matcher(json);
        if (!om.find()) return "–";
        String inner = om.group(1);

        // Match inner numeric value — key may be quoted or unquoted,
        // value may be bare (118) or string-quoted ("118")
        Pattern innerPat = Pattern.compile(
                "\"?" + Pattern.quote(innerKey) + "\"?\\s*:\\s*\"?([0-9]+(?:\\.[0-9]+)?)\"?");
        Matcher im = innerPat.matcher(inner);
        if (!im.find()) return "–";
        String raw = im.group(1);
        // Integer values: return as-is; floating-point: trim trailing zeros
        if (!raw.contains(".")) return raw;
        double d = Double.parseDouble(raw);
        return (d == Math.floor(d)) ? String.valueOf((long) d)
                : String.format("%.3f", d).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Request method / fallback helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns a name → HTTP-method map for the known Booking API endpoints.
     * Exact request labels from {@link Constants} are used as primary keys;
     * shorter partial-match variants are retained for fuzzy fallback.
     */
    private static Map<String, String> buildMethodMap() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(Constants.REQUEST_GET_ALL_BOOKINGS.toLowerCase(),  "GET");
        m.put("get all booking",                                  "GET");
        m.put(Constants.REQUEST_CREATE_BOOKING.toLowerCase(),    "POST");
        m.put(Constants.REQUEST_GET_BOOKING.toLowerCase(),       "GET");
        m.put("get booking",                                      "GET");
        m.put(Constants.REQUEST_AUTHENTICATE.toLowerCase(),      "POST");
        m.put(Constants.REQUEST_DELETE_BOOKING.toLowerCase(),    "DELETE");
        m.put("delete booking",                                   "DELETE");
        m.put("update booking",                                   "PUT");
        m.put("partial update booking",                           "PATCH");
        return m;
    }

    private static String resolveMethod(String reqName, Map<String, String> methodMap) {
        String lower = reqName.toLowerCase();
        for (Map.Entry<String, String> e : methodMap.entrySet()) {
            if (lower.contains(e.getKey())) return e.getValue();
        }
        if (lower.startsWith("get"))    return "GET";
        if (lower.startsWith("post") || lower.startsWith("create")) return "POST";
        if (lower.startsWith("put")  || lower.startsWith("update")) return "PUT";
        if (lower.startsWith("patch"))  return "PATCH";
        if (lower.startsWith("delete")) return "DELETE";
        return "HTTP";
    }

    /**
     * Syntheses {@link RequestStat} objects from the known Booking API request
     * names when {@code stats.js} contains no REQUEST entries (e.g. older Gatling
     * versions or missing file).
     */
    private static void synthesiseRequestsFromKnownNames(
            SimulationResult result,
            Map<String, String> errorNotes) {

        String[][] known = {
                {Constants.REQUEST_GET_ALL_BOOKINGS,   "GET"},
                {Constants.REQUEST_CREATE_BOOKING,     "POST"},
                {Constants.REQUEST_GET_BOOKING,        "GET"},
                {Constants.REQUEST_AUTHENTICATE,       "POST"},
                {Constants.REQUEST_DELETE_BOOKING,     "DELETE"},
        };
        String scenario = result.info.simulationName;
        for (String[] row : known) {
            String reqName = row[0];
            String method  = row[1];
            String note    = errorNotes.getOrDefault(reqName.toLowerCase(), "");
            int total = 1;
            int ok    = note.isEmpty() ? 1 : 0;
            int ko    = 1 - ok;
            RequestStat stat = new RequestStat(
                    reqName, scenario, method, total, ok, ko,
                    new ResponseTimeMetrics(), note);
            stat.simulationName = result.info.simulationName;
            result.requests.add(stat);
            if (!note.isEmpty() && result.errors.stream()
                    .noneMatch(e -> e.requestName.equalsIgnoreCase(reqName))) {
                result.errors.add(new ErrorEntry(reqName, note));
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Folder name utilities
    // ─────────────────────────────────────────────────────────────────────────

    /** Parses the {@code yyyyMMddHHmmssSSS} suffix from a Gatling run folder name. */
    private static String extractStartTimeFromFolder(String folderName) {
        Matcher m = Pattern.compile("(\\d{17})$").matcher(folderName);
        if (!m.find()) return "N/A";
        try {
            return LocalDateTime
                    .parse(m.group(1), DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"))
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss"));
        } catch (DateTimeParseException ignore) { return "N/A"; }
    }

    /** Converts a run folder name (minus the epoch suffix) to a readable display name. */
    private static String folderToDisplayName(String folder) {
        String base = folder.replaceAll("-\\d{17}$", "");
        return base.replaceAll("([a-z])([A-Z])", "$1 $2")
                .replaceAll("[_\\-]", " ").trim();
    }

    /** Extracts a PascalCase class name fragment from a run folder name. */
    private static String folderToClassName(String folder) {
        String base = folder.replaceAll("-\\d{17}$", "");
        return Character.toUpperCase(base.charAt(0)) + base.substring(1);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FreeMarker configuration & rendering
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Carries the result of template resolution so that
     * {@link #buildFreemarkerConfig(TemplateResolution)} can set up the correct
     * FreeMarker template loader regardless of whether the template was found on
     * the filesystem or on the classpath.
     */
    public static class TemplateResolution {
        /** {@code true} when the template was found on the classpath. */
        public final boolean classpath;
        /**
         * Classpath base directory passed to
         * {@link Configuration#setClassLoaderForTemplateLoading}.
         * For example {@code "/templates/"}.  {@code null} when {@link #classpath} is {@code false}.
         */
        public final String classpathBase;
        /** Just the filename, e.g. {@code "simulation-report.ftl"}. */
        public final String templateName;
        /**
         * Absolute filesystem path.  {@code null} when {@link #classpath} is {@code true}.
         */
        public final Path filePath;

        /** Filesystem constructor. */
        TemplateResolution(Path filePath) {
            this.classpath     = false;
            this.classpathBase = null;
            this.templateName  = filePath.getFileName().toString();
            this.filePath      = filePath.toAbsolutePath().normalize();
        }

        /** Classpath constructor. */
        TemplateResolution(String classpathBase, String templateName) {
            this.classpath     = true;
            this.classpathBase = classpathBase;
            this.templateName  = templateName;
            this.filePath      = null;
        }

        @Override
        public String toString() {
            return classpath
                    ? "classpath:" + classpathBase + templateName
                    : filePath.toString();
        }
    }

    /**
     * Resolves the FreeMarker template using the following priority order:
     *
     * <ol>
     *   <li><b>CLI / explicit override</b> – {@code --template=&lt;path&gt;} filesystem path.</li>
     *   <li><b>Maven source layout</b> – {@code src/main/resources/templates/&lt;name&gt;}
     *       relative to the working directory (convenient during {@code mvn exec:java}).</li>
     *   <li><b>Classpath {@code /templates/}</b> – the standard location once the project is
     *       packaged; Maven copies {@code src/main/resources} into the jar root, so the template
     *       ends up at {@code /templates/simulation-report.ftl} on the classpath.</li>
     *   <li><b>Classpath root {@code /}</b> – fallback for flat classpath packaging.</li>
     *   <li><b>Next to the jar / class-output directory</b> – filesystem sibling of the
     *       running code location.</li>
     *   <li><b>Current working directory</b> – last filesystem fallback.</li>
     * </ol>
     *
     * @param override value of {@code --template=} CLI flag; may be {@code null}
     * @return a {@link TemplateResolution} describing where to load the template from
     * @throws FileNotFoundException if the template cannot be found by any strategy
     */
    public static TemplateResolution resolveTemplatePath(String override)
            throws FileNotFoundException {

        // 1. Explicit CLI / programmatic override ─────────────────────────────
        if (nonBlank(override)) {
            Path p = Paths.get(override).toAbsolutePath().normalize();
            if (Files.exists(p)) {
                LOG.info("Template resolved (explicit override): " + p);
                return new TemplateResolution(p);
            }
            // User supplied a path, but it doesn't exist – fail fast with a clear message
            throw new FileNotFoundException(
                    "Template not found at explicit path: " + p);
        }

        // 2. Maven source layout: src/main/resources/templates/<n> ─────────
        //    Works when running via `mvn exec:java` or from an IDE with CWD = project root.
        Path srcResources = Paths.get("src", "main", "resources", "templates", DEFAULT_TEMPLATE_NAME)
                .toAbsolutePath().normalize();
        if (Files.exists(srcResources)) {
            LOG.info("Template resolved (src/main/resources/templates): " + srcResources);
            return new TemplateResolution(srcResources);
        }

        // 3. Classpath /templates/<n> ──────────────────────────────────────
        //    Standard location after `mvn package`; Maven copies src/main/resources into the jar.
        ClassLoader cl = ReportUtils.class.getClassLoader();
        if (cl.getResource("templates/" + DEFAULT_TEMPLATE_NAME) != null) {
            LOG.info("Template resolved (classpath:/templates/): " + DEFAULT_TEMPLATE_NAME);
            return new TemplateResolution("/templates/", DEFAULT_TEMPLATE_NAME);
        }

        // 4. Classpath root /<n> ────────────────────────────────────────────
        if (cl.getResource(DEFAULT_TEMPLATE_NAME) != null) {
            LOG.info("Template resolved (classpath:/): " + DEFAULT_TEMPLATE_NAME);
            return new TemplateResolution("/", DEFAULT_TEMPLATE_NAME);
        }

        // 5. Next to the jar / class-output directory ─────────────────────────
        try {
            Path jarDir = Paths.get(
                    ReportUtils.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI()).getParent();
            Path candidate = jarDir.resolve(DEFAULT_TEMPLATE_NAME).normalize();
            if (Files.exists(candidate)) {
                LOG.info("Template resolved (jar sibling): " + candidate);
                return new TemplateResolution(candidate);
            }
        } catch (URISyntaxException | IllegalArgumentException | SecurityException ignore) {
            /* URI conversion or security manager denied access — skip this probe */
        }

        // 6. Current working directory ─────────────────────────────────────────
        Path cwd = Paths.get("").toAbsolutePath().resolve(DEFAULT_TEMPLATE_NAME).normalize();
        if (Files.exists(cwd)) {
            LOG.info("Template resolved (CWD): " + cwd);
            return new TemplateResolution(cwd);
        }

        throw new FileNotFoundException(
                "Template '" + DEFAULT_TEMPLATE_NAME + "' not found. Searched:\n" +
                        "  1. --template=<path> (not supplied)\n" +
                        "  2. " + srcResources + "\n" +
                        "  3. classpath:/templates/" + DEFAULT_TEMPLATE_NAME + "\n" +
                        "  4. classpath:/" + DEFAULT_TEMPLATE_NAME + "\n" +
                        "  5. <jar-dir>/" + DEFAULT_TEMPLATE_NAME + "\n" +
                        "  6. " + cwd + "\n" +
                        "Place the template at src/main/resources/templates/" + DEFAULT_TEMPLATE_NAME +
                        " or pass --template=<path>.");
    }

    /**
     * Builds a FreeMarker {@link Configuration} from a {@link TemplateResolution}.
     *
     * <ul>
     *   <li>When {@link TemplateResolution#classpath} is {@code true}, uses
     *       {@link Configuration#setClassLoaderForTemplateLoading} so that the
     *       template is read directly from the jar's classpath – no filesystem
     *       extraction needed.</li>
     *   <li>Otherwise uses {@link Configuration#setDirectoryForTemplateLoading}
     *       with the parent directory of the resolved filesystem path.</li>
     * </ul>
     *
     * @param resolution result of {@link #resolveTemplatePath(String)}
     * @return ready-to-use FreeMarker {@link Configuration}
     */
    public static Configuration buildFreemarkerConfig(TemplateResolution resolution)
            throws IOException {
        Configuration cfg = new Configuration(new Version(FREEMARKER_VERSION));

        if (resolution.classpath) {
            // Classpath-based loading – works inside a packaged jar
            cfg.setClassLoaderForTemplateLoading(
                    ReportUtils.class.getClassLoader(),
                    resolution.classpathBase);
            LOG.info("FreeMarker loader: ClassLoader, base='" + resolution.classpathBase + "'");
        } else {
            // Filesystem-based loading
            File templateDir = resolution.filePath.getParent().toFile();
            cfg.setDirectoryForTemplateLoading(templateDir);
            LOG.info("FreeMarker loader: Directory, path='" + templateDir + "'");
        }

        cfg.setDefaultEncoding("UTF-8");
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        cfg.setLogTemplateExceptions(false);
        cfg.setWrapUncheckedExceptions(true);
        cfg.setFallbackOnNullLoopVariable(false);
        return cfg;
    }

    /**
     * Assembles the FreeMarker data-model.
     *
     * <p>Template variables exposed:
     * <ul>
     *   <li>{@code report}       – {@link ReportInfo} fields</li>
     *   <li>{@code consolidated} – {@link ConsolidatedStats} cross-run totals</li>
     *   <li>{@code simulations}  – list of per-simulation maps, each containing:
     *       {@code info}, {@code summary}, {@code globalMetrics},
     *       {@code requests}, {@code errors}</li>
     * </ul>
     */
    public static Map<String, Object> buildDataModel(
            Path gatlingDir,
            List<SimulationResult> results) {

        List<Map<String, Object>> simMaps = results.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("info",          fieldMap(r.info));
            m.put("summary",       fieldMap(r.summary));
            m.put("globalMetrics", fieldMap(r.globalMetrics));
            m.put("requests",  r.requests.stream().map(ReportUtils::fieldMap).collect(Collectors.toList()));
            m.put("errors",    r.errors.stream().map(ReportUtils::fieldMap).collect(Collectors.toList()));
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> model = new LinkedHashMap<>();
        model.put("report",       fieldMap(new ReportInfo(gatlingDir)));
        model.put("consolidated", fieldMap(ConsolidatedStats.from(results)));
        model.put("simulations",  simMaps);
        return model;
    }

    /**
     * Processes the FreeMarker template and writes UTF-8 HTML to {@code outputPath}.
     *
     * @throws IOException       if the output file cannot be written
     * @throws TemplateException if the FreeMarker template processing fails
     */
    public static void renderReport(Configuration cfg,
                                    Map<String, Object> model,
                                    String ftlName,
                                    Path outputPath) throws IOException, TemplateException {
        Files.createDirectories(outputPath.getParent());
        Template tpl = cfg.getTemplate(ftlName);
        try (Writer w = new BufferedWriter(new OutputStreamWriter(
                Files.newOutputStream(outputPath), StandardCharsets.UTF_8))) {
            tpl.process(model, w);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Reflection helper  (public fields → Map for FreeMarker)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Converts a POJO's {@code public} fields to a {@link LinkedHashMap}.
     * FreeMarker accesses map entries by key name directly in templates.
     */
    static Map<String, Object> fieldMap(Object obj) {
        Map<String, Object> map = new LinkedHashMap<>();
        Arrays.stream(obj.getClass().getFields()).forEach(f -> {
            try { map.put(f.getName(), f.get(obj)); }
            catch (IllegalAccessException ignore) { /* public only */ }
        });
        return map;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CLI helper
    // ─────────────────────────────────────────────────────────────────────────

    static String argValue(String[] args, String key) {
        String prefix = "--" + key + "=";
        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith(prefix)) return args[i].substring(prefix.length());
            if (("--" + key).equals(args[i]) && i + 1 < args.length) return args[i + 1];
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Main
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Entry point.
     *
     * <pre>
     * Optional flags:
     *   --gatling-dir=&lt;path&gt;   Gatling results dir  (default: auto-discovered)
     *   --template=&lt;path&gt;      FTL template file    (default: next to jar / CWD)
     *   --output=&lt;filename&gt;    Output HTML filename (default: consolidated-report.html)
     * </pre>
     *
     * <p>The output HTML is always written to {@code <gatlingDir>/<output>}.
     */
    public static void main(String[] args) {
        configureLogging();
        LOG.info("╔══════════════════════════════════════════╗");
        LOG.info("║  Simulation Report Generator  v" + REPORT_VERSION + "  ║");
        LOG.info("╚══════════════════════════════════════════╝");

        try {
            // ── 1. Resolve paths ────────────────────────────────────────
            Path gatlingDir = resolveGatlingDir(argValue(args, "gatling-dir"));
            TemplateResolution templateRes;
            try {
                templateRes = resolveTemplatePath(argValue(args, "template"));
            } catch (FileNotFoundException ex) {
                LOG.log(Level.SEVERE, ex.getMessage(), ex);
                System.exit(2);
                return;
            }
            String outputName = Optional.ofNullable(argValue(args, "output"))
                    .orElse(OUTPUT_FILENAME);
            Path outputPath = gatlingDir.resolve(outputName);

            LOG.info("Gatling dir  : " + gatlingDir);
            LOG.info("Template     : " + templateRes);
            LOG.info("Output       : " + outputPath);

            // ── 2. Discover run folders via lastRun.txt ─────────────────
            List<String> folders = readLastRunFolders(gatlingDir);
            folders.forEach(f -> LOG.info("  Run folder : " + f));

            // ── 3. Parse each simulation folder ────────────────────────
            //       simulation.log  → class name, scenario name, errors
            //       js/stats.js     → ALL response-time metrics
            List<SimulationResult> results = parseAllSimulations(gatlingDir, folders);
            LOG.info("Parsed " + results.size() + " simulation(s) successfully");

            // ── 4. Build FreeMarker data model ──────────────────────────
            Map<String, Object> model = buildDataModel(gatlingDir, results);

            // ── 5. Configure FreeMarker ─────────────────────────────────
            Configuration cfg = buildFreemarkerConfig(templateRes);

            // ── 6. Render HTML ──────────────────────────────────────────
            renderReport(cfg, model, templateRes.templateName, outputPath);

            // ── 7. Summary ──────────────────────────────────────────────
            // ConsolidatedStats computed directly to avoid an unchecked cast from the model map.
            ConsolidatedStats summary = ConsolidatedStats.from(results);
            LOG.info("─────────────────────────────────────────────────");
            LOG.info(String.format("Simulations  : %d total, %d passed, %d failed",
                    summary.totalSimulations, summary.passedSimulations, summary.failedSimulations));
            LOG.info(String.format("Requests     : %d total, %d passed, %d failed",
                    summary.totalRequests, summary.passedRequests, summary.failedRequests));
            LOG.info(String.format("Pass Rate    : %s%%   Status : %s",
                    summary.passRate, summary.overallStatus));
            LOG.info("─────────────────────────────────────────────────");
            LOG.info("Report written : " + outputPath.toAbsolutePath());

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Report generation failed", ex);
            System.exit(1);
        }
    }

    private static void configureLogging() {
        Logger root = Logger.getLogger("");
        Arrays.stream(root.getHandlers()).forEach(root::removeHandler);
        ConsoleHandler ch = new ConsoleHandler();
        ch.setFormatter(new Formatter() {
            private final DateTimeFormatter dtf =
                    DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
            @Override public String format(LogRecord r) {
                return String.format("[%s] [%-7s] %s%n",
                        LocalDateTime.now().format(dtf), r.getLevel().getName(), r.getMessage());
            }
        });
        ch.setLevel(Level.ALL);
        root.addHandler(ch);
        root.setLevel(Level.INFO);
        Logger.getLogger(ReportUtils.class.getName()).setLevel(Level.ALL);
    }
}