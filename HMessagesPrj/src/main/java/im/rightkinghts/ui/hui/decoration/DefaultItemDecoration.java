package im.rightkinghts.ui.hui.decoration;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Copyright (C), 2019,
 * <p>
 * author: supre
 * last-modifier: supre
 * version: 1.0
 * create-date:  2019/12/7 14:36
 * last-modify-date:  2019/12/7 14:36
 * description: 列表分割线
 */
public class DefaultItemDecoration extends BaseItemDecoration<DefaultItemDecoration> {

    private Drawable mDivider;
    private int mDividerWidth;
    private int mDividerHeight;
    private boolean mDrawFirst, mDrawLast;

    public DefaultItemDecoration() {
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        int position = parent.getChildAdapterPosition(view);
        if (position < 0) return;

        if (mExcludeViewTypeList.contains(parent.getAdapter().getItemViewType(position))) {
            outRect.set(0, 0, 0, 0);
            return;
        }

        int columnCount = getSpanCount(parent);
        int childCount = parent.getAdapter().getItemCount();

        //是否是第一行
        boolean firstRow = isFirstRow(position, columnCount);
        //是否是最后一行
        boolean lastRow = isLastRow(position, columnCount, childCount);
        //是否是第一列
        boolean firstColumn = isFirstColumn(position, columnCount);
        //是否是最后一列
        boolean lastColumn = isLastColumn(position, columnCount);
        //是否是横向
        final boolean isHorizontal = isHorizontal(parent);

        if (columnCount == 1) {
            if (firstRow) {
                if (mDrawFirst) {
                    if (isHorizontal) {
                        outRect.set(mDividerWidth, 0, mDividerWidth / 2, 0);
                    } else {
                        outRect.set(0, mDividerHeight, 0, mDividerHeight / 2);
                    }
                } else {
                    if (isHorizontal) {
                        outRect.set(0, 0, mDividerWidth / 2, 0);
                    } else {
                        outRect.set(0, 0, 0, mDividerHeight / 2);
                    }
                }
            } else if (lastRow) {
                if (mDrawLast) {
                    if (isHorizontal) {
                        outRect.set(mDividerWidth / 2, 0, mDividerWidth, 0);
                    } else {
                        outRect.set(0, mDividerHeight / 2, 0, mDividerHeight);
                    }
                } else {
                    if (isHorizontal) {
                        outRect.set(mDividerWidth / 2, 0, 0, 0);
                    } else {
                        outRect.set(0, mDividerHeight / 2, 0, 0);
                    }
                }
            } else {
                if (isHorizontal) {
                    outRect.set(mDividerWidth / 2, 0, mDividerWidth / 2, 0);
                } else {
                    outRect.set(0, mDividerHeight / 2, 0, mDividerHeight / 2);
                }
            }
        } else {
            if (firstRow && firstColumn) { // right, bottom
                outRect.set(0, 0, mDividerWidth / 2, mDividerHeight / 2);
            } else if (firstRow && lastColumn) { // left, right
                outRect.set(mDividerWidth / 2, 0, 0, mDividerHeight / 2);
            } else if (firstRow) { // left, right, bottom
                outRect.set(mDividerWidth / 2, 0, mDividerWidth / 2, mDividerHeight / 2);
            } else if (lastRow && firstColumn) { // top, right
                outRect.set(0, mDividerHeight / 2, mDividerWidth / 2, 0);
            } else if (lastRow && lastColumn) { // left, top
                outRect.set(mDividerWidth / 2, mDividerHeight / 2, 0, 0);
            } else if (lastRow) { // left, top, right
                outRect.set(mDividerWidth / 2, mDividerHeight / 2, mDividerWidth / 2, 0);
            } else if (firstColumn) { // top, right, bottom
                outRect.set(0, mDividerHeight / 2, mDividerWidth / 2, mDividerHeight / 2);
            } else if (lastColumn) { // left, top, bottom
                outRect.set(mDividerWidth / 2, mDividerHeight / 2, 0, mDividerHeight / 2);
            } else { // left, bottom.
                outRect.set(mDividerWidth / 2, mDividerHeight / 2, mDividerWidth / 2, mDividerHeight / 2);
            }
        }
    }

    @Override
    public void onDraw(Canvas c, RecyclerView parent, RecyclerView.State state) {
        drawHorizontal(c, parent);
        drawVertical(c, parent);
    }

    public void drawHorizontal(Canvas c, RecyclerView parent) {
        c.save();
        int childCount = parent.getChildCount();
        for (int i = 0; i < childCount; i++) {
            final View child = parent.getChildAt(i);
            int childPosition = parent.getChildAdapterPosition(child);
            if (childPosition < 0) continue;
            if (mExcludeViewTypeList.contains(parent.getAdapter().getItemViewType(childPosition)))
                continue;
            final int left = child.getLeft();
            final int top = child.getBottom();
            final int right = child.getRight();
            final int bottom = top + mDividerHeight;
            mDivider.setBounds(left, top, right, bottom);
            mDivider.draw(c);
        }
        c.restore();
    }

    public void drawVertical(Canvas c, RecyclerView parent) {
        c.save();
        final int childCount = parent.getChildCount();
        for (int i = 0; i < childCount; i++) {
            final View child = parent.getChildAt(i);
            int childPosition = parent.getChildAdapterPosition(child);
            if (childPosition < 0) continue;
            if (mExcludeViewTypeList.contains(parent.getAdapter().getItemViewType(childPosition)))
                continue;
            final int left = child.getRight();
            final int top = child.getTop();
            final int right = left + mDividerWidth;
            final int bottom = child.getBottom();

            mDivider.setBounds(left, top, right, bottom);
            mDivider.draw(c);
        }
        c.restore();
    }

    public DefaultItemDecoration setDividerHeight(int dividerHeight) {
        this.mDividerHeight = dividerHeight;
        return this;
    }

    public DefaultItemDecoration setDividerWidth(int dividerWidth) {
        this.mDividerWidth = dividerWidth;
        return this;
    }

    public DefaultItemDecoration setDividerColor(@ColorInt int dividerColor) {
        return setDivider(new ColorDrawable(dividerColor));
    }

    public DefaultItemDecoration setDivider(Drawable divider) {
        this.mDivider = divider;
        return this;
    }

    public DefaultItemDecoration setDrawFirst(boolean drawFirst) {
        this.mDrawFirst = drawFirst;
        return this;
    }

    public DefaultItemDecoration setDrawLast(boolean drawLast) {
        this.mDrawLast = drawLast;
        return this;
    }
}
