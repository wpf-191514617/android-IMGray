package im.rightkinghts.ui.wallet.utils;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;

public class ExceptionUtils {




    public static boolean handleCommonError(String error) {
        switch (error) {
            case "USER_INFONNOT_CODE":
                ToastUtils.show(LocaleController.getString("CurrentUserNotOpenedWalletAccount", R.string.CurrentUserNotOpenedWalletAccount));
                return true;
            case "ERROR_USER_IS_NOT_NULL":
                ToastUtils.show(LocaleController.getString("UserNotNull", R.string.UserNotNull));
                return true;
            case "ERROR_ILLEGAL_CODE":
                ToastUtils.show(LocaleController.getString("IllegalOperation", R.string.IllegalOperation));
                return true;
            case "ACCOUNT_HAS_BEEN_FROZEN_CODE":
                ToastUtils.show(LocaleController.getString("AccountHadBeenForzen", R.string.AccountHadBeenForzen));
                return true;
            case "SYSTEM_ERROR_ACCOUNT_EXCEPTION_CODE":
                ToastUtils.show(LocaleController.getString("AbnormalAccountInformation", R.string.AbnormalAccountInformation));
                return true;
            case "ERROR_PHONE_NOT_NULL":
            case "SYSTEM_ERROR_CODE":
                ToastUtils.show(LocaleController.getString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater));
                return true;
            default:
                return false;
        }
    }


    public static void handleCreateAccountError(String error) {
        if (handleCommonError(error)) {
            return;
        }
        switch (error) {
            case "ERROR_ACCOUNT_SYNCHRONIZED":
                ToastUtils.show(LocaleController.getString(R.string.WalletAccountCreated));
                break;
        }
    }

    public static void handleGetAccountInfoError(String error) {
        if (handleCommonError(error)) {
            return;
        }
        switch (error) {
            case "ERROR_ACCOUNT_SYNCHRONIZED":
                ToastUtils.show(LocaleController.getString(R.string.WalletAccountCreated));
                break;
        }
    }

    public static void handlePaymentPasswordException(String ex) {
        if (handleCommonError(ex)) {
            return;
        }
        switch (ex) {
            case "ERROR_PAY_PASSWORD_NOT_NULL":
                ToastUtils.show(LocaleController.getString(R.string.PayPasswordNotNull));
                break;
            case "ERROR_CONFIRM_PAY_PASSWORD_NOT_NULL":
                ToastUtils.show(LocaleController.getString(R.string.ComfirmPayPasswordNotNull));
                break;
            case "ERROR_NEW_PASSWORD_IS_INCONSISTENT":
                ToastUtils.show(LocaleController.getString(R.string.NewPasswordInconsistent));
                break;
            case "TYPE_IS_NOT_NULL":
                ToastUtils.show(LocaleController.getString(R.string.TypeCannotBeEmpty));
                break;
            case "SAFETY_CODE_NULL":
                ToastUtils.show(LocaleController.getString(R.string.SecurityCodeNotNull));
                break;
            case "SMS_CODE_NULL":
                ToastUtils.show(LocaleController.getString(R.string.VertificationCodeNotNull));
                break;
            case "ERROR_OLD_PASSWORD_NOT_NULL":
                ToastUtils.show(LocaleController.getString(R.string.OldPasswordNotNull));
                break;
            default:
                ToastUtils.show(WalletErrorUtil.getErrorDescription(ex));
                break;
        }
    }


    public static void handlePayChannelException(String ex){
        if (handleCommonError(ex)) {
            return;
        }
        ToastUtils.show(WalletErrorUtil.getErrorDescription(ex));

    }

    public static void handleWithdrawException(String ex){
        if (handleCommonError(ex)) {
            return;
        }
        ToastUtils.show(WalletErrorUtil.getErrorDescription(ex));

    }



}
