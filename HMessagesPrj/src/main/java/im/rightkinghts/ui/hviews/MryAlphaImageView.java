package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Build;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatImageView;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.helper.MryAlphaViewHelper;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/9 17:16
 * last-modify-date:  2019/12/9 17:16
 * description: 支持按压和disable改变透明度的imageView
 */
public class MryAlphaImageView extends AppCompatImageView implements MryAlphaViewInf {

    private MryAlphaViewHelper mAlphaViewHelper;

    private boolean mUseDefaultColorFilter, mChangedAlphaWhenPressedEnable = true;

    //日间模式的按钮颜色
    private int mNightThemeColor;

    public MryAlphaImageView(Context context) {
        super(context);
    }

    public MryAlphaImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MryAlphaImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedArray t = context.obtainStyledAttributes(attrs, R.styleable.MryAlphaImageView);
        mUseDefaultColorFilter = t.getBoolean(R.styleable.MryAlphaImageView_useDefalutColorFilter, false);
        t.recycle();
        if (mUseDefaultColorFilter) {
            setColor(PorterDuff.Mode.MULTIPLY);
        }
    }

    private void setColor(PorterDuff.Mode mode) {
        if (Theme.getCurrentTheme() != null) {
            if (!Theme.getCurrentTheme().isDark() && mNightThemeColor != 0) {
                setColorFilter(new PorterDuffColorFilter(mNightThemeColor, mode));
                return;
            }
        }
        setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton), mode));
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
        getAlphaViewHelper().onPressedChanged(this, pressed);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        getAlphaViewHelper().onEnabledChanged(this, enabled);
    }

    /**
     * 设置是否要在 press 时改变透明度
     *
     * @param changeAlphaWhenPress 是否要在 press 时改变透明度
     */
    public void setChangeAlphaWhenPress(boolean changeAlphaWhenPress) {
        getAlphaViewHelper().setChangeAlphaWhenPress(changeAlphaWhenPress);
    }

    /**
     * 设置是否要在 disabled 时改变透明度
     *
     * @param changeAlphaWhenDisable 是否要在 disabled 时改变透明度
     */
    public void setChangeAlphaWhenDisable(boolean changeAlphaWhenDisable) {
        getAlphaViewHelper().setChangeAlphaWhenDisable(changeAlphaWhenDisable);
    }

    /**
     * 日间模式的按钮默认颜色
     *
     * @param nightThemeColor 颜色值
     */
    public void setNightThemeColor(int nightThemeColor) {
        setNightThemeColor(nightThemeColor, PorterDuff.Mode.SRC_IN);
    }

    /**
     * 日间模式的按钮默认颜色
     *
     * @param nightThemeColor 颜色值
     */
    public void setNightThemeColor(int nightThemeColor, PorterDuff.Mode mode) {
        this.mNightThemeColor = nightThemeColor;
        setColor(mode);
    }

    /**
     * 设置图片背景颜色, 附带主题变化 MULTIPLY 模式
     *
     * @param colorThemeKey 背景主题颜色的key值
     */
    public void setBackgroundColorMultiply(String colorThemeKey) {
        setBackgroundColor(colorThemeKey, PorterDuff.Mode.MULTIPLY);
    }

    /**
     * 设置图片背景颜色, 附带主题变化 SRC_IN 模式
     *
     * @param colorThemeKey 背景主题颜色的key值
     */
    public void setBackgroundColorSrcIn(String colorThemeKey) {
        setBackgroundColor(colorThemeKey, PorterDuff.Mode.SRC_IN);
    }

    /**
     * 设置图片背景颜色, 附带主题变化
     *
     * @param colorThemeKey 背景主题颜色的key值
     * @param mode          模式
     */
    public void setBackgroundColor(String colorThemeKey, PorterDuff.Mode mode) {
        if (colorThemeKey != null) {
            super.setBackgroundColor(Theme.getColor(colorThemeKey));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                setBackgroundTintMode(mode);
            }
        }
    }


    /**
     * 设置图片背景资源文件, 附带主题变化 MULTIPLY 模式
     *
     * @param resId         图片资源id
     * @param colorThemeKey 背景主题颜色的key值
     */
    public void setBackgroundResourceMultiply(int resId, String colorThemeKey) {
        setBackgroundResource(resId, colorThemeKey, PorterDuff.Mode.MULTIPLY);
    }


    /**
     * 设置图片背景资源文件, 附带主题变化 SRC_IN 模式
     *
     * @param resId         图片资源id
     * @param colorThemeKey 背景主题颜色的key值
     */
    public void setBackgroundResourceSrcIn(int resId, String colorThemeKey) {
        setBackgroundResource(resId, colorThemeKey, PorterDuff.Mode.SRC_IN);
    }

    /**
     * 设置图片背景资源文件, 附带主题变化
     *
     * @param resId         图片资源id
     * @param colorThemeKey 背景主题颜色的key值
     * @param mode          模式
     */
    public void setBackgroundResource(int resId, String colorThemeKey, PorterDuff.Mode mode) {
        super.setBackgroundResource(resId);
        setColorFilter(colorThemeKey, mode);
    }

    /**
     * 设置图片资源文件, 附带主题变化 MULTIPLY 模式
     *
     * @param resId         图片资源id
     * @param colorThemeKey 主题颜色的key值
     */
    public void setImageResourceMultiply(int resId, String colorThemeKey) {
        setImageResource(resId, colorThemeKey, PorterDuff.Mode.MULTIPLY);
    }

    /**
     * 设置图片资源文件, 附带主题变化 SRC_IN 模式
     *
     * @param resId         图片资源id
     * @param colorThemeKey 主题颜色的key值
     */
    public void setImageResourceSrcIn(int resId, String colorThemeKey) {
        setImageResource(resId, colorThemeKey, PorterDuff.Mode.SRC_IN);
    }

    /**
     * 设置图片资源文件, 附带主题变化
     *
     * @param resId         图片资源id
     * @param colorThemeKey 主题颜色的key值
     * @param mode          模式
     */
    public void setImageResource(int resId, String colorThemeKey, PorterDuff.Mode mode) {
        super.setImageResource(resId);
        setColorFilter(colorThemeKey, mode);
    }

    /**
     * 设置图片主题颜色 MULTIPLY 模式
     *
     * @param colorThemeKey 主题颜色的key值
     */
    public void setColorFilterMultiply(String colorThemeKey) {
        setColorFilter(colorThemeKey, PorterDuff.Mode.MULTIPLY);
    }

    /**
     * 设置图片主题颜色 SRC_IN 模式
     *
     * @param colorThemeKey 主题颜色的key值
     */
    public void setColorFilterSrcIn(String colorThemeKey) {
        setColorFilter(colorThemeKey, PorterDuff.Mode.SRC_IN);
    }

    /**
     * 设置图片主题颜色
     *
     * @param colorThemeKey 主题颜色的key值
     * @param mode          模式
     */
    public void setColorFilter(String colorThemeKey, PorterDuff.Mode mode) {
        if (colorThemeKey == null) return;
        super.setColorFilter(Theme.getColor(colorThemeKey), mode);
    }
}
