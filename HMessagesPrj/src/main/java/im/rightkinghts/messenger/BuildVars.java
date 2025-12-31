package im.rightkinghts.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import im.rightkinghts.messenger.R;


/**
 * Copyright (C), 2019
 * <p>
 *
 * @version 1.0
 * @date 2019/11/26 15:28
 * @description 内部控制标志
 */
public class BuildVars {

    /**
     * DEBUG_VERSION 是否是调试版本
     * DEBUG_PRIVATE_VERSION
     * LOGS_ENABLED
     * USE_CLOUD_STRINGS
     * CHECK_UPDATES
     * <p>
     * <p>
     * APP_ID
     * APP_HASH
     * <p>
     * HOCKEY_APP_HASH
     * HOCKEY_APP_HASH_DEBUG
     * <p>
     * SMS_HASH
     * PLAYSTORE_APP_URL
     * <p>
     * BUILD_VERSION_STRING
     * BUILD_VERSION
     * <p>
     * VOIP_DEBUG   是否允许电话调试日志
     * CHECK_UPDATES
     */

    public static int APP_ID = 30915;
    public static String APP_HASH = "fb9f0bb7fdd0760c354cc3d80cecb1d9";

    //版本code
    public static int BUILD_VERSION = 1;

    //版本version
    public static String BUILD_VERSION_STRING = "1.0.0";
    public static boolean VOIP_DEBUG = ApplicationLoader.applicationContext.getResources().getBoolean(R.bool.voip_debug);
    //是否是调试版本
    public static boolean DEBUG_VERSION = ApplicationLoader.applicationContext.getResources().getBoolean(R.bool.debug_version);
    //是否开启log日志
    public static boolean LOGS_ENABLED = ApplicationLoader.applicationContext.getResources().getBoolean(R.bool.logs_enabled);
    //    public static boolean LOGS_ENABLED = true;
    public static boolean RELEASE_VERSION = ApplicationLoader.applicationContext.getResources().getBoolean(R.bool.release);
    public static boolean DEBUG_PRIVATE_VERSION = true;
    public static boolean USE_CLOUD_STRINGS = true;

    public static String SMS_HASH = "";
    public static String PLAYSTORE_APP_URL = "";
    //个人版
    public static final int EDITION_PERSONAL = 0;
    //版本类型
    public static int EDITION = EDITION_PERSONAL;
    //公司tag
    public static final String COMPANY_TAG = "Bftb";
    //英文名称,用户创建文件夹
    public static final String EN_APP_NAME = "Bftb";
    // 骚扰电话拦截
    public static boolean PHONE_CHECK = false;


    //////// 登录注册配置 ////////////
    // 注册账号长度最小值
    public static final int SIGN_UP_ACCOUNT_MIN_LENGTH = 5;
    // 注册账号长度最大值
    public static final int SIGN_UP_ACCOUNT_MAX_LENGTH = 32;
    //注册页面是否开启登录需要邀请码功能
    public static final boolean ENABLE_SUPPORT_SIGN_UP_INVITE_CODE = false;
    // 是否展示背景视频
    public static final boolean IS_SHOW_VIDEO_BG = true;
    //是否显示图形验证码
    public static final boolean ENABLE_SUPPORT_IMAGE_CODE = false;
    //注册页面是否支持确认密码
    public static final boolean ENABLE_SUPPORT_SIGN_UP_CONFIRM_PASSWORD = false;
    //登录,注册页面是否需要"用户协议"勾选框
    public static final boolean ENABLE_SIGN_PAGE_AGREEMENT_CHECKBOX = false;
    //注册页面是否是第一个页面
    public static final boolean ENABLE_SIGN_UP_PAGE_IS_FIRST = true;
    // 是否只要登录，不要注册
    public static final boolean ENABLE_ONLY_LOGIN = false;
    //完善资料页面是否开启注册时需要上传头像
    public static final boolean ENABLE_SIGN_UP_USER_AVATAR = true;
    //完善资料页面是否开启注册时需要输入昵称
    public static final boolean ENABLE_SIGN_UP_USER_NICKNAME = true;
    //完善资料页面是否开启注册时需要选择性别
    public static final boolean ENABLE_SIGN_UP_USER_GENDER = true;
    //完善资料页面是否开启注册时需要选择出生日期
    public static final boolean ENABLE_SIGN_UP_USER_DATE_BIRTHDAY = true;
    //是否使用谷歌验证码
    public static final boolean ENABLE_USE_GOOGLE_VERIFICATION_CODE = true;
    // 是否使用谷歌新协议
    public static final boolean ENABLE_USE_GOOGLE_VERIFICATION_CODE_NEW = true;
    //是否开启两部验证
    public static final boolean ENABLE_TWO_STEP_CHECK= false;
    // 是否开启授权码授权登录
    public static final boolean ENABLE_AUTHORIZATION_CODE_LOGIN = true;



