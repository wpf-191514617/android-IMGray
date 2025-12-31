package im.rightkinghts.ui.hui.chats;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.CommonGroupsActivity;
import im.rightkinghts.ui.MediaActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hcells.TextSettingCell;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;

/**
 * Copyright (C), 2020,
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020/4/21 14:29
 * @description: 个人信息更多信息界面
 */
public class MoreUserInfoActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    private TLRPCContacts.CL_userFull_v1 userInfo;

    private int userId;
    private long dialog_id;
    private int[] lastMediaCount;

    private int rowCount;

    private int shareMediaRow;
    private int groupRow;
    private int sourceRow;
    private ListAdapter adapter;
    private MediaActivity.SharedMediaData[] sharedMediaData;

    public MoreUserInfoActivity(int userId, long dialog_id, int[] lastMediaCount) {
        this.userId = userId;
        this.dialog_id = dialog_id;
        this.lastMediaCount = lastMediaCount;
    }

    @Override
    public boolean onFragmentCreate() {
        if (userInfo == null) {
            TLRPC.UserFull full = MessagesController.getInstance(currentAccount).getUserFull(getUserConfig().getClientUserId());
            if (full instanceof TLRPCContacts.CL_userFull_v1) {
                userInfo = (TLRPCContacts.CL_userFull_v1) full;
            }
            if (userInfo == null) {
                MessagesController.getInstance(currentAccount).loadFullUser(getUserConfig().getClientUserId(), classGuid, true);
            }
            getNotificationCenter().addObserver(this, NotificationCenter.userFullInfoDidLoad);
        }
        sharedMediaData = new MediaActivity.SharedMediaData[5];
        for (int a = 0; a < sharedMediaData.length; a++) {
            sharedMediaData[a] = new MediaActivity.SharedMediaData();
            sharedMediaData[a].setMaxId(0, dialog_id != 0 ? Integer.MIN_VALUE : Integer.MAX_VALUE);
        }
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initList(context);
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("MoreInformation", R.string.MoreInformation));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    private void initList(Context context) {
        RecyclerListView listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context));
        listView.setAdapter(adapter = new ListAdapter(context));
        listView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        ((FrameLayout) fragmentView).addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10)));
        listView.setOnItemClickListener((view, position) -> {
            if (position == shareMediaRow) {
                Bundle args = new Bundle();
                if (userId != 0) {
                    args.putLong("dialog_id", dialog_id != 0 ? dialog_id : userId);
                }
                int[] media = new int[MediaDataController.MEDIA_TYPES_COUNT];
                System.arraycopy(lastMediaCount, 0, media, 0, media.length);
                MediaActivity mediaActivity = new MediaActivity(args, media, sharedMediaData, MediaDataController.MEDIA_PHOTOVIDEO);
                presentFragment(mediaActivity);
            } else if (position == groupRow) {
                presentFragment(new CommonGroupsActivity(userId));
            }
        });
        updateRow();
    }

    private void updateRow() {
        rowCount = 0;

        shareMediaRow = -1;
        groupRow = -1;
        sourceRow = -1;

        shareMediaRow = rowCount++;
        groupRow = rowCount++;
        sourceRow = rowCount++;

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    public void setUserInfo(TLRPCContacts.CL_userFull_v1 userInfo) {
        this.userInfo = userInfo;
    }

    @Override
    public void onFragmentDestroy() {
        getNotificationCenter().removeObserver(this, NotificationCenter.userFullInfoDidLoad);
        super.onFragmentDestroy();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFullInfoDidLoad) {
            int userId = (int) args[0];
            if (userId == getUserConfig().getClientUserId() && args[1] instanceof TLRPCContacts.CL_userFull_v1) {
                userInfo = (TLRPCContacts.CL_userFull_v1) args[1];
                updateRow();
            }
        }
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {
        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            int position = holder.getAdapterPosition();
            return position == shareMediaRow || position == groupRow;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 0:
                    view = new TextSettingCell(mContext);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            int viewType = holder.getItemViewType();
            switch (viewType) {
                case 0:
                    TextSettingCell cell = (TextSettingCell) holder.itemView;
                    if (position == shareMediaRow) {
                        cell.setText(LocaleController.getString("SharedMedia", R.string.SharedMedia), position != rowCount - 1, true);
                    } else if (position == groupRow) {
                        TLRPC.UserFull userFull = getMessagesController().getUserFull(userId);
                        cell.setTextAndValue(LocaleController.getString("GroupsInCommonTitle", R.string.GroupsInCommonTitle), userFull != null ? String.valueOf(userFull.common_chats_count) : "", position != rowCount - 1, true);
                    } else if (position == sourceRow) {
                        String sourceStr = "";
                        if (userInfo != null) {
                            TLRPCContacts.CL_userFull_v1_Bean extendBean = userInfo.getExtendBean();
                            if (extendBean != null) {
                                int source = extendBean.source;
                                switch (source) {
                                    case AddContactsInfoActivity.FROM_QR_CODE:
                                        sourceStr = LocaleController.getString(R.string.AddContactByScanQrCode);
                                        break;
                                    case AddContactsInfoActivity.FROM_GROUP:
                                        sourceStr = LocaleController.getString(R.string.AddContactByGroup);
                                        break;
                                    case AddContactsInfoActivity.FROM_PHONE_SEARCH:
                                        sourceStr = LocaleController.getString(R.string.AddContactByPhoneNumber);
                                        break;
                                    case AddContactsInfoActivity.FROM_APP_CODE_SEARCH:
                                        sourceStr = LocaleController.getString(R.string.AddContactByAccount);
                                        break;
                                    case AddContactsInfoActivity.FROM_NEARBY:
                                        sourceStr = LocaleController.getString(R.string.AddContactByNearBy);
                                        break;
                                    case AddContactsInfoActivity.FROM_BOOK:
                                        sourceStr = LocaleController.getString(R.string.AddContactByPhoneBook);
                                        break;
                                }
                            }
                        }
                        cell.setTextAndValue(LocaleController.getString("FriendSource", R.string.FriendSource), sourceStr, position != rowCount - 1, false);
                    }
                    break;
            }
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }
    }
}
