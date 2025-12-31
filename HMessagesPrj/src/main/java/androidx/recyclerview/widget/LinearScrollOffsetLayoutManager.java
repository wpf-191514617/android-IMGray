package androidx.recyclerview.widget;

import android.content.Context;
import android.view.View;

import java.util.HashMap;
import java.util.Map;

public class LinearScrollOffsetLayoutManager extends LinearLayoutManager {

    private Map<Integer, Integer> heightMap = new HashMap<>();

    public LinearScrollOffsetLayoutManager(Context context) {
        super(context);
    }

    public LinearScrollOffsetLayoutManager(Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
    }

    @Override
    public void onLayoutCompleted(RecyclerView.State state) {
        super.onLayoutCompleted(state);
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View view = getChildAt(i);
            heightMap.put(i, view.getHeight());
        }
    }

    @Override
    public int computeVerticalScrollOffset(RecyclerView.State state) {
        return computeScrollOffset(state);
    }

    @Override
    public int computeHorizontalScrollOffset(RecyclerView.State state) {
        return computeScrollOffset(state);
    }

    private int computeScrollOffset(RecyclerView.State state) {
        if (getChildCount() == 0) {
            return 0;
        }
        int firstVisiablePosition = findFirstVisibleItemPosition();
        View firstVisiableView = findViewByPosition(firstVisiablePosition);
        int offsetY = -(int) (firstVisiableView.getY());
        for (int i = 0; i < firstVisiablePosition; i++) {
            offsetY += heightMap.get(i) == null ? 0 : heightMap.get(i);
        }
        return offsetY;
    }
}
