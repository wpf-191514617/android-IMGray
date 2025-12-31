package im.rightkinghts.ui.newcall;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseSearchViewFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.ThemeDescription;
import im.rightkinghts.ui.adapters.SearchAdapter;
import im.rightkinghts.ui.cells.GraySectionCell;
import im.rightkinghts.ui.cells.LetterSectionCell;
import im.rightkinghts.ui.cells.ProfileSearchCell;
import im.rightkinghts.ui.cells.TextCell;
import im.rightkinghts.ui.cells.UserCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.DialogCommonList;
import im.rightkinghts.ui.hui.adapter.AddNewCallAdapter;
import im.rightkinghts.ui.hui.visualcall.VisualCallActivity;
import im.rightkinghts.ui.hviews.MryEmptyTextProgressView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 新建新呼叫
 */
public class AddNewCallActivity extends BaseSearchViewFragment implements NotificationCenter.NotificationCenterDelegate {

    private AddNewCallAdapter listViewAdapter;
    private MryEmptyTextProgressView emptyView;
    private RecyclerListView listView;
    private LinearLayoutManager layoutManager;
    private SearchAdapter searchListViewAdapter;

    private boolean sortByName;

    private boolean searchWas;
    private boolean searching;
    private boolean creatingChat;
    private boolean allowBots = true;
    private SparseArray<TLRPC.User> ignoreUsers;
    private boolean allowUsernameSearch = true;

    private ContactsActivityDelegate delegate;

    private boolean checkPermission = true;

    private final static int search_button = 0;
    private final static int sort_button = 2;
    private final static int DONE_BUTTON = 1;
    private FrameLayout searchLayout;
    private SideBar sideBar;
    private boolean isCharClicked;

    public interface ContactsActivityDelegate {
        void didSelectContact(TLRPC.User user, String param, AddNewCallActivity activity);
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactsDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.encryptedChatCreated);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.closeChats);
        checkPermission = UserConfig.getInstance(currentAccount).syncContacts;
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
    protected MrySearchView getSearchView() {
        searchLayout = new FrameLayout(getParentActivity());
        searchLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        ((FrameLayout) fragmentView).addView(searchLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 55));
        searchView = new MrySearchView(getParentActivity());
        searchView.setHintText(LocaleController.getString("Search", R.string.Search));
        searchLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 35, Gravity.CENTER, 10, 10, 10, 10));
        return searchView;
    }

    protected RecyclerListView getListView() {
        return listView;
    }

    @Override
    public View createView(Context context) {
        searching = false;
        searchWas = false;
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
        initActionBar();
        super.createView(context);
        initList(frameLayout, context);
        initSideBar(frameLayout, context);
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setAllowOverlayTitle(false);
        actionBar.setCastShadows(false);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setTitle(LocaleController.getString("NewCall", R.string.NewCall));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }


    private void initList(FrameLayout frameLayout, Context context) {
        emptyView = new MryEmptyTextProgressView(context);
//        emptyView.setShowAtCenter(true);
        emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
        emptyView.setTopImage(R.mipmap.img_empty_default);
        emptyView.showTextView();
        emptyView.setShowAtCenter(true);
        emptyView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        frameLayout.addView(emptyView, LayoutHelper.createFrameSearchWithoutActionBar(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        searchListViewAdapter = new SearchAdapter(context, ignoreUsers, allowUsernameSearch, false, false, allowBots, true, 0);

        listViewAdapter = new AddNewCallAdapter(context) {
            @Override
            public void notifyDataSetChanged() {
                super.notifyDataSetChanged();
                if (listView != null && listView.getAdapter() == this) {
                    int count = super.getItemCount();
                    emptyView.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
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
        listView.setHasFixedSize(true);
        listView.setNestedScrollingEnabled(false);
        listView.setVerticalScrollBarEnabled(false);

        listView.setLayoutManager(layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));

        listView.setAdapter(listViewAdapter);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, AndroidUtilities.dp(10), AndroidUtilities.dp(55), AndroidUtilities.dp(10), AndroidUtilities.dp(10)));
        listView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));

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
                    startCall(user);
                }
            } else {
                int section = listViewAdapter.getSectionForPosition(position);
                int row = listViewAdapter.getPositionInSectionForPosition(position);
                if (row < 0 || section < 0) {
                    return;
                }
                Object item = listViewAdapter.getItem(section, row);
                if (item instanceof TLRPC.User) {
                    TLRPC.User user = (TLRPC.User) item;
                    startCall(user);
                }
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
                    if (TextUtils.isEmpty(s) && listViewAdapter.getSectionForPosition(firstPosition) == 0) {
                        s = listViewAdapter.getLetter(listViewAdapter.getPositionForSection(1));
                    }
                    sideBar.setChooseChar(s);
                }
            }
        });
    }

    private void initSideBar(FrameLayout frameLayout, Context context) {
        TextView textView = new TextView(context);
        textView.setTextSize(50);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        frameLayout.addView(textView, LayoutHelper.createFrame(100, 100, Gravity.CENTER));

        sideBar = new SideBar(context);
        sideBar.setTextView(textView);
        frameLayout.addView(sideBar, LayoutHelper.createFrame(35, LayoutHelper.MATCH_PARENT, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 0, 45, 0, 45));

        sideBar.setOnTouchingLetterChangedListener(s -> {

            if ("↑".equals(s)) {
                listView.scrollToPosition(0);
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

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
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
}
