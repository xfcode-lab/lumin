package com.xfcode.moonshot;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import com.xfcode.ai.platform.Message;
import com.xfcode.ai.platform.MoonClient;
import com.xfcode.ai.platform.bean.ChatMessageRole;
import com.xfcode.ai.platform.bean.Model;
import com.xfcode.ai.platform.bean.ModelsList;
import org.junit.juluminer.api.Test;

import java.io.IOException;
import java.util.List;


public class Aluminest extends BaseTest {

    @Test
    void getModelList() {
        System.out.println(getPlatformClient().getModelList());
    }
    @Test
    void getModels() {
        MoonClient moonClient = getMoonClient();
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
    void uploadFile() {
        System.out.println(getPlatformClient().uploadFile(FileUtil.file("E:\\WorkSpace\\opensource\\lumin\\lumin-ai\\src\\test\\resources\\file\\form.png")));
    }

    @Test
    void uploadFile2() {
        System.out.println(getPlatformClient().uploadFile(FileUtil.file("E:\\WorkSpace\\opensource\\lumin\\lumin-ai\\src\\test\\resources\\file\\form.jpg")));
    }

    @Test
    void getFileList() {
        System.out.println(getPlatformClient().getFileList());
    }

    @Test
    void deleteFile() {
//        System.out.println(MoonshotAiUtils.deleteFile("co17orilnl9coc91noh0"));
        System.out.println(getPlatformClient().getFileList());
    }

    @Test
    void getFileContent() {
        System.out.println(getPlatformClient().getFileContent("cq7ugqm0atpahkf4agjg"));
    }

    @Test
    void getFileDetail() {
        System.out.println(getPlatformClient().getFileDetail("cq7ugqm0atpahkf4agjg"));
    }

    @Test
    void estimateTokenCount() {
        List<Message> messages = CollUtil.newArrayList(
                new Message(ChatMessageRole.SYSTEM.value(), "你是kimi AI"),
                new Message(ChatMessageRole.USER.value(), "hello")
        );
        System.out.println(getPlatformClient().estimateTokenCount("moonshot-v1-8k", messages));
    }
}
