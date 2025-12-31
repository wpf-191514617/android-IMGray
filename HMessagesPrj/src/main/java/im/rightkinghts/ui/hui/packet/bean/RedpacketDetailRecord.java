package im.rightkinghts.ui.hui.packet.bean;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.blankj.utilcode.util.TimeUtils;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.utils.number.NumberUtil;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/13 16:09
 * @description: 红包领取记录
 */
public class RedpacketDetailRecord {

    private String createTime;      // 领取时间
    private String totalFee;        // 领取金额
    private String userId;          // 领取用户id
    private String isOptimum;       // 是否手气最佳

    public RedpacketDetailRecord(String createTime, String totalFee, String userId, String isOptimum) {
        this.createTime = createTime;
        this.totalFee = totalFee;
        this.userId = userId;
        this.isOptimum = isOptimum;
    }

    public String getIsOptimum() {
        return isOptimum;
    }

    public String getCreateTime() {
        return createTime;
    }

    public String getTotalFee() {
        return totalFee;
    }

    public String getUserId() {
        return userId;
    }

    public int getUserIdInt() {
        if (userId != null && NumberUtil.isNumber(userId)) {
            return Integer.parseInt(userId);
        }
        return 0;
    }

    @Nullable
    public String getCreateTimeFormat() {
        if (createTime != null && TextUtils.isDigitsOnly(createTime) && !"0".equals(createTime)) {
            return TimeUtils.millis2String(Long.parseLong(createTime), LocaleController.getString("formatterMonthDayTime24H", R.string.formatterMonthDayTime24H));
        }
        return createTime + "";
    }

    public long getCreatTimeLong() {
        if (createTime != null && TextUtils.isDigitsOnly(createTime)) {
            return Long.parseLong(createTime);
        }
        return 0;
    }

}
