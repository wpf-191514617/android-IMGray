package im.rightkinghts.ui.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SecretChatHelper;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChannelCreateActivity;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.ContactAddActivity;
import im.rightkinghts.ui.ContactsActivity;
import im.rightkinghts.ui.GroupCreateActivity;
import im.rightkinghts.ui.GroupInviteActivity;
import im.rightkinghts.ui.NewContactActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.MenuDrawable;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.adapters.SearchAdapter;
import im.rightkinghts.ui.cells.UserCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.fragments.adapter.FmtContactsAdapter;
import im.rightkinghts.ui.hcells.ContactUserCell;
import im.rightkinghts.ui.hui.chats.MryDialogsActivity;
import im.rightkinghts.ui.hui.contacts.AddContactsActivity;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;
import im.rightkinghts.ui.hui.contacts.MyGroupingActivity;
import im.rightkinghts.ui.hui.contacts.NewFriendsActivity;
import im.rightkinghts.ui.hui.decoration.TopDecorationWithSearch;
import im.rightkinghts.ui.hui.discovery.ActionIntroActivity;
import im.rightkinghts.ui.hviews.MryEmptyTextProgressView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;
import im.rightkinghts.ui.hviews.swipelist.SlidingItemMenuRecyclerView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 * @create-date: 2019/9/26 21:15
 * @description: 联系人页面
 * 部分代码无用，后期删除
 */
public class ContactsFragment extends BaseFmts implements NotificationCenter.NotificationCenterDelegate {

    private FmtContactsAdapter listViewAdapter;
    private MryEmptyTextProgressView emptyView;
    private SlidingItemMenuRecyclerView listView;
    private LinearLayoutManager layoutManager;
    private SearchAdapter searchListViewAdapter;

    private ActionBarMenuItem sortItem;
    private ActionBarMenuItem addItem;
    private boolean sortByName;

    private int prevPosition;
    private int prevTop;
    private boolean scrollUpdated;
    private boolean floatingHidden;

    private boolean hasGps;
    private boolean searchWas;
    private boolean searching;
    private boolean onlyUsers;
    private boolean needPhonebook;
    private boolean destroyAfterSelect;
    private boolean returnAsResult;
    private boolean createSecretChat;
    private boolean creatingChat;
    private boolean allowBots = true;
    private boolean needForwardCount = true;
    private boolean needFinishFragment = true;
    private boolean resetDelegate = true;
    private int channelId;
    private int chatId;
    private String selectAlertString = null;
    private SparseArray<TLRPC.User> ignoreUsers;
    private boolean allowUsernameSearch = true;
    private FmtContactsDelegate delegate;

    private boolean askAboutContacts = true;

    private boolean disableSections;

    private boolean checkPermission = true;

    private final static int ADD_BUTTON = 1;

    private Context context;
    private FrameLayout searchLayout;
    private MrySearchView searchView;
    private SideBar sideBar;
    private boolean isCharClicked;


