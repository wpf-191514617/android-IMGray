package im.rightkinghts.ui.hui.packet.bean;

import android.text.TextUtils;

import com.blankj.utilcode.util.TimeUtils;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.utils.number.NumberUtil;

/**
 * 红包消息结构体
 */
public class RedpacketBean {

    private String serialCode;                     // 红包编号
    private String status;                         // 红包状态 0-可领取状态（当前红包没有被领完）；1-领完； 2-过期  ps：对于已领完的红包不会再过期
    private String totalFee;                       // 红包的总金额
    private String remarks;                        // 红包发送者填写的备注信息
    private String recipientUserId;                // 红包发起人的id
    private String initiatorUserId;                // 红包接收人的id       ps：群红包中不使用
    private String createTime;                     // 红包发起时间
    private String cancelTime;                     // 红包过期时间
    private String completeTime;                   // 红包被领取完的时间
    private String groups;                         // 发送群红包时，群的id
    private String groupsName;                     // 发送群红包时，群的名字        ps：目前没有使用
    private String redType;                        // 红包的类型    0-单聊红包     1-普通群红包或者群随机红包    2-群专属红包
    private String grantType;                      // 0-固定金额    1-随机金额

    private int money;                             // 红包详情界面用于显示自己领取了多少
    private int number;                            // 红包总个数
    private int isReceive;                         // 本人是否领取{历史数据并不一定准确}
    private int surplusNumber;                     // 剩余个数
    private int surplusAmount;                     // 剩余数量
    private int fixedAmount;                       // 固定金额
    private int optimumTotalFee;                   // 手气最佳红包金额
    private int optimumUserId;                     // 手气最佳用户id


    public String getCompleteTime() {
        return completeTime;
    }

    public int getNumber() {
        return number;
    }

    public int getSurplusNumber() {
        return surplusNumber;
    }

    public int getSurplusAmount() {
        return surplusAmount;
    }

    public int getMoney() {
        return money;
    }

    public int getIsReceived() {
        return isReceive;
    }

    public String getCreateTime() {
        return createTime;
    }

    public String getRemarks() {
        return remarks;
    }

    public String getSerialCode() {
        return serialCode;
    }

    public String getInitiatorUserId() {
        return initiatorUserId;
    }

    public int getInitiatorUserIdInt() {
        if (NumberUtil.isNumber(initiatorUserId)) {
            return Integer.parseInt(initiatorUserId);
        }
        return -1;
    }

    public String getRecipientUserId() {
        return recipientUserId;
    }

    public int getRecipientUserIdInt() {
        if (TextUtils.isEmpty(recipientUserId) || !NumberUtil.isNumber(recipientUserId)) {
            return -1;
        }
        return Integer.parseInt(recipientUserId);
    }


    public String getGroupsName() {
        return groupsName;
    }

    public String getTotalFee() {
        return totalFee;
    }

    public String getRedType() {
        return redType;
    }

    public String getGrantType() {
        return grantType;
    }

    public int getRedTypeInt() {
        if (TextUtils.isEmpty(redType) || !NumberUtil.isNumber(redType)) {
            return -1;
        }
        return Integer.parseInt(redType);
    }

    public int getGrantTypeInt() {
        if (TextUtils.isEmpty(grantType) || !NumberUtil.isNumber(grantType)) {
            return -1;
        }
        return Integer.parseInt(grantType);
    }

    public String getStatus() {
        return status;
    }

    public int getStatusInt() {
        if (NumberUtil.isNumber(status)) {
            return Integer.parseInt(status);
        }
        return 0;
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

    public String getCompleteTimeFormat() {
        if (completeTime != null && TextUtils.isDigitsOnly(completeTime) && !"0".equals(completeTime)) {
            return TimeUtils.millis2String(Long.parseLong(completeTime), LocaleController.getString("formatterStandard24H", R.string.formatterMonthDayTime24H));
        }
        return createTime == null ? "" : completeTime + "";
    }


    public String getDuration() {
        long endTime;
        long startTime;
        if (TextUtils.isEmpty(completeTime)) {
            endTime = 0;
        } else {
            endTime = Long.parseLong(completeTime);
        }
        if (TextUtils.isEmpty(createTime)) {
            startTime = 0;
        } else {
            startTime = Long.parseLong(createTime);
        }

        long duration = (endTime - startTime) / 1000;
        if (duration == 0) {
            return LocaleController.getString("HadBeenAlreadyReceived", R.string.HadBeenAlreadyReceived);
        } else if (duration <= 60) {
            return String.format(LocaleController.getString(duration == 1 ? R.string.RobbedInSecondFromat : R.string.RobbedInSecondFromat2), duration);
        } else if (duration < 3600) {
            int min = (int) (duration / 60);
            int sec = (int) (duration % 60);
            if (min == 1 && sec == 1) {
                return String.format(LocaleController.getString(R.string.RobbedInMinSecFormat), min, sec);
            } else if (min == 1) {
                return String.format(LocaleController.getString(R.string.RobbedInMinSecFormat2), min, sec);
            } else if (sec == 1) {
                return String.format(LocaleController.getString(R.string.RobbedInMinSecFormat3), min, sec);
            }else {
                return String.format(LocaleController.getString(R.string.RobbedInMinSecFormat4), min, sec);
            }
        } else if (duration < 86400) {
            int hour = (int) (duration / 3600);
            int exmil = (int) (duration % 3600);
            int min = exmil / 60;
            int sec = exmil % 60;
            if (hour == 1) {
                if (min == 1 && sec == 1) {
                    return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat), hour, min, sec);
                } else if (min == 1) {
                    return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat2), hour, min, sec);
                } else if (sec == 1) {
                    return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat3), hour, min, sec);
                }
                return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat4), hour, min, sec);
            }else {
                if (min == 1 && sec == 1) {
                    return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat5), hour, min, sec);
                } else if (min == 1) {
                    return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat6), hour, min, sec);
                } else if (sec == 1) {
                    return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat7), hour, min, sec);
                }
                return String.format(LocaleController.getString(R.string.RobbedInHourMinSecFormat8), hour, min, sec);
            }
        }
        return LocaleController.getString("HadBeenAlreadyReceived", R.string.HadBeenAlreadyReceived);
    }


}
