package im.rightkinghts.messenger.utils;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import im.rightkinghts.messenger.AndroidUtilities;

//使用demo
//llInfo.setBackground(ShapeUtils.create(ContextCompat.getColor(activity, R.color.colorWhite), DisplayUtils.dip2px(activity, 5)));

public class ShapeUtils {

    /**
     * 创建bgColor颜色并且具有圆角的背景
     *
     * @param bgColor
     * @param cornerRadius
     * @return
     */
    public static ShapeDrawable create(int bgColor, float cornerRadius) {
        return new ShapeDrawable.Builder()
                .gradientType(ShapeDrawable.RECTANGLE)
                .solidColor(bgColor)
                .cornerRadius(cornerRadius)
                .build();
    }

    /**
     * 创建有渐变色的背景
     *
     * @param cornerRadius             圆角值
     * @param colors                   渐变颜色数组
     * @param orientation              渐变方向取值如：GradientDrawable.Orientation.TOP_BOTTOM
     * @return                         生成的Drawable
     */
    public static GradientDrawable createGradient(float cornerRadius, int[] colors, GradientDrawable.Orientation orientation){
        GradientDrawable gradientDrawable = new GradientDrawable(orientation,  colors);
        gradientDrawable.setCornerRadius(AndroidUtilities.dp(cornerRadius));
        return gradientDrawable;
    }

    /**
     * 创建bgColor颜色并且只具有顶部圆角的背景
     *
     * @param bgColor
     * @param cornerRadiusLeftTop
     * @param cornerRadiusRightTop
     * @return
     */
    public static ShapeDrawable createTop(int bgColor, float cornerRadiusLeftTop, float cornerRadiusRightTop) {
        return new ShapeDrawable.Builder()
                .gradientType(ShapeDrawable.RECTANGLE)
                .solidColor(bgColor)
                .cornerRadiusLeftTop(cornerRadiusLeftTop)
                .cornerRadiusRightTop(cornerRadiusRightTop)
                .build();
    }

    /**
     * 创建bgColor颜色并且只具有左上部和左下部圆角的背景
     *
     * @param bgColor
     * @param cornerRadiusLeftTop
     * @param cornerRadiusLeftBottom
     * @return
     */
    public static ShapeDrawable createLeftAndBottom(int bgColor, float cornerRadiusLeftTop, float cornerRadiusLeftBottom) {
        return new ShapeDrawable.Builder()
                .gradientType(ShapeDrawable.RECTANGLE)
                .solidColor(bgColor)
                .cornerRadiusLeftTop(cornerRadiusLeftTop)
                .cornerRadiusLeftBottom(cornerRadiusLeftBottom)
                .build();
    }

    /**
     * 创建bgColor颜色并且只具有底部圆角的背景
     *
     * @param bgColor
     * @param cornerRadiusLeftBottom
     * @param cornerRadiusRightBottom
     * @return
     */
    public static ShapeDrawable createBottom(int bgColor, float cornerRadiusLeftBottom, float cornerRadiusRightBottom) {
        return new ShapeDrawable.Builder()
                .gradientType(ShapeDrawable.RECTANGLE)
                .solidColor(bgColor)
                .cornerRadiusLeftBottom(cornerRadiusLeftBottom)
                .cornerRadiusRightBottom(cornerRadiusRightBottom)
                .build();
    }

    public static ShapeDrawable createOnlyStroke(int strokeColor, float strokeWidth, float cornerRadius){
        return new ShapeDrawable.Builder()
                .gradientType(ShapeDrawable.RECTANGLE)
                .strokeColor(strokeColor)
                .strokeWidth(strokeWidth)
                .cornerRadius(cornerRadius)
                .build();
    }

    public static ShapeDrawable createStrokeAndFill(int strokeColor, float strokeWidth, float cornerRadius, int solidColor){
        return new ShapeDrawable.Builder()
                .gradientType(ShapeDrawable.RECTANGLE)
                .strokeColor(strokeColor)
                .strokeWidth(strokeWidth)
                .cornerRadius(cornerRadius)
                .solidColor(solidColor)
                .build();
    }

    public static ShapeDrawable createOnlyFill(float cornerRadius, int solidColor){
        return new ShapeDrawable.Builder()
                .gradientType(ShapeDrawable.RECTANGLE)
                .cornerRadius(cornerRadius)
                .solidColor(solidColor)
                .build();
    }

    public static class ShapeDrawable extends GradientDrawable {

        public static final int RECTANGLE = 0;

