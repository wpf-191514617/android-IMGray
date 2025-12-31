package im.rightkinghts.ui.settings;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import org.jetbrains.annotations.NotNull;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.StatsController;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 重置数据统计
 */
public class DataUseStatisticsActivity extends BaseFragment implements View.OnClickListener {
    private TextView mtvMobile, mtvWifi, mtvCurrent;
    private TextView mtvMsgSent, mtvMsgReceive, mtvPhotoSent, mtvPhotoReceive, mtvVideoSent, mtvVideoReceive, mtvFileSent, mtvFileReceive, mtvCAllSent, mtvCallReceive;
    private RelativeLayout mRlBack;
    private ImageView mIvBack;
    private LinearLayout tabContainer;
    private RelativeLayout mRlReset;

    @Override
    public View createView(Context context) {
        actionBar.setAddToContainer(false);
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_data_use_statistics, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initTitleBar();
        initView(context);
        return fragmentView;
    }

    private void initTitleBar() {
        FrameLayout flTitleBarContainer = fragmentView.findViewById(R.id.fl_title_bar_container);
        flTitleBarContainer.setBackground(defaultActionBarBackgroundDrawable);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) flTitleBarContainer.getLayoutParams();
        layoutParams.height = ActionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight;
        flTitleBarContainer.setLayoutParams(layoutParams);
        flTitleBarContainer.setPadding(0, AndroidUtilities.statusBarHeight, 0, 0);

