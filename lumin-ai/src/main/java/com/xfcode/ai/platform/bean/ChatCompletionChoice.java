package com.xfcode.ai.platform.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class ChatCompletionChoice {
    private int index;
    private ChatCompletionMessage message;
    @SerializedName("finish_reason")
    private String finishReason;
}
