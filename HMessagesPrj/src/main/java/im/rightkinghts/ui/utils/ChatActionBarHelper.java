package im.rightkinghts.ui.utils;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationsController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.phoneformat.PhoneFormat;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.MediaActivity;
import im.rightkinghts.ui.ProfileActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.SimpleTextView;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.PlayingGameDrawable;
import im.rightkinghts.ui.components.RecordStatusDrawable;
import im.rightkinghts.ui.components.RoundStatusDrawable;
import im.rightkinghts.ui.components.ScamDrawable;
import im.rightkinghts.ui.components.SendingFileDrawable;
import im.rightkinghts.ui.components.StatusDrawable;
import im.rightkinghts.ui.components.TypingDotsDrawable;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.DialogCommonList;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.visualcall.VisualCallActivity;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/5/9 18:06
 * @description: ChatActivity中ActionBar状态相关
 */

public class ChatActionBarHelper {

    private String lastSubtitleColorKey;
    private CharSequence lastSubtitle;
    private int onlineCount;
    private int currentConnectionState;
    private boolean[] isOnline = new boolean[1];
    private StatusDrawable[] statusDrawables = new StatusDrawable[5];
    private ChatActivity chatActivity;
    private ActionBar actionBar;
    private FrameLayout unreadCountContainer;
    private MryTextView tvUnreadCount;
    private boolean inPreviewMode;
    private final Boolean isSysNotifyMessage;

    public ChatActionBarHelper(ChatActivity chatActivity, ActionBar actionBar, boolean isEncryptedChat, boolean inPreviewMode) {
        this.chatActivity = chatActivity;
        this.actionBar = actionBar;
        this.inPreviewMode = inPreviewMode;
        isSysNotifyMessage = chatActivity.isSysNotifyMessage();
        if (chatActivity != null && actionBar != null) {
            actionBar.setOnClickListener(v -> {
                TLRPC.User user = chatActivity.getCurrentUser();
                TLRPC.Chat chat = chatActivity.getCurrentChat();
                if (user != null) {
                    Bundle args = new Bundle();
                    if (UserObject.isUserSelf(user)) {
                        args.putLong("dialog_id", chatActivity.getDialogId());
                        MediaActivity fragment = new MediaActivity(args, new int[]{-1, -1, -1, -1, -1});
                        fragment.setChatInfo(chatActivity.getCurrentChatInfo());
                        chatActivity.presentFragment(fragment);
                    } else {

                        // desc: 单聊中进入用户信息
                        // modified by J 2020/1/3 16:12
                        args.putInt("user_id", user.id);
                        args.putBoolean("reportSpam", chatActivity.hasReportSpam());
                        if (isEncryptedChat) {
                            args.putLong("dialog_id", chatActivity.getDialogId());
                        }

                        if(!isSysNotifyMessage){
                            NewProfileActivity fragment = new NewProfileActivity(args);
                            chatActivity.presentFragment(fragment);
                        }
                    }
                } else if (chat != null) {
                    Bundle args = new Bundle();
                    args.putInt("chat_id", chat.id);
                    ProfileActivity fragment = new ProfileActivity(args);
                    fragment.setChatInfo(chatActivity.getCurrentChatInfo());
                    fragment.setPlayProfileAnimation(true);
                    chatActivity.presentFragment(fragment);
                }
            });
        }

        TLRPC.Chat chat = chatActivity.getCurrentChat();
        statusDrawables[0] = new TypingDotsDrawable();
        statusDrawables[1] = new RecordStatusDrawable();
        statusDrawables[2] = new SendingFileDrawable();
        statusDrawables[3] = new PlayingGameDrawable();
        statusDrawables[4] = new RoundStatusDrawable();
        for (int a = 0; a < statusDrawables.length; a++) {
            statusDrawables[a].setIsChat(chat != null);
        }
    }

    public void update() {
        updateTitle();
        updateOnlineCount();
        updateSubtitle();
        updateUnreadMessageCount();
        if (chatActivity != null) {
            updateCurrentConnectionState(ConnectionsManager.getInstance(chatActivity.getCurrentAccount()).getConnectionState());
        }
    }