    public interface FmtContactsDelegate {
        void updateContactsApplyCount(int count);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactsDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.encryptedChatCreated);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactApplyUpdateCount);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
        checkPermission = UserConfig.getInstance(currentAccount).syncContacts;
        if (arguments != null) {
            onlyUsers = arguments.getBoolean("onlyUsers", false);
            destroyAfterSelect = arguments.getBoolean("destroyAfterSelect", false);
            returnAsResult = arguments.getBoolean("returnAsResult", false);
            createSecretChat = arguments.getBoolean("createSecretChat", false);
            selectAlertString = arguments.getString("selectAlertString");
            allowUsernameSearch = arguments.getBoolean("allowUsernameSearch", true);
            needForwardCount = arguments.getBoolean("needForwardCount", true);
            allowBots = arguments.getBoolean("allowBots", true);
            channelId = arguments.getInt("channelId", 0);
            needFinishFragment = arguments.getBoolean("needFinishFragment", true);
            chatId = arguments.getInt("chat_id", 0);
            disableSections = arguments.getBoolean("disableSections", false);
            resetDelegate = arguments.getBoolean("resetDelegate", false);
        } else {
            needPhonebook = true;
        }

        if (!createSecretChat && !returnAsResult) {
            sortByName = SharedConfig.sortContactsByName;
        }

        ContactsController.getInstance(currentAccount).checkInviteText();
    }

    private void initActionBar(FrameLayout frameLayout) {
        actionBar = createActionBar();
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString("Contacts", R.string.Contacts));
        actionBar.setBackButtonDrawable(new MenuDrawable());
        actionBar.getBackButton().setVisibility(View.GONE);
        frameLayout.addView(actionBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        actionBar.setDelegate(visible -> actionBar.getBackButton().setVisibility(visible ? View.VISIBLE : View.GONE));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == ADD_BUTTON) {
                    presentFragment(new AddContactsActivity());
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        if (BuildVars.OPEN_ADD_FRIENDS){
            addItem = menu.addItem(ADD_BUTTON, R.mipmap.ic_add_circle);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        context = getActivity();
        searching = false;
        searchWas = false;
        fragmentView = new FrameLayout(context) {
            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                super.onLayout(changed, left, top, right, bottom);
                emptyView.setTranslationY(AndroidUtilities.dp(250));
                if (listView.getAdapter() == listViewAdapter) {
                    if (emptyView.getVisibility() == VISIBLE) {
                    }
                } else {
                    //emptyView.setTranslationY(AndroidUtilities.dp(0));
                }
            }
        };
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        FrameLayout frameLayout = (FrameLayout) fragmentView;
        initActionBar(frameLayout);
        initList(frameLayout);
        initSearchView(frameLayout);
        initSideBar(frameLayout);
        return fragmentView;
    }

    private void initSearchView(FrameLayout frameLayout) {
        searchLayout = new FrameLayout(context);
        frameLayout.addView(searchLayout, LayoutHelper.createFrameWithActionBar(LayoutHelper.MATCH_PARENT, 55));
        searchView = new MrySearchView(context);
        searchView.setHintText(LocaleController.getString("SearchForPeopleAndGroups", R.string.SearchForPeopleAndGroups));
        searchLayout.setBackgroundColor(Theme.getColor(Theme.key_searchview_solidColor));
        searchView.setEditTextBackground(getParentActivity().getDrawable(R.drawable.shape_edit_bg));
        searchLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 35, Gravity.CENTER, 10, 10, 10, 10));
        searchView.setiSearchViewDelegate(new MrySearchView.ISearchViewDelegate() {
            @Override
            public void onStart(boolean focus) {
                if (focus) {
                    hideTitle(frameLayout);
                } else {
                    showTitle(frameLayout);
                }
            }

            @Override
            public void onSearchExpand() {
                searching = true;
                if (sortItem != null) {
                    sortItem.setVisibility(View.GONE);
                }
            }

            @Override
            public boolean canCollapseSearch() {
                searchListViewAdapter.searchDialogs(null);
                searching = false;
                searchWas = false;
                listView.setAdapter(listViewAdapter);
                listView.setSectionsType(1);
                listViewAdapter.notifyDataSetChanged();
                listView.setFastScrollVisible(true);
                listView.setVerticalScrollBarEnabled(false);
                emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
                emptyView.setTopImage(R.mipmap.img_empty_default);

                if (sortItem != null) {
                    sortItem.setVisibility(View.VISIBLE);
                }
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
                //String text = editText.getText().toString();
                if (text.length() != 0) {
                    searchWas = true;
                    if (listView != null) {
                        listView.setAdapter(searchListViewAdapter);
                        listView.setSectionsType(0);
                        searchListViewAdapter.notifyDataSetChanged();
                        listView.setFastScrollVisible(false);
                        listView.setVerticalScrollBarEnabled(true);
                    }
                    if (emptyView != null) {
                        //listView.setEmptyView(emptyView);
                        emptyView.setTopImage(R.mipmap.img_empty_default);
                        emptyView.setText(LocaleController.getString("NoResult", R.string.NoResult));
                    }
                }
                searchListViewAdapter.searchDialogs(text);
            }

            @Override
            public void onActionSearch(String trim) {

            }
        });
    }

    private void initSideBar(FrameLayout frameLayout) {
        TextView textView = new TextView(context);
        textView.setTextSize(50);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        frameLayout.addView(textView, LayoutHelper.createFrame(100, 100, Gravity.CENTER));

        sideBar = new SideBar(context);
        sideBar.setTextView(textView);
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        String[] chars = sortedUsersSectionsArray.toArray(new String[sortedUsersSectionsArray.size()]);
        sideBar.setChars(chars);
        frameLayout.addView(sideBar, LayoutHelper.createFrame(35, LayoutHelper.WRAP_CONTENT, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 0, 90, 0, 0));

        sideBar.setOnTouchingLetterChangedListener(s -> {
            if ("↑".equals(s)) {
                listView.scrollToPosition(0);
                searchLayout.setScrollY(0);
            } else if ("☆".equals(s)) {

            } else {
                int section = listViewAdapter.getSectionForChar(s.charAt(0));
                int position = listViewAdapter.getPositionForSection(section);
                if (position != -1) {
                    listView.getLayoutManager().scrollToPosition(position);
                    isCharClicked = true;
                }
            }
        });
    }

    private void initList(FrameLayout frameLayout) {

        LinearLayout container = new LinearLayout(context);
        frameLayout.addView(container, LayoutHelper.createFrameWithActionBar(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        searchListViewAdapter = new SearchAdapter(context, ignoreUsers, allowUsernameSearch, false, false, allowBots, true, 0);
        int inviteViaLink;
        if (chatId != 0) {
            TLRPC.Chat chat = MessagesController.getInstance(currentAccount).getChat(chatId);
            inviteViaLink = ChatObject.canUserDoAdminAction(chat, ChatObject.ACTION_INVITE) ? 1 : 0;
        } else if (channelId != 0) {
            TLRPC.Chat chat = MessagesController.getInstance(currentAccount).getChat(channelId);
            inviteViaLink = ChatObject.canUserDoAdminAction(chat, ChatObject.ACTION_INVITE) && TextUtils.isEmpty(chat.username) ? 2 : 0;
        } else {
            inviteViaLink = 0;
        }
        try {
            hasGps = ApplicationLoader.applicationContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS);
        } catch (Throwable e) {
            hasGps = false;
        }

        listViewAdapter = new FmtContactsAdapter(context, onlyUsers ? 1 : 0, needPhonebook, ignoreUsers, inviteViaLink, hasGps) {
            @Override
            public void notifyDataSetChanged() {
                super.notifyDataSetChanged();
                if (listView != null && listView.getAdapter() == this) {
                    int count = super.getItemCount();
                    emptyView.setVisibility(count == 2 ? View.VISIBLE : View.GONE);
                }
            }
        };
        listViewAdapter.setDelegate(userId -> {
            Bundle args = new Bundle();
            args.putInt("user_id", userId);
            presentFragment(new ContactAddActivity(args));
        });
        listViewAdapter.setOnContactHeaderItemClickListener(view -> {
            switch (view.getId()) {
                case R.id.ll_new_friend:
                    presentFragment(new NewFriendsActivity());
                    break;
                case R.id.ll_my_grouping:
                    presentFragment(new MyGroupingActivity());
                    break;
                case R.id.ll_my_group:
                    Bundle args1 = new Bundle();
                    args1.putInt("dialogsType", 6);
                    presentFragment(new MryDialogsActivity(args1));
                    break;
                case R.id.ll_my_channel:
                    Bundle args2 = new Bundle();
                    args2.putInt("dialogsType", 5);
                    presentFragment(new MryDialogsActivity(args2));
                    break;
            }
        });
        listViewAdapter.setSortType(1);
        listViewAdapter.setDisableSections(true);
        listViewAdapter.setClassGuid(getClassGuid());

        emptyView = new MryEmptyTextProgressView(context);
        emptyView.setShowAtCenter(true);
        emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
        emptyView.setTopImage(R.mipmap.img_empty_default);
        emptyView.showTextView();
        frameLayout.addView(emptyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));

        listView = new SlidingItemMenuRecyclerView(context) {
            @Override
            public void setPadding(int left, int top, int right, int bottom) {
                super.setPadding(left, top, right, bottom);
                if (emptyView != null) {
                    emptyView.setPadding(left, 0, right, bottom);
                }
            }
        };
        listView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        listView.setSectionsType(1);
        listView.setVerticalScrollBarEnabled(false);
        listView.addItemDecoration(new TopDecorationWithSearch());
        listView.setLayoutManager(layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));

