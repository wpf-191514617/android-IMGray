package im.rightkinghts.ui.hui.wallet_public.utils;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;

import androidx.annotation.Nullable;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.fragments.BaseFmts;

public class WalletDialogUtil {

    @Nullable
    public static WalletDialog showConfirmBtnWalletDialog(Object host, CharSequence msg) {
        return showConfirmBtnWalletDialog(host, msg, true);
    }

    @Nullable
    public static WalletDialog showConfirmBtnWalletDialog(Object host, CharSequence msg, boolean cancelable) {
        return showConfirmBtnWalletDialog(host, msg, cancelable, null, null);
    }

    @Nullable
    public static WalletDialog showConfirmBtnWalletDialog(Object host, CharSequence msg,
                                                          boolean cancelable,
                                                          DialogInterface.OnClickListener onConfirmClickListener) {
        return showConfirmBtnWalletDialog(host, msg, cancelable, onConfirmClickListener, null);
    }

    @Nullable
    public static WalletDialog showConfirmBtnWalletDialog(Object host, CharSequence msg,
                                                          boolean cancelable,
                                                          DialogInterface.OnDismissListener onDismissListener) {
        return showConfirmBtnWalletDialog(host, msg, cancelable, null, onDismissListener);
    }

    @Nullable
    public static WalletDialog showConfirmBtnWalletDialog(Object host, CharSequence msg,
                                                          boolean cancelable,
                                                          DialogInterface.OnClickListener onConfirmClickListener,
                                                          DialogInterface.OnDismissListener onDismissListener) {
        return showSingleBtnWalletDialog(host,"", msg, LocaleController.getString("Confirm", R.string.Confirm), cancelable, onConfirmClickListener, onDismissListener);
    }

    @Nullable
    public static WalletDialog showConfirmBtnWalletDialog(Object host, String title, CharSequence msg,
                                                          boolean cancelable,
                                                          WalletDialog.OnClickListener onConfirmClickListener,
                                                          DialogInterface.OnDismissListener onDismissListener) {
        return showSingleBtnWalletDialog(host, title, msg, LocaleController.getString("Confirm", R.string.Confirm), cancelable, onConfirmClickListener, onDismissListener);
    }

    @Nullable
    public static WalletDialog showSingleBtnWalletDialog(Object host, CharSequence msg,
                                                         DialogInterface.OnClickListener onConfirmClickListener) {
        return showSingleBtnWalletDialog(host, msg, LocaleController.getString(R.string.OK), true, onConfirmClickListener, null);
    }

    @Nullable
    public static WalletDialog showSingleBtnWalletDialog(Object host, CharSequence msg,
                                                         boolean cancelable,
                                                         DialogInterface.OnClickListener onConfirmClickListener) {
        return showSingleBtnWalletDialog(host, msg, LocaleController.getString(R.string.OK), cancelable, onConfirmClickListener, null);
    }

    @Nullable
    public static WalletDialog showSingleBtnWalletDialog(Object host, CharSequence msg, String buttonText,
                                                         boolean cancelable,
                                                         DialogInterface.OnClickListener onConfirmClickListener) {
        return showSingleBtnWalletDialog(host, msg, buttonText, cancelable, onConfirmClickListener, null);
    }

    @Nullable
    public static WalletDialog showSingleBtnWalletDialog(Object host, CharSequence msg, String buttonText,
                                                         boolean cancelable,
                                                         DialogInterface.OnDismissListener onDismissListener) {
        return showSingleBtnWalletDialog(host, msg, buttonText, cancelable, null, onDismissListener);
    }

    @Nullable
    public static WalletDialog showSingleBtnWalletDialog(Object host, CharSequence msg, String buttonText,
                                                         boolean cancelable,
                                                         DialogInterface.OnClickListener onConfirmClickListener,
                                                         DialogInterface.OnDismissListener onDismissListener) {
        return showWalletDialog(host, "", msg, null, buttonText, cancelable, null, onConfirmClickListener, onDismissListener);
    }

    @Nullable
    public static WalletDialog showSingleBtnWalletDialog(Object host, String title, CharSequence msg, String buttonText,
                                                         boolean cancelable,
                                                         DialogInterface.OnClickListener onConfirmClickListener,
                                                         DialogInterface.OnDismissListener onDismissListener) {
        return showWalletDialog(host, title, msg, null, buttonText, cancelable, null, onConfirmClickListener, onDismissListener);
    }


