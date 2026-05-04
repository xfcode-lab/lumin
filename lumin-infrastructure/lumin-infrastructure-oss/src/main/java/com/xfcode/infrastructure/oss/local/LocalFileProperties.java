package com.xfcode.infrastructure.oss.local;


import lombok.Data;

/**
 * 读取项目相关配置
 * 
 * @author guanxf
 */
@Data
public class LocalFileProperties
{    //绑定的域名
    private String domain;
    //路径前缀
    private String prefix;
    //EndPoint /opt/upload
    private String endPoint;
    //BucketName xfcode
    private String bucketName;
}
