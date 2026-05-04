package com.xfcode.infrastructure.oss.support;

import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20210111.SmsClient;
import com.tencentcloudapi.sms.v20210111.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20210111.models.SendSmsResponse;
import com.xfcode.common.utils.json.JsonUtils;
import com.xfcode.infrastructure.oss.SmsService;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class TencentSmsTemplateSupport  implements SmsService {
    private TencentSmsProperties properties;

    public TencentSmsTemplateSupport(TencentSmsProperties properties) {
        this.properties = properties;
    }

    @Override
    public SmsResult send(String phones, String templateId, Map<String, String> param) {
        String[] templateArray = new String[]{};
        String[] split = phones.split(",");
        try {
            SendSmsResponse resp = sendSms(templateId, split, templateArray);
            return SmsResult.builder()
                    .isSuccess("OK".equals(resp.getSendStatusSet()[0].getCode()))
                    .message(resp.getSendStatusSet()[0].getMessage())
                    .response(JsonUtils.toJsonString(resp))
                    .build();
        } catch (TencentCloudSDKException e) {
            throw new RuntimeException(e);
        }
    }

    public  SendSmsResponse sendSms(String templateId, String[] phoneNumberSet, String[] templateParamSet) throws TencentCloudSDKException {
        SmsClient client = getSmsClient();
        SendSmsRequest req = new SendSmsRequest();
        req.setSmsSdkAppId(properties.getSdkAppId());
        req.setSignName(properties.getSignName());
        req.setTemplateId(templateId);
        req.setTemplateParamSet(templateParamSet);
        req.setPhoneNumberSet(phoneNumberSet);
        req.setSessionContext("");
        req.setExtendCode("");
        req.setSenderId("");
        return client.SendSms(req);
    }

    private  SmsClient getSmsClient() {
        Credential cred = new Credential(properties.getAccessKeyId(), properties.getAccessKeySecret());
        HttpProfile httpProfile = new HttpProfile();
        httpProfile.setReqMethod("GET");
        httpProfile.setConnTimeout(10);
        httpProfile.setWriteTimeout(10);
        httpProfile.setReadTimeout(10);
        httpProfile.setEndpoint("sms.tencentcloudapi.com");

        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setSignMethod("HmacSHA256");
        clientProfile.setHttpProfile(httpProfile);

        SmsClient client = new SmsClient(cred, "ap-guangzhou", clientProfile);
        return client;
    }
}
