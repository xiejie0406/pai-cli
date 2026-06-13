package com.paicli.llm;

/**
 * MiniMax provider 客户端（OpenAI 兼容接口）。
 * Base URL：https://api.minimaxi.com/v1
 * 默认模型：MiniMax-M3
 */
public class MiniMaxClient extends AbstractOpenAiCompatibleClient {

    private static final String DEFAULT_BASE_URL = "https://api.minimaxi.com/v1";
    private static final String DEFAULT_MODEL = "MiniMax-M3";

    private final String apiKey;
    private final String model;
    private final String apiUrl;

    public MiniMaxClient(String apiKey) {
        this(apiKey, DEFAULT_MODEL, DEFAULT_BASE_URL);
    }

    public MiniMaxClient(String apiKey, String model, String baseUrl) {
        this.apiKey = apiKey;
        this.model = model != null && !model.isBlank() ? model : DEFAULT_MODEL;
        this.apiUrl = toChatCompletionsUrl(baseUrl);
    }

    @Override
    protected String getApiUrl() {
        return apiUrl;
    }

    @Override
    protected String getModel() {
        return model;
    }

    @Override
    protected String getApiKey() {
        return apiKey;
    }

    @Override
    public String getModelName() {
        return model;
    }

    @Override
    public String getProviderName() {
        return "minimax";
    }

    @Override
    public int maxContextWindow() {
        // MiniMax-M1/M3 系列支持 1M token 上下文
        return 1_000_000;
    }

    @Override
    public boolean supportsPromptCaching() {
        return false;
    }

    private static String toChatCompletionsUrl(String baseUrl) {
        String normalized = baseUrl != null && !baseUrl.isBlank() ? baseUrl.trim() : DEFAULT_BASE_URL;
        String withoutTrailingSlash = normalized.replaceAll("/+$", "");
        if (withoutTrailingSlash.endsWith("/chat/completions")) {
            return withoutTrailingSlash;
        }
        return withoutTrailingSlash + "/chat/completions";
    }
}
