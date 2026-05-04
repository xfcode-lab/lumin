package com.xfcode.infrastructure.oss;

import com.xfcode.infrastructure.oss.exception.SmsException;
import com.xfcode.infrastructure.oss.support.AliyunSmsTemplateSupport;
import com.xfcode.infrastructure.oss.support.DySmsTemplateSupport;
import com.xfcode.infrastructure.oss.support.TencentSmsTemplateSupport;

public class SmsCaller {
    public static SmsService build(SmsProperties config){
        if(config.getType() .equals( SmsType.ALI)){
            return new AliyunSmsTemplateSupport(config.getAliSmsProperties());
        }else if(config.getType().equals( SmsType.SMS_CN)){
            return new DySmsTemplateSupport(config.getDySmsProperties());
        }
        else if(config.getType().equals( SmsType.TENCENT)){
            return new TencentSmsTemplateSupport(config.getTencentSmsProperties());
        }
       throw  new SmsException("未支持的短信配置类型");
    }
}
