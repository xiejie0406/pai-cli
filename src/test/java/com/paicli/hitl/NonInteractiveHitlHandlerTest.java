package com.paicli.hitl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NonInteractiveHitlHandlerTest {

    private final NonInteractiveHitlHandler handler = new NonInteractiveHitlHandler();

    @Test
    void writeFileIsAllowed() {
        ApprovalRequest req = ApprovalRequest.of("write_file",
                "{\"path\":\"x.txt\",\"content\":\"hi\"}", null);
        assertTrue(handler.requestApproval(req).isApproved());
    }

    @Test
    void editFileIsAllowed() {
        ApprovalRequest req = ApprovalRequest.of("edit_file",
                "{\"path\":\"x.txt\",\"old_string\":\"a\",\"new_string\":\"b\"}", null);
        assertTrue(handler.requestApproval(req).isApproved());
    }

    @Test
    void executeCommandIsRejected() {
        ApprovalRequest req = ApprovalRequest.of("execute_command",
                "{\"command\":\"echo hi\"}", null);
        assertTrue(handler.requestApproval(req).isRejected());
        assertNotNull(handler.requestApproval(req).reason());
    }

    @Test
    void mcpToolIsRejected() {
        ApprovalRequest req = ApprovalRequest.of("mcp__filesystem__read_file",
                "{\"path\":\"/tmp/x\"}", null);
        assertTrue(handler.requestApproval(req).isRejected());
    }

    @Test
    void readFileIsAllowed() {
        ApprovalRequest req = ApprovalRequest.of("read_file",
                "{\"path\":\"x.txt\"}", null);
        assertTrue(handler.requestApproval(req).isApproved());
    }

    @Test
    void alwaysEnabled() {
        assertTrue(handler.isEnabled());
        handler.setEnabled(false); // no-op
        assertTrue(handler.isEnabled());
    }
}
