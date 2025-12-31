package im.rightkinghts.ui.utils.number;

import java.text.SimpleDateFormat;
import java.util.Random;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/9 17:34
 * @description:
 */

public class StringUtils {

    private static SimpleDateFormat simpleDateFormat = new SimpleDateFormat( "yyyy-MM-dd hh:mm:ss EEEE");

    private static final String base = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";


    public static String getRandomString(int length) {          //length表示生成字符串的长度
        Random random = new Random();
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < length; i++) {
            int number = random.nextInt(base.length());
            sb.append(base.charAt(number));
        }
        return sb.toString();
    }

    public static String getTradeNo(int uid, int time) {
        return "android_" + uid + getRandomString(16) + time;
    }

    public static String getNonceStr(int time) {
        return getRandomString(20) + time;
    }

    public static String getWithdrawStr() {
        return "android_" +  getRandomString(8);
    }




}
