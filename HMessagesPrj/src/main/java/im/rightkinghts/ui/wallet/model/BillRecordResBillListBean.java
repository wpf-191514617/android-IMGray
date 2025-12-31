package im.rightkinghts.ui.wallet.model;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;

public class BillRecordResBillListBean {

    private String groupsNumber;
    private int orderType;
    private int amount;
    private String orderId;
    private int payMode;
    private String groupsName;
    private String updateTime;
    private String dp;
    private int serviceCharge;
    private String effectUserName;
    private int balance;
    private String institutionCode;
    private String createTime;
    private String institutionName;
    private String effectUserId;
    private String recipientBankNumber;
    private int id;
    private int status;
    private String refundType;
    private String refundAmount;
    private String bankInfo;

    private String subInstitutionName;      // 支付名称
    private String subInstitutionCode;      // 支付类型


    public String getBankInfo() {
        return bankInfo;
    }

    public void setBankInfo(String bankInfo) {
        this.bankInfo = bankInfo;
    }

    public String getRefundType() {
        return refundType;
    }

    public void setRefundType(String refundType) {
        this.refundType = refundType;
    }

    public String getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(String refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getGroupsNumber() {
        return groupsNumber;
    }

    public void setGroupsNumber(String groupsNumber) {
        this.groupsNumber = groupsNumber;
    }

    public int getOrderType() {
        return orderType;
    }

    public void setOrderType(int orderType) {
        this.orderType = orderType;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public int getPayMode() {
        return payMode;
    }

    public void setPayMode(int payMode) {
        this.payMode = payMode;
    }

    public String getGroupsName() {
        return groupsName;
    }

    public void setGroupsName(String groupsName) {
        this.groupsName = groupsName;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getDp() {
        return dp;
    }

    public void setDp(String dp) {
        this.dp = dp;
    }

    public int getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(int serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public String getEffectUserName() {
        return effectUserName;
    }

    public void setEffectUserName(String effectUserName) {
        this.effectUserName = effectUserName;
    }

    public int getBalance() {
        return balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    public String getInstitutionCode() {
        return institutionCode;
    }

    public void setInstitutionCode(String institutionCode) {
        this.institutionCode = institutionCode;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(String institutionName) {
        this.institutionName = institutionName;
    }

    public String getEffectUserId() {
        return effectUserId;
    }

    public void setEffectUserId(String effectUserId) {
        this.effectUserId = effectUserId;
    }

    public String getRecipientBankNumber() {
        return recipientBankNumber;
    }

    public void setRecipientBankNumber(String recipientBankNumber) {
        this.recipientBankNumber = recipientBankNumber;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }


    private Map<String, Object> infoMap;
    @NonNull
    public Map<String, Object> getInfoMap() {
        if (infoMap == null && !TextUtils.isEmpty(getBankInfo())) {
            try {
                infoMap = JSON.parseObject(getBankInfo(), LinkedHashMap.class);
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        return infoMap == null ? new HashMap<>() : infoMap;
    }

    @NonNull
    public Object getCardNumber() {
        Map<String, Object> map = getInfoMap();
        for (Map.Entry<String, Object> e : map.entrySet()) {
            Object va = e.getValue();
            return va != null ? va : "";
        }
        return "";
    }

    public String getShortCardNumber() {
        String card = getCardNumber() + "";
        if (TextUtils.isEmpty(card)) {
            return "";
        }
        if (card.length() > 4) {
            return card.substring(card.length() - 4);
        }
        return card;
    }

    public String getSubInstitutionName() {
        return subInstitutionName;
    }

    public void setSubInstitutionName(String subInstitutionName) {
        this.subInstitutionName = subInstitutionName;
    }

    public String getSubInstitutionCode() {
        return subInstitutionCode;
    }

    public void setSubInstitutionCode(String subInstitutionCode) {
        this.subInstitutionCode = subInstitutionCode;
    }

    public String getTypeStr() {
        switch (orderType) {
            case 0:
                return LocaleController.getString(R.string.redpacket_go_recharge);
            case 1:
                return LocaleController.getString(R.string.Withdrawal);
            case 3:
                return LocaleController.getString(R.string.WithdrawalFailureRefund);
            case 5:
                return LocaleController.getString(R.string.TransferIncoming);
            case 6:
                return LocaleController.getString(R.string.TransferPay);
            case 7:
                return LocaleController.getString(R.string.TransferRefund2);
            case 8:
                return LocaleController.getString(R.string.RedPacketReceive);
            case 9:
                return LocaleController.getString(R.string.PersonalRedPacketPayment);
            case 10:
                return LocaleController.getString(R.string.GrouplRedPacketPayment);
            case 11:
                return LocaleController.getString(R.string.GroupOfIndividualsRedPacketPayment);
            case 12:
                return LocaleController.getString(R.string.RedPacketExpiredRefund);
            case 13:
                return LocaleController.getString(R.string.PlatformAccount);
            case 19:
                return LocaleController.getString(R.string.ScanCodeTransferCredit);
            case 20:
                return LocaleController.getString(R.string.ScanCodeTransferPayment);
            case 21:
                return LocaleController.getString(R.string.BackstageAccount);
            case 22:
                return LocaleController.getString(R.string.MerchantTransactionCollection);
            case 23:
                return LocaleController.getString(R.string.MerchantTransactionPayment);
            case 24:
                return LocaleController.getString(R.string.MerchantTransactionRefund);
            case 25:
                return LocaleController.getString(R.string.BackOfficeAccount);
            default:
                return LocaleController.getString(R.string.UnKnown);

        }
    }

    public int getTypeIcon() {
        switch (orderType) {
            case 0:
                if (status == 0 || status == 1) {
                    return R.mipmap.ic_top_up_success;
                }
                return R.mipmap.ic_top_up_failed;
            case 1:
                return R.mipmap.ic_trade_withdrawal;
            // if (status == 0 || status == 1) {
            //     return R.mipmap.ic_trade_withdrawal;
            // }
            // return R.mipmap.ic_transfer_failed;
            case 3:
                return R.mipmap.ic_transfer_refund;
            case 5:
            case 6:
            case 7:
                return R.mipmap.ic_bill_detail_trasfer;
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
                return R.mipmap.ic_bill_detail_packet;
            case 13:
            case 21:
            case 25:
                return R.mipmap.ic_back_top_up;
            case 26:
            case 27:
                return R.mipmap.ic_order_live;
            case 19:
            case 20:
            case 22:
            case 23:
            case 24:
            default:
                return R.mipmap.transfer_success_icon;

        }
    }

}
