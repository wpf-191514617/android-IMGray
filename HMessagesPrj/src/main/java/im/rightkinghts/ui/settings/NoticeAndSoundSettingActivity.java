package im.rightkinghts.ui.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.LongSparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Map;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationsController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.NotificationsSettingsActivity;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MrySwitch;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/30 15:21
 * last-modify-date:  2019/12/30 15:21
 * description: 通知和声音设置页面
 */
public class NoticeAndSoundSettingActivity extends BaseFragment {
    private boolean reseting = false;
    private ArrayList<NotificationsSettingsActivity.NotificationException> exceptionUsers = null;
    private ArrayList<NotificationsSettingsActivity.NotificationException> exceptionChats = null;
    private ArrayList<NotificationsSettingsActivity.NotificationException> exceptionChannels = null;

    @Override
    public boolean onFragmentCreate() {
        MessagesController.getInstance(currentAccount).loadSignUpNotificationsSettings();
        loadExceptions();
        return super.onFragmentCreate();
    }

    private void loadExceptions() {
        MessagesStorage.getInstance(currentAccount).getStorageQueue().postRunnable(() -> {
            ArrayList<NotificationsSettingsActivity.NotificationException> usersResult = new ArrayList<>();
            ArrayList<NotificationsSettingsActivity.NotificationException> chatsResult = new ArrayList<>();
            ArrayList<NotificationsSettingsActivity.NotificationException> channelsResult = new ArrayList<>();
            LongSparseArray<NotificationsSettingsActivity.NotificationException> waitingForLoadExceptions = new LongSparseArray<>();

            ArrayList<Integer> usersToLoad = new ArrayList<>();
            ArrayList<Integer> chatsToLoad = new ArrayList<>();
            ArrayList<Integer> encryptedChatsToLoad = new ArrayList<>();

            ArrayList<TLRPC.User> users = new ArrayList<>();
            ArrayList<TLRPC.Chat> chats = new ArrayList<>();
            ArrayList<TLRPC.EncryptedChat> encryptedChats = new ArrayList<>();
            int selfId = UserConfig.getInstance(currentAccount).clientUserId;

            SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
            Map<String, ?> values = preferences.getAll();
            for (Map.Entry<String, ?> entry : values.entrySet()) {
                String key = entry.getKey();
                if (key.startsWith("notify2_")) {
                    key = key.replace("notify2_", "");

                    long did = Utilities.parseLong(key);
                    if (did != 0 && did != selfId) {
                        NotificationsSettingsActivity.NotificationException exception = new NotificationsSettingsActivity.NotificationException();
                        exception.did = did;
                        exception.hasCustom = preferences.getBoolean("custom_" + did, false);
                        exception.notify = (Integer) entry.getValue();
                        if (exception.notify != 0) {
                            Integer time = (Integer) values.get("notifyuntil_" + key);
                            if (time != null) {
                                exception.muteUntil = time;
                            }
                        }

                        int lower_id = (int) did;
                        int high_id = (int) (did << 32);
                        if (lower_id != 0) {
                            if (lower_id > 0) {
                                TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(lower_id);
                                if (user == null) {
                                    usersToLoad.add(lower_id);
                                    waitingForLoadExceptions.put(did, exception);
                                } else if (user.deleted) {
                                    continue;
                                }
                                usersResult.add(exception);
                            } else {
                                TLRPC.Chat chat = MessagesController.getInstance(currentAccount).getChat(-lower_id);
                                if (chat == null) {
                                    chatsToLoad.add(-lower_id);
                                    waitingForLoadExceptions.put(did, exception);
                                    continue;
                                } else if (chat.left || chat.kicked || chat.migrated_to != null) {
                                    continue;
                                }
                                if (ChatObject.isChannel(chat) && !chat.megagroup) {
                                    channelsResult.add(exception);
                                } else {
                                    chatsResult.add(exception);
                                }
                            }
                        } else if (high_id != 0) {
                            TLRPC.EncryptedChat encryptedChat = MessagesController.getInstance(currentAccount).getEncryptedChat(high_id);
                            if (encryptedChat == null) {
                                encryptedChatsToLoad.add(high_id);
                                waitingForLoadExceptions.put(did, exception);
                            } else {
                                TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(encryptedChat.user_id);
                                if (user == null) {
                                    usersToLoad.add(encryptedChat.user_id);
                                    waitingForLoadExceptions.put(encryptedChat.user_id, exception);
                                } else if (user.deleted) {
                                    continue;
                                }
                            }
                            usersResult.add(exception);
                        }
                    }
                }
            }
            if (waitingForLoadExceptions.size() != 0) {
                try {
                    if (!encryptedChatsToLoad.isEmpty()) {
                        MessagesStorage.getInstance(currentAccount).getEncryptedChatsInternal(TextUtils.join(",", encryptedChatsToLoad), encryptedChats, usersToLoad);
                    }
                    if (!usersToLoad.isEmpty()) {
                        MessagesStorage.getInstance(currentAccount).getUsersInternal(TextUtils.join(",", usersToLoad), users);
                    }
                    if (!chatsToLoad.isEmpty()) {
                        MessagesStorage.getInstance(currentAccount).getChatsInternal(TextUtils.join(",", chatsToLoad), chats);
                    }
                } catch (Exception e) {
                    FileLog.e(e);
                }
                for (int a = 0, size = chats.size(); a < size; a++) {
                    TLRPC.Chat chat = chats.get(a);
                    if (chat.left || chat.kicked || chat.migrated_to != null) {
                        continue;
                    }
                    NotificationsSettingsActivity.NotificationException exception = waitingForLoadExceptions.get(-chat.id);
                    waitingForLoadExceptions.remove(-chat.id);

                    if (exception != null) {
                        if (ChatObject.isChannel(chat) && !chat.megagroup) {
                            channelsResult.add(exception);
                        } else {
                            chatsResult.add(exception);
                        }
                    }
                }
                for (int a = 0, size = users.size(); a < size; a++) {
                    TLRPC.User user = users.get(a);
                    if (user.deleted) {
                        continue;
                    }
                    waitingForLoadExceptions.remove(user.id);
                }
                for (int a = 0, size = encryptedChats.size(); a < size; a++) {
                    TLRPC.EncryptedChat encryptedChat = encryptedChats.get(a);
                    waitingForLoadExceptions.remove(((long) encryptedChat.id) << 32);
                }
                for (int a = 0, size = waitingForLoadExceptions.size(); a < size; a++) {
                    long did = waitingForLoadExceptions.keyAt(a);
                    if ((int) did < 0) {
                        chatsResult.remove(waitingForLoadExceptions.valueAt(a));
                        channelsResult.remove(waitingForLoadExceptions.valueAt(a));
                    } else {
                        usersResult.remove(waitingForLoadExceptions.valueAt(a));
                    }
                }
            }
            AndroidUtilities.runOnUIThread(() -> {
                MessagesController.getInstance(currentAccount).putUsers(users, true);
                MessagesController.getInstance(currentAccount).putChats(chats, true);
                MessagesController.getInstance(currentAccount).putEncryptedChats(encryptedChats, true);
                exceptionUsers = usersResult;
                exceptionChats = chatsResult;
                exceptionChannels = channelsResult;
            });
        });
    }

