/**
 * Copyright (c) 2018-2020 xfcode.com All rights reserved.
 * <p>
 * https://www.xfcode.com.com
 * <p>
 * 版权所有，侵权必究！
 */

package com.xfcode.infrastructure.oss.cloud;

import com.xfcode.infrastructure.oss.local.LocalFileProperties;
import lombok.Data;

import java.io.Serializable;

/**
 * 云存储配置信息
 *
 * @author Mark sunlightcs@gmail.com
 */
@Data
public class CloudStorageConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    //类型 0:本地,1：七牛  2：阿里云  3：腾讯云
    private Integer type;

    private AliCloudProperties aliProperties;
    private QCloudProperties qCloudProperties;
    private QiNiuCloudProperties qiNiuCloudProperties;
    private LocalFileProperties localFileProperties;

}
