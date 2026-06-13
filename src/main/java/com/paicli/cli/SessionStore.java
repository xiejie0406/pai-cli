package com.paicli.cli;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paicli.llm.LlmClient;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Persists and restores Agent conversation history.
 *
 * <p>Each session is one JSONL file: {@code session_<timestamp>.jsonl}.
 * Each line is a serialised {@link MessageRecord} (thin DTO wrapping LlmClient.Message fields).
 *
 * <p>Thread safety: save() is called fire-and-forget from the main thread after each run();
 * no concurrent writers expected on a single store instance.
 */
public class SessionStore {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Path historyDir;

    /** Uses the default directory {@code ~/.paicli/history/}. */
    public static SessionStore createDefault() {
        return new SessionStore(
                Path.of(System.getProperty("user.home"), ".paicli", "history"));
    }

    public SessionStore(Path historyDir) {
        this.historyDir = historyDir;
    }

    /**
     * Serialise and persist messages. Returns the new session ID (file stem).
     */
    public String save(List<LlmClient.Message> messages) throws IOException {
        Files.createDirectories(historyDir);
        String sessionId = "session_" + System.currentTimeMillis();
        Path file = historyDir.resolve(sessionId + ".jsonl");
        try (BufferedWriter w = Files.newBufferedWriter(file,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (LlmClient.Message msg : messages) {
                MAPPER.writeValue(w, MessageRecord.from(msg));
                w.newLine();
            }
        }
        return sessionId;
    }

    /**
     * Load messages from a session file. Returns empty list if file does not exist.
     */
    public List<LlmClient.Message> load(String sessionId) throws IOException {
        Path file = historyDir.resolve(sessionId + ".jsonl");
        if (!Files.exists(file)) return List.of();
        List<LlmClient.Message> result = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                MessageRecord rec = MAPPER.readValue(line, MessageRecord.class);
                result.add(rec.toMessage());
            }
        }
        return result;
    }

    /** Returns sessions sorted newest-first. */
    public List<SessionInfo> listSessions() throws IOException {
        if (!Files.isDirectory(historyDir)) return List.of();
        List<SessionInfo> sessions = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(historyDir, "session_*.jsonl")) {
            for (Path p : ds) {
                String name = p.getFileName().toString();
                String id = name.substring(0, name.length() - ".jsonl".length());
                long lastMod = Files.getLastModifiedTime(p).toMillis();
                sessions.add(new SessionInfo(id, lastMod));
            }
        }
        sessions.sort(Comparator.comparingLong(SessionInfo::lastModified).reversed());
        return sessions;
    }

    /** The most recent session, if any. */
    public Optional<SessionInfo> latestSession() throws IOException {
        return listSessions().stream().findFirst();
    }

    public record SessionInfo(String sessionId, long lastModified) {}

    // DTO that survives Jackson round-trip for the fields we need.
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MessageRecord {
        public String role;
        public String content;
        public String reasoningContent;
        public String toolCallId;

        public MessageRecord() {}

        static MessageRecord from(LlmClient.Message m) {
            MessageRecord r = new MessageRecord();
            r.role = m.role();
            r.content = m.content();
            r.reasoningContent = m.reasoningContent();
            r.toolCallId = m.toolCallId();
            return r;
        }

        LlmClient.Message toMessage() {
            return new LlmClient.Message(role, content, reasoningContent, null, toolCallId);
        }
    }
}
