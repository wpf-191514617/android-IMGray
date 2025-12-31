package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;

import androidx.annotation.ColorInt;
import androidx.appcompat.widget.AppCompatEditText;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

import static android.graphics.Paint.ANTI_ALIAS_FLAG;

/**
 * Copyright (C), 2019,
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2020-02-18 18:38
 * @last-modify-date: 2020-02-18 18:38
 * @description: 可以是底部短横线 或者 方框小圆点的密码输入EditText
 * 需要注意的是,华为手机的安全键盘会挡住Toast,所以在xml或者代码中设置inputType时,
 * 需要设置的number,而不是numberPassword
 */
public class PasswordEditText extends AppCompatEditText implements InputType {

    //方框
    private final static int TYPE_RECT = 0;
    //底部划线
    private final static int TYPE_BOTTOM_LINE = 1;


    //实际高度
    private int mRealHeight;
    //最大输入位数
    private int maxCount;
    //实心圆的半径
    private int mCrclePointRadius;
    //圆的颜色   默认BLACK
    private int mCirclePointColor;
    //分割线的宽度  默认2
    private float mLineWidth;
    //竖直分割线的颜色
    private int mLineColor;
    //高亮显示颜色
    private int mFocusedColor;
    //方框的背景颜色
    private int mRectBgColor;
    //类型
    private int mType;
    //矩形边框的圆角
    private int mCorners;
    //需要对比的密码  一般为上次输入的
    private String mComparePassword;
    //当前输入的位置索引
    private int position = 0;
    //是否显示明文
    private boolean mTextVariationType;
    //当为方框时,方框之间的间隔
    private float mMarginEach;
    //每个输入框或者底部横线的宽度
    private float mWidthItem;
    //画笔
    private Paint mPaint;
    //区域
    private RectF rectF;
    //是否显示光标
    private boolean showCursor;
    //光标
    private GradientDrawable cursor;
    //光标颜色
    private int cursorColor;
    //光标闪烁间隔时间 0：不闪烁
    private int cursorFlashInterval;
    //光标宽度
    private float cursorWidth;
    //光标高度
    private float cursorHeight;
    //光标闪烁时正在显示中的标志
    private boolean cursorIsVisible;
    //光标闪烁
    private Runnable cursorCallback;
    //监听
    private OnPasswordListener mListener;


    public PasswordEditText(Context context) {
        this(context, null);
    }

