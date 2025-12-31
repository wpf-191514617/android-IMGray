package im.rightkinghts.ui.hui.contacts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import butterknife.BindView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.cells.DividerCell;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.decoration.StickyDecoration;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.XDialog;
import im.rightkinghts.ui.hviews.slidemenu.SwipeLayout;
import im.rightkinghts.ui.fragments.ContactsFragment;

/**
 * Copyright (C), 2019,
 * <p>
 *
 * @date : 2019/10/23 11:00
 * @description :
 * 显示好友请求记录
 * {@link LaunchActivity} 好友请求通知的跳转
 * {@link ContactsFragment} 查看新的朋友
 */
public class NewFriendsActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    @BindView(R.id.listview)
    RecyclerListView listview;
    @BindView(R.id.progressBar)
    RadialProgressView progressBar;
    @BindView(R.id.emptyLayout)
    LinearLayout emptyLayout;
    @BindView(R.id.tvEmptyText)
    MryTextView tvEmptyText;

    private final int item_add = 1;

    private ListAdapter adapter;

    private ArrayList<TLRPCContacts.ContactApplyInfo> contactsApplyInfos = new ArrayList<>();

    private boolean searching;
    private boolean searchWas;
    private ArrayList<TLRPC.User> users = new ArrayList<>();
    private HashMap<Integer, TLRPC.User> userMap = new HashMap<>();

    private HashMap<String, ArrayList<TLRPCContacts.ContactApplyInfo>> map = new HashMap<>();
    private ArrayList<String> mapKeysList = new ArrayList<>();

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();

        /*contactsApplyInfos = getMessagesStorage().getContactsApplyInfos();
        ArrayList<Integer> ids = new ArrayList<>();
        for (TLRPCContacts.ContactApplyInfo contactsApplyInfo : contactsApplyInfos) {
            ids.add(contactsApplyInfo.from_peer.user_id);
        }
        users = getMessagesStorage().getUsers(ids);
        for (TLRPC.User user : users) {
            userMap.put(user.id, user);
        }
        groupingApplyInfos(contactsApplyInfos);*/

        // 通知服务器查看到最大id
        notifyServerClearUnread();
        // 清空本地未读数
        getMessagesController().handleUpdatesContactsApply(0);
        getNotificationCenter().postNotificationName(NotificationCenter.contactApplyUpdateCount, 0);
        // 获取记录
        getMessagesController().getContactsApplyDifferenceV2(true, true, false);

        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactApplyUpdateState);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactApplyUpdateReceived);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactApplieReceived);
        getNotificationCenter().addObserver(this, NotificationCenter.contactApplyUpdateCount);

        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactApplyUpdateState);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactApplyUpdateReceived);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactApplieReceived);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactApplyUpdateCount);

        // 清空本地未读数
        getMessagesController().handleUpdatesContactsApply(0);
        getNotificationCenter().postNotificationName(NotificationCenter.contactApplyUpdateCount, 0);
    }


    /**
     * 对好友申请记录进行排序（根据申请时间区分）
     * 以3天为界限进行分组，分为 “近三天” 和 “三天前”
     *
     * @param applyInfos 好友申请记录
     */
    private void groupingApplyInfos(ArrayList<TLRPCContacts.ContactApplyInfo> applyInfos) {
        if (applyInfos == null) {
            return;
        }
        mapKeysList.clear();
        map.clear();
        // 排序
        Collections.sort(applyInfos, (o1, o2) -> Integer.compare(o2.date, o1.date));
        // 分组
        for (TLRPCContacts.ContactApplyInfo item : applyInfos) {
            if (getConnectionsManager().getCurrentTime() - item.date < 3 * 86400) {
                ArrayList<TLRPCContacts.ContactApplyInfo> in = map.get("in");
                if (in == null) {
                    in = new ArrayList<>();
                    map.put("in", in);
                    mapKeysList.add("in");
                }
                in.add(item);
            } else {
                ArrayList<TLRPCContacts.ContactApplyInfo> out = map.get("out");
                if (out == null) {
                    out = new ArrayList<>();
                    map.put("out", out);
                    mapKeysList.add("out");
                }
                out.add(item);
            }
        }
    }


    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_new_friend_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        super.createView(context);
        initActionbar();
        initProgressBar();
        initList();
        return fragmentView;
    }


    /**
     * 初始化标题栏
     */
    private void initActionbar() {
        actionBar.setTitle(LocaleController.getString("NewFriends", R.string.NewFriends));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == item_add) {
                    presentFragment(new AddContactsActivity());
                }
            }
        });
        if (BuildVars.OPEN_ADD_FRIENDS) {
            ActionBarMenu menu = actionBar.createMenu();
            MryTextView tvAddView = new MryTextView(getParentActivity());
            tvAddView.setText(LocaleController.getString("Add", R.string.Add));
            tvAddView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            tvAddView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
            tvAddView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle));
            tvAddView.setGravity(Gravity.CENTER_VERTICAL);
            menu.addItemView(item_add, tvAddView);
        }
    }

    private void initProgressBar() {
        progressBar.setSize(AndroidUtilities.dp(28));
        progressBar.setProgressColor(Theme.getColor(Theme.key_chat_serviceText));
        progressBar.setBackgroundResource(R.drawable.system_loader);
        progressBar.getBackground().setColorFilter(Theme.colorFilter);
    }

    /**
     * 初始化列表和空数据显示视图
     */
    private void initList() {
        tvEmptyText.setTextColor(Theme.key_windowBackgroundWhiteGrayText6);
        listview.setHasFixedSize(true);
//        listview.setNestedScrollingEnabled(false);
        listview.setVerticalScrollBarEnabled(false);
        listview.setLayoutManager(new LinearLayoutManager(fragmentView.getContext()));
        adapter = new ListAdapter(fragmentView.getContext());

        adapter.setList(mapKeysList, map, true);
        StickyDecoration.Builder decorationBuilder = StickyDecoration.Builder
                .init(position -> {
                    //组名回调
                    if (adapter.getItemCount() > position && position > -1) {
                        //获取组名，用于判断是否是同一组
                        String letter = adapter.getLetter(position);
                        if (letter != null) {
                            letter = "in".equals(letter) ? LocaleController.getString("new_friends_three_days", R.string.new_friends_three_days) : LocaleController.getString("new_friends_three_days_before", R.string.new_friends_three_days_before);
                        }
                        return letter;
                    }
                    return null;
                })
                .setOffset(1)
                .setGroupBackground(Theme.getColor(Theme.key_windowBackgroundGray))
                .setGroupTextColor(Theme.getColor(Theme.key_list_decorationTextColor))
                .setGroupTextTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"))
                .setGroupHeight(AndroidUtilities.dp(38.5f))
                .setGroupTextSize(AndroidUtilities.dp(14))
                .setTextSideMargin(AndroidUtilities.dp(15));
        StickyDecoration decoration = decorationBuilder.build();

        listview.addItemDecoration(decoration);
        /**
         * 修复不能测滑返回的bug
         * @last-modifier: S
         * @last-modify-date: 2021/04/21
         */
        /*listview.requestDisallowInterceptTouchEvent(true);
        listview.setDisallowInterceptTouchEvents(true);*/
        listview.setDisableHighlightState(true);
        listview.setAdapter(adapter);
        listview.setOnItemClickListener((view, position) -> {
            int section = adapter.getSectionForPosition(position);
            if (section == 0) {
//                presentFragment(new PhonebookUsersActivity());
            } else {
                int pos = adapter.getPositionInSectionForPosition(position);
                Object item = adapter.getItem(section, pos);
                if (item instanceof TLRPCContacts.ContactApplyInfo) {
                    TLRPCContacts.ContactApplyInfo info = (TLRPCContacts.ContactApplyInfo) item;
                    TLRPC.User user = getMessagesController().getUser(info.from_peer.user_id);
                    if (user != null) {
                        Bundle bundle = new Bundle();
                        if (user.contact) {
                            bundle.putInt("user_id", user.id);
                            presentFragment(new NewProfileActivity(bundle));
                        } else {
                            bundle.putInt("from_type", AddContactsInfoActivity.FROM_APPLY);
                            bundle.putInt("req_state", info.state);
                            bundle.putInt("apply_id", info.id);
                            bundle.putInt("expire", info.expire);
                            bundle.putString("greet", info.greet);
                            presentFragment(new AddContactsInfoActivity(bundle, user));
                        }
                    }
                }
            }
        });

        listview.addOnScrollListener(new RecyclerView.OnScrollListener() {
            private boolean scrollingManually;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    if (searching && searchWas) {
                        AndroidUtilities.hideKeyboard(getParentActivity().getCurrentFocus());
                    }
                    scrollingManually = true;
                } else {
                    scrollingManually = false;
                }
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
            }
        });
        adapter.notifyDataSetChanged();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.contactApplyUpdateState) {
            int apply_id = (int) args[0];
            int state = (int) args[1];
            int index = getIndex(apply_id);
            if (contactsApplyInfos != null) {
                contactsApplyInfos.get(index).state = state;
                groupingApplyInfos(contactsApplyInfos);
                if (adapter != null) {
                    adapter.setList(mapKeysList, map, false);
                    adapter.notifyDataSetChanged();
                }
            }

        } else if (id == NotificationCenter.contactApplyUpdateReceived) {
            TLRPCContacts.ContactApplyInfo recvInfo = (TLRPCContacts.ContactApplyInfo) args[0];
            if (contactsApplyInfos != null) {
                for (int i = 0; i < contactsApplyInfos.size(); i++) {
                    TLRPCContacts.ContactApplyInfo info = contactsApplyInfos.get(i);
                    if (recvInfo.from_peer.user_id == info.from_peer.user_id) {
                        contactsApplyInfos.remove(i);
                        break;
                    }
                }

                contactsApplyInfos.add(0, recvInfo);
                groupingApplyInfos(contactsApplyInfos);
                if (adapter != null) {
                    adapter.setList(mapKeysList, map, false);
                    adapter.notifyDataSetChanged();
                }
                getMessagesController().handleUpdatesContactsApply(0);
                getNotificationCenter().postNotificationName(NotificationCenter.contactApplyUpdateCount, 0);
            }
        } else if (id == NotificationCenter.contactApplieReceived) {
            contactsApplyInfos = (ArrayList<TLRPCContacts.ContactApplyInfo>) args[0];
            users = (ArrayList<TLRPC.User>) args[1];
            for (TLRPC.User user : users) {
                userMap.put(user.id, user);
            }
            groupingApplyInfos(contactsApplyInfos);
            if (adapter != null) {
                adapter.setList(mapKeysList, map, false);
                adapter.notifyDataSetChanged();
            }
        } else if (id == NotificationCenter.contactApplyUpdateCount) {
            if (adapter != null && args != null && args.length > 0) {
                int count = (int) args[0];
                adapter.isFirst = false;
                adapter.notifyDataSetChanged();
            }
        }
    }


    private class ListAdapter extends RecyclerListView.SectionsAdapter {

        private Context mContext;
        private ArrayList<String> list;
        private HashMap<String, ArrayList<TLRPCContacts.ContactApplyInfo>> updateMaps;
        private boolean isFirst;

        void setList(ArrayList<String> list, HashMap<String, ArrayList<TLRPCContacts.ContactApplyInfo>> map, boolean isFirst) {
            this.list = list;
            this.updateMaps = map;
            this.isFirst = isFirst;
        }

        ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
            int count = super.getItemCount();
            if (isFirst) {
                if (progressBar.getVisibility() != View.VISIBLE) {
                    progressBar.setVisibility(View.VISIBLE);
                }
            } else {
                progressBar.setVisibility(View.GONE);
                emptyLayout.setVisibility(count == 1 ? View.VISIBLE : View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            int count = 1;
            if (updateMaps != null) {
                for (String item : list) {
                    count += updateMaps.get(item).size();
                }
            }
            return count;
        }

        @Override
        public int getSectionCount() {
            return list.size() + 1;
        }

        public int getPositionForSection(int section) {
            if (section == -1) {
                return -1;
            }
            int positionStart = 0;
            for (int i = 0, N = getSectionCount(); i < N; i++) {
                if (i >= section) {
                    return positionStart;
                }
                int count = getCountForSection(i);
                positionStart += count;
            }
            return -1;
        }

        @Override
        public int getCountForSection(int section) {
            if (section == 0) {
                return 1;
            }
            return updateMaps.get(list.get(section - 1)).size();
        }

        @Override
        public boolean isEnabled(int section, int row) {
            return true;
        }

        @Override
        public int getItemViewType(int section, int position) {
            return section == 0 ? 0 : 1;
        }

        @Override
        public Object getItem(int section, int position) {
            if (section == 0) {
                return null;
            }
            String key = list.get(section - 1);
            ArrayList<TLRPCContacts.ContactApplyInfo> updates = updateMaps.get(key);
            return updates.get(position);
        }

        @Override
        public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
            switch (holder.getItemViewType()) {
                case 0: {
//                    if (position == 0) {
//                        View viewById = holder.itemView.findViewById(R.id.cllContainer);
//                        viewById.setBackground(Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
//
//                        MryTextView tvTitle = holder.itemView.findViewById(R.id.tv_title);
//                        tvTitle.setText(LocaleController.getString("AddPhonbook", R.string.AddPhonbook));
//                        tvTitle.setTextColor(0xff3bbcff);
//                    }
                    break;
                }
                case 1:
                    final SwipeLayout swipeLayout = (SwipeLayout) holder.itemView;
                    swipeLayout.setItemWidth(AndroidUtilities.dp(65));
                    int radius = AndroidUtilities.dp(5);
                    Drawable bg;
                    if (getItemCount() == 1) {
                        bg = Theme.createRoundRectDrawable(radius, Theme.getColor(Theme.key_windowBackgroundWhite));
                    } else {
                        if (position == 0 || position == getItemCount() - 1) {
                            if (position == 0) {
                                bg = Theme.createRoundRectDrawable(radius, radius, 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite));
                            } else {
                                bg = Theme.createRoundRectDrawable(0, 0, radius, radius, Theme.getColor(Theme.key_windowBackgroundWhite));
                            }
                        } else {
                            bg = new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundWhite));
                        }
                    }
                    swipeLayout.setRightTexts(LocaleController.getString(R.string.Delete));
                    swipeLayout.setRightColors(Theme.getColor(Theme.key_chat_inRedCall));
                    swipeLayout.setRightTextColors(0xffffffff);
                    swipeLayout.setTextSize(AndroidUtilities.sp2px(12));
                    swipeLayout.setCanFullSwipeFromRight(false);
                    swipeLayout.setCanFullSwipeFromLeft(false);
                    swipeLayout.setAutoHideSwipe(true);
                    swipeLayout.setOnlyOneSwipe(true);
                    swipeLayout.rebuildLayout();

                    RelativeLayout rlMainLayout = holder.itemView.findViewById(R.id.rlMainLayout);
                    rlMainLayout.setBackground(bg);

                    BackupImageView avatar = holder.itemView.findViewById(R.id.avatarImage);
                    avatar.setRoundRadius(AndroidUtilities.dp(7.5f));
                    TextView nameText = holder.itemView.findViewById(R.id.nameText);
                    TextView bioText = holder.itemView.findViewById(R.id.bioText);
                    MryRoundButton statusBtn = holder.itemView.findViewById(R.id.statusText);
                    statusBtn.setPrimaryRoundFillStyle(AndroidUtilities.dp(26));
                    statusBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
                    TextView statusText2 = holder.itemView.findViewById(R.id.statusText2);
                    DividerCell divider = holder.itemView.findViewById(R.id.divider);

                    nameText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                    statusText2.setTextColor(0xffb7b7b7);
                    RelativeLayout.LayoutParams lp1 = (RelativeLayout.LayoutParams) statusBtn.getLayoutParams();
                    lp1.rightMargin = AndroidUtilities.dp(5);
                    statusBtn.setLayoutParams(lp1);
                    RelativeLayout.LayoutParams lp2 = (RelativeLayout.LayoutParams) statusText2.getLayoutParams();
                    lp2.rightMargin = AndroidUtilities.dp(19.5f);
                    statusText2.setLayoutParams(lp2);
                    rlMainLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    if (position == getCountForSection(section) - 1) {
                        divider.setVisibility(View.GONE);
                        if (section == getSectionCount() - 1) {
                            rlMainLayout.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                        }
                    }
                    //TLRPCContacts.UpdateContactApplyRequested req = (TLRPCContacts.UpdateContactApplyRequested) getItem(section, position);
                    TLRPCContacts.ContactApplyInfo info = (TLRPCContacts.ContactApplyInfo) getItem(section, position);

                    TLRPC.User user = userMap.get(info.from_peer.user_id);
                    if (user == null) {
                        user = getMessagesController().getUser(info.from_peer.user_id);
                    }
                    AvatarDrawable avatarDrawable = new AvatarDrawable(user);
                    avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
                    avatar.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);

                    if (user != null) {
                        nameText.setText(UserObject.getName(user));
                    }
                    bioText.setText(info.greet);
                    if (info.state == 0) {
                        statusBtn.setText(LocaleController.getString("Agree", R.string.Agree));
                        statusBtn.setVisibility(View.VISIBLE);
                        statusText2.setVisibility(View.GONE);
                        if (getConnectionsManager().getCurrentTime() > info.expire) {
                            statusText2.setText(LocaleController.getString("RequestExpired", R.string.RequestExpired));
                            statusBtn.setVisibility(View.GONE);
                            statusText2.setVisibility(View.VISIBLE);
                        }

                    } else if (info.state == 1) {
                        statusText2.setText(LocaleController.getString("ApplyApproved", R.string.ApplyApproved));
                        statusBtn.setVisibility(View.GONE);
                        statusText2.setVisibility(View.VISIBLE);
                    }

                    swipeLayout.setOnSwipeItemClickListener((left, index) -> {
                        XDialog.Builder builder = new XDialog.Builder(getParentActivity());
                        builder.setMessage(LocaleController.getString("SureDeleteApply", R.string.SureDeleteApply));
                        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialog, which) -> {
                            ArrayList<Integer> ids = new ArrayList<>();
                            ids.add(info.id);
                            deleteApplyRequest(ids);
                        });
                        XDialog xDialog = builder.create();
                        showDialog(xDialog);
                        xDialog.setOnCancelListener(dialog -> adapter.notifyDataSetChanged());
                    });

                    TLRPC.User finalUser = user;
                    statusBtn.getParent().requestDisallowInterceptTouchEvent(true);
                    statusBtn.setOnClickListener(v -> {
                        /*Bundle bundle = new Bundle();
                        bundle.putInt("from_type", AddContactsInfoActivity.FROM_APPLY);
                        bundle.putInt("req_state", info.state);
                        bundle.putInt("apply_id", info.id);
                        bundle.putString("greet", info.greet);
                        presentFragment(new AddContactsInfoActivity(bundle, finalUser));*/

                        AndroidUtilities.runOnUIThread(() -> {
                            WalletDialogUtil.showWalletDialog(
                                    NewFriendsActivity.this,
                                    null,
                                    LocaleController.getString("AcceptContactTip", R.string.AcceptContactTip),
                                    LocaleController.getString("Cancel", R.string.Cancel),
                                    LocaleController.getString("OK", R.string.OK),
                                    null,
                                    (dialogInterface, i) -> {
                                        final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
                                        progressDialog.setLoadingText(LocaleController.getString(R.string.ApplyAdding));
                                        TLRPCContacts.AcceptContactApply req = new TLRPCContacts.AcceptContactApply();
                                        req.apply_id = info.id;
                                        req.group_id = 0;
                                        req.first_name = "";
                                        req.last_name = "";
                                        int reqId;
                                        getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                                            if (error != null) {
                                                progressDialog.dismiss();
                                                ToastUtils.show(ContactsUtils.getAboutContactsErrText(error));
                                            } else {
                                                final TLRPC.Updates res = (TLRPC.Updates) response;
                                                getMessagesController().processUpdates(res, false);
                                                TLRPCContacts.ContactApplyInfo aInfo = new TLRPCContacts.ContactApplyInfo();
                                                aInfo.id = info.id;
                                                aInfo.state = 1;
                                                getNotificationCenter().postNotificationName(NotificationCenter.contactApplyUpdateState, info.id, 1);

                                                progressDialog.setLoadingImage(getParentActivity().getResources().getDrawable(R.mipmap.ic_apply_send_done), AndroidUtilities.dp(30), AndroidUtilities.dp(20));
                                                progressDialog.setLoadingText(LocaleController.getString(R.string.AddedContacts));
                                                fragmentView.postDelayed(() -> progressDialog.dismiss(), 2000);

                                            }
                                        })), classGuid);
                                        progressDialog.setOnCancelListener(hintDialog -> getConnectionsManager().cancelRequest(reqId, true));
                                        progressDialog.show();
                                    },
                                    null
                            );
                        });
                    });
                    break;
            }
        }

        @Override
        public View getSectionHeaderView(int section, View view) {
            return null;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 0:
                    view = new View(mContext);
//                    view = LayoutInflater.from(mContext).inflate(R.layout.item_new_friend_header, parent, false);
                    //view.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    break;
                case 1:
                    view = new SwipeLayout(mContext) {
                        @SuppressLint("ClickableViewAccessibility")
                        @Override
                        public boolean onTouchEvent(MotionEvent event) {
                            // 拦截子菜单展开是的点击事件
                            if (isExpanded()) {
                                return true;
                            }
                            return super.onTouchEvent(event);
                        }
                    };
                    ((ViewGroup) view).setClipChildren(false);
                    SwipeLayout swipeLayout = (SwipeLayout) view;
                    View cell = LayoutInflater.from(mContext).inflate(R.layout.item_contacts_apply_layout, parent, false);
                    swipeLayout.setUpView(cell);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(65)));
                    break;
            }
            return new RecyclerListView.Holder(view);
        }


        @Override
        public String getLetter(int position) {
            int section = getSectionForPosition(position);
            if (section == 0) {
                return null;
            }
            return list.get(section - 1);
        }

        @Override
        public int getPositionForScrollProgress(float progress) {
            return (int) (getItemCount() * progress);
        }
    }

    /**
     * 通知服务器本端获取到的最大好友申请id
     */
    private void notifyServerClearUnread() {
        TLRPCContacts.ClearUnreadApply req = new TLRPCContacts.ClearUnreadApply();
        req.max_apply_id = MessagesController.getMainSettings(currentAccount).getInt("contacts_apply_id", 0);
        getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                return;
            }
        });
    }

    /**
     * 批量刪除好友請求
     *
     * @param ids 好友请求
     */
    private void deleteApplyRequest(ArrayList<Integer> ids) {
        TLRPCContacts.DeleteContactApply req = new TLRPCContacts.DeleteContactApply();
        TLRPCContacts.DeleteActionClearSome action = new TLRPCContacts.DeleteActionClearSome();
        action.ids = ids;
        req.action = action;
        getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                AndroidUtilities.runOnUIThread(() -> AlertsCreator.showSimpleAlert(NewFriendsActivity.this, LocaleController.getString("new_friends_delete_fail", R.string.new_friends_delete_fail)));
            } else {
                if (response instanceof TLRPC.TL_boolTrue) {
                    //根据id清楚数据库好友请求记录
                    //getMessagesStorage().deleteContactsApply(ids);
                    for (Integer id : ids) {
                        int index = getIndex(id);
                        if (index != -1) {
                            contactsApplyInfos.remove(getIndex(id));
                        }
                        users.remove(getMessagesController().getUser(id));
                    }
                    AndroidUtilities.runOnUIThread(this::notifyListUpdate);
                } else {
                    AndroidUtilities.runOnUIThread(() -> AlertsCreator.showSimpleAlert(NewFriendsActivity.this, LocaleController.getString("new_friends_delete_fail", R.string.new_friends_delete_fail)));
                }
            }
        });
    }

    /**
     * 情况好友请求记录
     */
    private void deleteAllRequsts() {
        TLRPCContacts.DeleteContactApply req = new TLRPCContacts.DeleteContactApply();
        TLRPCContacts.DeleteActionClearHistory action = new TLRPCContacts.DeleteActionClearHistory();
        action.max_id = MessagesController.getMainSettings(currentAccount).getInt("contacts_apply_id", 0);
        ;
        req.action = action;
        getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                AndroidUtilities.runOnUIThread(() -> AlertsCreator.showSimpleAlert(NewFriendsActivity.this, LocaleController.getString("new_friends_delete_fail", R.string.new_friends_delete_fail)));
            } else {
                if (response instanceof TLRPC.TL_boolTrue) {
                    // 清空记录
                    //getMessagesStorage().deleteContactsApply();
                    contactsApplyInfos.clear();
                    users.clear();
                    AndroidUtilities.runOnUIThread(this::notifyListUpdate);
                } else {
                    AndroidUtilities.runOnUIThread(() -> AlertsCreator.showSimpleAlert(NewFriendsActivity.this, LocaleController.getString("new_friends_delete_fail", R.string.new_friends_delete_fail)));
                }
            }
        });
    }

    /**
     * 重新组织数据
     */
    private void notifyListUpdate() {
        userMap.clear();
        for (TLRPC.User user : users) {
            userMap.put(user.id, user);
        }
        groupingApplyInfos(contactsApplyInfos);
        adapter.setList(mapKeysList, map, false);
        adapter.notifyDataSetChanged();
    }

    /**
     * 通过请求记录的id获取当前记录的所有
     *
     * @param id id
     * @return int
     */
    private int getIndex(int id) {
        if (contactsApplyInfos != null) {
            for (int i = 0; i < contactsApplyInfos.size(); i++) {
                if (contactsApplyInfos.get(i).id == id) {
                    return i;
                }
            }
        }
        return -1;
    }

}
