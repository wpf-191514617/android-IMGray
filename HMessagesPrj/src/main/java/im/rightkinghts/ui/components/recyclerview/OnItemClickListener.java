package im.rightkinghts.ui.components.recyclerview;

import android.view.View;

public interface OnItemClickListener<T> {

    void onItemClick(View view, int position, T item);
}
