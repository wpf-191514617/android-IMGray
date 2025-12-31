package im.rightkinghts.ui.components.filter;

import android.text.InputFilter;
import android.text.SpannableStringBuilder;
import android.text.Spanned;

import java.nio.charset.Charset;

import im.rightkinghts.messenger.AndroidUtilities;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2020/4/26 11:00
 * @last-modify-date: 2020/4/26 11:00
 * @description: 限制最大输入字节数的filter
 */
public class MaxByteLengthFilter implements InputFilter {

    private int mMaxAllowByteLength;
    private boolean mAllowEmoji;

    public MaxByteLengthFilter() {
        this(48);
    }

    public MaxByteLengthFilter(int maxAllowByteLength) {
        this(maxAllowByteLength, true);
    }

    public MaxByteLengthFilter(int maxAllowByteLength, boolean allowEmoji) {
        this.mMaxAllowByteLength = maxAllowByteLength;
        this.mAllowEmoji = allowEmoji;
    }

    @Override
    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
        int len;
        boolean more = false;
        do {
            SpannableStringBuilder builder = new SpannableStringBuilder(dest).replace(dstart, dend, source.subSequence(start, end));
            if (AndroidUtilities.containsEmoji(source) && !mAllowEmoji) {
                source = "";
            } else {
                len = builder.toString().getBytes(Charset.defaultCharset()).length;
                more = len > mMaxAllowByteLength;
                if (more) {
                    if (AndroidUtilities.containsEmoji(source) && mAllowEmoji) {
                        end = 0;
                        source = "";
                    } else {
                        end--;
                        source = source.subSequence(start, end);
                    }
                }
            }
        } while (more);
        return source;
    }
}
