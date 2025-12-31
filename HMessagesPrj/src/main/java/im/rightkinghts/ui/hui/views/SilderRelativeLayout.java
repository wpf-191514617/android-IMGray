package im.rightkinghts.ui.hui.views;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.Scroller;

import com.socks.library.KLog;

import im.rightkinghts.messenger.AndroidUtilities;

/**
 * 自定义可以滑动的RelativeLayout, 可以右滑退出activity ，左滑进入新的activity
 * 内部组件可以是webview，listview,scrollview
 *
 */
public class SilderRelativeLayout extends RelativeLayout {
    /**
     * SildingFinishLayout布局的父布局
     */
    private ViewGroup mParentView;
    /**
     * 滑动的最小距离
     */
    private int mTouchSlop;
    /**
     * 按下点的X坐标
     */
    private int downX;
    /**
     * 按下点的Y坐标
     */
    private int downY;
    /**
     * 临时存储X坐标
     */
    private int tempX;
    /**
     * 滑动类
     */
    private Scroller mScroller;
    private int iTouchDownViewX;
    /**
     * SildingFinishLayout的宽度
     */
    private int viewWidth;
    private boolean LeftSilder = false;

    private boolean isSilding;
    private long lMoveTime = 0;
    private long lDownTime = 0;

    private OnSildingFinishListener onSildingFinishListener;
    private boolean isFinish;
    private ObjectAnimator objectAnimatorX = null;


    public SilderRelativeLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SilderRelativeLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);

        mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        mScroller = new Scroller(context);
    }


    /**
     * 事件拦截操作
     */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {

        switch (ev.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downX = tempX = (int) ev.getRawX();
                downY = (int) ev.getRawY();
                lDownTime = System.currentTimeMillis();
                if(getChildAt(0) != null) {
                    LeftSilder = downX < getChildAt(0).getX();
                    iTouchDownViewX = (int) getChildAt(0).getX();
                }
                break;
            case MotionEvent.ACTION_MOVE:
                int moveX = (int) ev.getRawX();
                //满足此条件屏蔽SildingFinishLayout里面子类的touch事件
                if (Math.abs(moveX - downX) > mTouchSlop
                        && Math.abs((int) ev.getRawY() - downY) < mTouchSlop) {
                    return false;
                }
                break;
        }

        return super.onInterceptTouchEvent(ev);
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                int moveX = (int) event.getRawX();
                int deltaX = tempX - moveX;
                tempX = moveX;
                if (Math.abs(moveX - downX) > mTouchSlop
                        && Math.abs((int) event.getRawY() - downY) < mTouchSlop) {
                    isSilding = true;
                }
                LeftSilder = deltaX > 0;
                if(getChildAt(0) != null) {
                    int X = (int)getChildAt(0).getX() + deltaX * -1;
                    if(X < 0)
                        X = 0;
                    if(X > AndroidUtilities.getRealScreenSize().x)
                        X = AndroidUtilities.getRealScreenSize().x;
                    getChildAt(0).setX(X);
                }
                break;
            case MotionEvent.ACTION_UP:
                int upX = (int) event.getRawX();
                isSilding = false;
                lMoveTime = System.currentTimeMillis() - lDownTime;
                if (upX - downX >= AndroidUtilities.getRealScreenSize().x / 3) {
                    isFinish = true;
                    if(getChildAt(0) != null) {
                        viewTranslateAnimation(getChildAt(0), AndroidUtilities.getRealScreenSize().x);
                    }
                    if (onSildingFinishListener != null) {
                        onSildingFinishListener.onSildingFinish();
                    }
                } else if (downX - upX >= AndroidUtilities.getRealScreenSize().x / 3){
                    KLog.d("66666666 = 1/3");
                    if(getChildAt(0) != null) {
                        viewTranslateAnimation(getChildAt(0), 0);
                    }
                    if (onSildingFinishListener != null) {
                        onSildingFinishListener.onLeftScroll();
                    }
                    isFinish = true;
                } else if (lMoveTime < 100 && Math.abs(upX - downX) > 150){
                    KLog.d("66666666 = short time");
                    if(getChildAt(0) != null) {
                        if(LeftSilder) {
                            viewTranslateAnimation(getChildAt(0), 0);
                        }else{
                            viewTranslateAnimation(getChildAt(0), AndroidUtilities.getRealScreenSize().x);
                        }
                    }
                    isFinish = true;
                }
                else {
                    if(getChildAt(0) != null) {
                        if(iTouchDownViewX < AndroidUtilities.getRealScreenSize().x / 2){
                            viewTranslateAnimation(getChildAt(0), 0);
                        }else{
                            viewTranslateAnimation(getChildAt(0), AndroidUtilities.getRealScreenSize().x);
                        }
                    }
                    isFinish = false;
                }
                break;
        }
        return true;
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (changed) {
            // 获取SildingFinishLayout所在布局的父布局
            mParentView = (ViewGroup) this.getParent();
            viewWidth = this.getWidth();
        }
    }

    /**
     * 设置OnSildingFinishListener, 在onSildingFinish()方法中finish Activity
     *
     * @param onSildingFinishListener
     */
    public void setOnSildingFinishListener(
            OnSildingFinishListener onSildingFinishListener) {
        this.onSildingFinishListener = onSildingFinishListener;
    }

    /**
     * 滚动到起始位置
     */
    private void scrollOrigin() {
        int delta = mParentView.getScrollX();
        mScroller.startScroll(mParentView.getScrollX(), 0, -delta, 0,
                Math.abs(delta));
        postInvalidate();
    }


    @Override
    public void computeScroll() {
        // 调用startScroll的时候scroller.computeScrollOffset()返回true，
        if (mScroller.computeScrollOffset()) {
            mParentView.scrollTo(mScroller.getCurrX(), mScroller.getCurrY());
            postInvalidate();
            if (mScroller.isFinished() && isFinish) {

                if (onSildingFinishListener != null) {
                    onSildingFinishListener.onSildingFinish();
                }else{
                    //没有设置OnSildingFinishListener，让其滚动到其实位置
                    //scrollOrigin();
                    isFinish = false;
                }
            }
        }
    }

    private void viewTranslateAnimation(View view, float endX){
        float [] x= {endX};
        if(objectAnimatorX == null){
            objectAnimatorX = ObjectAnimator.ofFloat(view, "translationX", x);
            objectAnimatorX.setDuration(300);
        }
        objectAnimatorX.setFloatValues(x);
        objectAnimatorX.start();
    }

    public interface OnSildingFinishListener {
        public void onSildingFinish();
        public void onLeftScroll();
        public void onMove(int x, int y);
    }
}
