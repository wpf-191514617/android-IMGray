package im.rightkinghts.ui.hui.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.ColorUtils;
import com.scwang.smartrefresh.layout.api.RefreshHeader;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.internal.InternalAbstract;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/11/10 12:01
 * @description:
 */

public class NormalRefreshHeader extends InternalAbstract implements RefreshHeader {

    private RadialProgressView progressBar;
    private MryTextView tvState;
    private ImageView arrowView;


    public NormalRefreshHeader(Context context) {
        this(context, null);
    }

    public NormalRefreshHeader(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public NormalRefreshHeader(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setGravity(Gravity.CENTER);
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);
        linearLayout.setMinimumHeight(AndroidUtilities.dp(60));
        addView(linearLayout, LayoutHelper.createRelative(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        FrameLayout frameLayout = new FrameLayout(context);
        linearLayout.addView(frameLayout);

        progressBar = new RadialProgressView(context);
        progressBar.setSize(AndroidUtilities.dp(15));
        progressBar.setStrokeWidth(1.5f);
//        if (Theme.getCurrentTheme().isLight()) {
            progressBar.setProgressColor(ColorUtils.getColor(R.color.color_FF2ECEFD));
//        } else {
//            progressBar.setProgressColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon));
//        }
        progressBar.setVisibility(GONE);
        frameLayout.addView(progressBar, LayoutHelper.createFrame(23, 23, Gravity.CENTER));

        arrowView = new ImageView(context);
        arrowView.setImageResource(R.mipmap.ic_pull_down_to_refresh);
        frameLayout.addView(arrowView, LayoutHelper.createFrame(20, 20, Gravity.CENTER));

        tvState = new MryTextView(context);
        tvState.setTextSize(13);
        tvState.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        linearLayout.addView(tvState, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 5, 0, 0, 0));
    }

    @Override
    public void onStartAnimator(@NonNull RefreshLayout refreshLayout, int height, int maxDragHeight) {
        super.onStartAnimator(refreshLayout, height, maxDragHeight);
    }

    @Override
    public int onFinish(@NonNull RefreshLayout layout, boolean success) {
        super.onFinish(layout, success);
        return 1500; //延迟500毫秒之后再弹回
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    @Override
    public void onStateChanged(@NonNull RefreshLayout refreshLayout, @NonNull RefreshState oldState, @NonNull RefreshState newState) {
        switch (newState) {
            case None:
            case PullDownToRefresh:
                arrowView.setVisibility(VISIBLE);
                progressBar.setVisibility(GONE);
                arrowView.animate().rotation(0);
                tvState.setText(LocaleController.getString(R.string.RefreshHeaderGameHallPullDownToRefresh));
                break;
            case ReleaseToRefresh:
                arrowView.animate().rotation(180);
                tvState.setText(LocaleController.getString(R.string.RefreshHeaderGameHallReleaseToRefresh));
//                ClickUtils.vibrate(20);
                break;
            case Refreshing:
            case RefreshReleased:
                arrowView.setVisibility(GONE);
                progressBar.setVisibility(VISIBLE);
                tvState.setText(LocaleController.getString(R.string.RefreshHeaderGameHallIsRefreshing));
                break;
            case PullDownCanceled:
            case RefreshFinish:
                arrowView.animate().rotation(0);
                break;
        }
    }

}
