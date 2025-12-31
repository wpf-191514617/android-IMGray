package im.rightkinghts.ui.hui.friendscircle_v1.utils;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;

import androidx.annotation.ColorInt;
import androidx.core.content.ContextCompat;

import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.dialogs.FcDialog;
import im.rightkinghts.ui.fragments.BaseFmts;
import im.rightkinghts.ui.hui.friendscircle_v1.base.BaseFcFragment;


/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/1/9 11:13
 * @description: 朋友圈弹窗的工具类
 */

public class FcDialogUtil {

    /**
     * 影藏此条动态    对方的
     */
    public static void chooseIsSetOtherFcItemPrivacyDialog(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("provicy_other_fc_item", R.string.provicy_other_fc_item);
        String content = LocaleController.getString("provicy_other_fc_item_sure", R.string.provicy_other_fc_item_sure);
        setDialog(fragment, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
    }

    /**
     * 删除此条动态   我自己的
     */
    public static void chooseIsDeleteMineItemDialog(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("fc_delete_mine", R.string.fc_delete_mine);
        String content = LocaleController.getString("fc_delete_mine_sure", R.string.fc_delete_mine_sure);
        setDialog(fragment, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
    }

    /**
     * 删除我的相册里的图片或视频
     */
    public static void showDeleteAlbumItemDialog(Object fragment, int urlType, boolean hasSameGroup, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = "";
        String content = "";
        String deleteTips = LocaleController.getString("Delete", R.string.Delete);
        if (urlType == 2) {
            content = LocaleController.getString("fc_delete_fc_video", R.string.fc_delete_fc_video);
        } else {
            if (hasSameGroup) {
                content = LocaleController.getString("fc_delete_fc_multiple_pictures", R.string.fc_delete_fc_multiple_pictures);
                deleteTips = LocaleController.getString("DeleteAll", R.string.DeleteAll);
            } else {
                content = LocaleController.getString("fc_delete_fc_pictures", R.string.fc_delete_fc_pictures);
            }
        }

        if (fragment instanceof BaseFragment) {
            BaseFragment fmt = (BaseFragment) fragment;
            setDialog(fmt, title, content, deleteTips, LocaleController.getString("Cancel", R.string.Cancel), Color.parseColor("#F74C31"), Color.parseColor("#3BBCFF"), OnConfirmClickListener, onDismissListener);
        } else if (fragment instanceof BaseFmts) {
            BaseFmts fmt = (BaseFmts) fragment;
            setDialog(fmt, title, content, deleteTips, LocaleController.getString("Cancel", R.string.Cancel), Color.parseColor("#F74C31"), Color.parseColor("#3BBCFF"), OnConfirmClickListener, onDismissListener);
        } else if (fragment instanceof BaseFcFragment) {
            BaseFcFragment fmt = (BaseFcFragment) fragment;
            setDialog(fmt, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
        }
    }

    /**
     * 删除此条评论   我自己的
     */
    public static void chooseIsDeleteCommentDialog(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("fc_delete_comment", R.string.fc_delete_comment);
        String content = LocaleController.getString("fc_delete_comment_sure", R.string.fc_delete_comment_sure);
        setDialog(fragment, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
    }

    /**
     * 取消关注
     *
     * @param fragment
     * @param isFemale               是否是女性
     * @param OnConfirmClickListener
     * @param onDismissListener
     */
    public static void chooseCancelFollowedDialog(Object fragment, boolean isFemale, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("fc_cancel_followed", R.string.fc_cancel_followed);
        String tips = "";
        if (isFemale) {
            tips = LocaleController.getString("fc_cancel_followed_her_tips", R.string.fc_cancel_followed_her_tips);
        } else {
            tips = LocaleController.getString("fc_cancel_followed_him_tips", R.string.fc_cancel_followed_him_tips);
        }
        setDialog(fragment, title, tips, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
    }

    /**
     * 隐藏他的所有的动态
     */
    public static void choosePrivacyAllFcDialog(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("fc_no_look_theyfc", R.string.fc_no_look_theyfc);
        String content = LocaleController.getString("fc_no_look_theyfc_sure", R.string.fc_no_look_theyfc_sure);
        setDialog(fragment, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
    }

    /**
     * f发布界面  确定删除这张图片
     */
    public static void isDeleteThisPic(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("image_select_tip", R.string.image_select_tip);
        String content = LocaleController.getString("friendscircle_publish_delete_photo", R.string.friendscircle_publish_delete_photo);
        if (fragment instanceof BaseFragment) {
            BaseFragment fmt = (BaseFragment) fragment;
            setDialog(fmt, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel),
                    OnConfirmClickListener, onDismissListener);
        } else if (fragment instanceof BaseFmts) {
            BaseFmts fmt = (BaseFmts) fragment;
            setDialog(fmt, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
        } else if (fragment instanceof BaseFcFragment) {
            BaseFcFragment fmt = (BaseFcFragment) fragment;
            setDialog(fmt, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
        }
    }

    /**
     * f发布界面  确定删除这个视频
     */
    public static void isDeleteThisVideo(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("image_select_tip", R.string.image_select_tip);
        String content = LocaleController.getString("friendscircle_publish_delete_video", R.string.friendscircle_publish_delete_video);
        setDialog(fragment, title, content, LocaleController.getString("OK", R.string.OK), LocaleController.getString("Cancel", R.string.Cancel), OnConfirmClickListener, onDismissListener);
    }

    /**
     * 退出发布
     */
    public static void exitPublish(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("image_select_tip", R.string.image_select_tip);
        String content = LocaleController.getString("friendscircle_publish_exit_tip", R.string.friendscircle_publish_exit_tip);
        int btnColor = ContextCompat.getColor(ApplicationLoader.applicationContext, R.color.color_FF2ECEFD);
        setDialog(fragment, title, content, LocaleController.getString(R.string.PublishDoSave), LocaleController.getString(R.string.PublishDoNotSave), btnColor, btnColor, OnConfirmClickListener, onDismissListener);
    }

    /**
     * 发布失败   单选
     */
    public static void publishError(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("image_select_tip", R.string.image_select_tip);
        String content = LocaleController.getString("friendscircle_publish_fail", R.string.friendscircle_publish_fail);
        setDialog(fragment, title, content, LocaleController.getString("OK", R.string.OK), null, OnConfirmClickListener, onDismissListener);
    }

    /**
     * 服务器繁忙   单选
     */
    public static void publishServerBusyError(Object fragment, FcDialog.OnConfirmClickListener OnConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        String title = LocaleController.getString("image_select_tip", R.string.image_select_tip);
        String content = LocaleController.getString("friendscircle_publish_server_busy", R.string.friendscircle_publish_server_busy);
        if (fragment instanceof BaseFragment) {
            BaseFragment fmt = (BaseFragment) fragment;
            setDialog(fmt, title, content, LocaleController.getString("OK", R.string.OK), null, OnConfirmClickListener, onDismissListener);
        } else if (fragment instanceof BaseFmts) {
            BaseFmts fmt = (BaseFmts) fragment;
            setDialog(fmt, title, content, LocaleController.getString("OK", R.string.OK), null, OnConfirmClickListener, onDismissListener);
        }
    }

    public static void setDialog(Object fragment, String title, String content, String confirmText, String cancelText, FcDialog.OnConfirmClickListener onConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        setDialog(fragment, title, content, confirmText, cancelText, 0, 0, onConfirmClickListener, onDismissListener);
    }

    /**
     * 显示对话框
     *
     * @param fragment               只能是{@link BaseFragment} or {@link BaseFmts}
     * @param title                  标题
     * @param content                内容
     * @param confirmText            确定按钮文本
     * @param cancelText             取消按钮文本
     * @param onConfirmClickListener 确定按钮点击回调
     * @param onDismissListener      消失监听
     */
    public static void setDialog(Object fragment, String title, String content, String confirmText, String cancelText, @ColorInt int confirmTextColor, @ColorInt int cancleTextColor, FcDialog.OnConfirmClickListener onConfirmClickListener, Dialog.OnDismissListener onDismissListener) {
        Context context = null;
        if (fragment instanceof BaseFragment) {
            BaseFragment fmt = (BaseFragment) fragment;
            context = fmt.getParentActivity();
        } else if (fragment instanceof BaseFmts) {
            BaseFmts fmt = (BaseFmts) fragment;
            context = fmt.getParentActivity();
        } else if (fragment instanceof BaseFcFragment) {
            BaseFcFragment fmt = (BaseFcFragment) fragment;
            context = fmt.getParentActivity();
        }

        if (context == null) return;
        FcDialog dialog = new FcDialog(context);
        dialog.setCancelable(false);
        dialog.setTitle(title);
        dialog.setContent(content);
        dialog.setConfirmButtonColor(confirmTextColor);
        dialog.setCancelButtonColor(cancleTextColor);
        dialog.setOnConfirmClickListener(confirmText, onConfirmClickListener);
        dialog.setOnCancelClickListener(cancelText, null);
        if (fragment instanceof BaseFragment) {
            BaseFragment fmt = (BaseFragment) fragment;
            fmt.showDialog(dialog, onDismissListener);
        } else if (fragment instanceof BaseFmts) {
            BaseFmts fmt = (BaseFmts) fragment;
            fmt.showDialog(dialog, onDismissListener);
        } else if (fragment instanceof BaseFcFragment) {
            BaseFcFragment fmt = (BaseFcFragment) fragment;
            fmt.showDialog(dialog, onDismissListener);
        }

    }
}
