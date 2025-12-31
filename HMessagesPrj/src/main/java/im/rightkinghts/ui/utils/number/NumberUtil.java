package im.rightkinghts.ui.utils.number;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import androidx.annotation.NonNull;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/6 17:40
 * last-modify-date:  2019/12/6 17:40
 * description: 数字工具类
 */
public class NumberUtil {

    public static boolean isEmpty(CharSequence str) {
        return str == null || str.length() == 0 || "null".equals(str.toString());
    }

    /**
     * 判断字符串是否是数字
     */
    public static boolean isNumber(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return Pattern.compile("([0-9]\\d*\\.?\\d*)|(0\\.\\d*[0-9])").matcher(str).matches();
    }

    /**
     * 是否数值类型，整数或小数
     */
    public static boolean isNumericalValue(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return Pattern.compile("^[+-]?(([1-9]{1}\\d*)|([0]{1}))(\\.(\\d)+)?$").matcher(str).matches();
    }

    /**
     * 是否整数(^[+-]?(([1-9]{1}\\d*)|([0]{1}))$)
     */
    public static boolean isNumericInt(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return Pattern.compile("(^[+-]?([0-9]|([1-9][0-9]*))$)").matcher(str).matches();
    }

    /**
     * 是否小数
     */
    public static boolean isNumericDouble(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return Pattern.compile("^[+-]?(([1-9]\\d*\\.?\\d+)|(0{1}\\.\\d+)|0{1})").matcher(str).matches();
    }

    /**
     * 是否正整数
     */
    public static boolean isNumericPositiveInt(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return Pattern.compile("^[+-]?(([1-9]{1}\\d*)|([0]{1}))$").matcher(str).matches();
    }

    /**
     * 判断是否是正整数数或者一位小数
     */
    public static boolean isOneDouble(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return Pattern.compile("^(\\d+\\.\\d{1,1}|\\d+)$").matcher(str).matches();
    }

    /**
     * 判断是否是正整数数或者两位小数
     */
    public static boolean isTwoDouble(CharSequence str) {
        if (isEmpty(str)) {
            return false;
        }
        return Pattern.compile("^(\\d+\\.\\d{1,2}|\\d+)$").matcher(str).matches();
    }

    /**
     * 判断给定字符串是否小于给定的值(min)
     *
     * @param min 判断的基准值
     */
    public static boolean isNumLess(String str, float min) {
        if (!isNumber(str)) {
            return false;
        }
        float val = Float.parseFloat(str);
        return (val < min);
    }

    /**
     * 判断给定字符串是否小于给定的值(min)
     *
     * @param str1 需要比较的第一个值
     * @param str2 需要比较的第二个值
     * @return 当2个值都不是数据String时, 请参考 {@link String#compareTo(String)}方法 当2个值是数据String时, 0:相等  -1: str1<str2   1: str1>str2
     */
    public static int compareTo(String str1, String str2) {
        if (!isNumber(str1) || !isNumber(str2)) {
            return str1.compareTo(str2);
        }
        double val1 = Double.parseDouble(str1);
        double val2 = Double.parseDouble(str2);
        return Double.compare(val1, val2);
    }

    /**
     * 判断给定的字符串大于说给定的值
     *
     * @param max 判断的基准值
     */
    public static boolean isNumMore(String str, float max) {
        if (!isNumber(str)) {
            return false;
        }
        float val = Float.parseFloat(str);
        return (val > max);
    }

    /**
     * 截取第一次出现的数字
     */
    public static String getFirstNumbers(CharSequence str) {
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(str);
        while (matcher.find()) {
            return matcher.group(0);
        }
        return "";
    }

    /**
     * 取出字符串中的所有数字
     *
     * @param str 字符串
     * @return 不会为空，但是可能是empty
     */
    @NonNull
    public static String[] getNumbersFromStr(String str) {
        return getNumbersFromStr(str, -1);
    }

    /**
     * 取出字符串中的数字
     *
     * @param str    字符串
     * @param length 字符串中数字的长度    -1：表示取出所有数字
     * @return 不会为空，但是可能是empty
     */
    @NonNull
    public static String[] getNumbersFromStr(String str, int length) {
        List<String> result = new LinkedList<>();
        if (str != null && str.length() > 0) {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(str);
            int index = 0;
            while (matcher.find()) {
                if (length > 0 && index >= length) {
                    break;
                }
                result.add(matcher.group(0));
                index++;
            }
        }
        return result.toArray(new String[0]);
    }

