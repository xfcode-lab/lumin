package com.xfcode.bd;

import com.xfcode.ext.bd.BdClient;
import com.xfcode.ext.bd.BdHttpCaller;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

import java.io.IOException;

@Slf4j
public class ImgBdTest {
    public static final String API_KEY = "";
    public static final String SECRET_KEY = "";


    @Test
    public void testHttpCaller() throws IOException {
        BdHttpCaller bdHttpCaller = new BdHttpCaller(API_KEY, SECRET_KEY);
        String path="E:\\WorkSpace\\opensource\\lumin\\lumin-ai\\src\\test\\resources\\file\\apple8.jpg";
        String res = bdHttpCaller.getImgText(bdHttpCaller.getFileContentAsBase64(path,true));
        log.info("res:{}",res);
    }

    @Test
    public void testImages() throws IOException {
        BdClient bdClient = new BdClient(API_KEY, SECRET_KEY);
        String path="E:\\WorkSpace\\opensource\\lumin\\lumin-ai\\src\\test\\resources\\file\\apple8.jpg";
        String res = bdClient.getImgNamed(path);
        log.info("res:{}",res);
    }
}
