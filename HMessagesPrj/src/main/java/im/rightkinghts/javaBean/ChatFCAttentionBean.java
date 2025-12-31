package im.rightkinghts.javaBean;


import android.text.TextUtils;

import com.blankj.utilcode.constant.TimeConstants;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Copyright (C), 2019,
 * <p>
 * CreateDate: 2020/9/25 16:15
 * Description: 系统通知——朋友圈互动消息数据
 */
public class ChatFCAttentionBean {


    /**
     * msg_title :
     * msg_time : 0
     * msg_button_text :
     * msg_url :
     * interact_msg : {"forum_id":123,"forum_type":3,"forum_text":"来@@@@@@@@@@@@@@@@@@@@@@@@@@@了","with_id":1910004,"msg_id":123,"msg_time":0,"msg_content":"hello","is_followed":1}
     */

    public String msg_title;
    public int msg_time;
    public String msg_button_text;
    public String msg_url;
    public MsgDataBean interact_msg;

    public static class MsgDataBean {
        /**
         * forum_id : 123
         * forum_type : 3
         * forum_text : 来@@@@@@@@@@@@@@@@@@@@@@@@@@@了
         * with_id : 1910004
         * msg_id : 123
         * msg_time : 0
         * msg_content : hello
         * is_followed : 1
         */

        public long forum_id;
        public int forum_type;
        public String forum_text;
        public int with_id;
        public long msg_id;
        public int msg_time;
        public String msg_content;
        public int is_followed;
    }

    public static class PlanBodyBean{

        /**
         * xStringOne : 2串1
         * content : 明天两场欧冠赛事解析，巴萨VS那不勒斯，拜仁VS切尔西
         */

        public String xStringOne;
        public String content;
    }

    public static class planDetailBean{

        /**
         * expertType : 1
         * userId : 2934163
         * planId : 1192248
         * threadId : 943678
         */

        public int expertType;
        public int userId;
        public int planId;
        public int threadId;
    }

    public String getTime() {
        String time = getFriendlyTimeSpanByNow(interact_msg.msg_time * 1000L);
        return time;
    }

    public static String getFriendlyTimeSpanByNow(final long millis) {
        long now = new Date().getTime();
        long span = now - millis;
        if (span < 0)
            return String.format("%tc", millis);
        if (span < TimeConstants.MIN) {
            return "刚刚";
        } else if (span < TimeConstants.HOUR) {
            return String.format(Locale.getDefault(), "%d分钟前", span / TimeConstants.MIN);
        } else if (span < TimeConstants.DAY) {
            return String.format(Locale.getDefault(), "%d小时前", span / TimeConstants.HOUR);
        }

        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy");
        String timeYear = simpleDateFormat.format(millis);
        int i = Integer.parseInt(timeYear);

        // 获取当天 00:00
        long wee = getWeeOfToday();
        long twoDay = wee - (TimeConstants.DAY * 2);
        if (millis >= wee - TimeConstants.DAY) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            String time_Date = "昨天  " + sdf.format(millis);
            return time_Date;
        } else if ((millis <= wee - (TimeConstants.DAY * 2)) && (year == i)) {
            SimpleDateFormat sdf = new SimpleDateFormat("MM-dd HH:mm");
            String time_Date = sdf.format(millis);
            return time_Date;
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String time_Date = sdf.format(millis);
            return time_Date;
        }
    }

    private static long getWeeOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public String getCreate24HEndTimeFormat() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time_Date = sdf.format(new Date(Integer.parseInt(TextUtils.isEmpty(msg_time + "") ? (new Date().getTime() + "") : msg_time + "") * 1000L));
        return time_Date;

    }
}