    public void updateTitle() {
        if (chatActivity == null || actionBar == null) {
            return;
        }
        TLRPC.User currentUser = chatActivity.getCurrentUser();
        TLRPC.Chat currentChat = chatActivity.getCurrentChat();
        ContactsController contactsController = ContactsController.getInstance(chatActivity.getCurrentAccount());
        if (chatActivity.isInScheduleMode()) {
            if (UserObject.isUserSelf(currentUser)) {
                actionBar.setTitle(LocaleController.getString("Reminders", R.string.Reminders));
            } else {
                actionBar.setTitle(LocaleController.getString("ScheduledMessages", R.string.ScheduledMessages));
            }
        } else if (currentChat != null) {
            actionBar.setTitle(currentChat.title);
        } else if (currentUser != null) {
            if (currentUser.self) {
                actionBar.setTitle(LocaleController.getString("SavedMessages", R.string.SavedMessages));
            } else if (!MessagesController.isSupportUser(currentUser) && contactsController.contactsDict.get(currentUser.id) == null && (contactsController.contactsDict.size() != 0 || !contactsController.isLoadingContacts())) {
                if (!TextUtils.isEmpty(currentUser.phone)) {
                    actionBar.setTitle(PhoneFormat.getInstance().format("+" + currentUser.phone));
                } else {
                    actionBar.setTitle(UserObject.getName(currentUser));
                }
            } else {
                actionBar.setTitle(UserObject.getName(currentUser));
            }
        }
        chatActivity.getParentActivity().setTitle(actionBar.getTitle());
    }

    public void updateSubtitle() {
        if (chatActivity == null || actionBar == null) {
            return;
        }
        TLRPC.User user = chatActivity.getCurrentUser();
        if (UserObject.isUserSelf(user) || chatActivity.isInScheduleMode()) {
            actionBar.setSubtitle(null);
            return;
        }
        TLRPC.Chat chat = chatActivity.getCurrentChat();
        CharSequence printString = MessagesController.getInstance(chatActivity.getCurrentAccount()).printingStrings.get(chatActivity.getDialogId());
        if (printString != null) {
            printString = TextUtils.replace(printString, new String[]{"..."}, new String[]{""});
        }
        CharSequence newSubtitle;
        boolean useOnlineColor = false;
        if (printString == null || printString.length() == 0 || ChatObject.isChannel(chat) && !chat.megagroup) {
            setTypingAnimation(false);
            if (chat != null) {
                TLRPC.ChatFull info = chatActivity.getCurrentChatInfo();
                if (ChatObject.isChannel(chat)) {
                    if (info != null && info.participants_count != 0) {
                        if (chat.megagroup) {
                            if (BuildVars.ENABLE_SHOW_GROUP_ONLINE_COUNTS && onlineCount > 1) {
                                newSubtitle = String.format("%s, %s", LocaleController.formatPluralString("Members", info.participants_count), LocaleController.formatPluralString("OnlineCount", Math.min(onlineCount, info.participants_count)));
                            } else {
                                newSubtitle = LocaleController.formatPluralString("Members", info.participants_count);
                            }
                        } else {
                            int[] result = new int[1];
                            String shortNumber = LocaleController.formatShortNumber(info.participants_count, result);
                            if (chat.megagroup) {
                                newSubtitle = LocaleController.formatPluralString("Members", result[0]).replace(String.format("%d", result[0]), shortNumber);
                            } else {
                                newSubtitle = LocaleController.formatPluralString("Subscribers", result[0]).replace(String.format("%d", result[0]), shortNumber);
                            }
                        }
                    } else {
                        if (chat.megagroup) {
                            if (info == null) {
                                newSubtitle = LocaleController.getString("Loading", R.string.Loading).toLowerCase();
                            } else {
                                if (chat.has_geo) {
                                    newSubtitle = LocaleController.getString("MegaLocation", R.string.MegaLocation).toLowerCase();
                                } else if (!TextUtils.isEmpty(chat.username)) {
                                    newSubtitle = LocaleController.getString("MegaPublic", R.string.MegaPublic).toLowerCase();
                                } else {
                                    newSubtitle = LocaleController.getString("MegaPrivate", R.string.MegaPrivate).toLowerCase();
                                }
                            }
                        } else {
                            if ((chat.flags & TLRPC.CHAT_FLAG_IS_PUBLIC) != 0) {
                                newSubtitle = LocaleController.getString("ChannelPublic", R.string.ChannelPublic).toLowerCase();
                            } else {
                                newSubtitle = LocaleController.getString("ChannelPrivate", R.string.ChannelPrivate).toLowerCase();
                            }
                        }
                    }
                } else {
                    if (ChatObject.isKickedFromChat(chat)) {
                        newSubtitle = LocaleController.getString("YouWereKicked", R.string.YouWereKicked);
                    } else if (ChatObject.isLeftFromChat(chat)) {
                        newSubtitle = LocaleController.getString("YouLeft", R.string.YouLeft);
                    } else {
                        int count = chat.participants_count;
                        if (info != null && info.participants != null) {
                            count = info.participants.participants.size();
                        }
                        if (BuildVars.ENABLE_SHOW_GROUP_ONLINE_COUNTS && onlineCount > 1 && count != 0) {
                            newSubtitle = String.format("%s, %s", LocaleController.formatPluralString("Members", count), LocaleController.formatPluralString("OnlineCount", onlineCount));
                        } else {
                            newSubtitle = LocaleController.formatPluralString("Members", count);
                        }
                    }
                }
            } else if (user != null) {
                TLRPC.User newUser = MessagesController.getInstance(chatActivity.getCurrentAccount()).getUser(user.id);
                if (newUser != null) {
                    user = newUser;
                }
                String newStatus;
                if (user.id == UserConfig.getInstance(chatActivity.getCurrentAccount()).getClientUserId()) {
                    newStatus = LocaleController.getString("ChatYourSelf", R.string.ChatYourSelf);
                } else if (user.id == 333000 || user.id == 777000 || user.id == 42777) {
                    newStatus = LocaleController.getString("ServiceNotifications", R.string.ServiceNotifications);
                } else if (MessagesController.isSupportUser(user)) {
                    newStatus = LocaleController.getString("SupportStatus", R.string.SupportStatus);
                } else if (user.bot) {
                    newStatus = LocaleController.getString("Bot", R.string.Bot);
                } else {
                    isOnline[0] = false;
                    newStatus = LocaleController.formatUserStatus(chatActivity.getCurrentAccount(), user, isOnline);
                    useOnlineColor = isOnline[0];
                }
                newSubtitle = newStatus;
            } else {
                newSubtitle = "";
            }
        } else {
            newSubtitle = printString;
            useOnlineColor = true;
            setTypingAnimation(true);
        }
        lastSubtitleColorKey = useOnlineColor ? Theme.key_chat_status : Theme.key_actionBarDefaultSubtitle;
        if (isSysNotifyMessage) {
            actionBar.setSubtitle(null);
        } else {
            if (lastSubtitle == null) {
                actionBar.setSubtitle(newSubtitle, true);
                actionBar.setSubtitleColor(Theme.getColor(lastSubtitleColorKey));
                actionBar.getSubtitleTextView().setTag(lastSubtitleColorKey);
            } else {
                lastSubtitle = newSubtitle;
            }
        }
        if (BuildVars.APP_NOT_GROUP_ADMIN) {
            if (chat != null && !chat.creator && chat.admin_rights == null) {
                actionBar.setSubtitle(null);
                lastSubtitle = null;
            }
        }
    }

