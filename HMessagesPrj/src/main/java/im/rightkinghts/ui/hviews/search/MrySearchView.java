package im.rightkinghts.ui.hviews.search;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.DigitsKeyListener;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.DrawableUtils;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.EditTextBoldCursor;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/8 14:34
 * Description: 搜索控件
 */
public class MrySearchView extends RelativeLayout {

    public interface ISearchViewDelegate {

        /**
         * 开始展开or折叠
         *
         * @param focus true：已聚焦（状态为开始展开）  false：失去焦点（状态为折叠）
         */
        void onStart(boolean focus);

        /**
         * searchView展开，搜索状态
         */
        void onSearchExpand();

        /**
         * 是否允许折叠searchView
         *
         * @return true：允许  false：不允许
         */
        boolean canCollapseSearch();

        /**
         * searchView折叠，恢复初始状态（未搜索状态）
         */
        void onSearchCollapse();

        /**
         * 对输入的字符的监听
         *
         * @param value 输入的字符
         */
        void onTextChange(String value);


        void onActionSearch(String trim);
    }


    private EditTextBoldCursor mEditText;
    private MrySearchTextView mTextView;
    private MryCancelView cancelTextView;

    private int mEditTextOffsetWidth;
    private int mPadding;
    private float mLeftEdge;
    private String mHint;

    private Drawable clearImgX;

    private boolean enableAnimation;
    private boolean translationAnimator;
    private boolean cancelAnimator;

    private boolean isSearching = false;

    private ISearchViewDelegate iSearchViewDelegate;

    public MrySearchView(Context context) {
        this(context, null);
    }

    public MrySearchView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    @SuppressLint("ClickableViewAccessibility")
    public MrySearchView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setEnableAnimation(true);
        //setBackgroundColor(Color.parseColor("#fafafa"));
        //setPadding(4, AndroidUtilities.dp(12), 4, AndroidUtilities.dp(12));

        final Drawable search = getResources().getDrawable(R.mipmap.ic_index_search);
        search.setBounds(0, 0, search.getIntrinsicWidth(), search.getIntrinsicHeight());
        mPadding = dip2px(10);

        mEditText = new EditTextBoldCursor(getContext());
        mEditText.setHint("");
        mEditText.setInputType(InputType.TYPE_TEXT_VARIATION_FILTER | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        mEditText.setTextSize(14);
        mEditText.setSingleLine(true);
        mEditText.setGravity(Gravity.CENTER_VERTICAL);
        mEditText.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        mEditText.setBackground(DrawableUtils.createLayerDrawable(Theme.getColor(Theme.key_searchview_solidColor), Theme.getColor(Theme.key_searchview_strokeColor), AndroidUtilities.dp(5)));
        mEditText.setCursorSize(AndroidUtilities.dp(15));
        mEditText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        mEditText.setCursorColor(Theme.getColor(Theme.key_windowBackgroundValueText1));
        mEditText.setCursorWidth(1);
        mEditText.setMinHeight(dip2px(45));
        mEditText.setPadding(search.getIntrinsicWidth() + (int) (mPadding * 2f), 0, (int) (mPadding * 2f), 0);
        mEditText.setCompoundDrawablePadding(mPadding / 2);
        LayoutParams layoutParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
        addView(mEditText, layoutParams);

        clearImgX = getResources().getDrawable(R.drawable.delete);
        clearImgX = DrawableUtils.tintDrawable(clearImgX, Theme.getColor(Theme.key_windowBackgroundValueText1));
        clearImgX.setBounds(0, 0, clearImgX.getIntrinsicWidth(), clearImgX.getIntrinsicHeight());

        mTextView = new MrySearchTextView(getContext());
        mTextView.setText("");
        mTextView.setHint(LocaleController.getString("Search", R.string.Search));
        mTextView.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundValueText1));
        mTextView.setTextSize(12);
        mTextView.setGravity(Gravity.CENTER_VERTICAL);
        mTextView.setBackgroundColor(Color.TRANSPARENT);
        mTextView.setCompoundDrawables(search, null, null, null);
        mTextView.setCompoundDrawablePadding(mPadding / 2);
        mTextView.setEnabled(false);
        mTextView.setPadding(mPadding / 2,0,0,0);
