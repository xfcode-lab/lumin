package com.xfcode.blian;

import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.xfcode.ai.platform.DashScopeClient;
import com.xfcode.ai.platform.ext.FileReader;
import com.xfcode.moonshot.BaseTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import java.util.*;

@Slf4j
public class AliSdkTest extends BaseTest {

    private  String apiKey="";

    @Before
    public void printKey() {
        String key = FileReader.getFileContent("deep_seek_key.log");
        log.info(":===========:"+key);
        this.apiKey=key;
    }


    public static void main(String[] args) throws NoApiKeyException, UploadFileException {
        StringBuffer  input=new StringBuffer("识别混泥土送货单，优先识别时间、车次，本次方量、累计放量，输出json格式的送货单样列，内容包含：" +
                "单位名称-company_name 分局名称-branch_name 编号-document_number  实施日期-product_date 票据编号-no" +
                "工程名称-project_name 生产日期-product_time  施工单位-project_customer 实施日期-trans_time    " +
                "工程地址-project_addr  电话-project_phone 任务单号-task_order_number 卸料时间-unloading_time " +
                "施工部位-project_position  运距-trans_distance 强度等级-strength_grade 落度-distance_slump  配合比编号-mix_ratio_no" +
                "楼号-build_no    浇筑方式-mix_way 搅拌操作员-operator "+
                "运输车-tans_license    车次-car_index 本次方量-current_unit 累计方量-total_unit"+
                "驾驶员-tran_driver 发货员-sender 收货人-receiver   收货人电话-receiver_phone"+
                "供货单位-supply_unit  " );
        List<Map<String, Object>> content = Arrays.asList(
//                Collections.singletonMap("image", "http://t01zm6fm7.hn-bkt.clouddn.com/ticket-deliver-one.jpg"),
                Collections.singletonMap("image", "http://t01zm6fm7.hn-bkt.clouddn.com/ticket-deliver.jpg"),
                Collections.singletonMap("text", input));
        String key = FileReader.getFileContent("ali_key.log");
        DashScopeClient client = new DashScopeClient(key);
        client.simpleMultiModalConversationCall(content);
    }

}