    ////////////// 聊天页相关配置 /////////////////////
    // 红包功能开关
    public static boolean WALLET_RED_PACKET_ENABLE = false;
    //是否展示在线状态
    public static final boolean ENABLE_SUPPORT_ONLINE_STATUE_SHOW = true;
    // 是否支持视频
    public static final boolean ENABLE_SUPPORT_VIDEO_CALL = false;
    // 是否支持语音
    public static final boolean ENABLE_SUPPORT_VOICE_CALL = false;
    //是否支持加密聊天
    public static final boolean ENABLE_SUPPORT_SECRET_CHAT = false;
    //是否显示群在线人数数量
    public static final boolean ENABLE_SHOW_GROUP_ONLINE_COUNTS = true;
    // 是否开启非群主管理员不可查看群成员列表
    public static final boolean ENABLE_SHOW_GROUP_LIST_NON_ADMIN = false;
    //是否开启聊天页中底部弹出menu中的发送位置的开关
    public static final boolean ENABLE_CHAT_ATTACH_LOCATION_TOGGLE = false;
    //是否开启聊天页中底部弹出menu中的文件的开关
    public static final boolean ENABLE_CHAT_DOCUMENT_TOGGLE = false;
    //是否开启聊天页面 消息已编辑 状态
    public static final boolean ENABLE_CHAT_HAD_EDIT= false;
    //是否允许视频保存
    public static final boolean APP_ALLOW_SAVE_VIDEO = true;
    // 是否允许保持图片
    public static final boolean APP_ALLOW_SAVE_IMAGE = true;
    // 是否也许转发视频
    public static final boolean APP_ALLOW_REPOST_VIDEO = true;
    // 是否也许转发图片
    public static final boolean APP_ALLOW_REPOST_IMAGE = true;
    // 是否屏蔽删除联系人
    public static final boolean ENABLE_SHIELD_DELETE_CONTACT = true;
    //是否屏蔽删除消息
    public static final boolean ENABLE_SHIELD_DELETE_MESSAGE = true;
    //是否开启退出群组
    public static final boolean APP_OUT_GROUP=true;
    // 是否屏蔽群分享的内容
    public static final boolean ENABLE_SHIELD_GROUP_SHARE= false;
    // 不是群主或管理员，是否禁止查看群人数
    public static final boolean APP_NOT_GROUP_ADMIN=false;
    // 是否开启添加好友功能
    public static final boolean OPEN_ADD_FRIENDS = true;
    // 是否隐藏编辑消息
    public static final boolean ENABLE_SHIELD_EDIT_MESSAGE = true;
    // 是否展示邀请更多
    public static final boolean ENABLE_SHOW_INVITE_MORE = true;

    /// ////// 个人中心相关配置 //////////////
    // 钱包开关
    public static boolean WALLET_ENABLE = true;
    //是否开启在线客服开关
    public static boolean ENABLE_ME_ONLINE_SERVICE = false;
    //是否开启我的页面中的关于按钮
    public static boolean ENABLE_ME_ABOUT_APP = false;
    // 是否屏蔽在线状态设置
    public static final boolean ENABLE_SHIELD_ONLINE_STATUE_SET = true;
    //是否支持用户在个人资料编辑里修改性别
    public static final boolean ENABLE_SUPPORT_MODIFY_USER_GENDER_IN_USER_PAGE = false;
    //活动会话
    public static final boolean ENABLE_SHOW_SESSION_ACTIVE= false;
    //是否可以修改一次账号
    public static final boolean ENABLE_EDIT_ACCOUNT= true;
    // 是否屏蔽用户名账号配置
    public static final boolean ENABLE_SHIELD_ACCOUNT_CONFIG = true;
    // 是否展示接待号账号
    public static final boolean ENABLE_SHOW_Reception_Number = false;
    // 个人详情是否开启备注功能
    public static final boolean ENABLE_PERSONAL_DETAIL_NOTE = true;
    //是否隐藏充值按钮
    public static final boolean HIDE_CHARGE_BUTTON = false;
    //是否隐藏提现按钮
    public static final boolean HIDE_WITHDRAW_BUTTON = false;
    // 是否展示个人二维码
    public static final boolean ENABLE_QR_CODE = false;



    /// ////////  系统配置 //////////////////
    //是否支持OpenInstall功能
    public static final boolean ENABLE_SUPPORT_OPEN_INSTALL = true;
    //设置默认语言
    public static final boolean ENABLE_SUPPORT_OPEN_DEFAULT_LANGUAGE = false;
    //是否开启主页底部中间显示WebView的独立item
    public static final boolean ENABLE_HOME_PAGE_SHOW_WETAB_BOTTOM = false;
    //是否开启主页底部中间显示 第二个 WebView的独立item
    public static final boolean ENABLE_HOME_PAGE_SHOW_WETAB_SIX_BOTTOM = false;
    //是否开启主页底部中间的item的图标使用网络图标而非本地图标
    public static final boolean ENABLE_HOME_PAGE_BOTTOM_ITEM_SHOW_NET_PIC = false;
    //是否设置系统号为越南语
    public static final boolean ENABLE_CHANGE_SYSTEM_NAME = false;
    //系统号越南语
    public static final String SYSTEM_NAME = "số hệ thống";
    //是否开启免密登录
    public static final boolean APP_OPEN_MM = false;
    // 是否需要展示小程序验证码
    public static final boolean ENABLE_SHOW_MINI_PROGRAM_VERIFICATION_CODE = false;
    //是否禁止使用模拟器
    public static final boolean DISABLE_EMULATOR_INSTALL = true;

    //是否打开收藏夹
    public static final boolean APP_OPEN_Collection = false;
    // 充值提现是否弹框提示
    public static final boolean ENABLE_CHARGE_WITHDRAW_TIP = true;
    //是否允许添加或退出账号
    public static final boolean ALLOW_ADD_OUT_ACCOUNT = true;
    // 是否展示小程序悬浮框
    public static final boolean ENABLE_SHOW_MINI_PROGRAM_FLOATING_BOX = false;
    // 是否展示红包详情内，红包剩余金额的显示
    public static final boolean IS_SHOW_RED_PACKET_AMOUNT = true;
    // 限制红包最大金额数
    public static final String MAX_REDPKT = "10000";

    //是否展示 谁领取了您的红包
    public static final boolean ENABLE_CHAT_SHOW_WHO_TAKE_RED_PACKET= false;

    static {
        if (ApplicationLoader.applicationContext != null) {
            SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("systemConfig", Context.MODE_PRIVATE);
            //LOGS_ENABLED = sharedPreferences.getBoolean("logsEnabled", DEBUG_VERSION);
        }
    }
}
