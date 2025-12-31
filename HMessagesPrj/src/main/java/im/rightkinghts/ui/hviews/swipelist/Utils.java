package im.rightkinghts.ui.hviews.swipelist;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;

public class Utils {
    public static boolean isLayoutRtl(@NonNull View view) {
        return ViewCompat.getLayoutDirection(view) == ViewCompat.LAYOUT_DIRECTION_RTL;
    }
}
