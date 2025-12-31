package im.rightkinghts.javaBean;

import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 支付通知富文本
 */
public class PayBillOverBean {
    /**
     * coin_code : 1
     * deal_from : 01
     * deal_with : 02
     * deal_amount : 10.00
     * deal_status : 0
     * deal_time : 12345
     * end_time : 12345
     * deal_message : AAAAAAAAAAAAAAAA@@@@@@@@@@@
     * deal_fees : 0.01
     * order_id : 1112
     */

    public String coin_code;        //货币类型码
    public String deal_from;        //交易发起者
    public String deal_with;        //交易接受者
    public String deal_amount;      //交易金额
    public int deal_status;         //交易状态
    public String deal_time;        //交易时间
    public String end_time;         //结束时间
    public String deal_message;     //交易备注
    public String deal_fees;        //交易手续费
    public String order_id;         //交易单号
    public String deal_txId;        //链上交易id
    public String buy_avg;          //买入均价
    public String sell_avg;         //卖出均价
    public String mandate_num;      //委托量
    public String deal_num;         //成交量
    public String deal_type;         //交易类型
    public String payment_time;      //支付时长
    public String pass_time;         //放行时长
    public String gain_amount;       //入账金额

    public String getCreate24HDealTimeFormat() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time_Date = sdf.format(new Date(Integer.parseInt(TextUtils.isEmpty(deal_time) ? (new Date().getTime() + "") : deal_time) * 1000L));
        return time_Date;

    }

    public String getCreate24HEndTimeFormat() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time_Date = sdf.format(new Date(Integer.parseInt(TextUtils.isEmpty(end_time) ? (new Date().getTime() + "") : end_time) * 1000L));
        return time_Date;

    }

    public String getCreate12HTimeFormat() {
        SimpleDateFormat sdf = new SimpleDateFormat("a h:mm");
        String time_Date = sdf.format(new Date(Integer.parseInt(TextUtils.isEmpty(deal_time) ? (new Date().getTime() + "") : deal_time) * 1000L));
        return time_Date;
    }

    public String getCreate12HEndTimeFormat() {
        SimpleDateFormat sdf = new SimpleDateFormat("a h:mm");
        String time_Date = sdf.format(new Date(Integer.parseInt(TextUtils.isEmpty(end_time) ? (new Date().getTime() + "") : end_time) * 1000L));
        return time_Date;
    }

}