    @Override
    public View createView(Context context) {
        actionBar.setTitle(LocaleController.getString("Notifications", R.string.Notifications));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_notice, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initView(context);
        initGlobalSetting();
        initListener();
        //setColors();
        return fragmentView;
    }

    private void initView(Context context) {
//        fragmentView.findViewById(R.id.tvNoticeNotificationGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvNoticeNotificationGroupContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvGroupNotificationGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvGroupNotificationGroupContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvChannelNotificationGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvChannelNotificationGroupContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvInnerAppNotificationGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.rl_show_name_in_lock_divider).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvShowMeInLockTitleGroupDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvUnreadMessageNotificationGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvUnreadMessageNotificationGroupContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvNewContractNotificationGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvResetAllNotificationGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));

        fragmentView.findViewById(R.id.rl_show_notice).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_preview_message).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_sound).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_group_show_notice).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_group_preview_message).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_group_sound).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_channel_show_notice).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_channel_preview_message).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_channel_sound).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_app_show_notice).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_app_shake_notice).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_app_preview_notice).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_include_closed_dialog).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_msg_count_statistics).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_new_contacter_add).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_reset).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
    }

    private void initListener() {
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(final int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        (fragmentView.findViewById(R.id.rl_show_notice)).setOnClickListener(view -> {
            boolean enabled = false;
            enabled = getNotificationsController().isGlobalNotificationsEnabled(NotificationsController.TYPE_PRIVATE);

            if (!enabled) {
                getNotificationsController().setGlobalNotificationsEnabled(NotificationsController.TYPE_PRIVATE, 0);
                ((MrySwitch) fragmentView.findViewById(R.id.switch_show)).setChecked(!enabled, true);
                setPrivateSettingEnabled(((MrySwitch) fragmentView.findViewById(R.id.switch_show)).isChecked());
            } else {
                AlertsCreator.showCustomNotificationsDialog(NoticeAndSoundSettingActivity.this, 0, NotificationsController.TYPE_PRIVATE, exceptionUsers, currentAccount, param -> {
                    ((MrySwitch) fragmentView.findViewById(R.id.switch_show)).setChecked(getNotificationsController().isGlobalNotificationsEnabled(NotificationsController.TYPE_PRIVATE), true);
                    setPrivateSettingEnabled(((MrySwitch) fragmentView.findViewById(R.id.switch_show)).isChecked());
                });
            }
        });

        (fragmentView.findViewById(R.id.rl_preview_message)).setOnClickListener(view -> {
            boolean enabled = false;
            if (!view.isEnabled()) {
                return;
            }
            SharedPreferences preferences = getNotificationsSettings();
            SharedPreferences.Editor editor = preferences.edit();
            enabled = preferences.getBoolean("EnablePreviewAll", true);
            editor.putBoolean("EnablePreviewAll", !enabled);

            editor.commit();
            getNotificationsController().updateServerNotificationsSettings(NotificationsController.TYPE_PRIVATE);
            ((MrySwitch) fragmentView.findViewById(R.id.switch_preview_message)).setChecked(!enabled, true);
        });

        (fragmentView.findViewById(R.id.rl_sound)).setOnClickListener(view -> {
            if (!view.isEnabled()) {
                return;
            }
            try {
                SharedPreferences preferences = getNotificationsSettings();
                Intent tmpIntent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
                Uri currentSound = null;

                String defaultPath = null;
                Uri defaultUri = Settings.System.DEFAULT_NOTIFICATION_URI;
                if (defaultUri != null) {
                    defaultPath = defaultUri.getPath();
                }

                String path;
                path = preferences.getString("GlobalSoundPath", defaultPath);

                if (path != null && !path.equals("NoSound")) {
                    if (path.equals(defaultPath)) {
                        currentSound = defaultUri;
                    } else {
                        currentSound = Uri.parse(path);
                    }
                }

                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentSound);
                startActivityForResult(tmpIntent, 1);
            } catch (Exception e) {
                FileLog.e(e);
            }
        });

        fragmentView.findViewById(R.id.rl_group_show_notice).setOnClickListener(view -> {
            boolean enabled = false;
            enabled = getNotificationsController().isGlobalNotificationsEnabled(NotificationsController.TYPE_GROUP);

            if (!enabled) {
                getNotificationsController().setGlobalNotificationsEnabled(NotificationsController.TYPE_GROUP, 0);
                ((MrySwitch) fragmentView.findViewById(R.id.switch_group_show)).setChecked(!enabled, true);
                setGroupSettingEnabled(((MrySwitch) fragmentView.findViewById(R.id.switch_group_show)).isChecked());
            } else {
                AlertsCreator.showCustomNotificationsDialog(NoticeAndSoundSettingActivity.this, 0, NotificationsController.TYPE_GROUP, exceptionChats, currentAccount, param -> {
                    ((MrySwitch) fragmentView.findViewById(R.id.switch_group_show)).setChecked(getNotificationsController().isGlobalNotificationsEnabled(NotificationsController.TYPE_GROUP), true);
                    setGroupSettingEnabled(((MrySwitch) fragmentView.findViewById(R.id.switch_group_show)).isChecked());
                });
            }
        });

        fragmentView.findViewById(R.id.rl_group_preview_message).setOnClickListener(view -> {
            if (!view.isEnabled()) {
                return;
            }
            boolean enabled = false;
            SharedPreferences preferences = getNotificationsSettings();
            SharedPreferences.Editor editor = preferences.edit();
            enabled = preferences.getBoolean("EnablePreviewGroup", true);
            editor.putBoolean("EnablePreviewGroup", !enabled);
            editor.commit();
            getNotificationsController().updateServerNotificationsSettings(NotificationsController.TYPE_GROUP);
            ((MrySwitch) fragmentView.findViewById(R.id.switch_group_preview_message)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_group_sound).setOnClickListener(view -> {
            if (!view.isEnabled()) {
                return;
            }
            try {
                SharedPreferences preferences = getNotificationsSettings();
                Intent tmpIntent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
                Uri currentSound = null;

                String defaultPath = null;
                Uri defaultUri = Settings.System.DEFAULT_NOTIFICATION_URI;
                if (defaultUri != null) {
                    defaultPath = defaultUri.getPath();
                }
                String path;
                path = preferences.getString("GroupSoundPath", defaultPath);
                if (path != null && !path.equals("NoSound")) {
                    if (path.equals(defaultPath)) {
                        currentSound = defaultUri;
                    } else {
                        currentSound = Uri.parse(path);
                    }
                }
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentSound);
                startActivityForResult(tmpIntent, 0);
            } catch (Exception e) {
                FileLog.e(e);
            }
        });

        fragmentView.findViewById(R.id.rl_channel_show_notice).setOnClickListener(view -> {
            boolean enabled = false;
            enabled = getNotificationsController().isGlobalNotificationsEnabled(NotificationsController.TYPE_CHANNEL);
            if (!enabled) {
                getNotificationsController().setGlobalNotificationsEnabled(NotificationsController.TYPE_CHANNEL, 0);
                ((MrySwitch) fragmentView.findViewById(R.id.switch_channel_show)).setChecked(!enabled, true);
                setChannelSettingEnabled(((MrySwitch) fragmentView.findViewById(R.id.switch_channel_show)).isChecked());
            } else {
                AlertsCreator.showCustomNotificationsDialog(NoticeAndSoundSettingActivity.this, 0, 2, exceptionChannels, currentAccount, param -> {
                    ((MrySwitch) fragmentView.findViewById(R.id.switch_channel_show)).setChecked(getNotificationsController().isGlobalNotificationsEnabled(2), true);
                    setChannelSettingEnabled(((MrySwitch) fragmentView.findViewById(R.id.switch_channel_show)).isChecked());
                });
            }
        });

        fragmentView.findViewById(R.id.rl_channel_preview_message).setOnClickListener(view -> {
            if (!view.isEnabled()) {
                return;
            }
            boolean enabled = false;
            SharedPreferences preferences = getNotificationsSettings();
            SharedPreferences.Editor editor = preferences.edit();
            enabled = preferences.getBoolean("EnablePreviewChannel", true);
            editor.putBoolean("EnablePreviewChannel", !enabled);
            editor.commit();
            getNotificationsController().updateServerNotificationsSettings(NotificationsController.TYPE_CHANNEL);
            ((MrySwitch) fragmentView.findViewById(R.id.switch_channel_preview_message)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_channel_sound).setOnClickListener(view -> {
            if (!view.isEnabled()) {
                return;
            }
            try {
                SharedPreferences preferences = getNotificationsSettings();
                Intent tmpIntent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true);
                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
                Uri currentSound = null;

                String defaultPath = null;
                Uri defaultUri = Settings.System.DEFAULT_NOTIFICATION_URI;
                if (defaultUri != null) {
                    defaultPath = defaultUri.getPath();
                }

                String path;
                path = preferences.getString("ChannelSoundPath", defaultPath);
                if (path != null && !path.equals("NoSound")) {
                    if (path.equals(defaultPath)) {
                        currentSound = defaultUri;
                    } else {
                        currentSound = Uri.parse(path);
                    }
                }

                tmpIntent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentSound);
                startActivityForResult(tmpIntent, 2);
            } catch (Exception e) {
                FileLog.e(e);
            }
        });

        fragmentView.findViewById(R.id.rl_app_show_notice).setOnClickListener(view -> {
            boolean enabled = false;
            SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
            SharedPreferences.Editor editor = preferences.edit();
            enabled = preferences.getBoolean("EnableInAppSounds", true);
            editor.putBoolean("EnableInAppSounds", !enabled);
            editor.commit();
            ((MrySwitch) fragmentView.findViewById(R.id.switch_app_show)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_app_shake_notice).setOnClickListener(view -> {
            boolean enabled = false;
            SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
            SharedPreferences.Editor editor = preferences.edit();
            enabled = preferences.getBoolean("EnableInAppVibrate", true);
            editor.putBoolean("EnableInAppVibrate", !enabled);
            editor.commit();
            ((MrySwitch) fragmentView.findViewById(R.id.switch_app_shake)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_app_preview_notice).setOnClickListener(view -> {
            boolean enabled = false;
            SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
            SharedPreferences.Editor editor = preferences.edit();
            enabled = preferences.getBoolean("EnableInAppPreview", true);
            editor.putBoolean("EnableInAppPreview", !enabled);
            editor.commit();
            ((MrySwitch) fragmentView.findViewById(R.id.switch_app_preview_notice)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_include_closed_dialog).setOnClickListener(view -> {
            boolean enabled = false;
            SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
            SharedPreferences.Editor editor = preferences.edit();
            enabled = NotificationsController.getInstance(currentAccount).showBadgeMuted;
            NotificationsController.getInstance(currentAccount).showBadgeMuted = !enabled;
            editor.putBoolean("badgeNumberMuted", NotificationsController.getInstance(currentAccount).showBadgeMuted);
            editor.commit();
            NotificationsController.getInstance(currentAccount).updateBadge();
            ((MrySwitch) fragmentView.findViewById(R.id.switch_include_closed_dialog)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_msg_count_statistics).setOnClickListener(view -> {
            boolean enabled = false;
            SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
            SharedPreferences.Editor editor = preferences.edit();
            enabled = NotificationsController.getInstance(currentAccount).showBadgeMessages;
            NotificationsController.getInstance(currentAccount).showBadgeMessages = !enabled;
            editor.putBoolean("badgeNumberMessages", NotificationsController.getInstance(currentAccount).showBadgeMessages);
            editor.commit();
            NotificationsController.getInstance(currentAccount).updateBadge();
            ((MrySwitch) fragmentView.findViewById(R.id.switch_msg_count_statistics)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_new_contacter_add).setOnClickListener(view -> {
            boolean enabled = false;
            SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
            SharedPreferences.Editor editor = preferences.edit();
            enabled = preferences.getBoolean("EnableContactJoined", true);
            MessagesController.getInstance(currentAccount).enableJoined = !enabled;
            editor.putBoolean("EnableContactJoined", !enabled);
            editor.commit();
            TLRPC.TL_account_setContactSignUpNotification req = new TLRPC.TL_account_setContactSignUpNotification();
            req.silent = enabled;
            ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {

            });
            ((MrySwitch) fragmentView.findViewById(R.id.switch_new_contacter_add)).setChecked(!enabled, true);
        });

        fragmentView.findViewById(R.id.rl_reset).setOnClickListener(view -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setMessage(LocaleController.getString("ResetNotificationsAlert", R.string.ResetNotificationsAlert));
            builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
            builder.setPositiveButton(LocaleController.getString("Reset", R.string.Reset), (dialogInterface, i) -> {
                if (reseting) {
                    return;
                }
                reseting = true;
                TLRPC.TL_account_resetNotifySettings req = new TLRPC.TL_account_resetNotifySettings();
                ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                    MessagesController.getInstance(currentAccount).enableJoined = true;
                    reseting = false;
                    SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.clear();
                    editor.commit();
                    exceptionChats.clear();
                    exceptionUsers.clear();
                    initGlobalSetting();
                    if (getParentActivity() != null) {
                        ToastUtils.show(R.string.ResetNotificationsText);
                    }
                }));
            });
            builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
            showDialog(builder.create());
        });
    }

    private void initGlobalSetting() {
        StringBuilder builder = new StringBuilder();
        int offUntil;
        SharedPreferences preferences = getNotificationsSettings();
        offUntil = preferences.getInt("EnableAll2", 0);

        int currentTime = getConnectionsManager().getCurrentTime();
        boolean enabled;
        if (enabled = offUntil < currentTime) {
            builder.append(LocaleController.getString("NotificationsOn", R.string.NotificationsOn));
        } else if (offUntil - 60 * 60 * 24 * 365 >= currentTime) {
            builder.append(LocaleController.getString("NotificationsOff", R.string.NotificationsOff));
        } else {
            builder.append(LocaleController.formatString("NotificationsOffUntil", R.string.NotificationsOffUntil, LocaleController.stringForMessageListDate(offUntil)));
        }
        ((MrySwitch) fragmentView.findViewById(R.id.switch_show)).setChecked(enabled, true);
        setPrivateSettingEnabled(enabled);

        enabled = preferences.getBoolean("EnablePreviewAll", true);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_preview_message)).setChecked(enabled, true);

        String value;
        value = preferences.getString("GlobalSound", LocaleController.getString("SoundDefault", R.string.SoundDefault));
        if (value.equals("NoSound")) {
            value = LocaleController.getString("NoSound", R.string.NoSound);
        }
        ((TextView) fragmentView.findViewById(R.id.tv_sound_type)).setText(value);

        initGroupSetting();
        initChannelSetting();
        initOtherSetting();
    }

    private void initGroupSetting() {
        StringBuilder builder = new StringBuilder();
        int offUntil;
        SharedPreferences preferences = getNotificationsSettings();
        offUntil = preferences.getInt("EnableGroup2", 0);

        int currentTime = getConnectionsManager().getCurrentTime();
        boolean enabled;
        if (enabled = offUntil < currentTime) {
            builder.append(LocaleController.getString("NotificationsOn", R.string.NotificationsOn));
        } else if (offUntil - 60 * 60 * 24 * 365 >= currentTime) {
            builder.append(LocaleController.getString("NotificationsOff", R.string.NotificationsOff));
        } else {
            builder.append(LocaleController.formatString("NotificationsOffUntil", R.string.NotificationsOffUntil, LocaleController.stringForMessageListDate(offUntil)));
        }
        ((MrySwitch) fragmentView.findViewById(R.id.switch_group_show)).setChecked(enabled, true);
        setGroupSettingEnabled(enabled);

        enabled = preferences.getBoolean("EnablePreviewGroup", true);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_group_preview_message)).setChecked(enabled, true);

        String value;
        value = preferences.getString("GroupSound", LocaleController.getString("SoundDefault", R.string.SoundDefault));
        if (value.equals("NoSound")) {
            value = LocaleController.getString("NoSound", R.string.NoSound);
        }
        ((TextView) fragmentView.findViewById(R.id.tv_group_sound_type)).setText(value);

    }

    private void initChannelSetting() {
        StringBuilder builder = new StringBuilder();
        int offUntil;
        SharedPreferences preferences = getNotificationsSettings();
        offUntil = preferences.getInt("EnableChannel2", 0);

        int currentTime = getConnectionsManager().getCurrentTime();
        boolean enabled;
        if (enabled = offUntil < currentTime) {
            builder.append(LocaleController.getString("NotificationsOn", R.string.NotificationsOn));
        } else if (offUntil - 60 * 60 * 24 * 365 >= currentTime) {
            builder.append(LocaleController.getString("NotificationsOff", R.string.NotificationsOff));
        } else {
            builder.append(LocaleController.formatString("NotificationsOffUntil", R.string.NotificationsOffUntil, LocaleController.stringForMessageListDate(offUntil)));
        }
        ((MrySwitch) fragmentView.findViewById(R.id.switch_channel_show)).setChecked(enabled, true);
        setChannelSettingEnabled(enabled);

        enabled = preferences.getBoolean("EnablePreviewChannel", true);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_channel_preview_message)).setChecked(enabled, true);

        String value;
        value = preferences.getString("ChannelSound", LocaleController.getString("SoundDefault", R.string.SoundDefault));
        if (value.equals("NoSound")) {
            value = LocaleController.getString("NoSound", R.string.NoSound);
        }
        ((TextView) fragmentView.findViewById(R.id.tv_channel_sound_type)).setText(value);
    }

    private void initOtherSetting() {
        //应用内通知设置初始化
        SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_app_show)).setChecked(preferences.getBoolean("EnableInAppSounds", true), true);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_app_shake)).setChecked(preferences.getBoolean("EnableInAppVibrate", true), true);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_app_preview_notice)).setChecked(preferences.getBoolean("EnableInAppPreview", true), true);

        //未读消息数量提示设置初始化
        ((MrySwitch) fragmentView.findViewById(R.id.switch_include_closed_dialog)).setChecked(NotificationsController.getInstance(currentAccount).showBadgeMuted, true);
        ((MrySwitch) fragmentView.findViewById(R.id.switch_msg_count_statistics)).setChecked(NotificationsController.getInstance(currentAccount).showBadgeMessages, true);

        //联系人加入设置初始化
        ((MrySwitch) fragmentView.findViewById(R.id.switch_new_contacter_add)).setChecked(preferences.getBoolean("EnableContactJoined", true), true);
    }


    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (resultCode == Activity.RESULT_OK) {
            Uri ringtone = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
            String name = null;
            if (ringtone != null) {
                Ringtone rng = RingtoneManager.getRingtone(getParentActivity(), ringtone);
                if (rng != null) {
                    if (ringtone.equals(Settings.System.DEFAULT_NOTIFICATION_URI)) {
                        name = LocaleController.getString("SoundDefault", R.string.SoundDefault);
                    } else {
                        name = rng.getTitle(getParentActivity());
                    }
                    rng.stop();
                }
            }

            SharedPreferences preferences = getNotificationsSettings();
            SharedPreferences.Editor editor = preferences.edit();
            if (requestCode == NotificationsController.TYPE_PRIVATE) {
                if (name != null && ringtone != null) {
                    editor.putString("GlobalSound", name);
                    editor.putString("GlobalSoundPath", ringtone.toString());
                } else {
                    editor.putString("GlobalSound", "NoSound");
                    editor.putString("GlobalSoundPath", "NoSound");
                }
                ((TextView) fragmentView.findViewById(R.id.tv_sound_type)).setText(name == null ? LocaleController.getString("NoSound", R.string.NoSound) : name);
            } else if (requestCode == NotificationsController.TYPE_GROUP) {
                if (name != null && ringtone != null) {
                    editor.putString("GroupSound", name);
                    editor.putString("GroupSoundPath", ringtone.toString());
                } else {
                    editor.putString("GroupSound", "NoSound");
                    editor.putString("GroupSoundPath", "NoSound");
                }
                ((TextView) fragmentView.findViewById(R.id.tv_group_sound_type)).setText(name == null ? LocaleController.getString("NoSound", R.string.NoSound) : name);
            } else if (requestCode == NotificationsController.TYPE_CHANNEL) {
                if (name != null && ringtone != null) {
                    editor.putString("ChannelSound", name);
                    editor.putString("ChannelSoundPath", ringtone.toString());
                } else {
                    editor.putString("ChannelSound", "NoSound");
                    editor.putString("ChannelSoundPath", "NoSound");
                }
                ((TextView) fragmentView.findViewById(R.id.tv_channel_sound_type)).setText(name == null ? LocaleController.getString("NoSound", R.string.NoSound) : name);
            }
            editor.commit();
            getNotificationsController().updateServerNotificationsSettings(requestCode);
        }
    }

    private void setGroupSettingEnabled(boolean blnEnable) {
        fragmentView.findViewById(R.id.tv_group_preview_message).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.switch_group_preview_message).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.tv_group_sound).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.tv_group_sound_type).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.rl_group_sound).setEnabled(blnEnable);
        fragmentView.findViewById(R.id.rl_group_preview_message).setEnabled(blnEnable);
    }

    private void setChannelSettingEnabled(boolean blnEnable) {
        fragmentView.findViewById(R.id.tv_channel_preview_message).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.switch_channel_preview_message).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.tv_channel_sound).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.tv_channel_sound_type).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.rl_channel_sound).setEnabled(blnEnable);
        fragmentView.findViewById(R.id.rl_channel_preview_message).setEnabled(blnEnable);
    }

    private void setPrivateSettingEnabled(boolean blnEnable) {
        fragmentView.findViewById(R.id.tv_private_preview_message).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.switch_preview_message).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.tv_private_sound).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.tv_sound_type).setAlpha(blnEnable ? 1.0f : 0.5f);
        fragmentView.findViewById(R.id.rl_sound).setEnabled(blnEnable);
        fragmentView.findViewById(R.id.rl_preview_message).setEnabled(blnEnable);
    }

    private void setColors() {
        fragmentView.findViewById(R.id.rl_show_notice).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
    }
}
