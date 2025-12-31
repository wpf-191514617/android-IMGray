package im.rightkinghts.ui.constants;

import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.ui.ChatActivity;

/**
 * Copyright (C), 2019,
 * <p>
 * <p>
 * <p>
 * version: 1.0
 * create-date:  2019/12/3 17:56
 * last-modify-date:  2019/12/3 17:56
 * description:
 */
public interface Constants {

    //API的版本
    String API_VERSION = "0.0.1";

    //每页默认显示数据数量
    int PAGE_SIZE = 20;

    //分页加载开始的页码
    int PAGE_START_OFFSET = 1;

    //隐私政策地址
    String URL_PRIVACY_POLICY = "file:///android_asset/h5/privacyAgreement/PrivacyAgreement.html";
    //用户协议
    String URL_USER_AGREEMENT = "file:///android_asset/h5/privacyAgreement/UserAgreement.html";


    /**
     * 聊天页面中顶部的菜单userId和accessHash
     */
    class DialogsFragmentTopMenuConfig {

        public final long userId;
        public final String accessHash;
        public String text;

        DialogsFragmentTopMenuConfig(int userId, String accessHash) {
            this.userId = userId;
            this.accessHash = accessHash;
        }

        //聊天页面通知userId和accessHash
        private static DialogsFragmentTopMenuConfig Notification;

        public static DialogsFragmentTopMenuConfig getNotification() {
            return Notification != null ? Notification : (Notification = new DialogsFragmentTopMenuConfig(
                    774000, "687868799549883333")
            );
        }


        //聊天页面活动userId和accessHash
        private static DialogsFragmentTopMenuConfig Activity;

        public static DialogsFragmentTopMenuConfig getActivity() {
            return Activity != null ? Activity : (Activity = new DialogsFragmentTopMenuConfig(
                    771000, "6878687995360233124")
            );
        }


        //聊天页面公告userId和accessHash
        private static DialogsFragmentTopMenuConfig Announcement;

        public static DialogsFragmentTopMenuConfig getAnnouncement() {
            return Announcement != null ? Announcement : (Announcement = new DialogsFragmentTopMenuConfig(
                    772000, "6878687995361233134")
            );
        }


        //聊天互动通知userId和accessHash
        private static DialogsFragmentTopMenuConfig Interaction;

        public static DialogsFragmentTopMenuConfig getInteraction() {
            return Interaction != null ? Interaction : (Interaction = new DialogsFragmentTopMenuConfig(
                    773000, "6878687995361232324")
            );
        }

        /**
         * 是否是官方账号
         */
        public static boolean isOfficalCode(int userId) {
            return userId == 777000;
        }

        public static boolean isSystemCode(long dialogId) {
            return getNotification().userId == dialogId
                    || getActivity().userId == dialogId
                    || getAnnouncement().userId == dialogId
                    || getInteraction().userId == dialogId;
        }

        public static boolean isSystemNotificationCode(long dialogId) {
            return getNotification().userId == dialogId;
        }

        public static boolean isSystemActivityCode(long dialogId) {
            return getActivity().userId == dialogId;
        }

        public static boolean isSystemAnnouncementCode(long dialogId) {
            return getAnnouncement().userId == dialogId;
        }

        public static boolean isSystemInteractionCode(long dialogId) {
            return getInteraction().userId == dialogId;
        }
    }


    /**
     * 聊天页面中点击消息弹出menu的处理的type
     * {@link ChatActivity#getMessageType(MessageObject)}
     */
    enum ChatSelectionPopMenuEnum {

        MSG_SEND_RETRY,//0 消息重新发送
        MSG_DELETE,//1 消息删除
        MSG_FORWARD,//2 消息转发

        MSG_COPY1,//3 复制
        MSG_COPY2,//16 复制

        PIC_SAVE_TO_GALLERY1,//4 图片保存到相册
        PIC_SAVE_TO_GALLERY2,//7 图片保存到相册

        LANGUAGE_OR_THEME,//5 安装语言包 or 应用主题

        MSG_SHARE, //6 消息分享
        MSG_REPLAY,//8 消息回复

        STICKER_OR_MASKS,//9 贴纸或装饰

        MSG_DOWNLOAD,//10 消息文件下载
        MSG_EDIT,//12 消息重新编辑

        MSG_PIN,//13 消息置顶
        MSG_UNPIN,//14 消息取消置顶

        CONTACT_ADD,//15 添加联系人

        MSG_FAVE_ADD,//20 添加到收藏
        MSG_FAVE_REMOVE,//21 从收藏中移除

        MSG_COPY_LINK,//22 消息复制链接
        MSG_REPORT,//23 消息举报
        MSG_CANCEL_SENDING,//24 取消发送

        QR_CODE_PARSE,//27 二维码识别

        CALL_BACK_OR_CALL_AGAIN,//18 电话回拨或者电话重拨
        CALL1,//19 拨打电话
        CALL2,//17 拨打电话

        POLL_CANCEL,//25 取消投票
        POLL_STOP,//26 停止投票

        GIF_SAVE,//11 消息保存gif库中
        GIF_REMOVE,//31 消息从gif库中移除

        MSG_SEND_NOW,//100 消息发送

        MSG_SCHEDULE_EDIT_TIME,//102 消息编辑发送时间

        TRANSLATE,//101 翻译
        TRANSLATE_CANCEL,//103 取消翻译
    }


    String SDK_INIT_TAG = "SDKINIT ";
}
