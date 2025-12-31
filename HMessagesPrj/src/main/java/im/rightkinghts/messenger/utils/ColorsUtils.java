package im.rightkinghts.messenger.utils;

import android.graphics.Color;

/**
 * Copyright (C), 2019
 * <p>
 * Author : J
 * CreateDate: 2019/11/12 11:30
 * Description:
 */
public class ColorsUtils {

    /**
     *
     * @create-date 2019/11/12 11:31
     * <P>
     * @description
     *              根据一个颜色获取更深的颜色
     * @param color 相对基础颜色
     * @return int  需要获取的色值
     */
    public static int getDarkerColor(int color) {
        float[] hsv = new float[3];
        // 转换成hvs
        Color.colorToHSV(color, hsv);
        // make darker
        // 饱和度更高
        //hsv[1] = hsv[1] + 0.1f;
        // 明度降低
        hsv[2] = hsv[2] - 0.1f;
        return Color.HSVToColor(hsv);
    }

    /**
     *
     * @create-date 2019/11/12 11:31
     * <P>
     * @description
     *              根据一个颜色获取更浅的颜色
     * @param color 相对基础颜色
     * @return int  需要获取的色值
     */
    public int getLrighterColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);

        hsv[1] = hsv[1] - 0.1f;
        hsv[2] = hsv[2] + 0.1f;
        int darkerColor = Color.HSVToColor(hsv);
        return darkerColor;
    }

}
