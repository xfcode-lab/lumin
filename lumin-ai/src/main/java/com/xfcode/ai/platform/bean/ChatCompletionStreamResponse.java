package com.xfcode.ai.platform.bean;

import lombok.Data;

import java.util.List;

@Data
public class ChatCompletionStreamResponse {
    private String id;
    private String object;
    private long created;
    private String model;
    private List<ChatCompletionStreamChoice> choices;
}
