package im.rightkinghts.ui.components.recyclerview.manager;

import android.content.Context;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/10 19:55
 * last-modify-date:  2019/12/10 19:55
 * description: 针对于RecyclerView出现 java.lang.IndexOutOfBoundsException: Inconsistency detected. Invalid view holder adapter positionViewHolder{c8525d2 position=1 id=-1, oldPos=0, pLpos:0 scrap [attachedScrap] tmpDetached no parent}
 * * 这样的错误，属于源码的错误，因此在{@link #onLayoutChildren(RecyclerView.Recycler, RecyclerView.State)}中进行规避这种错误
 */
public class WrapContentLinearLayoutManager extends LinearLayoutManager {
    public WrapContentLinearLayoutManager(Context context) {
        super(context);
    }

    public WrapContentLinearLayoutManager(Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        try {
            super.onLayoutChildren(recycler, state);
        } catch (IndexOutOfBoundsException e) {
            e.printStackTrace();
        }
    }
}
