package im.rightkinghts.ui.hui.contacts;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseSearchViewFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.cells.DividerCell;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.CharacterParser;
import im.rightkinghts.ui.hviews.MryEmptyTextProgressView;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.XDialog;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @date : 2019/10/23 11:00
 * @description :
 * 显示电话簿中，电话号码的注册情况
 * {@link AddContactsActivity}
 * {@link NewFriendsActivity}
 */
public class PhonebookUsersActivity extends BaseSearchViewFragment implements NotificationCenter.NotificationCenterDelegate {

    @BindView(R.id.listview)
    RecyclerListView listView;
    @BindView(R.id.searchView)
    MrySearchView searchView;
    @BindView(R.id.searchLayout)
    FrameLayout searchLayout;
    @BindView(R.id.emptyView)
    MryEmptyTextProgressView mEmptyView;
    @BindView(R.id.sideBar)
    SideBar mSideBar;
    @BindView(R.id.tv_char)
    MryTextView mTvChar;
    private LinearLayoutManager layoutManager;
    private ListAdapter listViewAdapter;
    private AlertDialog permissionDialog;

    private boolean checkPermission = true;
    private boolean askAboutContacts = true;

    private ArrayList<TLRPC.User> phoneBookUsers = new ArrayList<>();
    private HashMap<String, ArrayList<TLRPC.User>> map = new HashMap<>();
    private ArrayList<String> mapKeysList = new ArrayList<>();
    private HashMap<String, TLRPC.TL_inputPhoneContact> inputPhoneContactsMap = new HashMap<>();

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactAboutPhonebookLoaded);
        checkPermission = UserConfig.getInstance(currentAccount).syncContacts;
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactAboutPhonebookLoaded);
    }

    @Override
    public void onResume() {
        super.onResume();
        mEmptyView.showProgress();
        if (checkPermission && Build.VERSION.SDK_INT >= 23) {
            Activity activity = getParentActivity();
            if (activity != null) {
                checkPermission = false;
                if (activity.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                    if (activity.shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)) {
                        AlertDialog.Builder builder = AlertsCreator.createContactsPermissionDialog(activity, param -> {
                            askAboutContacts = param != 0;
                            if (param == 0) {
                                return;
                            }
                            askForPermissons(false);
                        });
                        showDialog(permissionDialog = builder.create());
                    } else {
                        askForPermissons(true);
                    }
                } else {
                    ContactsController.getInstance(currentAccount).checkPhonebookUsers();
                }
            }
        } else {
            mEmptyView.showTextView();
        }
    }

    @TargetApi(Build.VERSION_CODES.M)
    private void askForPermissons(boolean alert) {
        Activity activity = getParentActivity();
        if (activity == null || !UserConfig.getInstance(currentAccount).syncContacts || activity.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (alert && askAboutContacts) {
            AlertDialog.Builder builder = AlertsCreator.createContactsPermissionDialog(activity, param -> {
                askAboutContacts = param != 0;
                if (param == 0) {
                    return;
                }
                askForPermissons(false);
            });
            showDialog(builder.create());
            return;
        }
        ArrayList<String> permissons = new ArrayList<>();
        permissons.add(Manifest.permission.READ_CONTACTS);
        String[] items = permissons.toArray(new String[0]);
        activity.requestPermissions(items, 1);
    }

    @Override
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 1) {
            for (int a = 0; a < permissions.length; a++) {
                if (grantResults.length <= a) {
                    continue;
                }
                if (Manifest.permission.READ_CONTACTS.equals(permissions[a])) {
                    if (grantResults[a] == PackageManager.PERMISSION_GRANTED) {
                        ContactsController.getInstance(currentAccount).checkPhonebookUsers();
                    } else {
                        MessagesController.getGlobalNotificationsSettings().edit().putBoolean("askAboutContacts", askAboutContacts = false).commit();
                    }
                }
            }
        }
    }

    private void groupingUsers(ArrayList<TLRPC.User> users) {
        if (users == null) {
            return;
        }
        mapKeysList.clear();
        map.clear();
        for (TLRPC.User user : users) {
            // FIXME: 2020/4/26 待后台返回phone
            String key = UserObject.getFirstName(user);
            key = CharacterParser.getInstance().getSelling(key);
            if (key.length() > 1) {
                key = key.substring(0, 1);
            }
            if (key.length() == 0) {
                key = "#";
            } else {
                key = key.toUpperCase();
            }
            ArrayList<TLRPC.User> arr = map.get(key);
            if (arr == null) {
                arr = new ArrayList<>();
                map.put(key, arr);
                mapKeysList.add(key);
            }
            arr.add(user);
        }
    }

    @Override
    public void onBeginSlide() {
        super.onBeginSlide();
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
        }
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_phone_book_users_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        super.createView(context);
        initActionbar();
        initEmptyView();
        initSideBar();
        initList();
        return fragmentView;
    }

    private void initSideBar() {
        mSideBar.setTextView(mTvChar);
        mSideBar.setOnTouchingLetterChangedListener(s -> {
            if ("↑".equals(s)) {
                listView.scrollToPosition(0);
            } else if ("☆".equals(s)) {

            } else {
                int section = listViewAdapter.getSectionForChar(s.charAt(0));
                int position = listViewAdapter.getPositionForSection(section);
                if (position != -1) {
                    listView.getLayoutManager().scrollToPosition(position);
                }
            }
        });
    }

    @Override
    protected MrySearchView getSearchView() {
        searchView.setHintText(LocaleController.getString("Search", R.string.Search));
        searchLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        return searchView;
    }

    @Override
    protected void initSearchView() {
        super.initSearchView();
    }

    /**
     *
     * @date 2019/11/18 10:23
     * <p>
     * @description 初始化标题栏
     */
    private void initActionbar() {
        actionBar.setTitle(LocaleController.getString("AppContacts", R.string.AppContacts));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    private void initEmptyView() {
        mEmptyView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        mEmptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
//        mEmptyView.setShowAtCenter(true);
        mEmptyView.setTopImage(R.mipmap.img_empty_default);
    }

    /**
     *
     * @date 2019/11/18 10:21
     * <p>
     * @description 初始化列表和空数据显示视图
     */
    private void initList() {
        listView.setEmptyView(mEmptyView);
        listView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        listView.setHasFixedSize(true);
        listView.setNestedScrollingEnabled(false);
        listView.setVerticalScrollBarEnabled(false);
        layoutManager = new LinearLayoutManager(fragmentView.getContext(), LinearLayoutManager.VERTICAL, false);
        listView.setLayoutManager(layoutManager);
        listViewAdapter = new ListAdapter(getParentActivity());
        listViewAdapter.setList(mapKeysList, map);

        listView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        listView.requestDisallowInterceptTouchEvent(true);
        listView.setDisallowInterceptTouchEvents(true);
        listView.setDisableHighlightState(true);
        listView.setAdapter(listViewAdapter);

        listView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            private boolean scrollingManually;

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int firstPosition = layoutManager.findFirstVisibleItemPosition();
                String s = listViewAdapter.getLetter(firstPosition);
                mSideBar.setChooseChar(s);
            }
        });
        listViewAdapter.notifyDataSetChanged();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.contactAboutPhonebookLoaded) {
            phoneBookUsers = (ArrayList<TLRPC.User>) args[0];
            inputPhoneContactsMap = (HashMap<String, TLRPC.TL_inputPhoneContact>) args[1];
            groupingUsers(phoneBookUsers);
            listViewAdapter.setList(mapKeysList, map);
            listViewAdapter.notifyDataSetChanged();
            mEmptyView.showTextView();
        }
    }

    private class ListAdapter extends RecyclerListView.SectionsAdapter {

        private Context mContext;
        private ArrayList<String> list;
        private HashMap<String, ArrayList<TLRPC.User>> updateMaps;

        public void setList(ArrayList<String> list, HashMap<String, ArrayList<TLRPC.User>> map) {
            this.list = list;
            this.updateMaps = map;
        }

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public int getItemCount() {
            int count = 0;
            if (updateMaps != null) {
                for (String item : list) {
                    count += updateMaps.get(item).size();
                }
            }
            return count;
        }

        @Override
        public int getSectionCount() {
            return list.size();
        }

        @Override
        public int getCountForSection(int section) {
            return updateMaps.get(list.get(section)).size();
        }

        public int getSectionForChar(char section) {
            for (int i = 0; i < getSectionCount(); i++) {
                String sortStr = list.get(i);
                char firstChar = sortStr.toUpperCase().charAt(0);
                if (firstChar == section) {
                    return i;
                }
            }
            return -1;
        }

        public int getPositionForSection(int section) {
            if (section == -1) {
                return -1;
            }
            int positionStart = 0;
            for (int i = 0; i < getSectionCount(); i++) {
                if (i >= section) {
                    return positionStart;
                }
                int count = getCountForSection(i);
                positionStart += count;
            }
            return -1;
        }

        @Override
        public boolean isEnabled(int section, int row) {
            return true;
        }

        @Override
        public int getItemViewType(int section, int position) {
            return 1;
        }

        @Override
        public Object getItem(int section, int position) {
            String key = list.get(section);
            ArrayList<TLRPC.User> updates = updateMaps.get(key);
            return updates.get(position);
        }

        @Override
        public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
            switch (holder.getItemViewType()) {
                case 1:
                    RelativeLayout rlMainLayout = holder.itemView.findViewById(R.id.rlMainLayout);
                    BackupImageView avatar = holder.itemView.findViewById(R.id.avatarImage);
                    avatar.setRoundRadius(AndroidUtilities.dp(7.5f));
                    TextView nameText = holder.itemView.findViewById(R.id.nameText);
                    TextView appCodeNameText = holder.itemView.findViewById(R.id.bioText);
                    MryRoundButton statusBtn = holder.itemView.findViewById(R.id.statusText);
                    TextView statusText2 = holder.itemView.findViewById(R.id.statusText2);
                    DividerCell divider = holder.itemView.findViewById(R.id.divider);

                    nameText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                    appCodeNameText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
                    statusBtn.setPrimaryRoundFillStyle(AndroidUtilities.dp(26));
                    statusText2.setTextColor(0xffb7b7b7);
                    RelativeLayout.LayoutParams lp1 = (RelativeLayout.LayoutParams) statusBtn.getLayoutParams();
                    lp1.rightMargin = AndroidUtilities.dp(27.5f);
                    statusBtn.setLayoutParams(lp1);
                    RelativeLayout.LayoutParams lp2 = (RelativeLayout.LayoutParams) statusText2.getLayoutParams();
                    lp2.rightMargin = AndroidUtilities.dp(27.5f);
                    statusText2.setLayoutParams(lp2);
                    if (position == getItemCount() - 1) {
                        divider.setVisibility(View.GONE);
                    }

                    TLRPC.User user = (TLRPC.User) getItem(section, position);
                    AvatarDrawable avatarDrawable = new AvatarDrawable(user);
                    avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
                    avatar.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
                    TLRPC.TL_inputPhoneContact contact = inputPhoneContactsMap.get(user.phone);
                    if (contact != null) {
                        nameText.setText(contact.last_name + contact.first_name);
                    }
                    appCodeNameText.setText(TextUtils.isEmpty(user.first_name) ? "" : LocaleController.getString("AppName", R.string.AppName) + ": " + user.first_name);

                    if (!user.mutual_contact) {
                        statusBtn.setText(LocaleController.getString("Add", R.string.Add));
                        statusBtn.setVisibility(View.VISIBLE);
                        statusText2.setVisibility(View.GONE);
                    } else {
                        statusText2.setText(LocaleController.getString("AddedContacts", R.string.AddedContacts));
                        statusBtn.setVisibility(View.GONE);
                        statusText2.setVisibility(View.VISIBLE);
                    }

                    statusBtn.setOnClickListener(v -> {
                        startContactApply("hello", user);
                        Bundle bundle = new Bundle();
                        bundle.putInt("from_type", AddContactsInfoActivity.FROM_BOOK);
                        AddContactsInfoActivity addContactsInfoActivity = new AddContactsInfoActivity(bundle, user);
                        presentFragment(addContactsInfoActivity);

                    });

                    break;
            }
        }

        @Override
        public View getSectionHeaderView(int section, View view) {
            return null;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 1:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_contacts_apply_layout, parent, false);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(65)));
                    break;
            }
            return new RecyclerListView.Holder(view);
        }


        @Override
        public String getLetter(int position) {
            int section = getSectionForPosition(position);
            if (section == -1) {
                return null;
            }
            return list.get(section);
        }


        @Override
        public int getPositionForScrollProgress(float progress) {
            return (int) (getItemCount() * progress);
        }

        @Override
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
        }
    }

    /**
     * 执行添加联系人操作
     *
     * <p>
     *
     * @param greet 打招呼内容
     * @param user  申请对象
     *
     * @date 2019/12/6 14:22
     * </p>
     */
    private void startContactApply(String greet, TLRPC.User user) {
        final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        TLRPCContacts.ContactsRequestApply req = new TLRPCContacts.ContactsRequestApply();
        req.flag = 0;
        //req.phone = user.phone;
        req.from_type = 2;
        req.inputUser = getMessagesController().getInputUser(user);
        req.first_name = user.first_name;
        req.last_name = user.first_name;
        req.greet = greet;
        req.group_id = 0;
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                progressDialog.dismiss();
                XDialog.Builder builder = new XDialog.Builder(getParentActivity());
                builder.setMessage(LocaleController.getString("friends_apply_fail", R.string.friends_apply_fail));
                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                builder.create().show();
            } else {
                progressDialog.dismiss();
                if (response instanceof TLRPCContacts.ContactApplyResp) {
                    TLRPCContacts.ContactApplyResp res = (TLRPCContacts.ContactApplyResp) response;
                    // 保存ApplyId
                    getMessagesController().saveContactsAppliesId(res.applyInfo.id);
                }
            }
        });

        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequest(reqId, true));
        try {
            progressDialog.show();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    @Override
    public void onSearchExpand() {
        mEmptyView.setText(LocaleController.getString("NoResult", R.string.NoResult));
    }

    @Override
    public void onSearchCollapse() {
        mEmptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
        groupingUsers(phoneBookUsers);
        if (listViewAdapter != null) {
            listViewAdapter.setList(mapKeysList, map);
            listViewAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onTextChange(String text) {
        if (!TextUtils.isEmpty(text)) {
            ArrayList<TLRPC.User> searchedUsers = new ArrayList<>();
            for (TLRPC.User user : phoneBookUsers) {
                TLRPC.TL_inputPhoneContact contact = inputPhoneContactsMap.get(user.phone);
                if (contact != null) {
                    String name = contact.last_name == null ? "" : contact.last_name + contact.first_name == null ? "" : contact.first_name;
                    if (name.contains(text) || name.toLowerCase().contains(text)) {
                        searchedUsers.add(user);
                    }
                }
            }
            groupingUsers(searchedUsers);
            if (listViewAdapter != null) {
                listViewAdapter.setList(mapKeysList, map);
                listViewAdapter.notifyDataSetChanged();
            }
        }
    }
}
