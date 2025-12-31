package im.rightkinghts.ui.hui.friendscircle_v1.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;


/**
 * 可设置index数据
 */
public class FCIndexBar extends View {

    // 触摸事件
    private OnTouchingLetterChangedListener listener;

    public static String[] a = {"A", "B", "C", "D", "E", "F", "G", "H", "I",
            "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V",
            "W", "X", "Y", "Z", "#"};
    // 26个字母
    public static String[] b = {"↑", "☆", "A", "B", "C", "D", "E", "F", "G", "H", "I",
            "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V",
            "W", "X", "Y", "Z", "#"};
    private Paint paint = new Paint();

    private TextView mTextDialog;

    private Context mContext;

    private boolean onlyChar;

    public String[] chars;
    private int mHeight;
    private int mCellWidth;
    private float mCellHeight;
    private float beginY;
    // 选中
    private int mIndex = -1;

    /**
     * 为SideBar设置显示字母的TextView
     *
     * @param mTextDialog
     */
    public void setTextView(TextView mTextDialog) {
        this.mTextDialog = mTextDialog;
    }


    public FCIndexBar(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        mContext = context;
//        chars = a;
    }

    public void setCharsOnly() {
        this.chars = a;
    }

    public FCIndexBar(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FCIndexBar(Context context) {
        this(context, null);
    }


    public void setOnlyChar(boolean flag) {
        this.onlyChar = flag;
    }

    public void setTextColor(int color) {
        paint.setColor(color);
    }


    /**
     * 重写这个方法
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (chars != null && chars.length > 0) {
            for (int i = 0; i < chars.length; i++) {
                paint.setAntiAlias(true);
                paint.setTextSize(dip2px(mContext, 9.5f));
                // 选中的状态
                if (i == mIndex) {
                    paint.setColor(getResources().getColor(R.color.side_bar_text_selected_color));
                    paint.setFakeBoldText(true);
                } else {
                    paint.setColor(Theme.getColor(Theme.key_sidebar_textDefaultColor));
                    paint.setTypeface(Typeface.DEFAULT);
                }
                if (!TextUtils.isEmpty(chars[i])) {
                    Rect rect = new Rect();
                    float textWidth = paint.measureText(chars[i]);
                    paint.getTextBounds(chars[i], 0, chars[i].length(), rect);
                    float textHeight = rect.height();

                    float x = mCellWidth * 0.5f - textWidth * 0.5f;
                    float y = mCellHeight * 0.5f + textHeight * 0.5f + mCellHeight * i + beginY;
                    canvas.drawText(chars[i], x, y, paint);
                }
                paint.reset();// 重置画笔
            }
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mHeight = getMeasuredHeight() - getPaddingTop() - getPaddingBottom();
        mCellWidth = getMeasuredWidth();
        mCellHeight = mHeight * 1.0f / 26;
        if (chars != null) {
            beginY = (mHeight - mCellHeight * chars.length) * 0.5f;
        }

    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float y;
        invalidate();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                Log.i("TAG", "onTouchEvent:Down ");
                getParent().requestDisallowInterceptTouchEvent(true);
                y = event.getY();
                checkIndex(y);
                break;
            case MotionEvent.ACTION_MOVE:
                y = event.getY();
                checkIndex(y);
                break;
            case MotionEvent.ACTION_UP:
                setBackgroundDrawable(new ColorDrawable(0x00000000));
                mIndex = -1;
                invalidate();
                if (mTextDialog != null) {
                    mTextDialog.setVisibility(View.INVISIBLE);
                }
                break;
            default:
                break;
        }
        return true;
    }


    private void checkIndex(float y) {
        int currentIndex;
        if (y < beginY + getPaddingTop()) {
            return;
        }
        currentIndex = (int) ((y - beginY - getPaddingTop()) / mCellHeight);
        if (currentIndex != mIndex) {
            if (listener != null) {
                if (chars != null && currentIndex < chars.length) {
                    mIndex = currentIndex;
                    listener.onTouchingLetterChanged(chars[currentIndex]);
                    if (mTextDialog != null) {
                        mTextDialog.setText(chars[currentIndex]);
                        mTextDialog.setVisibility(View.VISIBLE);
                    }
                    invalidate();
                }
            }

        }
    }

    /**
     * 向外公开的方法
     *
     * @param onTouchingLetterChangedListener
     */
    public void setOnTouchingLetterChangedListener(
            OnTouchingLetterChangedListener onTouchingLetterChangedListener) {
        this.listener = onTouchingLetterChangedListener;
    }

    /**
     * 接口
     *
     * @author coder
     */
    public interface OnTouchingLetterChangedListener {
        void onTouchingLetterChanged(String s);
    }

    public static int dip2px(Context context, float dpValue) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    public void setChars(String[] chars) {
        this.chars = chars;
        mHeight = getMeasuredHeight() - getPaddingTop() - getPaddingBottom();
        mCellWidth = getMeasuredWidth();
        mCellHeight = mHeight * 1.0f / 26;
        beginY = (mHeight - mCellHeight * chars.length) * 0.5f;
        invalidate();
    }
}
