//package cn.moonshot.platform;
//
//import com.google.common.net.MediaType;
//import okhttp3.*;
//import org.json.JSONObject;
//
//import java.io.*;
//
//
///**
// * 需要添加依赖
// * https://ai.baidu.com/ai-doc/IMAGERECOGNITION/xlrotqxl8
// * <!-- https://mvnrepository.com/artifact/com.squareup.okhttp3/okhttp -->
// * <dependency>
// *     <groupId>com.squareup.okhttp3</groupId>
// *     <artifactId>okhttp</artifactId>
// *     <version>4.12.0</version>
// * </dependency>
// */
//
//class BdSample {
//
//
//    public static final String APP_ID = "93784603";
//    public static final String API_KEY = "MXSSKTyXxpqTuuJmRVJ4tnSC";
//    public static final String SECRET_KEY = "eRAw1E45jToNE9nNQqvuab8WHABFPW7S";
//
//    static final OkHttpClient HTTP_CLIENT = new OkHttpClient().newBuilder().build();
//
//    public static void main(String []args) throws IOException{
//        MediaType mediaType = MediaType.parse("application/json");
//        RequestBody body = RequestBody.create(mediaType, "");
//        body.writeTo(new FileOutputStream(""));
//        Request request = new Request.Builder()
//                .url("https://aip.baidubce.com/rest/2.0/image-classify/v1/image-understanding/get-result?access_token=" + getAccessToken())
//                .method("POST", body)
//                .addHeader("Content-Type", "application/json")
//                .build();
//        Response response = HTTP_CLIENT.newCall(request).execute();
//        System.out.println(response.body().string());
//
//    }
//
//
//    /**
//     * 从用户的AK，SK生成鉴权签名（Access Token）
//     *
//     * @return 鉴权签名（Access Token）
//     * @throws IOException IO异常
//     */
//    static String getAccessToken() throws IOException {
//        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
//        RequestBody body = RequestBody.create(mediaType, "grant_type=client_credentials&client_id=" + API_KEY
//                + "&client_secret=" + SECRET_KEY);
//        Request request = new Request.Builder()
//                .url("https://aip.baidubce.com/oauth/2.0/token")
//                .method("POST", body)
//                .addHeader("Content-Type", "application/x-www-form-urlencoded")
//                .build();
//        Response response = HTTP_CLIENT.newCall(request).execute();
//        return new JSONObject(response.body().string()).getString("access_token");
//    }
//
//}
