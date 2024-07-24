package cn.moonshot.platform;

import cn.moonshot.platform.util.bean.ChatCompletionMessage;
import cn.moonshot.platform.util.bean.ChatMessageRole;
import com.google.gson.Gson;
import com.xfcode.ai.sdk.ChatModelClient;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class SdkFileContentTest  extends BaseTest {

    @Test
    public  void testChat() throws InterruptedException {

        //pdf
//        String content = MoonshotAiUtils.getFileContent("cq7va460atpahkf4b24g");
        //图片
        String content = getPlatformClient().getFileContent("cq7vlrqtnn0t8799jds0");
        ChatCompletionMessage contentMessage = new Gson().fromJson(content, ChatCompletionMessage.class);

        List<ChatCompletionMessage> messages=new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(),
                contentMessage.getContent()));
       messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(),
               "请转换为JSON"));
        String rest = new ChatModelClient(apiKey).call(messages);
        log.info(rest);
    }

    @Test
    public  void testCompanyLicense()  {
        //图片
        String content = getPlatformClient().getFileContent("cqgc4t2lve9p3sbel47g");
        List<ChatCompletionMessage> messages=new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(),
                content));
       messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(),
               "读取企业营业执照，请转换为JSON"));
        String rest = new ChatModelClient(apiKey).call(messages);
        log.info(rest);
    }


}
