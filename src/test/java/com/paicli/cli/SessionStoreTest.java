package com.paicli.cli;

import com.paicli.llm.LlmClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SessionStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void roundTrip_textMessages() throws IOException {
        SessionStore store = new SessionStore(tempDir);
        List<LlmClient.Message> original = List.of(
                LlmClient.Message.system("sys"),
                LlmClient.Message.user("hello"),
                LlmClient.Message.assistant("hi")
        );
        String id = store.save(original);

        List<LlmClient.Message> loaded = store.load(id);
        assertEquals(3, loaded.size());
        assertEquals("system", loaded.get(0).role());
        assertEquals("sys", loaded.get(0).content());
        assertEquals("user", loaded.get(1).role());
        assertEquals("hello", loaded.get(1).content());
        assertEquals("assistant", loaded.get(2).role());
        assertEquals("hi", loaded.get(2).content());
    }

    @Test
    void listSessions_returnsMostRecentFirst() throws IOException, InterruptedException {
        SessionStore store = new SessionStore(tempDir);
        store.save(List.of(LlmClient.Message.user("first")));
        Thread.sleep(5); // ensure different timestamps
        String secondId = store.save(List.of(LlmClient.Message.user("second")));

        List<SessionStore.SessionInfo> sessions = store.listSessions();
        assertFalse(sessions.isEmpty());
        assertEquals(secondId, sessions.get(0).sessionId());
    }

    @Test
    void loadNonExistentReturnsEmpty() throws IOException {
        SessionStore store = new SessionStore(tempDir);
        List<LlmClient.Message> result = store.load("nonexistent");
        assertTrue(result.isEmpty());
    }

    @Test
    void latestSession_returnsNewest() throws IOException, InterruptedException {
        SessionStore store = new SessionStore(tempDir);
        store.save(List.of(LlmClient.Message.user("old")));
        Thread.sleep(5);
        String latestId = store.save(List.of(LlmClient.Message.user("new")));

        SessionStore.SessionInfo latest = store.latestSession().orElseThrow();
        assertEquals(latestId, latest.sessionId());
    }

    @Test
    void roundTrip_toolCallIdPreserved() throws IOException {
        SessionStore store = new SessionStore(tempDir);
        LlmClient.Message toolMsg = LlmClient.Message.tool("call-123", "tool result");
        String id = store.save(List.of(toolMsg));

        List<LlmClient.Message> loaded = store.load(id);
        assertEquals(1, loaded.size());
        assertEquals("tool", loaded.get(0).role());
        assertEquals("call-123", loaded.get(0).toolCallId());
        assertEquals("tool result", loaded.get(0).content());
    }
}
