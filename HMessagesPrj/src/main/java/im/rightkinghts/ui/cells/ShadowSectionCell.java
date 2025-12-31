package im.rightkinghts.ui.cells;

import android.content.Context;
import android.view.View;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.ui.actionbar.Theme;

public class ShadowSectionCell extends View {

    private int size;

    public ShadowSectionCell(Context context) {
        this(context, 10);
    }

    public ShadowSectionCell(Context context, int s) {
        super(context);
//        setBackgroundDrawable(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        size = s;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(size), MeasureSpec.EXACTLY));
    }
}
