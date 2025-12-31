package im.rightkinghts.ui.hviews;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.core.content.ContextCompat;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2020,
 *
 * @
 * @version: 1.0
 * @create-date: 2020/3/4 15:59
 * @last-modify-date: 2020/3/4 15:59
 * @description:
 */
public class MryEditText extends AppCompatEditText {

    //是否显示清除输入内容的按钮
    private boolean showClearButton;
    private Drawable clearButtonDrawable;
    private GestureDetector detector;


    public MryEditText(Context context) {
        this(context, null);
    }

    public MryEditText(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.MryEditText);
        int style = a.getInteger(R.styleable.MryEditText_mryTextStyle, 0);
        boolean render = a.getBoolean(R.styleable.MryEditText_render, false);
        String textKey = a.getString(R.styleable.MryEditText_textKey);
        String hintKey = a.getString(R.styleable.MryEditText_hintKey);
        showClearButton = a.getBoolean(R.styleable.MryEditText_showClearButton, false);
        clearButtonDrawable = a.getDrawable(R.styleable.MryEditText_clearButton);
        a.recycle();

        if (style != 0) {
            if (style == 1) {
                setBold();
            } else if (style == 2) {
                setItalic();
            } else if (style == 3) {
                setBoldAndItalic();
            } else if (style == 4) {
                setMono();
            }
        }

        if (getTextColors() == null || render) {
            setHintColor(Theme.key_windowBackgroundWhiteHintText);
            setTextColor(Theme.key_windowBackgroundWhiteBlackText);
        }
        if (textKey != null) {
            setMryText(getResources().getIdentifier(textKey, "string", context.getPackageName()));
        }
        if (hintKey != null) {
            setMryHint(getResources().getIdentifier(hintKey, "string", context.getPackageName()));
        }
        setFocusableInTouchMode(true);

        setShowClearButton(showClearButton);
        setClearButtonDrawable(clearButtonDrawable);

        AndroidUtilities.handleKeyboardShelterProblem(this);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (showClearButton && clearButtonDrawable != null) {
            int size = AndroidUtilities.dp(40);
            int l = getMeasuredWidth() - getPaddingEnd() - size;
            int t = getMeasuredHeight() - getPaddingTop() - size / 2;
            clearButtonDrawable.setBounds(l, t, l + size, t + size);
            clearButtonDrawable.draw(canvas);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (showClearButton && detector != null && detector.onTouchEvent(event)) {
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean requestFocus(int direction, Rect previouslyFocusedRect) {
        boolean tag = super.requestFocus(direction, previouslyFocusedRect);
        setSelectionEnd();
        return tag;
    }

    @Override
    public void setInputType(int type) {
        super.setInputType(type);
    }

    @Override
    public void setSelection(int index) {
        try {
            super.setSelection(index);
        } catch (Exception e) {
        }
    }

    @Override
    public void setSelection(int start, int stop) {
        try {
            super.setSelection(start, stop);
        } catch (Exception e) {
        }
    }

    public void setSelectionEnd() {
        setSelection(getText() != null ? getText().length() : 0);
    }

    public void setMryText(@StringRes int resId) {
        setText(LocaleController.getString(resId));
    }

    public void setMryHint(@StringRes int resId) {
        setHint(LocaleController.getString(resId));
    }

    public void setTextColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setTextColor(Theme.getColor(colorThemeKey));
    }

    public void setHintColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setHintTextColor(Theme.getColor(colorThemeKey));
    }

    public void setBackgroundColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setBackgroundColor(Theme.getColor(colorThemeKey));
    }

    public void setHighlightColor(String colorThemeKey) {
        if (colorThemeKey == null) return;
        super.setHighlightColor(Theme.getColor(colorThemeKey));
    }

    public void setBold() {
        setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
    }

    public void setItalic() {
        setTypeface(AndroidUtilities.getTypeface("fonts/ritalic.ttf"));
    }

    public void setBoldAndItalic() {
        setTypeface(AndroidUtilities.getTypeface("fonts/rmediumitalic.ttf"));
    }

    public void setMono() {
        setTypeface(AndroidUtilities.getTypeface("fonts/rmono.ttf"));
    }

    public void setShowClearButton(boolean showClearButton) {
        this.showClearButton = showClearButton;
        if (showClearButton) {
            if (detector == null) {
                detector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onSingleTapUp(MotionEvent e) {
                        if (clearButtonDrawable != null) {
                            Rect rect = clearButtonDrawable.getBounds();
                            return rect.contains((int) e.getX(), (int) e.getY());
                        }
                        return false;
                    }
                });
            }
        }
    }

    public void setClearButtonDrawable(@DrawableRes int clearButtonDrawable) {
        this.clearButtonDrawable = ContextCompat.getDrawable(getContext(), clearButtonDrawable);
        invalidate();
    }

    public void setClearButtonDrawable(Drawable clearButtonDrawable) {
        this.clearButtonDrawable = clearButtonDrawable;
        invalidate();
    }
}
