package im.rightkinghts.ui.hui.chats;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.SpanUtils;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.NewContactActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseSearchViewFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.ThemeDescription;
import im.rightkinghts.ui.adapters.SearchAdapter;
import im.rightkinghts.ui.cells.GraySectionCell;
import im.rightkinghts.ui.cells.LetterSectionCell;
import im.rightkinghts.ui.cells.ProfileSearchCell;
import im.rightkinghts.ui.cells.TextCell;
import im.rightkinghts.ui.cells.UserCell;
import im.rightkinghts.ui.components.EmptyTextProgressView;
import im.rightkinghts.ui.components.GroupCreateSpan;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hcells.AvatarDelCell;
import im.rightkinghts.ui.hcells.UserBoxCell;
import im.rightkinghts.ui.hui.adapter.CreateGroupAdapter;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/24 16:35
 * ModuleName:
 * Description: 新建群组页面第1个页面，从联系中选择进行建立群组聊天
 */
public class CreateGroupActivity extends BaseSearchViewFragment implements NotificationCenter.NotificationCenterDelegate {

    private CreateGroupAdapter listViewAdapter;
    private EmptyTextProgressView emptyView;
    private RecyclerListView listView;
    private LinearLayoutManager layoutManager;
    private SearchAdapter searchListViewAdapter;

    private boolean sortByName;

    private int prevPosition;
    private int prevTop;
    private boolean scrollUpdated;
    private boolean floatingHidden;

    private boolean searchWas;
    private boolean searching;
    private boolean needPhonebook;
    private boolean creatingChat;
    private boolean allowBots = true;
    private boolean needForwardCount = true;
    private boolean needFinishFragment = true;
    private boolean resetDelegate = true;
    private String selectAlertString = null;
    private SparseArray<TLRPC.User> ignoreUsers;
    private boolean allowUsernameSearch = true;

    private ContactsActivityDelegate delegate;

    private AlertDialog permissionDialog;
    private boolean askAboutContacts = true;

    private boolean disableSections;

    private boolean checkPermission = true;

    private final static int NEXT_BUTTON = 1;
    private MryTextView nextTextView;
    private MryTextView textInfoCell;

    private SparseArray<TLRPC.User> checkedMap = new SparseArray<>();

    private int chatType = ChatObject.CHAT_TYPE_MEGAGROUP;
    private SparseArray<GroupCreateSpan> selectedContacts = new SparseArray<>();
    private FrameLayout searchLayout;
    private CreateGroupHeaderAdapter headerAdapter;
    private FrameLayout headerLayout;
    private RecyclerListView headerListView;
    private SideBar sideBar;
    private boolean isCharClicked;
    private int maxCount = MessagesController.getInstance(currentAccount).maxMegagroupCount;


    public interface ContactsActivityDelegate {
        void didSelectContact(TLRPC.User user, String param, CreateGroupActivity activity);
    }


