package im.rightkinghts.ui.utils.number;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

import im.rightkinghts.messenger.FileLog;

/**
 * Copyright (C), 2019,
 * <p>
 * <p>
 * <p>
 * version: 1.0
 * create-date:  2019/12/6 17:49
 * last-modify-date:  2019/12/6 17:49
 * description: 金钱工具类，包含了对金钱的一些标准处理
 */
public class MoneyUtil extends NumberUtil {

    public static final String TAG = MoneyUtil.class.getName();

    /**
     * 将金钱转换成12123.25 类型的数据
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @return 转换后的数据
     */
    public static double formatToDouble(double money, int countAfterPoint) {
        return formatToDouble(String.valueOf(money), countAfterPoint);
    }

    public static double formatToDouble(String money, int countAfterPoint) {
        return formatToDoubleDown(money, countAfterPoint);
    }


    /**
     * 将金钱转换成12123.25 类型的数据 四舍五入
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @return 转换后的数据
     */
    public static double formatToDoubleHalfUp(double money, int countAfterPoint) {
        return formatToDoubleHalfUp(String.valueOf(money), countAfterPoint);
    }

    public static double formatToDoubleHalfUp(String money, int countAfterPoint) {
        return formatToDouble(money, countAfterPoint, RoundingMode.HALF_UP);
    }


    /**
     * 将金钱转换成12123.25 类型的数据 四舍五入
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @return 转换后的数据
     */
    public static double formatToDoubleHalfDown(double money, int countAfterPoint) {
        return formatToDoubleHalfDown(String.valueOf(money), countAfterPoint);
    }

    public static double formatToDoubleHalfDown(String money, int countAfterPoint) {
        return formatToDouble(money, countAfterPoint, RoundingMode.HALF_DOWN);
    }


    /**
     * 将金钱转换成12123.25 类型的数据 向上取整
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @return 转换后的数据
     */
    public static double formatToDoubleUp(double money, int countAfterPoint) {
        return formatToDoubleUp(String.valueOf(money), countAfterPoint);
    }

    public static double formatToDoubleUp(String money, int countAfterPoint) {
        return formatToDouble(money, countAfterPoint, RoundingMode.UP);
    }


    /**
     * 将金钱转换成12123.25 类型的数据 向下取整
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @return 转换后的数据
     */
    public static double formatToDoubleDown(double money, int countAfterPoint) {
        return formatToDoubleDown(String.valueOf(money), countAfterPoint);
    }

    public static double formatToDoubleDown(String money, int countAfterPoint) {
        return formatToDouble(money, countAfterPoint, RoundingMode.DOWN);
    }

    /**
     * 将金钱转换成12123.25 类型的数据
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @return 转换后的数据
     */
    public static double formatToDouble(double money, int countAfterPoint, RoundingMode mode) {
        return formatToDouble(String.valueOf(money), countAfterPoint, mode);
    }


    /**********************************************************************************************************************************
     /**********************************************************************************************************************************
     /*********************************************************************************************************************************/


    /****************************************************************************************/
    public static String formatToString(double money, int countAfterPoint) {
        return formatToString(String.valueOf(money), countAfterPoint, true);
    }

    public static String formatToString(double money, int countAfterPoint, boolean needComm) {
        return formatToString(String.valueOf(money), countAfterPoint, needComm);
    }

    public static String formatToString(String money, int countAfterPoint) {
        return formatToStringHalfDown(money, countAfterPoint);
    }

    /**
     * 将金钱转换成121,23.25 类型的字符串 标准类型 四舍五入
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @param needComm        是否需要逗号
     * @return 转换后的数据
     */
    public static String formatToString(String money, int countAfterPoint, boolean needComm) {
        return formatToStringHalfDown(money, countAfterPoint, needComm);
    }
    /****************************************************************************************/


    /****************************************************************************************/
    public static String formatToStringHalfUp(double money, int countAfterPoint) {
        return formatToStringHalfUp(String.valueOf(money), countAfterPoint, true);
    }

    public static String formatToStringHalfUp(double money, int countAfterPoint, boolean needComm) {
        return formatToStringHalfUp(String.valueOf(money), countAfterPoint, needComm);
    }

    public static String formatToStringHalfUp(String money, int countAfterPoint) {
        return formatToString(money, countAfterPoint, RoundingMode.HALF_UP, true);
    }

    /**
     * 将金钱转换成121,23.25 类型的字符串
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @param needComm        是否需要逗号
     * @return 转换后的数据
     */
    public static String formatToStringHalfUp(String money, int countAfterPoint, boolean needComm) {
        return formatToString(money, countAfterPoint, RoundingMode.HALF_UP, needComm);
    }
    /****************************************************************************************/


