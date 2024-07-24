package cn.moonshot.platform;

import cn.moonshot.platform.util.bean.ChatCompletionMessage;
import cn.moonshot.platform.util.bean.ChatMessageRole;
import com.xfcode.ai.sdk.ChatModelClient;
import org.junit.jupiter.api.Test;

public class TestCaseTest extends BaseTest {
    @Test
    void chat(){
        StringBuffer  input=new StringBuffer("你是测试工程师，擅长输出json格式的测试用例，测试用例内容包含：用例编号-caseNumber 功能模块-module 测试对象-testObject 用例名称-caseName 前置条件-precondition 操作步骤-operationSteps 预期结果-expectedResult  测试结果-testResult 测试人员-tester 设计日期-createAt");
        ChatCompletionMessage message = new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(), input.toString());
        ChatCompletionMessage um = new ChatCompletionMessage(ChatMessageRole.USER.value(), "测试手机号码");
        String rest = new ChatModelClient(apiKey).call(message, um);
        System.out.println(rest);
    }

    @Test
    public  void testChat() {
        StringBuffer  input=new StringBuffer("你是测试工程师，擅长输出json格式的测试用例，测试用例内容包含：用例编号-caseNumber 功能模块-module 测试对象-testObject 用例名称-caseName 前置条件-precondition 操作步骤-operationSteps 预期结果-expectedResult  测试结果-testResult 测试人员-tester 设计日期-createAt");
        String content = getPlatformClient().getFileContent("cqgath1hmfr8f0at7cq0");
        ChatCompletionMessage message = new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(), input.toString());
        ChatCompletionMessage um = new ChatCompletionMessage(ChatMessageRole.USER.value(), content);
        String rest = new ChatModelClient(apiKey).call(message, um);
        System.out.println(rest);
    }
}
