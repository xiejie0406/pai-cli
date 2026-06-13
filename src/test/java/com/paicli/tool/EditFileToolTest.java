package com.paicli.tool;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class EditFileToolTest {

    @TempDir
    Path tempDir;

    private ToolRegistry registryFor(Path root) {
        ToolRegistry r = new ToolRegistry();
        r.setProjectPath(root.toString());
        return r;
    }

    @Test
    void singleOccurrenceReplaced() throws IOException {
        Path file = tempDir.resolve("hello.txt");
        Files.writeString(file, "hello world\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"hello.txt\",\"old_string\":\"world\",\"new_string\":\"java\"}");

        assertEquals("hello java\n", Files.readString(file));
        assertTrue(result.contains("已编辑"), "Expected success message, got: " + result);
    }

    @Test
    void oldStringNotFoundReturnsError() throws IOException {
        Path file = tempDir.resolve("hello.txt");
        Files.writeString(file, "hello world\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"hello.txt\",\"old_string\":\"MISSING\",\"new_string\":\"x\"}");

        assertTrue(result.contains("未找到"), "Expected not-found error, got: " + result);
        assertEquals("hello world\n", Files.readString(file), "File must not be modified");
    }

    @Test
    void duplicateOccurrenceReturnsError() throws IOException {
        Path file = tempDir.resolve("dup.txt");
        Files.writeString(file, "foo\nfoo\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"dup.txt\",\"old_string\":\"foo\",\"new_string\":\"bar\"}");

        assertTrue(result.contains("出现 2 次"), "Expected duplicate error with count, got: " + result);
        assertEquals("foo\nfoo\n", Files.readString(file), "File must not be modified");
    }

    @Test
    void replaceAllOccurrences() throws IOException {
        Path file = tempDir.resolve("dup.txt");
        Files.writeString(file, "foo\nfoo\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"dup.txt\",\"old_string\":\"foo\",\"new_string\":\"bar\",\"occurrence\":\"-1\"}");

        assertEquals("bar\nbar\n", Files.readString(file));
        assertTrue(result.contains("已编辑"), "Expected success, got: " + result);
    }

    @Test
    void deleteStringWithEmptyNewString() throws IOException {
        Path file = tempDir.resolve("del.txt");
        Files.writeString(file, "hello world\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"del.txt\",\"old_string\":\" world\",\"new_string\":\"\"}");

        assertEquals("hello\n", Files.readString(file));
        assertTrue(result.contains("已编辑"), "Expected success, got: " + result);
    }

    @Test
    void emptyOldStringReturnsError() throws IOException {
        Path file = tempDir.resolve("hello.txt");
        Files.writeString(file, "hello world\n");
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"hello.txt\",\"old_string\":\"\",\"new_string\":\"x\"}");

        assertTrue(result.contains("不能为空"), "Expected empty error, got: " + result);
        assertEquals("hello world\n", Files.readString(file), "File must not be modified");
    }

    @Test
    void nonExistentFileReturnsError() {
        ToolRegistry r = registryFor(tempDir);

        String result = r.executeTool("edit_file",
                "{\"path\":\"nonexistent.txt\",\"old_string\":\"a\",\"new_string\":\"b\"}");

        assertTrue(result.contains("不存在") || result.contains("失败"), "Expected file-not-found error, got: " + result);
    }
}
