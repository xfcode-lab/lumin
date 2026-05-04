/**
 * Copyright (c) 2018-2020 xfcode.com All rights reserved.
 *
 * https://www.xfcode.com.com
 *
 * 版权所有，侵权必究！
 */

package com.xfcode.infrastructure.oss;


import com.xfcode.infrastructure.oss.cloud.*;
import com.xfcode.infrastructure.oss.local.LocalStorageService;

/**
 * 文件上传Factory
 *
 * @author Mark sunlightcs@gmail.com
 */
public final class OSSFactory {
    public static StorageService build(CloudStorageConfig config){
        if(config.getType() == OssType.QINIU.getValue()){
            return new QiniuStorageService(config);
        }else if(config.getType() == OssType.ALIYUN.getValue()){
            return new AliyunStorageService(config);
        }else if(config.getType() == OssType.QCLOUD.getValue()){
            return new QcloudStorageService(config);
        }
        else if(config.getType() == OssType.LOCAL.getValue()){
            return new LocalStorageService(config);
        }
        return null;
    }

}