    /**
     * 对于double类型数据的保留几位小数，并且是向上取整的方式
     *
     * @param originData 原始数据
     * @param scale      需要保留的位数
     * @return 转换后的数据
     */
    public static double roundUp(double originData, int scale) {
        return roundUp(originData + "", scale);
    }

    /**
     * 对于double类型数据的保留几位小数，并且是向上取整的方式
     *
     * @param originData 原始数据
     * @param scale      需要保留的位数
     * @return 转换后的数据
     */
    public static double roundUp(String originData, int scale) {
        return roundByRoundingMode(originData, scale, RoundingMode.UP);
    }

    public static double roundHalfUp(double originData, int scale) {
        return roundHalfUp(originData + "", scale);
    }

    /**
     * 对于double类型数据的保留几位小数，并且是四舍五入
     *
     * @param originData 原始数据
     * @param scale      需要保留的位数
     * @return 转换后的数据
     */
    public static double roundHalfUp(String originData, int scale) {
        return roundByRoundingMode(originData, scale, RoundingMode.HALF_UP);
    }

    public static double roundByRoundingMode(double originData, int scale, RoundingMode mode) {
        return roundByRoundingMode(originData + "", scale, mode);
    }

    /**
     * 对于double类型数据的保留几位小数，并且是指定的取整模式进行转换
     *
     * @param originData 原始数据
     * @param scale      需要保留的位数
     * @param mode       取整模式
     * @return 转换后的数据
     */
    public static double roundByRoundingMode(String originData, int scale, RoundingMode mode) {
        if (isNumber(originData)) {
            if (scale <= 0) {
                scale = 2;
            }
            BigDecimal b = new BigDecimal(originData);
            return b.setScale(scale, mode).doubleValue();
        }
        return 0.00;
    }

    /**
     * 去掉科学计数法
     *
     * @param originData 源数据
     * @param scale      需要保留的位数
     */
    public static String replacesSientificE(double originData, int scale) {
        StringBuilder regex = new StringBuilder("#0.");
        if (scale <= 0) {
            scale = 2;
        }
        for (int i = 0; i < scale; i++) {
            regex.append("0");
        }
        return replacesSientificE(originData, regex.toString());
    }

    /**
     * 去掉科学计数法
     *
     * @param originData 源数据
     * @param regex      需要格式化的格式, 默认为 #0.00 保留2为小数
     */
    public static String replacesSientificE(double originData, String regex) {
        if (isEmpty(regex)) {
            regex = "#0.00";
        }
        DecimalFormat df = new DecimalFormat(regex);
        String a = df.format(originData);
        return a;
    }

    /**
     * 转换为百分比(四舍五入)
     *
     * @param originData  原始数据
     * @param digitsCount 位数
     * @return 转换后的数据
     */
    public static String toPercentHalf(double originData, int digitsCount) {
        return toPercentHalf(originData + "", digitsCount);
    }

    /**
     * 转换为百分比(四舍五入)
     *
     * @param originData  原始数据
     * @param digitsCount 位数
     * @return 转换后的数据
     */
    public static String toPercentHalf(String originData, int digitsCount) {
        return toPercent(originData, digitsCount, RoundingMode.HALF_UP);
    }

    /**
     * 按照给定的转换模式转换为百分比
     *
     * @param originData  原始数据
     * @param digitsCount 位数
     * @param mode        转换模式
     * @return 转换后的数据
     */
    public static String toPercent(double originData, int digitsCount, RoundingMode mode) {
        return toPercent(originData + "", digitsCount, mode);
    }

    /**
     * 按照给定的转换模式转换为百分比
     *
     * @param originData  原始数据
     * @param digitsCount 位数
     * @param mode        转换模式
     * @return 转换后的数据
     */
    public static String toPercent(String originData, int digitsCount, RoundingMode mode) {
        if (isNumber(originData)) {
            double newData = Double.parseDouble(originData);
            NumberFormat percent = NumberFormat.getPercentInstance();
            percent.setMinimumFractionDigits(digitsCount);
            percent.setRoundingMode(mode);
            return percent.format(newData);
        }
        return originData;
    }
}
