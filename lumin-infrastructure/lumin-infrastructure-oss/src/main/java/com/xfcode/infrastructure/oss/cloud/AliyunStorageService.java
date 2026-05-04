/**
 * Copyright (c) 2018-2020 xfcode.com All rights reserved.
 *
 * https://www.xfcode.com.com
 *
 * 版权所有，侵权必究！
 */

package com.xfcode.infrastructure.oss.cloud;

import com.aliyun.oss.OSSClient;
import com.xfcode.infrastructure.oss.StorageService;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * 阿里云存储
 *
 * @author Mark sunlightcs@gmail.com
 */
public class AliyunStorageService extends StorageService {
    private OSSClient client;

    public AliyunStorageService(CloudStorageConfig config){
        this.config = config;

        //初始化
        init();
    }

    private void init(){
        client = new OSSClient(config.getAliProperties().getAliyunEndPoint(), config.getAliProperties().getAliyunAccessKeyId(),
                config.getAliProperties().getAliyunAccessKeySecret());
    }

    @Override
    public String upload(byte[] data, String path) {
        return upload(new ByteArrayInputStream(data), path);
    }

    @Override
    public String upload(InputStream inputStream, String path) {
        try {
            client.putObject(config.getAliProperties().getAliyunBucketName(), path, inputStream);
        } catch (Exception e){
            throw new RRException("上传文件失败，请检查配置信息", e);
        }

        return config.getAliProperties().getAliyunDomain() + "/" + path;
    }

    @Override
    public String uploadSuffix(byte[] data, String suffix) {
        return upload(data, getPath(config.getAliProperties().getAliyunPrefix(), suffix));
    }

    @Override
    public String uploadSuffix(InputStream inputStream, String suffix) {
        return upload(inputStream, getPath(config.getAliProperties().getAliyunPrefix(), suffix));
    }
}
