package com.xfcode.ai;

public class Client {
    private String baseUrl;
    private String apiKey;
    private GptType gptType;

    public Client(String baseUrl) {
        this.baseUrl = baseUrl;
        this.gptType = GptType.KIMI;
    }

    public Client(String baseUrl, String apiKey, GptType gptType) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.gptType = gptType;
    }
}
