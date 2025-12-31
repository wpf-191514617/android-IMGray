package im.rightkinghts.ui.settings;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.MaxFileSizeCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hviews.MrySwitch;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 视频自动下载设置
 */
public class VideoAutoDownloadSettingActivity extends BaseFragment {
    private final static int SAVE_BUTTON = 1;
    private TextView mTvTip, mTvPreload;
    private boolean mblnChecked;
    private MrySwitch mScPreload;
    private List<Boolean> mArrList;
    private final MaxFileSizeCell[] sizeCell = new MaxFileSizeCell[1];
    private long mSize = 0;
    private FrameLayout mFrameLayout = null;
    private AutoDownloadSettingActivity.activityButtonClickListener mListener = null;
    private MrySwitch mswitch_contact, mswitch_private_chat, mswitch_group_chat, mswitch_channel;
    private RelativeLayout mRlPreload;


    public VideoAutoDownloadSettingActivity(List<Boolean> arrList, long lsize, boolean blnChecked, AutoDownloadSettingActivity.activityButtonClickListener listener) {
        mArrList = arrList;
        mSize = lsize;
        mblnChecked = blnChecked;
        mListener = listener;
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("AutoDownloadVideosOn", R.string.AutoDownloadVideosOn));
        if (AndroidUtilities.isTablet()) {
            actionBar.setOccupyStatusBar(false);
        }
        actionBar.setAllowOverlayTitle(true);

        ActionBarMenu menu = actionBar.createMenu();
        menu.addRightItemView(SAVE_BUTTON, LocaleController.getString("Save", R.string.Save));

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_auto_download_video, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initView(context);
        initListener();
        return fragmentView;
    }

    private void initView(Context context) {
        mScPreload = fragmentView.findViewById(R.id.switch_preload);
        mTvTip = fragmentView.findViewById(R.id.tv_tip);
        mRlPreload = fragmentView.findViewById(R.id.rl_preload);
        mFrameLayout = fragmentView.findViewById(R.id.fl_container);
        mTvPreload = fragmentView.findViewById(R.id.tv_preload);

        mswitch_private_chat = fragmentView.findViewById(R.id.switch_private_chat);
        mswitch_contact = fragmentView.findViewById(R.id.switch_contact);
        mswitch_group_chat = fragmentView.findViewById(R.id.switch_group_chat);
        mswitch_channel = fragmentView.findViewById(R.id.switch_channel);
        if (mArrList != null) {
            for (int i = 0; i < mArrList.size(); i++) {
                switch (i) {
                    case 0:
                        mswitch_contact.setChecked(mArrList.get(i), true);
                        break;
                    case 1:
                        mswitch_private_chat.setChecked(mArrList.get(i), true);
                        break;
                    case 2:
                        mswitch_group_chat.setChecked(mArrList.get(i), true);
                        break;
                    case 3:
                        mswitch_channel.setChecked(mArrList.get(i), true);
                        break;
                }
            }
        }


        sizeCell[0] = new MaxFileSizeCell(getParentActivity()) {
            @Override
            protected void didChangedSizeValue(int value) {
                mTvTip.setText(LocaleController.formatString("AutoDownloadPreloadVideoInfo", R.string.AutoDownloadPreloadVideoInfo, AndroidUtilities.formatFileSize(value)));
                boolean enabled = value > 2 * 1024 * 1024;
                if (enabled != mRlPreload.isEnabled()) {
                    //mRlPreload.setEnabled(enabled);
                    preLoadEnabled(enabled);
                }
            }
        };
        sizeCell[0].setSize(mSize);
        mFrameLayout.addView(sizeCell[0], LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 50));
        mFrameLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));

        sizeCell[0].setText(LocaleController.getString("AutoDownloadMaxVideoSize", R.string.AutoDownloadMaxVideoSize));
        mScPreload.setChecked(mblnChecked, true);
        mTvTip.setText(LocaleController.formatString("AutoDownloadPreloadVideoInfo", R.string.AutoDownloadPreloadVideoInfo, AndroidUtilities.formatFileSize(mSize)));


        boolean hasAny = false;
        for (int b = 0; b < mArrList.size(); b++) {
            if (mArrList.get(b)) {
                hasAny = true;
                break;
            }
        }
        if (!hasAny) {
            sizeCell[0].setEnabled(hasAny, null);
            //mRlPreload.setEnabled(hasAny);
            preLoadEnabled(hasAny);
        }
        if (mSize <= 2 * 1024 * 1024) {
            //mRlPreload.setEnabled(false);
            preLoadEnabled(false);
        }

//        fragmentView.findViewById(R.id.tvAutoDownloadVideoGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvVideoSizeLimitGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tv_tip).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));

        fragmentView.findViewById(R.id.rl_contact).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_private_chat).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_group_chat).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_channel).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_preload).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
    }

    private void initListener() {
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }else if (id == SAVE_BUTTON) {
                    if (mListener != null) {
                        mListener.onSaveBtnClick(mArrList, sizeCell[0].getSize(), mScPreload.isChecked());
                    }
                    finishFragment();
                }
            }
        });

        fragmentView.findViewById(R.id.rl_contact).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_contact.setChecked(!mswitch_contact.isChecked(), true);
                mArrList.set(0, mswitch_contact.isChecked());
                processUpdate();
            }
        });

        fragmentView.findViewById(R.id.rl_private_chat).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_private_chat.setChecked(!mswitch_private_chat.isChecked(), true);
                mArrList.set(1, mswitch_private_chat.isChecked());
                processUpdate();
            }
        });

        fragmentView.findViewById(R.id.rl_group_chat).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_group_chat.setChecked(!mswitch_group_chat.isChecked(), true);
                mArrList.set(2, mswitch_group_chat.isChecked());
                processUpdate();
            }
        });

        fragmentView.findViewById(R.id.rl_channel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_channel.setChecked(!mswitch_channel.isChecked(), true);
                mArrList.set(3, mswitch_channel.isChecked());
                processUpdate();
            }
        });

        fragmentView.findViewById(R.id.rl_preload).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mScPreload.setChecked(!mScPreload.isChecked(), true);
            }
        });
    }

    private void processUpdate() {
        boolean hasAny = false;
        for (int b = 0; b < mArrList.size(); b++) {
            if (mArrList.get(b)) {
                hasAny = true;
                break;
            }
        }
        if (sizeCell[0].isEnabled() != hasAny) {
            ArrayList<Animator> animators = new ArrayList<>();
            sizeCell[0].setEnabled(hasAny, animators);
            if (sizeCell[0].getSize() > 2 * 1024 * 1024) {
                //checkCell[0].setEnabled(hasAny, animators);
                preLoadEnabled(hasAny);
            }
        }
    }

    public void preLoadEnabled(boolean value) {
        mTvPreload.setAlpha(value ? 1.0f : 0.5f);
        mScPreload.setAlpha(value ? 1.0f : 0.5f);
        //mScPreload.setEnabled(value);
        fragmentView.findViewById(R.id.rl_preload).setEnabled(value);
    }
}
