package im.rightkinghts.ui.hui.contacts;

import android.text.TextUtils;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;

public class ContactsUtils {

    /*
     * "CAN_NOT_BE_SELF"    不能对自己发起好友申请
     * "DUPLICATE_REQUEST"    重复的请求
     * "CONTACT_HAS_ADDED"    联系人已经添加为好友
     * "APPLIED_NOT_EXIST"    联系人申请不存在
     * "TOO_MANY_REQUEST"    请求太频繁
     * "DELETE_TL_ACTION_ERR"  删除联系人申请协议错误
     * "ILLEGAL_INPUT_PARAM"  参数不合法
     * "ILLEGAL_USER_ID"    用户ID不合法
     *  "UNKNOWN_EXCEPTION"    未知错误
     * "REDIS_OPERATION_ERR"  Redis操作错误
     * "DB_OPERATION_ERR"    数据库操作错误
     *
     * */

    public static String getAboutContactsErrText(TLRPC.TL_error error) {
        if (error == null || TextUtils.isEmpty(error.text)) {
            return LocaleController.getString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater);
        }
        String result = "";
        switch (error.text) {
            case "CAN_NOT_BE_SELF":
                result = LocaleController.getString("CantAddYourSelf", R.string.CantAddYourSelf);
                break;
            case "USER_HAS_BEEN_BLOCK":
                result = LocaleController.getString("HasBeenBlocked", R.string.HasBeenBlocked);
                break;
            case "CONTACT_HAS_ADDED":
                result = LocaleController.getString("AlreadyYourContact", R.string.AlreadyYourContact);
                break;
            case "TOO_MANY_REQUEST":
                result = LocaleController.getString("OperationTooMany", R.string.OperationTooMany);
                break;
            default:
                result = LocaleController.getString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater);
                break;
        }
        return result;
    }
}
