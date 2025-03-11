package com.xfcode.ai.platform.bean;

import lombok.Data;

@Data
public class ChatCompletionStreamChoiceDelta {
    private String content;
    private String role;


    public ChatCompletionStreamChoiceDelta(String content, String role) {
        this.content = content;
        this.role = role;
    }
}
