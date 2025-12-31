package im.rightkinghts.ui.hviews.dragView;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.customview.widget.ViewDragHelper;

import im.rightkinghts.messenger.BuildVars;

/**
 * Copyright (C), 2020
 *
 * @author
 * @last-modifier:
 * @version: 1.0
 * @create-date: 2020/7/25 12:01
 * @last-modify-date: 2020/7/25 12:01
 * @description: 支持普通拖拽，其用于拖拽的view一定要是它的子child
 */
public class DragHelperFrameLayout extends FrameLayout {

    protected ViewDragHelper mHelper;
    protected DragCallBack mDragCallBack;
    protected boolean mDragEnable = true;


    public DragHelperFrameLayout(@NonNull Context context) {
        this(context, null);
    }

    public DragHelperFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DragHelperFrameLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (mDragEnable) {
            boolean isInView = isTouchCaptureView(event);
            boolean result = mHelper != null && mHelper.shouldInterceptTouchEvent(event) && isInView;
            return result ? result : super.onInterceptTouchEvent(event);
        }
        return super.onInterceptTouchEvent(event);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        return super.dispatchTouchEvent(ev);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mDragEnable) {
            boolean tag = isTouchCaptureView(event);
            if (mHelper != null) {
                mHelper.processTouchEvent(event);
            }
            return tag || super.onTouchEvent(event);
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (mDragCallBack != null && mDragCallBack.isCapturedViewPositionHasChanged()) {
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child == mDragCallBack.getCapturedView()) {
                    log("onLayout", " before child  = " + child + " , left = " + child.getLeft() + " , top = " + child.getTop() + " , right = " + child.getRight() + " , bottom = " + child.getBottom());
                    final int mw = child.getMeasuredWidth();
                    final int mh = child.getMeasuredHeight();
                    int nl = mDragCallBack.getCapturedViewLastLeft();
                    int nt = mDragCallBack.getCapturedViewLastTop();
                    int nr = mDragCallBack.getCapturedViewLastRight();
                    int nb = mDragCallBack.getCapturedViewLastBottom();
                    //超出屏幕了
                    if (nl < 0) {
                        nl = 0;
                        nr = mw;
                    } else if (nl + mw > getMeasuredWidth()) {
                        nl = getMeasuredWidth() - mw;
                        nr = nl + mw;
                    }
                    if (nr - nl < mw) {
                        nr = nl + mw;
                    }
                    if (nt < 0) {
                        nt = 0;
                        nb = mh;
                    } else if (nt + mh > getMeasuredHeight()) {
                        nt = getMeasuredHeight() - mh;
                        nb = nt + mh;
                    }
                    if (nb - nt < mh) {
                        nb = nt + mh;
                    }
                    child.layout(nl, nt, nr, nb);
                    log("onLayout", " after child  = " + child + " , left = " + child.getLeft() + " , top = " + child.getTop() + " , right = " + child.getRight() + " , bottom = " + child.getBottom());
                }
            }
        }
    }

    @Override
    public void computeScroll() {
        if (mHelper != null && mHelper.continueSettling(true)) {
            invalidate();
        }
    }

    public boolean isTouchCaptureView(MotionEvent event) {
        boolean tag = false;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP:
                float x = event.getX();
                float y = event.getY();
                if (mDragCallBack != null && mDragCallBack.getCapturedView() != null) {
                    View captureView = mDragCallBack.getCapturedView();
                    if (x >= captureView.getLeft() && x <= captureView.getRight() && y >= captureView.getTop() && y <= captureView.getBottom()) {
                        tag = true;
                    }
                }
                break;
        }
        return tag;
    }

    public void setDragEnable(boolean dragEnable) {
        this.mDragEnable = dragEnable;
    }

    public void setViewDragCallBack(DragCallBack callBack) {
        setViewDragCallBack(1f, callBack);
    }

    public void setViewDragCallBack(float sensitivity, DragCallBack callBack) {
        this.mDragCallBack = callBack;
        if (mDragCallBack == null) {
            return;
        }
        mHelper = ViewDragHelper.create(this, sensitivity, mDragCallBack);
        mDragCallBack.setHelper(mHelper);
    }

    public DragCallBack getViewDragCallBack() {
        return mDragCallBack;
    }

    public ViewDragHelper getViewDragHelper() {
        return mHelper;
    }

    public void setEdgeTrackingEnabled(int edgeFlags) {
        if (mHelper != null) {
            mHelper.setEdgeTrackingEnabled(edgeFlags);
        }
    }

    public void log(String desc, String msg) {
        if (BuildVars.DEBUG_VERSION) {
            Log.i("DragHelperFrame", "DragHelperFrameLayout ===> " + desc + "  " + msg);
        }
    }
}
