package im.rightkinghts.ui.utils;

import android.text.TextUtils;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/3/4 16:09
 * @description:
 */

public class TextHideUtils {

    /**
     * 替换选定范围内的字符
     * @param src
     * @param replacement
     * @param begin
     * @param end
     * @return
     */
    public static String hide(String src, String replacement, int begin, int end) {
        try {
            StringBuilder sb = new StringBuilder();
            if (!TextUtils.isEmpty(src)) {
                if (src.length() == 1 && begin == 0 && end >= 0) {
                    sb.append(src.replaceAll(".", replacement));
                } else {
                    String preStr = src.substring(0, begin);
                    String midStr = src.substring(begin, end);
                    String sufStr = src.substring(end);
                    if (!TextUtils.isEmpty(preStr)) {
                        sb.append(preStr);
                    }
                    if (!TextUtils.isEmpty(midStr)) {
                        sb.append(midStr.replaceAll(".", replacement));
                    }
                    if (!TextUtils.isEmpty(sufStr)) {
                        sb.append(sufStr);
                    }
                }
            }
            return sb.toString();
        } catch (StringIndexOutOfBoundsException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 用*替换选定范围内的字符
     * @param src
     * @param begin
     * @param end
     * @return
     */
    public static String hide(String src, int begin, int end) {
        return hide(src, "*", begin, end);
    }

    /**
     * 替换所有字符
     * @param src
     * @param replacement
     * @return
     */
    public static String hideAll(String src, String replacement) {
        return hide(src, replacement, 0, src.length());
    }

    /**
     * 用*替换所有字符
     * @param src
     * @return
     */
    public static String hideAll(String src) {
        return hideAll(src, "*");
    }
}
