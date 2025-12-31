package im.rightkinghts.ui.hui.packet;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.adapters.SearchAdapterHelper;
import im.rightkinghts.ui.cells.GraySectionCell;
import im.rightkinghts.ui.cells.LetterSectionCell;
import im.rightkinghts.ui.cells.ManageChatUserCell;
import im.rightkinghts.ui.cells.UserCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.decoration.StickyDecoration;
import im.rightkinghts.ui.hui.CharacterParser;
import im.rightkinghts.ui.hviews.MryEmptyTextProgressView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;

/**
 * Copyright (C), 2019,
 * <p>
 * version: 1.0
 * create-date:  2019 11/26
 * last-modify-date:  2019 11/26
 * description: 专属红包联系人选择界面
 */
public class SelecteContactsActivity extends BaseFragment {

    private StickyDecoration decoration;
    private SideBar sideBar;
    private FrameLayout searchLayout;
    private LinearLayoutManager layoutManager;
    private boolean isCharClicked;

    // 回调接口
    public interface ContactsActivityDelegate {
        void didSelectContact(TLRPC.User user);
    }

    public void setDelegate(ContactsActivityDelegate delegate) {
        this.delegate = delegate;
    }

    private Context mContext;
    private EditText searchView;
    private MryEmptyTextProgressView emptyView;
    private RecyclerListView listView;
    private SearchAdapter searchListViewAdapter;

    private int chatId;
    private boolean searchWas;
    private boolean searching;

    private ListAdapter listViewAdapter;
    private ContactsActivityDelegate delegate;
    private ArrayList<TLRPC.ChatParticipant> participants = new ArrayList<>();
    private final HashMap<String, ArrayList<TLRPC.User>> sectionsDict = new HashMap<>();
    private final ArrayList<String> sortedSectionsArray = new ArrayList<>();

    public void setChatInfo(TLRPC.ChatFull chatFull) {
        if (chatFull != null) {
            chatId = chatFull.id;
            //this.participants = chatFull.participants.participants;
        }
    }

    public void setParticipants(ArrayList<TLRPC.ChatParticipant> participants) {
        this.participants = participants;
    }

    private boolean loadingUsers = false;
    private boolean usersEndReached = false;

