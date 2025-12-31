package im.rightkinghts.ui.hviews;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/11/16 13:44
 * @description: 替换系统控件ImageView
 */
@SuppressLint("AppCompatCustomView")
public class MryImageView extends MryAlphaImageView {

    /**
     * 自定义属性：render  boolean
     * 在xml文件引用，render值决定是否对imageview进行颜色渲染
     */

    private boolean render = false;

    public MryImageView(Context context) {
        this(context, null);
    }

    public MryImageView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryImageView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (attrs != null) {
            TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.MryImageView);
            render = ta.getBoolean(R.styleable.MryImageView_render, false);
            ta.recycle();
        }
        if (render) {
            setColorFilterMultiply(Theme.key_actionBarDefaultIcon);
        }
    }

//    /**
//     * @param resId    资源id
//     * @param colorKey Theme中颜色的key值
//     *
//     * @date 2019/11/16 15:19
//     * <p>
//     * @description 设置ImageView资源，适用于渲染白色图标（渲染的结果为纯色，不适合彩色图片）
//     */
//    public void setImageResource(int resId, String colorKey) {
//        if (render) {
//            setColorFilter(new PorterDuffColorFilter(Theme.getColor(colorKey), PorterDuff.Mode.MULTIPLY));
//        }
//        setImageResource(resId);
//    }
//
//    /**
//     * @param resId    资源id
//     * @param colorKey Theme中颜色的key值
//     *
//     * @date 2019/11/16 15:19
//     * <p>
//     * @description 设置ImageView资源，适用于渲染带颜色图标（渲染的结果为纯色，不适合彩色图片）
//     */
//    public void setImageDrawable(int resId, String colorKey) {
//        Drawable mutate = getContext().getResources().getDrawable(resId).mutate();
//        if (render) {
//            mutate.setColorFilter(new PorterDuffColorFilter(Theme.getColor(colorKey), PorterDuff.Mode.MULTIPLY));
//        }
//        setImageDrawable(mutate);
//    }
}
