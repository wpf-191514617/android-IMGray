package im.rightkinghts.ui.hui.contacts;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hcells.MryDividerCell;
import im.rightkinghts.ui.hui.adapter.grouping.Artist;
import im.rightkinghts.ui.hui.adapter.grouping.Genre;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.slidemenu.SwipeLayout;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2019/12/10 17:14
 * @last-modify-date: 2020-12-31 10:09
 * @description: 管理分组页面
 */
public class GroupingMgrActivity extends BaseFragment {

    @BindView(R.id.tv_add_group)
    MryTextView mTvAddGroup;
    @BindView(R.id.rcvList)
    RecyclerListView mRcvList;

    private static final int item_done = 1;

    private List<Genre> genres = new ArrayList<>();
    private List<Integer> deletedGroupIds;
    private List<Integer> defaultOrders;
    private int requestCount;
    private int requestDoneCount;

    private GroupManageAdapter mAdapter;

    public void setGenres(List<Genre> genres) {
        if (requestCount != 0) {
            return;
        }
        this.genres = new ArrayList<>(genres);
        deletedGroupIds = new ArrayList<>();
        defaultOrders = new ArrayList<>();
        for (Genre genre : genres) {
            defaultOrders.add(genre.getOrderId());
        }
        if (mAdapter != null) {
            mAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public boolean onFragmentCreate() {
        swipeBackEnabled = false;
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_grouping_mgr_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initActionbar();
        initView();
        return fragmentView;
    }

    private void initActionbar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("ManageGrouping", R.string.ManageGrouping));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    if (isOrderChanged() || !deletedGroupIds.isEmpty()) {
                        showSaveDialog();
                    } else {
                        finishFragment();
                    }
                } else if (id == item_done) {
                    if (isOrderChanged() || !deletedGroupIds.isEmpty()) {
                        saveChanged();
                    } else {
                        finishFragment();
                    }
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        MryTextView tvOkView = new MryTextView(getParentActivity());
        tvOkView.setText(LocaleController.getString("Done", R.string.Done));
        tvOkView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        tvOkView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvOkView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle));
        tvOkView.setGravity(Gravity.CENTER_VERTICAL);
        menu.addItemView(item_done, tvOkView);

    }

    private void initView() {
        mTvAddGroup.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mTvAddGroup.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        Drawable[] ds = mTvAddGroup.getCompoundDrawables();
        if (ds[0] != null) {
            ds[0].setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton), PorterDuff.Mode.SRC_IN));
            mTvAddGroup.setCompoundDrawables(ds[0], ds[1], ds[2], ds[3]);
        }
        initList();
    }

    private void initList() {
        mRcvList.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        mRcvList.setAdapter(mAdapter = new GroupManageAdapter(getParentActivity()));
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new TouchHelperCallback());
        itemTouchHelper.attachToRecyclerView(mRcvList);
    }

    @OnClick(R.id.tv_add_group)
    public void onViewClicked() {
        presentFragment(new CreateGroupingActivity());
    }

    private void showSaveDialog() {
        WalletDialog dialog = new WalletDialog(getParentActivity());
        dialog.setMessage(LocaleController.getString("SaveGroupingChangeTips", R.string.SaveGroupingChangeTips));
        dialog.setPositiveButton(LocaleController.getString("Save", R.string.Save), (dialogInterface, i) -> saveChanged());
        dialog.setNegativeButton(LocaleController.getString("NotSave", R.string.NotSave), (dialogInterface, i) -> finishFragment());
        showDialog(dialog);
    }

    private void saveChanged() {
        requestCount = 0;
        requestDoneCount = 0;
        if (isOrderChanged()) {
            saveOrderChange();
            requestCount++;
        }
        if (!deletedGroupIds.isEmpty()) {
            saveDeleteChange();
            requestCount++;
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/29 17:02
     * Description: 重新排序
     */
    private void saveOrderChange() {
        AlertDialog alertDialog = new AlertDialog(getParentActivity(), 3);
        TLRPCContacts.TL_changeGroupOrder req = new TLRPCContacts.TL_changeGroupOrder();
        for (int i = 0; i < genres.size(); i++) {
            TLRPCContacts.TL_contactGroupOrderInfo orderInfo = new TLRPCContacts.TL_contactGroupOrderInfo();
            orderInfo.group_id = genres.get(i).getGroupId();
            orderInfo.order_id = i;
            req.group_orders.add(orderInfo);
        }
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            alertDialog.dismiss();
            requestDoneCount++;
            if (error == null) {
                if (response instanceof TLRPC.TL_boolTrue) {
//                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.groupingChanged);
                    defaultOrders.clear();
                    for (Genre genre : genres) {
                        defaultOrders.add(genre.getOrderId());
                    }
                    if (requestDoneCount == requestCount) {
                        finishFragment();
                    }
                } else {
                    ToastUtils.show("修改分组顺序失败，请稍后重试");
                }
            } else {
                ToastUtils.show(error.text);
            }
        }));
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
        alertDialog.setOnDismissListener(dialog1 -> {
            getConnectionsManager().cancelRequest(reqId, true);
            requestCount--;
        });
        showDialog(alertDialog);
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/7/1 15:45
     * Description: 删除分组
     */
    private void saveDeleteChange() {
        AlertDialog alertDialog = new AlertDialog(getParentActivity(), 3);
        TLRPCContacts.TL_deleteGroups req = new TLRPCContacts.TL_deleteGroups();
        req.group_ids.addAll(deletedGroupIds);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            alertDialog.dismiss();
            requestDoneCount++;
            if (error == null) {
                if (response instanceof TLRPC.TL_boolTrue) {
//                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.groupingChanged);
                    deletedGroupIds.clear();
                    if (requestDoneCount == requestCount) {
                        finishFragment();
                    }
                } else {
                    ToastUtils.show("删除分组失败，请稍后重试");
                }
            } else {
                ToastUtils.show(error.text);
            }
        }));
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
        alertDialog.setOnDismissListener(dialog1 -> {
            getConnectionsManager().cancelRequest(reqId, true);
            requestCount--;
        });
        showDialog(alertDialog);
    }

    private boolean isOrderChanged() {
        List<Integer> newOrders = new ArrayList<>();
        for (Genre genre : genres) {
            newOrders.add(genre.getOrderId());
        }
        if (!newOrders.equals(defaultOrders)) {
            return true;
        }
        return false;
    }

    public class TouchHelperCallback extends ItemTouchHelper.Callback {

        @Override
        public boolean isLongPressDragEnabled() {
            return true;
        }

        @Override
        public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            return makeMovementFlags(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0);
        }

        @Override
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder source, RecyclerView.ViewHolder target) {
            mAdapter.swapElements(source.getAdapterPosition(), target.getAdapterPosition());
            return true;
        }

        @Override
        public void onChildDraw(Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }

        @Override
        public void onSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
            if (actionState != ItemTouchHelper.ACTION_STATE_IDLE) {
                mRcvList.cancelClickRunnables(false);
                viewHolder.itemView.setPressed(true);
            }
            super.onSelectedChanged(viewHolder, actionState);
        }

        @Override
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {

        }

        @Override
        public void clearView(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            super.clearView(recyclerView, viewHolder);
            viewHolder.itemView.setPressed(false);
        }
    }

    public class GroupManageAdapter extends RecyclerListView.SelectionAdapter {
        private Context mContext;

        public GroupManageAdapter(Context context) {
            mContext = context;
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            SwipeLayout swipeLayout = new SwipeLayout(mContext) {
                @SuppressLint("ClickableViewAccessibility")
                @Override
                public boolean onTouchEvent(MotionEvent event) {
                    // 拦截子菜单展开时的点击事件
                    if (isExpanded()) {
                        return true;
                    }
                    return super.onTouchEvent(event);
                }
            };
            View view = LayoutInflater.from(mContext).inflate(R.layout.item_group_manage, parent, false);
            swipeLayout.setUpView(view);
            return new RecyclerListView.Holder(swipeLayout);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            SwipeLayout swipeLayout = (SwipeLayout) holder.itemView;
            swipeLayout.setItemWidth(AndroidUtilities.dp(75));
            View content = swipeLayout.getMainLayout();
            MryTextView tvGroupName = content.findViewById(R.id.tv_group_name);
            MryTextView tvMemberNumber = content.findViewById(R.id.tv_member_number);
            MryDividerCell divider = content.findViewById(R.id.divider);

            Genre genre = genres.get(position);
            tvGroupName.setText(genre.getTitle());
            tvMemberNumber.setText(genre.getOnlineCount() + "/" + genre.getItemCount());
            if (getItemCount() == 1) {
                content.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                divider.setVisibility(View.GONE);
            } else {
                if (position == 0) {
                    content.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    divider.setVisibility(View.VISIBLE);
                } else if (position == getItemCount() - 1) {
                    content.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    divider.setVisibility(View.GONE);
                } else {
                    content.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    divider.setVisibility(View.VISIBLE);
                }
            }


            int[] rightColors;
            String[] rightTexts;
            int[] rightTextColors;
            if (genre.getGroupId() == 0) {
                rightColors = new int[]{
                        0xffc4c4c4
                };
                rightTexts = new String[]{
                        LocaleController.getString(R.string.Rename)

                };
                rightTextColors = new int[]{
                        0xffffffff
                };
            } else {
                rightColors = new int[]{
                        0xffc4c4c4, 0xff3bbcff, 0xfff74c31
                };
                rightTexts = new String[]{
                        LocaleController.getString(R.string.Rename),
                        LocaleController.getString(R.string.GroupAddMembers),
                        LocaleController.getString(R.string.Delete)
                };
                rightTextColors = new int[]{
                        0xffffffff, 0xffffffff, 0xffffffff
                };
            }

            swipeLayout.setRightTexts(rightTexts);
            swipeLayout.setRightTextColors(rightTextColors);
            swipeLayout.setRightColors(rightColors);

            swipeLayout.setTextSize(AndroidUtilities.sp2px(13));

            swipeLayout.rebuildLayout();

            swipeLayout.setOnSwipeItemClickListener((left, index) -> {
                if (!left) {
                    if (index == 0) {
                        Dialog dialog = new Dialog(getParentActivity());
                        showDialog(dialog);
                        View view = LayoutInflater.from(getParentActivity()).inflate(R.layout.dialog_rename_grouping_layout, null);
                        view.setOnClickListener(v -> dialog.dismiss());
                        Window window = dialog.getWindow();
                        window.setBackgroundDrawable(new ColorDrawable());
                        WindowManager wm = getParentActivity().getWindowManager();
                        Display display = wm.getDefaultDisplay();
                        WindowManager.LayoutParams lp = window.getAttributes();
                        lp.width = display.getWidth();
                        lp.height = display.getHeight();
                        window.setAttributes(lp);
                        window.setContentView(view);

                        LinearLayout llNotSupportEmojiTips = view.findViewById(R.id.ll_not_support_emoji_tips);
                        LinearLayout llContainer = view.findViewById(R.id.ll_container);
                        MryEditText etGroupingName = view.findViewById(R.id.et_grouping_name);
                        MryTextView tvNotSave = view.findViewById(R.id.tv_not_save);
                        MryTextView tvSave = view.findViewById(R.id.tv_save);

                        llNotSupportEmojiTips.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                        llContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(10), Theme.getColor(Theme.key_windowBackgroundWhite)));
                        tvNotSave.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
                        tvSave.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));

                        etGroupingName.setText(genre.getTitle());
                        etGroupingName.setFilters(new InputFilter[]{new LengthFilter(28)});
                        etGroupingName.addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                            }

                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {
                                boolean hasEmoji = false;
                                for (int i = 0; i < s.length(); i++) {
                                    int type = Character.getType(s.charAt(i));
                                    if (type == Character.SURROGATE || type == Character.OTHER_SYMBOL) {
                                        hasEmoji = true;
                                        break;
                                    }
                                }
                                llNotSupportEmojiTips.setVisibility(hasEmoji ? View.VISIBLE : View.GONE);
                                tvSave.setEnabled(!hasEmoji && !TextUtils.isEmpty(s));
                            }

                            @Override
                            public void afterTextChanged(Editable s) {

                            }
                        });
                        tvNotSave.setOnClickListener(v -> dialog.dismiss());
                        tvSave.setOnClickListener(v -> {
                            dialog.dismiss();
                            AlertDialog alertDialog = new AlertDialog(getParentActivity(), 3);
                            TLRPCContacts.TL_changeGroupName req = new TLRPCContacts.TL_changeGroupName();
                            req.group_id = genre.getGroupId();
                            req.title = etGroupingName.getText().toString();
                            int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                                alertDialog.dismiss();
                                if (error == null) {
                                    if (response instanceof TLRPC.TL_boolTrue) {
//                                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.groupingChanged);
                                    } else {
                                        ToastUtils.show("重命名失败，请稍后重试");
                                    }
                                } else {
                                    ToastUtils.show(error.text);
                                }
                            }));
                            getConnectionsManager().bindRequestToGuid(reqId, classGuid);
                            alertDialog.setOnDismissListener(dialog1 -> getConnectionsManager().cancelRequest(reqId, true));
                            showDialog(alertDialog);
                        });
                    } else if (index == 1) {
                        List<TLRPC.User> users = new ArrayList<>();
                        for (Artist artist : genre.getItems()) {
                            TLRPC.User user = getMessagesController().getUser(artist.getUserId());
                            if (user != null) {
                                users.add(user);
                            }
                        }
                        AddGroupingUserActivity fragment = new AddGroupingUserActivity(users, AddGroupingUserActivity.type_add_grouping_user);
                        fragment.setDelegate(users1 -> {
                            if (users.equals(users1)) {
                                return;
                            }
                            AlertDialog alertDialog = new AlertDialog(getParentActivity(), 3);
                            TLRPCContacts.TL_setUserGroup req = new TLRPCContacts.TL_setUserGroup();
                            req.group_id = genre.getGroupId();
                            for (TLRPC.User user : users1) {
                                TLRPCContacts.TL_inputPeerUserChange inputPeer = new TLRPCContacts.TL_inputPeerUserChange();
                                inputPeer.access_hash = user.access_hash;
                                inputPeer.user_id = user.id;
                                inputPeer.fist_name = user.first_name;
                                req.users.add(inputPeer);
                            }
                            int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                                alertDialog.dismiss();
                                if (error == null) {
                                    if (response instanceof TLRPC.TL_boolTrue) {
                                        ToastUtils.show("添加成功");
//                                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.groupingChanged);
                                    } else {
                                        ToastUtils.show("添加失败，请稍后重试");
                                    }
                                } else {
                                    ToastUtils.show(error.text);
                                }
                            }));
                            getConnectionsManager().bindRequestToGuid(reqId, classGuid);
                            alertDialog.setOnDismissListener(dialog1 -> getConnectionsManager().cancelRequest(reqId, true));
                            showDialog(alertDialog);
                        });
                        presentFragment(fragment);
                    } else if (index == 2) {
                        if (genre.getGroupId() == 0) {
                            return;
                        }
                        defaultOrders.remove(Integer.valueOf(genre.getOrderId()));
                        deletedGroupIds.add(genre.getGroupId());
                        genres.remove(genre);
                        notifyDataSetChanged();
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return genres.size();
        }

        public void swapElements(int fromIndex, int toIndex) {
            Genre from = genres.get(fromIndex);
            Genre to = genres.get(toIndex);
            genres.set(fromIndex, to);
            genres.set(toIndex, from);
            notifyItemMoved(fromIndex, toIndex);
            notifyItemRangeChanged(Math.min(fromIndex, toIndex), Math.abs(fromIndex - toIndex) + 1);
        }
    }

    private class LengthFilter implements InputFilter {
        private int maxLen;

        public LengthFilter(int maxLen) {
            this.maxLen = maxLen;
        }

        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            int dindex = 0;
            int count = 0;

            while (count <= maxLen && dindex < dest.length()) {
                char c = dest.charAt(dindex++);
                if (c < 128) {
                    count = count + 1;
                } else {
                    count = count + 2;
                }
            }

            if (count > maxLen) {
                return dest.subSequence(0, dindex - 1);
            }

            int sindex = 0;
            while (count <= maxLen && sindex < source.length()) {
                char c = source.charAt(sindex++);
                if (c < 128) {
                    count = count + 1;
                } else {
                    count = count + 2;
                }
            }

            if (count > maxLen) {
                sindex--;
            }

            return source.subSequence(0, sindex);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (isOrderChanged() || !deletedGroupIds.isEmpty()) {
            showSaveDialog();
            return false;
        }
        return super.onBackPressed();
    }
}