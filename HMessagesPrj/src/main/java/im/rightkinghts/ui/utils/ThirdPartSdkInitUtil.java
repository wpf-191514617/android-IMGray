package im.rightkinghts.ui.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.net.http.HttpResponseCache;

import com.bjz.comm.net.factory.SSLSocketClient;
import com.google.android.exoplayer2.util.Log;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.footer.ClassicsFooter;
import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.log.LoggerInterceptor;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.hui.friendscircle_v1.player.config.VideoPlayerConfig;
import im.rightkinghts.ui.hui.friendscircle_v1.player.factory.ExoPlayerFactory;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.views.NormalRefreshHeader;
import okhttp3.OkHttpClient;

/**
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/6/21 17:23
 * @last-modify-date: 2021/6/21 18:35
 * @description: 所有三方sdk初始化的工具类
 */
public class ThirdPartSdkInitUtil implements Constants {

    private static final String TAG = "ThirdPartSdkInit";

    private static volatile boolean sdkIsInit;


    public static void initOtherSdk(Context applicationContext) {
        if (applicationContext == null) {
            return;
        }
        if (BuildVars.LOGS_ENABLED) {
            FileLog.d(SDK_INIT_TAG + " ===> ThirdPartSdkInitUtil initOtherSdk ===> start , sdkIsInit = " + sdkIsInit);
        }
        if (sdkIsInit) {
            return;
        }
        sdkIsInit = true;

        //下拉刷新的默认样式
        SmartRefreshLayout.setDefaultRefreshHeaderCreator((context, layout) -> {
            layout.setPrimaryColors(Theme.getColor(Theme.key_windowBackgroundGray), Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            return new NormalRefreshHeader(context);//.setTimeFormat(new DynamicTimeFormat("更新于 %s"));
        });
        //上拉加载更多的默认样式
        SmartRefreshLayout.setDefaultRefreshFooterCreator((context, layout) -> {
            layout.setPrimaryColors(Theme.getColor(Theme.key_windowBackgroundGray), Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            return new ClassicsFooter(context);
        });

        // 网络工具
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new LoggerInterceptor("fcokhttp", true))
                .connectTimeout(10000L, TimeUnit.MILLISECONDS)
                .readTimeout(20000L, TimeUnit.MILLISECONDS)
                .sslSocketFactory(SSLSocketClient.getSSLSocketFactory())//配置
                .hostnameVerifier(SSLSocketClient.getHostnameVerifier())//配置
                //其他配置
                .build();
        OkHttpUtils.initClient(okHttpClient);

        if (isMainProcess(applicationContext)) {
            if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) {
            OpenInstallUitl.init(applicationContext);
        }
    }

        //视频播放器
        VideoPlayerManager.loadConfig(
                new VideoPlayerConfig.Builder(applicationContext)
                        .buildPlayerFactory(new ExoPlayerFactory(applicationContext))
                        .enableSmallWindowPlay()
                        .enableCache(true)
                        .enableLog(true)
                        .build()
        );

        //缓存
        try {
            File cache = new File(applicationContext.getCacheDir(), "http");
            HttpResponseCache.install(cache, 256 * 1024 * 1024);
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (BuildVars.LOGS_ENABLED) {
            FileLog.d(SDK_INIT_TAG + " ===> ThirdPartSdkInitUtil initOtherSdk ===> end , sdkIsInit = " + sdkIsInit);
        }
    }


    /**
     * 判断当前进程是否是应用的主进程
     */
    private static boolean isMainProcess(Context applicationContext) {
        int pid = android.os.Process.myPid();
        ActivityManager activityManager = (ActivityManager) applicationContext.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningAppProcessInfo appProcess : activityManager.getRunningAppProcesses()) {
            if (appProcess.pid == pid) {
                return applicationContext.getApplicationInfo().packageName.equals(appProcess.processName);
            }
        }
        return false;
    }

}
