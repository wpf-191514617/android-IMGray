package im.rightkinghts.ui.hui.friendscircle_v1.decoration;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;


/**
 * RecyclerView LinearLayoutManager通用分割线
 */
public class DetailPageSpacesItemDecoration extends RecyclerView.ItemDecoration {
    private int topSpace = AndroidUtilities.dp(7);
    private int commSpace = AndroidUtilities.dp(1);

    public DetailPageSpacesItemDecoration(int space) {
//        this.space = space;
    }


    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        if (parent.getAdapter() != null) {
            int childAdapterPosition = parent.getChildAdapterPosition(view);
            if (childAdapterPosition == 0 || childAdapterPosition == parent.getAdapter().getItemCount() - 1) {
                outRect.bottom = 0;
            } else {
//                outRect.bottom = space;
            }
        } else {
            super.getItemOffsets(outRect, view, parent, state);
        }
    }
}
