package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;

import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatButton;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.helper.MryAlphaViewHelper;

/**
 * Copyright (C), 2019,
 * <p>
 * version: 1.0
 * create-date:  2019/12/4 12:01
 * last-modify-date:  2019/12/4 12:01
 * description: 带有透明度的button
 */
public class MryAlphaButton extends AppCompatButton implements MryAlphaViewInf {

    private MryAlphaViewHelper mAlphaViewHelper;
    protected boolean mAlphaEnable;

    public MryAlphaButton(Context context) {
        this(context, null);
    }

    public MryAlphaButton(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryAlphaButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs, defStyleAttr);
    }

    private void init(Context context, AttributeSet attrs, int defStyleAttr) {
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.MryAlphaButton);
        int style = a.getInteger(R.styleable.MryAlphaButton_mryTextStyle, 0);
        mAlphaEnable = a.getBoolean(R.styleable.MryTextView_mryAlphaEnable, true);
        boolean render = a.getBoolean(R.styleable.MryAlphaButton_render, false);
        String textKey = a.getString(R.styleable.MryAlphaButton_textKey);
        String hintKey = a.getString(R.styleable.MryAlphaButton_hintKey);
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
    public void setPressed(boolean pressed) {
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

    @Override
    public void setChangeAlphaWhenPress(boolean changeAlphaWhenPress) {
        getAlphaViewHelper().setChangeAlphaWhenPress(changeAlphaWhenPress);
    }

    @Override
    public void setChangeAlphaWhenDisable(boolean changeAlphaWhenDisable) {
        getAlphaViewHelper().setChangeAlphaWhenDisable(changeAlphaWhenDisable);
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

//    @Override
//    public void setSelected(boolean selected) {
//        super.setSelected(selected);
//        getAlphaViewHelper().onEnabledChanged(this, selected);
//    }
}