    public static WalletDialog showRedpkgTransDialog(Object host, String title, String conent) {
        return null;
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param onConfirmClickListener 确定按钮点击回调
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                DialogInterface.OnClickListener onConfirmClickListener) {
        return showWalletDialog(host, null, msg, null, confirmButtonText, true, null, onConfirmClickListener, null);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param cancelable             是否允许消失
     * @param onConfirmClickListener 确定按钮点击回调
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                boolean cancelable,
                                                DialogInterface.OnClickListener onConfirmClickListener) {
        return showWalletDialog(host, null, msg, null, confirmButtonText, cancelable, null, onConfirmClickListener, null);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param onConfirmClickListener 确定按钮点击回调
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                String title,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                DialogInterface.OnClickListener onConfirmClickListener) {
        return showWalletDialog(host, title, msg, null, confirmButtonText, true, null, onConfirmClickListener, null);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param cancelable             是否允许消失
     * @param onConfirmClickListener 确定按钮点击回调
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                String title,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                boolean cancelable,
                                                DialogInterface.OnClickListener onConfirmClickListener) {
        return showWalletDialog(host, title, msg, null, confirmButtonText, cancelable, null, onConfirmClickListener, null);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param onConfirmClickListener 确定按钮点击回调
     * @param onDismissListener      消失监听
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                DialogInterface.OnClickListener onConfirmClickListener,
                                                DialogInterface.OnDismissListener onDismissListener) {
        return showWalletDialog(host, null, msg, null, confirmButtonText, true, null, onConfirmClickListener, onDismissListener);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param cancelable             是否允许消失
     * @param onConfirmClickListener 确定按钮点击回调
     * @param onDismissListener      消失监听
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                boolean cancelable,
                                                DialogInterface.OnClickListener onConfirmClickListener,
                                                DialogInterface.OnDismissListener onDismissListener) {
        return showWalletDialog(host, null, msg, null, confirmButtonText, cancelable, null, onConfirmClickListener, onDismissListener);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param onConfirmClickListener 确定按钮点击回调
     * @param onCancelClickListener  取消按钮点击回调
     * @param onDismissListener      消失监听
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                DialogInterface.OnClickListener onCancelClickListener,
                                                DialogInterface.OnClickListener onConfirmClickListener,
                                                DialogInterface.OnDismissListener onDismissListener) {
        return showWalletDialog(host, null, msg, null, confirmButtonText, true, onCancelClickListener, onConfirmClickListener, onDismissListener);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param confirmButtonText      确定按钮文本
     * @param cancelable             是否允许消失
     * @param onConfirmClickListener 确定按钮点击回调
     * @param onCancelClickListener  取消按钮点击回调
     * @param onDismissListener      消失监听
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                CharSequence msg,
                                                String confirmButtonText,
                                                boolean cancelable,
                                                DialogInterface.OnClickListener onCancelClickListener,
                                                DialogInterface.OnClickListener onConfirmClickListener,
                                                DialogInterface.OnDismissListener onDismissListener) {
        return showWalletDialog(host, null, msg, null, confirmButtonText, cancelable, onCancelClickListener, onConfirmClickListener, onDismissListener);
    }

    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param cancelButtonText       取消按钮文本
     * @param confirmButtonText      确定按钮文本
     * @param onConfirmClickListener 确定按钮点击回调
     * @param onCancelClickListener  取消按钮点击回调
     * @param onDismissListener      消失监听
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                String title,
                                                CharSequence msg,
                                                String cancelButtonText,
                                                String confirmButtonText,
                                                DialogInterface.OnClickListener onCancelClickListener,
                                                DialogInterface.OnClickListener onConfirmClickListener,
                                                DialogInterface.OnDismissListener onDismissListener) {


        WalletDialog walletDialog = showWalletDialog(host, title, msg, cancelButtonText, confirmButtonText, true, onCancelClickListener, onConfirmClickListener, onDismissListener);
        if (walletDialog != null) {
            if (walletDialog.getNegativeButton() != null) {
                walletDialog.getNegativeButton().setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            }
            if (walletDialog.getPositiveButton() != null) {
                walletDialog.getPositiveButton().setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            }
        }


        return walletDialog;
    }


    /**
     * 显示对话框
     *
     * @param host                   只能是{@link BaseFragment} or {@link BaseFmts}
     * @param msg                    内容
     * @param cancelButtonText       取消按钮文本
     * @param confirmButtonText      确定按钮文本
     * @param cancelable             是否允许消失
     * @param onConfirmClickListener 确定按钮点击回调
     * @param onCancelClickListener  取消按钮点击回调
     * @param onDismissListener      消失监听
     */
    @Nullable
    public static WalletDialog showWalletDialog(Object host,
                                                String title,
                                                CharSequence msg,
                                                String cancelButtonText,
                                                String confirmButtonText,
                                                boolean cancelable,
                                                DialogInterface.OnClickListener onCancelClickListener,
                                                DialogInterface.OnClickListener onConfirmClickListener,
                                                DialogInterface.OnDismissListener onDismissListener) {
        if (!(host instanceof BaseFragment) && !(host instanceof BaseFmts) && !(host instanceof Activity)) {
            return null;
        }
        Context context = null;
        if (host instanceof BaseFragment) {
            context = ((BaseFragment) host).getParentActivity();
        } else if (host instanceof BaseFmts) {
            context = ((BaseFmts) host).getParentActivity();
        }
        if (context == null) {
            return null;
        }
        WalletDialog dialog = new WalletDialog(context);
        dialog.setCancelable(false);
        if (title == null) {
            title = LocaleController.getString("AppName", R.string.AppName);
        }
        dialog.setTitle(title);
        dialog.setMessage(msg);
        if (cancelButtonText != null) {
            dialog.setNegativeButton(cancelButtonText, onCancelClickListener);
        }
        if (confirmButtonText == null) {
            confirmButtonText = LocaleController.getString("OK", R.string.OK);
        }
        dialog.setPositiveButton(confirmButtonText, onConfirmClickListener);
        if (host instanceof BaseFragment) {
            ((BaseFragment) host).showDialog(dialog, onDismissListener);
        } else if (host instanceof BaseFmts) {
            ((BaseFmts) host).showDialog(dialog, onDismissListener);
        }
        if (!cancelable) {
            dialog.setCancelable(false);
        }
        return dialog;
    }


}
