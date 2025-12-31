package im.rightkinghts.ui.hui.adapter.pageAdapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/11/30 16:43
 * last-modify-date:  2019/11/30 16:43
 * description: adapter的加载更多视图
 */
public class AdapterLoadMoreView extends FrameLayout implements AdapterStateView {

    protected MryTextView tv;

    protected View progressBar;

    protected int mState = STATUS_DEFAULT;

    public AdapterLoadMoreView(@NonNull Context context) {
        this(context, null);
    }

    public AdapterLoadMoreView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AdapterLoadMoreView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    @SuppressLint("NewApi")
    protected void init(Context context) {

//        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
//        setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(70)));

        LinearLayout parent = new LinearLayout(context);
        parent.setOrientation(LinearLayout.HORIZONTAL);

        progressBar = new RadialProgressView(context);
        ((RadialProgressView) progressBar).setSize(AndroidUtilities.dp(20));
        ((RadialProgressView) progressBar).setProgressColor(Theme.getColor(Theme.key_actionBarTabActiveText));
        parent.addView(progressBar, LayoutHelper.createLinear(28, 28,
                Gravity.CENTER_VERTICAL, 0, 0, 3, 0));

        tv = new MryTextView(context);
        tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
        parent.addView(tv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_VERTICAL, 3, 0, 0, 0));

        addView(parent, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));

        reset();
    }

    @Override
    public Context getContexts() {
        return getContext();
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public void show() {
        updateState(mState);
    }

    @Override
    public void updateState(int state) {
        if (mState == state) return;
        mState = state;
        switch (state) {
            case STATUS_DEFAULT:
                reset();
                break;
            case STATUS_REFRESHING:
                break;
            case STATUS_REFRESH_FAILED:
                reset();
                break;
            case STATUS_LOADING_MORE:
                loadMoreStart();
                break;
            case STATUS_LOAD_MORE_FAILED:
                loadMoreFailed(LocaleController.getString("LoadDataErrorDefault", R.string.LoadDataErrorDefault));
                break;
            case STATUS_LOAD_MORE_COMMPLETED:
                loadMoreNoMoreData();
                break;
        }
    }

    @Override
    public int getState() {
        return mState;
    }

    @Override
    public void reset() {
        mState = STATUS_DEFAULT;
        post(() -> {
//            setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
            progressBar.setVisibility(GONE);
            tv.setText(LocaleController.getString("LoadMore", R.string.LoadMore));
            tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
        });
    }

    @Override
    public void loadMoreStart() {
        mState = STATUS_LOADING_MORE;
        post(() -> {
//            setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
            progressBar.setVisibility(VISIBLE);
            tv.setText(LocaleController.getString("Loading", R.string.Loading));
            tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
        });
    }

    @Override
    public void loadMoreFinish() {
        reset();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void loadMoreFailed(CharSequence failedReason) {
        mState = STATUS_LOAD_MORE_FAILED;
        post(() -> {
//            setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
            progressBar.setVisibility(GONE);
            tv.setText(failedReason + "");
            tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText5));
        });
    }

    @Override
    public void loadMoreNoMoreData() {
        mState = STATUS_LOAD_MORE_COMMPLETED;
        post(() -> {
//            setBackgroundColor(Theme.getColor(Theme.key_list_decorationBackground));
            progressBar.setVisibility(GONE);
            tv.setText(LocaleController.getString("LoadCompleted", R.string.LoadCompleted));
            tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
        });
    }
}
