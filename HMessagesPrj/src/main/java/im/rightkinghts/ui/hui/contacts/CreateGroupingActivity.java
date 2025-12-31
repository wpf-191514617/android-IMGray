package im.rightkinghts.ui.hui.contacts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hcells.MryDividerCell;
import im.rightkinghts.ui.hui.CharacterParser;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;
import im.rightkinghts.ui.hviews.slidemenu.SwipeLayout;

import static im.rightkinghts.ui.hui.contacts.AddGroupingUserActivity.type_create_grouping;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2019/12/10 17:14
 * @last-modify-date: 2020-12-31 10:13
 * @description: 添加分组页面
 */
public class CreateGroupingActivity extends BaseFragment {

    @BindView(R.id.et_group_name)
    MryEditText mEtGroupName;
    @BindView(R.id.iv_clear)
    ImageView mIvClear;
    @BindView(R.id.fl_group_name)
    FrameLayout mFlGroupName;
    @BindView(R.id.tv_add_user)
    TextView mTvAddUser;
    @BindView(R.id.rv_users)
    RecyclerListView mRvUsers;

    private static final int item_done = 1;
    @BindView(R.id.tv_char)
    MryTextView mTvChar;
    @BindView(R.id.sideBar)
    SideBar mSideBar;
    @BindView(R.id.ll_not_support_emoji_tips)
    LinearLayout mLlNotSupportEmojiTips;
    @BindView(R.id.ll_container)
    LinearLayout mLlContainer;

    private TextWatcher mWatcher;
    private List<TLRPC.User> selectedUsers = new ArrayList<>();
    private ListAdapter mAdapter;

    private HashMap<String, ArrayList<TLRPC.User>> map = new HashMap<>();
    private ArrayList<String> mapKeysList = new ArrayList<>();
    private boolean isFirst = true;
    private MryTextView tvOkView;
    private boolean hasEmoji;

    @Override
    public boolean onFragmentCreate() {
        swipeBackEnabled = false;
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_create_grouping_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initActionbar();
        initView();
        return fragmentView;
    }

