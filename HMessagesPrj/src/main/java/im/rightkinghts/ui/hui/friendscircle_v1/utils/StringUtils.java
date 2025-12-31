package im.rightkinghts.ui.hui.friendscircle_v1.utils;

import android.text.TextUtils;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-30 11:46
 * @description:
 */
public class StringUtils {

    /**
     * 用来设置名字不能超过6个汉子跟12个字符的
     * @param str
     * @param maxLen  显示的内容字数
     * @return 返回的是截取超过的字符跟省略号
     */
    public static String handleTextName(String str, int maxLen) {
        maxLen ++;//省略号占一位
        if (TextUtils.isEmpty(str)) {
            return str;
        }
        int count = 0;
        int endIndex=0;
        for (int i = 0; i < str.length(); i++) {
            char item = str.charAt(i);
            if (item < 128) {
                count = count + 1;
            } else {
                count = count + 2;
            }
            if(maxLen==count || (item>=128 && maxLen+1==count)){
                endIndex=i;
            }
        }
        if (count <= maxLen) {
            return str;
        } else {

            return str.substring(0, endIndex) + "...";
        }

    }
}
