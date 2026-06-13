package com.paicli.cli;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MainHeadlessModeTest {

    @Test
    void detectsPFlag() {
        assertTrue(Main.isHeadlessPrintCommand(new String[]{"-p", "say hi"}));
        assertTrue(Main.isHeadlessPrintCommand(new String[]{"--print", "say hi"}));
        assertFalse(Main.isHeadlessPrintCommand(new String[]{"serve", "--http"}));
        assertFalse(Main.isHeadlessPrintCommand(new String[]{}));
        assertFalse(Main.isHeadlessPrintCommand(null));
        assertFalse(Main.isHeadlessPrintCommand(new String[]{"-p"})); // no prompt
    }

    @Test
    void extractsPromptFromPFlag() {
        assertEquals("say hi", Main.extractHeadlessPrompt(new String[]{"-p", "say hi"}));
        assertEquals("say hi", Main.extractHeadlessPrompt(new String[]{"--print", "say hi"}));
    }

    @Test
    void extractsMultiWordPromptFromPFlag() {
        assertEquals("say hi there", Main.extractHeadlessPrompt(new String[]{"-p", "say", "hi", "there"}));
    }

    @Test
    void detectsContinueFlag() {
        assertTrue(Main.isContinueCommand(new String[]{"--continue"}));
        assertTrue(Main.isContinueCommand(new String[]{"--continue", "--some-other"}));
        assertFalse(Main.isContinueCommand(new String[]{"--resume"}));
        assertFalse(Main.isContinueCommand(null));
        assertFalse(Main.isContinueCommand(new String[]{}));
    }

    @Test
    void detectsResumeFlag() {
        assertTrue(Main.isResumeCommand(new String[]{"--resume"}));
        assertTrue(Main.isResumeCommand(new String[]{"--resume", "--other"}));
        assertFalse(Main.isResumeCommand(new String[]{"--continue"}));
        assertFalse(Main.isResumeCommand(null));
        assertFalse(Main.isResumeCommand(new String[]{}));
    }
}
