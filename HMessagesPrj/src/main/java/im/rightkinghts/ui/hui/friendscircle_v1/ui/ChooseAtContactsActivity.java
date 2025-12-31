package im.rightkinghts.ui.hui.friendscircle_v1.ui;


import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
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
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.decoration.StickyDecoration;
import im.rightkinghts.ui.hui.adapter.CreateSecureAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FCIndexBar;
import im.rightkinghts.ui.hviews.search.MrySearchView;


/**
 * 选择要@的联系人
 */
public class ChooseAtContactsActivity extends BaseSearchViewFragment implements NotificationCenter.NotificationCenterDelegate {

    private CreateSecureAdapter listViewAdapter;
    private EmptyTextProgressView emptyView;
    private RecyclerListView listView;
    private LinearLayoutManager layoutManager;
    private SearchAdapter searchListViewAdapter;
    private boolean searchWas;
    private boolean searching;
    private boolean creatingChat;
    private boolean allowBots = true;
    private boolean allowUsernameSearch = true;
    private ContactsActivityDelegate delegate;
    private AlertDialog permissionDialog;
    private boolean askAboutContacts = true;
    private boolean checkPermission = true;
    private FCIndexBar sideBar;

//    private SectionCell textInfoCell;

    public interface ContactsActivityDelegate {
        void didSelectContact(TLRPC.User user);
    }

