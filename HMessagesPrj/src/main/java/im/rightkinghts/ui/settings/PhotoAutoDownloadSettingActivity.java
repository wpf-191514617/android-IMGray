package im.rightkinghts.ui.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.MrySwitch;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 图片自动下载设置
 */
public class PhotoAutoDownloadSettingActivity extends BaseFragment {
    private List<Boolean> mArrList;

    private MrySwitch mswitch_contact, mswitch_private_chat, mswitch_group_chat, mswitch_channel;

    private AutoDownloadSettingActivity.activityButtonClickListener mListener = null;

    private final static int SAVE_BUTTON = 1;


    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("AttachPhoto", R.string.AttachPhoto));
        if (AndroidUtilities.isTablet()) {
            actionBar.setOccupyStatusBar(false);
        }
        actionBar.setAllowOverlayTitle(true);

        ActionBarMenu menu = actionBar.createMenu();
        menu.addRightItemView(SAVE_BUTTON, LocaleController.getString("Save", R.string.Save));

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_auto_download_photo, null,false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initView(context);
        initListener();
        return fragmentView;
    }

    private void initListener(){
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                switch (id){
                    case -1:
                        finishFragment();
                        break;
                    case SAVE_BUTTON:
                        if(mListener != null){
                            mListener.onSaveBtnClick(mArrList, 0, false);
                        }
                        finishFragment();
                        break;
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

    private void initView(Context context){
        mswitch_private_chat = fragmentView.findViewById(R.id.switch_private_chat);
        mswitch_contact = fragmentView.findViewById(R.id.switch_contact);
        mswitch_group_chat = fragmentView.findViewById(R.id.switch_group_chat);
        mswitch_channel = fragmentView.findViewById(R.id.switch_channel);
        if(mArrList != null){
            for(int i = 0; i < mArrList.size(); i++){
                switch (i){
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

//        fragmentView.findViewById(R.id.tvAutoDownloadPicturesGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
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

    public PhotoAutoDownloadSettingActivity(List<Boolean> arrList, AutoDownloadSettingActivity.activityButtonClickListener listener){
        mArrList = arrList;
        mListener = listener;
    }
}
