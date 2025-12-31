package im.rightkinghts.ui.hui.friendscircle_v1.utils;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;


/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-09 16:15
 * @description:
 */
public class TimeUtils {
    /**
     * 获取当前的时间戳
     *
     * @return
     */
    public static String getCurrentTime() {
        long timeStamp = System.currentTimeMillis();
        return String.valueOf(timeStamp);
    }

    /**
     * 根据毫秒时间戳来格式化字符串
     * 今天显示几时几分、昨天显示昨天、前天显示前天.
     * 早于前天的显示具体年-月-日，如2017-06-12；
     *
     * @param timeStamp 毫秒值
     * @return 几时几分 昨天 前天 或者 yyyy-MM-dd 类型字符串
     */
    public static String fcFormat2Date1(long timeStamp) {
        if (String.valueOf(timeStamp).length() == 10) {
            timeStamp = timeStamp * 1000;
        }
        String strTime = "";
        long curTimeMillis = System.currentTimeMillis();
        Date curDate = new Date(curTimeMillis);
        int todayHoursSeconds = curDate.getHours() * 60 * 60;
        int todayMinutesSeconds = curDate.getMinutes() * 60;
        int todaySeconds = curDate.getSeconds();
        int todayMillis = (todayHoursSeconds + todayMinutesSeconds + todaySeconds) * 1000;
        long todayStartMillis = curTimeMillis - todayMillis;
        if (timeStamp >= todayStartMillis) {
            Date date = new Date(timeStamp);
//            strTime = date.getHours() + ":" + date.getMinutes();//显示几时几分
            if (date.getMinutes() < 10) {
                strTime = date.getHours() + ":0" + date.getMinutes();//显示几时几分
            } else {
                strTime = date.getHours() + ":" + date.getMinutes();//显示几时几分
            }

            return LocaleController.getString("today", R.string.today) + strTime;
        }
        int oneDayMillis = 24 * 60 * 60 * 1000;
        long yesterdayStartMillis = todayStartMillis - oneDayMillis;
        if (timeStamp >= yesterdayStartMillis) {
//            return "昨天";
            Date date = new Date(timeStamp);
            if (date.getMinutes() < 10) {
                return LocaleController.getString("Yesterday", R.string.Yesterday) + date.getHours() + ":0" + date.getMinutes();
            } else {
                return LocaleController.getString("Yesterday", R.string.Yesterday) + date.getHours() + ":" + date.getMinutes();
            }
        }
//        long yesterdayBeforeStartMillis = yesterdayStartMillis - oneDayMillis;
//        if (timeStamp >= yesterdayBeforeStartMillis && !LocaleController.getCurrentLanguageName().equals("English")) {
//            Date date = new Date(timeStamp);
//            if (date.getMinutes() < 10) {
//                return LocaleController.getString("date_before_yesterday", R.string.date_before_yesterday) + date.getHours() + ":0" + date.getMinutes();
//            } else {
//                return LocaleController.getString("date_before_yesterday", R.string.date_before_yesterday) + date.getHours() + ":" + date.getMinutes();
//            }
//
////            return "前天";
//        }
        strTime = timeFormat(timeStamp, "yyyy-MM-dd HH:mm");
        return strTime;
    }

    public static String fcFormat2Date(long timeStamp) {
        if (String.valueOf(timeStamp).length() == 10) {
            timeStamp = timeStamp * 1000L;
        }

        Date date = new Date(timeStamp);
        Calendar calendar = Calendar.getInstance();
        calendar.get(Calendar.DAY_OF_MONTH);
        long now = calendar.getTimeInMillis();
        calendar.setTime(date);
        long past = calendar.getTimeInMillis();
        // 相差的秒数
        long time = (now - past) / 1000;

        if (time <= 60) { // 1分钟内
            return LocaleController.getString("fc_time_recently", R.string.fc_time_recently);
        } else if (time <= 3600) {//1小时内
            return String.format(LocaleController.getString(R.string.fc_time_format_minute), time / 60);
        } else if (time <= 3600 * 24) {//一天内
            return String.format(LocaleController.getString(R.string.fc_time_format_hour), time / 3600);
        } else if (time <= 3600 * 48) {//昨天内
            return String.format(LocaleController.getString(R.string.fc_time_format_yesterday), timeFormat(timeStamp, "HH:mm"));
//        } else if (time >= 3600 * 48 && time < 3600 * 72) {
//            return sb.append("前天").toString();
        } else {
            calendar.clear();
            calendar.setTime(new Date(now));
            int nowYear = calendar.get(Calendar.YEAR);
            calendar.setTime(date);
            int pastYear = calendar.get(Calendar.YEAR);
            if (pastYear == nowYear) {//今年
                return timeFormat(timeStamp, "MM-dd HH:mm");
            } else {//去年
                return timeFormat(timeStamp, "yyyy-MM-dd HH:mm");
            }
        }
    }


