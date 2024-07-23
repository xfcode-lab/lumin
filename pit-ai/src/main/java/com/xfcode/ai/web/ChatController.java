package com.xfcode.ai.web;


import cn.moonshot.platform.util.bean.ChatCompletionStreamResponse;
import com.xfcode.ai.sdk.ChatModelClient;
import io.reactivex.Flowable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class ChatController {

    private final ChatModelClient chatModelClient;

    @Autowired
    public ChatController(ChatModelClient chatModelClient) {
        this.chatModelClient = chatModelClient;
    }

    @GetMapping("/ai/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        String result = chatModelClient.call(message);
        System.out.println(result);
        Map<String,Object> resp = new HashMap<>();
        resp.put("generation",result );
        return resp;
    }

    @GetMapping("/ai/generateStream")
    public Flowable<ChatCompletionStreamResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return chatModelClient.stream(message);
    }
}