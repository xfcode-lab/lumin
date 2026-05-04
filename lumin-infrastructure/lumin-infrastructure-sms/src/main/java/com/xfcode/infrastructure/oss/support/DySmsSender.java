package com.xfcode.infrastructure.oss.support;

import com.xfcode.common.utils.http.HttpUtils;
import com.xfcode.common.utils.json.JsonUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @Description: 云信短信接口
 * @author: zy
 * @date: 2021年03月30日 11:43
 */
@Slf4j
public class DySmsSender {
    public static String sendSms(String phone, Map<String, String> param, String uid
            , String accessKeySecret, String template){
        String url = "http://api.sms.cn/sms";
        try {
            return HttpUtils.sendPost(url,
                    "ac=send&uid=" +uid+
                            "&pwd=" +accessKeySecret+
                            "&template=" +template+
                            "&mobile="+phone+"&content="+ JsonUtils.toJsonString(param));
        }catch (Exception e){
            log.info("短信接口返回异常----------------"+e.getMessage());
        }
        return null;
    }

}
