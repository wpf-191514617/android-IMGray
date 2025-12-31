package im.rightkinghts.ui.hui.adapter;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 17:04
 * @description:
 */

import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class InputNumberFilter implements InputFilter {

    private int max = 500;
    Pattern p;

    public InputNumberFilter(int max) {
        p = Pattern.compile("([0-9])*");
        this.max = max;
    }

    @Override
    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {

        /**
         * source    新输入的字符串
         * start    新输入的字符串起始下标，一般为0
         * end    新输入的字符串终点下标，一般为source长度-1
         * dest    输入之前文本框内容
         * dstart    原内容起始坐标，一般为0
         * dend    原内容终点坐标，一般为dest长度-1
         */

        String sourceText = source.toString();
        String destText = dest.toString();

        if (TextUtils.isEmpty(sourceText)) {
            return "";
        }

        Matcher matcher = p.matcher(source);
        if (!matcher.matches()) {
            return "";
        } else {
            if ("0".equals(source.toString()) && dstart == 0) {
                return "";
            }
        }

        String first = destText.substring(0, dstart);
        String second = destText.substring(dstart);
        String sum = first + sourceText + second;
        double sumText = Double.parseDouble(sum);
        if (max > -1 && sumText > max) {
            return dest.subSequence(dstart, dend);
        }
        return dest.subSequence(dstart, dend) + sourceText;
    }
}