package im.rightkinghts.ui.utils;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewTreeObserver;

import im.rightkinghts.messenger.AndroidUtilities;

/**
 * Copyright (C), 2020
 *
 * @author
 * @last-modifier:
 * @version: 1.0
 * @create-date: 2020/4/23 17:23
 * @last-modify-date: 2020/4/23 17:23
 * @description:
 */
public class KeyboardChangeListener implements ViewTreeObserver.OnGlobalLayoutListener {

    private View mContentView;
    //整个view的原始高度
    private int mOriginHeight;
    //上一次的整个view的高度
    private int mPreHeight;
    //软键盘的高度
    private int mKeyBoardHeight;
    //上一次软键盘的高度
    private int mLastKeyBoardHeight;
    //监听回调
    private KeyBoardListener mKeyBoardListener;
    private Rect mRect;
    //是否已经销毁
    private boolean mIsDestroy;

    public interface KeyBoardListener {
        /**
         * call back
         *
         * @param isShow         true is show else hidden
         * @param keyboardHeight keyboard height
         */
        void onKeyboardChange(boolean isShow, int keyboardHeight);
    }

    public void setKeyBoardListener(KeyBoardListener keyBoardListen) {
        this.mKeyBoardListener = keyBoardListen;
    }

    public KeyboardChangeListener(Activity contextObj) {
        if (contextObj == null) {
            return;
        }
        init(findContentView(contextObj));
    }

    public KeyboardChangeListener(View view) {
        init(view);
    }

    private void init(View view) {
        if (view == null) {
            return;
        }
        mContentView = view;
        if (mContentView != null) {
            mRect = new Rect();
            addContentTreeObserver();
        }
    }

    private View findContentView(Activity contextObj) {
        return contextObj.findViewById(android.R.id.content);
    }

    private void addContentTreeObserver() {
        mContentView.getViewTreeObserver().addOnGlobalLayoutListener(this);
    }

    public void destroy() {
        mIsDestroy = true;
        if (mContentView != null && mContentView.getViewTreeObserver() != null) {
            mContentView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            mContentView = null;
        }
        mRect = null;
        mKeyBoardListener = null;
        mOriginHeight = 0;
        mPreHeight = 0;
        mKeyBoardHeight = 0;
        mLastKeyBoardHeight = 0;
    }

    @Override
    public void onGlobalLayout() {
        if (mIsDestroy) return;
        int currHeight = mContentView.getHeight();
        if (currHeight == 0) {
            return;
        }
        boolean hasChange = false;
        int keyBoardHeight = 0;
        if (mPreHeight == 0) {
            mPreHeight = currHeight;
            mOriginHeight = currHeight;
        } else {
            keyBoardHeight = getKeyboardHeight();
            //上一次的高度 != 此时的高度  说明键盘状态已经改变
            if (mPreHeight != currHeight) {
                hasChange = true;
                mPreHeight = currHeight;
                //如果软键盘的高度 == 0 则重新计算软键盘的高度
                if (keyBoardHeight == 0) {
                    keyBoardHeight = mOriginHeight - currHeight;
                }
            }
            //上一次的高度 == 此时的高度  进一步去获取软键盘的高度
            else {
                //如果软键盘高度 > 0 说明键盘已经弹出，状态改变
                hasChange = keyBoardHeight != mLastKeyBoardHeight;
            }
            mLastKeyBoardHeight = keyBoardHeight;
        }
        //如果键盘的状态已经发生改变
        if (hasChange) {
            boolean isShow;
            //如果view的原始高度 == 上一次的高度
            if (mOriginHeight == mPreHeight) {
                if (keyBoardHeight > 0) {
                    isShow = true;
                } else {
                    isShow = false;
                }
            }
            //如果view的原始高度 != 上一次的高度
            else {
                //如果软键盘的高度 == 0 则重新计算软键盘的高度
                if (keyBoardHeight == 0) {
                    keyBoardHeight = mOriginHeight - currHeight;
                }
                isShow = keyBoardHeight > 0;
            }
            if (mKeyBoardHeight == 0) {
                mKeyBoardHeight = keyBoardHeight;
            }
            if (mKeyBoardListener != null) {
                mKeyBoardListener.onKeyboardChange(isShow, mKeyBoardHeight);
            }
        }
    }

    public int getKeyboardHeight() {
        mContentView.getWindowVisibleDisplayFrame(mRect);
        if (mRect.bottom == 0 && mRect.top == 0) {
            return 0;
        }
        int usableViewHeight = mContentView.getHeight() - (mRect.top != 0 ? AndroidUtilities.statusBarHeight : 0) - AndroidUtilities.getViewInset(mContentView);
        return Math.max(0, usableViewHeight - (mRect.bottom - mRect.top));
    }

}
