package im.rightkinghts.ui.hui.chats;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SendMessagesHelper;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.DialogsActivity;
import im.rightkinghts.ui.NewContactActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseSearchViewFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.adapters.DialogsAdapter;
import im.rightkinghts.ui.adapters.DialogsSearchAdapter;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.components.JoinGroupAlert;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.StickersAlert;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.contacts.ShareCardSelectContactActivity;
import im.rightkinghts.ui.hui.decoration.TopDecorationWithSearch;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.XDialog;
import im.rightkinghts.ui.hviews.search.MrySearchView;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2020/5/22 15:14
 * @last-modify-date: 2020/5/22 15:14
 * @description:
 */
public class UserProfileShareStepOneActivity extends BaseSearchViewFragment implements NotificationCenter.NotificationCenterDelegate {

    //分享联系人操作第一步，选择最近聊天记录，或者选择新的联系人
    private static final int STEP_ONE = 0;
    //分享恋人操作第二步，选择新的联系人进行分享
    private static final int STEP_TWO = 1;

    //是否可以进行多选操作，默认不行，以后可能会加
    private static boolean CanMultiSelect = false;


    //搜索container
    private FrameLayout searchLayout;

    private RecyclerListView rv;
    private DialogsAdapter mAdapter;
    private DialogsSearchAdapter mSearchAdapter;

    private MryEmptyView emptyView;

    //多选recyclerView
    private RecyclerListView rvMultiSelect;
    private AdapterMultiSelect mAdapterMultiSelect;

    //待分享的联系人
    private int mUserId;
    //当前执行分享联系人操作的第几步骤
    private int mStep;
    private ArrayList<Object> data = new ArrayList<>();
    private ArrayList<Object> searchData = new ArrayList<>();
    private ArrayList<Object> dataList = null;
    protected long lid = 0;

