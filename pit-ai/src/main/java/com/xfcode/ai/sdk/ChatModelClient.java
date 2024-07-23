package com.xfcode.ai.sdk;

import cn.moonshot.platform.util.MoonClient;
import cn.moonshot.platform.util.bean.*;
import io.reactivex.Flowable;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Getter
public class ChatModelClient {
    private String appKey;
    private GptType gptType;

    private MoonClient moonClient;
    public ChatModelClient(String appKey) {
        if (appKey == null){
            throw new IllegalStateException("appKey is null");
        }
        this.appKey = appKey;
        this.gptType = GptType.KIMI;
        this.moonClient = new MoonClient(appKey);
    }
    public ChatModelClient(String appKey, GptType gptType) {
        this.appKey = appKey;
        this.gptType = gptType;
        this.moonClient = new MoonClient(appKey);
    }

    public String call( String input) {
        List<ChatCompletionMessage> messages=new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(), input));
        ChatCompletionRequest chatCompletionRequest     = new ChatCompletionRequest(
                "moonshot-v1-8k",
                messages,
                200,
                0.3f,
                1
        );
        try {
            return getMoonClient().chatCompletion(chatCompletionRequest).getChoices().get(0).getMessage().getContent();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String call(String template, String input) {

        List<ChatCompletionMessage> messages=new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(),template));
        messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(), input));
        ChatCompletionRequest chatCompletionRequest     = new ChatCompletionRequest(
                "moonshot-v1-8k",
                messages,
                200,
                0.3f,
                1
        );
        try {
          return getMoonClient().chatCompletion(chatCompletionRequest).getChoices().get(0).getMessage().getContent();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public Flowable<ChatCompletionStreamResponse> stream(String message) {
        List<ChatCompletionMessage> messages = createMessages(message);
        ChatCompletionRequest chatCompletionRequest = createChatCompletionRequest(messages);
        try {
            return  getMoonClient().chatCompletionStream(chatCompletionRequest);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }



    private List<ChatCompletionMessage> createMessages(String message) {
        // Encapsulating the message creation logic for better maintainability
        List<ChatCompletionMessage> messages = new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(), message));
        return messages;
    }

    private ChatCompletionRequest createChatCompletionRequest(List<ChatCompletionMessage> messages) {
        // Encapsulating the request creation logic for better maintainability and readability
        return new ChatCompletionRequest(
                "moonshot-v1-8k",
                messages,
                200,
                0.3f,
                1
        );
    }
}