    /**
     * @param time 2019-12-09T20:50:52+08:00  转date  otc
     * @return
     */
    public static Date getDate(String time) {
        Date date = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        try {
            date = sdf.parse(time);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date;
    }

    /**
     * 精确到毫秒
     *
     * @param timeStamp
     * @return
     */
    public static String setDate(String timeStamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        if (timeStamp == null || timeStamp.isEmpty() || timeStamp.equals("null")) {
            return "";
        }
        return sdf.format(new Date(Long.valueOf(timeStamp)));
    }

    public static String fcFormat(Date timeStamp) {
        if (timeStamp == null) {
            return "";
        }
        String strTime = "";
        long curTimeMillis = System.currentTimeMillis();
        Date curDate = new Date(curTimeMillis);
        int todayHoursSeconds = curDate.getHours() * 60 * 60;
        int todayMinutesSeconds = curDate.getMinutes() * 60;
        int todaySeconds = curDate.getSeconds();
        int todayMillis = (todayHoursSeconds + todayMinutesSeconds + todaySeconds) * 1000;
        long todayStartMillis = curTimeMillis - todayMillis;
        if (timeStamp.getTime() >= todayStartMillis) {
            if (timeStamp.getMinutes() < 10) {
                strTime = timeStamp.getHours() + ":0" + timeStamp.getMinutes();//显示几时几分
            } else {
                strTime = timeStamp.getHours() + ":" + timeStamp.getMinutes();//显示几时几分
            }
            return LocaleController.getString("MessageScheduleToday", R.string.MessageScheduleToday) + strTime;
        }
        int oneDayMillis = 24 * 60 * 60 * 1000;
        long yesterdayStartMillis = todayStartMillis - oneDayMillis;
        if (timeStamp.getTime() >= yesterdayStartMillis) {
            if (timeStamp.getMinutes() < 10) {
                return LocaleController.getString("Yesterday", R.string.Yesterday) + timeStamp.getHours() + ":0" + timeStamp.getMinutes();
            } else {
                return LocaleController.getString("Yesterday", R.string.Yesterday) + timeStamp.getHours() + ":" + timeStamp.getMinutes();
            }
        }
        long yesterdayBeforeStartMillis = yesterdayStartMillis - oneDayMillis;
        if (timeStamp.getTime() >= yesterdayBeforeStartMillis) {
            if (timeStamp.getMinutes() < 10) {
                return LocaleController.getString("date_before_yesterday", R.string.date_before_yesterday) + timeStamp.getHours() + ":0" + timeStamp.getMinutes();
            } else {
                return LocaleController.getString("date_before_yesterday", R.string.date_before_yesterday) + timeStamp.getHours() + ":" + timeStamp.getMinutes();
            }
        }
        strTime = timeFormat(timeStamp.getTime(), "yyyy-MM-dd ");
        return strTime;
    }

    /**
     * 格式化
     *
     * @param timeStamp 时间戳
     * @param format    yyyy-MM-dd
     * @return
     */
    public static String timeFormat(long timeStamp, String format) {
        SimpleDateFormat sf = new SimpleDateFormat(format);
        return sf.format(timeStamp);
    }

    /**
     * 十位时间戳字符串转年月
     *
     * @param timeStamp
     * @return
     */
    public static String YearMon(long timeStamp) {
        SimpleDateFormat sdr = new SimpleDateFormat("yyyy年MM月");
        String times = sdr.format(new Date(timeStamp * 1000L));
        return times;

    }


    /**
     * 根据用户生日Date数据计算年龄
     */
    public static int getAgeByBirthday(Date birthday) {
        Calendar cal = Calendar.getInstance();

        if (cal.before(birthday)) {
            throw new IllegalArgumentException(
                    "The birthDay is before Now.It's unbelievable!");
        }

        int yearNow = cal.get(Calendar.YEAR);
        int monthNow = cal.get(Calendar.MONTH) + 1;
        int dayOfMonthNow = cal.get(Calendar.DAY_OF_MONTH);

        cal.setTime(birthday);
        int yearBirth = cal.get(Calendar.YEAR);
        int monthBirth = cal.get(Calendar.MONTH) + 1;
        int dayOfMonthBirth = cal.get(Calendar.DAY_OF_MONTH);

        int age = yearNow - yearBirth;

        if (monthNow <= monthBirth) {
            if (monthNow == monthBirth) {
                // monthNow==monthBirth
                if (dayOfMonthNow < dayOfMonthBirth) {
                    age--;
                }
            } else {
                // monthNow>monthBirth
                age--;
            }
        }
        return age;
    }

}