    /****************************************************************************************/
    public static String formatToStringHalfDown(double money, int countAfterPoint) {
        return formatToStringHalfDown(String.valueOf(money), countAfterPoint, true);
    }

    public static String formatToStringHalfDown(double money, int countAfterPoint, boolean needComm) {
        return formatToStringHalfDown(String.valueOf(money), countAfterPoint, needComm);
    }

    public static String formatToStringHalfDown(String money, int countAfterPoint) {
        return formatToString(money, countAfterPoint, RoundingMode.HALF_DOWN, true);
    }

    /**
     * 将金钱转换成121,23.25 类型的字符串 标准类型 四舍五入
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @param needComm        是否需要逗号
     * @return 转换后的数据
     */
    public static String formatToStringHalfDown(String money, int countAfterPoint, boolean needComm) {
        return formatToString(money, countAfterPoint, RoundingMode.HALF_DOWN, needComm);
    }
    /****************************************************************************************/


    /****************************************************************************************/
    public static String formatToStringUp(double money, int countAfterPoint) {
        return formatToStringUp(String.valueOf(money), countAfterPoint, true);
    }

    public static String formatToStringUp(double money, int countAfterPoint, boolean needComm) {
        return formatToStringUp(String.valueOf(money), countAfterPoint, needComm);
    }

    public static String formatToStringUp(String money, int countAfterPoint) {
        return formatToString(money, countAfterPoint, RoundingMode.UP, true);
    }

    /**
     * 将金钱转换成121,23.25 类型的字符串 向上取整
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @param needComm        是否需要逗号
     * @return 转换后的数据
     */
    public static String formatToStringUp(String money, int countAfterPoint, boolean needComm) {
        return formatToString(money, countAfterPoint, RoundingMode.UP, needComm);
    }
    /****************************************************************************************/


    /****************************************************************************************/
    public static String formatToStringDown(double money, int countAfterPoint) {
        return formatToStringDown(String.valueOf(money), countAfterPoint, true);
    }

    public static String formatToStringDown(double money, int countAfterPoint, boolean needComm) {
        return formatToStringDown(String.valueOf(money), countAfterPoint, needComm);
    }

    public static String formatToStringDown(String money, int countAfterPoint) {
        return formatToString(money, countAfterPoint, RoundingMode.DOWN, true);
    }

    /**
     * 将金钱转换成121,23.25 类型的字符串 向下取整
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @param needComm        是否需要逗号
     * @return 转换后的数据
     */
    public static String formatToStringDown(String money, int countAfterPoint, boolean needComm) {
        return formatToString(money, countAfterPoint, RoundingMode.DOWN, needComm);
    }
    /****************************************************************************************/


    /****************************************************************************************/
    public static String formatToString(double money, int countAfterPoint, RoundingMode mode, boolean needComm) {
        return formatToString(String.valueOf(money), countAfterPoint, mode, needComm);
    }
    /****************************************************************************************/


    /****************************************************************************************/
    /**
     * 格式化金钱
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @return 转换后的数据
     */
    public static double formatToDouble(String money, int countAfterPoint, RoundingMode mode) {
        try {
            final String r = formatToString(money, countAfterPoint, mode, false);
            if (isNumber(r)) {
                return Double.parseDouble(r);
            }
            return 0.00;
        } catch (Exception e) {
            FileLog.e(TAG + " =====> " + e.getMessage());
            return 0.00;
        }
    }

    /**
     * 格式化金钱
     *
     * @param money           金钱
     * @param countAfterPoint 小数点保留的位数
     * @param needComm        是否需要逗号
     * @return 转换后的数据
     */
    public static String formatToString(String money, int countAfterPoint, RoundingMode mode, boolean needComm) {
        if (isNumber(money)) {
            String regex = needComm ? "#,##0." : "###0.";
            if (countAfterPoint <= 0) {
                regex = needComm ? "#,###" : "####";
            }
            BigDecimal bigDecimal = new BigDecimal(money);
            String newMoney = bigDecimal.setScale(countAfterPoint, mode).toPlainString();
            double m = Double.parseDouble(newMoney);
            if (countAfterPoint < 0) {
                countAfterPoint = 2;
            }
            StringBuilder sb = new StringBuilder(regex);
            for (int i = 0; i < countAfterPoint; i++) {
                sb.append("0");
            }
            DecimalFormat df = new DecimalFormat(sb.toString());
            return df.format(m);
        }
        return "0.00";
    }
    /****************************************************************************************/


    /**
     * 单位换算:分->元
     *
     * @param amount 分
     * @param scale  保留小数点位数
     */
    public static String fenToYuan(double amount, int scale) {
        return new BigDecimal(amount).divide(new BigDecimal(100)).setScale(scale).toString();
    }
}
