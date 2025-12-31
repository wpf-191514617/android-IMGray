package im.rightkinghts.ui.hviews;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RadialProgressView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/2 15:56
 * last-modify-date:  2019/12/2 15:56
 * description: 空视图
 * 默认的情况：空视图时，默认不显示button，只有手动设置{@link #mEmptyBtnText}且有值后才显示
 * 错误视图时，默认显示button，当手动设置为null时，则不显示
 */
public class MryEmptyView extends FrameLayout {

    public static final int STATUS_LOADING = 1;
    public static final int STATUS_LOAD_SUCCESS = 2;
    public static final int STATUS_LOAD_ERROR = 3;
    public static final int STATUS_EMPTY_DATA = 4;

    protected int mCurrentStatus;
    protected ViewGroup mWrapper;
    private RadialProgressView mProgressBar;
    private View mEmptyParent;
    private ImageView mIv;
    private MryTextView mTextView;
    private MryRoundButton mBtn;
    protected boolean mIsEmpty;

    private int mEmptyResId;
    private CharSequence mEmptyText;
    private CharSequence mEmptyBtnText;
    private int mErrorResId;
    private CharSequence mErrorText;
    private CharSequence mErrorBtnText;
    protected OnEmptyOrErrorClickListener mOEmptyClickListener;


    public MryEmptyView(@NonNull Context context) {
        this(context, null);
    }

    public MryEmptyView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MryEmptyView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    @SuppressLint("NewApi")
    protected void init(Context context) {
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        mProgressBar = new RadialProgressView(context);
        mProgressBar.setSize(AndroidUtilities.dp(28));
        mProgressBar.setProgressColor(Theme.getColor(Theme.key_chat_serviceText));
        mProgressBar.setBackgroundResource(R.drawable.system_loader);
        mProgressBar.getBackground().setColorFilter(Theme.colorFilter);
        addView(mProgressBar, LayoutHelper.createFrame(36, 36, Gravity.CENTER));

        mEmptyParent = new LinearLayout(context);
        ((LinearLayout) mEmptyParent).setOrientation(LinearLayout.VERTICAL);
        mEmptyParent.setPadding(AndroidUtilities.dp(40), 0, AndroidUtilities.dp(40), 0);

        mEmptyResId = R.mipmap.img_empty_default;
        mErrorResId = R.mipmap.img_emtpy_error_default;
        mEmptyText = LocaleController.getString("NoData", R.string.NoData);
        mErrorText = LocaleController.getString("LoadDataErrorDefault", R.string.LoadDataErrorDefault);
        mErrorBtnText = LocaleController.getString("ClickRetry", R.string.ClickRetry);

        mIv = new ImageView(context);
//        mIv.setImageResource(mEmptyResId);
        ((LinearLayout) mEmptyParent).addView(mIv, LayoutHelper.createLinear(100, 100, Gravity.CENTER));

        mTextView = new MryTextView(context);
        mTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText8));
//        mTextView.setText(mEmptyText);
        mTextView.setLineSpacing(AndroidUtilities.dp(5), 1f);
        mTextView.setGravity(Gravity.CENTER);
        ((LinearLayout) mEmptyParent).addView(mTextView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER,
                0, AndroidUtilities.dp(5), 0, 0));

        mBtn = new MryRoundButton(context);
        mBtn.setPrimaryRadiusAdjustBoundsStrokeStyle();