        tabContainer = fragmentView.findViewById(R.id.tabContainer);
        mRlBack = fragmentView.findViewById(R.id.rl_back);
        mIvBack = fragmentView.findViewById(R.id.iv_back);
        mIvBack.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.MULTIPLY));
        mIvBack.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_actionBarDefaultSelector)));

        mtvMobile = fragmentView.findViewById(R.id.tv_moblie);
        mtvWifi = fragmentView.findViewById(R.id.tv_wifi);
        mtvCurrent = mtvMobile;
    }

    private void initView(Context context) {
        mtvMsgSent = fragmentView.findViewById(R.id.tv_msg_sent);
        mtvMsgReceive = fragmentView.findViewById(R.id.tv_msg_receive);
        mtvPhotoSent = fragmentView.findViewById(R.id.tv_photo_sent);
        mtvPhotoReceive = fragmentView.findViewById(R.id.tv_photo_receive);
        mtvVideoSent = fragmentView.findViewById(R.id.tv_video_sent);
        mtvVideoReceive = fragmentView.findViewById(R.id.tv_video_receive);
        mtvFileSent = fragmentView.findViewById(R.id.tv_file_sent);
        mtvFileReceive = fragmentView.findViewById(R.id.tv_file_receive);
        mtvCAllSent = fragmentView.findViewById(R.id.tv_call_sent);
        mtvCallReceive = fragmentView.findViewById(R.id.tv_call_receive);
        mRlReset = fragmentView.findViewById(R.id.rl_reset_download_file);

//        fragmentView.findViewById(R.id.tvMessageGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvPictureGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvVideoGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvAudioGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvDocumentsGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvCallGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.dividerResetDownloadDataSize).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.dividerBottom).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));


        Drawable topRroundDrawable = Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite));
        Drawable bottomRoundDrawable = Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite));
        fragmentView.findViewById(R.id.rl_store_number).setBackground(topRroundDrawable);
        fragmentView.findViewById(R.id.rl_network_number).setBackground(bottomRoundDrawable);
        fragmentView.findViewById(R.id.rl_photo_send).setBackground(topRroundDrawable);
        fragmentView.findViewById(R.id.rl_photo_recv).setBackground(bottomRoundDrawable);
        fragmentView.findViewById(R.id.rl_video_send).setBackground(topRroundDrawable);
        fragmentView.findViewById(R.id.rl_video_recv).setBackground(bottomRoundDrawable);
        fragmentView.findViewById(R.id.rl_file_send).setBackground(topRroundDrawable);
        fragmentView.findViewById(R.id.rl_file_recv).setBackground(bottomRoundDrawable);
        fragmentView.findViewById(R.id.rl_call_send).setBackground(topRroundDrawable);
        fragmentView.findViewById(R.id.rl_call_recv).setBackground(bottomRoundDrawable);


        fragmentView.findViewById(R.id.rl_reset_download_file).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );

        initListener();
        changeTabState(mtvCurrent);
    }

    private void initListener() {
        mtvMobile.setOnClickListener(this);
        mtvWifi.setOnClickListener(this);
        mRlBack.setOnClickListener(this);
        mRlReset.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_moblie:
                if (mtvCurrent.getId() != v.getId()) {
                    changeTabState(v);
                    mtvCurrent = mtvMobile;
                    initState();
                }
                break;
            case R.id.tv_wifi:
                if (mtvCurrent.getId() != v.getId()) {
                    changeTabState(v);
                    mtvCurrent = mtvWifi;
                    initState();
                }
                break;
            case R.id.rl_back:
                finishFragment();
                break;
            case R.id.rl_reset_download_file:
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle(LocaleController.getString("ResetStatisticsAlertTitle", R.string.ResetStatisticsAlertTitle));
                builder.setMessage(LocaleController.getString("ResetStatisticsAlert", R.string.ResetStatisticsAlert));
                builder.setPositiveButton(LocaleController.getString("Reset", R.string.Reset), (dialogInterface, i) -> {
                    int type = 0;
                    if (mtvCurrent == mtvWifi)
                        type = 1;
                    StatsController.getInstance(currentAccount).resetStats(type);
                    initState();
                });
                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                AlertDialog dialog = builder.create();
                showDialog(dialog);
                TextView button = (TextView) dialog.getButton(DialogInterface.BUTTON_POSITIVE);
                if (button != null) {
                    button.setTextColor(Theme.getColor(Theme.key_dialogTextRed2));
                }
                break;
        }
    }

    private void changeTabState(@NotNull View view) {
        if (view.getId() == mtvMobile.getId()) {
            if (tabContainer.getBackground() != null) {
                tabContainer.getBackground().setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText), PorterDuff.Mode.SRC_IN));
            }
            mtvMobile.setTextColor(Color.WHITE);
            mtvMobile.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), 0, Theme.getColor(Theme.key_windowBackgroundWhiteBlueText)));
            mtvWifi.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            mtvWifi.setBackground(Theme.createRoundRectDrawable(0, AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), Color.TRANSPARENT));
        } else {
            if (tabContainer.getBackground() != null) {
                tabContainer.getBackground().setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText), PorterDuff.Mode.SRC_IN));
            }
            mtvWifi.setTextColor(Color.WHITE);
            mtvWifi.setBackground(Theme.createRoundRectDrawable(0, AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhiteBlueText)));
            mtvMobile.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            mtvMobile.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), 0, Color.TRANSPARENT));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        initState();
    }

    private void initState() {
        int type = 0;
        if (mtvCurrent == mtvWifi)
            type = 1;

        mtvMsgSent.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getSentBytesCount(type, StatsController.TYPE_MESSAGES)));
        mtvMsgReceive.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getReceivedBytesCount(type, StatsController.TYPE_MESSAGES)));

        mtvPhotoSent.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getSentBytesCount(type, StatsController.TYPE_PHOTOS)));
        mtvPhotoReceive.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getReceivedBytesCount(type, StatsController.TYPE_PHOTOS)));

        mtvVideoSent.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getSentBytesCount(type, StatsController.TYPE_VIDEOS)));
        mtvVideoReceive.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getReceivedBytesCount(type, StatsController.TYPE_VIDEOS)));

        mtvFileSent.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getSentBytesCount(type, StatsController.TYPE_FILES)));
        mtvFileReceive.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getReceivedBytesCount(type, StatsController.TYPE_FILES)));

        mtvCAllSent.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getSentBytesCount(type, StatsController.TYPE_CALLS)));
        mtvCallReceive.setText(AndroidUtilities.formatFileSize(StatsController.getInstance(currentAccount).getReceivedBytesCount(type, StatsController.TYPE_CALLS)));
    }
}
