package im.rightkinghts.ui.hui.decoration;

import android.content.Context;
import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

public class SpacesItemDecoration extends RecyclerView.ItemDecoration {
    private int space;
    private Context context;

    public SpacesItemDecoration(int space, Context context) {
        this.space = space;
        this.context = context;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {

        //    outRect.right = space;
        //outRect.bottom = space;

        // Add top margin only for the first item to avoid double space between items
        if (parent.getChildPosition(view) != 0)
            outRect.top = space;
            /*if (parent.getChildPosition(view)+1 == parent.getAdapter().getItemCount()) {
                outRect.bottom = space;
                //Log.i("ysq", "getItemOffsets: "+parent.getAdapter().getItemCount());
            }*/
    }
}
