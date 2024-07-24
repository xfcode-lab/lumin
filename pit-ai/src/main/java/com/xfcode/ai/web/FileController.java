package com.xfcode.ai.web;


import com.xfcode.ai.sdk.ChatModelClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class FileController {

    @Autowired
    private  ChatModelClient chatModelClient;
    @GetMapping("/ai/file")
    public Map generate(@RequestParam("file") MultipartFile file) {
        String result = null;
        try {
            result = chatModelClient.getMoonClient().getPlatformClient().uploadFile(file.getBytes(),file.getName());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Map<String,Object> resp = new HashMap<>();
        resp.put("generation",result );
        return resp;
    }
}