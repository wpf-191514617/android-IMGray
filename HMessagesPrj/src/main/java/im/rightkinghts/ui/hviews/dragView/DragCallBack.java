package im.rightkinghts.ui.hviews.dragView;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.customview.widget.ViewDragHelper;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;

/**
 * Copyright (C), 2020
 *
 * @author
 * @last-modifier:
 * @version: 1.0
 * @create-date: 2020/7/25 11:39
 * @last-modify-date: 2020/7/25 11:39
 * @description:
 */
public class DragCallBack extends ViewDragHelper.Callback {

    public static final int SIDE_NONE = 0;
    public static final int SIDE_LEFT = 1;
    public static final int SIDE_TOP = 2;
    public static final int SIDE_RIGHT = 3;
    public static final int SIDE_BOTTOM = 4;

    @IntDef(value = {
            SIDE_NONE,
            SIDE_LEFT,
            SIDE_TOP,
            SIDE_RIGHT,
            SIDE_BOTTOM})
    @Retention(RetentionPolicy.SOURCE)
    @interface ColseToSide {
    }


    protected ViewDragHelper mHelper;
    protected View mParent, mCapturedView;
    //是否允许拖出parent的边界
    protected boolean mAllowDragOutParentBorder = false;
    //是否允许释放view后，view自动回到边界
    protected boolean mAutoBackBorderAfterRelease = true;
    //是否正在拖拽中，释放后回到边界的过程中的值为false
    protected boolean mIsDraging;
    //是否允许置顶的时候靠近顶部状态栏
    protected boolean mAllowTopToStatusBar;
    //是否允许靠底边或者顶边
    protected boolean mAllowSideToTopOrBottom;

    protected List<Rect> mNotchRects;

    protected boolean mCapturedViewPositionHasChanged;

    protected int mCapturedViewLastLeft, mCapturedViewLastTop, mCapturedViewLastRight, mCapturedViewLastBottom;

    protected int mCloseToSideWhenViewRealeased = SIDE_NONE;


    public DragCallBack(View parent, View capturedView) {
        this.mParent = parent;
        this.mCapturedView = capturedView;
    }

    @Override
    public boolean tryCaptureView(@NonNull View child, int pointerId) {
        mCloseToSideWhenViewRealeased = SIDE_NONE;
        boolean result = mCapturedView == child;
        if (result) {
            mIsDraging = result;
        }
        return result;
    }

    @Override
    public int clampViewPositionHorizontal(@NonNull View child, int left, int dx) {
        if (mParent != null && !mAllowDragOutParentBorder) {
            if (child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                int leftBorder = mParent.getPaddingLeft() + lp.leftMargin;
                int rightBorder = mParent.getMeasuredWidth() - mParent.getPaddingRight() - child.getMeasuredWidth() - lp.rightMargin;
                return Math.min(Math.max(leftBorder, left), rightBorder);
            }
        }
        return left;
    }

    @Override
    public int clampViewPositionVertical(@NonNull View child, int top, int dy) {
        if (mParent != null && !mAllowDragOutParentBorder) {
            if (child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                int topBorder = mParent.getPaddingTop() + lp.topMargin;
                int bottomBorder = mParent.getMeasuredHeight() - mParent.getPaddingBottom() - child.getMeasuredHeight() - lp.bottomMargin;
                return Math.min(Math.max(topBorder, top), bottomBorder);
            }
        }
        return top;
    }

    /**
     * 返回横向能拖动的长度，默认返回0，如果被拖动的View设置了点击事件，返回0会不响应点击事件
     */
    @Override
    public int getViewHorizontalDragRange(@NonNull View child) {
        if (mParent != null) {
            return mParent.getMeasuredWidth() - child.getMeasuredWidth();
        }
        return 0;
    }

    /**
     * 返回纵向能拖动的长度，默认返回0，如果被拖动的View设置了点击事件，返回0会不响应点击事件
     */
    @Override
    public int getViewVerticalDragRange(@NonNull View child) {
        if (mParent != null) {
            return mParent.getMeasuredHeight() - child.getMeasuredHeight();
        }
        return 0;
    }

    @Override
    public void onViewPositionChanged(@NonNull View changedView, int left, int top, int dx, int dy) {
        super.onViewPositionChanged(changedView, left, top, dx, dy);
        mCapturedViewPositionHasChanged = true;
        mCapturedViewLastLeft = left;
        mCapturedViewLastTop = top;
        mCapturedViewLastRight = changedView.getRight();
        mCapturedViewLastBottom = changedView.getBottom();
        changedView.layout(mCapturedViewLastLeft, mCapturedViewLastTop, mCapturedViewLastRight, mCapturedViewLastBottom);
        log("onViewPositionChanged", "child  = " + changedView + " , left = " + left + " , top = " + top + " , right = " + mCapturedViewLastRight + " , bottom = " + mCapturedViewLastBottom);
    }

