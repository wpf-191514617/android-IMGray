package im.rightkinghts.ui.hui.decoration;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/14 10:36
 * @description: 顶部待搜索框的偏移
 * 偏移高度搜索框高度：55dp
 * 添加有参数构造，朋友圈关注，搜索框高度不是55dp;
 */
public class TopDecorationWithSearch extends RecyclerView.ItemDecoration {

    private int top;
    private boolean isGridLayoutManager =false;
    public TopDecorationWithSearch(){

        top = AndroidUtilities.dp(55);
    }
    public TopDecorationWithSearch(int top,boolean isGridLayoutManager){
        this.top = AndroidUtilities.dp(top);
        this.isGridLayoutManager =isGridLayoutManager;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);
        int position = parent.getChildAdapterPosition(view);

        if (position == 0) {
            outRect.top = top;
        }
        if (isGridLayoutManager && position ==1){
            outRect.top = top;
        }
    }
}
