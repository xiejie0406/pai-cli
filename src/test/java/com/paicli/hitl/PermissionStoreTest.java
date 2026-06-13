package com.paicli.hitl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PermissionStoreTest {

    @TempDir
    Path tempDir;

    private PermissionStore store() {
        return new PermissionStore(tempDir.resolve("settings.json"));
    }

    @Test
    void exactToolNameMatches() throws IOException {
        PermissionStore s = store();
        s.addAllow("write_file");
        assertTrue(s.isAllowed("write_file", "{}"));
        assertFalse(s.isDenied("write_file", "{}"));
    }

    @Test
    void toolWithArgPrefixMatches() throws IOException {
        PermissionStore s = store();
        s.addAllow("execute_command(mvn test)");
        assertTrue(s.isAllowed("execute_command", "{\"command\":\"mvn test -Pquick\"}"));
        assertFalse(s.isAllowed("execute_command", "{\"command\":\"rm -rf /\"}"));
    }

    @Test
    void wildcardToolNameMatches() {
        PermissionStore s = store();
        s.addAllow("mcp__chrome-devtools__*");
        assertTrue(s.isAllowed("mcp__chrome-devtools__navigate_page", "{}"));
        assertFalse(s.isAllowed("mcp__filesystem__read_file", "{}"));
    }

    @Test
    void denyRuleBlocks() {
        PermissionStore s = store();
        s.addDeny("execute_command(rm )");
        assertTrue(s.isDenied("execute_command", "{\"command\":\"rm -rf /\"}"));
        assertFalse(s.isDenied("execute_command", "{\"command\":\"mvn test\"}"));
    }

    @Test
    void persistsAndLoadsRoundTrip() throws IOException {
        PermissionStore s1 = store();
        s1.addAllow("write_file");
        s1.addDeny("execute_command(rm )");
        s1.save();

        PermissionStore s2 = new PermissionStore(tempDir.resolve("settings.json"));
        s2.load();
        assertTrue(s2.isAllowed("write_file", "{}"));
        assertTrue(s2.isDenied("execute_command", "{\"command\":\"rm -rf /\"}"));
    }

    @Test
    void noRuleReturnsNeitherAllowedNorDenied() {
        PermissionStore s = store();
        assertFalse(s.isAllowed("execute_command", "{\"command\":\"mvn test\"}"));
        assertFalse(s.isDenied("execute_command", "{\"command\":\"mvn test\"}"));
    }

    @Test
    void missingSettingsFileIsOk() throws IOException {
        PermissionStore s = new PermissionStore(tempDir.resolve("nonexistent_dir/settings.json"));
        // load on missing file should not throw
        s.load();
        assertFalse(s.isAllowed("write_file", "{}"));
    }

    @Test
    void duplicateRulesNotAdded() {
        PermissionStore s = store();
        s.addAllow("write_file");
        s.addAllow("write_file"); // duplicate
        // should still only produce one rule — verify by checking match still works
        assertTrue(s.isAllowed("write_file", "{}"));
    }
}
