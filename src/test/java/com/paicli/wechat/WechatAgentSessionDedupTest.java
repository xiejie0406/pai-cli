package com.paicli.wechat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证微信通道去重判定：只有当流式已发文本确实包含最终回复时才跳过补发，
 * 中间话不应导致最终回复被误判为已发而丢失。
 */
class WechatAgentSessionDedupTest {

    @Test
    void skipsWhenFinalReplyAlreadyStreamed() {
        // 流式已经发出了最终回复本身 → 不再补发，避免重复
        String sent = "查询结果是 42。";
        assertTrue(WechatAgentSession.alreadyStreamed("查询结果是 42。", sent));
    }

    @Test
    void resendsWhenOnlyIntermediateTalkStreamed() {
        // 中间轮只发了「我先查一下」，最终回复没单独发出 → 必须补发
        String sent = "我先查一下。";
        assertFalse(WechatAgentSession.alreadyStreamed("查询结果是 42。", sent));
    }

    @Test
    void skipsWhenSentContainsFinalAfterIntermediate() {
        // 中间话 + 最终回复都发过 → 已发文本包含最终回复，跳过
        String sent = "我先查一下。\n查询结果是 42。";
        assertTrue(WechatAgentSession.alreadyStreamed("查询结果是 42。", sent));
    }

    @Test
    void ignoresWhitespaceAndMarkdownDifferences() {
        // 流式发的是 filterMarkdown 处理后的纯文本；裸返回值可能带 markdown 加粗和多余空白
        assertTrue(WechatAgentSession.alreadyStreamed("**查询结果**是 42。", "查询结果是 42。"));
        assertTrue(WechatAgentSession.alreadyStreamed("查询结果是 42。\n\n", "查询结果是 42。"));
    }

    @Test
    void treatsBlankResultAsAlreadySent() {
        assertTrue(WechatAgentSession.alreadyStreamed(null, "任意"));
        assertTrue(WechatAgentSession.alreadyStreamed("", "任意"));
        assertTrue(WechatAgentSession.alreadyStreamed("   ", "任意"));
    }

    @Test
    void resendsWhenNothingStreamed() {
        // 完全没流式发过（纯返回值路径）→ 补发
        assertFalse(WechatAgentSession.alreadyStreamed("最终回复", ""));
    }
}
