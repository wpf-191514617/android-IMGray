package im.rightkinghts.ui.dialogs;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Layout;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/11/8 11:30
 * @description: 底部弹出菜单dialog
 */
public class BottomDialog extends BottomSheetDialog {

    private static final int MAX_COUNT = 5;
    private static Context mContext;

    private OnCancelClickListener onCancelClickListener;
    private static OnItemClickListener onItemClickListener;
    private TextView mTvCancel;
    private static int dialogTextColor;
    private LinearLayout mLlContainer;
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;
    private NestedScrollView mScrollView;
    private TextView mTvTitle;
    private View mDivider;
    private BottomSheetBehavior<FrameLayout> mBehavior;

    public BottomDialog(@NonNull Context context) {
        super(context);
        mContext = context;
        init(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (mBehavior != null) {
            mBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    private void init(Context context) {
        dialogTextColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        View view = LayoutInflater.from(context).inflate(R.layout.layout_bottom_dialog, null);
        setContentView(view);

        ViewParent parent = view.getParent();
        mBehavior = BottomSheetBehavior.from(((FrameLayout) parent));

        setCancelable(true);
        Window window = getWindow();
        window.findViewById(R.id.design_bottom_sheet).setBackgroundResource(android.R.color.transparent);
        window.setGravity(Gravity.BOTTOM);
        WindowManager wm = ((Activity) context).getWindowManager();
        Display display = wm.getDefaultDisplay();
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = display.getWidth();
        window.setAttributes(lp);
        initView(window);
    }

    private void initView(Window window) {
        LinearLayout llBackground = window.findViewById(R.id.ll_background);
        llBackground.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mTvTitle = window.findViewById(R.id.tv_title);
        mScrollView = window.findViewById(R.id.scroll_view);
        mLlContainer = window.findViewById(R.id.ll_container);
        mTvCancel = window.findViewById(R.id.tv_cancel);
        mDivider = window.findViewById(R.id.divider);
        mDivider.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        mTvTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        mTvCancel.setTextColor(dialogTextColor);
        mTvCancel.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mTvCancel.setText(LocaleController.getString(R.string.Cancel));
        setCancelButtonAction();
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 11:03
     * Description: 设置dialog全局文本颜色
     */
    public void setDialogTextColor(int color) {
        this.dialogTextColor = color;
        setCancelButtonColor(color);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/7 9:54
     * Description: 设置title
     */
    public void setTitle(CharSequence text) {
        mTvTitle.setText(text);
        mTvTitle.setVisibility(View.VISIBLE);
    }

    public void setTitleDivider(boolean visible) {
        mDivider.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/7 9:53
     * Description: 设置contentView
     */
    public void addContentView(View v) {
        if (mLlContainer.getChildCount() != 0) {
            mLlContainer.removeAllViews();
        }
        mLlContainer.addView(v);
        resetContentHeight((ViewGroup) v);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 15:22
     * Description: 设置取消按钮显示状态
     */
    public void setCancelButtonVisibility(int visible) {
        mTvCancel.setVisibility(visible);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 11:04
     * Description: 设置取消按钮颜色
     */
    public void setCancelButtonColor(int color) {
        mTvCancel.setTextColor(color);
    }


    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 11:04
     * Description: 设置取消按钮文本
     */
    public void setCancelButtonText(CharSequence text) {
        mTvCancel.setText(text);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/20 10:10
     * Description: 设置取消按钮字体大小
     */
    public void setCancelButtonTextSize(float size) {
        mTvCancel.setTextSize(size);
    }

    public TextView getCancelButtom() {
        return mTvCancel;
    }

    private void setCancelButtonAction() {
        if (onCancelClickListener == null) {
            mTvCancel.setOnClickListener(v -> dismiss());
        } else {
            onCancelClickListener.onClick();
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 11:02
     * Description: 添加itemview
     */
    public void addDialogItem(TextItem item) {
        mLlContainer.addView((View) item);
        resetContentHeight(mLlContainer);
    }

    public void addDialogItemView(View view) {
        mLlContainer.addView(view);
        resetContentHeight(mLlContainer);
    }

    public void removeItem(View v) {
        mLlContainer.removeView(v);
        resetContentHeight(mLlContainer);
    }

    private void resetContentHeight(ViewGroup viewGroup) {
        mOnGlobalLayoutListener = () -> {
            int count = viewGroup.getChildCount();
            if (count == 0) {
                mDivider.setVisibility(View.INVISIBLE);
            }
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) mScrollView.getLayoutParams();
            if (count <= MAX_COUNT) {
                lp.height = LinearLayout.LayoutParams.WRAP_CONTENT;
            } else {
                int height = 0;
                for (int i = 0; i < MAX_COUNT; i++) {
                    View child = viewGroup.getChildAt(i);
                    height += child.getMeasuredHeight();
                }
                lp.height = height;
            }
            mScrollView.setLayoutParams(lp);
            viewGroup.getViewTreeObserver().removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
        };
        viewGroup.getViewTreeObserver().addOnGlobalLayoutListener(mOnGlobalLayoutListener);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 11:03
     * Description: 设置item点击事件
     */
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 11:01
     * Description: 设置取消按钮点击事件 默认为取消dialog
     */
    public void setOnCancelClickListener(OnCancelClickListener listener) {
        this.onCancelClickListener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(int id, View v);
    }

    public interface OnCancelClickListener {
        void onClick();
    }

    /**
     * item实现接口
     */
    interface TextItem {
    }

    /**
     * Copyright (C), 2019,
     * <p>
     *
     *
     * @version: 1.0
     * @create-date: 2019/11/11 11:12
     * @description: 普通文本的item， 带未读数量指示器
     */
    public static class NormalTextItem extends FrameLayout implements TextItem {

        private TextView mTvContent;
        private TextView mTvUnreadCount;
        private View mDivider;

        public NormalTextItem(int id, CharSequence text, boolean needDivider) {
            super(mContext);
            mTvContent = new TextView(mContext);
            mTvContent.setGravity(Gravity.CENTER);
            mTvContent.setTextSize(14);
            mTvContent.setTextColor(dialogTextColor);
            if (!TextUtils.isEmpty(text)) {
                mTvContent.setText(text);
            }
            addView(mTvContent, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));
            mTvUnreadCount = new TextView(mContext);
            mTvUnreadCount.setGravity(Gravity.CENTER);
            mTvUnreadCount.setTextSize(10);
            mTvUnreadCount.setTextColor(mContext.getResources().getColor(R.color.white));
            mTvUnreadCount.setBackgroundResource(R.drawable.shape_dialog_unread_bg);
            addView(mTvUnreadCount);
            mTvUnreadCount.setVisibility(GONE);
            mDivider = new View(mContext);
            mDivider.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            addView(mDivider, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 1, Gravity.BOTTOM));
            if (!needDivider) {
                mDivider.setVisibility(GONE);
            }
            setOnClickListener(v -> {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(id, this);
                }
            });
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = AndroidUtilities.dp(48);
            if (mTvContent != null && mTvContent.getVisibility() != GONE) {
                mTvContent.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
            }
            if (mTvUnreadCount != null && mTvUnreadCount.getVisibility() != GONE) {
                mTvUnreadCount.measure(MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(18), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(18), MeasureSpec.EXACTLY));
            }
            if (mDivider != null && mDivider.getVisibility() != GONE) {
                mDivider.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(1, MeasureSpec.AT_MOST));
            }
            Layout layout = mTvContent.getLayout();
            int lineCount = layout.getLineCount();
            if (lineCount > 0) {
                setMeasuredDimension(width, height + AndroidUtilities.dp(24 * (lineCount - 1)));
            } else {
                setMeasuredDimension(width, height);
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            if (mTvContent != null && mTvContent.getVisibility() != GONE) {
                int textLeft = getMeasuredWidth() / 2 - mTvContent.getMeasuredWidth() / 2;
                int textTop = getMeasuredHeight() / 2 - mTvContent.getMeasuredHeight() / 2;
                mTvContent.layout(textLeft, textTop, getMeasuredWidth() - textLeft, getMeasuredHeight() - textTop);
                if (mTvUnreadCount != null && mTvUnreadCount.getVisibility() != GONE) {
                    mTvUnreadCount.layout(getMeasuredWidth() - textLeft, textTop - mTvUnreadCount.getMeasuredHeight() / 2, getMeasuredWidth() - textLeft + mTvUnreadCount.getMeasuredWidth(), textTop + mTvUnreadCount.getMeasuredHeight() / 2);
                }
            }
            if (mDivider != null && mDivider.getVisibility() != GONE) {
                mDivider.layout(0, getMeasuredHeight() - 1, getMeasuredWidth(), getMeasuredHeight());
            }
        }

        public String getContent() {
            return mTvContent.getText().toString().trim();
        }

        public TextView getContentTextView() {
            return mTvContent;
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 11:01
         * Description: 设置内容文本颜色
         */
        public void setTextColor(int color) {
            mTvContent.setTextColor(color);
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 10:59
         * Description: 设置内容文本
         */
        public void setContentText(CharSequence text) {
            if (!TextUtils.isEmpty(text)) {
                mTvContent.setText(text);
            }
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 10:57
         * Description: 设置未读数量 0为隐藏指示器
         */
        public void setUnreadCount(int count) {
            if (count <= 0) {
                mTvUnreadCount.setText(String.valueOf(0));
                mTvUnreadCount.setVisibility(GONE);
            } else if (count > 99) {
                mTvUnreadCount.setText("99+");
                mTvUnreadCount.setVisibility(VISIBLE);
            } else {
                mTvUnreadCount.setText(String.valueOf(count));
                mTvUnreadCount.setVisibility(VISIBLE);
            }
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/11/11 11:14
     * Description: 左边带图片的item
     */
    public static class TextWithLeftImageItem extends FrameLayout implements TextItem {

        private ImageView mIvLeft;
        private TextView mTvRight;
        private TextView mTvLeft;
        private View mDivider;

        public TextWithLeftImageItem(int id, int imageResId, CharSequence leftText, CharSequence rightText, boolean needDivider) {
            super(mContext);
            mIvLeft = new ImageView(mContext);
            mIvLeft.setImageResource(imageResId);
            mIvLeft.setScaleType(ImageView.ScaleType.FIT_XY);
            addView(mIvLeft);
            if (imageResId == 0) {
                mIvLeft.setVisibility(GONE);
            }
            mTvLeft = new TextView(mContext);
            mTvLeft.setGravity(Gravity.CENTER);
            mTvLeft.setTextSize(14);
            mTvLeft.setTextColor(dialogTextColor);
            addView(mTvLeft);
            mTvRight = new TextView(mContext);
            mTvRight.setText(rightText);
            mTvLeft.setText(leftText);
            mTvRight.setGravity(Gravity.CENTER);
            mTvRight.setTextSize(14);
            mTvRight.setTextColor(dialogTextColor);
            addView(mTvRight);
            mDivider = new View(mContext);
            mDivider.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            addView(mDivider, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 1, Gravity.BOTTOM));
            if (!needDivider) {
                mDivider.setVisibility(GONE);
            }
            setOnClickListener(v -> {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(id, this);
                }
            });
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = AndroidUtilities.dp(48);
            if (mIvLeft != null && mIvLeft.getVisibility() != GONE) {
                mIvLeft.measure(MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(14), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(14), MeasureSpec.EXACTLY));
            }
            if (mTvLeft != null && mTvLeft.getVisibility() != GONE) {
                mTvLeft.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(24), MeasureSpec.AT_MOST));
            }
            if (mTvRight != null && mTvRight.getVisibility() != GONE) {
                mTvRight.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(24), MeasureSpec.AT_MOST));
            }
            if (mDivider != null && mDivider.getVisibility() != GONE) {
                mDivider.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(1, MeasureSpec.AT_MOST));
            }
            setMeasuredDimension(width, height);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int marginLeft = AndroidUtilities.dp(15);
            int marginRight = AndroidUtilities.dp(20);
            if (mIvLeft != null && mIvLeft.getVisibility() != GONE) {
                mIvLeft.layout(marginLeft, getMeasuredHeight() / 2 - mIvLeft.getMeasuredHeight() / 2, marginLeft + mIvLeft.getMeasuredWidth(), getMeasuredHeight() / 2 + mIvLeft.getMeasuredHeight() / 2);
            }
            if (mTvLeft != null && mTvLeft.getVisibility() != GONE) {
                int l = marginLeft;
                if (mIvLeft != null && mIvLeft.getVisibility() != GONE) {
                    l = marginLeft * 2 + mIvLeft.getMeasuredWidth();
                }
                mTvLeft.layout(l, getMeasuredHeight() / 2 - mTvLeft.getMeasuredHeight() / 2, l + mTvLeft.getMeasuredWidth(), getMeasuredHeight() / 2 + mTvLeft.getMeasuredHeight() / 2);
            }
            if (mTvRight != null && mTvLeft.getVisibility() != GONE) {
                mTvRight.layout(getMeasuredWidth() - marginRight - mTvRight.getMeasuredWidth(), getMeasuredHeight() / 2 - mTvRight.getMeasuredHeight() / 2, getMeasuredWidth() - marginRight, getMeasuredHeight() / 2 + mTvRight.getMeasuredHeight() / 2);
            }
            if (mDivider != null && mDivider.getVisibility() != GONE) {
                mDivider.layout(0, getMeasuredHeight() - 1, getMeasuredWidth(), getMeasuredHeight());
            }
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 11:55
         * Description: 设置左边图片
         */
        public void setLeftImage(int resId) {
            mIvLeft.setImageResource(resId);
        }

        public void setLeftImage(Bitmap bitmap) {
            mIvLeft.setImageBitmap(bitmap);
        }

        public void setLeftImage(Drawable drawable) {
            mIvLeft.setImageDrawable(drawable);
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 14:26
         * Description: 设置左边图片显示状态
         */
        public void setLeftImageVisibility(int visible) {
            mIvLeft.setVisibility(visible);
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 11:55
         * Description: 设置左边文本
         */
        public void setLeftText(CharSequence text) {
            mTvLeft.setText(text);
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 11:56
         * Description: 设置左边文本颜色
         */
        public void setLeftTextColor(int color) {
            mTvLeft.setTextColor(color);
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 11:56
         * Description: 设置右边文本
         */
        public void setRightText(CharSequence text) {
            mTvRight.setText(text);
        }

        /**
         * Copyright (C), 2019,
         * <p>
         * Author : X
         * CreateDate: 2019/11/11 11:56
         * Description: 设置右边文本颜色
         */
        public void setRightTextColor(int color) {
            mTvRight.setTextColor(color);
        }
    }

}