    private void setTypingAnimation(boolean start) {
        if (chatActivity == null || actionBar == null) {
            return;
        }
        SimpleTextView subtitleTextView = actionBar.getSubtitleTextView();
        if (start) {
            try {
                Integer type = MessagesController.getInstance(chatActivity.getCurrentAccount()).printingStringsTypes.get(chatActivity.getDialogId());
                if (subtitleTextView != null) {
                    subtitleTextView.setLeftDrawable(statusDrawables[type]);
                }
                for (int a = 0; a < statusDrawables.length; a++) {
                    if (a == type) {
                        statusDrawables[a].start();
                    } else {
                        statusDrawables[a].stop();
                    }
                }
            } catch (Exception e) {
                FileLog.e(e);
            }
        } else {
            if (subtitleTextView != null) {
                subtitleTextView.setLeftDrawable(null);
            }
            for (int a = 0; a < statusDrawables.length; a++) {
                statusDrawables[a].stop();
            }
        }
    }

    public void setTitleIcons(Drawable leftIcon, Drawable rightIcon) {
        if (actionBar == null) {
            return;
        }
        SimpleTextView titleTextView = actionBar.getTitleTextView();
        titleTextView.setLeftDrawable(leftIcon);
        if (!(titleTextView.getRightDrawable() instanceof ScamDrawable)) {
            titleTextView.setRightDrawable(rightIcon);
        }
    }

