package im.rightkinghts.network;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.ui.hui.friendscircle.okhttphelper.MD5Utils;
import im.rightkinghts.ui.utils.AesUtils;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class OSSChat {


    private static OSSChat instance;

    public static synchronized OSSChat getInstance() {
        if (instance == null) {
            instance = new OSSChat();
        }
        return instance;
    }

    public interface OSSChatCallback {
        void onSuccess(String text);
        void onFail();
    }

    public String serverUrl;

    public void sendOSSRequest(OSSChatCallback ossChatCallback) {
        if (!TextUtils.isEmpty(serverUrl)){
            ossChatCallback.onSuccess(serverUrl);
            return;
        }
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        builder.connectTimeout(5000, TimeUnit.SECONDS);
        builder.readTimeout(5000, TimeUnit.SECONDS);
        OkHttpClient client = builder.build();
        Request request = new Request.Builder()
                .url(getUrl())
                .get()
                .build();
        client.newCall(request).enqueue(new Callback() {
            Handler mainHandler = new Handler(Looper.getMainLooper());

            @Override
            public void onFailure(Call call, IOException e) {
                Log.d("bond", "oss获取失败 = " + e.toString());
                mainHandler.post(ossChatCallback::onFail);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String text = response.body().string();
                    Log.d("bond", "客服链接获取成功 = " + text);
                    try {
                        byte[] rets = AesUtils.decryptYunceng(text);
                        String retStr = new String(rets);
                        serverUrl = retStr;
                        mainHandler.post(() -> ossChatCallback.onSuccess(retStr));
                    } catch (Exception e) {
                        Log.d("bond", "客服链接解密失败 = " + e.toString());
                        mainHandler.post(ossChatCallback::onFail);
                    }

                } else {
                    Log.d("bond", "客服链接获取失败 = " + response.toString());
                    mainHandler.post(ossChatCallback::onFail);
                }
            }
        });
    }

    private String getUrl() {
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("YYYYMMdd");
        String format = dateFormat.format(date);
        String setting = NetworkConstant.ENABLE_SETTING;//环境
        String md5_tong = MD5Utils.getMD5String(setting + format);
        Log.d("bond", "环境时间：" + setting + format);
        return "https://" + md5_tong + "." + NetworkConstant.OSS_URL + "/" + BuildVars.COMPANY_TAG + "_osschat.txt";
    }
}
