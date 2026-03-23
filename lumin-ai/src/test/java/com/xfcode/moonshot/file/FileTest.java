package com.xfcode.moonshot.file;
import com.xfcode.moonshot.BaseTest;
import com.xfcode.ai.platform.ext.FileReader;
import org.junit.juluminer.api.Test;

public class FileTest extends BaseTest {
    @Test
    void redFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/form.png";
        System.out.println();
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }

    @Test
    void upFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/b.pdf";
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }

    @Test
    void upTestFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/tcase01.png";
        //cqgath1hmfr8f0at7cq0
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }

    @Test
    void upCompanyLicenseFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/company-license.jpg";
        //cqgc4t2lve9p3sbel47g
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }

    @Test
    void upVehicleHeLicenseFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/vehicle-he-license.png";
        //cqhhtjqlnl95ajogr7fg
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }

    @Test
    void upTicketDeliverFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/ticket-deliver.jpg";
        //cqhidhec2kuh1601ftb0
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }
    @Test
    void upTicketDeliverOneFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/ticket-deliver-one.jpg";
        //cqhih4ilnl95ajogrm10
        //cumkap4qdqei91ipr8n0
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }

    @Test
    void getTicketDeliverOneBase64File() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/ticket-deliver-one.jpg";
        //cqhih4ilnl95ajogrm10
        //cumkap4qdqei91ipr8n0
        System.out.println(FileReader.getBase64File(resourceName));
    }

    @Test
    void upTicketDeliverTwoFile() {
        // 假设我们要读取的文件名为"example.txt"
        String resourceName = "file/ticket-deliver-two.jpg";
        //cqjng3ilnl95ajojmjhg
        System.out.println(getPlatformClient().uploadFile(FileReader.getFile(resourceName)));
    }


}
