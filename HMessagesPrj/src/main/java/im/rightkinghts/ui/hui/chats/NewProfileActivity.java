package im.rightkinghts.ui.hui.chats;

import static im.rightkinghts.messenger.MessagesController.UPDATE_MASK_NAME;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.utils.HttpUtils;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.NotificationsController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SecretChatHelper;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.CommonGroupsActivity;
import im.rightkinghts.ui.IdenticonActivity;
import im.rightkinghts.ui.MediaActivity;
import im.rightkinghts.ui.PhotoViewer;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.cells.ShadowSectionCell;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.IdenticonDrawable;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.DialogCommonList;
import im.rightkinghts.ui.hcells.MryTextCheckCell;
import im.rightkinghts.ui.hcells.PhotoCell;
import im.rightkinghts.ui.hcells.TextSettingCell;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;
import im.rightkinghts.ui.hui.contacts.ContactsUtils;
import im.rightkinghts.ui.hui.contacts.GreetEditActivity;
import im.rightkinghts.ui.hui.contacts.NoteAndGroupingEditActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPageMineActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPageOthersActivity;
import im.rightkinghts.ui.hui.visualcall.VisualCallActivity;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.XDialog;

/**
 * Copyright (C), 2019,
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019/12/28 11:17
 * @description: 用户个人信息详情页面
 */
public class NewProfileActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {
    @BindView(R.id.listview)
    RecyclerListView listView;
    @BindView(R.id.tv_add_friend)
    TextView tvAddFriend;
    @BindView(R.id.tv_send_message)
    TextView tvSendMessage;
    @BindView(R.id.tv_secret_chat)
    TextView tvSecretChat;
    @BindView(R.id.ll_bottom_btn)
    LinearLayout mLlBottomBtn;

    private Context mContext;

    private int rowCount;

    private int headerRow;
    private int phoneRow;
    private int appCodeRow;
    private int groupingAndRemarksRow;
    private int headerEmptyRow;
    private int hubRow;
    private int hubEmptyRow;
    private int signRow;
    private int signEmptyRow;
    private int notifyRow;
    private int encriptEmptyRow;
    private int encriptRow;

    private int photosRow;
    private int filesRow;
    private int linksRow;
    private int audioRow;
    private int voiceRow;

    private int groupRow;
    private int blockRow;
    private int moreInfoRow;
    private int deleteContactRow;
    private int sendToSelfEmptyRow;
    private int sendToSelfRow;
    private int addContactsEmptyRow;
    private int addContactsRow;

    private MyAdapter mAdapter;
    private boolean creatingChat;
    private boolean reportSpam;
    private MediaActivity mediaActivity;
    private int userGroupId;
    private String userNote = "";

    private int user_id;
    private long dialog_id;
    private boolean isBot;
    private boolean userBlocked;
    private TLRPCContacts.CL_userFull_v1 userInfo;
    private TLRPC.EncryptedChat currentEncryptedChat;
    private MediaActivity.SharedMediaData[] sharedMediaData;
    private boolean forbidAddContact;
    private boolean hasAdminRights;
    private int fromType;
    private ArrayList<String> albumUrls;
    private TLRPC.User user;
    boolean enableFriendMoment = false;// true:可以查看当前好友朋友圈  false:没有权限查看
    //解析用户朋友圈信息的runnable
    private Runnable parseUserFriendAlbumRunnable;
    private boolean parseUserFriendAlbumRunnableIsRunning;


    public NewProfileActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        if (arguments != null) {
            user_id = arguments.getInt("user_id", 0);
            forbidAddContact = arguments.getBoolean("forbid_add_contact", false);
            hasAdminRights = arguments.getBoolean("has_admin_right", false);
            reportSpam = arguments.getBoolean("reportSpam", false);
            fromType = arguments.getInt("from_type", 0);
            if (user_id == 0) {
                return false;
            }
            dialog_id = arguments.getLong("dialog_id", 0);
            user = MessagesController.getInstance(currentAccount).getUser(user_id);
            if (user == null) {
                return false;
            }
            if (dialog_id != 0) {
                currentEncryptedChat = MessagesController.getInstance(currentAccount).getEncryptedChat((int) (dialog_id >> 32));
            }
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactsDidLoad);
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.encryptedChatCreated);
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.encryptedChatUpdated);
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.blockedUsersDidLoad);
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.botInfoDidLoad);
            NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
            userBlocked = MessagesController.getInstance(currentAccount).blockedUsers.indexOfKey(user_id) >= 0;
            if (user.bot) {
                isBot = true;
                MediaDataController.getInstance(currentAccount).loadBotInfo(user.id, true, classGuid);
            }
            TLRPC.UserFull full = MessagesController.getInstance(currentAccount).getUserFull(user_id);
            if (full instanceof TLRPCContacts.CL_userFull_v1) {
                userInfo = (TLRPCContacts.CL_userFull_v1) full;
            }
            MessagesController.getInstance(currentAccount).loadFullUser(user_id, classGuid, true);
        }

        sharedMediaData = new MediaActivity.SharedMediaData[5];
        for (int a = 0; a < sharedMediaData.length; a++) {
            sharedMediaData[a] = new MediaActivity.SharedMediaData();
            sharedMediaData[a].setMaxId(0, dialog_id != 0 ? Integer.MIN_VALUE : Integer.MAX_VALUE);
        }

