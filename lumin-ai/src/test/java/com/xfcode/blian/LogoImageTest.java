package com.xfcode.blian;

import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesis;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisParam;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisResult;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.xfcode.ai.platform.ext.FileReader;

/**
 * 简单的图片生成测试类
 */
public class LogoImageTest {

    public static void main(String[] args) {

            // 从文件读取API密钥
            String apiKey = FileReader.getFileContent("ali_key.log");
            System.out.println("API Key loaded: " + (apiKey != null && !apiKey.isEmpty()));
            
            if (apiKey == null || apiKey.isEmpty()) {
                System.err.println("请确保 ali_key.log 文件存在且包含有效的阿里云API密钥");
                return;
            }
            
            // 创建图片合成实例
            ImageSynthesis imageSynthesis = new ImageSynthesis();
            
            // 构建参数
            ImageSynthesisParam param = ImageSynthesisParam.builder()
                    .apiKey(apiKey)
                    .model("wanx-v1")
                    .prompt("云朵英语cloudenglish.cn，生成一个logo")
                    .size("1024*1024")
                    .n(1)
                    .build();
            
            System.out.println("开始生成图片...");
            
            // 调用API生成图片
        ImageSynthesisResult result = null;
        try {
            result = imageSynthesis.call(param);
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        }

        // 输出结果信息
            System.out.println("请求ID: " + result.getRequestId());
            System.out.println("输出信息: " + result.getOutput());
            System.out.println("使用情况: " + result.getUsage());
            
            if (result.getOutput() != null) {
                System.out.println("任务状态: " + result.getOutput().getTaskStatus());
                if (result.getOutput().getTaskId() != null) {
                    System.out.println("任务ID: " + result.getOutput().getTaskId());
                }
                if (result.getOutput().getResults() != null && !result.getOutput().getResults().isEmpty()) {
                    System.out.println("生成的图片信息: " + result.getOutput().getResults().get(0));
                }
            }

    }
}