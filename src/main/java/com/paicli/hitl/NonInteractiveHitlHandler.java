package com.paicli.hitl;

import java.util.Set;

/**
 * HITL handler for non-interactive (headless) mode (-p / CI).
 *
 * <p>Policy:
 * <ul>
 *   <li>write_file / edit_file → APPROVED (file mutations expected in scripted tasks)</li>
 *   <li>execute_command / create_project / revert_turn → REJECTED (shell execution unsafe without human oversight)</li>
 *   <li>MCP tools (mcp__*) → REJECTED (external side-effects, unknown environment)</li>
 *   <li>anything else → APPROVED (read-only tools are safe)</li>
 * </ul>
 */
public class NonInteractiveHitlHandler implements HitlHandler {

    private static final Set<String> REJECT_TOOLS = Set.of(
            "execute_command",
            "create_project",
            "revert_turn"
    );

    @Override
    public ApprovalResult requestApproval(ApprovalRequest request) {
        String tool = request.toolName();
        if (REJECT_TOOLS.contains(tool)) {
            return ApprovalResult.reject("无头模式下 " + tool + " 不允许执行（安全限制）");
        }
        if (ApprovalPolicy.isMcpTool(tool)) {
            return ApprovalResult.reject("无头模式下 MCP 工具 " + tool + " 不允许执行（安全限制）");
        }
        return ApprovalResult.approve();
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public void setEnabled(boolean enabled) {
        // no-op: headless handler is always on
    }
}