    public PasswordEditText(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PasswordEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.PasswordEditText);
        maxCount = typedArray.getInt(R.styleable.PasswordEditText_maxCount, 6);
        mCirclePointColor = typedArray.getColor(R.styleable.PasswordEditText_circlePointColor, Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        mCrclePointRadius = typedArray.getDimensionPixelOffset(R.styleable.PasswordEditText_circlePointRadius, AndroidUtilities.dp(5));
        mLineWidth = typedArray.getDimension(R.styleable.PasswordEditText_lineWidth, 1);
        mLineColor = typedArray.getColor(R.styleable.PasswordEditText_lineColor, Theme.getColor(Theme.key_divider));
        mType = typedArray.getInt(R.styleable.PasswordEditText_psdType, TYPE_RECT);
        mCorners = typedArray.getDimensionPixelOffset(R.styleable.PasswordEditText_rectCorners, 0);
        mFocusedColor = typedArray.getColor(R.styleable.PasswordEditText_focusedColor, Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        mRectBgColor = typedArray.getColor(R.styleable.PasswordEditText_rectBackground, Theme.getColor(Theme.key_windowBackgroundWhite));
        mTextVariationType = typedArray.getBoolean(R.styleable.PasswordEditText_textVariationType, false);
        showCursor = typedArray.getBoolean(R.styleable.PasswordEditText_showCursor, false);
        cursorColor = typedArray.getColor(R.styleable.PasswordEditText_cursorColor, Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        cursorWidth = typedArray.getDimension(R.styleable.PasswordEditText_cursorWidth, AndroidUtilities.dp(2));
        cursorHeight = typedArray.getDimension(R.styleable.PasswordEditText_cursorHeight, AndroidUtilities.dp(20));
        cursorFlashInterval = typedArray.getInteger(R.styleable.PasswordEditText_cursorFlashInterval, 3);
        //底部横线默认给出每段横线之间的间隔
        if (TYPE_BOTTOM_LINE == mType) {
            mMarginEach = typedArray.getDimension(R.styleable.PasswordEditText_marginEach, AndroidUtilities.dp(5));
        } else {
            mMarginEach = typedArray.getDimension(R.styleable.PasswordEditText_marginEach, AndroidUtilities.dp(0));
        }
        typedArray.recycle();

        setCursorVisible(false);
        setCursor(false);
        setBackgroundColor(Color.TRANSPARENT);
        setMaxCount(maxCount);

        AndroidUtilities.handleKeyboardShelterProblem(this);

        setPadding((int) mLineWidth / 2, (int) mLineWidth / 2, (int) mLineWidth / 2, (int) mLineWidth / 2);

        initOther();
    }

    /**
     * 初始化画笔
     */
    private void initOther() {
        mPaint = new Paint(ANTI_ALIAS_FLAG);
        if (TYPE_BOTTOM_LINE == mType) {
            setPaint(mLineWidth, Paint.Style.FILL, mLineColor);
        } else {
            setPaint(mLineWidth, Paint.Style.STROKE, mLineColor);
        }

        rectF = new RectF();
    }

    /**
     * 设置画笔
     *
     * @param strokeWidth 画笔宽度
     * @param style       画笔风格
     * @param color       画笔颜色
     */
    private void setPaint(float strokeWidth, Paint.Style style, int color) {
        mPaint.reset();
        mPaint.setStrokeWidth(strokeWidth);
        mPaint.setStyle(style);
        mPaint.setColor(color);
        mPaint.setAntiAlias(true);
        if (mTextVariationType) {
            mPaint.setTextSize(getTextSize());
            setCursorVisible(true);
        }
    }

    private void setCursor(boolean onlyCursorCallback) {
        if (cursor == null) {
            cursor = new GradientDrawable();
        }
        cursor.setColor(cursorColor);
        if (onlyCursorCallback) {
            if (cursorCallback == null) {
                cursorCallback = new Runnable() {
                    @Override
                    public void run() {
                        cursorIsVisible = !cursorIsVisible;
                        Log.d("PaEditT", "cursorCallback ===> cursorIsVisible = " + cursorIsVisible);
//                        invalidate();
                    }
                };
            }
            removeCallbacks(cursorCallback);
            if (cursorFlashInterval > 0 && cursorWidth > 0 && cursorHeight > 0) {
                postDelayed(cursorCallback, cursorFlashInterval);
            }
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (showCursor && cursorColor != 0 && cursorFlashInterval > 0 && cursorCallback != null) {
            postDelayed(cursorCallback, cursorFlashInterval);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (showCursor && cursorColor != 0 && cursorFlashInterval > 0 && cursorCallback != null) {
            removeCallbacks(cursorCallback);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (mMarginEach > 0) {
            mWidthItem = ((float) w - mMarginEach * (maxCount - 1) - mLineWidth * maxCount * 2) / maxCount;
        } else {
            mWidthItem = ((float) w - mLineWidth * (maxCount + 1)) / maxCount;
        }
        mRealHeight = (int) (h - mLineWidth / 2);
        rectF.set(0, 0, w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (TYPE_RECT == mType) {
            drawRect(canvas);
        } else {
            drawBottomLine(canvas);
        }
        drawItemFocused(canvas, position);
        if (!mTextVariationType) {
            drawCirclePoint(canvas);
        } else {
            drawText(canvas);
        }
        drawCursor(canvas);
    }

    /**
     * 画方框密码的样式
     */
    private void drawRect(Canvas canvas) {
        for (int i = 0; i < maxCount; i++) {
            getRectFByPosition(i);
            //画背景
            setPaint(mLineWidth, Paint.Style.FILL, mRectBgColor);
            canvas.drawRoundRect(rectF, mCorners, mCorners, mPaint);
            //画边框
            setPaint(mLineWidth, Paint.Style.STROKE, mLineColor);
            canvas.drawRoundRect(rectF, mCorners, mCorners, mPaint);
        }
    }

    /**
     * 画底部显示的分割线
     */
    private void drawBottomLine(Canvas canvas) {
        setPaint(mLineWidth, Paint.Style.FILL, mLineColor);
        float y = getMeasuredHeight() - mLineWidth / 2;
        for (int i = 0; i < maxCount; i++) {
            float[] centers = getCenter(i);
            canvas.drawLine(centers[0] - mWidthItem / 2, y, centers[0] + mWidthItem / 2, y, mPaint);
        }
    }

    /**
     * 高亮显示应该输入的密码框
     *
     * @param position 密码框位置
     */
    private void drawItemFocused(Canvas canvas, int position) {
        if (position > maxCount - 1) {
            return;
        }
        setPaint(mLineWidth, Paint.Style.STROKE, mFocusedColor);
        if (TYPE_RECT == mType) {
            getRectFByPosition(position);
            canvas.drawRoundRect(rectF, mCorners, mCorners, mPaint);
        } else {
            float y = getMeasuredHeight() - mLineWidth / 2;
            float[] centers = getCenter(position);
            canvas.drawLine(centers[0] - mWidthItem / 2, y, centers[0] + mWidthItem / 2, y, mPaint);
        }
    }

    /**
     * 画密码实心圆
     */
    private void drawCirclePoint(Canvas canvas) {
        setPaint(5f, Paint.Style.FILL, mCirclePointColor);
        for (int i = 0; i < position; i++) {
            float[] centers = getCenter(i);
            canvas.drawCircle(centers[0], centers[1], mCrclePointRadius, mPaint);
        }
    }

    /**
     * 显示明文
     */
    private void drawText(Canvas canvas) {
        setPaint(5f, Paint.Style.FILL, mCirclePointColor);
        String t = getText() + "";
        if (t.length() > 0) {
            for (int i = 0; i < position; i++) {
                CharSequence chars = t.substring(i, i + 1);
                float w = mPaint.measureText(chars, 0, 1);
                Paint.FontMetrics fm = mPaint.getFontMetrics();
                float h = (float) Math.ceil(fm.descent - fm.ascent);
                float[] centers = getCenter(i);
                float x = centers[0] - w / 2f;
                float y = centers[1] + h / 2f - fm.descent;
                canvas.drawText(t.substring(i, i + 1), x, y, mPaint);
            }
        }
    }

    /**
     * 画光标
     */
    private void drawCursor(Canvas canvas) {
        if (!showCursor || cursorWidth <= 0 || cursorHeight <= 0) {
            return;
        }
        cursorHeight = Math.min(cursorHeight, mRealHeight);
        cursorIsVisible = !cursorIsVisible;
        if (cursorIsVisible) {
            canvas.save();
            cursor.setColor(cursorColor);
            float[] centers = getCenter(position);
            int l = (int) (centers[0] - cursorWidth / 2f);
            int t = (int) (centers[1] - cursorHeight / 2f);
            cursor.setBounds(l, t, l + (int) cursorWidth, t + (int) cursorHeight);
            cursor.draw(canvas);
            canvas.restore();
        }
        if (BuildVars.DEBUG_VERSION) {
            Log.d("PaEditT", "drawCursor ===> dVisible = " + cursor.isVisible() + " , cursorIsVisible = " + cursorIsVisible
                    + " , bounds = " + cursor.getBounds().toString()
            );
        }
    }

    /**
     * 当方框有间隔时,根据当前应该绘制的第几个方框计算并得出相应的rectF
     *
     * @param position 当前应该绘制的方框的位置
     */
    private RectF getRectFByPosition(int position) {
        float left;
        if (mMarginEach > 0) {
            left = (mWidthItem + mMarginEach) * position + (position * 2) * mLineWidth + mLineWidth / 2;
        } else {
            left = (mWidthItem + mLineWidth) * position + mLineWidth / 2;
        }
        rectF.set(left, mLineWidth / 2, left + mWidthItem + mLineWidth / 2, mRealHeight);
        return rectF;
    }

    /**
     * 获取原点的中心点
     */
    private float[] getCenter(int position) {
        float[] centers = new float[2];
        centers[0] = mWidthItem / 2 + position * (mWidthItem + mMarginEach) + (position * 2 + 1) * mLineWidth;
        centers[1] = (float) getMeasuredHeight() / 2;
        return centers;
    }

    @Override
    protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter);
        this.position = start + lengthAfter;
        if (position == maxCount) {
            if (mListener != null) {
                if (TextUtils.isEmpty(mComparePassword)) {
                    mListener.inputFinished(getPasswordString());
                } else {
                    if (TextUtils.equals(mComparePassword, getPasswordString())) {
                        mListener.onEqual(getPasswordString());
                    } else {
                        mListener.onDifference(mComparePassword, getPasswordString());
                    }
                }
            }
        }

        invalidate();
    }

    @Override
    protected void onSelectionChanged(int selStart, int selEnd) {
        super.onSelectionChanged(selStart, selEnd);
        //保证光标始终在最后
//        if (selStart == selEnd && getEditableText() != null) {
        if (selStart == selEnd && getText() != null) {
            setSelection(getText().length());
//            Selection.setSelection(getEditableText(), getText().length());
        }
    }

    /**
     * 获取输入的密码
     */
    public String getPasswordString() {
        return getText().toString().trim();
    }

    /**
     * 设置最大输入长度
     */
    public PasswordEditText setMaxCount(int maxCount) {
        this.maxCount = maxCount;
        this.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxCount)});
        return this;
    }

    /**
     * 设置底部横线颜色
     */
    public PasswordEditText setBottomLineColor(@ColorInt int bottomLineColor) {
        this.mLineColor = bottomLineColor;
        invalidate();
        return this;
    }

    /**
     * 谁知高亮颜色
     */
    public PasswordEditText setFocusedColor(@ColorInt int mFocusedColor) {
        this.mFocusedColor = mFocusedColor;
        invalidate();
        return this;
    }

    /**
     * 设置是否显示光标，默认不显示
     */
    public PasswordEditText setShowCursor(boolean showCursor) {
        this.showCursor = showCursor;
        invalidate();
        return this;
    }

    /**
     * 设置光标颜色
     */
    public PasswordEditText setCursorColor(@ColorInt int cursorColor) {
        this.cursorColor = cursorColor;
        setCursor(false);
        invalidate();
        return this;
    }

    /**
     * 设置光标宽度
     */
    public PasswordEditText setCursorWidth(float cursorWidth) {
        this.cursorWidth = cursorWidth;
        setCursor(true);
        invalidate();
        return this;
    }

    /**
     * 设置光标高度
     */
    public PasswordEditText setCursorHeight(float cursorHeight) {
        this.cursorHeight = cursorHeight;
        setCursor(true);
        invalidate();
        return this;
    }

    /**
     * 设置光标闪烁间隔时间
     */
    public PasswordEditText setCursorFlashInterval(int cursorFlashInterval) {
        this.cursorFlashInterval = cursorFlashInterval;
        setCursor(true);
        invalidate();
        return this;
    }

    /**
     * 清空密码
     */
    public void cleanPsd() {
        setText("");
    }

    /**
     * @param comparePassword 需要比较的密码
     * @param listener        监听
     */
    public PasswordEditText setComparePassword(String comparePassword, OnPasswordListener listener) {
        mComparePassword = comparePassword;
        mListener = listener;
        return this;
    }

    public PasswordEditText setComparePassword(OnPasswordListener listener) {
        mListener = listener;
        return this;
    }

    public void setComparePassword(String psd) {
        mComparePassword = psd;
    }

    @Override
    public boolean isInEditMode() {
        return true;
    }


    public static abstract class OnPasswordListenerSimple implements OnPasswordListener {
        @Override
        public void onDifference(String oldPsd, String newPsd) {
        }

        @Override
        public void onEqual(String psd) {
        }
    }

    /**
     * 密码比较监听
     */
    public interface OnPasswordListener {
        void onDifference(String oldPsd, String newPsd);

        void onEqual(String psd);

        void inputFinished(String inputPsd);
    }
}
