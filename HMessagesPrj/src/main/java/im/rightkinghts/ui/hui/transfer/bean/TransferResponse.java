package im.rightkinghts.ui.hui.transfer.bean;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.blankj.utilcode.util.TimeUtils;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.utils.number.NumberUtil;

/**
 * 转账发送请求响应数据
 */
public class TransferResponse {

    private String serialCode;          // 红包编号
    private String totalFee;            // 金额
    private String status;              // 状态(0待转账，1待确认；2：转账完成 3：取消 4手动退款 5自动退款)
    private String initiatorUserId;     // 发起者id
    private String recipientUserId;     // 接收者id
    private String remarks;             // 备注
    private String createTime;          // 转帐时间
    private String collectTime;         // 收款时间
    private String cancelTime;          // 取消时间


    public String getSerialCode() {
        return serialCode;
    }

    public String getTotalFee() {
        return totalFee;
    }

    public String getStatus() {
        return status;
    }

    public String getInitiatorUserId() {
        return initiatorUserId;
    }

    public String getRecipientUserId() {
        return recipientUserId;
    }

    public String getRemarks() {
        return remarks;
    }

    public String getCreateTime() {
        return createTime;
    }

    public String getCollectTime() {
        return collectTime;
    }

    public String getCancelTime() {
        return cancelTime;
    }

    public int getInitiatorUserIdInt() {
        if (NumberUtil.isNumber(initiatorUserId)) {
            return Integer.parseInt(initiatorUserId);
        }
        return -1;
    }

    @Nullable
    public String getCollectTimeFormat() {
        if (collectTime != null && TextUtils.isDigitsOnly(collectTime) && !"0".equals(collectTime)) {
            return TimeUtils.millis2String(Long.parseLong(collectTime), LocaleController.getString("formatterStandard24H", R.string.formatterStandard24H));
        }
        return collectTime + "";
    }

    public String getCancelTimeFormat() {
        if (cancelTime != null && TextUtils.isDigitsOnly(cancelTime) && !"0".equals(cancelTime)) {
            return TimeUtils.millis2String(Long.parseLong(cancelTime), LocaleController.getString("formatterStandard24H", R.string.formatterStandard24H));
        }
        return cancelTime == null ? "" : cancelTime + "";
    }

    public String getCreateTimeFormat() {
        if (createTime != null && TextUtils.isDigitsOnly(createTime) && !"0".equals(createTime)) {
            return TimeUtils.millis2String(Long.parseLong(createTime), LocaleController.getString("formatterStandard24H", R.string.formatterStandard24H));
        }
        return createTime == null ? "" : createTime + "";
    }

    public enum Status {
        NONE,               // 支付成功
        WAITING,            // 等待接收
        RECEIVED,           // 已接收
        CANCEL,             // 退还
        REFUSED,            // 退还
        TIMEOUT             // 超时
    }

    @NonNull
    public Status getState() {
        if (TextUtils.isEmpty(status)) {
            return Status.NONE;
        }
        switch (status) {
            case "1":
                return Status.WAITING;
            case "2":
                return Status.RECEIVED;
            case "3":
                return Status.CANCEL;
            case "4":
                return Status.REFUSED;
            case "5":
                return Status.TIMEOUT;
            default:
                return Status.NONE;
        }
    }


}
