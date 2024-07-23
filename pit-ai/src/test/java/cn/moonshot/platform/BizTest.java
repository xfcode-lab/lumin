package cn.moonshot.platform;
import com.xfcode.ai.sdk.ChatModelClient;
import org.junit.jupiter.api.Test;

import java.io.IOException;
public class BizTest extends BaseTest {
    @Test
    public void testChatCompletion() throws IOException {
        ChatModelClient chatModelClient = new ChatModelClient(apiKey);
       String t= "使用模版：{\"from\":\"山西襄垣\",\"to\":\"猪到海南\",\"phone\":\"13133178703\"},转换为json：";
       String value= "山东日照有饲料到张家界，需要13米挂车，明天装，3车，可长期合作 19323614559";
        String resp = chatModelClient.call(t, value);
        System.out.println("result:"+resp);
    }
}