    public ChooseAtContactsActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.contactsDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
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
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.closeChats);
        delegate = null;
        if (set != null && set.isStarted()) {
            set.cancel();
            set.end();
        }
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
        FrameLayout frameLayout = (FrameLayout) fragmentView;
        super.createView(context);
        initList(frameLayout, context);
        initSideBar(frameLayout, context);
        return fragmentView;
    }

    @Override
    protected MrySearchView getSearchView() {
        searchView = new MrySearchView(getParentActivity());
        ((FrameLayout) fragmentView).addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 46));
        return searchView;
    }

    protected RecyclerListView getListView() {
        return listView;
    }

    private void initActionBar() {
        actionBar.setAllowOverlayTitle(false);
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("ChooseAtContacts", R.string.ChooseAtContacts));
        actionBar.setBackTitle(LocaleController.getString("Cancel", R.string.Cancel));
        actionBar.getBackTitleTextView().setOnClickListener(v -> finishFragment());
    }

    @Override
    protected void initSearchView() {
        super.initSearchView();
        searchView.setHintText(LocaleController.getString("Search", R.string.Search));
    }

    private void initList(FrameLayout frameLayout, Context context) {
        emptyView = new EmptyTextProgressView(context);
        emptyView.setShowAtCenter(true);
        emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
        emptyView.showTextView();
        frameLayout.addView(emptyView, LayoutHelper.createFrameSearchWithoutActionBar(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        searchListViewAdapter = new SearchAdapter(context, null, allowUsernameSearch, false, false, allowBots, true, 0);

        listViewAdapter = new CreateSecureAdapter(context) {
            @Override
            public void notifyDataSetChanged() {
                super.notifyDataSetChanged();
                if (listView != null && listView.getAdapter() == this) {
                    int count = super.getItemCount();
                    emptyView.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
                    //更新sidebar
                    if (listViewAdapter.getItemCount() > 0) {
                        Set<String> letters = new TreeSet<>();
                        for (int i = 0; i < count; i++) {
                            String letter = listViewAdapter.getLetter(i);
                            if (!TextUtils.isEmpty(letter)) {
                                letters.add(letter);
                            }
                        }
                        if (letters.size() > 0) {
                            String[] strings = new String[letters.size()];
                            letters.toArray(strings);
                            sideBar.setChars(strings);
                        }
                    }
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
        //listView.setSectionsType(1);                  // 显示header
        listView.setVerticalScrollBarEnabled(false);    // 隐藏滚动条
        listView.setLayoutManager(layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));

        //------------- StickyDecoration 使用部分  ----------------
        StickyDecoration.Builder decorationBuilder = StickyDecoration.Builder
                .init(position -> {
                    //组名回调
                    if (listViewAdapter.getItemCount() > position && position > -1) {
                        //获取组名，用于判断是否是同一组
                        String letter = listViewAdapter.getLetter(position);
                        return letter;
                    }
                    return null;
                })
                .setGroupBackground(Theme.getColor(Theme.key_windowBackgroundGray))
                .setGroupTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                .setGroupTextTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"))
                .setGroupHeight(AndroidUtilities.dp(24))
                .setDivideColor(Color.parseColor("#EE96BC"))
                .setGroupTextSize(AndroidUtilities.dp(14))
                .setTextSideMargin(AndroidUtilities.dp(15));

        StickyDecoration decoration = decorationBuilder.build();

        listView.addItemDecoration(decoration);
        listView.setAdapter(listViewAdapter);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 0, AndroidUtilities.dp(46), 0, 0));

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

                    if (user.id == UserConfig.getInstance(currentAccount).getClientUserId()) {
                        return;
                    }

                    if (searchView != null && searchView.isSearchFieldVisible()) {
                        searchView.closeSearchField();
                    }

                    creatingChat = true;
                    if (delegate != null) {
                        delegate.didSelectContact(user);
                        finishFragment();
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
                    creatingChat = true;
                    if (delegate != null) {
                        delegate.didSelectContact(user);
                        finishFragment();
                    }
                }
            }
        });

        listView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    if (searching && searchWas) {
                        AndroidUtilities.hideKeyboard(getParentActivity().getCurrentFocus());
                    }
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
            }
        });

    }

    private void initSideBar(FrameLayout frameLayout, Context context) {
        TextView textView = new TextView(context);
        textView.setTextSize(50);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        frameLayout.addView(textView, LayoutHelper.createFrame(100, 100, Gravity.CENTER));

        sideBar = new FCIndexBar(context);
        sideBar.setTextView(textView);
        frameLayout.addView(sideBar, LayoutHelper.createFrame(35, LayoutHelper.WRAP_CONTENT, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 0, 45, 0, 45));
        sideBar.setOnTouchingLetterChangedListener(s -> {
            int section = listViewAdapter.getSectionForChar(s.charAt(0));
            int position = listViewAdapter.getPositionForSection(section);
            if (position != -1) {
                listView.getLayoutManager().scrollToPosition(position);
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

    private AccelerateDecelerateInterpolator accelerateDecelerateInterpolator = new AccelerateDecelerateInterpolator();
    private AnimatorSet set = null;

    @Override
    protected AnimatorSet onCustomTransitionAnimation(boolean isOpen, Runnable callback) {
        int parentHeight = parentLayout.getMeasuredHeight();
        int actionBarHeight = actionBar.getMeasuredHeight();
        if (set != null && set.isStarted()) {
            set.cancel();
        }
        set = new AnimatorSet();
        set.setInterpolator(accelerateDecelerateInterpolator);
        set.setDuration(200);
        if (isOpen) {
            set.playTogether(ObjectAnimator.ofFloat(actionBar, View.TRANSLATION_Y, parentHeight, 0),
                    ObjectAnimator.ofFloat(actionBar, View.ALPHA, 0.0f, 1.0f),
                    ObjectAnimator.ofFloat(fragmentView, View.TRANSLATION_Y, parentHeight + actionBarHeight, 0),
                    ObjectAnimator.ofFloat(fragmentView, View.ALPHA, 0.0f, 1.0f));
        } else {
            set.playTogether(ObjectAnimator.ofFloat(actionBar, View.TRANSLATION_Y, 0, parentHeight),
                    ObjectAnimator.ofFloat(actionBar, View.ALPHA, 1.0f, 0.0f),
                    ObjectAnimator.ofFloat(fragmentView, View.TRANSLATION_Y, 0, parentHeight + actionBarHeight),
                    ObjectAnimator.ofFloat(fragmentView, View.ALPHA, 1.0f, 0.0f));
        }
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (callback != null) {
                    callback.run();
                }
            }
        });
        set.start();

        return set;
    }


    @Override
    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        super.onTransitionAnimationEnd(isOpen, backward);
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
            if ((mask & MessagesController.UPDATE_MASK_STATUS) != 0 && listViewAdapter != null) {
                listViewAdapter.sortOnlineContacts();
            }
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
