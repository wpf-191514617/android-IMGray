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

public class BillRecordDetailBean {

    private String amount;                      // 操作金额(单位分)
    private String serviceCharge;               // 服务费(单位分)
    private String originalAmount;              // 红包原始金额（使用范围：红包）
    private String balance;                     // 余额(单位分)
    private String dp;                          // 资金方向
    private int orderType;                      // 订单类型
    private String orderId;                     // 订单号
    private int status;                         // 状态• 0:初始; • 1:成功; • 2:失败;
    private int payMode;                        // 支付方式 0：钱包; 1：第三方渠道; 2：平台; 3：商户;
    private String effectUserId;                // 接受者或卖方
    private String effectUserName;              // 接受者或卖方
    private String groupsNumber;                // 群号
    private String groupsName;                  //
    private String payBankNumber;               // 付款卡号
    private String payBankCode;                 // 付款卡银行编号
    private String payBankName;                 // 付款卡银行名称
    private String recipientBankNumber;         // 收款卡号
    private String recipientBankCode;           // 收款卡银行编号
    private String recipientBankName;           // 收款卡银行名称
    private String institutionCode;             // 机构编号(第三方渠道编码、商户编码，平台团队编码)
    private String institutionName;             // 机构名称(第三方渠道名称、商户名称，平台团队名称)
    private String remarks;                     // 备注
    //
    private String createTime;                  //
    private String updateTime;                  //
    private String corderId;                    // 子订单号
    private String bankInfo;
    private String refundType;                  // 0 是收到退款

    private String subInstitutionName;      // 支付名称
    private String subInstitutionCode;      // 支付类型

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

    public String getRefundType() {
        return refundType;
    }

    public void setRefundType(String refundType) {
        this.refundType = refundType;
    }

    public int getRefundTypeInt() {
        if (refundType == null) {
            return 1;
        }
        if (TextUtils.isEmpty(refundType)) {
            return 1;
        }
        return Integer.parseInt(refundType);
    }


    public String getBankInfo() {
        return bankInfo;
    }