    public void updateOnlineCount() {
        if (chatActivity == null || actionBar == null) {
            return;
        }
        onlineCount = 0;
        TLRPC.ChatFull info = chatActivity.getCurrentChatInfo();
        if (info == null) {
            return;
        }
        int currentTime = ConnectionsManager.getInstance(chatActivity.getCurrentAccount()).getCurrentTime();
        if (info instanceof TLRPC.TL_chatFull || info instanceof TLRPC.TL_channelFull && info.participants_count <= 200 && info.participants != null) {
            for (int a = 0; a < info.participants.participants.size(); a++) {
                TLRPC.ChatParticipant participant = info.participants.participants.get(a);
                TLRPC.User user = MessagesController.getInstance(chatActivity.getCurrentAccount()).getUser(participant.user_id);
                if (user != null && user.status != null && (user.status.expires > currentTime || user.id == UserConfig.getInstance(chatActivity.getCurrentAccount()).getClientUserId()) && user.status.expires > 10000) {
                    onlineCount++;
                }
            }
        } else if (info instanceof TLRPC.TL_channelFull && info.participants_count > 200) {
            onlineCount = info.online_count;
        }
    }

    public void updateCurrentConnectionState(int state) {
        if (actionBar == null) {
            return;
        }
        if (currentConnectionState == state) {
            return;
        }
        currentConnectionState = state;
        String title = null;
        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork) {
            title = LocaleController.getString("WaitingForNetwork", R.string.WaitingForNetwork);
        } else if (currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {
            title = LocaleController.getString("Connecting", R.string.Connecting);
        } else if (currentConnectionState == ConnectionsManager.ConnectionStateUpdating) {
            title = LocaleController.getString("Updating", R.string.Updating);
        } else if (currentConnectionState == ConnectionsManager.ConnectionStateConnectingToProxy) {
            title = LocaleController.getString("ConnectingToProxy", R.string.ConnectingToProxy);
        }
        if (title == null) {
            if (lastSubtitle != null) {
                actionBar.setSubtitle(lastSubtitle, true);
                lastSubtitle = null;
                if (lastSubtitleColorKey != null) {
                    actionBar.setSubtitleColor(Theme.getColor(lastSubtitleColorKey));
                    actionBar.getSubtitleTextView().setTag(lastSubtitleColorKey);
                }
            }
        } else {
            if (lastSubtitle == null) {
                if (actionBar.getSubtitleTextView() != null) {
                    lastSubtitle = actionBar.getSubtitleTextView().getText();
                }
            }
            if (isSysNotifyMessage) {
                actionBar.setSubtitle(null);
            } else {
                actionBar.setSubtitle(title, true);
                actionBar.setSubtitleColor(Theme.getColor(Theme.key_actionBarDefaultSubtitle));
                actionBar.getSubtitleTextView().setTag(Theme.key_actionBarDefaultSubtitle);
            }
        }
    }

