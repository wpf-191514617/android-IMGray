package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import im.rightkinghts.ui.actionbar.Theme;

public class MryDividerCell extends View {

    private float padding;

    public MryDividerCell(Context context) {
        this(context, null);
    }

    public MryDividerCell(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryDividerCell(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setPadding(0, 0, 0, 0);

    }

    public void setPadding(float padding) {
        this.padding = padding;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), getPaddingTop() + getPaddingBottom() + 1);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawLine(getPaddingLeft(), getPaddingTop(), getWidth() - getPaddingRight(), getPaddingTop(), Theme.dividerPaint);
    }
}
