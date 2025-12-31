package im.rightkinghts.ui.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.messenger.browser.Browser;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.DialogsActivity;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.WebviewActivity;
import im.rightkinghts.ui.actionbar.ActionBarLayout;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.JoinGroupAlert;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.fragments.BaseFmts;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;

/**
 * @author: supre
 * @last-modifier: supre
 * @version: 1.0
 * @create-date: 8/30/21 11:44 AM
 * @last-modified-date: 8/30/21 11:44 AM
 * @description: 二维码解析工具类
 */
public class QrCodeParseUtil {

    public static void tryParseQrCode(Object hostObj, int currentAccount, String url, boolean removeLast, boolean forceWithoutAnimation, boolean openBowser, boolean allowCustom) {
        tryParseQrCode(hostObj, currentAccount, url, true, removeLast, forceWithoutAnimation, true, false, openBowser, allowCustom);
    }

    public static void tryParseQrCode(Object hostObj, int currentAccount, String url, boolean showProgressDialog, boolean removeLast, boolean forceWithoutAnimation, boolean check, final boolean preview, boolean openBowser, boolean allowCustom) {
        checkHost(hostObj);
        if (TextUtils.isEmpty(url)) return;
        String originUrl = url;
        Uri data = Uri.parse(url);
        String scheme = data.getScheme() != null ? data.getScheme().toLowerCase() : "";
        String sharePrefixStr = getMessagesController(currentAccount).sharePrefix;
        Uri sharePrefixUri = !TextUtils.isEmpty(sharePrefixStr) ? Uri.parse(sharePrefixStr) : null;
        String sharePrefixHost = sharePrefixUri != null ? sharePrefixUri.getHost() : null;
        if ("http".equals(scheme) || "https".equals(scheme)) {
            String host = data.getHost();
            if (host.equals("www.shareinstall.com.cn")) {
                String result = data.getQueryParameter("Key");
                if (!TextUtils.isEmpty(result)) {
                    result = result.replace("%3D", "=");
                    byte[] decode = Base64.decode(result, Base64.DEFAULT);
                    String ret = new String(decode);
                    String[] split = ret.split("#");
                    String pUid = split[0].split("=")[1];
                    String hash = split[1].split("=")[1];
                    if (ret.contains("Uname")) {
                        //群组
                        String uName = split[2].split("=")[1];
                        tryToGroupOrChannelByUserName(hostObj, uName);
                    } else {
                        //个人
                        tryToUser(hostObj, currentAccount, true, pUid, hash, removeLast, forceWithoutAnimation);
                    }
                }
            }
            //
            else if (host.equals("m12345.com") || host.equals(sharePrefixHost)) {
                if (!TextUtils.isEmpty(sharePrefixStr) && url.startsWith(sharePrefixStr += "&Key=")) {
                    url = url.substring(sharePrefixStr.length());
                    url = url.replace("%3D", "=");
                    byte[] decode = Base64.decode(url, Base64.DEFAULT);
                    String ret = new String(decode);
                    String[] split = ret.split("#");
                    String pUid = split[0].split("=")[1];
                    String hash = split[1].split("=")[1];
                    if (ret.contains("Uname")) {
                        //群组
                        String uName = split[2].split("=")[1];
                        tryToGroupOrChannelByUserName(hostObj, uName);
                    } else {
                        tryToUser(hostObj, currentAccount, true, pUid, hash, removeLast, forceWithoutAnimation);
                    }
                } else {
                    String path = data.getPath();
                    if (path != null && path.length() > 1) {
                        String code = null;
                        String username = null;
                        String group = null;
                        String botUser = null;
                        String botChat = null;
                        path = path.substring(1);
                        if (path.startsWith("login/")) {
                            code = path.replace("login/", "");
                        } else if (path.startsWith("joinchat/")) {
                            group = path.replace("joinchat/", "");
                        } else if (path.startsWith("g/") || path.startsWith("u/")) {
                            url = url.substring(url.lastIndexOf("/") + 1);
                            byte[] decode = Base64.decode(url, Base64.DEFAULT);
                            String ret = new String(decode);
                            if (path.startsWith("g/")) {
                                ret = ret.substring(ret.lastIndexOf("/") + 1);
                                group = ret;
                                tryToGroupOrChannelByUserName(hostObj, group);
                            } else {
                                ret = ret.substring(0, ret.length() - 4);
                                String[] split = ret.split("&", 2);
                                String uid = split[0];
                                String uhash = split[1];
                                tryToUser(hostObj, currentAccount, true, uid, uhash, removeLast, forceWithoutAnimation);
                            }
                            return;
                        } else if (path.startsWith("authtoken/")) {
                            //PC端扫码登录
                            /*String strToken = url.substring(url.indexOf(" "));
                            String strUntilDate = url.substring(url.lastIndexOf("/") + 1);
                            presentFragment(hostObj, new PcScanCodeLoginActivity(strToken, strUntilDate), true, false);*/
                            return;
                        } else if (path.startsWith("socks")) {
                            Browser.openUrl(getContext(hostObj), originUrl, allowCustom);
                            return;
                        } else {
                            ArrayList<String> segments = new ArrayList<>(data.getPathSegments());
                            if (segments.size() > 0 && segments.get(0).equals("s")) {
                                segments.remove(0);
                            }
                            if (segments.size() > 0) {
                                username = segments.get(0);
                            /*if (segments.size() > 1) {
                                messageId = Utilities.parseInt(segments.get(1));
                                if (messageId == 0) {
                                    messageId = null;
                                }
                            }*/
                            }
                            botUser = data.getQueryParameter("start");
                            botChat = data.getQueryParameter("startgroup");
                        }
                        if (code != null || username != null || group != null || botUser != null || botChat != null) {
                            runLinkRequest(hostObj, currentAccount, true, code, username, group, botUser, botChat, removeLast, forceWithoutAnimation, check, preview, 0);
                            return;
                        }
                    }
                }
            }
            if (openBowser) {
                if (SharedConfig.customTabs) {
                    presentFragment(hostObj, new WebviewActivity(originUrl, null), false, forceWithoutAnimation);
                } else {
                    Browser.openUrl(getContext(host), originUrl, allowCustom);
                }
            }
        }
    }