    /**
     * 初始化标题栏
     */
    private void initActionbar() {
        actionBar.setAddToContainer(false);

        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("AddGrouping", R.string.AddGrouping));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    if (!TextUtils.isEmpty(mEtGroupName.getText())) {
                        showSaveDialog();
                    } else {
                        finishFragment();
                    }
                } else if (id == 1) {
                    createGrouping();
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        tvOkView = new MryTextView(getParentActivity());
        tvOkView.setEnabled(false);
        tvOkView.setText(LocaleController.getString("Done", R.string.Done));
        tvOkView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        tvOkView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvOkView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle));
        tvOkView.setGravity(Gravity.CENTER_VERTICAL);
        menu.addItemView(item_done, tvOkView);
        ((RelativeLayout) fragmentView).addView(actionBar, 0);
    }

    private void initView() {
        RelativeLayout.LayoutParams lp1 = (RelativeLayout.LayoutParams) mLlContainer.getLayoutParams();
        lp1.topMargin = ActionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight;
        mLlContainer.setLayoutParams(lp1);
        RelativeLayout.LayoutParams lp2 = (RelativeLayout.LayoutParams) mLlNotSupportEmojiTips.getLayoutParams();
        lp2.topMargin = AndroidUtilities.statusBarHeight;
        mLlNotSupportEmojiTips.setLayoutParams(lp2);

        mFlGroupName.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mTvAddUser.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mTvAddUser.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        Drawable[] ds = mTvAddUser.getCompoundDrawables();
        if (ds[0] != null) {
            ds[0].setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton), PorterDuff.Mode.SRC_IN));
            mTvAddUser.setCompoundDrawables(ds[0], ds[1], ds[2], ds[3]);
        }
        mLlNotSupportEmojiTips.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));

        mEtGroupName.setFilters(new InputFilter[]{new LengthFilter(28)});
        mEtGroupName.addTextChangedListener(mWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hasEmoji = false;
                for (int i = 0; i < s.length(); i++) {
                    int type = Character.getType(s.charAt(i));
                    if (type == Character.SURROGATE || type == Character.OTHER_SYMBOL) {
                        hasEmoji = true;
                        break;
                    }
                }
                mLlNotSupportEmojiTips.setVisibility(hasEmoji ? View.VISIBLE : View.GONE);
                actionBar.setVisibility(hasEmoji ? View.INVISIBLE : View.VISIBLE);
                mIvClear.setVisibility(TextUtils.isEmpty(s) ? View.INVISIBLE : View.VISIBLE);
                tvOkView.setEnabled(!TextUtils.isEmpty(s));
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (TextUtils.isEmpty(mEtGroupName.getHint())) {
                    mEtGroupName.setHint(LocaleController.getString(R.string.EmptyGroupingNameTips));
                }
            }
        });
        mEtGroupName.setOnFocusChangeListener((v, hasFocus) -> {
            if (v.getId() == R.id.et_group_name) {
                if (isFirst && hasFocus) {
                    mEtGroupName.setHint("");
                    isFirst = false;
                }
            }
        });
        initSideBar();
        initList();
    }

    private void initSideBar() {
        mSideBar.setTextView(mTvChar);
        mSideBar.setOnTouchingLetterChangedListener(s -> {
            if ("↑".equals(s)) {
                mRvUsers.scrollToPosition(0);
            } else if ("☆".equals(s)) {

            } else {
                int section = mAdapter.getSectionForChar(s.charAt(0));
                int position = mAdapter.getPositionForSection(section);
                if (position != -1) {
                    mRvUsers.getLayoutManager().scrollToPosition(position);
                }
            }
        });
    }

    private void initList() {
        mRvUsers.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        mAdapter = new ListAdapter();
        mAdapter.setList(mapKeysList, map);
        mRvUsers.setAdapter(mAdapter);
        mRvUsers.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int firstPosition = layoutManager.findFirstVisibleItemPosition();
                String s = mAdapter.getLetter(firstPosition);
                mSideBar.setChooseChar(s);
            }
        });
        mAdapter.notifyDataSetChanged();
    }

    @OnClick({R.id.iv_clear, R.id.tv_add_user})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_clear:
                mEtGroupName.setText(null);
                break;
            case R.id.tv_add_user:
                AddGroupingUserActivity fragment = new AddGroupingUserActivity(selectedUsers, type_create_grouping);
                fragment.setDelegate(users -> {
                    selectedUsers.clear();
                    selectedUsers.addAll(users);
                    groupingUsers(selectedUsers);
                    if (mAdapter != null) {
                        mAdapter.setList(mapKeysList, map);
                        mAdapter.notifyDataSetChanged();
                    }
                });
                presentFragment(fragment);
                break;
        }
    }

    private class ListAdapter extends RecyclerListView.SectionsAdapter {

        private ArrayList<String> list;
        private HashMap<String, ArrayList<TLRPC.User>> updateMaps;

        public void setList(ArrayList<String> list, HashMap<String, ArrayList<TLRPC.User>> map) {
            this.list = list;
            this.updateMaps = map;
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
        public String getLetter(int position) {
            int section = getSectionForPosition(position);
            if (section != -1) {
                return list.get(section);
            }
            return null;
        }

        @Override
        public int getPositionForScrollProgress(float progress) {
            return 0;
        }

        @Override
        public boolean isEnabled(int section, int row) {
            return false;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            SwipeLayout swipeLayout = new SwipeLayout(getParentActivity()) {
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
            View view = LayoutInflater.from(getParentActivity()).inflate(R.layout.item_create_grouping, parent, false);
            swipeLayout.setUpView(view);
            return new RecyclerListView.Holder(swipeLayout);
        }

        @Override
        public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
            SwipeLayout swipeLayout = (SwipeLayout) holder.itemView;
            swipeLayout.setItemWidth(AndroidUtilities.dp(65));
            View content = swipeLayout.getMainLayout();
            BackupImageView ivAvatar = content.findViewById(R.id.iv_avatar);
            MryTextView tvName = content.findViewById(R.id.tv_name);
            MryDividerCell divider = content.findViewById(R.id.divider);

            TLRPC.User user = (TLRPC.User) getItem(section, position);
            ivAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
            AvatarDrawable drawable = new AvatarDrawable(user);
            drawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
            ivAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", drawable, user);
            tvName.setText(UserObject.getName(user));

            if (getItemCount() == 1) {
                content.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                divider.setVisibility(View.GONE);
            } else {
                if (section == 0 && position == 0) {
                    content.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else if (section == getSectionCount() - 1 && position == getCountForSection(section) - 1) {
                    divider.setVisibility(View.GONE);
                    content.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else {
                    content.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                }
            }

            int[] rightColors = new int[]{
                    0xfff74c31
            };
            String[] rightTexts = new String[]{
                    LocaleController.getString(R.string.Delete)
            };
            int[] rightTextColors = new int[]{
                    0xffffffff
            };

            swipeLayout.setRightTexts(rightTexts);
            swipeLayout.setRightTextColors(rightTextColors);
            swipeLayout.setRightColors(rightColors);

            swipeLayout.setTextSize(AndroidUtilities.sp2px(14));

            swipeLayout.rebuildLayout();

            swipeLayout.setOnSwipeItemClickListener((left, index) -> {
                if (!left) {
                    if (index == 0) {
                        selectedUsers.remove(user);
                        groupingUsers(selectedUsers);
                        setList(mapKeysList, map);
                        notifyDataSetChanged();
                    }
                }
            });
        }

        @Override
        public int getItemViewType(int section, int position) {
            return 0;
        }

        @Override
        public Object getItem(int section, int position) {
            String key = list.get(section);
            ArrayList<TLRPC.User> updates = updateMaps.get(key);
            return updates.get(position);
        }

        @Override
        public View getSectionHeaderView(int section, View view) {
            return null;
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
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
            if (getItemCount() == 0) {
                mSideBar.setVisibility(View.GONE);
            } else {
                mSideBar.setVisibility(View.VISIBLE);
                mSideBar.setChars(mapKeysList.toArray(new String[mapKeysList.size()]));
            }
        }
    }

    private void showSaveDialog() {
        WalletDialog dialog = new WalletDialog(getParentActivity());
        dialog.setMessage(LocaleController.getString("SaveGroupingChangeTips", R.string.SaveGroupingChangeTips));
        dialog.setPositiveButton(LocaleController.getString("Save", R.string.Save), (dialogInterface, i) -> createGrouping());
        dialog.setNegativeButton(LocaleController.getString("NotSave", R.string.NotSave), (dialogInterface, i) -> finishFragment());
        showDialog(dialog);
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/7/1 15:42
     * Description: 创建分组
     */
    private void createGrouping() {
        AlertDialog alertDialog = new AlertDialog(getParentActivity(), 3);
        TLRPCContacts.TL_createGroup req = new TLRPCContacts.TL_createGroup();
        req.title = mEtGroupName.getText().toString();
        req.random_id = getConnectionsManager().getCurrentTime();
        for (TLRPC.User user : selectedUsers) {
            TLRPC.InputUser inputUser = getMessagesController().getInputUser(user);
            if (inputUser != null) {
                req.users.add(inputUser);
            }
        }
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            alertDialog.dismiss();
            if (error == null) {
//                getNotificationCenter().postNotificationName(NotificationCenter.groupingChanged);
                finishFragment();
            } else {
                ToastUtils.show(error.text);
            }
        }));
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
        alertDialog.setOnDismissListener(dialog1 -> getConnectionsManager().cancelRequest(reqId, true));
        showDialog(alertDialog);
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        if (mEtGroupName != null && mWatcher != null) {
            mEtGroupName.removeTextChangedListener(mWatcher);
        }
    }

    private void groupingUsers(List<TLRPC.User> users) {
        if (users == null) {
            return;
        }
        mapKeysList.clear();
        map.clear();
        for (TLRPC.User user : users) {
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
        Collections.sort(mapKeysList, (s1, s2) -> {
            char cv1 = s1.charAt(0);
            char cv2 = s2.charAt(0);
            if (cv1 == '#') {
                return 1;
            } else if (cv2 == '#') {
                return -1;
            }
            return s1.compareTo(s2);
        });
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
        if (!hasEmoji && !TextUtils.isEmpty(mEtGroupName.getText())) {
            showSaveDialog();
            return false;
        }
        return super.onBackPressed();
    }
}
