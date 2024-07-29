package cn.moonshot.platform.file;
import cn.moonshot.platform.BaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.init.ResourceReader;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;

public class FileTest extends BaseTest {
    @Test
    void redFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/form.png";
        System.out.println();
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }

    @Test
    void upFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/b.pdf";
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }

    @Test
    void upTestFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/tcase01.png";
        //cqgath1hmfr8f0at7cq0
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }

    @Test
    void upCompanyLicenseFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/company-license.jpg";
        //cqgc4t2lve9p3sbel47g
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }

    @Test
    void upVehicleHeLicenseFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/vehicle-he-license.png";
        //cqhhtjqlnl95ajogr7fg
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }

    @Test
    void upTicketDeliverFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/ticket-deliver.jpg";
        //cqhidhec2kuh1601ftb0
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }
    @Test
    void upTicketDeliverOneFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/ticket-deliver-one.jpg";
        //cqhih4ilnl95ajogrm10
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }

    @Test
    void upTicketDeliverTwoFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/ticket-deliver-two.jpg";
        //cqjng3ilnl95ajojmjhg
        System.out.println(getPlatformClient().uploadFile(getFile(resourceName)));
    }

    public File getFile(String resourceName) {
        // 获取当前类的ClassLoader
        ClassLoader classLoader = ResourceReader.class.getClassLoader();
        // 通过ClassLoader获取资源的URL
        URL resource = classLoader.getResource(resourceName);

        // 检查资源是否存在
        if (resource == null) {
            System.out.println("资源文件不存在: " + resourceName);
            return null;
        }
        try {
            return  new File(resource.toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

}
