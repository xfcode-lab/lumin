package com.xfcode.ai.pompt;

import cn.moonshot.platform.BaseTest;
import com.xfcode.ai.sdk.ChatModelClient;
import org.junit.Test;

import java.io.IOException;

public class PromptTemplateTest extends BaseTest {
    @Test
    public void testChatCompletion() throws IOException {
        ChatModelClient chatModelClient = new ChatModelClient(apiKey);
        String t= "给出一个{topic} 的广告, 它的价格是 {price} ￥，广告需要能够引起用户的兴趣";
        String value= "topic=冰淇淋，rice=3";
        String resp = chatModelClient.call(t, value);
        System.out.println("result:"+resp);
    }
}
