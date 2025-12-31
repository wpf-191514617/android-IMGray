package im.rightkinghts.ui.hui.friendscircle_v1.decoration;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;

/**
 * RecyclerView LinearLayoutManager通用分割线
 */
public class SpacesItemDecoration extends RecyclerView.ItemDecoration {
    private final ColorDrawable mDividerColorDrawable;
    private int space;
    private boolean isShowTop, isShowBottom;

    public SpacesItemDecoration(int space) {
        this.mDividerColorDrawable = new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray));
        this.space = space;
    }

    public SpacesItemDecoration(int space, @ColorInt int spaceColor) {
        this.mDividerColorDrawable = new ColorDrawable(spaceColor);
        this.space = space;
    }

    /**
     * 是否显示第一条item的top
     *
     * @param isShowTop
     */
    public SpacesItemDecoration isShowTop(boolean isShowTop) {
        this.isShowTop = isShowTop;
        return this;
    }

    public SpacesItemDecoration setShowBottom(boolean showBottom) {
        isShowBottom = showBottom;
        return this;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        if (parent.getAdapter() != null) {
            final boolean isHorizontal;
            final RecyclerView.LayoutManager manager = parent.getLayoutManager();
            if (manager instanceof LinearLayoutManager) {
                isHorizontal = ((LinearLayoutManager) manager).getOrientation() == RecyclerView.HORIZONTAL;
            } else if (manager instanceof StaggeredGridLayoutManager) {
                isHorizontal = ((StaggeredGridLayoutManager) manager).getOrientation() == StaggeredGridLayoutManager.HORIZONTAL;
            } else {
                isHorizontal = false;
            }
            final int position = parent.getChildAdapterPosition(view);
            if (position == 0 && isShowTop) {
                if (isHorizontal) {
                    outRect.right = space;
                } else {
                    outRect.top = space;
                    outRect.bottom = space;
                }
            } else if (isShowBottom) {
                if (parent.getAdapter() instanceof PageSelectionAdapter) {
                    if (((PageSelectionAdapter) parent.getAdapter()).isShowLoadMoreViewEnable() &&
                            position == ((PageSelectionAdapter) parent.getAdapter()).getDataCount() - 1) {
                        if (isHorizontal) {
                            outRect.bottom = space;
                        } else {
                            outRect.right = space;
                        }
                    }
                } else if (parent.getAdapter().getItemCount() - 1 == position) {
                    if (isHorizontal) {
                        outRect.right = 0;
                    } else {
                        outRect.bottom = 0;
                    }
                }
            } else {
                if (isHorizontal) {
                    outRect.right = space;
                } else {
                    outRect.bottom = space;
                }
            }
        } else {
            super.getItemOffsets(outRect, view, parent, state);
        }
    }

    @Override
    public void onDraw(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        if (parent.getLayoutManager() != null && this.mDividerColorDrawable != null) {
            drawVertical(c, parent);
        }
    }

    private final Rect mBounds = new Rect();

    private void drawVertical(Canvas canvas, RecyclerView parent) {
        canvas.save();
        int left;
        int right;
        if (parent.getClipToPadding()) {
            left = parent.getPaddingLeft();
            right = parent.getWidth() - parent.getPaddingRight();
            canvas.clipRect(left, parent.getPaddingTop(), right, parent.getHeight() - parent.getPaddingBottom());
        } else {
            left = 0;
            right = parent.getWidth();
        }

        int childCount = parent.getChildCount();

        for (int i = 0; i < childCount; ++i) {
            View child = parent.getChildAt(i);
            parent.getDecoratedBoundsWithMargins(child, this.mBounds);
            int bottom = this.mBounds.bottom + Math.round(child.getTranslationY());
//            int top = bottom - this.space;
            int top = this.mBounds.top;
            this.mDividerColorDrawable.setBounds(left, top, right, bottom);
            this.mDividerColorDrawable.draw(canvas);
        }
        canvas.restore();
    }
}