//        mTextView.setBackgroundColor(getResources().getColor(R.color.black));

        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.CENTER_IN_PARENT);
        addView(mTextView, params);

        if (!isInEditMode() && !TextUtils.isEmpty(mTextView.getHint())) {
            mHint = mTextView.getHint().toString();
        }

        manageClearXButton();
        mEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (iSearchViewDelegate != null) {
                iSearchViewDelegate.onStart(hasFocus);
            }
            if (hasFocus) {
                focused("");
                if (iSearchViewDelegate != null) {
                    iSearchViewDelegate.onTextChange("");
                    iSearchViewDelegate.onSearchExpand();
                }
            } else {
                cancelFocus();
                if (iSearchViewDelegate != null && iSearchViewDelegate.canCollapseSearch()) {
                    iSearchViewDelegate.onSearchCollapse();
                }
            }
            manageClearXButton();
        });
        mEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() <= 0) {
                    mTextView.setHint(mHint);
                } else {
                    mTextView.setHint("");
                }
                manageClearXButton();

                if (iSearchViewDelegate != null && (start != 0 || before != 0 || count != 0)) {
                    iSearchViewDelegate.onTextChange(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        mEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    //do something;
                    if (iSearchViewDelegate != null) {
                        iSearchViewDelegate.onActionSearch(mEditText.getText().toString().trim());
                    }
                    return true;
                }


                return false;
            }
        });


        //CancelTextView
        cancelTextView = new MryCancelView(getContext());
        cancelTextView.setPadding(mPadding, 0, mPadding, 0);
        cancelTextView.setText(LocaleController.getString("Cancel", R.string.Cancel));
        cancelTextView.setGravity(Gravity.CENTER_VERTICAL);
        float size = mTextView.getTextSize() / (getContext().getResources().getDisplayMetrics().density);
        cancelTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        //        cancelTextView.setTextColor(getContext().getResources().getColor(R.color.color_btm_text_selected));
        if (!isInEditMode()) {
            addClickEffect(cancelTextView).setOnClickListener(v -> cancelFocus());
        }

        LayoutParams params2 = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT);
        params2.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        params2.addRule(RelativeLayout.CENTER_VERTICAL);
        addView(cancelTextView, params2);

        setFocusable(true);
        setFocusableInTouchMode(true);
        requestFocusFromTouch();

        mEditText.setOnTouchListener((v, event) -> {
            boolean result = false;
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    if (event.getX() > mEditText.getWidth() - mEditText.getPaddingRight() - clearImgX.getIntrinsicWidth() - AndroidUtilities.dp(5)) {
                        mEditText.setText("");
                        rmClearX();
                        //还原
                        if (cancelTextView.getTranslationX() != 0) {
                            setFocusable(true);
                            setFocusableInTouchMode(true);
                            requestFocusFromTouch();
                            if (enableAnimation) {
                                ObjectAnimator.ofFloat(mTextView, "translationX", mTextView.getTranslationX(), 0).start();
                            } else {
                                mTextView.setTranslationX(0);
                            }
                            return true;
                        }
                        result = true;
                    } else {
                        result = false;
                    }
                    break;
            }
            return result;
        });

    }

    public void setSearchType(int type) {
        if (type == 1) {
            mEditText.setKeyListener(DigitsKeyListener.getInstance("0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"));
        }
    }


    public void setHintText(String text) {
        mTextView.setHint(text);
        mHint = text;
    }

    public void setFieldBackground(int resId) {
        mEditText.setBackgroundResource(resId);
    }

    public void setEditFieldBackground(int color) {
        mEditText.setBackgroundColor(color);
    }

    public void setEditTextBackground(Drawable drawable) {
        mEditText.setBackground(drawable);
    }

    public void setCancelBackground(int resId) {
        cancelTextView.setBackgroundResource(resId);
    }

    public void setCancelTextColor(int iColor) {
        cancelTextView.setTextColor(iColor);
    }

    public EditText getEditor() {
        return mEditText;
    }

    /**
     * @create-date 2019/10/17 9:54
     * <p>
     * @description 是否处于搜索状态
     * @return: boolean
     */
    public boolean isSearchFieldVisible() {
        return mEditText.isFocused() || isSearching;
    }

    public void closeSearchField() {
        closeSearchField(true);
    }

    public void closeSearchField(boolean animation) {
        this.enableAnimation = animation;
        cancelFocus();
    }

    public void openSearchField(String value) {
        focused(value);
    }

    /**
     * Author: J
     * CreateDate: 2019/10/8 15:31
     * <p>
     * Description:
     * 设置动画开关
     */
    public void setEnableAnimation(boolean value) {
        this.enableAnimation = value;
    }

    public void setiSearchViewDelegate(ISearchViewDelegate delegate) {
        this.iSearchViewDelegate = delegate;
    }

    public View addClickEffect(View v) {
        v.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v1, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        ObjectAnimator.ofFloat(v1, "alpha", 0.3f, 1.0f).start();
                        break;
                    case MotionEvent.ACTION_DOWN:
                        ObjectAnimator.ofFloat(v1, "alpha", 1.0f, 0.3f).start();
                        break;
                }
                return false;
            }
        });
        return v;
    }

    /**
     * Author: J
     * CreateDate: 2019/10/8 15:08
     * <p>
     * Description:
     * 管理清空文字的按钮：为空时不显示；不为空时显示
     */
    private void manageClearXButton() {
        if (TextUtils.isEmpty(mEditText.getText().toString())) {
            rmClearX();
        } else {
            addClearX();
        }
    }

    /**
     * 显示清空图标
     */
    private void addClearX() {
        mEditText.setCompoundDrawables(mEditText.getCompoundDrawables()[0], mEditText.getCompoundDrawables()[1], clearImgX, mEditText.getCompoundDrawables()[3]);
    }

    /**
     * 移除清空图标
     */
    private void rmClearX() {
        mEditText.setCompoundDrawables(mEditText.getCompoundDrawables()[0], mEditText.getCompoundDrawables()[1], null, mEditText.getCompoundDrawables()[3]);

    }

    /**
     * Author: J
     * CreateDate: 2019/10/8 15:23
     * <p>
     * Description:
     * 搜索框获焦后操作
     */
    private void focused(String value) {
        //cancelTextView.setVisibility(VISIBLE);
        if (cancelTextView.getTranslationX() != 0) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(cancelTextView, "translationX", cancelTextView.getTranslationX(), 0);
            final int width = mEditText.getWidth();
            int mEditTextRealWidth = width - cancelTextView.getWidth();
            mEditTextOffsetWidth = width - mEditTextRealWidth;
            final LayoutParams params = (LayoutParams) mEditText.getLayoutParams();
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    params.width = (int) (width - animation.getAnimatedFraction() * mEditTextOffsetWidth);
                    mEditText.requestLayout();
                }
            });
            if (enableAnimation) {
                animator.start();
            } else {
                params.width = (int) (width - 1.0f * mEditTextOffsetWidth);
                cancelTextView.setTranslationX(0);
            }
        }
        if (mTextView.getTranslationX() == -mLeftEdge || translationAnimator) {
            return;
        }

        ObjectAnimator objectAnimator = ObjectAnimator.ofFloat(mTextView, "translationX", mTextView.getTranslationY(), -mLeftEdge);
        objectAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                translationAnimator = false;
                mEditText.setAllowDrawCursor(true);
            }

            @Override
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                translationAnimator = true;
                mEditText.setAllowDrawCursor(false);
            }
        });

        if (enableAnimation) {
            objectAnimator.start();
        } else {
            mTextView.setTranslationX(-mLeftEdge);
        }

        if (!TextUtils.isEmpty(value)) {
            mEditText.setText(value);
        }

        isSearching = true;
    }


    public void cancelFocus() {
        if (isSearching && !cancelAnimator) {
            mEditText.setText("");
            if (TextUtils.isEmpty(mEditText.getText().toString())) {
                ObjectAnimator objectAnimator = ObjectAnimator.ofFloat(mTextView, "translationX", mTextView.getTranslationX(), 0);
                objectAnimator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(android.animation.Animator animation) {
                        super.onAnimationEnd(animation);
                        translationAnimator = false;
                        //cancelTextView.setVisibility(GONE);
                    }

                    @Override
                    public void onAnimationStart(android.animation.Animator animation) {
                        super.onAnimationStart(animation);
                        translationAnimator = true;
                    }
                });
                if (enableAnimation) {
                    objectAnimator.start();
                } else {
                    mTextView.setTranslationX(0);
                }
            }
        }
        if (cancelTextView.getTranslationX() == 0) {
            //说明已经出屏幕
            ObjectAnimator objectAnimator = ObjectAnimator.ofFloat(cancelTextView, "translationX", 0, cancelTextView.getWidth());
            final int mWidth = mEditText.getWidth();
            final LayoutParams params = (LayoutParams) mEditText.getLayoutParams();

            objectAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    params.width = (int) (mWidth + valueAnimator.getAnimatedFraction() * mEditTextOffsetWidth);
                    mEditText.requestLayout();
                }
            });

            if (enableAnimation) {
                objectAnimator.start();
            } else {
                cancelTextView.setTranslationX(cancelTextView.getWidth());
                params.width = (int) (mWidth + 1.0f * mEditTextOffsetWidth);
            }

            this.setFocusable(true);
            this.setFocusableInTouchMode(true);
            this.requestFocus();
            hiddenKeybord();
        }
        isSearching = false;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        //setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), AndroidUtilities.dp(48));
    }

    private int dip2px(float dp) {
        final float scala = getContext().getResources().getDisplayMetrics().density;
        return (int) (dp * scala + 0.5f);
    }

    private void hiddenKeybord() {
        InputMethodManager manager = ((InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE));
        boolean isOpen = manager.isActive();
        // 判断软键盘是否打开
        if (isOpen && manager != null) {
            manager.hideSoftInputFromWindow(mEditText.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        } else {
            manager.showSoftInputFromInputMethod(mEditText.getWindowToken(), 0);
        }
    }

    private class MrySearchTextView extends TextView {

        private int mWidth;

        public MrySearchTextView(Context context) {
            super(context);
        }

        public MrySearchTextView(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public MrySearchTextView(Context context, AttributeSet attrs, int defStyleAttr) {
            super(context, attrs, defStyleAttr);
        }

        public int getViewWidth() {
            return mWidth;
        }


        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            mWidth = w;
            mLeftEdge = this.getLeft() - mPadding * 1.5f;
            mTextView.setMinWidth(mTextView.getViewWidth());
        }
    }

    private class MryCancelView extends TextView {

        public MryCancelView(Context context) {
            this(context, null);
        }

        public MryCancelView(Context context, AttributeSet attrs) {
            this(context, attrs, 0);
        }

        public MryCancelView(Context context, AttributeSet attrs, int defStyleAttr) {
            super(context, attrs, defStyleAttr);
            setTextColor(Theme.getColor(Theme.key_actionBarTabActiveText));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            //ObjectAnimator animator = ObjectAnimator.ofFloat(this, "translationX", 0, w);
            //animator.setDuration(1000);
            //animator.start();
            this.setTranslationX(w);
        }
    }

}
