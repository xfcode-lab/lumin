package com.xfcode.ai;

import com.xfcode.ai.platform.bean.ChatCompletionStreamChoice;
import com.xfcode.ai.platform.bean.ChatCompletionStreamResponse;
import com.xfcode.ai.platform.ext.FileReader;
import com.xfcode.ai.platform.ext.ImgChat;
import com.xfcode.ai.platform.ext.ImgUrl;
import com.xfcode.ai.platform.DeepSeekClient;
import com.google.gson.Gson;
import io.reactivex.Flowable;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class DeepSeekTest {

    private  String apiKey="";

    @Before
    public void printKey() {
        String key = FileReader.getFileContent("deep_seek_key.log");
        log.info(":===========:"+key);
        this.apiKey=key;
    }

    @Test
    public void testChat() {
        DeepSeekClient chatModelClient = new DeepSeekClient(apiKey);
        String response = chatModelClient.call("","1+1=?");
        System.out.println(response);
    }

    @Test
    public  void chatSteam(){
        List<ImgChat> imgChats=new ArrayList<>();
        String resourceName = "file/ticket-deliver-one.jpg";
        String base64= FileReader.getBase64File(resourceName);
        ImgUrl imageUrl = new ImgUrl(base64);
        ImgChat img=new ImgChat(imageUrl);
        ImgChat text=new ImgChat("请描述这个图片");
        imgChats.add(img);
        imgChats.add(text);
        String content = new Gson().toJson(imgChats);

        Flowable<ChatCompletionStreamResponse> reply = new DeepSeekClient(apiKey).stream(content);
        try {
            reply.subscribe(
                    streamResponse -> {
                        if (streamResponse.getChoices().isEmpty()) {
                            return;
                        }
                        for (ChatCompletionStreamChoice choice : streamResponse.getChoices()) {
                            String finishReason = choice.getFinishReason();
                            if (finishReason != null) {
                                log.info("finish reason: " + finishReason);
                                continue;
                            }
                            log.info("delta: " + choice.getDelta().getContent());
                        }
                    },
                    error -> {
                        error.printStackTrace();
                    },
                    () -> {
                        log.info("complete");
                    }
            );
        } catch (Exception e) {
            throw new IllegalStateException("调用失败",e);
        }
    }
}
