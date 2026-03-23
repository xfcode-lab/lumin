package com.xfcode.moonshot;

import com.xfcode.ai.platform.bean.ChatCompletionMessage;
import com.xfcode.ai.platform.bean.ChatMessageRole;
import com.google.gson.Gson;
import com.xfcode.ai.sdk.ChatModelClient;
import lombok.extern.slf4j.Slf4j;
import org.junit.juluminer.api.Test;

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

   @Test
    public  void testVehicleHyLicense()  {
        //图片
        String content = getPlatformClient().getFileContent("cqhhtjqlnl95ajogr7fg");
        List<ChatCompletionMessage> messages=new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(),
                content));
       messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(),
               "请读取该液压挖机机的铭牌，转换为JSON"));
        String rest = new ChatModelClient(apiKey).call(messages);
        log.info(rest);
    }
    @Test
    public  void testTicketDeliver()  {
        //图片
        String content = getPlatformClient().getFileContent("cqhidhec2kuh1601ftb0");
        List<ChatCompletionMessage> messages=new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(),
                content));
       messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(),
               "请读取该送货单，转换为JSON"));
        String rest = new ChatModelClient(apiKey).call(messages);
        log.info(rest);
    }
    @Test
    public  void testTicketDeliverOne()  {
        //图片
//        String content = getPlatformClient().getFileContent("cqhih4ilnl95ajogrm10");
        String content = getMoonClient().getPlatformClient().getFileContent("cumkap4qdqei91ipr8n0");
        List<ChatCompletionMessage> messages=new ArrayList<>();
        messages.add(new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(),
                content));
        messages.add(new ChatCompletionMessage(ChatMessageRole.USER.value(),
                "请读取该送货单，转换为JSON"));
        String rest = new ChatModelClient(apiKey).call(messages);
        log.info(rest);
    }

    @Test
    public  void testTicketDeliverOne2() {
        StringBuffer  input=new StringBuffer("识别混泥土送货单，优先识别时间、车次，本次放量、累计放量，输出json格式的送货单样列，内容包含：" +
                "单位名称-company_name 分局名称-branch_name 编号-document_number  实施日期-product_date 票据编号-no" +
                "工程名称-project_name 生产日期-product_time  施工单位-project_customer 实施日期-trans_time    " +
                "工程地址-project_addr  电话-project_phone 任务单号-task_order_number 卸料时间-unloading_time " +
                "施工部位-project_position  运距-trans_distance 强度等级-strength_grade 落度-distance_slump  配合比编号-mix_ratio_no" +
                "楼号-build_no    浇筑方式-mix_way 搅拌操作员-operator "+
                "运输车-tans_license    车次-car_index 本次方量-current_unit 累计方量-total_unit"+
                "驾驶员-tran_driver 发货员-sender 收货人-receiver   收货人电话-receiver_phone"+
                 "供货单位-supply_unit  " );
//        String content = getPlatformClient().getFileContent("cqhih4ilnl95ajogrm10");
        String content = getPlatformClient().getFileContent("cumkap4qdqei91ipr8n0");
//        String content = getPlatformClient().getFileContent("cqjng3ilnl95ajojmjhg");
        ChatCompletionMessage message = new ChatCompletionMessage(ChatMessageRole.SYSTEM.value(), input.toString());
        ChatCompletionMessage um = new ChatCompletionMessage(ChatMessageRole.USER.value(), content);
        String rest = new ChatModelClient(apiKey).call(message, um);
        System.out.println(rest);
    }


}
