package com.xfcode.moonshot;

import com.xfcode.ai.platform.MoonClient;
import com.xfcode.ai.platform.PlatformClient;
import com.xfcode.ai.platform.ext.FileReader;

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
