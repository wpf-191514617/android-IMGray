package im.rightkinghts.network;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.ui.hui.friendscircle.okhttphelper.MD5Utils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class OSSNet {

    public interface OSSCallback {
        void onSuccess(String text);
        void onFail();
    }

    public void initOssNet(OSSCallback call) {
        mCallback = call;
        initOssUrl();
        sendOSSRequest();
    }
    private String[] oss_list;

    private String initOssUrl() {
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("YYYYMMdd");
        String format = dateFormat.format(date);
        String setting = NetworkConstant.ENABLE_SETTING;//环境
        String md5_tong = MD5Utils.getMD5String(setting + format);
        String md5_tong_1 = MD5Utils.getMD5String(setting + format + "1");
        String md5_tong_2 = MD5Utils.getMD5String(System.currentTimeMillis() + (Math.random() * 100) + "");
        String md5_txt = MD5Utils.getMD5String(setting + format + "Android");
        Log.d("bond", "环境时间：" + setting + format);
        Log.d("bond", "md5_tong：" + md5_tong + "  " + md5_tong_1 + "  " + md5_tong_2 + " md5_txt:" + md5_txt);
        System.out.println("环境时间：" + setting + format);
        System.out.println("md5_tong：" + md5_tong + "  " + md5_tong_1 + "  " + md5_tong_2 + " md5_txt:" + md5_txt);
        //oss地址
        oss_list = new String[]{
                "https://" + md5_tong + "." + NetworkConstant.OSS_URL + "/" + md5_txt + ".txt",
                "https://" + md5_tong_1 + "." + NetworkConstant.OSS_URL + "/" + md5_txt + ".txt",
                "https://" + md5_tong_2 + "." + NetworkConstant.OSS_URL + "/" + md5_txt + ".txt",
        };
        return oss_list[ossIndex];
    }

    private OSSCallback mCallback;
    private int ossIndex = 0;

    private void sendOSSRequest() {
        if (oss_list == null){
            initOssUrl();
        }
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        builder.connectTimeout(5000, TimeUnit.SECONDS);
        builder.readTimeout(5000, TimeUnit.SECONDS);
        OkHttpClient client = builder.build();
        Request request = new Request.Builder()
                .url(oss_list[ossIndex])
                .get()
                .build();
        client.newCall(request).enqueue(new Callback() {
            Handler mainHandler = new Handler(Looper.getMainLooper());

            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("bond", "oss失败URL = " + oss_list[ossIndex]);
                Log.e("bond", "oss获取失败 = " + e.toString());
                if (ossIndex < oss_list.length -1) {
                    ossIndex++;
                    sendOSSRequest();
                }else {
                    if (mCallback != null){
                        mCallback.onFail();
                    }
                }

            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String text = response.body().string();
                    Log.e("bond", "oss获取成功 = " + text);
                    if (mCallback != null) {
                        mainHandler.post(() -> mCallback.onSuccess(text));
                    }
                } else {
                    Log.e("bond", "oss解析失败URL = " + oss_list[ossIndex]);
                    if (ossIndex < oss_list.length -1) {
                        ossIndex++;
                        sendOSSRequest();
                    }
                }
            }
        });
    }
}
