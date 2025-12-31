package im.rightkinghts.ui.hviews.sidebar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

public class SideBar extends View {

    // 触摸事件
    private OnTouchingLetterChangedListener onTouchingLetterChangedListener;

    public static String[] a = {"A", "B", "C", "D", "E", "F", "G", "H", "I",
            "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V",
            "W", "X", "Y", "Z", "#"};
    // 26个字母
    public static String[] b = {"↑", "☆", "A", "B", "C", "D", "E", "F", "G", "H", "I",
            "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V",
            "W", "X", "Y", "Z", "#"};
    // 选中
    private int choose = -1;
    private Paint textPaint = new Paint();
    private Paint bitmapPaint = new Paint();

    private TextView mTextDialog;

    private Context mContext;

    private boolean onlyChar = true;

    public String[] chars;
    private int height;

    /**
     * 为SideBar设置显示字母的TextView
     *
     * @param mTextDialog
     */
    public void setTextView(TextView mTextDialog) {
        this.mTextDialog = mTextDialog;
    }


    public SideBar(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        mContext = context;
        chars = a;
    }

    public SideBar(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SideBar(Context context) {
        this(context, null);
    }


    public void setOnlyChar(boolean flag) {
        onlyChar = flag;
        if (onlyChar) {
            this.chars = a;
        } else {
            this.chars = b;
        }
        requestLayout();
        invalidate();
    }

    public void setCharsOnly() {
        this.chars = a;
    }

    public void setTextColor(int color) {
        textPaint.setColor(color);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // 设置每一个字母的默认高度
        int defaultCharHeight = AndroidUtilities.dp(15);
        // 设置宽度
        int width = AndroidUtilities.dp(35);
        // 设置高度
        int height = Math.min(defaultCharHeight * chars.length, AndroidUtilities.dp(500));
        setMeasuredDimension(width, height);
    }

    /**
     * 重写这个方法
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // 获取对应宽度
        int width = getWidth();
        // 获取对应高度
        height = getHeight();
        // 获取每一个字母的高度
        int singleHeight = height / chars.length;

        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_slide_bar_char_bg);

        for (int i = 0; i < chars.length; i++) {
            textPaint.setColor(Theme.getColor(Theme.key_sidebar_textDefaultColor));
            textPaint.setTypeface(Typeface.DEFAULT);
            textPaint.setAntiAlias(true);
            textPaint.setTextSize(dip2px(mContext, 9.5f));
            textPaint.setTextAlign(Paint.Align.CENTER);
            // 选中的状态
            if (i == choose) {
                textPaint.setColor(Color.WHITE);
                textPaint.setFakeBoldText(true);
                bitmapPaint.setAlpha(225);
            } else {
                bitmapPaint.setAlpha(0);
            }
            canvas.drawBitmap(bitmap, width / 2 - bitmap.getWidth() / 2 - AndroidUtilities.dp(1), (singleHeight - bitmap.getHeight()) / 2 + singleHeight * i, bitmapPaint);

            Paint.FontMetrics fontMetrics = textPaint.getFontMetrics();
            float distance = (fontMetrics.bottom - fontMetrics.top) / 2 - fontMetrics.bottom;
            float baseline = singleHeight / 2 + distance + singleHeight * i;
            canvas.drawText(chars[i], width / 2, baseline, textPaint);

            textPaint.reset();// 重置画笔
        }

    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        final int action = event.getAction();
        // 点击y坐标
        final float y = event.getY();
        final int oldChoose = choose;
        final OnTouchingLetterChangedListener listener = onTouchingLetterChangedListener;
        // 点击y坐标所占总高度的比例*b数组的长度就等于点击b中的个数.
        final int c = (int) (y / height * chars.length);

        switch (action) {
            case MotionEvent.ACTION_UP:
                if (c < 0 && !onlyChar || c > 0 && c < chars.length && chars[c].equals("↑")) {
                    choose = -1;
                }
                invalidate();
                if (mTextDialog != null) {
                    mTextDialog.setVisibility(View.INVISIBLE);
                }
                break;
            default:
                if (oldChoose != c) {
                    if (c >= 0 && c < chars.length) {
                        if (listener != null) {
                            listener.onTouchingLetterChanged(chars[c]);
                        }
                        if (mTextDialog != null) {
                            mTextDialog.setText(chars[c]);
                            mTextDialog.setVisibility(View.VISIBLE);
                        }

                        choose = c;
                        invalidate();
                    }
                }

                break;
        }
        return true;
    }

    /**
     * 向外公开的方法
     *
     * @param onTouchingLetterChangedListener
     */
    public void setOnTouchingLetterChangedListener(
            OnTouchingLetterChangedListener onTouchingLetterChangedListener) {
        this.onTouchingLetterChangedListener = onTouchingLetterChangedListener;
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
        if (chars.length != 0) {
            if (onlyChar) {
                this.chars = chars;
                choose = 0;
            } else {
                String[] newChars = new String[chars.length + 2];
                newChars[0] = "↑";
                newChars[1] = "☆";
                for (int i = 0; i < chars.length; i++) {
                    newChars[i + 2] = chars[i];
                }
                this.chars = newChars;
                choose = 2;
            }
            requestLayout();
            invalidate();
        }
    }

    public void setChooseChar(String c) {
        for (int i = 0; i < chars.length; i++) {
            if (chars[i].equals(c)) {
                choose = i;
                invalidate();
            }
        }
    }
}
