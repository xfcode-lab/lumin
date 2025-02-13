package cn.moonshot.platform;

import cn.hutool.core.collection.CollUtil;
import cn.moonshot.platform.util.MoonClient;
import cn.moonshot.platform.util.bean.*;
import cn.moonshot.platform.util.ext.FileReader;
import cn.moonshot.platform.util.ext.ImgChat;
import cn.moonshot.platform.util.ext.ImgUrl;
import com.google.gson.Gson;
import com.xfcode.ai.sdk.ChatModelClient;
import io.reactivex.Flowable;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class SdkTest extends BaseTest {
    @Test
  public  void testModels() {
        MoonClient moonClient = new MoonClient(apiKey);
        try {
            ModelsList models = moonClient.getModels();
            for (Model model : models.getData()) {
                System.out.println(model.getId());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    void chat(){
        List<ChatCompletionMessage> messages = CollUtil.newArrayList(
                new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(), "你是kimi AI"),
                new ChatCompletionMessage(ChatMessageRole.USER.value(), "hello")
        );
       String  reply = new ChatModelClient(apiKey).call(messages);
       log.info(reply);
    }

    @Test
    void chatImg(){
        List<ImgChat> imgChats=new ArrayList<>();
        String resourceName = "file/ticket-deliver-one.jpg";
        String base64= FileReader.getBase64File(resourceName);
        ImgUrl imageUrl = new ImgUrl(base64);
        ImgChat img=new ImgChat(imageUrl);
        ImgChat text=new ImgChat("读取该送货单的数据");
        imgChats.add(img);
        imgChats.add(text);
        String content = new Gson().toJson(imgChats);

        List<ChatCompletionMessage> messages = CollUtil.newArrayList(
                new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(), "你是kimi,擅长图片识别"),
                new ChatCompletionMessage(ChatMessageRole.USER.value(), content)
        );
        String  reply = new ChatModelClient(apiKey).call(messages);
        log.info(reply);
    }



    @Test
    void chatSteam(){
        Flowable<ChatCompletionStreamResponse> reply = new ChatModelClient(apiKey).stream("详细介绍一下你自己");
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
