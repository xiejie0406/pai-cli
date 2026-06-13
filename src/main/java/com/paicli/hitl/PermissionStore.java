package com.paicli.hitl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and saves persistent HITL allow/deny rules from {@code ~/.paicli/settings.json}.
 *
 * <p>Rule format (strings in the JSON arrays):
 * <ul>
 *   <li>{@code "write_file"}                  — exact tool name match</li>
 *   <li>{@code "execute_command(mvn test)"}    — tool name + arg-prefix match (checks first string value)</li>
 *   <li>{@code "mcp__chrome-devtools__*"}      — tool name glob (trailing * only)</li>
 * </ul>
 *
 * <p>Deny rules take precedence over allow rules when both match.
 */
public class PermissionStore {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Path settingsFile;
    private final List<String> allowRules = new ArrayList<>();
    private final List<String> denyRules = new ArrayList<>();

    public static PermissionStore createDefault() {
        Path f = Path.of(System.getProperty("user.home"), ".paicli", "settings.json");
        PermissionStore store = new PermissionStore(f);
        try {
            store.load();
        } catch (IOException ignored) {
            // Missing or unreadable settings file is fine — start with empty rules
        }
        return store;
    }

    public PermissionStore(Path settingsFile) {
        this.settingsFile = settingsFile;
    }

    public void load() throws IOException {
        if (!Files.exists(settingsFile)) return;
        Settings s = MAPPER.readValue(settingsFile.toFile(), Settings.class);
        if (s != null && s.permissions != null) {
            if (s.permissions.allow != null) allowRules.addAll(s.permissions.allow);
            if (s.permissions.deny != null)  denyRules.addAll(s.permissions.deny);
        }
    }

    public void save() throws IOException {
        if (settingsFile.getParent() != null) {
            Files.createDirectories(settingsFile.getParent());
        }
        Settings s = new Settings();
        s.permissions = new Permissions();
        s.permissions.allow = new ArrayList<>(allowRules);
        s.permissions.deny = new ArrayList<>(denyRules);
        MAPPER.writerWithDefaultPrettyPrinter().writeValue(settingsFile.toFile(), s);
    }

    public void addAllow(String rule) {
        if (!allowRules.contains(rule)) allowRules.add(rule);
    }

    public void addDeny(String rule) {
        if (!denyRules.contains(rule)) denyRules.add(rule);
    }

    /**
     * Returns true if an allow rule matches (and no deny rule overrides it).
     * Does NOT check deny — call {@link #isDenied} separately; deny takes precedence.
     */
    public boolean isAllowed(String toolName, String argumentsJson) {
        return matchesAny(allowRules, toolName, argumentsJson);
    }

    /** Returns true if any deny rule matches. Deny overrides allow. */
    public boolean isDenied(String toolName, String argumentsJson) {
        return matchesAny(denyRules, toolName, argumentsJson);
    }

    private static boolean matchesAny(List<String> rules, String toolName, String argumentsJson) {
        for (String rule : rules) {
            if (matches(rule, toolName, argumentsJson)) return true;
        }
        return false;
    }

    static boolean matches(String rule, String toolName, String argumentsJson) {
        if (rule == null || rule.isBlank()) return false;

        // Parse rule: "toolPart(argPrefix)" or just "toolPart"
        String toolPart;
        String argPrefix = null;
        int parenOpen = rule.indexOf('(');
        if (parenOpen >= 0 && rule.endsWith(")")) {
            toolPart = rule.substring(0, parenOpen);
            argPrefix = rule.substring(parenOpen + 1, rule.length() - 1);
        } else {
            toolPart = rule;
        }

        // Match tool name (support trailing wildcard *)
        boolean toolMatches;
        if (toolPart.endsWith("*")) {
            toolMatches = toolName.startsWith(toolPart.substring(0, toolPart.length() - 1));
        } else {
            toolMatches = toolName.equals(toolPart);
        }
        if (!toolMatches) return false;

        // If no arg-prefix required, tool name match is enough
        if (argPrefix == null) return true;

        // Check that the first string value in the arguments starts with the prefix
        return extractFirstStringValue(argumentsJson).startsWith(argPrefix);
    }

    /**
     * Naively extracts the first string value from a JSON object.
     * Good enough for single-arg tools like execute_command where the key is "command".
     */
    private static String extractFirstStringValue(String json) {
        if (json == null) return "";
        try {
            JsonNode node = MAPPER.readTree(json);
            if (node.isObject()) {
                for (JsonNode v : node) {
                    if (v.isTextual()) return v.asText();
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    // Jackson DTOs — use plain classes (not records) for Jackson compatibility without modules
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Settings {
        public Permissions permissions;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Permissions {
        public List<String> allow;
        public List<String> deny;
    }
}
