package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.Gravity;

import androidx.annotation.Nullable;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019,
 * <p>
 * <p>
 * <p>
 * version: 1.0
 * create-date:  2019/12/4 13:44
 * last-modify-date:  2019/12/4 13:44
 * description: 圆角Button，可以设置圆角，可以没有圆角，可以设置圆角为宽度的一半，可以设置空心圆角，可以设置实心圆角
 */
public class MryRoundButton extends MryAlphaButton {

    private MryRoundButtonDrawable mRoundBg;
    private boolean isStroke;
    private float mRadius;
    private float mRadiusTopLeft;
    private float mRadiusTopRight;
    private float mRadiusBottomLeft;
    private float mRadiusBottomRight;

    public MryRoundButton(Context context) {
        this(context, null);
    }

    public MryRoundButton(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryRoundButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs, defStyleAttr);
    }

    private void init(Context context, AttributeSet attrs, int defStyleAttr) {
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.MryRoundButton, defStyleAttr, 0);
        ColorStateList colorBg = typedArray.getColorStateList(R.styleable.MryRoundButton_mryBackgroundColor);
        ColorStateList colorBorder = typedArray.getColorStateList(R.styleable.MryRoundButton_mryBorderColor);
        int borderWidth = typedArray.getDimensionPixelSize(R.styleable.MryRoundButton_mryBorderWidth, 0);
        boolean isRadiusAdjustBounds = typedArray.getBoolean(R.styleable.MryRoundButton_mryIsRadiusAdjustBounds, false);
        isStroke = typedArray.getBoolean(R.styleable.MryRoundButton_mryButtonStyleStroke, true);
        mRadius = typedArray.getDimensionPixelSize(R.styleable.MryRoundButton_mryRadius, 0);
        mRadiusTopLeft = typedArray.getDimensionPixelSize(R.styleable.MryRoundButton_mryRadiusTopLeft, 0);
        mRadiusTopRight = typedArray.getDimensionPixelSize(R.styleable.MryRoundButton_mryRadiusTopRight, 0);
        mRadiusBottomLeft = typedArray.getDimensionPixelSize(R.styleable.MryRoundButton_mryRadiusBottomLeft, 0);
        mRadiusBottomRight = typedArray.getDimensionPixelSize(R.styleable.MryRoundButton_mryRadiusBottomRight, 0);
        typedArray.recycle();

        mRoundBg = new MryRoundButtonDrawable();
        mRoundBg.setBgData(colorBg);
        mRoundBg.setStrokeData(borderWidth, colorBorder);
        setIsRadiusAdjustBounds(isRadiusAdjustBounds);
        setRadius(mRadiusTopLeft, mRadiusTopRight, mRadiusBottomLeft, mRadiusBottomRight);
        if (isStroke) {
            setPrimaryRoundStrokeStyle(mRadius);
        } else {
            setPrimaryRoundFillStyle(mRadius);
        }
        setBackground(mRoundBg);

        int[] padding = new int[]{getPaddingLeft(), getPaddingTop(), getPaddingRight(), getPaddingBottom()};
        if ((padding[0] = padding[1] = padding[2] = padding[3]) == 0) {
            setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
        } else {
            setPadding(padding[0], padding[1], padding[2], padding[3]);
        }

