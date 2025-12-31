package im.rightkinghts.ui.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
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
 * @description: 语音通话设置
 */
public class CallSettingActivity extends BaseFragment {
    private ImageView mIvNever, mIvMobile, mIvAlways, mIvCurrent;
    private final static int SAVE_BUTTON = 1;
    private int miSelected;
    private DataAndStoreSettingActivity.CallSettingSelectedListener mListener = null;

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("VoipNotificationSettings", R.string.VoipNotificationSettings));
        if (AndroidUtilities.isTablet()) {
            actionBar.setOccupyStatusBar(false);
        }
        actionBar.setAllowOverlayTitle(true);
        ActionBarMenu menu = actionBar.createMenu();
        menu.addRightItemView(SAVE_BUTTON, LocaleController.getString("Save", R.string.Save));

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_call, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initView(context);
        initListener();
        return fragmentView;
    }

    public CallSettingActivity(int iSelected, DataAndStoreSettingActivity.CallSettingSelectedListener listener) {
        miSelected = iSelected;
        mListener = listener;
    }

    private void initView(Context context) {
        mIvNever = fragmentView.findViewById(R.id.iv_never);
        mIvMobile = fragmentView.findViewById(R.id.iv_mobile);
        mIvAlways = fragmentView.findViewById(R.id.iv_always);
        if (miSelected == 1) {

            miSelected = 0;
        }
        mIvNever.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_featuredStickers_addedIcon), PorterDuff.Mode.SRC_IN));
        mIvMobile.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_featuredStickers_addedIcon), PorterDuff.Mode.SRC_IN));
        mIvAlways.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_featuredStickers_addedIcon), PorterDuff.Mode.SRC_IN));
        switch (miSelected) {
            case 0:
                mIvCurrent = mIvNever;
                mIvNever.setImageDrawable(getParentActivity().getResources().getDrawable(R.mipmap.ic_selected));
                break;
            case 2:
                mIvCurrent = mIvMobile;
                mIvMobile.setImageDrawable(getParentActivity().getResources().getDrawable(R.mipmap.ic_selected));
                break;
            case 3:
                mIvCurrent = mIvAlways;
                mIvAlways.setImageDrawable(getParentActivity().getResources().getDrawable(R.mipmap.ic_selected));
                break;
        }

//        fragmentView.findViewById(R.id.dividerTop).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvUseLessMobileDataGroupContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));

        fragmentView.findViewById(R.id.rl_never).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_mobile).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_always).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );

    }

    private void initListener() {
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                switch (id) {
                    case -1:
                        finishFragment();
                        break;
                    case SAVE_BUTTON:
                        if (mListener != null) {
                            int iSeled = 0;
                            if (mIvCurrent == mIvNever)
                                iSeled = 0;
                            else if (mIvCurrent == mIvMobile)
                                iSeled = 2;
                            else
                                iSeled = 3;
                            mListener.onSeleted(iSeled);
                        }
                        finishFragment();
                        break;
                }
            }
        });

        fragmentView.findViewById(R.id.rl_never).setOnClickListener(view -> {
            if (mIvCurrent != mIvNever) {
                mIvNever.setImageDrawable(getParentActivity().getResources().getDrawable(R.mipmap.ic_selected));
                mIvCurrent.setImageDrawable(null);
                mIvCurrent = mIvNever;
            }
        });

        fragmentView.findViewById(R.id.rl_mobile).setOnClickListener(view -> {
            if (mIvCurrent != mIvMobile) {
                mIvMobile.setImageDrawable(getParentActivity().getResources().getDrawable(R.mipmap.ic_selected));
                mIvCurrent.setImageDrawable(null);
                mIvCurrent = mIvMobile;
            }
        });

        fragmentView.findViewById(R.id.rl_always).setOnClickListener(view -> {
            if (mIvCurrent != mIvAlways) {
                mIvAlways.setImageDrawable(getParentActivity().getResources().getDrawable(R.mipmap.ic_selected));
                mIvCurrent.setImageDrawable(null);
                mIvCurrent = mIvAlways;
            }
        });
    }
}
