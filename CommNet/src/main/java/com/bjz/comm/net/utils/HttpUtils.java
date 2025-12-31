package com.bjz.comm.net.utils;

import android.text.TextUtils;
import android.webkit.URLUtil;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.UrlConstant;

public class HttpUtils {
    //服务器返回链接
    private static String remoteUrl = "";
    //服务器返回小程序链接
    private static String remoteMPUrl = "";
    //服务器返回游戏链接
    private static String remoteGameUrl = "";
    //请求的token
    private static String requestToken = "";


    public static HttpUtils getInstance() {
        return HttpUtils.Holder.INSTANCE;
    }


    private static class Holder {
        private static final HttpUtils INSTANCE = new HttpUtils();
    }


    /**
     * 获取小程序的agent
     */
    public String getUserAgentMP() {
        return !BuildVars.DEBUG_VERSION ? UrlConstant.USER_AGENT_MINI_PROGRAM : UrlConstant.USER_AGENT_GRAY_TEST;
    }

    /**
     * 获取朋友圈的agent
     */
    public String getUserAgentFC() {
        return !BuildVars.DEBUG_VERSION ? UrlConstant.USER_AGENT_FC : UrlConstant.USER_AGENT_GRAY_TEST;
    }

    /**
     * 获取游戏的agent
     */
    public String getUserAgentGame() {
        return !BuildVars.DEBUG_VERSION ? UrlConstant.USER_AGENT_GAME : UrlConstant.USER_AGENT_GRAY_TEST;
    }

    /**
     * 获取签名
     */
    public String getAuthorization() {
        if (TextUtils.isEmpty(requestToken)) {
            requestToken = AppPreferenceUtil.getString("authorization", "");
        }
        return requestToken;
    }

    /**
     * 设置签名
     */
    public void setAuthorization(String authorization) {
        AppPreferenceUtil.putString("authorization", authorization);
        requestToken = authorization;
    }

    /**
     * 清除authorization
     */
    public void clearCache() {
        setAuthorization("");
    }

    /**
     * 获取朋友圈url
     */
    public String getFcBaseUrl() {
        return BuildVars.DEBUG_VERSION ? UrlConstant.BASE_FC_LOCAL_TEST_URL : getFcRemoteUrl();
    }

    /**
     * 获取朋友圈url
     */
    public String getFcBaseVideoUrl() {
//        return BuildVars.DEBUG_VERSION ? UrlConstant.BASE_FC_TEST_URL : getFcRemoteUrl();
        return BuildVars.DEBUG_VERSION ? UrlConstant.BASE_FC_LOCAL_TEST_URL : UrlConstant.BASE_URL_FC_VIDEO;
    }

    public String getBaseFileUrl() {
        return getFcBaseUrl() + UrlConstant.PICTURE_FILE_URI_PATH;
    }

    /**
     * 获取朋友圈url
     */
    private String getFcRemoteUrl() {
        if (TextUtils.isEmpty(remoteUrl)) {
            String remoteUrl = AppPreferenceUtil.getString("LocalFcUrl", "");
            if (!TextUtils.isEmpty(remoteUrl) && !URLUtil.isNetworkUrl(remoteUrl)) {
                remoteUrl = "https://" + remoteUrl;
                setFcRemoteUrl(remoteUrl);
            }
            if (!TextUtils.isEmpty(remoteUrl)) {
                HttpUtils.remoteUrl = remoteUrl;
            } else {
                HttpUtils.remoteUrl = UrlConstant.BASE_FC_URL;
            }
        }
        return remoteUrl;
    }

    /**
     * 设置朋友圈url
     */
    public void setFcRemoteUrl(String remoteUrl) {
        AppPreferenceUtil.putString("LocalFcUrl", remoteUrl);
        HttpUtils.remoteUrl = remoteUrl;
    }

    /**
     * 获取小程序url
     *
     * @return
     */
    public String getMPBaseUrl() {
        return BuildVars.DEBUG_VERSION ? UrlConstant.BASE_MINI_PROGRAM_TEST_URL : getMPRemoteUrl();
    }

    /**
     * 获取小程序url
     *
     * @return
     */
    private String getMPRemoteUrl() {
        if (TextUtils.isEmpty(remoteMPUrl)) {
            String localMPUrl = AppPreferenceUtil.getString("LocalMPUrl", "");
            if (!TextUtils.isEmpty(localMPUrl) && !URLUtil.isNetworkUrl(localMPUrl)) {
                localMPUrl = "https://" + localMPUrl;
                setFcRemoteUrl(localMPUrl);
            }
            if (!TextUtils.isEmpty(localMPUrl)) {
                HttpUtils.remoteMPUrl = localMPUrl;
            } else {
                HttpUtils.remoteMPUrl = UrlConstant.BASE_MINI_PROGRAM_URL;
            }
        }
        return remoteMPUrl;
//        return UrlConstant.BASE_MINI_PROGRAM_URL;
    }

    /**
     * 设置小程序的url
     */
    public void setMPRemoteUrl(String remoteMPUrl) {
        AppPreferenceUtil.putString("LocalMPUrl", remoteMPUrl);
        HttpUtils.remoteMPUrl = remoteMPUrl;
    }

    /**
     * 获取小程序url
     */
    public String getGameBaseUrl() {
        return BuildVars.DEBUG_VERSION ? UrlConstant.BASE_MINI_GAME_TEST_URL : getGameRemoteUrl();
    }

    /**
     * 获取朋友圈文件下载url
     */
    public String getDownloadFileUrl() {
        return UrlConstant.PICTURE_VIDEO_DOWNLOAD_HOST;
//        return getFcBaseUrl() + UrlConstant.PICTURE_FILE_URI_PATH;
    }

    /**
     * 获取朋友圈视频文件下载url
     */
    public String getDownloadVideoFileUrl() {
        return UrlConstant.PICTURE_VIDEO_DOWNLOAD_HOST;
//        return getFcBaseVideoUrl() + UrlConstant.VIDEO_FILE_URI_PATH;
    }

    /**
     * 获取小程序游戏的url
     */
    private String getGameRemoteUrl() {
        if (TextUtils.isEmpty(remoteGameUrl)) {
            String localMPUrl = AppPreferenceUtil.getString("LocalGameUrl", "");
            if (!TextUtils.isEmpty(localMPUrl) && !URLUtil.isNetworkUrl(localMPUrl)) {
                localMPUrl = "https://" + localMPUrl;
                setFcRemoteUrl(localMPUrl);
            }
            if (!TextUtils.isEmpty(localMPUrl)) {
                HttpUtils.remoteGameUrl = localMPUrl;
            } else {
                HttpUtils.remoteGameUrl = UrlConstant.BASE_MINI_GAME_URL;
            }
        }
        return remoteGameUrl;
    }

    /**
     * 设置小程序游戏的url
     */
    public void setGameRemoteUrl(String remoteMPUrl) {
        AppPreferenceUtil.putString("LocalGameUrl", remoteMPUrl);
        HttpUtils.remoteGameUrl = remoteMPUrl;
    }

    public String getHuanHuiHostUrl() {
        return UrlConstant.URL_HUAN_HUI_HOST;
    }
}
