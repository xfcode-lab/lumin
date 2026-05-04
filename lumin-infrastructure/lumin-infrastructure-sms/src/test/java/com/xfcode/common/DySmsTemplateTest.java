package com.xfcode.common;

import com.xfcode.infrastructure.oss.support.DySmsSender;

import java.util.HashMap;
import java.util.Map;

public class DySmsTemplateTest {

    public static void main(String[] args) {
        Map<String, String> obj = new HashMap<>();
        obj.put("code", "1234");
        DySmsSender.sendSms("199900001111", obj,null,null,null);
    }
}
