package com.xfcode.infrastructure.oss.local;

import com.xfcode.infrastructure.oss.StorageService;
import com.xfcode.infrastructure.oss.cloud.CloudStorageConfig;
import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

public class LocalStorageService extends StorageService {
    private LocalFileProperties localFileProperties;
    private String rootPath;
    private String endPointPath;
    // 支持的图片扩展名
    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );

    public LocalStorageService(CloudStorageConfig config) {
        this.localFileProperties=config.getLocalFileProperties();
        this.rootPath= localFileProperties.getEndPoint()+ "/";
        if (localFileProperties.getBucketName() != null){
            this.endPointPath= localFileProperties.getBucketName()+ "/" ;
        }
    }


    @Override
    public String upload(byte[] data, String path) {
        try {

            // 创建完整路径
            String fullPath =rootPath+endPointPath+ path;
            File file = new File(fullPath);
            
            // 确保目录存在
            File parentDir = file.getParentFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            // 检查是否为图片并进行压缩处理
            if (isImageFile(path) && data.length > 200 * 1024) { // 大于200KB才压缩
                byte[] compressedData = compressImage(data);
                if (compressedData != null) {
                    data = compressedData;
                }
            }
            
            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(data);
            }
            
            // 返回访问URL
            return localFileProperties.getDomain() + endPointPath + path;
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public String uploadSuffix(byte[] data, String suffix) {
        // 生成路径
        String path = getPath(null, suffix);
        return upload(data, path);
    }

    @Override
    public String upload(InputStream inputStream, String path) {
        try {
            // 将InputStream转换为byte[]
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            int nRead;
            byte[] data = new byte[1024];
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            byte[] byteArray = buffer.toByteArray();
            
            return upload(byteArray, path);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public String uploadSuffix(InputStream inputStream, String suffix) {
        // 生成路径
        String path = getPath(null, suffix);
        return upload(inputStream, path);
    }
    
    /**
     * 判断是否为图片文件
     * @param path 文件路径
     * @return 是否为图片
     */
    private boolean isImageFile(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }
        
        String extension = getFileExtension(path).toLowerCase();
        return IMAGE_EXTENSIONS.contains(extension);
    }
    
    /**
     * 获取文件扩展名
     * @param path 文件路径
     * @return 文件扩展名
     */
    private String getFileExtension(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        
        int lastDotIndex = path.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < path.length() - 1) {
            return path.substring(lastDotIndex + 1);
        }
        
        return "";
    }
    
    /**
     * 压缩图片
     * @param data 原始图片数据
     * @return 压缩后的图片数据
     */
    private byte[] compressImage(byte[] data) {
        try {
            // 图片大小；其中data.length获取的是字节，除以1024可以得到以kb为单位的文件大小
            long size = data.length / 1024;
            
            // 图片对象
            BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(data));
            if (bufferedImage == null) {
                return null; // 不是有效的图片
            }
            
            // 图片宽度
            int width = bufferedImage.getWidth();
            
            // 使用Thumbnailator实现图片压缩，通过大小与尺寸的判断，保证图片最优
            float scale = 1f;
            float quality = 1f;
            
            // 如果像素宽度大于3000,则缩放到原图一半大小，否则不改变尺寸
            if (width > 3000) {
                scale = 0.5f;
            }
            // 如果像素宽度大于1500,则缩放到原图80%大小，否则不改变尺寸
            if (width > 1500) {
                scale = 0.8f;
            }
            // 如果图片大于3000kb，则压缩到原图的50%质量
            if (size > 3000) {
                quality = 0.5f;
            }
            // 如果图片大于1500kb，则压缩到原图的80%质量
            if (size > 1500) {
                quality = 0.8f;
            }
            
            // 大于200kb才压缩
            if (size > 200) {
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                // 去掉图片冗余信息后可以有效压缩图像，同时又不会损害图像的有效信息。
                Thumbnails.of(new ByteArrayInputStream(data))
                        .scale(scale) // 值在0到1之间,1f就是原图大小,0.5就是原图的一半大小
                        .outputQuality(quality) // 值也是在0到1,越接近于1质量越好,越接近于0质量越差
                        .toOutputStream(outputStream);
                return outputStream.toByteArray();
            } else {
                return data;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return data; // 压缩失败时返回原始数据
        }
    }
}