//        loadMediaCounts();

        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.mediaCountDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.mediaCountsDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.mediaDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.didReceiveNewMessages);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.messagesDeleted);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.closeChats);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.groupingChanged);

        return true;
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_new_profile, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initActionBar();
        initView();
        updateRow();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("PersonalInfo", R.string.PersonalInfo));
        actionBar.setBackButtonImage(R.mipmap.ic_back);

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 0) {
                    // TODO: 2020/5/22
                    Bundle args = new Bundle();
                    args.putInt("user_id", user_id);
                    presentFragmentFromBottom(new UserProfileShareStepOneActivity(args), false, false);
                }
            }
        });
        //非系统号，双方是好友才能显示名片分享按钮
        if (user_id != 777000 && user.mutual_contact) {
            ActionBarMenu menuView = actionBar.createMenu();
            menuView.addItem(0, R.drawable.msg_shareout);

        }
    }

    private void initView() {
        listView.setLayoutManager(new LinearLayoutManager(mContext));
        listView.setAdapter(mAdapter = new MyAdapter());
        listView.setOnItemClickListener((view, position) -> {
            if (getParentActivity() == null) {
                return;
            }

            if (position == groupRow) {
                presentFragment(new CommonGroupsActivity(user_id));
            } else if (position == notifyRow) {
                /*final long did;
                if (dialog_id != 0) {
                    did = dialog_id;
                } else {
                    did = user_id;
                }
                AlertsCreator.showCustomNotificationsDialog(NewProfileActivity.this, did, -1, null, currentAccount, param -> mAdapter.notifyItemChanged(notifyRow));*/


                final long did;
                if (dialog_id != 0) {
                    did = dialog_id;
                } else {
                    did = user_id;
                }

                MryTextCheckCell checkCell = (MryTextCheckCell) view;
                boolean checked = !checkCell.isChecked();

                boolean defaultEnabled = NotificationsController.getInstance(currentAccount).isGlobalNotificationsEnabled(did);

                if (checked) {
                    SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
                    SharedPreferences.Editor editor = preferences.edit();
                    if (defaultEnabled) {
                        editor.remove("notify2_" + did);
                    } else {
                        editor.putInt("notify2_" + did, 0);
                    }
                    MessagesStorage.getInstance(currentAccount).setDialogFlags(did, 0);
                    editor.commit();
                    TLRPC.Dialog dialog = MessagesController.getInstance(currentAccount).dialogs_dict.get(did);
                    if (dialog != null) {
                        dialog.notify_settings = new TLRPC.TL_peerNotifySettings();
                    }
                    NotificationsController.getInstance(currentAccount).updateServerNotificationsSettings(did);
                } else {
                    int untilTime = Integer.MAX_VALUE;
                    SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
                    SharedPreferences.Editor editor = preferences.edit();
                    long flags;
                    if (!defaultEnabled) {
                        editor.remove("notify2_" + did);
                        flags = 0;
                    } else {
                        editor.putInt("notify2_" + did, 2);
                        flags = 1;
                    }
                    NotificationsController.getInstance(currentAccount).removeNotificationsForDialog(did);
                    MessagesStorage.getInstance(currentAccount).setDialogFlags(did, flags);
                    editor.commit();
                    TLRPC.Dialog dialog = MessagesController.getInstance(currentAccount).dialogs_dict.get(did);
                    if (dialog != null) {
                        dialog.notify_settings = new TLRPC.TL_peerNotifySettings();
                        if (defaultEnabled) {
                            dialog.notify_settings.mute_until = untilTime;
                        }
                    }
                    NotificationsController.getInstance(currentAccount).updateServerNotificationsSettings(did);
                }
                checkCell.setChecked(checked);
                RecyclerListView.Holder holder = (RecyclerListView.Holder) listView.findViewHolderForPosition(notifyRow);
                if (holder != null) {
                    mAdapter.onBindViewHolder(holder, notifyRow);
                }

            } else if (position == blockRow) {
                TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(user_id);
                if (user == null) {
                    return;
                }
                if (!isBot || MessagesController.isSupportUser(user)) {
                    if (userBlocked) {
                        MessagesController.getInstance(currentAccount).unblockUser(user_id);
                        AlertsCreator.showSimpleToast(NewProfileActivity.this, LocaleController.getString("UserUnBlacklisted", R.string.UserUnBlacklisted));
                    } else {
                        if (reportSpam) {
                            AlertsCreator.showBlockReportSpamAlert(NewProfileActivity.this, user_id, user, null, currentEncryptedChat, false, null, param -> {
                                if (param == 1) {
                                    NotificationCenter.getInstance(currentAccount).removeObserver(NewProfileActivity.this, NotificationCenter.closeChats);
                                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.closeChats);
                                    finishFragment();
                                } else {
                                    getNotificationCenter().postNotificationName(NotificationCenter.peerSettingsDidLoad, (long) user_id);
                                }
                            });
                        } else {
                            List<String> arrList = new ArrayList<>();
                            arrList.add(LocaleController.formatString("AreYouSureBlockContact3", R.string.AreYouSureBlockContact3, ContactsController.formatName(user.first_name, user.last_name)));
                            arrList.add(LocaleController.getString("OK", R.string.OK));
                            int[] iTextColor = new int[]{0xff8b8d99, 0xfff74c31};
                            DialogCommonList dialogCommonList = new DialogCommonList(getParentActivity(), arrList, null, iTextColor, which -> {
                                if (which == 1) {
                                    MessagesController.getInstance(currentAccount).blockUser(user_id);
                                    AlertsCreator.showSimpleToast(NewProfileActivity.this, LocaleController.getString("UserBlacklisted", R.string.UserBlacklisted));
                                }
                            }, DialogCommonList.STYLE_TRANS);
                            dialogCommonList.setCancle(Color.parseColor("#222222"), 16);
                            dialogCommonList.show();
                        }
                    }
                } else {
                    if (!userBlocked) {
                        MessagesController.getInstance(currentAccount).blockUser(user_id);
                    } else {
                        MessagesController.getInstance(currentAccount).unblockUser(user_id);
                        SendMessagesHelper.getInstance(currentAccount).sendMessage("/start", user_id, null, null, false, null, null, null, true, 0);
                        finishFragment();
                    }
                }
            } else if (position == photosRow || position == filesRow || position == linksRow || position == audioRow || position == voiceRow) {
                int tab;
                if (position == photosRow) {
                    tab = MediaDataController.MEDIA_PHOTOVIDEO;
                } else if (position == filesRow) {
                    tab = MediaDataController.MEDIA_FILE;
                } else if (position == linksRow) {
                    tab = MediaDataController.MEDIA_URL;
                } else if (position == audioRow) {
                    tab = MediaDataController.MEDIA_MUSIC;
                } else {
                    tab = MediaDataController.MEDIA_AUDIO;
                }
                Bundle args = new Bundle();
                if (user_id != 0) {
                    args.putLong("dialog_id", dialog_id != 0 ? dialog_id : user_id);
                }
                int[] media = new int[MediaDataController.MEDIA_TYPES_COUNT];
                System.arraycopy(lastMediaCount, 0, media, 0, media.length);
                mediaActivity = new MediaActivity(args, media, sharedMediaData, tab);
                //mediaActivity.setChatInfo(chatInfo);
                presentFragment(mediaActivity);
            } else if (position == hubRow) {
                if (user == null && user_id == 0) {
                    return;
                }
                if (user_id == getUserConfig().getClientUserId()) {
                    presentFragment(new FcPageMineActivity());
                } else {
                    presentFragment(new FcPageOthersActivity(user_id, user.access_hash));
                }
            } else if (position == encriptRow) {
                TLRPC.EncryptedChat encryptedChat = MessagesController.getInstance(currentAccount).getEncryptedChat((int) (dialog_id >> 32));
                if (encryptedChat instanceof TLRPC.TL_encryptedChat) {
                    Bundle args = new Bundle();
                    args.putInt("chat_id", (int) (dialog_id >> 32));
                    presentFragment(new IdenticonActivity(args));
                }
            } else if (position == groupingAndRemarksRow) {
                if (userInfo == null || userInfo.getExtendBean() == null) {
                    return;
                }
                Bundle bundle = new Bundle();
                bundle.putInt("user_id", user_id);
                bundle.putInt("groupId", userInfo.getExtendBean().group_id);
                bundle.putString("groupName", userInfo.getExtendBean().group_name);
                bundle.putInt("type", NoteAndGroupingEditActivity.CONTACTS_PROFILE);
                presentFragment(new NoteAndGroupingEditActivity(bundle));
            } else if (position == moreInfoRow) {
                MoreUserInfoActivity fragment = new MoreUserInfoActivity(user_id, dialog_id, lastMediaCount);
                if (userInfo != null) {
                    fragment.setUserInfo(userInfo);
                }
                presentFragment(fragment);
            } else if (position == deleteContactRow) {
                deleteContact();
            } else if (position == sendToSelfRow) {
                sendMessage();
            } else if (position == addContactsRow) {
                jumpToEditGreetActivity();
            }
        });
        mLlBottomBtn.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        tvAddFriend.setTextColor(Theme.getColor(Theme.key_actionBarDefault));
        tvSendMessage.setTextColor(Theme.getColor(Theme.key_actionBarDefault));
        tvSecretChat.setTextColor(Theme.getColor(Theme.key_actionBarDefault));
        tvSecretChat.setText(LocaleController.getString("chat_encrypt", R.string.chat_encrypt));
        tvAddFriend.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_bottomBarSelectedColor)));
        tvAddFriend.setText(LocaleController.getString("chat_add_contacts", R.string.chat_add_contacts));
        tvSendMessage.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_bottomBarSelectedColor)));
        tvSendMessage.setText(LocaleController.getString("chat_send_messages", R.string.chat_send_messages));
        tvSecretChat.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_bottomBarSelectedColor)));
    }

    private int[] lastMediaCount = new int[]{-1, -1, -1, -1, -1};

    private void updateRow() {
        if (user == null) {
            return;
        }

        //机器人没有朋友圈功能
        if (user.bot) {
            enableFriendMoment = false;
        }

        setViewData();

        rowCount = 0;
        headerRow = -1;
        phoneRow = -1;
        headerEmptyRow = -1;
        appCodeRow = -1;
        groupingAndRemarksRow = -1;
        hubRow = -1;
        hubEmptyRow = -1;
        signRow = -1;
        signEmptyRow = -1;
        notifyRow = -1;
        encriptEmptyRow = -1;
        encriptRow = -1;

        groupRow = -1;
        blockRow = -1;
        moreInfoRow = -1;

        photosRow = -1;
        filesRow = -1;
        linksRow = -1;
        audioRow = -1;
        voiceRow = -1;
        deleteContactRow = -1;
        sendToSelfEmptyRow = -1;
        sendToSelfRow = -1;
        addContactsEmptyRow = -1;
        addContactsRow = -1;

        if (forbidAddContact && !user.contact) {
            if (hasAdminRights) {
                headerRow = rowCount++;
                boolean hasPhone = user != null && !TextUtils.isEmpty(user.phone);
                boolean hasUsername = user != null && !TextUtils.isEmpty(user.username) && (user.contact || user.self);

//                if (hasPhone) {
//                    phoneRow = rowCount++;
//                }
                if (hasUsername) {
//                    appCodeRow = rowCount++;
                }
                if (BuildVars.ENABLE_PERSONAL_DETAIL_NOTE && user.contact) {
                    groupingAndRemarksRow = rowCount++;
                }
                headerEmptyRow = rowCount++;

                if (enableFriendMoment) {
                    hubRow = rowCount++;
                }
                /*signRow = rowCount++;
                signEmptyRow = rowCount++;*/

                if (user.contact) {
                    blockRow = rowCount++;
                    notifyRow = rowCount++;
                    moreInfoRow = rowCount++;
                    if (!BuildVars.ENABLE_SHIELD_DELETE_CONTACT) {
                        deleteContactRow = rowCount++;
                    }
                } else {
                    if (!user.self && fromType == AddContactsInfoActivity.FROM_GROUP) {
                        groupRow = rowCount++;
                        blockRow = rowCount++;
                        addContactsEmptyRow = rowCount++;
                        addContactsRow = rowCount++;
                    }
                }
            } else {
                headerRow = rowCount++;
                headerEmptyRow = rowCount++;

                if (enableFriendMoment) {
                    hubRow = rowCount++;
                }
                /*signRow = rowCount++;
                signEmptyRow = rowCount++;*/

                blockRow = rowCount++;
            }
        } else {
            headerRow = rowCount++;
            boolean hasPhone = user != null && !TextUtils.isEmpty(user.phone);
            boolean hasUsername = user != null && !TextUtils.isEmpty(user.username) && (user.contact || user.self);

//            if (hasPhone) {
//                phoneRow = rowCount++;
//            }
            if (hasUsername) {
//                appCodeRow = rowCount++;
            }
            if (BuildVars.ENABLE_PERSONAL_DETAIL_NOTE && user.contact) {
                groupingAndRemarksRow = rowCount++;
            }
            headerEmptyRow = rowCount++;

            if (enableFriendMoment) {
                hubRow = rowCount++;
            }
            /*if (!user.bot) {
                signRow = rowCount++;
            }*/

            if (currentEncryptedChat != null) {
                encriptEmptyRow = rowCount++;
                encriptRow = rowCount++;
            }

            if (user.contact) {
                /*signEmptyRow = rowCount++;*/
                notifyRow = rowCount++;
                blockRow = rowCount++;
                moreInfoRow = rowCount++;
                if (!BuildVars.ENABLE_SHIELD_DELETE_CONTACT) {
                    deleteContactRow = rowCount++;
                }
            } else {
                if (!user.self && fromType == AddContactsInfoActivity.FROM_GROUP) {
                    signEmptyRow = rowCount++;
                    groupRow = rowCount++;
                    blockRow = rowCount++;
                    addContactsEmptyRow = rowCount++;
                    addContactsRow = rowCount++;
                } else {
                    if (UserObject.isDeleted(user)) {
                        signEmptyRow = rowCount++;
                        if (!BuildVars.ENABLE_SHIELD_DELETE_CONTACT) {
                            deleteContactRow = rowCount++;
                        }
                    }
                }
            }
        }

        if (user.self) {
            sendToSelfEmptyRow = rowCount++;
            sendToSelfRow = rowCount++;
            if (mLlBottomBtn != null) {
                mLlBottomBtn.setVisibility(View.GONE);
            }
        } else {
            if (mLlBottomBtn != null) {
                mLlBottomBtn.setVisibility(UserObject.isDeleted(user) || user.bot || !user.contact && fromType == AddContactsInfoActivity.FROM_GROUP || forbidAddContact && !user.contact && !hasAdminRights ? View.GONE : View.VISIBLE);
            }
        }
        if (mAdapter != null) {
            mAdapter.notifyDataSetChanged();
        }
    }

    private void setViewData() {
        if (user != null) {
            if (user.self) {
                tvAddFriend.setVisibility(View.GONE);
                tvSecretChat.setVisibility(View.GONE);
            } else {
                if (forbidAddContact && !user.contact) {
                    if (!hasAdminRights) {
                        mLlBottomBtn.setVisibility(View.GONE);
                    }
                } else {
                    if (!user.contact) {
                        tvSendMessage.setVisibility(View.GONE);
                        tvSecretChat.setVisibility(View.GONE);
                        if (user.verified || user.bot || user.support) {
                            tvAddFriend.setVisibility(View.GONE);
                        }
                    } else {
                        tvAddFriend.setVisibility(View.GONE);
                        if (currentEncryptedChat != null) {
                            tvSecretChat.setVisibility(View.GONE);
                        }
                    }
                }
            }
        }
        if (userInfo != null && userInfo.getExtendBean() != null && userInfo.getExtendBean().userAlbumsReq != null) {
            if (parseUserFriendAlbumRunnable == null) {
                parseUserFriendAlbumRunnable = this::parseUserFriendAlbums;
            }
            Utilities.stageQueue.postRunnable(parseUserFriendAlbumRunnable);
            parseUserFriendAlbumRunnableIsRunning = true;
        }
        if (!BuildVars.ENABLE_SUPPORT_SECRET_CHAT) {
            tvSecretChat.setVisibility(View.GONE);
        }
    }

    /**
     * 解析用户朋友圈相册信息
     */
    private void parseUserFriendAlbums() {
        try {
//            enableFriendMoment = userInfo.getExtendBean().moment;
//            if (enableFriendMoment) {
            if (userInfo.getExtendBean().moment) {
                TLRPCContacts.CL_userFull_v1_Bean.UserAlbumsBean userAlbumsReq = userInfo.getExtendBean().userAlbumsReq;
                if (userAlbumsReq != null) {
                    ArrayList<TLRPCContacts.CL_userFull_v1_Bean.Albums> albums = userAlbumsReq.albums;
                    albumUrls = new ArrayList<>();
                    if (albums != null && albums.size() > 0) {
                        for (int i = 0; i < albums.size(); i++) {
                            if (albums.get(i) != null && !TextUtils.isEmpty(albums.get(i).Thum)) {
                                albumUrls.add(HttpUtils.getInstance().getDownloadFileUrl() + albums.get(i).Thum);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        parseUserFriendAlbumRunnableIsRunning = false;
    }

    private void loadMediaCounts() {
        if (dialog_id != 0) {
            MediaDataController.getInstance(currentAccount).getMediaCounts(dialog_id, classGuid);
        } else if (user_id != 0) {
            MediaDataController.getInstance(currentAccount).getMediaCounts(user_id, classGuid);
        }
    }

    @OnClick({R.id.tv_add_friend, R.id.tv_send_message, R.id.tv_secret_chat})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_add_friend:
                addContact();
                break;
            case R.id.tv_send_message:
                sendMessage();
                break;
            case R.id.tv_secret_chat:
                startSecretChat();
                break;
        }
    }

    private void addContact() {
        if (user != null) {
            Bundle bundle = new Bundle();
            bundle.putInt("from_type", fromType);
            presentFragment(new AddContactsInfoActivity(bundle, user));
        }
    }

    private void sendMessage() {
        if (user == null || user instanceof TLRPC.TL_userEmpty) {
            return;
        }
        Bundle args = new Bundle();
        args.putInt("user_id", user_id);
        if (!MessagesController.getInstance(currentAccount).checkCanOpenChat(args, NewProfileActivity.this)) {
            return;
        }
        NotificationCenter.getInstance(currentAccount).removeObserver(NewProfileActivity.this, NotificationCenter.closeChats);
        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.closeChats);
        presentFragment(new ChatActivity(args), true);
    }

    /**
     * 跳转到打招呼的编辑界面
     * 回调编辑打招呼内容
     */
    private void jumpToEditGreetActivity() {
        Bundle bundle = new Bundle();
        bundle.putInt("type", GreetEditActivity.CONTACT_ADD_REQUEST);
        GreetEditActivity greetEditActivity = new GreetEditActivity(bundle);
        greetEditActivity.setDelegate(this::startContactApply);
        presentFragment(greetEditActivity);
    }

    /**
     * 执行添加联系人操作
     *
     * @param greet 打招呼内容
     * @date 2019/12/6 14:22
     */
    private void startContactApply(String greet) {
        final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        progressDialog.setLoadingText(LocaleController.getString(R.string.ApplySending));
        TLRPCContacts.ContactsRequestApply req = new TLRPCContacts.ContactsRequestApply();
        req.flag = 0;
        //req.phone = user.phone;
        req.from_type = fromType;
        req.inputUser = getMessagesController().getInputUser(user);
        req.first_name = user.first_name;
//        req.last_name = userNote == null || "".equals(userNote) ? "" : userNote;
        req.last_name = userNote;
        req.greet = greet;
        req.group_id = userGroupId;
        int reqId;
        getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                progressDialog.dismiss();
                ToastUtils.show(ContactsUtils.getAboutContactsErrText(error));
            } else {
                if (response instanceof TLRPC.TL_updates) {
                    TLRPC.TL_updates updates = (TLRPC.TL_updates) response;
                    if (updates != null && updates.updates != null) {
                        getMessagesController().processUpdates(updates, false);
                        for (int i = 0; i < updates.updates.size(); i++) {
                            if (updates.updates.get(i) instanceof TLRPCContacts.ContactApplyResp) {
                                TLRPCContacts.ContactApplyResp res = (TLRPCContacts.ContactApplyResp) updates.updates.get(i);
                                // 保存ApplyId
                                getMessagesController().saveContactsAppliesId(res.applyInfo.id);
                            }
                        }
                    }
                }
                progressDialog.setLoadingImage(mContext.getResources().getDrawable(R.mipmap.ic_apply_send_done), AndroidUtilities.dp(30), AndroidUtilities.dp(20));
                progressDialog.setLoadingText(LocaleController.getString(R.string.ApplySent));
                fragmentView.postDelayed(() -> progressDialog.dismiss(), 2000);
            }
        })), classGuid);
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequest(reqId, true));
        progressDialog.show();
    }

    private void startSecretChat() {
        XDialog.Builder builder = new XDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString("AreYouSureSecretChatTitle", R.string.AreYouSureSecretChatTitle));
        builder.setMessage(LocaleController.getString("AreYouSureSecretChat", R.string.AreYouSureSecretChat));
        builder.setPositiveButton(LocaleController.getString("Start", R.string.Start), (dialogInterface, i) -> {
            creatingChat = true;
            SecretChatHelper.getInstance(currentAccount).startSecretChat(getParentActivity(), MessagesController.getInstance(currentAccount).getUser(user_id));
        });
        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void deleteContact() {
        if (user == null || getParentActivity() == null) {
            return;
        }
        XDialog.Builder builder = new XDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString("DeleteContact", R.string.DeleteContact));
        builder.setMessage(LocaleController.getString("AreYouSureDeleteContact", R.string.AreYouSureDeleteContact));
        builder.setPositiveButton(LocaleController.getString("Delete", R.string.Delete), (dialogInterface, i) -> {
            ArrayList<TLRPC.User> arrayList = new ArrayList<>();
            arrayList.add(user);
            ContactsController.getInstance(currentAccount).deleteContact(arrayList);
            // 删除好友申请记录
            //MessagesStorage.getInstance(currentAccount).deleteContactsApplyByUserId(new ArrayList<>(Collections.singletonList(user.id)));
            // 删除对话框
            getMessagesController().deleteDialog(user.id, 0);
            //AndroidUtilities.runOnUIThread(() -> getNotificationCenter().postNotificationName(NotificationCenter.closeChats, Long.parseLong(user.id + "")));
            AndroidUtilities.runOnUIThread(() -> {
                getNotificationCenter().postNotificationName(NotificationCenter.closeChats);
                finishFragment();
            });
        });
        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
        XDialog dialog = builder.create();
        showDialog(dialog);
        TextView button = (TextView) dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        if (button != null) {
            button.setTextColor(Theme.getColor(Theme.key_dialogTextRed2));
        }
    }

    private void showBolckedUserListDialog() {

    }

    private int[] mediaCount = new int[]{-1, -1, -1, -1, -1};
    private int[] prevMediaCount = new int[]{-1, -1, -1, -1, -1};

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.updateInterfaces) {
            int mask = (Integer) args[0];
            if (user_id != 0) {
                if ((mask & MessagesController.UPDATE_MASK_AVATAR) != 0 || (mask & UPDATE_MASK_NAME) != 0 || (mask & MessagesController.UPDATE_MASK_STATUS) != 0) {
                    //updateProfileData();
                    RecyclerListView.Holder holder = (RecyclerListView.Holder) listView.findViewHolderForPosition(headerRow);
                    if (holder != null) {
                        mAdapter.onBindViewHolder(holder, headerRow);
                    }
                }
                if ((mask & MessagesController.UPDATE_MASK_PHONE) != 0) {
                    if (listView != null) {
                        RecyclerListView.Holder holder = (RecyclerListView.Holder) listView.findViewHolderForPosition(phoneRow);
                        if (holder != null) {
                            mAdapter.onBindViewHolder(holder, phoneRow);
                        }
                    }
                }
            }
        } else if (id == NotificationCenter.encryptedChatCreated) {
            if (creatingChat) {
                AndroidUtilities.runOnUIThread(() -> {
                    NotificationCenter.getInstance(currentAccount).removeObserver(NewProfileActivity.this, NotificationCenter.closeChats);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.closeChats);
                    TLRPC.EncryptedChat encryptedChat = (TLRPC.EncryptedChat) args[0];
                    Bundle args2 = new Bundle();
                    args2.putInt("enc_id", encryptedChat.id);
                    presentFragment(new ChatActivity(args2), true);
                });
            }
        } else if (id == NotificationCenter.blockedUsersDidLoad) {
            boolean oldValue = userBlocked;
            userBlocked = MessagesController.getInstance(currentAccount).blockedUsers.indexOfKey(user_id) >= 0;
            if (oldValue != userBlocked) {
                //createActionBarMenu();
                updateRow();
                mAdapter.notifyDataSetChanged();
            }
        } else if (id == NotificationCenter.mediaCountsDidLoad) {
            long uid = (Long) args[0];
            long did = dialog_id;
            if (did == 0) {
                if (user_id != 0) {
                    did = user_id;
                }
            }
            if (uid == did) {
                int[] counts = (int[]) args[1];
                if (uid == did) {
                    mediaCount = counts;
                }
                System.arraycopy(lastMediaCount, 0, prevMediaCount, 0, prevMediaCount.length);
                for (int a = 0; a < lastMediaCount.length; a++) {
                    if (mediaCount[a] >= 0) {
                        lastMediaCount[a] = mediaCount[a];
                    } else if (mediaCount[a] >= 0) {
                        lastMediaCount[a] = mediaCount[a];
                    } else {
                        lastMediaCount[a] = 0;
                    }
                    if (uid == did && lastMediaCount[a] != 0) {
                        MediaDataController.getInstance(currentAccount).loadMedia(did, 50, 0, a, 2, classGuid);
                    }
                }
                updateRow();
                //updateSharedMediaRows();
            }
        } else if (id == NotificationCenter.mediaCountDidLoad) {
            long uid = (Long) args[0];
            long did = dialog_id;
            if (did == 0) {
                if (user_id != 0) {
                    did = user_id;
                }
            }
            if (uid == did) {
                int type = (Integer) args[3];
                int mCount = (Integer) args[1];
                if (uid == did) {
                    mediaCount[type] = mCount;
                }
                prevMediaCount[type] = lastMediaCount[type];
                if (mediaCount[type] >= 0) {
                    lastMediaCount[type] = mediaCount[type];
                } else if (mediaCount[type] >= 0) {
                    lastMediaCount[type] = mediaCount[type];
                } else {
                    lastMediaCount[type] = 0;
                }
                updateRow();
            }
        } else if (id == NotificationCenter.userFullInfoDidLoad) {
            int uid = (Integer) args[0];
            if (uid == user_id && args[1] instanceof TLRPCContacts.CL_userFull_v1) {
                userInfo = (TLRPCContacts.CL_userFull_v1) args[1];
                user = userInfo.user;
                updateRow();
            }
        } else if (id == NotificationCenter.groupingChanged) {
            MessagesController.getInstance(currentAccount).loadFullUser(user_id, classGuid, true);
        } else if (id == NotificationCenter.botInfoDidLoad) {

        }
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.mediaCountDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.mediaCountsDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.mediaDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.didReceiveNewMessages);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.messagesDeleted);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.closeChats);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.botInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.blockedUsersDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.encryptedChatUpdated);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.encryptedChatCreated);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactsDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.groupingChanged);
        super.onFragmentDestroy();
        if (parseUserFriendAlbumRunnable != null && parseUserFriendAlbumRunnableIsRunning) {
            Utilities.stageQueue.cancelRunnable(parseUserFriendAlbumRunnable);
        }
        userInfo = null;
        currentEncryptedChat = null;
        sharedMediaData = null;
        parseUserFriendAlbumRunnableIsRunning = false;
    }


    private class MyAdapter extends RecyclerListView.SelectionAdapter {

        private TextView mTvNickName;

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int position = holder.getAdapterPosition();
            return position == phoneRow || position == hubRow || position == photosRow || position == encriptRow ||
                    position == filesRow || position == linksRow || position == audioRow || position == voiceRow ||
                    position == notifyRow || position == groupRow || position == appCodeRow || position == blockRow ||
                    position == groupingAndRemarksRow || position == moreInfoRow || position == deleteContactRow || position == sendToSelfRow;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 0:
                    view = new TextSettingCell(mContext);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
//                    view.setVisibility(View.GONE);
                    break;
                case 1:
                    //个人信息 头像部分
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_profile_header, parent, false);
//                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(82)));
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
//                    view.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    break;
                case 2:
                    view = new MryTextCheckCell(mContext);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case 3:
                    view = new ShadowSectionCell(mContext);
                    break;
                case 4:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_send_to_self, parent, false);
                    break;
                case 8:
                    view = new PhotoCell(mContext);
                    view.setPadding(AndroidUtilities.dp(20), 0, 0, 0);
                    RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(65));
                    view.setLayoutParams(layoutParams);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            View view = holder.itemView;
            switch (holder.getItemViewType()) {
                case 0: {
                    TextSettingCell textCell = (TextSettingCell) view;
                    textCell.getTextView().setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                    if (position == appCodeRow) {
                        TLRPC.User user = null;
                        if (userInfo != null && userInfo.user != null) {
                            user = userInfo.user;
                        }
                        if (user == null) {
                            user = getMessagesController().getUser(user_id);
                        }
                        if (user == null || TextUtils.isEmpty(user.username)) {
                            textCell.setVisibility(View.GONE);
                        } else {
                            // textCell.setText(LocaleController.getString("AppNameCode", R.string.AppNameCode) + ": " + user.username, phoneRow != -1 || groupingAndRemarksRow != -1, false);
                            if (BuildVars.ENABLE_SHOW_Reception_Number) {
                                textCell.setTextAndValue(LocaleController.getString("AppNameCode", R.string.AppNameCode), user.username, phoneRow != -1 || groupingAndRemarksRow != -1, false);
                            }
                        }
                    } else if (position == phoneRow) {
                        TLRPC.User user = null;
                        if (userInfo != null && userInfo.user != null) {
                            user = userInfo.user;
                        }
                        if (user == null) {
                            user = getMessagesController().getUser(user_id);
                        }
                        if (user == null || TextUtils.isEmpty(user.phone)) {
                            textCell.setVisibility(View.GONE);
                        } else {
                            textCell.setText(LocaleController.getString("PhoneNumberSearch", R.string.PhoneNumberSearch) + ": " + user.phone, groupingAndRemarksRow != -1, false);
                        }
                    } else if (position == groupingAndRemarksRow) {
                        textCell.setTextAndValue(LocaleController.getString("GroupingAndRemarks", R.string.GroupingAndRemarks), userInfo != null && userInfo.getExtendBean() != null ? userInfo.getExtendBean().group_name : "", false, true);
                    } else if (position == hubRow) {
                        textCell.setText(LocaleController.getString("FriendHub", R.string.FriendHub), true, true);
                    } else if (position == signRow) {
                        textCell.setTextAndValue(LocaleController.getString("BioDesc", R.string.BioDesc), userInfo != null && !TextUtils.isEmpty(userInfo.about) ? userInfo.about : LocaleController.getString(R.string.BioNothing), false, false);
                    } else if (position == photosRow) {
                        textCell.setTextAndValue(LocaleController.getString("SharedPhotosAndVideos", R.string.SharedPhotosAndVideos), String.format("%d", lastMediaCount[MediaDataController.MEDIA_PHOTOVIDEO]), position != rowCount - 1, true);
                    } else if (position == filesRow) {
                        textCell.setTextAndValue(LocaleController.getString("FilesDataUsage", R.string.FilesDataUsage), String.format("%d", lastMediaCount[MediaDataController.MEDIA_FILE]), position != rowCount - 1, true);
                    } else if (position == linksRow) {
                        textCell.setTextAndValue(LocaleController.getString("SharedLinks", R.string.SharedLinks), String.format("%d", lastMediaCount[MediaDataController.MEDIA_URL]), position != rowCount - 1, true);
                    } else if (position == audioRow) {
                        textCell.setTextAndValue(LocaleController.getString("SharedAudioFiles", R.string.SharedAudioFiles), String.format("%d", lastMediaCount[MediaDataController.MEDIA_MUSIC]), position != rowCount - 1, true);
                    } else if (position == voiceRow) {
                        textCell.setTextAndValue(LocaleController.getString("AudioAutodownload", R.string.AudioAutodownload), String.format("%d", lastMediaCount[MediaDataController.MEDIA_AUDIO]), position != rowCount - 1, true);
                    } else if (position == groupRow) {
                        textCell.setTextAndValue(LocaleController.getString("GroupsInCommonTitle", R.string.GroupsInCommonTitle), String.format("%d个", userInfo != null ? userInfo.common_chats_count : 0), position != rowCount - 1, true);
                    } else if (position == encriptRow) {
                        IdenticonDrawable identiconDrawable = new IdenticonDrawable();
                        TLRPC.EncryptedChat encryptedChat = MessagesController.getInstance(currentAccount).getEncryptedChat((int) (dialog_id >> 32));
                        if (encryptedChat instanceof TLRPC.TL_encryptedChat) {
                            identiconDrawable.setEncryptedChat(encryptedChat);
                            textCell.setTextAndValueDrawable(LocaleController.getString("EncryptionKey", R.string.EncryptionKey), identiconDrawable, false);
                            textCell.setEnabled(true);
                        } else {
                            textCell.setTextAndValue(LocaleController.getString("EncryptionKey", R.string.EncryptionKey), "loading", false);
                            textCell.setEnabled(false);
                        }
                    } else if (position == moreInfoRow) {
                        textCell.setText(LocaleController.getString("MoreInformation", R.string.MoreInformation), position != rowCount - 1, true);
                    } else if (position == deleteContactRow) {
                        textCell.getTextView().setTextColor(mContext.getResources().getColor(R.color.color_item_menu_red_f74c31));
                        textCell.setText(LocaleController.getString("DeleteContact", R.string.DeleteContact), false, false);
                    }
                    if (user.self && position == rowCount - 3 || !user.self && position == rowCount - 1) {
                        view.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    }
                    break;
                }
                case 1: {
                    final TextView txtAccount = view.findViewById(R.id.tv_account);
                    final BackupImageView ivAvatar = view.findViewById(R.id.iv_avatar);
                    ivAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
                    ivAvatar.setPivotX(0);
                    ivAvatar.setPivotY(0);
                    ivAvatar.setContentDescription(LocaleController.getString("AccDescrProfilePicture", R.string.AccDescrProfilePicture));
                    mTvNickName = view.findViewById(R.id.tv_nick_name);
                    mTvNickName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                    ImageView ivGender = view.findViewById(R.id.iv_gender);
                    ivGender.setVisibility(View.GONE);
                    TextView tvUpdateTime = view.findViewById(R.id.tv_update_time);
                    MryRoundButton btnBotFollow = view.findViewById(R.id.btnBotFollow);
                    ImageView ivCall = view.findViewById(R.id.iv_call);
                    View divider = view.findViewById(R.id.divider);
                    divider.setBackgroundColor(Theme.getColor(Theme.key_divider));
                    if (phoneRow == -1 && appCodeRow == -1 && groupingAndRemarksRow == -1) {
                        divider.setVisibility(View.GONE);
                    }

                    ivCall.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton), PorterDuff.Mode.SRC_IN));
                    ivCall.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_actionBarDefaultSelector)));
                    ivCall.setOnClickListener(v -> {
                        TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(user_id);
                        if (user != null) {
                            startCall(user);
                        }
                    });
                    /*if (currentEncryptedChat != null) {
                        ivCall.setVisibility(View.GONE);
                    } else {
                        ivCall.setVisibility(userInfo != null && userInfo.phone_calls_available ? View.VISIBLE : View.GONE);
                    }*/
                    ivCall.setVisibility(View.GONE);

                    if (userInfo != null && userInfo.getExtendBean() != null) {
                        int sex = userInfo.getExtendBean().sex;
                        ivGender.setImageResource(sex == 1 ? R.mipmap.ic_male : sex == 2 ? R.mipmap.ic_female : 0);
                        ivGender.setVisibility(View.VISIBLE);
                    } else {
                        ivGender.setVisibility(View.GONE);
                    }

                    TLRPC.User user;
                    if (userInfo != null && userInfo.user != null) {
                        user = userInfo.user;
                    } else {
                        user = getMessagesController().getUser(user_id);
                    }

                    if (user != null && user.contact && user.username != null && !"null".equals(user.username)) {
                        txtAccount.setText(LocaleController.getString("AppNameCode", R.string.AppNameCode) + ":" + user.username);
                    } else {
                        txtAccount.setVisibility(View.GONE);
                    }
                    if (BuildVars.ENABLE_SHIELD_ACCOUNT_CONFIG) {
                        txtAccount.setVisibility(View.GONE);
                    }
                    if (user.self && position == rowCount - 3 || !user.self && position == rowCount - 1) {
                        view.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    }


                    if (user != null) {


                        AvatarDrawable avatarDrawable = new AvatarDrawable(user);
                        avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
                        ivAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);

                        if (user.bot) {
                            tvUpdateTime.setText(LocaleController.getString(R.string.Bot));
                        } else {
                            tvUpdateTime.setText(LocaleController.formatUserStatus(currentAccount, user, null));
                        }
                        mTvNickName.setText(user.first_name);

                        if (!user.contact || user.bot) {
                            ivCall.setVisibility(View.GONE);
                        }

                        if (user.bot && userInfo != null) {
                            btnBotFollow.setPrimaryRadiusAdjustBoundsStrokeStyle();
                            if (!userBlocked) {
                                btnBotFollow.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(getParentActivity(), R.mipmap.ic_bot_followed), null, null, null);
                                btnBotFollow.setStrokeData(AndroidUtilities.dp(0.5f), 0xffbbbbbb);
                                btnBotFollow.setTextColor(0xff787878);
                                btnBotFollow.setText(LocaleController.getString(R.string.attentioned));
                            } else {
                                btnBotFollow.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(getParentActivity(), R.mipmap.ic_bot_follow), null, null, null);
                                btnBotFollow.setStrokeData(AndroidUtilities.dp(0.5f), 0xffFA6400);
                                btnBotFollow.setTextColor(0xffFA6400);
                                btnBotFollow.setText(LocaleController.getString(R.string.attention));
                            }
                            if (btnBotFollow.getVisibility() != View.VISIBLE) {
                                btnBotFollow.setVisibility(View.VISIBLE);
                            }
                            btnBotFollow.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    if (!userBlocked) {
                                        List<String> arrList = new ArrayList<>();
                                        arrList.add(LocaleController.formatString("AreYouSureBlockContact3", R.string.AreYouSureBlockContact3, ContactsController.formatName(user.first_name, user.last_name)));
                                        arrList.add(LocaleController.getString("fc_cancel_followed", R.string.fc_cancel_followed));
                                        int[] iTextColor = new int[]{0xff8b8d99, 0xfff74c31};
                                        DialogCommonList dialogCommonList = new DialogCommonList(getParentActivity(), arrList, null, iTextColor, which -> {
                                            if (which == 1) {
                                                MessagesController.getInstance(currentAccount).blockUser(user_id);
                                            }
                                        }, DialogCommonList.STYLE_TRANS);
                                        dialogCommonList.setCancle(Color.parseColor("#222222"), 16);
                                        dialogCommonList.show();
                                    } else {
                                        MessagesController.getInstance(currentAccount).unblockUser(user_id);
                                        SendMessagesHelper.getInstance(currentAccount).sendMessage("/start", user_id, null, null, false, null, null, null, true, 0);
                                        finishFragment();
                                    }
                                }
                            });
                        } else {
                            if (btnBotFollow.getVisibility() != View.GONE) {
                                btnBotFollow.setVisibility(View.GONE);
                            }
                        }

                        final PhotoViewer.PhotoViewerProvider provider = new PhotoViewer.EmptyPhotoViewerProvider() {
                            @Override
                            public PhotoViewer.PlaceProviderObject getPlaceForPhoto(MessageObject messageObject, TLRPC.FileLocation fileLocation, int index, boolean needPreview) {
                                if (fileLocation == null || isFinishing()) {
                                    return null;
                                }

                                TLRPC.FileLocation photoBig = null;
                                if (user_id != 0) {
                                    TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(user_id);
                                    if (user != null && user.photo != null && user.photo.photo_big != null) {
                                        photoBig = user.photo.photo_big;
                                    }
                                } else if (dialog_id != 0) {
                                    TLRPC.Chat chat = MessagesController.getInstance(currentAccount).getChat((int) dialog_id);
                                    if (chat != null && chat.photo != null && chat.photo.photo_big != null) {
                                        photoBig = chat.photo.photo_big;
                                    }
                                }

                                if (photoBig != null && photoBig.local_id == fileLocation.local_id && photoBig.volume_id == fileLocation.volume_id && photoBig.dc_id == fileLocation.dc_id) {
                                    int[] coords = new int[2];
                                    ivAvatar.getLocationInWindow(coords);
                                    PhotoViewer.PlaceProviderObject object = new PhotoViewer.PlaceProviderObject();
                                    object.viewX = coords[0];
                                    object.viewY = coords[1];
                                    object.parentView = ivAvatar;
                                    object.imageReceiver = ivAvatar.getImageReceiver();
                                    if (user_id != 0) {
                                        object.dialogId = user_id;
                                    } else if (dialog_id != 0) {
                                        object.dialogId = (int) -dialog_id;
                                    }
                                    object.thumb = object.imageReceiver.getBitmapSafe();
                                    object.size = -1;
                                    object.radius = ivAvatar.getImageReceiver().getRoundRadius();
                                    object.scale = ivAvatar.getScaleX();
                                    return object;
                                }
                                return null;
                            }

                            @Override
                            public void willHidePhotoViewer() {
                                ivAvatar.getImageReceiver().setVisible(true, true);
                            }
                        };

                        ivAvatar.setOnClickListener(v -> {
                            if (!isFinishing()) {
                                if (user_id != 0) {
                                    TLRPC.User user1 = MessagesController.getInstance(currentAccount).getUser(user_id);
                                    if (user1.photo != null && user1.photo.photo_big != null) {
                                        PhotoViewer.getInstance().setParentActivity(getParentActivity());
                                        if (user1.photo.dc_id != 0) {
                                            user1.photo.photo_big.dc_id = user1.photo.dc_id;
                                        }
                                        PhotoViewer.getInstance().openPhoto(user1.photo.photo_big, provider);
                                    }
                                } else if (dialog_id != 0) {
                                    TLRPC.Chat chat = MessagesController.getInstance(currentAccount).getChat((int) dialog_id);
                                    if (chat.photo != null && chat.photo.photo_big != null) {
                                        PhotoViewer.getInstance().setParentActivity(getParentActivity());
                                        if (chat.photo.dc_id != 0) {
                                            chat.photo.photo_big.dc_id = chat.photo.dc_id;
                                        }
                                        PhotoViewer.getInstance().openPhoto(chat.photo.photo_big, provider);
                                    }
                                }
                            }
                        });
                    }

                    mTvNickName.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
                    break;
                }
                case 2:
                    MryTextCheckCell checkCell = (MryTextCheckCell) view;
                    if (position == notifyRow) {
                        SharedPreferences preferences = MessagesController.getNotificationsSettings(currentAccount);
                        long did;
                        if (dialog_id != 0) {
                            did = dialog_id;
                        } else {
                            did = user_id;
                        }
                        boolean enabled = false;
                        boolean hasOverride = preferences.contains("notify2_" + did);
                        int value = preferences.getInt("notify2_" + did, 0);
                        int delta = preferences.getInt("notifyuntil_" + did, 0);
                        if (value == 3 && delta != Integer.MAX_VALUE) {
                            delta -= ConnectionsManager.getInstance(currentAccount).getCurrentTime();
                            if (delta <= 0) {
                                enabled = true;
                            }
                        } else {
                            if (value == 0) {
                                if (hasOverride) {
                                    enabled = true;
                                } else {
                                    enabled = NotificationsController.getInstance(currentAccount).isGlobalNotificationsEnabled(did);
                                }
                            } else if (value == 1) {
                                enabled = true;
                            } else if (value == 2) {
                                enabled = false;
                            } else {
                                enabled = false;
                            }
                        }
                        checkCell.setTextAndCheck(LocaleController.getString("MessageNotifications", R.string.MessageNotifications), enabled, true);
                    } else if (position == blockRow) {
                        checkCell.setTextAndCheck(userBlocked ? LocaleController.getString("RemoveToBlacklist", R.string.RemoveToBlacklist) : LocaleController.getString("AddToBlacklist", R.string.AddToBlacklist), userBlocked, !user.contact && fromType == AddContactsInfoActivity.FROM_GROUP ? false : position != rowCount - 1);
                        if (position == rowCount - 1) {
                            checkCell.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                        }
                    }
                    break;
                case 4:
                    ImageView ivSend = view.findViewById(R.id.iv_send);
                    MryTextView tvSend = view.findViewById(R.id.tv_send);
                    if (position == sendToSelfRow) {
                        view.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == addContactsRow) {
                        tvSend.setText(LocaleController.getString("AddToContacts", R.string.AddToContacts));
                        ivSend.setVisibility(View.GONE);
                        view.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));

                    }
                    break;
                case 8:
                    PhotoCell photoCell = (PhotoCell) view;
                    photoCell.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    photoCell.setText(LocaleController.getString("FriendHub", R.string.FriendHub), true);
                    photoCell.setData(albumUrls == null ? new ArrayList<>() : albumUrls);
                    photoCell.setListener(new PhotoCell.OnPhotoCellClickListener() {
                        @Override
                        public void onPhotoClick(ImageView view, int position, String url) {
                            if (user == null && user_id == 0) {
                                return;
                            }
                            if (user_id == getUserConfig().getClientUserId()) {
                                presentFragment(new FcPageMineActivity());
                            } else {
                                presentFragment(new FcPageOthersActivity(user_id, user.access_hash));
                            }
                        }
                    });
