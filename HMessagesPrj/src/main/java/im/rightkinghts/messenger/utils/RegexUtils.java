package im.rightkinghts.messenger.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Copyright (C), 2020,
 * <p>
 * author: supre
 * last-modifier: supre
 * version: 1.0
 * create-date:  2020/1/14 14:24
 * last-modify-date:  2020/1/14 14:24
 * description:
 */
public class RegexUtils {

    private static final String urlStr = "(((https|http)?://)?([a-z0-9]+[.])|(www.))"
            + "\\w+[.|\\/]([a-z0-9]{0,})?[[.]([a-z0-9]{0,})]+((/[\\S&&[^,;\u4E00-\u9FA5]]+)+)?([.][a-z0-9]{0,}+|/?)";
    private static Pattern ptUrl = Pattern.compile("(((https|http)?://)?([a-z0-9]+[.])|(www.))"
            + "\\w+[.|\\/]([a-z0-9]{0,})?[[.]([a-z0-9]{0,})]+((/[\\S&&[^,;\u4E00-\u9FA5]]+)+)?([.][a-z0-9]{0,}+|/?)");


    /**
     * 判断输入的第一个字符是否是英文
     */
    public static boolean firstLetterIsEnglishLetter(CharSequence chars) {
        if (chars != null && chars.length() > 0) {
            return Pattern.compile("([a-zA-Z])").matcher(chars.charAt(0) + "").matches();
        }
        return false;
    }

    /**
     * 判断是否含有英文和数字,不限以谁开头
     */
    public static boolean hasLetterAndNumber(CharSequence str, boolean allowUnderLine) {
        boolean hasDigit = false;
        boolean hasLetter = false;
        for (int i = 0; i < str.length(); i++) {
            if (!hasDigit && Character.isDigit(str.charAt(i))) {
                hasDigit = true;
            }
            if (!hasLetter && Character.isLetter(str.charAt(i))) {
                hasLetter = true;
            }
            if (hasDigit && hasLetter) {
                break;
            }
        }
        boolean isMatches = Pattern.matches(allowUnderLine ? ("^[a-zA-Z0-9_]+$") : ("^[a-zA-Z0-9]+$"), str);
        return hasDigit && hasLetter && isMatches;
    }


    public static boolean hasLink(String str) {
        if (str == null)
            return false;
        Matcher m = ptUrl.matcher(str);
        int count = 0;
        while (m.find()) {
            count++;
        }
        return count != 0;
    }

}