        public static final int OVAL = 1;

        public static final int LINE = 2;

        private int gradientType;//RECTANGLE OVAL LINE

        private int solidColor;//颜色填充

        private int strokeColor;//边框颜色

        private float cornerRadius;//周周边角

        private float strokeWidth;//边框宽度

        private float dashGap;//边框虚线间距

        private float dashWidth;//边框虚线宽度

        private float cornerRadiusLeftTop;//左上角的边角

        private float cornerRadiusLeftBottom;//左下角的边角

        private float cornerRadiusRightTop;//右上角的边角

        private float cornerRadiusRightBottom;//右下角的边角

        public ShapeDrawable(int gradientType, int solidColor, int strokeColor, float cornerRadius, float strokeWidth, float dashGap, float dashWidth) {
            this.gradientType = gradientType;
            this.solidColor = solidColor;
            this.strokeColor = strokeColor;
            this.cornerRadius = cornerRadius;
            this.strokeWidth = strokeWidth;
            this.dashGap = dashGap;
            this.dashWidth = dashWidth;
        }

        private ShapeDrawable(Builder builder) {
            gradientType = builder.gradientType;
            solidColor = builder.solidColor;
            strokeColor = builder.strokeColor;
            cornerRadius = builder.cornerRadius;
            strokeWidth = builder.strokeWidth;
            dashGap = builder.dashGap;
            dashWidth = builder.dashWidth;
            cornerRadiusLeftTop = builder.cornerRadiusLeftTop;
            cornerRadiusLeftBottom = builder.cornerRadiusLeftBottom;
            cornerRadiusRightTop = builder.cornerRadiusRightTop;
            cornerRadiusRightBottom = builder.cornerRadiusRightBottom;
            this.setGradientType(gradientType);
            solidColor = solidColor == 0 ? Color.parseColor("#00000000") : solidColor;
            strokeColor = strokeColor == 0 ? Color.parseColor("#00000000") : strokeColor;
            this.setColor(solidColor);
            if (strokeWidth != 0) {
                if (dashGap != 0 && dashWidth != 0) {
                    this.setStroke((int) strokeWidth, strokeColor, dashGap, dashWidth);
                } else {
                    this.setStroke((int) strokeWidth, strokeColor);
                }
            }
            if (cornerRadius > 0) {
                this.setCornerRadius(cornerRadius);
            } else {
                // 左上 左上 右上 右上 右下 右下 左下 左下
                this.setCornerRadii(new float[]{cornerRadiusLeftTop, cornerRadiusLeftTop, cornerRadiusRightTop, cornerRadiusRightTop, cornerRadiusRightBottom, cornerRadiusRightBottom, cornerRadiusLeftBottom, cornerRadiusLeftBottom});
            }
        }


        public static final class Builder {
            private int gradientType;
            private int solidColor;
            private int strokeColor;
            private float cornerRadius;
            private float strokeWidth;
            private float dashGap;
            private float dashWidth;
            private float cornerRadiusLeftTop;
            private float cornerRadiusLeftBottom;
            private float cornerRadiusRightTop;
            private float cornerRadiusRightBottom;

            public Builder() {
            }

            public Builder cornerRadiusLeftTop(float val) {
                cornerRadiusLeftTop = val;
                return this;
            }

            public Builder cornerRadiusLeftBottom(float val) {
                cornerRadiusLeftBottom = val;
                return this;
            }

            public Builder cornerRadiusRightTop(float val) {
                cornerRadiusRightTop = val;
                return this;
            }

            public Builder cornerRadiusRightBottom(float val) {
                cornerRadiusRightBottom = val;
                return this;
            }

            public Builder gradientType(int val) {
                gradientType = val;
                return this;
            }

            public Builder solidColor(int val) {
                solidColor = val;
                return this;
            }

            public Builder solidColor(String val) {
                solidColor = Color.parseColor(val);
                return this;
            }

            public Builder strokeColor(int val) {
                strokeColor = val;
                return this;
            }

            public Builder strokeColor(String val) {
                strokeColor = Color.parseColor(val);
                return this;
            }

            public Builder cornerRadius(float val) {
                cornerRadius = val;
                return this;
            }

            public Builder strokeWidth(float val) {
                strokeWidth = val;
                return this;
            }

            public Builder dashGap(float val) {
                dashGap = val;
                return this;
            }

            public Builder dashWidth(float val) {
                dashWidth = val;
                return this;
            }

            public ShapeDrawable build() {
                return new ShapeDrawable(this);
            }
        }
    }
}