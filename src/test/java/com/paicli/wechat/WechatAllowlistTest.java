package com.paicli.wechat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WechatAllowlistTest {
    @TempDir
    Path tempDir;

    @Test
    void allowlistRoundTripsThroughAccountFile() {
        WechatAccountStore store = new WechatAccountStore(tempDir);
        WechatAccount account = store.createAccount(
                "tok", "acc", "https://example.com", "user",
                tempDir.toString(), List.of("git status", "ls"), List.of("chrome-devtools"));
        store.save(account);

        WechatAccount loaded = store.loadLatest().orElseThrow();
        assertEquals(List.of("git status", "ls"), loaded.commandAllowlist());
        assertEquals(List.of("chrome-devtools"), loaded.mcpAllowlist());

        WechatPolicyDecider decider = new WechatPolicyDecider(new WechatPolicyConfig(
                tempDir, loaded.commandAllowlist(), loaded.mcpAllowlist(), 50, 64_000));
        assertTrue(decider.decide("execute_command", "{\"command\":\"git status\"}").allowed());
        assertFalse(decider.decide("execute_command", "{\"command\":\"rm -rf /\"}").allowed());
        assertTrue(decider.decide("mcp__chrome-devtools__take_snapshot", "{}").allowed());
    }

    @Test
    void legacyAccountFileWithoutAllowlistDeserializesToEmpty() throws Exception {
        Path accountsDir = tempDir.resolve("accounts");
        Files.createDirectories(accountsDir);
        // 老账号文件没有 commandAllowlist / mcpAllowlist 字段
        Files.writeString(accountsDir.resolve("latest.json"), """
                {
                  "token": "tok",
                  "accountId": "acc",
                  "baseUrl": "https://example.com",
                  "boundUserId": "user",
                  "workspace": "%s",
                  "syncBuf": "",
                  "createdAt": "2026-01-01T00:00:00Z"
                }
                """.formatted(tempDir.toString().replace("\\", "\\\\")));

        WechatAccount loaded = new WechatAccountStore(tempDir).loadLatest().orElseThrow();
        assertTrue(loaded.commandAllowlist().isEmpty());
        assertTrue(loaded.mcpAllowlist().isEmpty());
    }

    @Test
    void parseAllowlistTrimsSplitsAndDedupes() {
        assertEquals(List.of(), WechatCommandMain.parseAllowlist(null));
        assertEquals(List.of(), WechatCommandMain.parseAllowlist("   "));
        assertEquals(List.of("git status", "ls"),
                WechatCommandMain.parseAllowlist(" git status , ls , ls ,, "));
    }
}