//        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        setGravity(Gravity.CENTER);
    }

    @Override
    public void setBackgroundColor(int color) {
        mRoundBg.setBgData(ColorStateList.valueOf(color));
    }

    @Override
    public void setBackgroundColor(String colorThemeKey) {
        mRoundBg.setBgData(ColorStateList.valueOf(Theme.getColor(colorThemeKey)));
    }

    public void resetBackground() {
        setBackground(mRoundBg);
    }

    public void setBgData(@Nullable ColorStateList colors) {
        mRoundBg.setBgData(colors);
    }

    public void setStrokeData(int width, String strokeColorKey) {
        setStrokeData(width, Theme.getColor(strokeColorKey));
    }

    public void setStrokeData(int width, int strokeColor) {
        setStrokeData(width, ColorStateList.valueOf(strokeColor));
    }

    public void setStrokeData(int width, @Nullable ColorStateList colors) {
        mRoundBg.setStrokeData(width, colors);
    }

    public void setStrokeWidth(int width) {
        mRoundBg.setStrokeWidth(width);
    }

    public int getStrokeWidth() {
        return mRoundBg.getStrokeWidth();
    }

    public void setStrokeColors(ColorStateList colors) {
        mRoundBg.setStrokeColors(colors);
    }

    public void setIsRadiusAdjustBounds(boolean isRadiusAdjustBounds) {
        mRoundBg.setIsRadiusAdjustBounds(isRadiusAdjustBounds);
    }

    public void setRadius(float radius) {
        this.mRadius = radius;
        setRadius(0, 0, 0, 0);
    }

    public void setRadius(float topLeftRadius, float topRightRadius, float bottomLeftRadius, float bottomRightRadius) {
        mRadiusTopLeft = topLeftRadius;
        mRadiusTopRight = topRightRadius;
        mRadiusBottomLeft = bottomLeftRadius;
        mRadiusBottomRight = bottomRightRadius;
        if (mRadiusTopLeft > 0 || mRadiusTopRight > 0 || mRadiusBottomLeft > 0 || mRadiusBottomRight > 0) {
            float[] radii = new float[]{
                    mRadiusTopLeft, mRadiusTopLeft,
                    mRadiusTopRight, mRadiusTopRight,
                    mRadiusBottomLeft, mRadiusBottomLeft,
                    mRadiusBottomRight, mRadiusBottomRight
            };
            mRoundBg.setCornerRadii(radii);
        } else {
            mRoundBg.setCornerRadius(mRadius);
            if (mRadius == 0) {
                mRoundBg.setIsRadiusAdjustBounds(false);
            }
        }
    }

    public void setPrimaryRoundFillStyle(float radius) {
        setStrokeData(0, 0);
        setRadius(radius);
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton));
        setTextColor(Color.WHITE);
    }

    public void setPrimaryRoundStrokeStyle(float radius) {
        setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
        setRadius(radius);
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
    }

    public void setPrimaryRadiusAdjustBoundsFillStyle() {
        setStrokeData(0, 0);
        setIsRadiusAdjustBounds(false);
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton));
        setTextColor(Color.WHITE);
    }

    public void setPrimaryRadiusAdjustBoundsStrokeStyle() {
        setStrokeData(1, ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
        setIsRadiusAdjustBounds(true);
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
    }

    public void setRoundBgGradientColors(int[] colorArr) {
        mRoundBg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        mRoundBg.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        mRoundBg.setColors(colorArr);
        setBackground(mRoundBg);
    }


    public void setRadiusAdjustBoundsFillStyle(String bgColorKey) {
        setRadiusAdjustBoundsFillStyle(Theme.getColor(bgColorKey));
    }

    public void setRadiusAdjustBoundsFillStyle(int bgColorKey) {
        setRadiusAdjustBoundsFillStyle(bgColorKey, Color.WHITE);
    }

    public void setRadiusAdjustBoundsFillStyle(String bgColorKey, String textColorKey) {
        setRadiusAdjustBoundsFillStyle(Theme.getColor(bgColorKey), textColorKey);
    }

    public void setRadiusAdjustBoundsFillStyle(int bgColorKey, String textColorKey) {
        setRadiusAdjustBoundsFillStyle(bgColorKey, Theme.getColor(textColorKey));
    }

    public void setRadiusAdjustBoundsFillStyle(String bgColorKey, int textColor) {
        setRadiusAdjustBoundsFillStyle(Theme.getColor(bgColorKey), textColor);
    }

    public void setRadiusAdjustBoundsFillStyle(int bgColorKey, int textColor) {
        setStrokeData(0, 0);
        setIsRadiusAdjustBounds(true);
        setBackgroundColor(bgColorKey);
        setTextColor(textColor);
    }
}
