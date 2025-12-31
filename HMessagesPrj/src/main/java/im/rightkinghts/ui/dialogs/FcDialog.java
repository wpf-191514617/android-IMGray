package im.rightkinghts.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/11/15 16:56
 * @description: 用于钱包相关界面的Dialog
 */

public class FcDialog extends Dialog {
    private Context mContext;
    private int dialogTextColor;
    private MryTextView mTvTitle;
    private FrameLayout mFlContainer;
    private TextView mTvCancel;
    private TextView mTvConfirm;
    private OnCancelClickListener mCancelClickListener;
    private OnConfirmClickListener mConfirmClickListener;

    public FcDialog(@NonNull Context context) {
        super(context);
        mContext = context;
        init(context);
    }

    private void init(Context context) {
        dialogTextColor = context.getResources().getColor(R.color.color_text_black_FF444444);
        View view = LayoutInflater.from(context).inflate(R.layout.layout_fc_dialog, null);
        setContentView(view);
        setCancelable(true);
        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable());
        window.setGravity(Gravity.CENTER);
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
        LinearLayout llBottomBtn = window.findViewById(R.id.ll_bottom_btn);
        GradientDrawable dividerDrawable = (GradientDrawable) llBottomBtn.getDividerDrawable();
        dividerDrawable.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
        View divider = window.findViewById(R.id.divider);
        divider.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        mTvTitle = window.findViewById(R.id.tv_title);
        mFlContainer = window.findViewById(R.id.fl_container);
        mTvCancel = window.findViewById(R.id.tv_cancel);
        mTvConfirm = window.findViewById(R.id.tv_confirm);
        mTvTitle.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        mTvCancel.setOnClickListener(v -> {
            if (mCancelClickListener != null) {
                mCancelClickListener.onClick(v);
            }
            dismiss();
        });
        mTvConfirm.setOnClickListener(v -> {
            if (mConfirmClickListener != null) {
                mConfirmClickListener.onClick(v);
            }
            dismiss();
        });
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/7 9:54
     * Description: 设置title
     */
    public void setTitle(CharSequence title) {
        mTvTitle.setText(title);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/7 9:53
     * Description: 设置contentView
     */
    public void addContentView(View v) {
        if (mFlContainer.getChildCount() != 0) {
            mFlContainer.removeAllViews();
        }
        mFlContainer.addView(v, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    public void setContent(CharSequence text) {
        TextView textView = new TextView(mContext);
        textView.setText(text);
        textView.setTextColor(Theme.getColor(Theme.key_chats_menuItemText));
        textView.setTextSize(13);
        addContentView(textView);
    }

    public TextView getCancelButton() {
        if (mTvCancel != null && mTvCancel.getVisibility() != View.VISIBLE) {
            mTvCancel.setVisibility(View.VISIBLE);
        }
        return mTvCancel;
    }

    public TextView getConfirmButton() {
        if (mTvConfirm != null && mTvConfirm.getVisibility() != View.VISIBLE) {
            mTvConfirm.setVisibility(View.VISIBLE);
        }
        return mTvConfirm;
    }

    public void setConfirmButtonColor(@ColorInt int color) {
        if (mTvConfirm != null && mTvConfirm.getVisibility() != View.VISIBLE && color != 0) {
            mTvConfirm.setTextColor(color);
        }
    }


    public void setCancelButtonColor(@ColorInt int color) {
        if (mTvCancel != null && mTvCancel.getVisibility() != View.VISIBLE && color != 0) {
            mTvCancel.setTextColor(color);
        }
    }

    public interface OnCancelClickListener {
        void onClick(View v);
    }

    public interface OnConfirmClickListener {
        void onClick(View v);
    }

    public void setOnCancelClickListener(String text, OnCancelClickListener listener) {
        mCancelClickListener = listener;
        if (TextUtils.isEmpty(text)) {
            mTvCancel.setText(text);
            mTvCancel.setVisibility(View.GONE);
        } else {
            mTvCancel.setText(text);
            mTvCancel.setVisibility(View.VISIBLE);
        }
    }

    public void setOnConfirmClickListener(String text, OnConfirmClickListener listener) {
        mConfirmClickListener = listener;
        if (TextUtils.isEmpty(text)) {
            mTvConfirm.setText(text);
            mTvConfirm.setVisibility(View.GONE);
        } else {
            mTvConfirm.setText(text);
            mTvConfirm.setVisibility(View.VISIBLE);
        }

    }
}