//        StickyDecoration.Builder decorationBuilder = StickyDecoration.Builder
//                .init(position -> {
//                    //组名回调
//                    if (listViewAdapter.getItemCount() > position && position > -1) {
//                        //获取组名，用于判断是否是同一组
//                        String letter = listViewAdapter.getLetter(position);
//                        return letter;
//                    }
//                    return null;
//                })
//                .setGroupBackground(Theme.getColor(Theme.key_list_decorationBackground))
//                .setGroupTextColor(Theme.getColor(Theme.key_list_decorationTextColor))
//                .setGroupTextTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"))
//                .setGroupHeight(AndroidUtilities.dp(24))
//                .setGroupTextSize(AndroidUtilities.dp(13))
//                .setOffset(2)
//                .setTextSideMargin(AndroidUtilities.dp(15));
//        StickyDecoration decoration = decorationBuilder.build();
//        listView.addItemDecoration(decoration);

        listView.setAdapter(listViewAdapter);
        container.addView(listView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 10, 0, 10, 0));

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
                    if (returnAsResult) {
                        if (ignoreUsers != null && ignoreUsers.indexOfKey(user.id) >= 0) {
                            return;
                        }
                        //didSelectResult(user, true, null);
                    } else {
                        if (createSecretChat) {
                            if (user.id == UserConfig.getInstance(currentAccount).getClientUserId()) {
                                return;
                            }
                            creatingChat = true;
                            SecretChatHelper.getInstance(currentAccount).startSecretChat(getParentActivity(), user);
                        } else {
                            if (!user.contact && !user.bot && !getMessagesController().isSupportUser(user)) {
                                presentFragment(new AddContactsInfoActivity(null, user));
                                return;
                            } else {
                                Bundle args = new Bundle();
                                args.putInt("user_id", user.id);
                                if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args, getCurrentFragment())) {
                                    presentFragment(new ChatActivity(args), false);
                                }
                            }
                        }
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
                if ((!onlyUsers || inviteViaLink != 0) && section == 0) {
                    if (!needPhonebook) {
                        if (inviteViaLink != 0) {
                            if (row == 0) {
                                presentFragment(new GroupInviteActivity(chatId != 0 ? chatId : channelId));
                            }
                        } else {
                            if (row == 0) {
                                Bundle args = new Bundle();
                                presentFragment(new GroupCreateActivity(args));
                            } else if (row == 1) {
                                Bundle args = new Bundle();
                                args.putBoolean("onlyUsers", true);
                                args.putBoolean("destroyAfterSelect", true);
                                args.putBoolean("createSecretChat", true);
                                args.putBoolean("allowBots", false);
                                presentFragment(new ContactsActivity(args), false);
                            } else if (row == 2) {
                                SharedPreferences preferences = MessagesController.getGlobalMainSettings();
                                if (!BuildVars.DEBUG_VERSION && preferences.getBoolean("channel_intro", false)) {
                                    Bundle args = new Bundle();
                                    args.putInt("step", 0);
                                    presentFragment(new ChannelCreateActivity(args));
                                } else {
                                    presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_CHANNEL_CREATE));
                                    // todo apply()
                                    preferences.edit().putBoolean("channel_intro", true).commit();
                                }
                            }
                        }
                    }
                } else {
                    Object item1 = listViewAdapter.getItem(section, row);

                    if (item1 instanceof TLRPC.User) {
                        TLRPC.User user = (TLRPC.User) item1;
                        if (returnAsResult) {
                            if (ignoreUsers != null && ignoreUsers.indexOfKey(user.id) >= 0) {
                                return;
                            }
                            //didSelectResult(user, true, null);
                        } else {
                            if (createSecretChat) {
                                creatingChat = true;
                                SecretChatHelper.getInstance(currentAccount).startSecretChat(getParentActivity(), user);
                            } else {
                                Bundle args = new Bundle();
                                args.putInt("user_id", user.id);
                                if (MessagesController.getInstance(currentAccount).checkCanOpenChat(args, getCurrentFragment())) {
                                    presentFragment(new ChatActivity(args));
                                }
                            }
                        }
                    } else if (item1 instanceof ContactsController.Contact) {
                        ContactsController.Contact contact = (ContactsController.Contact) item1;
                        String usePhone = null;
                        if (!contact.phones.isEmpty()) {
                            usePhone = contact.phones.get(0);
                        }
                        if (usePhone == null || getParentActivity() == null) {
                            return;
                        }
                        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                        builder.setMessage(LocaleController.getString("InviteUser", R.string.InviteUser));
                        builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                        final String arg1 = usePhone;
                        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialogInterface, i) -> {
                            try {
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.fromParts("sms", arg1, null));
                                intent.putExtra("sms_body", ContactsController.getInstance(currentAccount).getInviteText(1));
                                getParentActivity().startActivityForResult(intent, 500);
                            } catch (Exception e) {
                                FileLog.e(e);
                            }
                        });
                        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                        showDialog(builder.create());
                    }
                }
            }
        });

        listView.addOnScrollListener(new RecyclerView.OnScrollListener() {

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
                int off = recyclerView.computeVerticalScrollOffset();
                if (off >= 0) {
                    searchLayout.setScrollY(off > AndroidUtilities.dp(55f) ? AndroidUtilities.dp(55f) : off);
                }
                if (!isCharClicked) {
                    LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                    int firstPosition = layoutManager.findFirstVisibleItemPosition();
                    String s = listViewAdapter.getLetter(firstPosition);
                    if (TextUtils.isEmpty(s) && listViewAdapter.getSectionForPosition(firstPosition) == 0) {
                        s = listViewAdapter.getLetter(listViewAdapter.getPositionForSection(1));
                    }
                    sideBar.setChooseChar(s);
                }
            }
        });

    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
        if (listViewAdapter != null) {
            listViewAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onResumeForBaseFragment() {
        super.onResumeForBaseFragment();
        if (listViewAdapter != null) {
            listViewAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactsDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.encryptedChatCreated);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.contactApplyUpdateCount);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    public void onPause() {
        super.onPause();
        closeSearchView(false);
    }

    public void closeSearchView(boolean anim) {
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField(anim);
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.contactsDidLoad) {
            if (listViewAdapter != null) {
                listViewAdapter.notifyDataSetChanged();
            }
            ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
            String[] chars = sortedUsersSectionsArray.toArray(new String[sortedUsersSectionsArray.size()]);
            if (sideBar != null) {
                sideBar.setChars(chars);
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
            if (createSecretChat && creatingChat) {
                TLRPC.EncryptedChat encryptedChat = (TLRPC.EncryptedChat) args[0];
                Bundle args2 = new Bundle();
                args2.putInt("enc_id", encryptedChat.id);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.closeChats);
                presentFragment(new ChatActivity(args2));
            }
        } else if (id == NotificationCenter.contactApplyUpdateCount) {
            if (listViewAdapter != null) {
                listViewAdapter.notifyDataSetChanged();
            }
        } else if (id == NotificationCenter.userFullInfoDidLoad) {
            if (args[0] != null) {
                int userId = (int) args[0];
                if (listViewAdapter != null) {
                    RecyclerView.ViewHolder holder = listView.findViewHolderForAdapterPosition(listViewAdapter.getItemPosition(userId));
                    if (holder != null) {
                        ContactUserCell userCell = holder.itemView.findViewById(R.id.contactUserCell);
                        userCell.setUserFull((TLRPC.UserFull) args[1]);
                    }
                }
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

    public void setDelegate(FmtContactsDelegate delegate) {
        this.delegate = delegate;
    }

    @Override
    public boolean onBackPressed() {
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
            return true;
        }
        return super.onBackPressed();
    }
}
