package cn.moonshot.platform;

import cn.moonshot.platform.util.MoonClient;
import cn.moonshot.platform.util.PlatformClient;
import cn.moonshot.platform.util.ext.FileReader;

public class BaseTest {
    /***
     * 请更换为自己的key
     */
    public  String apiKey="";

    public PlatformClient getPlatformClient() {
        this.apiKey= FileReader.getFileContent("deep_seek_key.log");
        return new MoonClient(apiKey).getPlatformClient();
    }
    public MoonClient getMoonClient() {
        this.apiKey= FileReader.getFileContent("deep_seek_key.log");
        return new MoonClient(apiKey);
    }
}
