package im.rightkinghts.network;

import android.text.TextUtils;
import android.util.Base64;

import com.google.android.exoplayer2.util.Log;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class DohNet {

    public interface DohCallback {
        void onSuccess(DOHBean bean);

        void onFail();
    }

    private DohCallback mCallback;
    private int dohIndex = 0;

    public void sendDohRequest(DohCallback callback) {
        mCallback = callback;
        initUrlDOH();
    }

    public void initUrlDOH() {
        String url = NetworkConstant.HOST[dohIndex];
        OkHttpClient client = new OkHttpClient();
        HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();
        urlBuilder.addQueryParameter("name", NetworkConstant.dohDomain);
        urlBuilder.addQueryParameter("type", "1");

        Log.e("bond", "开始获取doh ====" + url);
        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .addHeader("Content-Type", "application/dns-json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
                Log.e("bond", "doh获取失败,url = " + url);
                if (dohIndex < NetworkConstant.HOST.length - 1) {
                    dohIndex++;
                    initUrlDOH();
                } else {
                    mCallback.onFail();
                }

            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    Log.e("bond", "doh获取成功");
                    String dohData = "";
                    try {
                        dohData = dataDecryption(responseData);
                    } catch (Exception e) {
                        response.body().close();
                        Log.e("bond", "doh解密失败");
                    }
                    if (!TextUtils.isEmpty(dohData)) {
                        Gson gson = new Gson();
                        DOHBean bean = gson.fromJson(dohData, DOHBean.class);
                        mCallback.onSuccess(bean);
                        return;
                    }
                }
                Log.e("bond", "doh获取失败,url = " + url);
                if (dohIndex < NetworkConstant.HOST.length - 1) {
                    dohIndex++;
                    initUrlDOH();
                } else {
                    mCallback.onFail();
                }

            }
        });
    }

    // 解密
    private String dataDecryption(String base64EncodedString) throws Exception {
        Log.d("bond", "解密串: " + base64EncodedString.toString());
        if (NetworkConstant.isEncryptionDOH) {

            // 解码Base64编码的字符串
            byte[] decodedBytes = Base64.decode(base64EncodedString, Base64.DEFAULT);

            if (decodedBytes.length < 16) {
                return "";
            }

            byte[] ivBytes = Arrays.copyOfRange(decodedBytes, 0, 16);
            Log.d("bond", String.format("iv加密串: %s", Arrays.toString(ivBytes)));
            byte[] dataBytes = Arrays.copyOfRange(decodedBytes, 16, decodedBytes.length);

            // 创建密钥
            SecretKeySpec secretKeySpec = new SecretKeySpec(NetworkConstant.DOH_AEC_KEY.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
            // 创建Cipher对象
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            // 初始化Cipher对象
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);

            // 执行解密操作
            byte[] decryptedBytes = cipher.doFinal(dataBytes);

            // 将字节转换为字符串
            String str = new String(decryptedBytes, "UTF-8");
            Log.d("bond", "解密后的字符串: " + str);

            return str;
        } else {
            // 创建密钥
            SecretKeySpec secretKeySpec = new SecretKeySpec(NetworkConstant.DOH_AEC_KEY.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(NetworkConstant.DOH_AEC_IV_KEY.getBytes());
            // 创建Cipher对象
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            // 初始化Cipher对象
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);

            // 解码Base64编码的字符串
            byte[] decodedBytes = Base64.decode(base64EncodedString, Base64.DEFAULT);

            // 执行解密操作
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);

            // 将字节转换为字符串
            String str = new String(decryptedBytes, "UTF-8");
            Log.d("bond", "解密后的字符串: " + str);

            return str;

        }

    }
}
