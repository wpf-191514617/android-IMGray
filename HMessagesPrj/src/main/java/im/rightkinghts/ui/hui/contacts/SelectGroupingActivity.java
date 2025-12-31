package im.rightkinghts.ui.hui.contacts;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hcells.MryDividerCell;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/4/7 13:42
 * @description: 选择分组界面
 */

public class SelectGroupingActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    RecyclerListView listView;

    private static final int item_done = 1;
    private Context context;

    private ListAdapter listAdapter;
    private MryEmptyView emptyView;

    private TLRPC.User user;
    private int user_id;
    private int contactsHash;
    private List<TLRPCContacts.TL_contactsGroupInfo> groupInfos = new ArrayList<>();
    private TLRPCContacts.TL_contactsGroupInfo selectedGroup;
    private int defaultGroupId;

    private SelectGroupingActivityDelegate mDelegate;

    public SelectGroupingActivity(Bundle args) {
        super(args);
    }

    public interface SelectGroupingActivityDelegate {
        void onFinish(TLRPCContacts.TL_contactsGroupInfo group);
    }

    public void setDelegate(SelectGroupingActivityDelegate delegate) {
        this.mDelegate = delegate;
    }

    @Override
    public boolean onFragmentCreate() {
        swipeBackEnabled = false;
        if (arguments != null) {
            user_id = arguments.getInt("user_id");
            defaultGroupId = arguments.getInt("groupId");
        }
        user = getMessagesController().getUser(user_id);
        if (user == null) {
            return false;
        }
        getNotificationCenter().addObserver(this, NotificationCenter.groupingChanged);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        getNotificationCenter().removeObserver(this, NotificationCenter.groupingChanged);
        super.onFragmentDestroy();
    }

    @Override
    public View createView(Context context) {
        this.context = context;
        fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initActionBar();
        initEmptyView();
        initList();
        initData();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("SelectGrouping", R.string.SelectGrouping));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == item_done) {
                    if (selectedGroup != null && selectedGroup.group_id != defaultGroupId) {
                        saveGroup();
                    } else {
                        finishFragment();
                    }
                }
            }
        });
        actionBar.setBackTitle(LocaleController.getString("Cancel", R.string.Cancel));
        actionBar.getBackTitleTextView().setOnClickListener(v -> {
            if (selectedGroup != null && selectedGroup.group_id != defaultGroupId) {
                showSaveDialog();
            } else {
                finishFragment();
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(item_done, LocaleController.getString("Done", R.string.Done));
    }

    private void initList() {
        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context));
        listView.setAdapter(listAdapter = new ListAdapter());
        listView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        ((FrameLayout) fragmentView).addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10)));
        listView.setOnItemClickListener((view, position) -> {
            selectedGroup = groupInfos.get(position);
            if (listAdapter != null) {
                listAdapter.notifyDataSetChanged();
            }
        });
    }

    private void initEmptyView() {
        emptyView = new MryEmptyView(getParentActivity());
        emptyView.attach(this);
        emptyView.setEmptyText("暂无分组");
        emptyView.setEmptyBtnText(LocaleController.getString("AddGrouping", R.string.AddGrouping));
        emptyView.setEmptyResId(R.mipmap.img_empty_default);
        emptyView.setErrorResId(R.mipmap.img_empty_default);
        emptyView.setOnEmptyClickListener(isEmptyButton -> {
            if (isEmptyButton) {
                presentFragment(new CreateGroupingActivity());
            } else {
                getContacts();
            }
            return false;
        });
    }

    private void initData() {
        getContacts();
    }

    private void showSaveDialog() {
        WalletDialog dialog = new WalletDialog(getParentActivity());
        dialog.setMessage(LocaleController.getString("SaveGroupingChangeTips", R.string.SaveGroupingChangeTips));
        dialog.setPositiveButton(LocaleController.getString("Save", R.string.Save), (dialogInterface, i) -> saveGroup());
        dialog.setNegativeButton(LocaleController.getString("NotSave", R.string.NotSave), (dialogInterface, i) -> finishFragment());
        showDialog(dialog);
    }

    private void saveGroup() {
        if (user != null) {
            AlertDialog alertDialog = new AlertDialog(getParentActivity(), 3);
            TLRPCContacts.TL_setUserGroup req = new TLRPCContacts.TL_setUserGroup();
            req.group_id = selectedGroup.group_id;
            TLRPCContacts.TL_inputPeerUserChange inputPeer = new TLRPCContacts.TL_inputPeerUserChange();
            inputPeer.access_hash = user.access_hash;
            inputPeer.user_id = user.id;
            inputPeer.fist_name = user.first_name;
            req.users.add(inputPeer);
            int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                alertDialog.dismiss();
                if (error == null) {
                    if (response instanceof TLRPC.TL_boolTrue) {
                        if (mDelegate != null) {
                            mDelegate.onFinish(selectedGroup);
                        }
//                    getNotificationCenter().postNotificationName(NotificationCenter.groupingChanged);
                        finishFragment();
                    } else {
                        ToastUtils.show("修改分组失败，请稍后重试");
                    }
                } else {
                    ToastUtils.show(error.text);
                }
            }));
            getConnectionsManager().bindRequestToGuid(reqId, classGuid);
            alertDialog.setOnDismissListener(dialog1 -> getConnectionsManager().cancelRequest(reqId, true));
            showDialog(alertDialog);
        }
    }

    public void getContacts() {
        emptyView.showLoading();
        TLRPCContacts.TL_getContactsV1 req = new TLRPCContacts.TL_getContactsV1();
        req.hash = contactsHash;
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                if (response instanceof TLRPCContacts.TL_contactsV1) {
                    TLRPCContacts.TL_contactsV1 contacts = (TLRPCContacts.TL_contactsV1) response;
                    this.contactsHash = contacts.hash;
                    if (!contacts.users.isEmpty()) {
                        for (TLRPC.User user : contacts.users) {
                            getMessagesController().putUser(user, false);
                        }
                    }
                    groupInfos.clear();
                    groupInfos.addAll(contacts.group_infos);
                    if (groupInfos.isEmpty()) {
                        emptyView.showEmpty();
                    } else {
                        for (TLRPCContacts.TL_contactsGroupInfo groupInfo : groupInfos) {
                            if (groupInfo.group_id == defaultGroupId) {
                                selectedGroup = groupInfo;
                                break;
                            }
                        }
                        emptyView.showContent();
                    }
                    if (listAdapter != null) {
                        listAdapter.notifyDataSetChanged();
                    }
                }
            } else {
                emptyView.showError(error.text);
            }
        })), classGuid);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.groupingChanged) {
            getContacts();
        }
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_select_grouping, parent, false);
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            MryTextView tvGroupName = holder.itemView.findViewById(R.id.tv_group_name);
            ImageView ivSelector = holder.itemView.findViewById(R.id.iv_selector);
            MryDividerCell divider = holder.itemView.findViewById(R.id.divider);

            tvGroupName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            if (position == getItemCount() - 1) {
                divider.setVisibility(position != getItemCount() - 1 ? View.VISIBLE : View.GONE);
            }
            TLRPCContacts.TL_contactsGroupInfo groupInfo = groupInfos.get(position);
            tvGroupName.setText(groupInfo.title);
            ivSelector.setVisibility(selectedGroup != null && selectedGroup.group_id == groupInfo.group_id ? View.VISIBLE : View.GONE);
        }

        @Override
        public int getItemCount() {
            return groupInfos.size();
        }
    }

    @Override
    public boolean onBackPressed() {
        if (selectedGroup != null && selectedGroup.group_id != defaultGroupId) {
            showSaveDialog();
            return false;
        }
        return super.onBackPressed();
    }
}