    private void getChannelParticipants() {
        if (loadingUsers) {
            return;
        }
        loadingUsers = true;

        final TLRPC.TL_channels_getParticipants req = new TLRPC.TL_channels_getParticipants();
        req.channel = MessagesController.getInstance(currentAccount).getInputChannel(chatId);
        req.filter = new TLRPC.TL_channelParticipantsRecent();
        req.offset = participants.size();
        req.limit = 200;
        int reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                if (!(response instanceof TLRPC.TL_channels_channelParticipants)) {
                    return;
                }
                TLRPC.TL_channels_channelParticipants res = (TLRPC.TL_channels_channelParticipants) response;
                MessagesController.getInstance(currentAccount).putUsers(res.users, false);
                if (res.users.size() < 200) {
                    usersEndReached = true;
                }
                if (req.offset == 0) {
                    MessagesStorage.getInstance(currentAccount).putUsersAndChats(res.users, null, true, true);
                    MessagesStorage.getInstance(currentAccount).updateChannelUsers(chatId, res.participants);
                }

                ArrayList<TLRPC.ChatParticipant> temp = new ArrayList<>();
                for (int a = 0; a < res.participants.size(); a++) {
                    TLRPC.TL_chatChannelParticipant participant = new TLRPC.TL_chatChannelParticipant();
                    participant.channelParticipant = res.participants.get(a);
                    participant.inviter_id = participant.channelParticipant.inviter_id;
                    participant.user_id = participant.channelParticipant.user_id;
                    participant.date = participant.channelParticipant.date;
                    temp.add(participant);
                }

                grouping(temp);
                participants.addAll(temp);
            }
            loadingUsers = false;
            if (listViewAdapter != null) {
                listViewAdapter.notifyDataSetChanged();
            }
        }, req.offset == 0 ? 300 : 0));
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId, classGuid);
    }

    /**
     * 群成员分组显示
     * 首字母A-Z排序
     *
     * @param participants 群成员
     */
    private void grouping(ArrayList<TLRPC.ChatParticipant> participants) {

        for (TLRPC.ChatParticipant participant : participants) {
            TLRPC.User user = getMessagesController().getUser(participant.user_id);
            if (user == null) {
                continue;
            }
            if (user.id == getUserConfig().clientUserId) {
                continue;
            }
            String key = UserObject.getName(user);

            // modified by J 2019/10/20 17:12
            // desc: 将汉字转为拼音
            key = CharacterParser.getInstance().getSelling(key);        //yjp 将汉字转换正拼音
            if (key.length() > 1) {
                key = key.substring(0, 1);
            }
            if (key.length() == 0) {
                key = "#";
            } else if ((key.charAt(0) > 'a' && key.charAt(0) < 'z') || (key.charAt(0) > 'A' && key.charAt(0) < 'Z')) {
                key = key.toUpperCase();
            } else {
                key = "#";
            }
            ArrayList<TLRPC.User> arr = sectionsDict.get(key);
            if (arr == null) {
                arr = new ArrayList<>();
                sectionsDict.put(key, arr);
                sortedSectionsArray.add(key);
            }
            arr.add(user);
        }

        Collections.sort(sortedSectionsArray, (o1, o2) -> {
            if ("#".equals(o1)) {
                return 1;
            }
            if ("#".equals(o2)) {
                return -1;
            }
            if (o1.charAt(0) < o2.charAt(0)) {
                return -1;
            } else if (o1.charAt(0) > o2.charAt(0)) {
                return 1;
            }
            return 0;
        });

    }

    public SelecteContactsActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        getChannelParticipants();
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        delegate = null;
    }

    @Override
    public View createView(Context context) {
        super.createView(context);
        mContext = context;
        searching = false;
        searchWas = false;
        fragmentView = new FrameLayout(context);
        FrameLayout frameLayout = (FrameLayout) fragmentView;

        initActionBar();
        initSearchLayot(frameLayout);
        initList(frameLayout, context);
        initSideBar(frameLayout, context);
        return fragmentView;
    }

    /**
     * 初始化标题栏
     */
    private void initActionBar() {
        actionBar.setAllowOverlayTitle(false);
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString(R.string.redpacket_choose_person));
        actionBar.setBackTitle(LocaleController.getString("Cancel", R.string.Cancel));
        actionBar.getBackTitleTextView().setOnClickListener(v -> finishFragment());
    }

    /**
     * 初始化搜索框
     *
     * @param frameLayout
     */
    private void initSearchLayot(FrameLayout frameLayout) {
        FrameLayout searchLayout = new FrameLayout(mContext);
        searchLayout.setPadding(AndroidUtilities.dp(16), 0, AndroidUtilities.dp(16), 0);
        frameLayout.addView(searchLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 48));

        ImageView iconSearch = new ImageView(mContext);
        iconSearch.setImageResource(R.mipmap.ic_index_search);
        searchLayout.addView(iconSearch, LayoutHelper.createFrame(15, 15, Gravity.START));

        searchView = new EditText(mContext);
        searchView.setHint(LocaleController.getString(R.string.new_call_search_hint));
        searchView.setBackground(null);
        searchView.setPadding(0, 0, AndroidUtilities.dp(28), 0);
        searchLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 21, 0, 0, 0));

        ImageView deleteIamge = new ImageView(mContext);
        deleteIamge.setVisibility(View.GONE);
        deleteIamge.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        searchLayout.addView(deleteIamge, LayoutHelper.createFrame(24, LayoutHelper.MATCH_PARENT, Gravity.RIGHT));
        deleteIamge.setImageResource(R.mipmap.ic_clear_round);

        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                searching = true;
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                deleteIamge.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                if (searchListViewAdapter == null) {
                    return;
                }
                if (s.length() == 0) {
                    searchListViewAdapter.searchDialogs(null);
                    searching = false;
                    searchWas = false;
                    listView.addItemDecoration(decoration);
                    listView.setAdapter(listViewAdapter);
                    listViewAdapter.notifyDataSetChanged();
                    listView.setVerticalScrollBarEnabled(false);
                    listView.setEmptyView(null);
                    emptyView.setTopImage(R.mipmap.img_empty_default);
                    emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
                } else {
                    searchWas = true;
                    if (listView != null) {
                        listView.removeItemDecoration(decoration);
                        listView.setAdapter(searchListViewAdapter);
                        searchListViewAdapter.notifyDataSetChanged();
                        listView.setVerticalScrollBarEnabled(false);
                    }
                    if (emptyView != null) {
                        listView.setEmptyView(emptyView);
                        emptyView.setTopImage(R.mipmap.img_empty_default);
                        emptyView.setText(LocaleController.getString("NoResult", R.string.NoResult));
                    }
                    searchListViewAdapter.searchDialogs(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        deleteIamge.setOnClickListener(v -> searchView.setText(""));

    }

    /**
     * 初始化成员列表显示
     *
     * @param frameLayout
     * @param context
     */
    private void initList(FrameLayout frameLayout, Context context) {
        grouping(participants);
        emptyView = new MryEmptyTextProgressView(context);
        emptyView.setShowAtCenter(true);
        emptyView.setTopImage(R.mipmap.img_empty_default);
        emptyView.setText(LocaleController.getString("NoContacts", R.string.NoContacts));
        emptyView.showTextView();
        frameLayout.addView(emptyView, LayoutHelper.createFrameSearchWithoutActionBar(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        searchListViewAdapter = new SearchAdapter(context);
        listViewAdapter = new ListAdapter(context, sectionsDict, sortedSectionsArray) {
            @Override
            public void notifyDataSetChanged() {
                super.notifyDataSetChanged();
                if (listView != null && listView.getAdapter() == this) {
                    int count = super.getItemCount();
                    emptyView.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
                }
            }
        };
        listView = new RecyclerListView(context) {
            @Override
            public void setPadding(int left, int top, int right, int bottom) {
                super.setPadding(left, top, right, bottom);
                if (emptyView != null) {
                    emptyView.setPadding(left, top, right, bottom);
                }
            }
        };

        listView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                isCharClicked = false;
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (!searching && !searchWas && !usersEndReached && layoutManager.findLastVisibleItemPosition() > participants.size() - 8) {
                    getChannelParticipants();
                }
                if (!isCharClicked) {
                    LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                    int firstPosition = layoutManager.findFirstVisibleItemPosition();
                    String s = listViewAdapter.getLetter(firstPosition);
                    sideBar.setChooseChar(s);
                }
            }
        });

        listView.setVerticalScrollBarEnabled(false);    // 隐藏滚动条
        layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false);
        listView.setLayoutManager(layoutManager);

        StickyDecoration.Builder decorationBuilder = StickyDecoration.Builder.init(position -> {
            if (listViewAdapter.getItemCount() > position && position > -1) {   //组名回调
                return listViewAdapter.getLetter(position);     //获取组名，用于判断是否是同一组
            }
            return null;
        }).setGroupBackground(Theme.getColor(Theme.key_windowBackgroundGray)).setGroupTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText)).setGroupTextTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf")).setGroupHeight(AndroidUtilities.dp(24)).setDivideColor(Color.parseColor("#EE96BC")).setGroupTextSize(AndroidUtilities.dp(14)).setTextSideMargin(AndroidUtilities.dp(15));
        decoration = decorationBuilder.build();

        listView.addItemDecoration(decoration);
        listView.setAdapter(listViewAdapter);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 0, AndroidUtilities.dp(48), 0, 0));
        listView.setOnItemClickListener((view, position) -> {
            if (searching && searchWas) {
                Object object = searchListViewAdapter.getItem(position);
                if (object instanceof TLRPC.User) {
                    TLRPC.User user = (TLRPC.User) object;
                    if (delegate != null) {
                        delegate.didSelectContact(user);
                    }
                    finishFragment();
                } else if (object instanceof TLRPC.TL_chatChannelParticipant) {
                    TLRPC.TL_chatChannelParticipant participant = (TLRPC.TL_chatChannelParticipant) object;
                    TLRPC.User user = getMessagesController().getUser(participant.user_id);
                    if (user != null && delegate != null) {
                        delegate.didSelectContact(user);
                    }
                    finishFragment();
                } else if (object instanceof TLRPC.TL_channelParticipant) {
                    TLRPC.TL_channelParticipant participant = (TLRPC.TL_channelParticipant) object;
                    TLRPC.User user = getMessagesController().getUser(participant.user_id);
                    if (user != null && delegate != null) {
                        delegate.didSelectContact(user);
                    }
                    finishFragment();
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
                    if (delegate != null) {
                        delegate.didSelectContact(user);
                    }
                    finishFragment();
                }
            }
        });
    }

    /**
     * 初始化索引
     *
     * @param frameLayout
     * @param context
     */
    private void initSideBar(FrameLayout frameLayout, Context context) {
        TextView textView = new TextView(context);
        textView.setTextSize(50);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        frameLayout.addView(textView, LayoutHelper.createFrame(100, 100, Gravity.CENTER));

        sideBar = new SideBar(context);
        sideBar.setTextView(textView);
        frameLayout.addView(sideBar, LayoutHelper.createFrame(35, 420, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 0, 56, 0, 56));

        sideBar.setOnTouchingLetterChangedListener(s -> {
            int section = listViewAdapter.getSectionForChar(s.charAt(0));
            int position = listViewAdapter.getPositionForSection(section);
            if (position != -1) {
                if (listView.getLayoutManager() != null) {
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
        /*if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
        }*/
    }

    @Override
    public boolean onBackPressed() {
        if (searchView != null && !TextUtils.isEmpty(searchView.getText().toString().trim())) {
            searchView.setText("");
            return false;
        }
        return super.onBackPressed();
    }

    /**
     * 、
     * 搜索
     */
    private class SearchAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;
        private ArrayList<TLObject> searchResult = new ArrayList<>();
        private ArrayList<CharSequence> searchResultNames = new ArrayList<>();
        private SearchAdapterHelper searchAdapterHelper;
        private Runnable searchRunnable;

        private int groupStartRow;
        private int contactsStartRow;
        private int globalStartRow;
        private int totalCount;

        public SearchAdapter(Context context) {
            mContext = context;
            searchAdapterHelper = new SearchAdapterHelper(true);
            searchAdapterHelper.setDelegate(new SearchAdapterHelper.SearchAdapterHelperDelegate() {
                @Override
                public void onDataSetChanged() {
                    notifyDataSetChanged();
                }

                @Override
                public void onSetHashtags(ArrayList<SearchAdapterHelper.HashtagObject> arrayList, HashMap<String, SearchAdapterHelper.HashtagObject> hashMap) {
                }
            });
        }

        // 搜索操作
        public void searchDialogs(final String query) {
            if (searchRunnable != null) {
                Utilities.searchQueue.cancelRunnable(searchRunnable);
                searchRunnable = null;
            }
            if (TextUtils.isEmpty(query)) {
                searchResult.clear();
                searchResultNames.clear();
                searchAdapterHelper.mergeResults(null);
                searchAdapterHelper.queryServerSearch(null, false, false, true, false, chatId, false, 2);
                notifyDataSetChanged();
            } else {
                Utilities.searchQueue.postRunnable(searchRunnable = () -> processSearch(query), 300);
            }
        }

        // 执行搜索逻辑
        private void processSearch(final String query) {
            AndroidUtilities.runOnUIThread(() -> {
                searchRunnable = null;
                final ArrayList<TLRPC.ChatParticipant> participantsCopy = new ArrayList<>(participants);
                final ArrayList<TLRPC.Contact> contactsCopy = null;
                searchAdapterHelper.queryServerSearch(query, false, false, true, false, chatId, false, 2);
                if (participantsCopy != null || contactsCopy != null) {
                    Utilities.searchQueue.postRunnable(() -> {
                        String search1 = query.trim().toLowerCase();
                        if (search1.length() == 0) {
                            updateSearchResults(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
                            return;
                        }
                        String search2 = LocaleController.getInstance().getTranslitString(search1);
                        if (search1.equals(search2) || search2.length() == 0) {
                            search2 = null;
                        }
                        String[] search = new String[1 + (search2 != null ? 1 : 0)];
                        search[0] = search1;
                        if (search2 != null) {
                            search[1] = search2;
                        }
                        ArrayList<TLObject> resultArray = new ArrayList<>();
                        ArrayList<CharSequence> resultArrayNames = new ArrayList<>();
                        ArrayList<TLObject> resultArray2 = new ArrayList<>();

                        if (participantsCopy != null) {
                            for (int a = 0; a < participantsCopy.size(); a++) {
                                TLRPC.ChatParticipant participant = participantsCopy.get(a);
                                TLRPC.User user = getMessagesController().getUser(participant.user_id);
                                if (user.id == getUserConfig().getClientUserId()) {
                                    continue;
                                }

                                String name = ContactsController.formatName(user.first_name, user.last_name).toLowerCase();
                                String tName = LocaleController.getInstance().getTranslitString(name);
                                if (name.equals(tName)) {
                                    tName = null;
                                }

                                int found = 0;
                                for (String q : search) {
                                    if (name.contains(q) || tName != null && tName.contains(q)) {
                                        found = 1;
                                    } else if (user.username != null && user.username.contains(q)) {
                                        found = 2;
                                    }
                                    if (found != 0) {
                                        if (found == 1) {
                                            resultArrayNames.add(AndroidUtilities.generateSearchName(user.first_name, user.last_name, q));
                                        } else {
                                            resultArrayNames.add(AndroidUtilities.generateSearchName("@" + user.username, null, "@" + q));
                                        }
//                                        resultArray2.add(participant);
                                        resultArray2.add(user);
                                        break;
                                    }
                                }
                            }
                        }

                        if (contactsCopy != null) {
                            for (int a = 0; a < contactsCopy.size(); a++) {
                                TLRPC.Contact contact = contactsCopy.get(a);
                                TLRPC.User user = getMessagesController().getUser(contact.user_id);
                                if (user.id == getUserConfig().getClientUserId()) {
                                    continue;
                                }

                                String name = ContactsController.formatName(user.first_name, user.last_name).toLowerCase();
                                String tName = LocaleController.getInstance().getTranslitString(name);
                                if (name.equals(tName)) {
                                    tName = null;
                                }

                                int found = 0;
                                for (String q : search) {
                                    if (name.contains(q) || tName != null && tName.contains(q)) {
                                        found = 1;
                                    } else if (user.username != null && user.username.contains(q)) {
                                        found = 2;
                                    }

                                    if (found != 0) {
                                        if (found == 1) {
                                            resultArrayNames.add(AndroidUtilities.generateSearchName(user.first_name, user.last_name, q));
                                        } else {
                                            resultArrayNames.add(AndroidUtilities.generateSearchName("@" + user.username, null, "@" + q));
                                        }
                                        resultArray.add(user);
                                        break;
                                    }
                                }
                            }
                        }
                        updateSearchResults(resultArray, resultArrayNames, resultArray2);
                    });
                }
            });
        }

        // 处理搜索结果
        private void updateSearchResults(final ArrayList<TLObject> users, final ArrayList<CharSequence> names, final ArrayList<TLObject> participants) {
            AndroidUtilities.runOnUIThread(() -> {
                searchResult = users;
                searchResultNames = names;
                searchAdapterHelper.mergeResults(searchResult);
                ArrayList<TLObject> search = searchAdapterHelper.getGroupSearch();
                search.clear();
                search.addAll(participants);
                notifyDataSetChanged();
            });
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() != 1;
        }

        @Override
        public int getItemCount() {
            int contactsCount = searchResult.size();
            int globalCount = searchAdapterHelper.getGlobalSearch().size();
            int groupsCount = searchAdapterHelper.getGroupSearch().size();
            int count = 0;
            if (contactsCount != 0) {
                count += contactsCount + 1;
            }
            if (globalCount != 0) {
                count += globalCount + 1;
            }
            if (groupsCount != 0) {
                count += groupsCount + 1;
            }
            return count;
        }

        @Override
        public void notifyDataSetChanged() {
            totalCount = 0;
            int count = searchAdapterHelper.getGroupSearch().size();
            if (count != 0) {
                groupStartRow = 0;
                totalCount += count + 1;
            } else {
                groupStartRow = -1;
            }
            count = searchResult.size();
            if (count != 0) {
                contactsStartRow = totalCount;
                totalCount += count + 1;
            } else {
                contactsStartRow = -1;
            }
            count = searchAdapterHelper.getGlobalSearch().size();
            if (count != 0) {
                globalStartRow = totalCount;
                totalCount += count + 1;
            } else {
                globalStartRow = -1;
            }
            super.notifyDataSetChanged();
        }

        public TLObject getItem(int i) {
            int count = searchAdapterHelper.getGroupSearch().size();
            if (count != 0) {
                if (count + 1 > i) {
                    if (i == 0) {
                        return null;
                    } else {
                        return searchAdapterHelper.getGroupSearch().get(i - 1);
                    }
                } else {
                    i -= count + 1;
                }
            }
            count = searchResult.size();
            if (count != 0) {
                if (count + 1 > i) {
                    if (i == 0) {
                        return null;
                    } else {
                        return searchResult.get(i - 1);
                    }
                } else {
                    i -= count + 1;
                }
            }
            count = searchAdapterHelper.getGlobalSearch().size();
            if (count != 0) {
                if (count + 1 > i) {
                    if (i == 0) {
                        return null;
                    } else {
                        return searchAdapterHelper.getGlobalSearch().get(i - 1);
                    }
                }
            }
            return null;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0:
                    view = new ManageChatUserCell(mContext, 2, 2, true);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    ((ManageChatUserCell) view).setDelegate((cell, click) -> {
                        TLObject object = getItem((Integer) cell.getTag());
                        if (object instanceof TLRPC.ChannelParticipant) {
                            TLRPC.ChannelParticipant participant = (TLRPC.ChannelParticipant) getItem((Integer) cell.getTag());
                            return false;
                        } else {
                            return false;
                        }
                    });
                    break;
                case 1:
                default:
                    view = new GraySectionCell(mContext);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case 0: {
                    TLObject object = getItem(position);
                    TLRPC.User user;
                    if (object instanceof TLRPC.User) {
                        user = (TLRPC.User) object;
                    } else if (object instanceof TLRPC.ChannelParticipant) {
                        user = getMessagesController().getUser(((TLRPC.ChannelParticipant) object).user_id);
                    } else if (object instanceof TLRPC.ChatParticipant) {
                        user = getMessagesController().getUser(((TLRPC.ChatParticipant) object).user_id);
                    } else {
                        return;
                    }

                    String un = user.username;
                    CharSequence username = null;
                    CharSequence name = null;

                    int count = searchAdapterHelper.getGroupSearch().size();
                    boolean ok = false;
                    String nameSearch = null;
                    if (count != 0) {
                        if (count + 1 > position) {
                            nameSearch = searchAdapterHelper.getLastFoundChannel();
                            ok = true;
                        } else {
                            position -= count + 1;
                        }
                    }
                    if (!ok) {
                        count = searchResult.size();
                        if (count != 0) {
                            if (count + 1 > position) {
                                ok = true;
                                name = searchResultNames.get(position - 1);
                                if (name != null && !TextUtils.isEmpty(un)) {
                                    if (name.toString().startsWith("@" + un)) {
                                        username = name;
                                        name = null;
                                    }
                                }
                            } else {
                                position -= count + 1;
                            }
                        }
                    }
                    if (!ok && un != null) {
                        count = searchAdapterHelper.getGlobalSearch().size();
                        if (count != 0) {
                            if (count + 1 > position) {
                                String foundUserName = searchAdapterHelper.getLastFoundUsername();
                                if (foundUserName.startsWith("@")) {
                                    foundUserName = foundUserName.substring(1);
                                }
                                try {
                                    int index;
                                    SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
                                    spannableStringBuilder.append("@");
                                    spannableStringBuilder.append(un);
                                    if ((index = AndroidUtilities.indexOfIgnoreCase(un, foundUserName)) != -1) {
                                        int len = foundUserName.length();
                                        if (index == 0) {
                                            len++;
                                        } else {
                                            index++;
                                        }
                                        spannableStringBuilder.setSpan(new ForegroundColorSpan(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4)), index, index + len, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    }
                                    username = spannableStringBuilder;
                                } catch (Exception e) {
                                    username = un;
                                    FileLog.e(e);
                                }
                            }
                        }
                    }

                    if (nameSearch != null) {
                        String u = UserObject.getName(user);
                        name = new SpannableStringBuilder(u);
                        int idx = AndroidUtilities.indexOfIgnoreCase(u, nameSearch);
                        if (idx != -1) {
                            ((SpannableStringBuilder) name).setSpan(new ForegroundColorSpan(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4)), idx, idx + nameSearch.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }
                    }

                    ManageChatUserCell userCell = (ManageChatUserCell) holder.itemView;
                    userCell.setTag(position);
                    userCell.setData(user, name, username, false);

                    break;
                }
                case 1: {
                    GraySectionCell sectionCell = (GraySectionCell) holder.itemView;
                    if (position == groupStartRow) {
                        sectionCell.setText(LocaleController.getString("ChannelMembers", R.string.ChannelMembers));
                    } else if (position == globalStartRow) {
                        sectionCell.setText(LocaleController.getString("GlobalSearch", R.string.GlobalSearch));
                    } else if (position == contactsStartRow) {
                        sectionCell.setText(LocaleController.getString("Contacts", R.string.Contacts));
                    }
                    break;
                }
            }
        }

        @Override
        public void onViewRecycled(RecyclerView.ViewHolder holder) {
            if (holder.itemView instanceof ManageChatUserCell) {
                ((ManageChatUserCell) holder.itemView).recycle();
            }
        }

        @Override
        public int getItemViewType(int i) {
            if (i == globalStartRow || i == groupStartRow || i == contactsStartRow) {
                return 1;
            }
            return 0;
        }
    }

    /**
     *
     */
    private static class ListAdapter extends RecyclerListView.SectionsAdapter {

        private Context mContext;

        HashMap<String, ArrayList<TLRPC.User>> usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray;

        ListAdapter(Context mContext, HashMap<String, ArrayList<TLRPC.User>> usersSectionsDict, ArrayList<String> sortedUsersSectionsArray) {
            this.mContext = mContext;
            this.usersSectionsDict = usersSectionsDict;
            this.sortedUsersSectionsArray = sortedUsersSectionsArray;
        }

        @Override
        public Object getItem(int section, int position) {
            if (section < 0) {
                return null;
            } else {
                if (section < sortedUsersSectionsArray.size()) {
                    ArrayList<TLRPC.User> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
                    if (position < arr.size()) {
                        return arr.get(position);
                    }
                    return null;
                }
            }
            return null;
        }

        @Override
        public String getLetter(int position) {
            int section = getSectionForPosition(position);
            if (section == -1) {
                section = sortedUsersSectionsArray.size() - 1;
            }
            if (section >= 0 && section <= sortedUsersSectionsArray.size()) {
                return sortedUsersSectionsArray.get(section);
            }
            return null;
        }

        @Override
        public int getPositionForScrollProgress(float progress) {
            return (int) (getItemCount() * progress);
        }

        @Override
        public int getSectionCount() {
            return sortedUsersSectionsArray == null ? 0 : sortedUsersSectionsArray.size();
        }

        @Override
        public int getCountForSection(int section) {
            if (section < sortedUsersSectionsArray.size()) {
                ArrayList<TLRPC.User> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
                if (arr != null) {
                    int count = arr.size();
                    if (section != (sortedUsersSectionsArray.size() - 1)) {
                        count++;
                    }
                    return count;
                }
            }
            return 0;
        }

        @Override
        public boolean isEnabled(int section, int row) {
            if (section < sortedUsersSectionsArray.size()) {
                ArrayList<TLRPC.User> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
                return row < arr.size();
            }
            return true;
        }

        @Override
        public int getItemViewType(int section, int position) {
            if (section < sortedUsersSectionsArray.size()) {
                ArrayList<TLRPC.User> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
                return position < arr.size() ? 0 : 3;
            }
            return 1;
        }

        @Override
        public View getSectionHeaderView(int section, View view) {
            if (view == null) {
                view = new LetterSectionCell(mContext);
            }
            LetterSectionCell cell = (LetterSectionCell) view;
            if (section < sortedUsersSectionsArray.size()) {
                cell.setLetter(sortedUsersSectionsArray.get(section));
            } else {
                cell.setLetter("");
            }
            return view;
        }

        @NotNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0:
                    view = new UserCell(mContext, 58, 1, false);
                    break;
                case 3:
                default:
                    view = new View(mContext);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        public int getSectionForChar(char section) {
            for (int i = 0; i < getSectionCount() - 1; i++) {
                String sortStr = sortedUsersSectionsArray.get(i);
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
        public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
            switch (holder.getItemViewType()) {
                case 0:
                    UserCell userCell = (UserCell) holder.itemView;
                    userCell.setAvatarPadding(6);
                    ArrayList<TLRPC.User> arr;
                    arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
                    TLRPC.User user = arr.get(position);
                    userCell.setData(user, null, null, 0);
                    break;
                default:
                    break;
            }
        }
    }
}
