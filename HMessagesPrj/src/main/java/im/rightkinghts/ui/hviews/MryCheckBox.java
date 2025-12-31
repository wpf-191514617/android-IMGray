package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.core.graphics.drawable.DrawableCompat;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/6 13:40
 * last-modify-date:  2019/12/6 13:40
 * description:
 */
public class MryCheckBox extends AppCompatCheckBox {

    private int[] mColorThemeArr;
    private PorterDuff.Mode mBackgroundTintMode;

    public MryCheckBox(Context context) {
        this(context, null);
    }

    public MryCheckBox(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryCheckBox(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    protected void init(Context context) {
        mColorThemeArr = new int[2];
        mColorThemeArr[0] = Theme.getColor(Theme.key_themeCheckBoxUnchecked);
        mColorThemeArr[1] = Theme.getColor(Theme.key_themeCheckBoxChecked);
        changeState();
    }

    protected void changeState() {
        if (mColorThemeArr == null) return;
        if (!isChecked()) {
            ColorStateList colorStateList = ColorStateList.valueOf(mColorThemeArr[0]);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                setBackgroundTintList(colorStateList);
            } else {
                setSuopportBackgroundTintList(colorStateList, mBackgroundTintMode);
            }
            setButtonTintList(colorStateList);
        } else {
            ColorStateList colorStateList = ColorStateList.valueOf(mColorThemeArr[1]);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                setBackgroundTintList(colorStateList);
            } else {
                setSuopportBackgroundTintList(colorStateList, mBackgroundTintMode);
            }
            setButtonTintList(colorStateList);
        }
    }

    @Override
    public void setChecked(boolean checked) {
        super.setChecked(checked);
        changeState();
    }

    @Override
    public void setButtonTintMode(@Nullable PorterDuff.Mode tintMode) {
        super.setButtonTintMode(tintMode);
    }

    @Override
    public void setButtonTintList(@Nullable ColorStateList tint) {
        super.setButtonTintList(tint);
    }

    @Override
    public void setBackgroundTintList(@Nullable ColorStateList tint) {
        super.setBackgroundTintList(tint);
    }

    @Override
    public void setBackgroundTintMode(@Nullable PorterDuff.Mode tintMode) {
        super.setBackgroundTintMode(tintMode);
        mBackgroundTintMode = tintMode;
    }

    protected void setSuopportBackgroundTintList(@Nullable ColorStateList colorStateList, @Nullable PorterDuff.Mode tintMode) {
        Drawable backgroundDrawable = getBackground();
        try {
            if (backgroundDrawable != null) {
                backgroundDrawable = DrawableCompat.wrap(backgroundDrawable);
                backgroundDrawable = backgroundDrawable.mutate();
                DrawableCompat.setTintList(backgroundDrawable, colorStateList);
                DrawableCompat.setTintMode(backgroundDrawable, tintMode);
                // The drawable (or one of its children) may not have been
                // stateful before applying the tint, so let's try again.
                if (backgroundDrawable.isStateful()) {
                    backgroundDrawable.setState(getDrawableState());
                }
                setBackground(backgroundDrawable);
            }
        } catch (Exception e) {
            FileLog.e(getClass().getName() + " =====> setSuopportBackgroundTintList() = " + e.getMessage());
        }
    }

    public void setColorThemeArr(int[] colorThemeArr) {
        this.mColorThemeArr = colorThemeArr;
        changeState();
    }

    public void setCheckedColor(String themeCheckColorKey) {
        setCheckedColor(Theme.getColor(themeCheckColorKey));
    }

    public void setCheckedColor(int checkedColor) {
        mColorThemeArr[1] = checkedColor;
        changeState();
    }

    public void setUncheckedColor(String themeUncheckedColorKey) {
        setUncheckedColor(Theme.getColor(themeUncheckedColorKey));
    }

    public void setUncheckedColor(int uncheckedColor) {
        mColorThemeArr[0] = uncheckedColor;
        changeState();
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
