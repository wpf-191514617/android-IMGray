package im.rightkinghts.javaBean.cdnVip;

import com.blankj.utilcode.util.TimeUtils;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/3/10 4:23 PM
 * @last-modify-date: 2021/3/10 4:23 PM
 * @description:
 */
public class CdnVipInfoBean {


    /**
     * state : 2
     * level : 1
     * BgnTime : 1615285528
     * EndTime : 1617877528
     * AutoPay : true
     */
    //vip 状态，0:未开通或已过期，1:支付中待确认， 2:已开通未过期
    private int state;
    //vip等级
    public int level;
    //vip开始日期
    private int BgnTime;
    //vip结束日期
    private int EndTime;
    //是否开启了自动续费功能  true：已开启    false：已关闭
    private boolean AutoPay;

    /**
     * 用户是否开启了自动续费功能
     *
     * @return true：已经开启    false：关闭了自动续费
     */
    public boolean isAutoPay() {
        return AutoPay;
    }

    /**
     * 判断cdn vip服务是否可用
     *
     * @return true：可用   false：不可用，需要购买or续费
     */
    public boolean cdnVipIsAvailable() {
        return state == 2;
    }

    /**
     * 获取vip的结束时间
     */
    public String getEndTimeFormat() {
        return TimeUtils.millis2String((long) EndTime * 1000, "yyyy.MM.dd");
    }
}
