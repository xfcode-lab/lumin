package com.xfcode.infrastructure.oss.support;

import com.xfcode.infrastructure.oss.SmsService;
import com.xfcode.infrastructure.oss.exception.SmsException;
import com.xfcode.common.utils.BaseStringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Aliyun 短信模板
 *
 * @author Lion Li
 * @version 4.2.0
 */
@Slf4j
public class DySmsTemplateSupport implements SmsService {

    private DySmsProperties properties;

    public DySmsTemplateSupport(DySmsProperties properties) {
        this.properties = properties;
    }

    @Override
    public SmsResult send(String phones, String templateId, Map<String, String> param) {
        if (BaseStringUtils.isBlank(phones)) {
            throw new SmsException("手机号不能为空");
        }
        if (BaseStringUtils.isBlank(templateId)) {
            throw new SmsException("模板ID不能为空");
        }
        String res= DySmsSender.sendSms(phones, param,properties.getUid(),properties.getAccessKeySecret(),templateId);
        log.info("发送结果为:{}",res);
        return  new SmsResult(true,res,res,null);
    }

}
