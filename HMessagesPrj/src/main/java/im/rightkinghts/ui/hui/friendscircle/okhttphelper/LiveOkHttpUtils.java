package im.rightkinghts.ui.hui.friendscircle.okhttphelper;

import com.bjz.comm.net.UrlConstant;
import com.bjz.comm.net.utils.HttpUtils;
import com.zhy.http.okhttp.OkHttpUtils;

import java.io.IOException;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.UserConfig;
import okhttp3.Response;

/**
 * 旧版朋友圈okHttp请求
 */
public class LiveOkHttpUtils {
    //    public static final String USER_AGENT_STR = "prod";
    public static String REMOTE_URL = "";


    public static Response doGetSyn(String url) {
        Response response = null;
        try {
            response = OkHttpUtils
                    .get()
                    .addHeader("User-Agent", UrlConstant.USER_AGENT_LIVE)
                    .addHeader("authorization", getTokenFromLocal())
                    .addHeader("user-id", String.valueOf(AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id))
                    .url(url)
                    .build()
                    .execute();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return response;
    }

    /**
     * 获取本地token
     *
     * @return String
     */
    private static String getTokenFromLocal() {
        return HttpUtils.getInstance().getAuthorization();
    }
}
