package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatTextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.helper.MryAlphaViewHelper;

/**
 * Copyright (C), 2019
 * <p>
 * Author : J
 * CreateDate: 2019/11/16 11:16
 * Description:
 * 自定义TextView，自适应App主题切换
 */
public class MryTextView extends AppCompatTextView {

    private MryAlphaViewHelper mAlphaViewHelper;
    private boolean mAlphaEnable;

    public MryTextView(Context context) {
        this(context, null);
    }

    public MryTextView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryTextView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.MryTextView);
        mAlphaEnable = a.getBoolean(R.styleable.MryTextView_mryAlphaEnable, true);
        int style = a.getInteger(R.styleable.MryTextView_mryTextStyle, 0);
        boolean render = a.getBoolean(R.styleable.MryTextView_render, false);
        String textKey = a.getString(R.styleable.MryTextView_textKey);
        String hintKey = a.getString(R.styleable.MryTextView_hintKey);
        a.recycle();

        if (style != 0) {
            if (style == 1) {
                setBold();
            } else if (style == 2) {
                setItalic();
            } else if (style == 3) {
                setBoldAndItalic();
            } else if (style == 4) {
                setMono();
            }
        }

        if (getTextColors() == null || render) {
            setHintColor(Theme.key_windowBackgroundWhiteHintText);
            setTextColor(Theme.key_windowBackgroundWhiteBlackText);
        }
        if (textKey != null) {
            setMryText(getResources().getIdentifier(textKey, "string", context.getPackageName()));
        }
        if (hintKey != null) {
            setMryHint(getResources().getIdentifier(hintKey, "string", context.getPackageName()));
        }
    }

    private MryAlphaViewHelper getAlphaViewHelper() {
        if (mAlphaViewHelper == null) {
            mAlphaViewHelper = new MryAlphaViewHelper(this);
        }
        return mAlphaViewHelper;
    }

    @Override
    public final void setPressed(boolean pressed) {
        super.setPressed(pressed);
        if (mAlphaEnable) {
            getAlphaViewHelper().onPressedChanged(this, pressed);
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (mAlphaEnable) {
            getAlphaViewHelper().onEnabledChanged(this, enabled);
        }
    }

    public void setAlphaEnable(boolean mAlphaEnable) {
        this.mAlphaEnable = mAlphaEnable;
    }

    public void setMryText(@StringRes int resId) {
        setText(LocaleController.getString(resId));
    }

    public void setMryHint(@StringRes int resId) {
        setHint(LocaleController.getString(resId));
    }

    public void setTextColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setTextColor(Theme.getColor(colorThemeKey));
    }

    public void setHintColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setHintTextColor(Theme.getColor(colorThemeKey));
    }

    public void setBackgroundColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setBackgroundColor(Theme.getColor(colorThemeKey));
    }

    public void setHighlightColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setHighlightColor(Theme.getColor(colorThemeKey));
    }

    public void setBold() {
        setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
    }

    public void setItalic() {
        setTypeface(AndroidUtilities.getTypeface("fonts/ritalic.ttf"));
    }

    public void setBoldAndItalic() {
        setTypeface(AndroidUtilities.getTypeface("fonts/rmediumitalic.ttf"));
    }

    public void setMono() {
        setTypeface(AndroidUtilities.getTypeface("fonts/rmono.ttf"));
    }
}
