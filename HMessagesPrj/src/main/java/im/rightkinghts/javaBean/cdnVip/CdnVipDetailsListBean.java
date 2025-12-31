package im.rightkinghts.javaBean.cdnVip;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.TimeUtils;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.ui.utils.number.MoneyUtil;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/3/10 3:45 PM
 * @last-modify-date: 2021/3/10 3:45 PM
 * @description: cdn vip详情页中列表数据
 */
public class CdnVipDetailsListBean {

    private List<Item> infoList;

    @NonNull
    public List<Item> getInfoList() {
        return infoList == null ? new ArrayList<>() : infoList;
    }

    public static class Item {

        /**
         * PayId : 79925997214378748
         * PayAmt : 1000
         * BgnTime : 1615342332
         * EndTime : 1617934332
         */
        //支付id
        public long PayId;
        //支付金额，以分为单位
        public int PayAmt;
        //开始时间
        public int BgnTime;
        //vip到期时间
        public int EndTime;

        /**
         * 判断cdn vip服务是否可用
         *
         * @return true：可用   false：不可用，需要购买or续费
         */
        public boolean cdnVipIsAvailable() {
            return EndTime > ConnectionsManager.getInstance(UserConfig.selectedAccount).getCurrentTime();
        }

        /**
         * 获取开始时间
         */
        public String getBgnTimeFormat() {
            return TimeUtils.millis2String((long) BgnTime * 1000, "YYYY.MM.dd");
        }

        /**
         * 获取结束时间
         */
        public String getEndTimeFormat() {
            return TimeUtils.millis2String((long) EndTime * 1000, "YYYY.MM.dd");
        }

        /**
         * 获取单位转化后的金额
         */
        public String getMoney() {
            return "¥" + MoneyUtil.formatToString(Integer.toString(PayAmt / 100), 0);
        }
    }

}
