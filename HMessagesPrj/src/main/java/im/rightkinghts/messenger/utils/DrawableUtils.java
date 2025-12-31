package im.rightkinghts.messenger.utils;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;

import androidx.annotation.NonNull;
import androidx.core.graphics.drawable.DrawableCompat;

import im.rightkinghts.messenger.AndroidUtilities;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/11/7 21:26
 * Description:
 */
public class DrawableUtils {


    /**
     * @param 将字节数组转换为ImageView可调用的Bitmap对象
     * @param bytes
     * @param opts
     * @return Bitmap
     */
    public static Bitmap getPicFromBytes(byte[] bytes, BitmapFactory.Options opts) {
        if (bytes != null) {

            if (opts != null) {
                return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
            } else {
                return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            }
        }
        return null;
    }


    /**
     * Drawable 颜色转化类
     *
     * @param drawable
     * @param color    资源
     * @return 改变颜色后的Drawable
     */
    public static Drawable tintDrawable(@NonNull Drawable drawable, int color) {
        Drawable wrappedDrawable = DrawableCompat.wrap(drawable);
        DrawableCompat.setTint(wrappedDrawable, color);
        return wrappedDrawable;
    }

    /**
     * Drawable 颜色转化类
     *
     * @param drawable 源Drawable
     * @param colors
     * @return 改变颜色后的Drawable
     */
    public static Drawable tintListDrawable(@NonNull Drawable drawable, ColorStateList colors) {
        Drawable wrappedDrawable = DrawableCompat.wrap(drawable);
        DrawableCompat.setTintList(wrappedDrawable, colors);
        return wrappedDrawable;
    }

    /**
     *
     * @create-date 2019/11/14 15:27
     * <p>
     * @description 创建一个有层级的Drawable
     */
    public static Drawable createLayerDrawable(int innerColor, int strokeColor, float conrnerRadius) {
        return createLayerDrawable(innerColor, strokeColor, conrnerRadius, 0, 0, 0, 0);
    }

    /**
     *
     * @create-date 2019/11/14 15:27
     * <p>
     * @description 创建一个有层级的Drawable
     */
    public static Drawable createLayerDrawable(int innerColor, int strokeColor, float conrnerRadius, int insetLeft, int insetTop,
                                               int insetRight, int insetBottom) {
        GradientDrawable roundRect = new GradientDrawable();
        roundRect.setShape(GradientDrawable.RECTANGLE);
        roundRect.setColor(Color.TRANSPARENT);

        GradientDrawable innerRect = new GradientDrawable();
        innerRect.setShape(GradientDrawable.RECTANGLE);
        innerRect.setCornerRadius(conrnerRadius);
        innerRect.setColor(innerColor);
        innerRect.setStroke(AndroidUtilities.dp(0.5f), strokeColor);
        InsetDrawable insetLayer2 = new InsetDrawable(innerRect, insetLeft, insetTop, insetRight, insetBottom);
        return new LayerDrawable(new Drawable[]{roundRect, insetLayer2});
    }


    /**
     * 创建一个从左到右渐变的drawable
     * @param radii 圆角半径
     * @param colors 从左到右渐变的颜色
     * */
    public static Drawable getGradientDrawable(float[] radii,int...colors){

        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,colors);
        gradientDrawable.setShape(GradientDrawable.RECTANGLE);
        gradientDrawable.setCornerRadii(radii);
        return gradientDrawable;
    }
}
