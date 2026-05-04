package com.xfcode.infrastructure.oss.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SMS短信 配置属性
 *
 * @author Lion Li
 * @version 4.2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DySmsProperties {

    /**
     * key
     */
    private String uid;

    /**
     * 密匙
     */
    private String accessKeySecret;


}
