
package com.xfcode.infrastructure.oss.cloud;


import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.UploadPartRequest;
import com.qcloud.cos.model.UploadPartResult;
import com.xfcode.infrastructure.oss.StorageService;

import java.io.InputStream;

/**
 * 腾讯云存储
 *
 * @author Mark sunlightcs@gmail.com
 */
public class QcloudStorageService extends StorageService {
    private COSClient client;

    public QcloudStorageService(CloudStorageConfig config){
//        this.config = config;

        //初始化
        init();
    }

    private void init(){
//    	Credentials credentials = new Credentials(config.getQcloudAppId(), config.getQcloudSecretId(),
//                config.getQcloudSecretKey());
//
//    	//初始化客户端配置
//        ClientConfig clientConfig = new ClientConfig();
//        //设置bucket所在的区域，华南：gz 华北：tj 华东：sh
//        clientConfig.setRegion(config.getQcloudRegion());
//
//    	client = new COSClient(clientConfig, credentials);
    }

    @Override
    public String upload(byte[] data, String path) {
        //腾讯云必需要以"/"开头
        if(!path.startsWith("/")) {
            path = "/" + path;
        }

        //上传到腾讯云
//        UploadFileRequest request = new UploadFileRequest(config.getQcloudBucketName(), path, data);

//
//        JSONObject jsonObject = JSONObject.parseObject(response);
//        if(jsonObject.getInteger("code") != 0) {
//            throw new RRException("文件上传失败，" + jsonObject.getString("message"));
//        }

        return config.getQCloudProperties().getQcloudDomain() + path;
    }

    @Override
    public String upload(InputStream inputStream, String path) {
        UploadPartRequest request=new UploadPartRequest();
        request.setInputStream(inputStream);
        UploadPartResult response = client.uploadPart(request);
        return config.getQCloudProperties().getQcloudDomain() + response.getCrc64Ecma();
    }

    @Override
    public String uploadSuffix(byte[] data, String suffix) {
        return upload(data, getPath(config.getQCloudProperties().getQcloudPrefix(), suffix));
    }

    @Override
    public String uploadSuffix(InputStream inputStream, String suffix) {
        return upload(inputStream, getPath(config.getQCloudProperties().getQcloudPrefix(), suffix));
    }
}