    public UserProfileShareStepOneActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        if (getArguments() != null) {
            mUserId = getArguments().getInt("user_id");
            mStep = getArguments().getInt("step");
        }
        getNotificationCenter().addObserver(this, NotificationCenter.dialogsNeedReload);
        getNotificationCenter().addObserver(this, NotificationCenter.updateInterfaces);
        getNotificationCenter().addObserver(this, NotificationCenter.encryptedChatUpdated);
        getNotificationCenter().addObserver(this, NotificationCenter.contactsDidLoad);
        getNotificationCenter().addObserver(this, NotificationCenter.appDidLogout);
        getNotificationCenter().addObserver(this, NotificationCenter.openedChatChanged);
        if (!DialogsActivity.dialogsLoaded[currentAccount]) {
            getMessagesController().loadGlobalNotificationsSettings();
            getMessagesController().loadDialogs(0, 0, 100, true);
            getMessagesController().loadHintDialogs();
            getContactsController().checkInviteText();
            getMediaDataController().loadRecents(MediaDataController.TYPE_FAVE, false, true, false);
            getMediaDataController().checkFeaturedStickers();
            DialogsActivity.dialogsLoaded[currentAccount] = true;
        }
        getMessagesController().loadPinnedDialogs(0, 0, null);
        mblnMove = false;
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        getNotificationCenter().removeObserver(this, NotificationCenter.dialogsNeedReload);
        getNotificationCenter().removeObserver(this, NotificationCenter.updateInterfaces);
        getNotificationCenter().removeObserver(this, NotificationCenter.encryptedChatUpdated);
        getNotificationCenter().removeObserver(this, NotificationCenter.contactsDidLoad);
        getNotificationCenter().removeObserver(this, NotificationCenter.appDidLogout);
        getNotificationCenter().removeObserver(this, NotificationCenter.openedChatChanged);
    }

    @Override
    public View createView(Context context) {
        FrameLayout container = new FrameLayout(context);
        fragmentView = container;
        container.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initEmptyView(context);
        initListRv(context);
        super.createView(context);
        return fragmentView;
    }

    private void initActionBar() {
        if (mStep == STEP_ONE) {
            actionBar.setTitle(LocaleController.getString(R.string.ShareFriendBusinessCard));
            actionBar.setBackTitle(LocaleController.getString(R.string.Cancel));
        } else {
            actionBar.setTitle(LocaleController.getString(R.string.SelectNewContactUser));
            actionBar.setBackButtonImage(R.mipmap.ic_back);
        }
        actionBar.setAllowOverlayTitle(false);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment(true);
                }
            }
        });
        actionBar.getBackTitleTextView().setOnClickListener(v -> finishFragmentFromUp(true));
    }

    private void getRecentlyContacterList(){
        int dialogsType = 3; //mStep == STEP_ONE ? 0 : 4;
        ArrayList<TLRPC.Dialog> array = DialogsActivity.getDialogsArray(currentAccount, dialogsType, 0, false);
        filterList(array);
    }

    protected void filterList(ArrayList<TLRPC.Dialog> array){
        TLRPC.User user;
        TLRPC.Chat chat;
        //TLRPC.EncryptedChat encryptedChat;
        if(array != null){
            for(TLRPC.Dialog dialog : array) {
                user = null;
                chat = null;

                long dialogId = dialog.id;
                if (dialogId != 0) {
                    int lower_id = (int) dialogId;
                    int high_id = (int) (dialogId >> 32);
                    if (lower_id != 0) {
                        if (lower_id < 0) {
                            chat = MessagesController.getInstance(currentAccount).getChat(-lower_id);
                        } else {
                            user = MessagesController.getInstance(currentAccount).getUser(lower_id);
                        }
                    } /*else {
                        encryptedChat = MessagesController.getInstance(currentAccount).getEncryptedChat(high_id);
                        if (encryptedChat != null) {
                            user = MessagesController.getInstance(currentAccount).getUser(encryptedChat.user_id);
                        }
                    }*/
                }
                if(user != null){
                    if(user.id != UserConfig.getInstance(currentAccount).getCurrentUser().id && user.id != 777000){
                        data.add(user);
                    }
                }else if(chat != null && ChatObject.canSendMessages(chat)){
                    if(chat.default_banned_rights.embed_links && ChatObject.hasAdminRights(chat)) {  //分享链接权限被关闭但是群主和管理员可以分享到群
                        data.add(chat);
                    }else if(!chat.default_banned_rights.embed_links){      //分享链接权限未被关闭
                        data.add(chat);
                    }
                }
            }
        }
        dataList = data;
    }

    @Override
    protected MrySearchView getSearchView() {
        searchLayout = new FrameLayout(getParentActivity());
        searchLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        ((FrameLayout) fragmentView).addView(searchLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 55));
        searchView = new MrySearchView(getParentActivity());
        searchView.setHintText(LocaleController.getString("Search", R.string.Search));
        searchView.setCancelTextColor(Color.parseColor("#999999"));
        searchLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 35, Gravity.CENTER, 10, 10, 10, 10));
        return searchView;
    }

    @Override
    public void onTextChange(String value) {
        super.onTextChange(value);
        if(!TextUtils.isEmpty(value)){
            searchData.clear();
            TLRPC.User user = null;
            TLRPC.Chat chat = null;
            for(Object obj : data){
                if(obj instanceof TLRPC.User){
                    user = (TLRPC.User) obj;
                    if(user.first_name.contains(value))
                        searchData.add(user);
                }else if(obj instanceof TLRPC.Chat){
                    chat = (TLRPC.Chat) obj;
                    if(chat.title.contains(value))
                        searchData.add(chat);
                }
            }
            dataList = searchData;
            if (rv.getAdapter() != null) {
                rv.getAdapter().notifyDataSetChanged();
            }
        }else{
            dataList = data;
            if (rv.getAdapter() != null) {
                rv.getAdapter().notifyDataSetChanged();
            }
        }
    }

    @Override
    public void onSearchCollapse() {
        super.onSearchCollapse();
        dataList = data;
        if (rv.getAdapter() != null) {
            rv.getAdapter().notifyDataSetChanged();
        }
    }

    private void initEmptyView(Context context) {
        emptyView = new MryEmptyView(context);
        emptyView.attach((ViewGroup) fragmentView);
    }

    private void initListRv(Context context) {
        getRecentlyContacterList();
        rv = new RecyclerListView(context);
        rv.setTag("rv_list");
        rv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        rv.setLayoutManager(new LinearLayoutManager(context));
        rv.addItemDecoration(new TopDecorationWithSearch());
        rv.setVerticalScrollBarEnabled(false);
        rv.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        rv.setInstantClick(true);
        ((FrameLayout) fragmentView).addView(rv, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, AndroidUtilities.dp(10), 0, AndroidUtilities.dp(10), 0));
        rv.setOnItemClickListener((view, position) -> {
            if (rv == null || rv.getAdapter() == null || getParentActivity() == null) {
                return;
            }
            long dialog_id = 0;
            int message_id = 0;
            boolean isGlobalSearch = false;
            RecyclerView.Adapter adapter = rv.getAdapter();
            if (adapter == mAdapter) {
                TLObject object = mAdapter.getItem(position);
                if (object instanceof TLRPC.User) {
                    dialog_id = ((TLRPC.User) object).id;
                } else if (object instanceof TLRPC.Dialog) {
                    TLRPC.Dialog dialog = (TLRPC.Dialog) object;
                    if (dialog instanceof TLRPC.TL_dialogFolder) {
                        if (actionBar.isActionModeShowed()) {
                            return;
                        }
                        TLRPC.TL_dialogFolder dialogFolder = (TLRPC.TL_dialogFolder) dialog;
                        Bundle args = new Bundle();
                        args.putInt("folderId", dialogFolder.folder.id);
                        presentFragment(new MryDialogsActivity(args));
                        return;
                    }
                    dialog_id = dialog.id;
                } else if (object instanceof TLRPC.TL_recentMeUrlChat) {
                    dialog_id = -((TLRPC.TL_recentMeUrlChat) object).chat_id;
                } else if (object instanceof TLRPC.TL_recentMeUrlUser) {
                    dialog_id = ((TLRPC.TL_recentMeUrlUser) object).user_id;
                } else if (object instanceof TLRPC.TL_recentMeUrlChatInvite) {
                    TLRPC.TL_recentMeUrlChatInvite chatInvite = (TLRPC.TL_recentMeUrlChatInvite) object;
                    TLRPC.ChatInvite invite = chatInvite.chat_invite;
                    if (invite.chat == null && (!invite.channel || invite.megagroup) || invite.chat != null && (!ChatObject.isChannel(invite.chat) || invite.chat.megagroup)) {
                        String hash = chatInvite.url;
                        int index = hash.indexOf('/');
                        if (index > 0) {
                            hash = hash.substring(index + 1);
                        }
                        showDialog(new JoinGroupAlert(getParentActivity(), invite, hash, UserProfileShareStepOneActivity.this));
                        return;
                    } else {
                        if (invite.chat != null) {
                            dialog_id = -invite.chat.id;
                        } else {
                            return;
                        }
                    }
                } else if (object instanceof TLRPC.TL_recentMeUrlStickerSet) {
                    TLRPC.StickerSet stickerSet = ((TLRPC.TL_recentMeUrlStickerSet) object).set.set;
                    TLRPC.TL_inputStickerSetID set = new TLRPC.TL_inputStickerSetID();
                    set.id = stickerSet.id;
                    set.access_hash = stickerSet.access_hash;
                    showDialog(new StickersAlert(getParentActivity(), UserProfileShareStepOneActivity.this, set, null, null));
                    return;
                } else if (object instanceof TLRPC.TL_recentMeUrlUnknown) {
                    return;
                } else {
                    return;
                }
            } else if (adapter == mSearchAdapter) {
                Object obj = mSearchAdapter.getItem(position);
                isGlobalSearch = mSearchAdapter.isGlobalSearch(position);
                if (obj instanceof TLRPC.User) {
                    dialog_id = ((TLRPC.User) obj).id;
                } else if (obj instanceof TLRPC.Chat) {
                    dialog_id = -((TLRPC.Chat) obj).id;
                } else if (obj instanceof TLRPC.EncryptedChat) {
                    dialog_id = ((long) ((TLRPC.EncryptedChat) obj).id) << 32;
                } else if (obj instanceof MessageObject) {
                    MessageObject messageObject = (MessageObject) obj;
                    dialog_id = messageObject.getDialogId();
                    message_id = messageObject.getId();
                    mSearchAdapter.addHashtagsFromMessage(mSearchAdapter.getLastSearchString());
                } else if (obj instanceof String) {
                    String str = (String) obj;
                    if (mSearchAdapter.isHashtagSearch()) {
                        actionBar.openSearchField(str, false);
                    } else if (!str.equals("section")) {
                        NewContactActivity activity = new NewContactActivity();
                        activity.setInitialPhoneNumber(str);
                        presentFragment(activity);
                    }
                }
            }


            if(position == 0){
                ShareCardSelectContactActivity activity = new ShareCardSelectContactActivity(null);
                activity.setDelegate((user) -> {
                    lid = user.id;
                    showDialog(user);
                });
                presentFragment(activity);
            }
            if(position > 1){
                Object obj = dataList.get(position - 2);
                if(obj instanceof TLRPC.User){
                    lid = ((TLRPC.User)(obj)).id;
                }else{
                    lid = ((TLRPC.Chat)(obj)).id * -1;
                }
                showDialog(obj);
            }
            if (dialog_id == 0) {
                return;
            }
        });
        rv.setAdapter(new Adapter());
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {

    }


    private void showDialog(Object obj){
        XDialog.Builder builder = new XDialog.Builder(getParentActivity(), 15);
        //builder.setCustomViewOffset(12);
        View v = LayoutInflater.from(getParentActivity()).inflate(R.layout.dialog_share_contact, null);
        EditText etContent = v.findViewById(R.id.et_content);
        BackupImageView ivHead = v.findViewById(R.id.iv_head_img);
        ivHead.setRoundRadius(AndroidUtilities.dp(7.5f));
        TextView tvName = v.findViewById(R.id.tv_name);
        TextView tvCard = v.findViewById(R.id.tv_card);
        AvatarDrawable avatarDrawable = new AvatarDrawable();

        if(obj != null) {
            if(obj instanceof TLRPC.User) {
                TLRPC.User user = (TLRPC.User) obj;
                avatarDrawable.setInfo(user);
                ivHead.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
                tvName.setText(user.first_name);
                etContent.setHint(LocaleController.getString(R.string.share_contact_content));
            }else{
                TLRPC.Chat chat = (TLRPC.Chat) obj;
                avatarDrawable.setInfo(chat);
                ivHead.setImage(ImageLocation.getForChat(chat, false), "50_50", avatarDrawable, chat);
                tvName.setText(chat.title);
                etContent.setHint(LocaleController.getString(R.string.share_contact_content_group));
            }
        }

        tvCard.setText(String.format("[%s]%s", LocaleController.getString(R.string.share_contact_person_card), MessagesController.getInstance(currentAccount).getUser(mUserId).first_name));
        etContent.setBackground(ShapeUtils.create(Color.parseColor("#F6F7F9"), AndroidUtilities.dp(8)));
        builder.setView(v);
        builder.setPositiveButton(LocaleController.getString("Send", R.string.Send), (dialogInterface, i) -> {
            int currentConnectionState = ConnectionsManager.getInstance(UserConfig.selectedAccount).getConnectionState();
            if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
                ToastUtils.show(LocaleController.getString(R.string.visual_call_no_network));
                return;
            }
            startSendCard(etContent.getText().toString());
        });
        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
        XDialog dialog = builder.create();
        dialog.show();
    }

    private void startSendCard(String strContent) {
        final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        progressDialog.setLoadingText(LocaleController.getString(R.string.ApplySending));
//        TLRPC.TL_inputMediaShareContact req = new TLRPC.TL_inputMediaShareContact();
//        req.user_id = mUserId;
//        int reqId;
//        getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
//            if (error != null) {
//                progressDialog.dismiss();
//                ToastUtils.show("error");
//            } else {
//                progressDialog.setLoadingImage(getParentActivity().getResources().getDrawable(R.mipmap.ic_apply_send_done), AndroidUtilities.dp(30), AndroidUtilities.dp(20));
//                progressDialog.setLoadingText(LocaleController.getString(R.string.ApplySent));
//                fragmentView.postDelayed(() -> progressDialog.dismiss(), 2000);
//            }
//        })), classGuid);

        SendMessagesHelper.getInstance(currentAccount).sendMessage(MessagesController.getInstance(currentAccount).getUser(mUserId), lid, null, null, null, true, 0);
        //progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequest(reqId, true));
        if(!TextUtils.isEmpty(strContent)){
            SendMessagesHelper.getInstance(currentAccount).sendMessage(strContent, lid, null, null, true, null, null, null, true, 0);
        }

        progressDialog.show();
        progressDialog.setLoadingImage(getParentActivity().getResources().getDrawable(R.mipmap.ic_apply_send_done), AndroidUtilities.dp(30), AndroidUtilities.dp(20));
        progressDialog.setLoadingText(LocaleController.getString(R.string.ApplySent));
        progressDialog.setCanCacnel(false);
        fragmentView.postDelayed(() -> {
                progressDialog.dismiss();
                finishFragmentFromUp(true);
            }, 2000);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
        }
    }

    private class Adapter extends RecyclerListView.SelectionAdapter {
        //在线的联系人
        //private ArrayList<TLRPC.TL_contact> onlineContacts;
        //已选中的item项
        private ArrayList<Long> selectedDialogs;

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return true;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            //对话
            if (viewType == 1) {
                MryTextView tv = new MryTextView(getParentActivity());
                tv.setTextColor(Color.parseColor("#999999"));
                tv.setTextSize(13);
                tv.setText(LocaleController.getString(R.string.share_contact_recently_chat));
                view = new FrameLayout(getParentActivity());
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(35)));
                ((FrameLayout) view).addView(tv, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 0, 0, 0, 0));
            }
            //选择新的好友发送
            else if (viewType == 0){
                view = new FrameLayout(getParentActivity());
                view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(55)));
                view.setBackground(Theme.createRoundRectDrawable(7.5f, Theme.getColor(Theme.key_windowBackgroundWhite)));
                MryTextView tv = new MryTextView(getParentActivity());
                tv.setTextColor(Theme.key_windowBackgroundWhiteBlackText);
                tv.setTextSize(14);
                tv.setText(LocaleController.getString(R.string.SelectNewContactUserToSend));
                ((FrameLayout) view).addView(tv, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 12, 0, 0, 0));
                ImageView iv = new ImageView(getParentActivity());
                iv.setImageResource(R.mipmap.icon_arrow_right);
                ((FrameLayout) view).addView(iv, LayoutHelper.createFrame(7, 12, Gravity.CENTER_VERTICAL|Gravity.RIGHT, 10, 0, 12, 0));
            }else{
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recently_contacter, parent, false);
                view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(65)));
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            final int viewType = holder.getItemViewType();
//            if (viewType != 0) {
//                return;
//            }
            if(position > 1) {
                AvatarDrawable avatarDrawable = new AvatarDrawable();
                ColorTextView tvCount = holder.itemView.findViewById(R.id.tv_count);
                ColorTextView tvName = holder.itemView.findViewById(R.id.tv_name);
                ColorTextView tvPersonName = holder.itemView.findViewById(R.id.tv_person_name);
                ColorTextView tvState = holder.itemView.findViewById(R.id.tv_state);
                BackupImageView iv_Header = holder.itemView.findViewById(R.id.iv_head_img);
                iv_Header.setRoundRadius(AndroidUtilities.dp(7.5f));
                Object obj = dataList.get(position - 2);
                if(obj != null){
                    if(obj instanceof TLRPC.User) {
                        TLRPC.User user = (TLRPC.User) obj;
                        avatarDrawable.setInfo(user);
                        iv_Header.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
                        tvPersonName.setText(user.first_name);
                        boolean[] booleans = {false};
                        tvState.setText(LocaleController.formatUserStatusNew(currentAccount, user, booleans));
                        if(booleans[0])
                            tvState.setTextColor(Color.parseColor("#42B71E"));
                        else
                            tvState.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
                        tvCount.setText("");
                        tvName.setText("");
                    }else if(obj instanceof TLRPC.Chat){
                        TLRPC.Chat chat = (TLRPC.Chat) obj;
                        avatarDrawable.setInfo(chat);
                        iv_Header.setImage(ImageLocation.getForChat(chat, false), "50_50", avatarDrawable, chat);
                        tvName.setText(chat.title);
                        tvPersonName.setText("");
                        tvState.setText("");
                        tvCount.setText(String.format("(%s)", LocaleController.formatString("share_contact_person", R.string.share_contact_person, chat.participants_count)));
                    }
                }
            }
        }

        @Override
        public int getItemCount() {
//            int dialogsType = 3; //mStep == STEP_ONE ? 0 : 4;
//            ArrayList<TLRPC.Dialog> array = DialogsActivity.getDialogsArray(currentAccount, dialogsType, 0, false);
//            filterList(array);
            int dialogsCount = dataList.size();
            if (dialogsCount == 0 && MessagesController.getInstance(currentAccount).isLoadingDialogs(0)) {
                //onlineContacts = null;
                return 0;
            }
            //int count = dialogsCount;
//            if (!MessagesController.getInstance(currentAccount).isDialogsEndReached(0) || dialogsCount == 0) {
//                count++;
//            }
            return dialogsCount + 2;
        }

        @Override
        public int getItemViewType(int position) {
            //return position == 0 ? 1 : 0;
            return position;
        }

    }


    private class AdapterMultiSelect extends RecyclerListView.SelectionAdapter {

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return null;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        }

        @Override
        public int getItemCount() {
            return 0;
        }
    }


}