//                    photoCell.setTextAndValue(LocaleController.getString("FriendHub", R.string.FriendHub), "", true, true);

                    break;
            }
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow) {
                return 1;
            } else if (position == notifyRow || position == blockRow) {
                return 2;
            } else if (position == hubEmptyRow || position == signEmptyRow || position == headerEmptyRow ||
                    position == sendToSelfEmptyRow || position == addContactsEmptyRow || position == encriptEmptyRow) {
                return 3;
            } else if (position == sendToSelfRow || position == addContactsRow) {
                return 4;
            } else if (position == hubRow) {
                return 8;
            } else {
                return 0;
            }
        }
    }

    private void startCall(TLRPC.User user) {
        List<String> list = new ArrayList<>();
        list.add(LocaleController.getString("menu_voice_chat", R.string.menu_voice_chat));
        list.add(LocaleController.getString("menu_video_chat", R.string.menu_video_chat));
        List<Integer> list1 = new ArrayList<>();
        list1.add(R.drawable.menu_voice_call);
        list1.add(R.drawable.menu_video_call);
        DialogCommonList dialogCommonList = new DialogCommonList(getParentActivity(), list, list1, Color.parseColor("#222222"), position -> {
            if (position == 0) {
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    if (user.mutual_contact) {
                        int currentConnectionState = ConnectionsManager.getInstance(currentAccount).getConnectionState();
                        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
                            ToastUtils.show(LocaleController.getString("visual_call_no_network", R.string.visual_call_no_network));
                        } else {
                            Intent intent = new Intent();
                            intent.setClass(getParentActivity(), VisualCallActivity.class);
                            intent.putExtra("CallType", 1);
                            ArrayList<Integer> ArrInputPeers = new ArrayList<>();
                            ArrInputPeers.add(user.id);
                            intent.putExtra("ArrayUser", ArrInputPeers);
                            intent.putExtra("channel", new ArrayList<Integer>());
                            getParentActivity().startActivity(intent);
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
                        int currentConnectionState = ConnectionsManager.getInstance(currentAccount).getConnectionState();
                        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
                            ToastUtils.show(LocaleController.getString("visual_call_no_network", R.string.visual_call_no_network));
                        } else {
                            Intent intent = new Intent();
                            intent.setClass(getParentActivity(), VisualCallActivity.class);
                            intent.putExtra("CallType", 2);
                            ArrayList<Integer> ArrInputPeers = new ArrayList<>();
                            ArrInputPeers.add(user.id);
                            intent.putExtra("ArrayUser", ArrInputPeers);
                            intent.putExtra("channel", new ArrayList<Integer>());
                            getParentActivity().startActivity(intent);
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