    public void updateUnreadMessageCount() {
        if (chatActivity == null || actionBar == null) {
            return;
        }
        int unreadCount = getAllUnreadCount();
        if (tvUnreadCount == null) {
            if (unreadCount > 0) {
                unreadCountContainer = new FrameLayout(chatActivity.getParentActivity());
                if (Build.VERSION.SDK_INT >= 21) {
                    unreadCountContainer.setPadding(0, inPreviewMode ? 0 : AndroidUtilities.statusBarHeight, 0, 0);
                }
                unreadCountContainer.setVisibility(inPreviewMode ? View.INVISIBLE : View.VISIBLE);
                tvUnreadCount = new MryTextView(chatActivity.getParentActivity());
                tvUnreadCount.setText(String.valueOf(unreadCount));
                tvUnreadCount.setPadding(AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), 0);
                tvUnreadCount.setGravity(Gravity.CENTER);
                tvUnreadCount.setTextColor(Color.WHITE);
                tvUnreadCount.setTextSize(12);
                tvUnreadCount.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(10), chatActivity.getParentActivity().getResources().getColor(R.color.color_item_menu_red_f74c31)));
                unreadCountContainer.addView(tvUnreadCount, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT | Gravity.CENTER_VERTICAL));
                actionBar.addView(unreadCountContainer, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.MATCH_PARENT, Gravity.LEFT, 35, 0, 0, 0));
            }
        } else {
            if (unreadCount > 0) {
                tvUnreadCount.setText(String.valueOf(unreadCount));
                tvUnreadCount.setVisibility(View.VISIBLE);
            } else {
                tvUnreadCount.setVisibility(View.INVISIBLE);
            }
        }
    }

    private int getAllUnreadCount() {
        if (chatActivity == null) {
            return 0;
        }
        int count = 0;
        MessagesController messagesController = MessagesController.getInstance(chatActivity.getCurrentAccount());
        NotificationsController notificationsController = NotificationsController.getInstance(chatActivity.getCurrentAccount());
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(chatActivity.getCurrentAccount());
        for (TLRPC.Dialog dialog : messagesController.getAllDialogs()) {
            if (notificationsController.showBadgeNumber) {
                if (notificationsController.showBadgeMessages) {
                    if (!notificationsController.showBadgeMuted) {
                        if (dialog.notify_settings != null && (dialog.notify_settings.silent || dialog.notify_settings.mute_until > connectionsManager.getCurrentTime())) {
                            continue;
                        }
                    }
                    count += dialog.unread_count;
                } else {
                    if (!notificationsController.showBadgeMuted) {
                        if (dialog.notify_settings != null && (dialog.notify_settings.silent || dialog.notify_settings.mute_until > connectionsManager.getCurrentTime())) {
                            continue;
                        }
                    }
                    if (dialog.unread_count != 0) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public void setInPreviewMode(boolean inPreviewMode) {
        this.inPreviewMode = inPreviewMode;
        if (unreadCountContainer != null) {
            if (Build.VERSION.SDK_INT >= 21) {
                unreadCountContainer.setPadding(0, inPreviewMode ? 0 : AndroidUtilities.statusBarHeight, 0, 0);
            }
            unreadCountContainer.setVisibility(inPreviewMode ? View.GONE : View.VISIBLE);
        }
    }

    public void startCall(TLRPC.User user) {
        List<String> list = new ArrayList<>();
        list.add(LocaleController.getString("menu_voice_chat", R.string.menu_voice_chat));
        list.add(LocaleController.getString("menu_video_chat", R.string.menu_video_chat));
        List<Integer> list1 = new ArrayList<>();
        list1.add(R.drawable.menu_voice_call);
        list1.add(R.drawable.menu_video_call);
        DialogCommonList dialogCommonList = new DialogCommonList(chatActivity.getParentActivity(), list, list1, Color.parseColor("#222222"), position -> {
            if (position == 0) {
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    if (user.mutual_contact) {
                        int currentConnectionState = ConnectionsManager.getInstance(chatActivity.getCurrentAccount()).getConnectionState();
                        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
                            ToastUtils.show(LocaleController.getString("visual_call_no_network", R.string.visual_call_no_network));
                        } else {
                            Intent intent = new Intent();
                            intent.setClass(chatActivity.getParentActivity(), VisualCallActivity.class);
                            intent.putExtra("CallType", 1);
                            ArrayList<Integer> ArrInputPeers = new ArrayList<>();
                            ArrInputPeers.add(user.id);
                            intent.putExtra("ArrayUser", ArrInputPeers);
                            intent.putExtra("channel", new ArrayList<Integer>());
                            chatActivity.getParentActivity().startActivity(intent);
                        }
                    } else {
                        ToastUtils.show(LocaleController.getString("visual_call_no_friend_tip", R.string.visual_call_no_friend_tip));
                    }
                } else {
                    ToastUtils.show(LocaleController.getString("visual_call_busing_tip", R.string.visual_call_busing_tip));
                }
            } else if (position == 1) {
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    if (user.mutual_contact) {
                        int currentConnectionState = ConnectionsManager.getInstance(chatActivity.getCurrentAccount()).getConnectionState();
                        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
                            ToastUtils.show(LocaleController.getString("visual_call_no_network", R.string.visual_call_no_network));
                        } else {
                            Intent intent = new Intent();
                            intent.setClass(chatActivity.getParentActivity(), VisualCallActivity.class);
                            intent.putExtra("CallType", 2);
                            ArrayList<Integer> ArrInputPeers = new ArrayList<>();
                            ArrInputPeers.add(user.id);
                            intent.putExtra("ArrayUser", ArrInputPeers);
                            intent.putExtra("channel", new ArrayList<Integer>());
                            chatActivity.getParentActivity().startActivity(intent);
                        }
                    } else {
                        ToastUtils.show(LocaleController.getString("visual_call_no_friend_tip", R.string.visual_call_no_friend_tip));
                    }
                } else {
                    ToastUtils.show(LocaleController.getString("visual_call_busing_tip", R.string.visual_call_busing_tip));
                }
            }
        }, DialogCommonList.STYLE_TRANS);
        dialogCommonList.show();
    }
}