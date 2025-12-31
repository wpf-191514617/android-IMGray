package im.rightkinghts.ui.hui.contacts;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import androidx.recyclerview.widget.DefaultItemAnimator;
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
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hui.adapter.grouping.Artist;
import im.rightkinghts.ui.hui.adapter.grouping.Genre;
import im.rightkinghts.ui.hui.adapter.grouping.GenreAdapter;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019
 *
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2019/12/10 16:45
 * @last-modified-date: 2021/07/24 18:09
 * @description: 我的分组页面
 */
public class MyGroupingActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    private RecyclerView rcvList;

    private MryTextView tvMgrView;
    private static final int item_mgr = 1;
    private GenreAdapter adapter;
    private ArrayList<Genre> genres = new ArrayList<>();
    private int contactsHash;
    private MryEmptyView emptyView;
    private GroupingMgrActivity groupingMgrActivity;

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.groupingChanged);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.groupingChanged);
        super.onFragmentDestroy();
    }

    @Override
    public View createView(Context context) {
        fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initActionbar();
        initEmptyView();
        initView();
        initData();
        return fragmentView;
    }

    /**
     * 初始化标题栏
     *
     * @create-date: 2019/11/18 10:23
     */
    private void initActionbar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("MyGrouping", R.string.MyGrouping));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == item_mgr) {
                    groupingMgrActivity = new GroupingMgrActivity();
                    groupingMgrActivity.setGenres(genres);
                    presentFragment(groupingMgrActivity);
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        tvMgrView = new MryTextView(getParentActivity());
        tvMgrView.setText(LocaleController.getString("fc_my_manage", R.string.fc_my_manage));
        tvMgrView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        tvMgrView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvMgrView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle));
        tvMgrView.setGravity(Gravity.CENTER_VERTICAL);
        menu.addItemView(item_mgr, tvMgrView);
    }

    private void initEmptyView() {
        emptyView = new MryEmptyView(getParentActivity());
        emptyView.attach(this);
        emptyView.setEmptyText(LocaleController.getString(R.string.NoGrouping));
        emptyView.setEmptyResId(R.mipmap.img_empty_default);
        emptyView.setErrorResId(R.mipmap.img_empty_default);
        emptyView.setOnEmptyClickListener(isEmptyButton -> {
            getContacts();
            return false;
        });
    }

    private void initView() {
        rcvList = new RecyclerView(getParentActivity());
        RecyclerView.ItemAnimator animator = rcvList.getItemAnimator();
        if (animator instanceof DefaultItemAnimator) {
            ((DefaultItemAnimator) animator).setSupportsChangeAnimations(false);
        }
        rcvList.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        rcvList.setOverScrollMode(View.OVER_SCROLL_NEVER);
        rcvList.setAdapter(adapter = new GenreAdapter(genres, this));
        rcvList.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        ((FrameLayout) fragmentView).addView(rcvList, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT, 10, 10, 10, 10));
    }

    private void initData() {
        getContacts();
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
                    if (contacts.group_infos.isEmpty()) {
                        emptyView.showEmpty();
                    } else {
                        makeGenres(contacts);
                        emptyView.showContent();
                    }
                }
            } else {
                emptyView.showError(error.text);
            }
        })), classGuid);
    }

    private void makeGenres(TLRPCContacts.TL_contactsV1 contacts) {
        if (adapter != null) {
            adapter.storeExpandState();
        }
        genres.clear();
        List<TLRPCContacts.TL_contactsGroupInfo> groupInfoList = contacts.group_infos;
        List<TLRPC.Contact> contactsList = contacts.contacts;
        for (TLRPCContacts.TL_contactsGroupInfo groupInfo : groupInfoList) {
            List<Artist> artists = new ArrayList<>();
            for (TLRPC.Contact contact : contactsList) {
                if (contact instanceof TLRPCContacts.TL_contactV1) {
                    TLRPCContacts.TL_contactV1 contactV1 = (TLRPCContacts.TL_contactV1) contact;
                    if (groupInfo.group_id == contactV1.group_id && getMessagesController().getUser(contactV1.user_id) != null) {
                        artists.add(new Artist(contactV1.user_id));
                    }
                }
            }
            Collections.sort(artists, (o1, o2) -> {
                TLRPC.User user1 = getMessagesController().getUser(o1.getUserId());
                TLRPC.User user2 = getMessagesController().getUser(o2.getUserId());
                return Integer.compare(user2.status.expires, user1.status.expires);
            });
            genres.add(new Genre(groupInfo, artists));
        }
        Collections.sort(genres, (o1, o2) -> Integer.compare(o1.getOrderId(), o2.getOrderId()));
        if (adapter != null) {
            adapter.restoreExpandState();
            adapter.notifyDataSetChanged();
        }
        if (groupingMgrActivity != null) {
            groupingMgrActivity.setGenres(genres);
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.groupingChanged) {
            getContacts();
        }
    }
}
