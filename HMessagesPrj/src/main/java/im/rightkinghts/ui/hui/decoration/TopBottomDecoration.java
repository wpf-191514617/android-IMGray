package im.rightkinghts.ui.hui.decoration;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/14 10:36
 * @description: 顶部待搜索框的偏移
 * 偏移高度搜索框高度：55dp
 */
public class TopBottomDecoration extends BaseItemDecoration<TopBottomDecoration> {

    private Drawable mDrawable;
    //顶部偏移
    private int mTopOffset;
    //底部偏移
    private int mBottomOffset;
    //是否传入的dp值参数
    private boolean mIsDpValue;
    //是否在第一个item使用顶部圆角
    private boolean mRoundCornerTop;
    //是否在最后一个item使用底部圆角
    private boolean mRoundCornerBottom;
    //圆角，优先级低于mCornerRadiusArr
    private float mCornerRadius;
    //特定的圆角
    private float[] mCornerRadiusArr;
    //第一个item的position，默认0
    private int mFirstRowPosition;
    //最后一个itme的position，特定情况需要
    private int mLastRowPosition;
    //decoration的背景色
    private int mColor;
    //RecyclerView中item的背景色
    private int mItemBgColor;

    public TopBottomDecoration() {
        this(10, 10);
    }

    public TopBottomDecoration(int topOffset, int bottomOffset) {
        this(topOffset, bottomOffset, true);
    }

    public TopBottomDecoration(int topOffset, int bottomOffset, boolean isDpValue) {
        super();
        this.mTopOffset = topOffset;
        this.mBottomOffset = bottomOffset;
        this.mIsDpValue = isDpValue;
    }

    public TopBottomDecoration(int topOffset, int bottomOffset, float conerRadius, boolean isDpValue, @ColorInt int color, @ColorInt int itemBgColor) {
        super();
        this.mTopOffset = topOffset;
        this.mBottomOffset = bottomOffset;
        this.mIsDpValue = isDpValue;
        mRoundCornerTop = true;
        mRoundCornerBottom = true;
        mCornerRadius = mIsDpValue ? AndroidUtilities.dp(conerRadius) : conerRadius;
        setOffsetColor(color);
        setItemBgColor(itemBgColor);
    }


