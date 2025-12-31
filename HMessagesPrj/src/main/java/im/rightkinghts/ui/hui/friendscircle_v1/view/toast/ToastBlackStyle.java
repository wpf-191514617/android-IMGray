package im.rightkinghts.ui.hui.friendscircle_v1.view.toast;

import android.view.Gravity;

import im.rightkinghts.messenger.AndroidUtilities;


/*
 * desc   : 默认黑色样式实现
 */
public class ToastBlackStyle {

    public ToastBlackStyle() {
    }

    public int getGravity() {
        return Gravity.CENTER;
    }


    public int getXOffset() {
        return 0;
    }


    public int getYOffset() {
        return 0;
    }


    public int getZ() {
        return 30;
    }


    public int getMaxLines() {
        return 5;
    }


    public int getPaddingEnd() {
        return getPaddingStart();
    }


    public int getPaddingBottom() {
        return getPaddingTop();
    }

    public int getCornerRadius() {
        return AndroidUtilities.dp(9);
    }


    public int getBackgroundColor() {
        return 0X7f000000;
    }


    public int getTextColor() {
        return 0XffFFFFFF;
    }


    public float getTextSize() {
        return 14;
    }


    public int getPaddingStart() {
        return AndroidUtilities.dp(16);
    }


    public int getPaddingTop() {
        return AndroidUtilities.dp(10);
    }
}