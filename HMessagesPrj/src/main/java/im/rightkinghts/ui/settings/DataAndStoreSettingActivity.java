package im.rightkinghts.ui.settings;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.DownloadController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.voip.VoIPController;
import im.rightkinghts.ui.ProxyListActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.voip.VoIPHelper;
import im.rightkinghts.ui.hviews.MrySwitch;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 数据存储
 */
public class DataAndStoreSettingActivity extends BaseFragment {

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        DownloadController.getInstance(currentAccount).loadAutoDownloadConfig(true);
        return true;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("DataSettings", R.string.DataSettings));
        if (AndroidUtilities.isTablet()) {
            actionBar.setOccupyStatusBar(false);
        }
        actionBar.setAllowOverlayTitle(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_data_and_store, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initView(context);
        initListener();
        return fragmentView;
    }

    @Override
    protected void onDialogDismiss(Dialog dialog) {
        DownloadController.getInstance(currentAccount).checkAutodownloadSettings();
    }

    @Override
    public void onResume() {
        super.onResume();
        initSettingState();
    }

    private void initView(Context context) {

//        fragmentView.findViewById(R.id.dividerTop).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvAutoDownloadDocumentsGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvAutoPlayGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvVoiceCallGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.dividerDisplayNameOnScreen).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvDisplayNameOnScreenContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvOtherGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvOtherGroupContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvConnectTypeGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.dividerBottom).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));

        fragmentView.findViewById(R.id.rl_store_number).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );

        fragmentView.findViewById(R.id.rl_network_number).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );

        fragmentView.findViewById(R.id.rl_use_mobile_network).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_use_wifi_network).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_reset_download_file).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_gif).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_videos).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_use_less_flow).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
    }

    private void initSettingState() {
        ((MrySwitch) fragmentView.findViewById(R.id.switch_gif)).setChecked(SharedConfig.autoplayGifs, true);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_videos)).setChecked(SharedConfig.autoplayVideo, true);

        DownloadController controller = DownloadController.getInstance(currentAccount);
        boolean blnEnable = !controller.lowPreset.equals(controller.getCurrentRoamingPreset()) || controller.lowPreset.isEnabled() != controller.roamingPreset.enabled ||
                !controller.mediumPreset.equals(controller.getCurrentMobilePreset()) || controller.mediumPreset.isEnabled() != controller.mobilePreset.enabled ||
                !controller.highPreset.equals(controller.getCurrentWiFiPreset()) || controller.highPreset.isEnabled() != controller.wifiPreset.enabled;
        fragmentView.findViewById(R.id.rl_reset_download_file).setEnabled(blnEnable);
        //((TextView)fragmentView.findViewById(R.id.tv_reset_download_file)).setTextColor(blnEnable==true? Color.rgb(34, 34, 34):Color.rgb(139, 141, 153));
        fragmentView.findViewById(R.id.tv_reset_download_file).setAlpha(blnEnable ? 1.0f : 0.5f);
        setAutoDownloadFileState(0);
        setAutoDownloadFileState(1);
        setUseLessFlowState();
    }

    private void setUseLessFlowState() {
        SharedPreferences preferences = MessagesController.getGlobalMainSettings();
        String value = null;
        switch (preferences.getInt("VoipDataSaving", VoIPHelper.getDataSavingDefault())) {
            case VoIPController.DATA_SAVING_NEVER:
                value = LocaleController.getString("UseLessDataNever", R.string.UseLessDataNever);
                break;
            case VoIPController.DATA_SAVING_MOBILE:
                value = LocaleController.getString("UseLessDataOnMobile", R.string.UseLessDataOnMobile);
                break;
            case VoIPController.DATA_SAVING_ROAMING:
                value = LocaleController.getString("UseLessDataOnRoaming", R.string.UseLessDataOnRoaming);
                break;
            case VoIPController.DATA_SAVING_ALWAYS:
                value = LocaleController.getString("UseLessDataAlways", R.string.UseLessDataAlways);
                break;
        }
        //textCell.setTextAndValue(LocaleController.getString("VoipUseLessData", R.string.VoipUseLessData), value, true);
        ((TextView) fragmentView.findViewById(R.id.tv_use_less_flow)).setText(value);
    }

    private void setAutoDownloadFileState(int iNetWorkType) {
        String text;
        StringBuilder builder = new StringBuilder();
        DownloadController.Preset preset;
        boolean enabled;
        if (iNetWorkType == 0) {
            text = LocaleController.getString("WhenUsingMobileData", R.string.WhenUsingMobileData);
            enabled = DownloadController.getInstance(currentAccount).mobilePreset.enabled;
            preset = DownloadController.getInstance(currentAccount).getCurrentMobilePreset();
        } else {
            text = LocaleController.getString("WhenConnectedOnWiFi", R.string.WhenConnectedOnWiFi);
            enabled = DownloadController.getInstance(currentAccount).wifiPreset.enabled;
            preset = DownloadController.getInstance(currentAccount).getCurrentWiFiPreset();
        }

        boolean photos = false;
        boolean videos = false;
        boolean files = false;
        int count = 0;
        for (int a = 0; a < preset.mask.length; a++) {
            if (!photos && (preset.mask[a] & DownloadController.AUTODOWNLOAD_TYPE_PHOTO) != 0) {
                photos = true;
                count++;
            }
            if (!videos && (preset.mask[a] & DownloadController.AUTODOWNLOAD_TYPE_VIDEO) != 0) {
                videos = true;
                count++;
            }
            if (!files && (preset.mask[a] & DownloadController.AUTODOWNLOAD_TYPE_DOCUMENT) != 0) {
                files = true;
                count++;
            }
        }
        if (preset.enabled && count != 0) {
            if (photos) {
                builder.append(LocaleController.getString("AutoDownloadPhotosOn", R.string.AutoDownloadPhotosOn));
            }
            if (videos) {
                if (builder.length() > 0) {
                    builder.append(", ");
                }
                builder.append(LocaleController.getString("AutoDownloadVideosOn", R.string.AutoDownloadVideosOn));
                builder.append(String.format(" (%1$s)", AndroidUtilities.formatFileSize(preset.sizes[DownloadController.typeToIndex(DownloadController.AUTODOWNLOAD_TYPE_VIDEO)], true)));
            }
            if (files) {
                if (builder.length() > 0) {
                    builder.append(", ");
                }
                builder.append(LocaleController.getString("AutoDownloadFilesOn", R.string.AutoDownloadFilesOn));
                builder.append(String.format(" (%1$s)", AndroidUtilities.formatFileSize(preset.sizes[DownloadController.typeToIndex(DownloadController.AUTODOWNLOAD_TYPE_DOCUMENT)], true)));
            }
        } else {
            builder.append(LocaleController.getString("NoMediaAutoDownload", R.string.NoMediaAutoDownload));
        }
        if (iNetWorkType == 0)
            ((TextView) fragmentView.findViewById(R.id.tv_mobile_content_tip)).setText(builder);
        else
            ((TextView) fragmentView.findViewById(R.id.tv_wifi_content_tip)).setText(builder);
        //checkCell.setTextAndValueAndCheck(text, builder, (photos || videos || files) && enabled, 0, true, true);
    }

    private void initListener() {
        fragmentView.findViewById(R.id.rl_store_number).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                presentFragment(new CacheControlSettingActivity());
            }
        });

        fragmentView.findViewById(R.id.rl_network_number).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //presentFragment(new DataUsageActivity());
                presentFragment(new DataUseStatisticsActivity());
            }
        });

        fragmentView.findViewById(R.id.rl_use_mobile_network).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //presentFragment(new DataAutoDownloadActivity(0));
                presentFragment(new AutoDownloadSettingActivity(0));
            }
        });

        fragmentView.findViewById(R.id.rl_use_wifi_network).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //presentFragment(new DataAutoDownloadActivity(1));
                presentFragment(new AutoDownloadSettingActivity(1));
            }
        });

        fragmentView.findViewById(R.id.rl_reset_download_file).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getParentActivity() == null || !view.isEnabled()) {
                    return;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle(LocaleController.getString("ResetAutomaticMediaDownloadAlertTitle", R.string.ResetAutomaticMediaDownloadAlertTitle));
                builder.setMessage(LocaleController.getString("ResetAutomaticMediaDownloadAlert", R.string.ResetAutomaticMediaDownloadAlert));
                builder.setPositiveButton(LocaleController.getString("Reset", R.string.Reset), (dialogInterface, i) -> {
                    DownloadController.Preset preset;
                    DownloadController.Preset defaultPreset;
                    String key;

                    SharedPreferences.Editor editor = MessagesController.getMainSettings(currentAccount).edit();
                    for (int a = 0; a < 3; a++) {
                        if (a == 0) {
                            preset = DownloadController.getInstance(currentAccount).mobilePreset;
                            defaultPreset = DownloadController.getInstance(currentAccount).mediumPreset;
                            key = "mobilePreset";
                        } else if (a == 1) {
                            preset = DownloadController.getInstance(currentAccount).wifiPreset;
                            defaultPreset = DownloadController.getInstance(currentAccount).highPreset;
                            key = "wifiPreset";
                        } else {
                            preset = DownloadController.getInstance(currentAccount).roamingPreset;
                            defaultPreset = DownloadController.getInstance(currentAccount).lowPreset;
                            key = "roamingPreset";
                        }
                        preset.set(defaultPreset);
                        preset.enabled = defaultPreset.isEnabled();
                        editor.putInt("currentMobilePreset", DownloadController.getInstance(currentAccount).currentMobilePreset = 3);
                        editor.putInt("currentWifiPreset", DownloadController.getInstance(currentAccount).currentWifiPreset = 3);
                        editor.putInt("currentRoamingPreset", DownloadController.getInstance(currentAccount).currentRoamingPreset = 3);
                        editor.putString(key, preset.toString());
                    }
                    editor.commit();
                    DownloadController.getInstance(currentAccount).checkAutodownloadSettings();
                    for (int a = 0; a < 3; a++) {
                        DownloadController.getInstance(currentAccount).savePresetToServer(a);
                    }
                    //listAdapter.notifyItemRangeChanged(mobileRow, 4);
                    initSettingState();
                });
                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                AlertDialog dialog = builder.create();
                showDialog(dialog);
                TextView button = (TextView) dialog.getButton(DialogInterface.BUTTON_POSITIVE);
                if (button != null) {
                    button.setTextColor(Theme.getColor(Theme.key_dialogTextRed2));
                }
            }
        });

        fragmentView.findViewById(R.id.rl_gif).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedConfig.toggleAutoplayGifs();
                ((MrySwitch) fragmentView.findViewById(R.id.switch_gif)).setChecked(SharedConfig.autoplayGifs, true);
            }
        });

        fragmentView.findViewById(R.id.rl_videos).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedConfig.toggleAutoplayVideo();
                ((MrySwitch) fragmentView.findViewById(R.id.switch_videos)).setChecked(SharedConfig.autoplayVideo, true);

            }
        });

        fragmentView.findViewById(R.id.rl_use_less_flow).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final SharedPreferences preferences = MessagesController.getGlobalMainSettings();
                int selected = 0;
                switch (preferences.getInt("VoipDataSaving", VoIPHelper.getDataSavingDefault())) {
                    case VoIPController.DATA_SAVING_NEVER:
                        selected = 0;
                        break;
                    case VoIPController.DATA_SAVING_ROAMING:
                        selected = 1;
                        break;
                    case VoIPController.DATA_SAVING_MOBILE:
                        selected = 2;
                        break;
                    case VoIPController.DATA_SAVING_ALWAYS:
                        selected = 3;
                        break;
                }
                presentFragment(new CallSettingActivity(selected, new CallSettingSelectedListener() {
                    @Override
                    public void onSeleted(int iSeled) {
                        int val = -1;
                        switch (iSeled) {
                            case 0:
                                val = VoIPController.DATA_SAVING_NEVER;
                                break;
                            case 1:
                                val = VoIPController.DATA_SAVING_ROAMING;
                                break;
                            case 2:
                                val = VoIPController.DATA_SAVING_MOBILE;
                                break;
                            case 3:
                                val = VoIPController.DATA_SAVING_ALWAYS;
                                break;
                        }
                        if (val != -1) {
                            preferences.edit().putInt("VoipDataSaving", val).commit();
                        }
                        initSettingState();
                    }
                }));
            }
        });

        fragmentView.findViewById(R.id.rl_proxy).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                presentFragment(new ProxyListActivity());
                //presentFragment(new ProxySettingActivity());
            }
        });

    }

    public interface CallSettingSelectedListener {
        void onSeleted(int iSeled);
    }
}