    @Override
    public void onViewReleased(@NonNull View releasedChild, float xvel, float yvel) {
        mIsDraging = false;
        super.onViewReleased(releasedChild, xvel, yvel);
        if (mAutoBackBorderAfterRelease && releasedChild == mCapturedView && mParent != null) {
            int dXY = Math.min(releasedChild.getLeft(), mParent.getRight() - releasedChild.getRight());
            int dTB = Math.min(releasedChild.getTop(), mParent.getBottom() - releasedChild.getBottom());
            boolean toTB = dTB <= dXY && mAllowSideToTopOrBottom;
            int left, top;
            if (toTB) {
                left = releasedChild.getLeft();
                if (releasedChild.getTop() <= mParent.getBottom() - releasedChild.getBottom()) {
                    if (mAllowTopToStatusBar) {
                        top = 0;
                    } else {
                        top = AndroidUtilities.statusBarHeight;
                    }
                    mCloseToSideWhenViewRealeased = SIDE_TOP;
                } else {
                    top = mParent.getBottom() - releasedChild.getMeasuredHeight();
                    mCloseToSideWhenViewRealeased = SIDE_BOTTOM;
                }
            } else {
                top = releasedChild.getTop();
                if (releasedChild.getLeft() <= mParent.getRight() - releasedChild.getRight()) {
                    left = 0;
                    mCloseToSideWhenViewRealeased = SIDE_LEFT;
                } else {
                    left = mParent.getRight() - releasedChild.getMeasuredWidth();
                    mCloseToSideWhenViewRealeased = SIDE_BOTTOM;
                }
            }
            if (mHelper != null) {
                if (mNotchRects != null && mNotchRects.size() > 0) {
                    calculateForNotchRects(toTB, left, top);
                } else if (mNotchRects == null) {
                    mNotchRects = getNotchRectList();
                }
                mHelper.settleCapturedViewAt(left, top);
                mParent.invalidate();
                log("onViewReleased ", "releasedChild  = " + releasedChild + " , left = " + releasedChild.getLeft() + " , top = " + releasedChild.getTop() + " , right = " + releasedChild.getRight() + " , bottom = " + releasedChild.getBottom());
            }
        }
    }

    @Override
    public void onEdgeDragStarted(int edgeFlags, int pointerId) {
        super.onEdgeDragStarted(edgeFlags, pointerId);
    }

    @NonNull
    public List<Rect> getNotchRectList() {
        return new ArrayList<>();
    }

    public void calculateForNotchRects(boolean toTB, int left, int top) {
        if (mNotchRects.size() > 0) {
            for (Rect rect : mNotchRects) {
                if ((left >= rect.left && left <= rect.right && top >= rect.top && top <= rect.bottom)) {
                    left = rect.left;
                    top = rect.top;
                }
            }
        }
    }

    public DragCallBack setHelper(ViewDragHelper mHelper) {
        this.mHelper = mHelper;
        return this;
    }

    public DragCallBack setAllowSideToTopOrBottom(boolean allowSideToTopOrBottom) {
        this.mAllowSideToTopOrBottom = allowSideToTopOrBottom;
        return this;
    }

    public DragCallBack setAllowDragOutParentBorder(boolean allowDragOutParentBorder) {
        mAllowDragOutParentBorder = allowDragOutParentBorder;
        return this;
    }

    public DragCallBack setAutoBackBorderAfterRelease(boolean autoBackBorderAfterRelease) {
        this.mAutoBackBorderAfterRelease = autoBackBorderAfterRelease;
        return this;
    }

    public DragCallBack setAllowTopToStatusBar(boolean mAllowTopToStatusBar) {
        this.mAllowTopToStatusBar = mAllowTopToStatusBar;
        return this;
    }

    public boolean isAllowDragOutParentBorder() {
        return mAllowDragOutParentBorder;
    }

    public boolean isAutoBackBorderAfterRelease() {
        return mAutoBackBorderAfterRelease;
    }

    public boolean isCapturedViewPositionHasChanged() {
        return mCapturedViewPositionHasChanged;
    }

    public boolean isDraging() {
        return mIsDraging;
    }

    public View getCapturedView() {
        return mCapturedView;
    }

    public int getCapturedViewLastLeft() {
        return mCapturedViewLastLeft;
    }

    public int getCapturedViewLastTop() {
        return mCapturedViewLastTop;
    }

    public int getCapturedViewLastRight() {
        return mCapturedViewLastRight;
    }

    public int getCapturedViewLastBottom() {
        return mCapturedViewLastBottom;
    }

    @ColseToSide
    public int getCloseToSideWhenViewRealeased() {
        return mCloseToSideWhenViewRealeased;
    }

    public void log(String desc, String msg) {
        if (BuildVars.DEBUG_VERSION) {
            Log.i("DragHelperFrame", "DragCallBack ===> " + desc + msg);
        }
    }
}
