package im.rightkinghts.ui.hui.friendscircle_v1.view;

import android.content.Context;
import android.text.Layout;
import android.text.Spannable;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;

import androidx.appcompat.widget.AppCompatTextView;

public class ControlClickSpanTextView extends AppCompatTextView {

    public ControlClickSpanTextView(Context context) {
        super(context);
    }

    public ControlClickSpanTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ControlClickSpanTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    private long downTime;
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN) {
            downTime = System.currentTimeMillis();
        }
        if (action == MotionEvent.ACTION_UP) {
            long interval = System.currentTimeMillis() - downTime;
            int x = (int) event.getX();
            int y = (int) event.getY();

            x -= getTotalPaddingLeft();
            y -= getTotalPaddingTop();

            x += getScrollX();
            y += getScrollY();

            Layout layout = getLayout();
            int line = layout.getLineForVertical(y);
            int off = layout.getOffsetForHorizontal(line, x);

            if (getText() instanceof Spannable) {
                Spannable buffer = (Spannable) getText();
                ClickableSpan[] link = buffer.getSpans(off, off, ClickableSpan.class);
                if (link.length != 0) {
                    if (interval < ViewConfiguration.getLongPressTimeout()) {
                        //增加判断点击的位置是否在可点击内容范围内
                        TextPaint paint = getPaint();
                        int lineStart = layout.getLineStart(line);
                        int lineEnd = layout.getLineEnd(line);
                        CharSequence charSequence = getText().subSequence(lineStart, lineEnd);
                        float v = paint.measureText(charSequence.toString());
                        if (x <= v) {
                            link[0].onClick(this);
//                            buffer.setSpan(new BackgroundColorSpan(Color.TRANSPARENT),
//                                    buffer.getSpanStart(link[0]), buffer.getSpanEnd(link[0]),
//                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            return true;
                        }
                    }
                }
            }
        }
        return super.onTouchEvent(event);
    }
}
