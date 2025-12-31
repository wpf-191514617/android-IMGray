package im.rightkinghts.ui.utils.timer;

import android.os.CountDownTimer;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.blankj.utilcode.util.TimeUtils;

import java.net.URL;
import java.net.URLConnection;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/7 11:26
 * last-modify-date:  2019/12/7 11:26
 * description: 订单倒计时工具类
 */
public class OrderCountDownHelper {

    //订单创建时间
    private String mOrderCreateTimeStr;
    private long mOrderCreateTimeMills;

    //约定的倒计时分钟数
    private int termsMin;

    //需要进行比较的时间,如果不传,默认为订单创建时间+付款期限
    private String mCompareTimeStr;
    private long mCompareTimeMills;

    private OrderCountDownTimer mTimer;

    private OrderCountDownCallBack callBack;

    public OrderCountDownHelper() {
    }

    public void start() {
        if (mOrderCreateTimeStr != null) {
            mOrderCreateTimeMills = TimeUtils.string2Millis(mOrderCreateTimeStr);
        }
        if (mOrderCreateTimeMills == 0) {
            return;
        }
        if (mCompareTimeStr != null) {
            mCompareTimeMills = TimeUtils.string2Millis(mCompareTimeStr);
        }
        if (mCompareTimeStr == null && mCompareTimeMills == 0) {
            mCompareTimeMills = getNetTime();
        }
        if (mCompareTimeMills == 0) {
            return;
        }
        //计算订单创建时间与现在的毫秒差值
        long span = Math.abs(mOrderCreateTimeMills - mCompareTimeMills);
        //转换服务器约定倒计时时间毫秒数
        long standardSpan = termsMin * 60 * 1000;

        //计算2者差值
        long cutSpan = standardSpan - span;
        //订单已经超时了
        if (cutSpan <= 0) {
            if (callBack != null) {
                callBack.onTick(true, "00:00:00");
            }
        } else {
            cancel();
            mTimer = new OrderCountDownTimer(cutSpan, 1000);
            mTimer.setCallBack(callBack);
            mTimer.start();
        }
    }

    public void cancel() {
        if (mTimer != null && mTimer.isRunning) {
            mTimer.cancel();
            mTimer = null;
        }
    }

    public void restart() {
        mCompareTimeMills = getNetTime();
        start();
    }

    public void destroy() {
        cancel();
        callBack = null;
    }

    @Nullable
    public OrderCountDownTimer getTimer() {
        return mTimer;
    }

    public boolean isRunning() {
        return mTimer != null && mTimer.isRunning;
    }

    public static long getNetTime() {
        String webUrl = "http://www.ntsc.ac.cn";//中国科学院国家授时中心
        try {
            URL url = new URL(webUrl);
            URLConnection uc = url.openConnection();
            uc.setReadTimeout(5000);
            uc.setConnectTimeout(5000);
            uc.connect();
            long correctTime = uc.getDate();
            return correctTime;
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }

    public OrderCountDownHelper setOrderCreateTimeStr(String orderCreateTimeStr) {
        this.mOrderCreateTimeStr = orderCreateTimeStr;
        return this;
    }

    public OrderCountDownHelper setOrderCreateTimeMills(long orderCreateTimeMills) {
        this.mOrderCreateTimeMills = orderCreateTimeMills;
        return this;
    }

    public OrderCountDownHelper setTermsMin(int termsMin) {
        this.termsMin = termsMin;
        return this;
    }

    public OrderCountDownHelper setCompareTimeStr(String compareTimeStr) {
        this.mCompareTimeStr = compareTimeStr;
        return this;
    }

    public OrderCountDownHelper setCompareTimeMills(long compareTimeMills) {
        this.mCompareTimeMills = compareTimeMills;
        return this;
    }

    public OrderCountDownHelper setCallBack(OrderCountDownCallBack callBack) {
        this.callBack = callBack;
        return this;
    }

    public static class OrderCountDownTimer extends CountDownTimer {

        private boolean isRunning;

        private OrderCountDownCallBack callBack;

        public OrderCountDownTimer(long millisInFuture, long countDownInterval) {
            super(millisInFuture, countDownInterval);
        }

        @Override
        public void onTick(long millisUntilFinished) {
            isRunning = millisUntilFinished != 0;
            if (millisUntilFinished == 0) {
                if (callBack != null) {
                    callBack.onTick(true, "00:00:00");
                }
            } else {
                if (callBack != null) {
                    //剩余天数
                    long days = millisUntilFinished / 86400000;
                    //剩余小时
                    long hours = millisUntilFinished / 3600000;
                    //剩余分钟数
                    long min = millisUntilFinished / 60000;
                    //剩余秒数
                    long sec = millisUntilFinished / 1000 % 60;
                    StringBuilder builder = new StringBuilder();
                    if (days > 0) {
                        builder.append(days).append(LocaleController.getString("TimeUnitOfDay", R.string.TimeUnitOfDay));
                    }
                    if (hours >= 0 && hours < 10) {
                        builder.append("0");
                    }
                    builder.append(hours).append(":");
                    if (min >= 0 && min < 10) {
                        builder.append("0");
                    }
                    builder.append(min).append(":");
                    if (sec >= 0 && sec < 10) {
                        builder.append("0");
                    }
                    builder.append(sec);
                    callBack.onTick(false, builder.toString());
                }
            }
        }

        @Override
        public void onFinish() {
            isRunning = false;
            if (callBack != null) {
                callBack.onTick(true, "00:00:00");
            }
        }

        public boolean isRunning() {
            return isRunning;
        }

        public void setCallBack(OrderCountDownCallBack callBack) {
            this.callBack = callBack;
        }
    }

    public interface OrderCountDownCallBack {

        /**
         * 已经格式化的剩余时间,默认为 00:00:00,如果有天的,会显示00:00:00:00
         *
         * @param isFinish      是否已经倒计时完成   true:完成  false:未完成
         * @param remainingTime 已经格式化的剩余时间
         */
        void onTick(boolean isFinish, @NonNull String remainingTime);
    }
}
