package com.xfcode.ai;

import com.xfcode.ai.config.AiChatConfiguration;
import com.xfcode.ai.config.AiChatOptionProperties;
import com.xfcode.ai.sdk.ChatModelClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
@SpringBootConfiguration
@Import({AiChatConfiguration.class, AiChatOptionProperties.class})
@ComponentScan(basePackages = "com.xfcode")
public class ChatIntegrationTest {
    @Autowired
    private ChatModelClient chatModelClient;

    @Test
    public void testChat() {
        String response = chatModelClient.call("1+1等于几？");
        System.out.println(response);
    }

    @Test
    public void testChatStream() {
        chatModelClient.stream("1+1等于几？").subscribe(System.out::println);
    }
}
