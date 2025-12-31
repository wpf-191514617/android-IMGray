package im.rightkinghts.ui.hui.decoration;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Copyright (C), 2020,
 *
 * @author: supre
 * @last-modifier: supre
 * @version: 1.0
 * @create-date: 2020/4/20 14:42
 * @last-modify-date: 2020/4/20 14:42
 * @description:
 */
public class BaseItemDecoration<I extends BaseItemDecoration> extends RecyclerView.ItemDecoration {

    protected List<Integer> mExcludeViewTypeList = new ArrayList<>();

    public BaseItemDecoration() {
    }

    public int getSpanCount(RecyclerView parent) {
        RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
        if (layoutManager instanceof GridLayoutManager) {
            return ((GridLayoutManager) layoutManager).getSpanCount();
        } else if (layoutManager instanceof StaggeredGridLayoutManager) {
            return ((StaggeredGridLayoutManager) layoutManager).getSpanCount();
        }
        return 1;
    }

    /**
     * 是否是第一行
     *
     * @param position    position
     * @param columnCount 列数
     */
    public boolean isFirstRow(int position, int columnCount) {
        return position < columnCount;
    }

    /**
     * 是否是最后一行
     *
     * @param position    position
     * @param columnCount 列数
     * @param childCount  itemCount
     */
    public boolean isLastRow(int position, int columnCount, int childCount) {
        if (columnCount == 1)
            return position + 1 == childCount;
        else {
            int lastRawItemCount = childCount % columnCount;
            int rawCount = (childCount - lastRawItemCount) / columnCount + (lastRawItemCount > 0 ? 1 : 0);

            int rawPositionJudge = (position + 1) % columnCount;
            if (rawPositionJudge == 0) {
                int rawPosition = (position + 1) / columnCount;
                return rawCount == rawPosition;
            } else {
                int rawPosition = (position + 1 - rawPositionJudge) / columnCount + 1;
                return rawCount == rawPosition;
            }
        }
    }

    /**
     * 是否是第一列
     *
     * @param position    position
     * @param columnCount 列数
     */
    public boolean isFirstColumn(int position, int columnCount) {
        if (columnCount == 1)
            return true;
        return position % columnCount == 0;
    }

    /**
     * 是否是最后一列
     *
     * @param position    position
     * @param columnCount 列数
     */
    public boolean isLastColumn(int position, int columnCount) {
        if (columnCount == 1)
            return true;
        return (position + 1) % columnCount == 0;
    }

    /**
     * 判断方向是否是横向
     */
    public boolean isHorizontal(RecyclerView parent) {
        final boolean isHorizontal;
        final RecyclerView.LayoutManager manager = parent.getLayoutManager();
        if (manager instanceof LinearLayoutManager) {
            isHorizontal = ((LinearLayoutManager) manager).getOrientation() == RecyclerView.HORIZONTAL;
        } else if (manager instanceof StaggeredGridLayoutManager) {
            isHorizontal = ((StaggeredGridLayoutManager) manager).getOrientation() == StaggeredGridLayoutManager.HORIZONTAL;
        } else {
            isHorizontal = false;
        }
        return isHorizontal;
    }

    public I setExcludeViewTypeList(int... excludeViewType) {
        for (int i : excludeViewType) {
            mExcludeViewTypeList.add(i);
        }
        return (I) this;
    }

    public I setExcludeViewTypeList(List<Integer> excludeViewTypeList) {
        this.mExcludeViewTypeList = excludeViewTypeList;
        return (I) this;
    }

    public List<Integer> getExcludeViewTypeList() {
        return mExcludeViewTypeList;
    }
}
