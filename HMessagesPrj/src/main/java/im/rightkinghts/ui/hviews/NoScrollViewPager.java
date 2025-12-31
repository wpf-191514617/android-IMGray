package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewpager.widget.ViewPager;

import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/6 10:27
 * Description:
 * 禁止左右滑动的ViewPager[ no left-right sliding]
 */
public class NoScrollViewPager extends ViewPager {

    /* 是否允许滑动的开关， 默认禁止 */
    private boolean enScroll = false;


    public NoScrollViewPager(@NonNull Context context) {
        super(context);
    }

    public NoScrollViewPager(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
    }

    /**
     * 尽量不要做修改，以免影响事件的分发
     * Try not to make any changes so as not to affect the distribution of events.
     * forbidden return true
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        return super.dispatchTouchEvent(ev);
    }

    /**
     * 是否拦截事件： 拦截会到自己的onTouchEvent中处理；不拦截会传递事件;[whether to intercept envet. if interercpt to own onTouchEvent; other to distribute to child view]
     * <p>
     * return false;  不拦截事件
     * return true;     拦截事件，
     * return super.onInterceptTouchEvent(ev); 会有轻微移动
     */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        try {
            return enScroll && super.onInterceptTouchEvent(ev);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 是否消费事件：whether to comsum event
     * 消费：事件结束
     * 不消费：事件向父控件传递
     *
     * @param ev
     * @return
     */
    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        //return false; 可行,不消费,传给父控件
        //return true; 可行,消费,拦截事件
        //super.onTouchEvent(ev); 不行,
        //虽然onInterceptTouchEvent中拦截了,
        //但是如果viewpage里面子控件不是viewgroup,还是会调用这个方法.
        try {
            if (enScroll) {
                return super.onTouchEvent(ev);
            } else {
                return true;// 可行,消费,拦截事件
            }
        } catch (Exception e) {
            return false;
        }
    }

    public void setEnScroll(boolean enScroll) {
        this.enScroll = enScroll;
    }
}