    public CreateGroupActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactsDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.encryptedChatCreated);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.closeChats);
        checkPermission = UserConfig.getInstance(currentAccount).syncContacts;
        needPhonebook = true;
        ContactsController.getInstance(currentAccount).checkInviteText();
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactsDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.encryptedChatCreated);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.closeChats);
        delegate = null;
    }

    @Override
    public View createView(Context context) {
        searching = false;
        searchWas = false;
        initActionBar();
        fragmentView = new FrameLayout(context) {
            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                super.onLayout(changed, left, top, right, bottom);
                if (listView.getAdapter() == listViewAdapter) {
                    if (emptyView.getVisibility() == VISIBLE) {
                        emptyView.setTranslationY(AndroidUtilities.dp(74));
                    }
                } else {
                    emptyView.setTranslationY(AndroidUtilities.dp(0));
                }
            }
        };
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        FrameLayout frameLayout = (FrameLayout) fragmentView;
        super.createView(context);
        initHeaderView(frameLayout, context);
        initList(frameLayout, context);
        initSideBar(frameLayout, context);
        updateHint();
        return fragmentView;
    }

    protected RecyclerListView getListView() {
        return listView;
    }

    @Override
    public MrySearchView getSearchView() {
        searchLayout = new FrameLayout(getParentActivity());
        searchLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        ((FrameLayout) fragmentView).addView(searchLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 55));
        searchView = new MrySearchView(getParentActivity());
        searchView.setHintText(LocaleController.getString("SearchForPeopleAndGroups", R.string.SearchForPeopleAndGroups));
        searchLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 35, Gravity.CENTER, 10, 10, 10, 10));
        return searchView;
    }

    private void initActionBar() {
        actionBar.setAllowOverlayTitle(false);
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("NewGroup", R.string.NewGroup));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == NEXT_BUTTON) {
                    onNextPressed();
                }
            }
        });
        actionBar.setBackTitle(LocaleController.getString("Cancel", R.string.Cancel));
        actionBar.getBackTitleTextView().setOnClickListener(v -> finishFragment());

        ActionBarMenu menu = actionBar.createMenu();
        nextTextView = new MryTextView(getParentActivity());
        nextTextView.setText(LocaleController.getString("Next", R.string.Next));
        nextTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        nextTextView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        nextTextView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle));
        nextTextView.setGravity(Gravity.CENTER_VERTICAL);
        menu.addItemView(NEXT_BUTTON, nextTextView);

    }

    //    private void initSearchView(FrameLayout frameLayout) {
    //        searchView = new MrySearchView(getParentActivity());
    //        searchView.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
    //        frameLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 46));
    //        searchView.setiSearchViewDelegate(new MrySearchView.ISearchViewDelegate() {
    //            @Override
    //            public void onStart(boolean focus) {
    //                if (focus) {
    //                    hideTitle(frameLayout);
    //                } else {
    //                    showTitle(frameLayout);
    //                }
    //            }
    //
    //            @Override
    //            public void onSearchExpand() {
    //                searching = true;
    //            }
    //
    //            @Override
    //            public boolean canCollapseSearch() {
    //                searchListViewAdapter.searchDialogs(null);
    //                searching = false;
    //                searchWas = false;
    //                listView.setAdapter(listViewAdapter);
    //                listViewAdapter.notifyDataSetChanged();
    //                listView.setVerticalScrollBarEnabled(false);
    //                listView.setEmptyView(null);
    //                emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
    //
    //                return true;
    //            }
    //
    //            @Override
    //            public void onSearchCollapse() {
    //                searching = false;
    //                searchWas = false;
    //
    //            }
    //
    //            @Override
    //            public void onTextChange(String text) {
    //                if (searchListViewAdapter == null) {
    //                    return;
    //                }
    //                if (text.length() != 0) {
    //                    searchWas = true;
    //                    if (listView != null) {
    //                        listView.setAdapter(searchListViewAdapter);
    //                        searchListViewAdapter.notifyDataSetChanged();
    //                        listView.setVerticalScrollBarEnabled(false);
    //                    }
    //                    if (emptyView != null) {
    //                        listView.setEmptyView(emptyView);
    //                        emptyView.setText(LocaleController.getString("NoResult", R.string.NoResult));
    //                    }
    //                }
    //                searchListViewAdapter.searchDialogs(text);
    //            }
    //        });
    //
    //        View headerShadow = new View(getParentActivity());
    //        headerShadow.setBackgroundResource(R.drawable.header_shadow);
    //        frameLayout.addView(headerShadow, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 1, 0, AndroidUtilities.dp(45), 0, 0));
    //
    //        textInfoCell = new SectionCell(getParentActivity());
    //        textInfoCell.setText(LocaleController.getString("SelectOneOrMoreContacts", R.string.SelectOneOrMoreContacts));
    //        frameLayout.addView(textInfoCell, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 46, 0, AndroidUtilities.dp(45), 0, 0));
    //    }


    private void initHeaderView(FrameLayout frameLayout, Context context) {
        headerLayout = new FrameLayout(context);
        headerLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
        frameLayout.addView(headerLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 65, AndroidUtilities.dp(10), AndroidUtilities.dp(55), AndroidUtilities.dp(10), 0));
        textInfoCell = createTextInfoCell(context);
        headerLayout.addView(textInfoCell, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        headerListView = new RecyclerListView(context);
        headerListView.setLayoutManager(new LinearLayoutManager(context, RecyclerView.HORIZONTAL, false));
        headerListView.setHorizontalScrollBarEnabled(false);
        headerListView.setAdapter(headerAdapter = new CreateGroupHeaderAdapter());
        headerLayout.addView(headerListView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
    }

    private void initList(FrameLayout frameLayout, Context context) {
        emptyView = new EmptyTextProgressView(context);
        emptyView.setShowAtCenter(true);
        emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
        emptyView.showTextView();
        frameLayout.addView(emptyView, LayoutHelper.createFrameSearchWithoutActionBar(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        searchListViewAdapter = new SearchAdapter(context, ignoreUsers, allowUsernameSearch, false, false, allowBots, true, 0) {
            @Override
            public void notifyDataSetChanged() {
                super.notifyDataSetChanged();
                if (listView != null && listView.getAdapter() == this) {
                    int count = super.getItemCount();
                    headerLayout.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
                }
            }
        };
        int inviteViaLink = 0;

        listViewAdapter = new CreateGroupAdapter(context) {
            @Override
            public void notifyDataSetChanged() {
                super.notifyDataSetChanged();
                if (listView != null && listView.getAdapter() == this) {
                    int count = super.getItemCount();
                    emptyView.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
                    headerLayout.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
                }
            }
        };
        listViewAdapter.setDisableSections(true);

        listView = new RecyclerListView(context) {
            @Override
            public void setPadding(int left, int top, int right, int bottom) {
                super.setPadding(left, top, right, bottom);
                if (emptyView != null) {
                    emptyView.setPadding(left, top, right, bottom);
                }
            }
        };
        // 隐藏滚动条
        listView.setVerticalScrollBarEnabled(false);
        listView.setLayoutManager(layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));

        //------------- StickyDecoration 使用部分  ----------------
//        StickyDecoration.Builder decorationBuilder = StickyDecoration.Builder
//                .init(new GroupListener() {
//                    @Override
//                    public String getGroupName(int position) {
//                        //组名回调
//                        if (listViewAdapter.getItemCount() > position && position > -1) {
//                            //获取组名，用于判断是否是同一组
//                            String letter = listViewAdapter.getLetter(position);
//                            return letter;
//                        }
//                        return null;
//                    }
//                })
//                .setGroupBackground(Theme.getColor(Theme.key_list_decorationBackground))
//                .setGroupTextColor(Theme.getColor(Theme.key_list_decorationTextColor))
//                .setGroupTextTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"))
//                .setGroupHeight(AndroidUtilities.dp(24))
//                .setGroupTextSize(AndroidUtilities.dp(14))
//                .setTextSideMargin(AndroidUtilities.dp(15));
//
//        StickyDecoration decoration = decorationBuilder.build();
//
//        listView.addItemDecoration(decoration);
        listView.setAdapter(listViewAdapter);
        listView.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, AndroidUtilities.dp(10), AndroidUtilities.dp(130), AndroidUtilities.dp(10), AndroidUtilities.dp(10)));

        listView.setOnItemClickListener((view, position) -> {
            if (searching && searchWas) {
                Object object = searchListViewAdapter.getItem(position);
                if (object instanceof TLRPC.User) {
                    TLRPC.User user = (TLRPC.User) object;
                    if (user == null) {
                        return;
                    }
                    if (searchListViewAdapter.isGlobalSearch(position)) {
                        ArrayList<TLRPC.User> users = new ArrayList<>();
                        users.add(user);
                        MessagesController.getInstance(currentAccount).putUsers(users, false);
                        MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, false, true);
                    }

//                    Bundle args = new Bundle();
//                    args.putInt("user_id", user.id);
//                    if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args, CreateGroupActivity.this)) {
//                        presentFragment(new ChatActivity(args), true);
//                    }

                    if (user.bot) {
                        if (user.bot_nochats) {
                            ToastUtils.show(R.string.BotCantJoinGroups);
                            return;
                        }
                    } else {
                        if (checkedMap.indexOfKey(user.id) >= 0) {
                            checkedMap.remove(user.id);
                        } else {
                            checkedMap.put(user.id, user);
                        }
                        listViewAdapter.setCheckedMap(checkedMap);
                        listViewAdapter.notifyDataSetChanged();
                        headerAdapter.notifyDataSetChanged();
                    }


                } else if (object instanceof String) {
                    String str = (String) object;
                    if (!str.equals("section")) {
                        NewContactActivity activity = new NewContactActivity();
                        activity.setInitialPhoneNumber(str);
                        presentFragment(activity);
                    }
                }
            } else {
                int section = listViewAdapter.getSectionForPosition(position);
                int row = listViewAdapter.getPositionInSectionForPosition(position);
                if (row < 0 || section < 0) {
                    return;
                }

                Object item1 = listViewAdapter.getItem(section, row);

                if (item1 instanceof TLRPC.User) {
                    TLRPC.User user = (TLRPC.User) item1;
                    //Bundle args = new Bundle();
                    //args.putInt("user_id", user.id);
                    //if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args, CreateGroupActivity.this)) {
                    //    presentFragment(new ChatActivity(args), true);
                    //}

                    if (user.bot) {
                        if (user.bot_nochats) {
                            ToastUtils.show(R.string.BotCantJoinGroups);
                            return;
                        }
                    } else {
                        if (checkedMap.indexOfKey(user.id) >= 0) {
                            checkedMap.remove(user.id);

                            View childAt = layoutManager.findViewByPosition(position);
                            if (childAt instanceof UserBoxCell) {
                                UserBoxCell cell = (UserBoxCell) childAt;
                                cell.setChecked(false, true);
                            }
                        } else {
                            checkedMap.put(user.id, user);
                            View childAt = layoutManager.findViewByPosition(position);
                            if (childAt instanceof UserBoxCell) {
                                UserBoxCell cell = (UserBoxCell) childAt;
                                cell.setChecked(true, true);
                            }

                        }
                        listViewAdapter.setCheckedMap(checkedMap);
                        headerAdapter.notifyDataSetChanged();
                        //listViewAdapter.setCheckedMap(checkedMap);
                        //listViewAdapter.notifyItemChanged(position);
                    }
                }
            }

            updateHint();

            if (searchView != null && searchView.isSearchFieldVisible()) {
                searchView.closeSearchField();
            }

        });

        listView.setOnScrollListener(new RecyclerView.OnScrollListener() {

            private boolean scrollingManually;

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                isCharClicked = false;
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
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (!isCharClicked) {
                    LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                    int firstPosition = layoutManager.findFirstVisibleItemPosition();
                    String s = listViewAdapter.getLetter(firstPosition);
                    sideBar.setChooseChar(s);
                }
            }
        });
    }

    private MryTextView createTextInfoCell(Context context) {
        MryTextView textView = new MryTextView(context);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        //textView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        textView.setTextColor(Theme.getColor(Theme.key_graySectionText));
        textView.setGravity(Gravity.CENTER);
        textView.setText(LocaleController.getString("SelectOneOrMoreContacts", R.string.SelectOneOrMoreContacts));
        return textView;
    }

    private void initSideBar(FrameLayout frameLayout, Context context) {
        TextView textView = new TextView(context);
        textView.setTextSize(AndroidUtilities.dp(18));
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textView.setVisibility(View.GONE);
        frameLayout.addView(textView, LayoutHelper.createFrame(AndroidUtilities.dp(25), AndroidUtilities.dp(25), Gravity.CENTER));

        sideBar = new SideBar(context);
        sideBar.setTextView(textView);
        frameLayout.addView(sideBar, LayoutHelper.createFrame(35, LayoutHelper.MATCH_PARENT, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 0, 45, 0, 45));

        sideBar.setOnTouchingLetterChangedListener(new SideBar.OnTouchingLetterChangedListener() {

            @Override
            public void onTouchingLetterChanged(String s) {
                if ("↑".equals(s)) {
                    listView.scrollToPosition(0);
                } else if ("☆".equals(s)) {
                    listView.scrollToPosition(0);
                } else {
                    int section = listViewAdapter.getSectionForChar(s.charAt(0));
                    int position = listViewAdapter.getPositionForSection(section);
                    if (position != -1) {
                        listView.getLayoutManager().scrollToPosition(position);
                        isCharClicked = true;
                    }
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listViewAdapter != null) {
            listViewAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
        }
    }

    private void onNextPressed() {
        if (checkedMap.size() > 0) {
            ArrayList<Integer> result = new ArrayList<>();
            for (int a = 0; a < checkedMap.size(); a++) {
                result.add(checkedMap.keyAt(a));
            }
            Bundle args = new Bundle();
            args.putIntegerArrayList("result", result);
            args.putInt("chatType", chatType);
            presentFragment(new CreateGroupFinalActivity(args));
        } else {
            ToastUtils.show(R.string.YouMustChooseMoreThanOneUser);
        }
    }

    private void updateHint() {
        if (checkedMap.size() != 0) {
            actionBar.setSubtitle(new SpanUtils().append(String.valueOf(checkedMap.size())).setForegroundColor(0xFF00FF80).append("/").append(String.valueOf(maxCount)).create());
        } else {
            actionBar.setSubtitle(null);
        }
        nextTextView.setEnabled(checkedMap.size() != 0);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void onDialogDismiss(Dialog dialog) {
        super.onDialogDismiss(dialog);
    }


    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.contactsDidLoad) {
            if (listViewAdapter != null) {
                listViewAdapter.notifyDataSetChanged();
            }
        } else if (id == NotificationCenter.updateInterfaces) {
            int mask = (Integer) args[0];
            if ((mask & MessagesController.UPDATE_MASK_AVATAR) != 0 || (mask & MessagesController.UPDATE_MASK_NAME) != 0 || (mask & MessagesController.UPDATE_MASK_STATUS) != 0) {
                updateVisibleRows(mask);
            }
            if ((mask & MessagesController.UPDATE_MASK_STATUS) != 0 && !sortByName && listViewAdapter != null) {
                listViewAdapter.sortOnlineContacts();
            }
        } else if (id == NotificationCenter.encryptedChatCreated) {

        } else if (id == NotificationCenter.closeChats) {
            if (!creatingChat) {
                removeSelfFromStack();
            }
        }
    }

    private void updateVisibleRows(int mask) {
        if (listView != null) {
            int count = listView.getChildCount();
            for (int a = 0; a < count; a++) {
                View child = listView.getChildAt(a);
                if (child instanceof UserCell) {
                    ((UserCell) child).update(mask);
                }
            }
        }
    }

    public void setDelegate(ContactsActivityDelegate delegate) {
        this.delegate = delegate;
    }

    @Override
    public void onSearchExpand() {
        searching = true;
    }

    @Override
    public boolean canCollapseSearch() {
        searchListViewAdapter.searchDialogs(null);
        searching = false;
        searchWas = false;
        listView.setAdapter(listViewAdapter);
        listViewAdapter.notifyDataSetChanged();
        listView.setVerticalScrollBarEnabled(false);
        listView.setEmptyView(null);
        emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
        return true;
    }

    @Override
    public void onSearchCollapse() {
        searching = false;
        searchWas = false;
    }

    @Override
    public void onTextChange(String text) {
        if (searchListViewAdapter == null) {
            return;
        }
        if (text.length() != 0) {
            searchWas = true;
            if (listView != null) {
                listView.setAdapter(searchListViewAdapter);
                searchListViewAdapter.notifyDataSetChanged();
                listView.setVerticalScrollBarEnabled(false);
            }
            if (emptyView != null) {
                listView.setEmptyView(emptyView);
                emptyView.setText(LocaleController.getString("NoResult", R.string.NoResult));
            }
        }
        searchListViewAdapter.searchDialogs(text);
    }

    private class CreateGroupHeaderAdapter extends RecyclerListView.SelectionAdapter {

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            AvatarDelCell cell = new AvatarDelCell(getParentActivity());
            cell.setLayoutParams(new RecyclerView.LayoutParams(AndroidUtilities.dp(65), AndroidUtilities.dp(65)));
            return new RecyclerListView.Holder(cell);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            AvatarDelCell cell = (AvatarDelCell) holder.itemView;
            TLRPC.User user = checkedMap.valueAt(position);
            cell.setUser(user);
            cell.setDelegate(() -> {
                checkedMap.remove(user.id);
                notifyDataSetChanged();
                listViewAdapter.setCheckedMap(checkedMap);
                listViewAdapter.notifyDataSetChanged();
                updateHint();
            });
        }

        @Override
        public int getItemCount() {
            return checkedMap.size();
        }

        @Override
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
            if (headerListView != null && headerListView.getAdapter() == this) {
                int count = getItemCount();
                headerListView.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
                textInfoCell.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
            }
        }
    }

    @Override
    public ThemeDescription[] getThemeDescriptions() {
        ThemeDescription.ThemeDescriptionDelegate cellDelegate = () -> {
            if (listView != null) {
                int count = listView.getChildCount();
                for (int a = 0; a < count; a++) {
                    View child = listView.getChildAt(a);
                    if (child instanceof UserCell) {
                        ((UserCell) child).update(0);
                    } else if (child instanceof ProfileSearchCell) {
                        ((ProfileSearchCell) child).update(0);
                    }
                }
            }
        };

        return new ThemeDescription[]{
                new ThemeDescription(fragmentView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),

                new ThemeDescription(actionBar, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(listView, ThemeDescription.FLAG_LISTGLOWCOLOR, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_ITEMSCOLOR, null, null, null, null, Theme.key_actionBarDefaultIcon),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_TITLECOLOR, null, null, null, null, Theme.key_actionBarDefaultTitle),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SELECTORCOLOR, null, null, null, null, Theme.key_actionBarDefaultSelector),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SEARCH, null, null, null, null, Theme.key_actionBarDefaultSearch),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SEARCHPLACEHOLDER, null, null, null, null, Theme.key_actionBarDefaultSearchPlaceholder),

                new ThemeDescription(listView, ThemeDescription.FLAG_SELECTOR, null, null, null, null, Theme.key_listSelector),

                new ThemeDescription(listView, ThemeDescription.FLAG_SECTIONS, new Class[]{LetterSectionCell.class}, new String[]{"textView"}, null, null, null, Theme.key_windowBackgroundWhiteGrayText4),

                new ThemeDescription(listView, 0, new Class[]{View.class}, Theme.dividerPaint, null, null, Theme.key_divider),

                new ThemeDescription(emptyView, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_emptyListPlaceholder),

                new ThemeDescription(listView, ThemeDescription.FLAG_FASTSCROLL, null, null, null, null, Theme.key_fastScrollActive),
                new ThemeDescription(listView, ThemeDescription.FLAG_FASTSCROLL, null, null, null, null, Theme.key_fastScrollInactive),
                new ThemeDescription(listView, ThemeDescription.FLAG_FASTSCROLL, null, null, null, null, Theme.key_fastScrollText),

                new ThemeDescription(listView, 0, new Class[]{UserCell.class}, new String[]{"nameTextView"}, null, null, null, Theme.key_windowBackgroundWhiteBlackText),
                new ThemeDescription(listView, 0, new Class[]{UserCell.class}, new String[]{"statusColor"}, null, null, cellDelegate, Theme.key_windowBackgroundWhiteGrayText),
                new ThemeDescription(listView, 0, new Class[]{UserCell.class}, new String[]{"statusOnlineColor"}, null, null, cellDelegate, Theme.key_windowBackgroundWhiteBlueText),
                new ThemeDescription(listView, 0, new Class[]{UserCell.class}, null, new Drawable[]{Theme.avatar_savedDrawable}, null, Theme.key_avatar_text),
                new ThemeDescription(null, 0, null, null, null, cellDelegate, Theme.key_avatar_backgroundRed),
                new ThemeDescription(null, 0, null, null, null, cellDelegate, Theme.key_avatar_backgroundOrange),
                new ThemeDescription(null, 0, null, null, null, cellDelegate, Theme.key_avatar_backgroundViolet),
                new ThemeDescription(null, 0, null, null, null, cellDelegate, Theme.key_avatar_backgroundGreen),
                new ThemeDescription(null, 0, null, null, null, cellDelegate, Theme.key_avatar_backgroundCyan),
                new ThemeDescription(null, 0, null, null, null, cellDelegate, Theme.key_avatar_backgroundBlue),
                new ThemeDescription(null, 0, null, null, null, cellDelegate, Theme.key_avatar_backgroundPink),

                new ThemeDescription(listView, ThemeDescription.FLAG_TEXTCOLOR | ThemeDescription.FLAG_CHECKTAG, new Class[]{TextCell.class}, new String[]{"textView"}, null, null, null, Theme.key_windowBackgroundWhiteBlackText),
                new ThemeDescription(listView, ThemeDescription.FLAG_TEXTCOLOR | ThemeDescription.FLAG_CHECKTAG, new Class[]{TextCell.class}, new String[]{"textView"}, null, null, null, Theme.key_windowBackgroundWhiteBlueText2),
                new ThemeDescription(listView, 0, new Class[]{TextCell.class}, new String[]{"imageView"}, null, null, null, Theme.key_windowBackgroundWhiteGrayIcon),


                new ThemeDescription(listView, 0, new Class[]{GraySectionCell.class}, new String[]{"textView"}, null, null, null, Theme.key_graySectionText),
                new ThemeDescription(listView, ThemeDescription.FLAG_CELLBACKGROUNDCOLOR, new Class[]{GraySectionCell.class}, null, null, null, Theme.key_graySection),

                new ThemeDescription(listView, 0, new Class[]{ProfileSearchCell.class}, null, new Drawable[]{Theme.dialogs_groupDrawable, Theme.dialogs_broadcastDrawable, Theme.dialogs_botDrawable}, null, Theme.key_chats_nameIcon),
                new ThemeDescription(listView, 0, new Class[]{ProfileSearchCell.class}, null, new Drawable[]{Theme.dialogs_verifiedCheckDrawable}, null, Theme.key_chats_verifiedCheck),
                new ThemeDescription(listView, 0, new Class[]{ProfileSearchCell.class}, null, new Drawable[]{Theme.dialogs_verifiedDrawable}, null, Theme.key_chats_verifiedBackground),
                new ThemeDescription(listView, 0, new Class[]{ProfileSearchCell.class}, Theme.dialogs_offlinePaint, null, null, Theme.key_windowBackgroundWhiteGrayText3),
                new ThemeDescription(listView, 0, new Class[]{ProfileSearchCell.class}, Theme.dialogs_onlinePaint, null, null, Theme.key_windowBackgroundWhiteBlueText3),
                new ThemeDescription(listView, 0, new Class[]{ProfileSearchCell.class}, null, new Paint[]{Theme.dialogs_namePaint, Theme.dialogs_searchNamePaint}, null, null, Theme.key_chats_name),
                new ThemeDescription(listView, 0, new Class[]{ProfileSearchCell.class}, null, new Paint[]{Theme.dialogs_nameEncryptedPaint, Theme.dialogs_searchNameEncryptedPaint}, null, null, Theme.key_chats_secretName),
        };
    }
}
