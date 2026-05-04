package com.xfcode.infrastructure.oss;

public enum OssType {
    /**
     * 本地文件存储
     */
    LOCAL(0),
    /**
     * 七牛云
     */
    QINIU(1),
    /**
     * 阿里云
     */
    ALIYUN(2),
    /**
     * 腾讯云
     */
    QCLOUD(3),
    /***
     * MIN_IO
     */
    MIN_IO(4);

    private int value;

    OssType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
