package com.paicli.wechat;

import java.util.List;

public record WechatAccount(
        String token,
        String accountId,
        String baseUrl,
        String boundUserId,
        String workspace,
        String syncBuf,
        String createdAt,
        List<String> commandAllowlist,
        List<String> mcpAllowlist
) {
    public WechatAccount {
        commandAllowlist = commandAllowlist == null ? List.of() : List.copyOf(commandAllowlist);
        mcpAllowlist = mcpAllowlist == null ? List.of() : List.copyOf(mcpAllowlist);
    }

    public WechatAccount withBoundUserId(String userId) {
        return new WechatAccount(token, accountId, baseUrl, userId, workspace, syncBuf, createdAt,
                commandAllowlist, mcpAllowlist);
    }

    public WechatAccount withSyncBuf(String nextSyncBuf) {
        return new WechatAccount(token, accountId, baseUrl, boundUserId, workspace, nextSyncBuf, createdAt,
                commandAllowlist, mcpAllowlist);
    }

    public WechatAccount withWorkspace(String nextWorkspace) {
        return new WechatAccount(token, accountId, baseUrl, boundUserId, nextWorkspace, syncBuf, createdAt,
                commandAllowlist, mcpAllowlist);
    }
}