    public void setBankInfo(String bankInfo) {
        this.bankInfo = bankInfo;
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



    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(String serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public String getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(String originalAmount) {
        this.originalAmount = originalAmount;
    }

    public String getBalance() {
        return balance;
    }

    public void setBalance(String balance) {
        this.balance = balance;
    }

    public String getDp() {
        return dp;
    }

    public void setDp(String dp) {
        this.dp = dp;
    }

    public int getOrderType() {
        return orderType;
    }

    public void setOrderType(int orderType) {
        this.orderType = orderType;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getPayMode() {
        return payMode;
    }

    public void setPayMode(int payMode) {
        this.payMode = payMode;
    }

    public String getEffectUserId() {
        return effectUserId;
    }

    public void setEffectUserId(String effectUserId) {
        this.effectUserId = effectUserId;
    }

    public String getEffectUserName() {
        return effectUserName;
    }

    public void setEffectUserName(String effectUserName) {
        this.effectUserName = effectUserName;
    }

    public String getGroupsNumber() {
        return groupsNumber;
    }

    public void setGroupsNumber(String groupsNumber) {
        this.groupsNumber = groupsNumber;
    }

    public String getGroupsName() {
        return groupsName;
    }

    public void setGroupsName(String groupsName) {
        this.groupsName = groupsName;
    }

    public String getPayBankNumber() {
        return payBankNumber;
    }

    public void setPayBankNumber(String payBankNumber) {
        this.payBankNumber = payBankNumber;
    }

    public String getPayBankCode() {
        return payBankCode;
    }

    public void setPayBankCode(String payBankCode) {
        this.payBankCode = payBankCode;
    }

    public String getPayBankName() {
        return payBankName;
    }

    public void setPayBankName(String payBankName) {
        this.payBankName = payBankName;
    }

    public String getRecipientBankNumber() {
        return recipientBankNumber;
    }

    public String getSortBankNumber() {
        if (recipientBankNumber == null) {
            return "";
        }
        if (recipientBankNumber.length() <= 4) {
            return recipientBankNumber;
        }
        return  recipientBankNumber.substring(recipientBankNumber.length() - 4);
    }


    public void setRecipientBankNumber(String recipientBankNumber) {
        this.recipientBankNumber = recipientBankNumber;
    }

    public String getRecipientBankCode() {
        return recipientBankCode;
    }

    public void setRecipientBankCode(String recipientBankCode) {
        this.recipientBankCode = recipientBankCode;
    }

    public String getRecipientBankName() {
        return recipientBankName;
    }

    public void setRecipientBankName(String recipientBankName) {
        this.recipientBankName = recipientBankName;
    }

    public String getInstitutionCode() {
        return institutionCode;
    }

    public void setInstitutionCode(String institutionCode) {
        this.institutionCode = institutionCode;
    }

    public String getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(String institutionName) {
        this.institutionName = institutionName;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getCorderId() {
        return corderId;
    }

    public void setCorderId(String corderId) {
        this.corderId = corderId;
    }

    public boolean isGroupRedPacketRefund() {
        if (orderType == 12) {
            return !TextUtils.isEmpty(groupsNumber);
        }
        return false;
    }

    public boolean isRedPacketRefund() {
        return orderType == 12;
    }

    public boolean isPersonalRedPacketRefund() {
        if (orderType != 12) {
            return false;
        }
        return TextUtils.isEmpty(groupsNumber);
    }

    public boolean isPartialRefund() {
        if (TextUtils.isEmpty(amount)) {
            return false;
        }
        if (TextUtils.isEmpty(originalAmount)) {
            return false;
        }
        return !amount.equals(originalAmount);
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
                return "转账-进账";
            case 6:
                return "转账-支付";
            case 7:
                return "转账-退款";
            case 8:
                return "红包-领取";
            case 9:
                return "个人-红包支付";
            case 10:
                return "群-红包支付";
            case 11:
                return "群个人-红包支付";
            case 12:
                return "红包过期退款";
            case 13:
                return "平台上账";
            case 19:
                return "扫码转账->进账";
            case 20:
                return "扫码转账->支付";
            case 21:
                return "UChat团队";
            case 22:
                return "商户交易-收款";
            case 23:
                return "商户交易-付款";
            case 24:
                return "商户交易-退款";
            default:
                return LocaleController.getString(R.string.UnKnown);

        }
    }

    public String getTypePrefix() {
        switch (orderType) {
            case 0:
                return LocaleController.getString(R.string.redpacket_go_recharge);
            case 1:
            case 3:
                return LocaleController.getString(R.string.Withdrawal);
            case 5:
            case 6:
            case 7:
                return LocaleController.getString(R.string.Transfer);
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
                return LocaleController.getString(R.string.RedPacket);
            case 13:
                return "平台上账";
            case 19:
                return "扫码转账->进账";
            case 20:
                return "扫码转账->支付";
            case 21:
                return "UChat团队";
            case 22:
                return "商户交易-收款";
            case 23:
                return "商户交易-付款";
            case 24:
                return "商户交易-退款";
            default:
                return LocaleController.getString(R.string.UnKnown);

        }
    }


    public int getTypeIcon() {
        switch (orderType) {
            case 0:
                return R.mipmap.ic_wallet_charge;
            case 1:
                return R.mipmap.ic_wallet_withdraw;
            case 3:
                return R.mipmap.ic_wallet_charge;
            case 5:
                return R.mipmap.ic_wallet_charge;
            case 6:
            case 7:
            case 8:
                return R.mipmap.ic_wallet_transfer;
            case 9:
            case 10:
            case 11:
            case 12:
                return R.mipmap.ic_wallet_packet;
            case 13:
                return R.mipmap.ic_wallet_charge;
            case 19:
                return R.mipmap.ic_wallet_charge;
            case 20:
                return R.mipmap.ic_wallet_withdraw;
            case 21:
                return R.mipmap.ic_wallet_charge;
            case 22:
                return R.mipmap.ic_wallet_charge;
            case 23:
                return R.mipmap.ic_wallet_withdraw;
            case 24:
                return R.mipmap.ic_wallet_charge;
            default:
                return R.mipmap.ic_wallet_charge;

        }
    }

}
