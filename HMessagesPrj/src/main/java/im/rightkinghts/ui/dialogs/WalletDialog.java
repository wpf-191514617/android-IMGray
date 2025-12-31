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

import androidx.annotation.NonNull;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019/11/15 16:56
 * @description: 用于钱包相关界面的Dialog
 */

public class WalletDialog extends Dialog {
    private Context mContext;
    private int dialogTextColor;
    private MryTextView mTvTitle;
    private FrameLayout mFlContainer;
    private TextView mTvCancel;
    private TextView mTvConfirm;
    private OnClickListener negativeButtonListener;
    private OnClickListener positiveButtonListener;

    public WalletDialog(@NonNull Context context) {
        super(context);
        mContext = context;
        init(context);
    }

    private void init(Context context) {
        dialogTextColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        View view = LayoutInflater.from(context).inflate(R.layout.layout_wallet_dialog, null);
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
        mTvConfirm.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        mTvConfirm.setOnClickListener(v -> {
            if (positiveButtonListener != null) {
                positiveButtonListener.onClick(this, Dialog.BUTTON_POSITIVE);
            }
            dismiss();
        });
        mTvCancel.setOnClickListener(v -> {
            if (negativeButtonListener != null) {
                negativeButtonListener.onClick(this, Dialog.BUTTON_NEGATIVE);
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
        if (!TextUtils.isEmpty(title)) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) mTvTitle.getLayoutParams();
            lp.height = AndroidUtilities.dp(42);
            mTvTitle.setLayoutParams(lp);
            mTvTitle.setText(title);
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/7 9:53
     * Description: 设置CustomView
     */
    public void setCustomView(View v) {
        if (mFlContainer.getChildCount() != 0) {
            mFlContainer.removeAllViews();
        }
        mFlContainer.addView(v);
    }

    public void setMessage(CharSequence text) {
        setMessage(text, true, false, false);
    }

    public void setMessage(CharSequence text, boolean alignCenter, boolean isBold) {
        setMessage(text, alignCenter, isBold, false);
    }

    public void setMessage(CharSequence text, boolean alignCenter, boolean isBold, boolean alphaEnable) {
        MryTextView textView = new MryTextView(mContext);
        textView.setText(text);
        textView.setMovementMethod(new AndroidUtilities.LinkMovementMethodMy());
        textView.setAlphaEnable(alphaEnable);
        if (alignCenter) {
            textView.setGravity(Gravity.CENTER);
        }
        textView.setPadding(0, AndroidUtilities.dp(8), 0, AndroidUtilities.dp(8));
        if (isBold) {
            textView.setBold();
        }
        textView.setTextColor(dialogTextColor);
        textView.setTextSize(14);
        setCustomView(textView);
    }

    public void setMessage(CharSequence text, int size, boolean alignCenter, boolean isBold, boolean alphaEnable) {
        MryTextView textView = new MryTextView(mContext);
        textView.setText(text);
        textView.setMovementMethod(new AndroidUtilities.LinkMovementMethodMy());
        textView.setAlphaEnable(alphaEnable);
        if (alignCenter) {
            textView.setGravity(Gravity.CENTER);
        }
        if (isBold) {
            textView.setBold();
        }
        textView.setTextColor(dialogTextColor);
        textView.setTextSize(size);
        setCustomView(textView);
    }

    public void setMessage(CharSequence text, int size, int color, boolean alignCenter, boolean isBold, boolean alphaEnable) {
        MryTextView textView = new MryTextView(mContext);
        textView.setText(text);
        textView.setMovementMethod(new AndroidUtilities.LinkMovementMethodMy());
        textView.setAlphaEnable(alphaEnable);
        if (alignCenter) {
            textView.setGravity(Gravity.CENTER);
        }
        if (isBold) {
            textView.setBold();
        }
        textView.setTextColor(color);
        textView.setTextSize(size);
        setCustomView(textView);
    }

    public TextView getNegativeButton() {
        if (mTvCancel != null && mTvCancel.getVisibility() != View.VISIBLE) {
            mTvCancel.setVisibility(View.VISIBLE);
        }
        return mTvCancel;
    }

    public TextView getPositiveButton() {
        if (mTvConfirm != null && mTvConfirm.getVisibility() != View.VISIBLE) {
            mTvConfirm.setVisibility(View.VISIBLE);
        }
        return mTvConfirm;
    }

    public void setNegativeButton(String text, OnClickListener listener) {
        negativeButtonListener = listener;
        mTvCancel.setText(text);
        mTvCancel.setVisibility(View.VISIBLE);
    }

    public void setPositiveButton(String text, OnClickListener listener) {
        positiveButtonListener = listener;
        mTvConfirm.setText(text);
        mTvConfirm.setVisibility(View.VISIBLE);
    }

    public void setNegativeButton(String text, int textColor, OnClickListener listener) {
        negativeButtonListener = listener;
        mTvCancel.setText(text);
        mTvCancel.setTextColor(textColor);
        mTvCancel.setVisibility(View.VISIBLE);
    }

    public void setPositiveButton(String text, int textColor, OnClickListener listener) {
        positiveButtonListener = listener;
        mTvConfirm.setText(text);
        mTvConfirm.setTextColor(textColor);
        mTvConfirm.setVisibility(View.VISIBLE);
    }
}
