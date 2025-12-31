package im.rightkinghts.ui.components.toast;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.MryRoundButtonDrawable;

/*
 * desc   : 默认黑色样式实现
 */
public class ToastBlackStyle {

    public ToastBlackStyle() {
    }

    public int getGravity() {
        return Gravity.TOP;
    }

    public int getXOffset() {
        return 0;
    }

    public int getYOffset() {
        return AndroidUtilities.dp(59);
    }

    public int getZ() {
        return 30;
    }

    public int getMaxLines() {
        return 5;
    }

    public int getPaddingStart() {
        return AndroidUtilities.dp(15);
    }

    public int getPaddingEnd() {
        return getPaddingStart();
    }

    public int getPaddingTop() {
        return AndroidUtilities.dp(10);
    }

    public int getPaddingBottom() {
        return getPaddingTop();
    }

    public int getCornerRadius() {
        return AndroidUtilities.dp(23);
    }

    public int getBackgroundColor() {
        return Theme.getColor(Theme.key_windowBackgroundWhite);
    }

    public Drawable getBackground() {
        MryRoundButtonDrawable bg = new MryRoundButtonDrawable();
        bg.setIsRadiusAdjustBounds(true);
        bg.setStroke(0, 0);
        bg.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhite)));
        return bg;
    }

    public int getTextColor() {
        return Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
    }

    public float getTextSize() {
        return 15;
    }

    public int getMinimumWidth() {
        return 0;
    }

    public int getMinimumHeight() {
        return AndroidUtilities.dp(45);
    }

    public Typeface getTypeFace() {
//        return AndroidUtilities.getTypeface("fonts/remedium.ttf");
        return null;
    }
}