//        mBtn.setText(mErrorBtnText);
        ((LinearLayout) mEmptyParent).addView(mBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER,
                0, AndroidUtilities.dp(5), 0, 0));
        mEmptyParent.setVisibility(GONE);
        addView(mEmptyParent, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));
    }

    public MryEmptyView attach(@NonNull BaseFragment fragment) {
        attach((ViewGroup) fragment.getFragmentView());
        return this;
    }

    /**
     * attach一个ViewGroup，用于显示视图，最好是FrameLayout
     */
    public MryEmptyView attach(@NonNull ViewGroup viewGroup) {
        mWrapper = viewGroup;
        return this;
    }

    public void showLoading() {
        mIsEmpty = false;
        showStatus(STATUS_LOADING);
    }

    public void showContent() {
        mIsEmpty = false;
        showStatus(STATUS_LOAD_SUCCESS);
    }

    public void showEmpty() {
        mIsEmpty = true;
        showStatus(STATUS_EMPTY_DATA);
    }

    public void showError(CharSequence errorMsg) {
        mIsEmpty = false;
        setErrorText(errorMsg);
        showStatus(STATUS_LOAD_ERROR);
    }

    public void showErrorDefault() {
        mIsEmpty = false;
        setErrorBtnText(LocaleController.getString("ClickRetry", R.string.ClickRetry));
        setErrorText(LocaleController.getString("LoadDataErrorDefault", R.string.LoadDataErrorDefault));
        showStatus(STATUS_LOAD_ERROR);
    }

    public void showStatus(int status) {
        if (mCurrentStatus == status) {
            showViewByStatus(mCurrentStatus);
            return;
        }
        mCurrentStatus = status;
        AndroidUtilities.runOnUIThread(() -> {
            try {
                if (mWrapper != null) {
                    if (mWrapper.indexOfChild(this) < 0) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            this.setElevation(Float.MAX_VALUE);
                        }
                        ViewGroup.LayoutParams lp = getLayoutParams();
                        if (lp != null) {
                            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                            setLayoutParams(lp);
                        }
                        mWrapper.addView(this);
                    } else if (mWrapper.indexOfChild(this) != mWrapper.getChildCount() - 1) {
                        bringToFront();
                    } else if (STATUS_LOAD_SUCCESS == status) {
                        mWrapper.removeView(this);
                    }
                }
                showViewByStatus(mCurrentStatus);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    protected void showViewByStatus(int status) {
        AndroidUtilities.runOnUIThread(() -> {
            switch (status) {
                case STATUS_LOADING:
                    mEmptyParent.setVisibility(GONE);
                    mProgressBar.setVisibility(VISIBLE);
                    this.setVisibility(VISIBLE);
                    break;
                case STATUS_EMPTY_DATA:
                    mProgressBar.setVisibility(GONE);
                    if (mEmptyText == null) {
                        mTextView.setVisibility(GONE);
                    } else {
                        mTextView.setVisibility(VISIBLE);
                        mTextView.setText(mEmptyText);
                    }
                    if (mEmptyBtnText == null) {
                        mBtn.setVisibility(GONE);
                        if (mOEmptyClickListener != null) {
                            setOnClickListener(v -> {
                                if (mOEmptyClickListener != null) {
                                    mOEmptyClickListener.onEmptyViewButtonClick(true);
                                }
                            });
                        }
                    } else {
                        mBtn.setVisibility(VISIBLE);
                        mBtn.setText(mEmptyBtnText);
                        mBtn.setOnClickListener(v -> {
                            if (mOEmptyClickListener != null) {
                                mOEmptyClickListener.onEmptyViewButtonClick(true);
                            }
                        });
                    }
                    mEmptyParent.setVisibility(VISIBLE);
                    mIv.setImageResource(mEmptyResId);
                    this.setVisibility(VISIBLE);
                    break;
                case STATUS_LOAD_ERROR:
                    mProgressBar.setVisibility(GONE);
                    if (mErrorText == null) {
                        mTextView.setVisibility(GONE);
                    } else {
                        mTextView.setVisibility(VISIBLE);
                        mTextView.setText(mErrorText);
                    }
                    if (mErrorBtnText == null) {
                        mBtn.setVisibility(GONE);
                    } else {
                        mBtn.setVisibility(VISIBLE);
                        mBtn.setText(mErrorBtnText);
                        mBtn.setOnClickListener(v -> {
                            if (mOEmptyClickListener != null) {
                                mOEmptyClickListener.onEmptyViewButtonClick(false);
                            }
                        });
                    }
                    mEmptyParent.setVisibility(VISIBLE);
                    mIv.setVisibility(VISIBLE);
                    mIv.setImageResource(mErrorResId);
                    setOnClickListener(null);
                    this.setVisibility(VISIBLE);
                    break;
                case STATUS_LOAD_SUCCESS:
                    this.setVisibility(GONE);
                    break;
            }
        });
    }

    public void setEmptyResId(int emptyResId) {
        this.mEmptyResId = emptyResId;
    }

    public void setEmptyText(CharSequence emptyText) {
        this.mEmptyText = emptyText;
    }

    public void setErrorResId(int errorResId) {
        this.mErrorResId = errorResId;
    }

    public void setErrorText(CharSequence errorText) {
        this.mErrorText = errorText;
    }

    /**
     * 显示错误视图时，设置错误视图显示button的文字
     */
    public void setErrorBtnText(CharSequence errorBtnText) {
        this.mErrorBtnText = errorBtnText;
    }

    /**
     * 显示空视图时，设置空视图的是否显示button，不为null和空串的情况不显示，需要显示的，需要设置具体的值
     */
    public void setEmptyBtnText(CharSequence emptyBtnText) {
        this.mEmptyBtnText = emptyBtnText;
    }

    public void setOnEmptyClickListener(OnEmptyOrErrorClickListener onEmptyClickListener) {
        this.mOEmptyClickListener = onEmptyClickListener;
    }

    public MryTextView getTextView() {
        return mTextView;
    }

    public MryRoundButton getBtn() {
        return mBtn;
    }

    public int getCurrentStatus() {
        return mCurrentStatus;
    }

    /**
     * 视图button点击监听事件
     */
    public interface OnEmptyOrErrorClickListener {

        /**
         * @param isEmptyButton 是否为显示空视图时的button的点击  true：是   false：不是，为错误视图时button的点击事件
         * @return 是否拦截，true：拦截 父类不在做任何操作    false：不拦截，父类做它该做的操作
         */
        boolean onEmptyViewButtonClick(boolean isEmptyButton);
    }

}