    public static TopBottomDecoration getDefaultTopBottomCornerBg(int topOffset, int bottomOffset, float conerRadius) {
        return new TopBottomDecoration(topOffset, bottomOffset, conerRadius, true, Theme.getColor(Theme.key_windowBackgroundGray), Theme.getColor(Theme.key_windowBackgroundWhite));
    }


    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);
        int position = parent.getChildAdapterPosition(view);
        final boolean isHorizontal = isHorizontal(parent);
        if (mTopOffset != 0 && position == 0) {
            if (isHorizontal) {
                outRect.left = mIsDpValue ? AndroidUtilities.dp(mTopOffset) : mTopOffset;
            } else {
                outRect.top = mIsDpValue ? AndroidUtilities.dp(mTopOffset) : mTopOffset;
            }
        }
        if (mBottomOffset != 0 && parent.getAdapter() != null && position == parent.getAdapter().getItemCount() - 1) {
            if (isHorizontal) {
                outRect.right = mIsDpValue ? AndroidUtilities.dp(mBottomOffset) : mBottomOffset;
            } else {
                outRect.bottom = mIsDpValue ? AndroidUtilities.dp(mBottomOffset) : mBottomOffset;
            }
        }
    }

    @Override
    public void onDraw(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.onDraw(c, parent, state);
    }

    @Override
    public void onDrawOver(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.onDrawOver(c, parent, state);
        RecyclerView.Adapter adapter = parent.getAdapter();
        if (mDrawable != null && adapter != null) {
            int left = parent.getPaddingLeft();
            int right = parent.getWidth() - parent.getPaddingRight();
            int childCount = parent.getChildCount();
            int itemCount = adapter.getItemCount();
            final boolean isHorizontal = isHorizontal(parent);
            for (int i = 0; i < childCount; i++) {
                View child = parent.getChildAt(i);
                if (child != null) {
                    int childPosition = parent.getChildAdapterPosition(child);
                    if (adapter != null && mExcludeViewTypeList.contains(adapter.getItemViewType(childPosition))) {
                        continue;
                    }
                    RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) child.getLayoutParams();
                    int top = 0, bottom = 0;
                    if (mRoundCornerTop && childPosition == mFirstRowPosition) {
//                        bottom = child.getTop() + params.topMargin;
//                        top = bottom - (mIsDpValue ? AndroidUtilities.dp(mTopOffset) : mTopOffset);
                        if (mCornerRadiusArr != null && mCornerRadiusArr.length == 4) {
                            child.setBackground(Theme.createRoundRectDrawable(mCornerRadiusArr[0], mCornerRadiusArr[1], mCornerRadiusArr[2], mCornerRadiusArr[3], mItemBgColor));
                        } else if (mCornerRadius != 0) {
                            if (itemCount == 1) {
                                child.setBackground(Theme.createRoundRectDrawable(mCornerRadius, mCornerRadius, mCornerRadius, mCornerRadius, mItemBgColor));
                            } else {
                                if (isHorizontal) {
                                    child.setBackground(Theme.createRoundRectDrawable(mCornerRadius, 0, mCornerRadius, 0, mItemBgColor));
                                } else {
                                    child.setBackground(Theme.createRoundRectDrawable(mCornerRadius, mCornerRadius, 0, 0, mItemBgColor));
                                }
                            }
                        }
                    } else if (mRoundCornerBottom && ((mLastRowPosition > 0 && childPosition == mLastRowPosition) || (mLastRowPosition <= 0 && childPosition == itemCount - 1))) {
//                        top = child.getBottom() + params.bottomMargin;
//                        bottom = top + (mIsDpValue ? AndroidUtilities.dp(mBottomOffset) : mBottomOffset);
                        if (mCornerRadiusArr != null && mCornerRadiusArr.length == 4) {
                            child.setBackground(Theme.createRoundRectDrawable(mCornerRadiusArr[0], mCornerRadiusArr[1], mCornerRadiusArr[2], mCornerRadiusArr[3], mItemBgColor));
                        } else if (mCornerRadius != 0) {
                            if (isHorizontal) {
                                child.setBackground(Theme.createRoundRectDrawable(0, mCornerRadius, 0, mCornerRadius, mItemBgColor));
                            } else {
                                child.setBackground(Theme.createRoundRectDrawable(0, 0, mCornerRadius, mCornerRadius, mItemBgColor));
                            }
                        }
                    } else if (mItemBgColor != 0) {
                        child.setBackgroundColor(mItemBgColor);
                    }
                }
            }
        }
    }

    public TopBottomDecoration setOffsetColor(int offsetColor) {
        if (mColor != offsetColor) {
            this.mColor = offsetColor;
            mDrawable = new ColorDrawable(mColor);
        }
        return this;
    }

    public TopBottomDecoration setItemBgColor(int itemBgColor) {
        mItemBgColor = itemBgColor;
        return this;
    }

    public TopBottomDecoration setDrawable(Drawable drawable) {
        this.mDrawable = drawable;
        return this;
    }

    public TopBottomDecoration setTopOffset(int topOffset) {
        this.mTopOffset = topOffset;
        return this;
    }

    public TopBottomDecoration setBottomOffset(int bottomOffset) {
        this.mBottomOffset = bottomOffset;
        return this;
    }

    public TopBottomDecoration setIsDpValue(boolean isDpValue) {
        this.mIsDpValue = isDpValue;
        return this;
    }

    public TopBottomDecoration setRoundCornerTop(boolean roundCornerTop) {
        this.mRoundCornerTop = roundCornerTop;
        return this;
    }

    public TopBottomDecoration setRoundCornerBottom(boolean roundCornerBottom) {
        this.mRoundCornerBottom = roundCornerBottom;
        return this;
    }

    public TopBottomDecoration setCornerRadius(float cornerRadius) {
        this.mCornerRadius = cornerRadius;
        return this;
    }

    public TopBottomDecoration setCornerRadiusArr(float[] cornerRadiusArr) {
        this.mCornerRadiusArr = cornerRadiusArr;
        return this;
    }

    public TopBottomDecoration setFirstRowPosition(int firstRowPosition) {
        this.mFirstRowPosition = firstRowPosition;
        return this;
    }

    public TopBottomDecoration setLastRowPosition(int lastRowPosition) {
        this.mLastRowPosition = lastRowPosition;
        return this;
    }
}
