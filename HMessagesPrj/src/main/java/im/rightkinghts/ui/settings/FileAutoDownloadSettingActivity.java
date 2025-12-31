package im.rightkinghts.ui.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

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
 * @description: 文件自动下载设置
 */
public class FileAutoDownloadSettingActivity extends BaseFragment {
    private final static int SAVE_BUTTON = 1;
    private List<Boolean> mArrList;
    private long mSize = 0;
    private final MaxFileSizeCell[] sizeCell = new MaxFileSizeCell[1];
    private AutoDownloadSettingActivity.activityButtonClickListener mListener = null;
    private FrameLayout mFrameLayout = null;
    private MrySwitch mswitch_contact, mswitch_private_chat, mswitch_group_chat, mswitch_channel;


    public FileAutoDownloadSettingActivity(List<Boolean> arrList, long lsize, AutoDownloadSettingActivity.activityButtonClickListener listener) {
        mArrList = arrList;
        mSize = lsize;
        mListener = listener;
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("AutoDownloadFilesOn", R.string.AutoDownloadFilesOn));
        if (AndroidUtilities.isTablet()) {
            actionBar.setOccupyStatusBar(false);
        }
        actionBar.setAllowOverlayTitle(true);

        ActionBarMenu menu = actionBar.createMenu();
        menu.addRightItemView(SAVE_BUTTON, LocaleController.getString("Save", R.string.Save));

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_auto_download_file, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initView(context);
        initListener();
        return fragmentView;
    }

    private void initView(Context context) {
        mFrameLayout = fragmentView.findViewById(R.id.fl_container);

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

        sizeCell[0] = new MaxFileSizeCell(getParentActivity(), false) {
            @Override
            protected void didChangedSizeValue(int value) {

            }
        };
        sizeCell[0].setSize(mSize);
        mFrameLayout.addView(sizeCell[0], LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 50));
        mFrameLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));

        sizeCell[0].setText(LocaleController.getString("AutoDownloadMaxFileSize", R.string.AutoDownloadMaxFileSize));
        //checkCell[0].setTextAndCheck(LocaleController.getString("AutoDownloadPreloadMusic", R.string.AutoDownloadPreloadMusic), currentPreset.preloadMusic, false);
        //infoCell.setText(LocaleController.getString("AutoDownloadPreloadMusicInfo", R.string.AutoDownloadPreloadMusicInfo));

//        fragmentView.findViewById(R.id.tvAutoDownloadDocumentsGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvFileSizeLimitGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.dividerBottom).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));

        fragmentView.findViewById(R.id.rl_contact).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_private_chat).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_group_chat).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_channel).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
    }

    private void initListener() {

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
                if (id == SAVE_BUTTON) {
                    if (mListener != null)
                        mListener.onSaveBtnClick(mArrList, sizeCell[0].getSize(), false);
                    finishFragment();
                }
            }
        });

        fragmentView.findViewById(R.id.rl_contact).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_contact.setChecked(!mswitch_contact.isChecked(), true);
                mArrList.set(0, mswitch_contact.isChecked());
            }
        });

        fragmentView.findViewById(R.id.rl_private_chat).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_private_chat.setChecked(!mswitch_private_chat.isChecked(), true);
                mArrList.set(1, mswitch_private_chat.isChecked());
            }
        });

        fragmentView.findViewById(R.id.rl_group_chat).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_group_chat.setChecked(!mswitch_group_chat.isChecked(), true);
                mArrList.set(2, mswitch_group_chat.isChecked());
            }
        });

        fragmentView.findViewById(R.id.rl_channel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mswitch_channel.setChecked(!mswitch_channel.isChecked(), true);
                mArrList.set(3, mswitch_channel.isChecked());
            }
        });
    }


}
