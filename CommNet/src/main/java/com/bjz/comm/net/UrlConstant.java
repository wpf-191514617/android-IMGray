package com.bjz.comm.net;

/**
 * http或https请求地址常量
 */
public class UrlConstant {

    //判断ip在国内还是国外
    public static final String GET_IP_LOCATION = "http://ip-api.com/json/";
    //文件上传
    public static final String PUBLISH_FILE_UPLOAD_URL = "/mediasvc/upload";
    /**
     * 修改文件下载路径
     *
     * @last-modifier: S
     * @last-modify-date: 2021/04/30
     */
    //图片视频下载的host地址
    public static final String PICTURE_VIDEO_DOWNLOAD_HOST = "https://impyq.gz.bcebos.com/";
    //图片文件下载路径，使用上面的，不需要进行拼接
    @Deprecated
    public static final String PICTURE_FILE_URI_PATH = "mediasvc/download/";
    //视频文件下载路径
    @Deprecated
    public static final String VIDEO_FILE_URI_PATH = "";

    //朋友圈正式地址
    public static final String BASE_FC_URL = "https://106.13.253.35/";
    //朋友圈测试地址
    public static final String BASE_FC_TEST_URL = "http://m.bjz.com/";
    //朋友圈本地测试地址
    public static final String BASE_FC_LOCAL_TEST_URL = "http://192.200.1.242:1999/";
    //朋友圈视频播放域名
    public static final String BASE_URL_FC_VIDEO = "https://impyq.gz.bcebos.com/";

    //小程序正式ip地址
//    public static String BASE_MINI_PROGRAM_URL = "http://152.32.170.248/";//正式
//    public static final String BASE_MINI_PROGRAM_URL = "https://applet.cailiao.im/";
    public static final String BASE_MINI_PROGRAM_URL = "https://106.13.253.90/";
    //小程序灰度测试服ip地址
    public static final String BASE_MINI_PROGRAM_TEST_URL = "http://192.168.1.4:20000/";

    //游戏正式ip地址
    public static final String BASE_MINI_GAME_URL = "https://game.cailiao.im";
    //游戏测试ip地址
    public static final String BASE_MINI_GAME_TEST_URL = "http://game.bjz.com/";

    //直播正式ip地址
    public static final String BASE_LIVE_URL = "https://live.cailiao.im/";


    //朋友圈正式的agent
//    private static final String USER_AGENT_STR_FC = "prod";
    public static final String USER_AGENT_FC = "mm-v1";
    //小程序正式的agent
    public static final String USER_AGENT_MINI_PROGRAM = "applet-v1";
    //游戏正式的agent
    public static final String USER_AGENT_GAME = "game-v1";
    //直播正式的user-agent
    public static final String USER_AGENT_LIVE = "live-v1";
    //钱包小程序测试环境的agent
    public static final String USER_AGENT_GRAY_TEST = "beta";
    public static final String URL_HUAN_HUI_HOST = "https://wealthextend.huanhuit.com/";

}