    private static void runLinkRequest(Object hostObj, int currentAccount, boolean showProgressDialog, String code, String username, String group, String botUser, String botChat, boolean removeLast, boolean forceWithoutAnimation, boolean check, final boolean preview, int state) {
        if (code != null) {
            if (NotificationCenter.getGlobalInstance().hasObservers(NotificationCenter.didReceiveSmsCode)) {
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didReceiveSmsCode, code);
            } else {
                AlertDialog.Builder builder = new AlertDialog.Builder(getContext(hostObj));
                builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                builder.setMessage(AndroidUtilities.replaceTags(LocaleController.formatString("OtherLoginCode", R.string.OtherLoginCode, code)));
                builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), null);
                showDialog(hostObj, builder.create());
            }
            return;
        }
        AlertDialog progressDialog = null;
        if (showProgressDialog) {
            progressDialog = new AlertDialog(getContext(hostObj), 3);
        }
        int requestId = 0;
        AlertDialog finalProgressDialog = progressDialog;
        if (username != null) {
            TLRPC.TL_contacts_resolveUsername req = new TLRPC.TL_contacts_resolveUsername();
            req.username = username;
            requestId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                try {
                    if (finalProgressDialog != null) {
                        finalProgressDialog.dismiss();
                    }
                } catch (Exception e) {
                    FileLog.e(e);
                }
                final TLRPC.TL_contacts_resolvedPeer res = (TLRPC.TL_contacts_resolvedPeer) response;
                if (error == null && getActionLayout(hostObj) != null) {
                    MessagesController.getInstance(currentAccount).putUsers(res.users, false);
                    MessagesController.getInstance(currentAccount).putChats(res.chats, false);
                    MessagesStorage.getInstance(currentAccount).putUsersAndChats(res.users, res.chats, false, true);
                    if (botChat != null) {
                        final TLRPC.User user = !res.users.isEmpty() ? res.users.get(0) : null;
                        if (user == null || user.bot && user.bot_nochats) {
                            try {
                                ToastUtils.show(R.string.BotCantJoinGroups);
                            } catch (Exception e) {
                                FileLog.e(e);
                            }
                            return;
                        }
                        Bundle args = new Bundle();
                        args.putBoolean("onlySelect", true);
                        args.putInt("dialogsType", 2);
                        args.putString("addToGroupAlertString", LocaleController.formatString("AddToTheGroupTitle", R.string.AddToTheGroupTitle, UserObject.getName(user), "%1$s"));
                        DialogsActivity fragment = new DialogsActivity(args);
                        fragment.setDelegate((fragment12, dids, message1, param) -> {
                            long did = dids.get(0);
                            Bundle args12 = new Bundle();
                            args12.putBoolean("scrollToTopOnResume", true);
                            args12.putInt("chat_id", -(int) did);
                            if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args12, getLastFragment(hostObj))) {
                                MessagesController.getInstance(currentAccount).addUserToChat(-(int) did, user, null, 0, botChat, null, null);
                                presentFragment(hostObj, new ChatActivity(args12), removeLast, forceWithoutAnimation, check, preview);
                            }
                        });
                        presentFragment(hostObj, fragment, removeLast, forceWithoutAnimation, check, preview);
                    } else {
                        long dialog_id;
                        boolean isBot = false;
                        Bundle args = new Bundle();
                        if (!res.chats.isEmpty()) {
                            args.putInt("chat_id", res.chats.get(0).id);
                            dialog_id = -res.chats.get(0).id;
                        } else {
                            args.putInt("user_id", res.users.get(0).id);
                            dialog_id = res.users.get(0).id;
                        }
                        if (botUser != null && res.users.size() > 0 && res.users.get(0).bot) {
                            args.putString("botUser", botUser);
                            isBot = true;
                        }
                        BaseFragment lastFragment = getLastFragment(hostObj);
                        if (lastFragment == null || MessagesController.getInstance(currentAccount).checkCanOpenChat(args, lastFragment)) {
                            if (isBot && lastFragment instanceof ChatActivity && ((ChatActivity) lastFragment).getDialogId() == dialog_id) {
                                ((ChatActivity) lastFragment).setBotUser(botUser);
                            } else {
                                ChatActivity fragment = new ChatActivity(args);
                                presentFragment(hostObj, fragment, removeLast, forceWithoutAnimation);
                            }
                        }
                    }
                } else {
                    try {
                        AlertsCreator.createSimpleAlert(getContext(hostObj), LocaleController.getString("JoinToGroupErrorNotExist", R.string.JoinToGroupErrorNotExist)).show();
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                }
            }));
        }
        //
        else if (group != null) {
            if (state == 0) {
                final TLRPC.TL_messages_checkChatInvite req = new TLRPC.TL_messages_checkChatInvite();
                req.hash = group;
                requestId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                    try {
                        if (finalProgressDialog != null) {
                            finalProgressDialog.dismiss();
                        }
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                    if (error == null && getActionLayout(hostObj) != null) {
                        TLRPC.ChatInvite invite = (TLRPC.ChatInvite) response;
                        if (invite.chat != null && (!ChatObject.isLeftFromChat(invite.chat) || !invite.chat.kicked && !TextUtils.isEmpty(invite.chat.username))) {
                            MessagesController.getInstance(currentAccount).putChat(invite.chat, false);
                            ArrayList<TLRPC.Chat> chats = new ArrayList<>();
                            chats.add(invite.chat);
                            MessagesStorage.getInstance(currentAccount).putUsersAndChats(null, chats, false, true);
                            Bundle args = new Bundle();
                            args.putInt("chat_id", invite.chat.id);
                            if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args, getLastFragment(hostObj))) {
                                ChatActivity fragment = new ChatActivity(args);
                                presentFragment(hostObj, fragment, false, true, true, false);
                            }
                        } else {
                            if ((invite.chat == null && (!invite.channel || invite.megagroup) || invite.chat != null && (!ChatObject.isChannel(invite.chat) || invite.chat.megagroup)) && !getActionLayout(hostObj).fragmentsStack.isEmpty()) {
                                BaseFragment fragment = getLastFragment(hostObj);
                                fragment.showDialog(new JoinGroupAlert(getContext(hostObj), invite, group, fragment));
                            } else {
                                AlertDialog.Builder builder = new AlertDialog.Builder(getContext(hostObj));
                                builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                                builder.setMessage(LocaleController.formatString("ChannelJoinTo", R.string.ChannelJoinTo, invite.chat != null ? invite.chat.title : invite.title));
                                builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialogInterface, i) -> runLinkRequest(hostObj, currentAccount, showProgressDialog, code, username, group, botUser, botChat, removeLast, forceWithoutAnimation, check, preview, 1));
                                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                                showDialog(hostObj, builder.create());
                            }
                        }
                    } else {
                        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(hostObj));
                        builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                        if (error.text.startsWith("FLOOD_WAIT")) {
                            builder.setMessage(LocaleController.getString("FloodWait", R.string.FloodWait));
                        } else {
                            builder.setMessage(LocaleController.getString("JoinToGroupErrorNotExist", R.string.JoinToGroupErrorNotExist));
                        }
                        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), null);
                        showDialog(hostObj, builder.create());
                    }
                }), ConnectionsManager.RequestFlagFailOnServerErrors);
            } else if (state == 1) {
                TLRPC.TL_messages_importChatInvite req = new TLRPC.TL_messages_importChatInvite();
                req.hash = group;
                ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
                    if (error == null) {
                        TLRPC.Updates updates = (TLRPC.Updates) response;
                        MessagesController.getInstance(currentAccount).processUpdates(updates, false);
                    }
                    AndroidUtilities.runOnUIThread(() -> {
                        try {
                            if (finalProgressDialog != null) {
                                finalProgressDialog.dismiss();
                            }
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                        if (error == null) {
                            if (getActionLayout(hostObj) != null) {
                                TLRPC.Updates updates = (TLRPC.Updates) response;
                                if (!updates.chats.isEmpty()) {
                                    TLRPC.Chat chat = updates.chats.get(0);
                                    chat.left = false;
                                    chat.kicked = false;
                                    MessagesController.getInstance(currentAccount).putUsers(updates.users, false);
                                    MessagesController.getInstance(currentAccount).putChats(updates.chats, false);
                                    Bundle args = new Bundle();
                                    args.putInt("chat_id", chat.id);
                                    if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args, getLastFragment(hostObj))) {
                                        ChatActivity fragment = new ChatActivity(args);
                                        presentFragment(hostObj, fragment, false, true, true, false);
                                    }
                                }
                            }
                        } else {
                            AlertDialog.Builder builder = new AlertDialog.Builder(getContext(hostObj));
                            builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                            if (error.text.startsWith("FLOOD_WAIT")) {
                                builder.setMessage(LocaleController.getString("FloodWait", R.string.FloodWait));
                            } else if (error.text.equals("USERS_TOO_MUCH")) {
                                builder.setMessage(LocaleController.getString("JoinToGroupErrorFull", R.string.JoinToGroupErrorFull));
                            } else {
                                builder.setMessage(LocaleController.getString("JoinToGroupErrorNotExist", R.string.JoinToGroupErrorNotExist));
                            }
                            builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), null);
                            showDialog(hostObj, builder.create());
                        }
                    });
                }, ConnectionsManager.RequestFlagFailOnServerErrors);
            }
        }
        if (requestId != 0 && showProgressDialog) {
            int finalRequestId = requestId;
            progressDialog.setOnCancelListener(dialog -> {
                ConnectionsManager.getInstance(currentAccount).cancelRequest(finalRequestId, true);
            });
            try {
                progressDialog.show();
            } catch (Exception ignore) {
            }
        }
    }

    private static void tryToGroupOrChannelByUserName(Object hostObj, String userName) {
        MessagesController.getInstance(UserConfig.selectedAccount).openByUserName(userName, getLastFragment(hostObj), 1, true);
    }

    private static void tryToUser(Object hostObj, int currentAccount, boolean showProgressDialog, String userId, String userHash, boolean removeLast, boolean forceWithoutAnimation) {
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(userHash)) return;
        TLRPC.User user = new TLRPC.TL_user();
        user.id = Utilities.parseInt(userId);
        user.access_hash = Utilities.parseLong(userHash);
        TLRPC.UserFull userFull = getMessagesController(currentAccount).getUserFull(user.id);
        if (userFull != null) {
            toUser(hostObj, currentAccount, true, userFull, removeLast, forceWithoutAnimation);
            return;
        }
        TLRPC.TL_users_getFullUser req = new TLRPC.TL_users_getFullUser();
        req.id = getMessagesController(currentAccount).getInputUser(user);
        AlertDialog progressDialog = null;
        if (showProgressDialog) {
            progressDialog = new AlertDialog(getContext(hostObj), 3);
            showDialog(hostObj, progressDialog);
        }
        int reqId = getConnectionsManager(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                toUser(hostObj, currentAccount, false, (TLRPC.UserFull) response, removeLast, forceWithoutAnimation);
            } else {
                ToastUtils.show(R.string.NoUsernameFound);
            }
        }));
        if (progressDialog != null) {
            progressDialog.setOnCancelListener(dialog -> getConnectionsManager(currentAccount).cancelRequest(reqId, false));
        }
    }

    private static void toUser(Object hostObj, int currentAccount, boolean fromCache, TLRPC.UserFull userFull, boolean removeLast, boolean forceWithoutAnimation) {
        getMessagesController(currentAccount).putUser(userFull.user, false);
        if (userFull.user.self || userFull.user.contact) {
            Bundle bundle = new Bundle();
            bundle.putInt("user_id", userFull.user.id);
            presentFragment(hostObj, new NewProfileActivity(bundle), removeLast, forceWithoutAnimation);
        } else {
            Bundle bundle = new Bundle();
            //bundle.putInt("state", AddContactsInfoActivity.FROM_QR_CODE);
            bundle.putInt("from_type", AddContactsInfoActivity.FROM_QR_CODE);
            presentFragment(hostObj, new AddContactsInfoActivity(bundle, userFull.user), removeLast, forceWithoutAnimation);
        }
    }

    private static void presentFragment(Object hostObj, BaseFragment fragment, boolean removeLast, boolean forceWithoutAnimation) {
        presentFragment(hostObj, fragment, removeLast, forceWithoutAnimation, true, false);
    }

    private static void presentFragment(Object hostObj, BaseFragment fragment, boolean removeLast, boolean forceWithoutAnimation, boolean check, final boolean preview) {
        if (fragment == null) return;
        ActionBarLayout actionBarLayout = getActionLayout(hostObj);
        if (actionBarLayout != null) {
            actionBarLayout.presentFragment(fragment, removeLast, forceWithoutAnimation, check, preview);
        }
    }

    private static MessagesController getMessagesController(int currentAccount) {
        return MessagesController.getInstance(currentAccount);
    }

    private static MessagesStorage getMessagesStorage(int currentAccount) {
        return MessagesStorage.getInstance(currentAccount);
    }

    private static ConnectionsManager getConnectionsManager(int currentAccount) {
        return ConnectionsManager.getInstance(currentAccount);
    }

    private static Dialog showDialog(Object host, Dialog dialog) {
        if (dialog == null) return null;
        if (host instanceof BaseFragment) {
            return ((BaseFragment) host).showDialog(dialog);
        } else if (host instanceof BaseFmts) {
            return ((BaseFmts) host).showDialog(dialog);
        } else if (host instanceof LaunchActivity && dialog instanceof AlertDialog) {
            return ((LaunchActivity) host).showAlertDialog((AlertDialog) dialog);
        } else {
            dialog.show();
            return dialog;
        }
    }

    private static void checkHost(Object host) {
        if (!(host instanceof BaseFragment) && !(host instanceof BaseFmts) && !(host instanceof Activity) && !(host instanceof Fragment) && !(host instanceof View) && !(host instanceof Context)) {
            throw new IllegalArgumentException("host must be one of the BaseFragment, BaseFmts, Activity, Fragment, View");
        }
    }

    private static BaseFragment getLastFragment(Object host) {
        ActionBarLayout actionBarLayout = getActionLayout(host);
        if (actionBarLayout != null) {
            return actionBarLayout.getLastFragment();
        }
        return null;
    }

    private static ActionBarLayout getActionLayout(Object host) {
        if (host instanceof BaseFragment) {
            return ((BaseFragment) host).getParentLayout();
        } else if (host instanceof BaseFmts) {
            return ((BaseFmts) host).getActionBarLayout();
        } else if (host instanceof LaunchActivity) {
            return ((LaunchActivity) host).getActionBarLayout();
        } else if (host instanceof ActionBarLayout) {
            return (ActionBarLayout) host;
        }
        return null;
    }

    private static Context getContext(Object host) {
        if (host instanceof BaseFragment) {
            return ((BaseFragment) host).getParentActivity();
        } else if (host instanceof BaseFmts) {
            return ((BaseFmts) host).getParentActivity();
        } else if (host instanceof Activity) {
            return (Activity) host;
        } else if (host instanceof Fragment) {
            return ((Fragment) host).getActivity();
        } else if (host instanceof View) {
            return ((View) host).getContext();
        } else if (host instanceof Context) {
            return (Context) host;
        }
        return null;
    }
}
