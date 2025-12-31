package im.rightkinghts.ui.hui.packet.bean;

import android.text.TextUtils;

import com.blankj.utilcode.util.TimeUtils;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/16 11:33
 * @description:
 *      红包记录数据结构
 */
public class RecordBean {

    private String serialCode;                     // 红包编号
    private String totalFee;                       // 红包总金额(单位分)
    private String fixedAmount;                    // 固定金额
    private String surplusAmount;                  // 剩余金额
    private String surplusNumber;                  // 剩余数量
    private String redType;                        // 红包类型(0个人：1群，2群个人)
    private String grantType;                      // 红包发放类型（0固定 1手气）
    private String status;                         // 状态（0有效:1领取完成;2失效）
    private String remarks;                        // 备注
    private String initiatorUserId;                // 发起者的用户ID
    private String recipientUserId;                // 接受者的用户ID
    private String completeTime;                   // 领取完成时间
    private String groupsName;                     // 群名字
    private String groups;                         // 群号
    private String createTime;                     // 创建时间
    private String isReceive;                      // 标识用户自己是否领取了该红包；0为领取：1：已领取
    private String receiveTime;                    // 领取时间
    private String receiveTotalFee;                //

    public String getReceiveTime() {
        return receiveTime;
    }

    public String getReceiveTotalFee() {
        return receiveTotalFee;
    }

    public String getSerialCode() {
        return serialCode;
    }

    public int getSurplusAmount() {
        if (TextUtils.isEmpty(surplusAmount)) {
            return 0;
        }
        return Integer.parseInt(surplusAmount);
    }

    public int getTotalFee() {
        if (TextUtils.isEmpty(totalFee)) {
            return 0;
        }
        return Integer.parseInt(totalFee);
    }

    public long getFixedAmount() {
        if (TextUtils.isEmpty(fixedAmount)) {
            return 0;
        }
        return Long.parseLong(fixedAmount);
    }

    public int getSurplusNumber() {
        if (TextUtils.isEmpty(surplusNumber)) {
            return 0;
        }
        return Integer.parseInt(surplusNumber);
    }

    public int getRedType() {
        if (TextUtils.isEmpty(redType)) {
            return 0;
        }
        return Integer.parseInt(redType);
    }

    public int getGrantType() {
        if (TextUtils.isEmpty(grantType)) {
            return 0;
        }
        return Integer.parseInt(grantType);
    }

    public int getStatus() {
        if (TextUtils.isEmpty(status)) {
            return 0;
        }
        return Integer.parseInt(status);
    }

    public String getRemarks() {
        return remarks;
    }

    public String getInitiatorUserId() {
        return initiatorUserId;
    }

    public String getRecipientUserId() {
        return recipientUserId;
    }

    public String getCompleteTime() {
        return completeTime;
    }

    public String getGroupsName() {
        return groupsName;
    }

    public String getGroups() {
        return groups;
    }

    public String getCreateTime() {
        if (createTime != null && TextUtils.isDigitsOnly(createTime)) {
            return TimeUtils.millis2String(Long.parseLong(createTime), LocaleController.getString(R.string.formatterMonthDayTime24H));
        }
        return "00-00 00:00";
    }

    public int getIsReceive() {
        if (TextUtils.isEmpty(isReceive)) {
            return 0;
        }
        return Integer.parseInt(isReceive);
    }
}
