package im.rightkinghts.ui.hui.discovery;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.LocationController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.HeaderCell;
import im.rightkinghts.ui.cells.ManageChatUserCell;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.ShareLocationDrawable;
import im.rightkinghts.ui.components.UndoView;
import im.rightkinghts.ui.dialogs.DialogNearPersonFilter;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;
import im.rightkinghts.ui.utils.NetworkUtils;
import im.rightkinghts.ui.utils.SimulatorUtil;

public class NearPersonAndGroupActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate, LocationController.LocationFetchCallback {
    private TextView m_tvCurrent, m_tvNearPerson, m_tvNearGroup;

    private ListAdapter listViewAdapter;
    private ListAdapterGroup listAdapterGroup = null;
    private RecyclerListView listView;
    private ActionIntroActivity groupCreateActivity;

    private boolean checkingCanCreate;
    private boolean canCreateGroup;
    private AlertDialog loadingDialog;

    private Runnable checkExpiredRunnable;
    private int reqId;

    private long lastLoadedLocationTime;

    private boolean showingLoadingProgress;
    private boolean firstLoaded;
    private Runnable showProgressRunnable;
    private AnimatorSet showProgressAnimation;
    private ArrayList<View> animatingViews = new ArrayList<>();

    private final static int SHORT_POLL_TIMEOUT = 25 * 1000;

    private Runnable shortPollRunnable = new Runnable() {
        @Override
        public void run() {
            if (shortPollRunnable != null) {
                sendRequest(true);
                AndroidUtilities.cancelRunOnUIThread(shortPollRunnable);
                AndroidUtilities.runOnUIThread(shortPollRunnable, SHORT_POLL_TIMEOUT);
            }
        }
    };

    private ArrayList<TLRPC.TL_peerLocated> users;
    private ArrayList<TLRPC.TL_peerLocated> chats;

    private int currentChatId;

    private int helpRow;
    private int usersHeaderRow;
    private int usersStartRow;
    private int usersEndRow;
    private int usersEmptyRow;
    private int usersSectionRow;
    private int chatsHeaderRow;
    private int chatsStartRow;
    private int chatsEndRow;
    private int chatsCreateRow;
    private int chatsSectionRow;
    private int rowCount, groupRowCount = 1;

    private void initView(Context context) {
        FrameLayout flContainer = fragmentView.findViewById(R.id.fl_container);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) fragmentView.findViewById(R.id.rl_title_bar).getLayoutParams();
        layoutParams.topMargin = AndroidUtilities.statusBarHeight;
        fragmentView.findViewById(R.id.rl_title_bar).setLayoutParams(layoutParams);
        m_tvNearPerson = fragmentView.findViewById(R.id.tv_near_person);
        m_tvNearGroup = fragmentView.findViewById(R.id.tv_near_group);
        m_tvCurrent = m_tvNearPerson;
        m_tvNearPerson.setText(LocaleController.getString("PeopleNearbyHeader", R.string.PeopleNearbyHeader));
        m_tvNearGroup.setText(LocaleController.getString("ChatsNearbyHeader", R.string.ChatsNearbyHeader));
        ((ImageView) fragmentView.findViewById(R.id.iv_back)).setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.MULTIPLY));
        fragmentView.findViewById(R.id.iv_back).setBackgroundDrawable(Theme.createSelectorDrawable(Theme.getColor(Theme.key_actionBarDefaultSelector)));
        listView = new RecyclerListView(context);
        listView.setVerticalScrollBarEnabled(false);

        listView.setAdapter(listViewAdapter = new ListAdapter(context));
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false) {
            @Override
            public boolean supportsPredictiveItemAnimations() {
                return false;
            }
        });
        listView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        flContainer.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));
        initListener(context);


    }

    private void initListener(Context context) {
        m_tvNearPerson.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (m_tvCurrent.getId() != view.getId()) {
                    m_tvNearPerson.setTextColor(Color.WHITE);
                    m_tvNearPerson.setBackground(context.getResources().getDrawable(R.drawable.near_person_tab1_bg));
                    m_tvCurrent.setTextColor(context.getResources().getColor(R.color.new_call_tab_text_color_unseled));
                    m_tvCurrent.setBackground(context.getResources().getDrawable(R.drawable.near_person_tab2_bg));
                    m_tvCurrent = m_tvNearPerson;
                    listView.setAdapter(listViewAdapter);
                }
            }
        });
        m_tvNearGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (m_tvCurrent.getId() != view.getId()) {
                    m_tvNearGroup.setTextColor(Color.WHITE);
                    m_tvNearGroup.setBackground(context.getResources().getDrawable(R.drawable.near_person_tab2_unseled_bg));
                    m_tvCurrent.setTextColor(context.getResources().getColor(R.color.new_call_tab_text_color_unseled));
                    m_tvCurrent.setBackground(context.getResources().getDrawable(R.drawable.near_person_tab1_unseled_bg));
                    m_tvCurrent = m_tvNearGroup;
                    if (listAdapterGroup == null)
                        listAdapterGroup = new ListAdapterGroup(context);
                    listView.setAdapter(listAdapterGroup);
                }
            }
        });
        fragmentView.findViewById(R.id.rl_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finishFragment();
            }
        });
        fragmentView.findViewById(R.id.rl_more).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DialogNearPersonFilter dialogNearPersonFilter = new DialogNearPersonFilter(getParentActivity());
                dialogNearPersonFilter.show();
            }
        });
    }


    public NearPersonAndGroupActivity() {
        super();
        users = new ArrayList<>(getLocationController().getCachedNearbyUsers());
        chats = new ArrayList<>(getLocationController().getCachedNearbyChats());
        checkForExpiredLocations(false);
        statusColor = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText);
        statusOnlineColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText);
        avatarDrawable = new AvatarDrawable();
        updateRows();
    }

    private void updateRows() {
        rowCount = 0;
        groupRowCount = 1;
        usersStartRow = -1;
        usersEndRow = -1;
        usersEmptyRow = -1;
        chatsStartRow = -1;
        chatsEndRow = -1;
        chatsCreateRow = -1;

        helpRow = rowCount++;
        usersHeaderRow = rowCount++;
        if (users.isEmpty()) {
            usersEmptyRow = rowCount++;
        } else {
            usersStartRow = rowCount;
            rowCount += users.size();
            usersEndRow = rowCount;
        }
        usersSectionRow = rowCount++;

        chatsHeaderRow = rowCount++;
        chatsCreateRow = rowCount++;
        if (!chats.isEmpty()) {
            chatsStartRow = rowCount;
            rowCount += chats.size();
            chatsEndRow = rowCount;
        }
        chatsSectionRow = rowCount++;

        rowCount = users.size();
        groupRowCount = chats.size() + 1;

        if (m_tvCurrent == m_tvNearPerson) {
            if (listViewAdapter != null) {
                listViewAdapter.notifyDataSetChanged();
            }
        } else {
            if (listAdapterGroup != null)
                listAdapterGroup.notifyDataSetChanged();
        }
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.newLocationAvailable);
        getNotificationCenter().addObserver(this, NotificationCenter.newPeopleNearbyAvailable);
        getNotificationCenter().addObserver(this, NotificationCenter.needDeleteDialog);
        checkCanCreateGroup();
        sendRequest(false);
        AndroidUtilities.runOnUIThread(shortPollRunnable, SHORT_POLL_TIMEOUT);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.newLocationAvailable);
        getNotificationCenter().removeObserver(this, NotificationCenter.newPeopleNearbyAvailable);
        getNotificationCenter().removeObserver(this, NotificationCenter.needDeleteDialog);
        if (shortPollRunnable != null) {
            AndroidUtilities.cancelRunOnUIThread(shortPollRunnable);
            shortPollRunnable = null;
        }
        if (checkExpiredRunnable != null) {
            AndroidUtilities.cancelRunOnUIThread(checkExpiredRunnable);
            checkExpiredRunnable = null;
        }
        if (showProgressRunnable != null) {
            AndroidUtilities.cancelRunOnUIThread(showProgressRunnable);
            showProgressRunnable = null;
        }
    }

    @Override
    public View createView(Context context) {
        actionBar.setAddToContainer(false);
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_nearperson_and_group, null, false);
        initView(context);


//        fragmentView = new FrameLayout(context);
//        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
//        fragmentView.setTag(Theme.key_windowBackgroundGray);
//        FrameLayout frameLayout = (FrameLayout) fragmentView;

//        listView = fragmentView.findViewById(R.id.);
//        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
//        listView.setAdapter(listViewAdapter = new ListAdapter(context));
//        listView.setVerticalScrollbarPosition(LocaleController.isRTL ? RecyclerListView.SCROLLBAR_POSITION_LEFT : RecyclerListView.SCROLLBAR_POSITION_RIGHT);
//        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        listView.setOnItemClickListener((view, position) -> {
            if (m_tvCurrent == m_tvNearPerson) {
                if (!users.isEmpty()) {
                    TLRPC.TL_peerLocated peerLocated = users.get(position);
                    TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(peerLocated.peer.user_id);
                    if (user != null) {
                        Bundle args = new Bundle();
//                    args1.putInt("user_id", peerLocated.peer.user_id);
//                    ChatActivity chatActivity = new ChatActivity(args1);
//                    presentFragment(chatActivity);

                        args.putInt("from_type", AddContactsInfoActivity.FROM_NEARBY);
                        presentFragment(new AddContactsInfoActivity(args, user));
                    }
                }
            } else {
                if (position == 0) {
//                    if (checkingCanCreate || currentGroupCreateAddress == null) {
//                        loadingDialog = new AlertDialog(getParentActivity(), 3);
//                        loadingDialog.setOnCancelListener(dialog -> loadingDialog = null);
//                        loadingDialog.show();
//                        return;
//                    }
//                    openGroupCreate();
                } else {
                    TLRPC.TL_peerLocated peerLocated = chats.get(position - 1);
                    Bundle args1 = new Bundle();
                    int chatId;
                    if (peerLocated.peer instanceof TLRPC.TL_peerChat) {
                        chatId = peerLocated.peer.chat_id;
                    } else {
                        chatId = peerLocated.peer.channel_id;
                    }
                    args1.putInt("chat_id", chatId);
                    ChatActivity chatActivity = new ChatActivity(args1);
                    presentFragment(chatActivity);
                }
            }
        });

        //undoView = new UndoView(context);
        //frameLayout.addView(undoView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM | Gravity.LEFT, 8, 0, 8, 8));

        updateRows();
        return fragmentView;
    }

    private void openGroupCreate() {
        if (!canCreateGroup) {
            AlertsCreator.showSimpleAlert(NearPersonAndGroupActivity.this, LocaleController.getString("YourLocatedChannelsTooMuch", R.string.YourLocatedChannelsTooMuch));
            return;
        }
        groupCreateActivity = new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_NEARBY_GROUP_CREATE);
//        groupCreateActivity.setGroupCreateAddress(currentGroupCreateAddress, currentGroupCreateDisplayAddress);
        presentFragment(groupCreateActivity);
    }

    private void checkCanCreateGroup() {
        if (checkingCanCreate) {
            return;
        }
        checkingCanCreate = true;
        TLRPC.TL_channels_getAdminedPublicChannels req = new TLRPC.TL_channels_getAdminedPublicChannels();
        req.by_location = true;
        req.check_limit = true;
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            canCreateGroup = error == null;
            checkingCanCreate = false;
//            if (loadingDialog != null && currentGroupCreateAddress != null) {
//                try {
//                    loadingDialog.dismiss();
//                } catch (Throwable e) {
//                    FileLog.e(e);
//                }
//                loadingDialog = null;
//                openGroupCreate();
//            }
        }));
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
    }

    private void showLoadingProgress(boolean show) {
        if (showingLoadingProgress == show) {
            return;
        }
        showingLoadingProgress = show;
        if (showProgressAnimation != null) {
            showProgressAnimation.cancel();
            showProgressAnimation = null;
        }
        if (listView == null) {
            return;
        }
        ArrayList<Animator> animators = new ArrayList<>();
        int count = listView.getChildCount();
        for (int a = 0; a < count; a++) {
            View child = listView.getChildAt(a);
            if (child instanceof HeaderCellProgress) {
                HeaderCellProgress cell = (HeaderCellProgress) child;
                animatingViews.add(cell);
                animators.add(ObjectAnimator.ofFloat(cell.progressView, View.ALPHA, show ? 1.0f : 0.0f));
            }
        }
        if (animators.isEmpty()) {
            return;
        }
        showProgressAnimation = new AnimatorSet();
        showProgressAnimation.playTogether(animators);
        showProgressAnimation.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                showProgressAnimation = null;
                animatingViews.clear();
            }
        });
        showProgressAnimation.setDuration(180);
        showProgressAnimation.start();
    }

    private void sendRequest(boolean shortpoll) {
        if (!firstLoaded) {
            AndroidUtilities.runOnUIThread(showProgressRunnable = () -> {
                showLoadingProgress(true);
                showProgressRunnable = null;
            }, 1000);
            firstLoaded = true;
        }

        if (!NetworkUtils.hasSimCard(ApplicationLoader.applicationContext)) {
            FileLog.d("--------->no sim card:");
            return;
        }

        if (SimulatorUtil.isSimulator(ApplicationLoader.applicationContext)) {
            FileLog.d("--------->is simulator");
            return;
        }

//        BDLocation location = getLocationController().getLastKnownLocation();
//        if (location == null) {
//            FileLog.d("--------->location:" + null);
//            return;
//        }
//
//        FileLog.d("--------->location is ok");
//        currentGroupCreateLocation = location;
//        if (!shortpoll && lastLoadedLocation != null) {
//            LatLng newLatLng = new LatLng(location.getLatitude(), location.getLongitude());
//            LatLng lastLatLng = new LatLng(lastLoadedLocation.getLatitude(), lastLoadedLocation.getLongitude());
//            double distance = DistanceUtil.getDistance(lastLatLng, newLatLng);
//            if (BuildVars.DEBUG_VERSION) {
//                FileLog.d("located distance = " + distance);
//            }
//            if ((SystemClock.uptimeMillis() - lastLoadedLocationTime) >= 3000L && distance > 20) {
//                if (reqId != 0) {
//                    getConnectionsManager().cancelRequest(reqId, true);
//                    reqId = 0;
//                }
//            } else {
//                return;
//            }
//        }
        if (reqId != 0) {
            return;
        }
//        lastLoadedLocation = location;
//        lastLoadedLocationTime = SystemClock.uptimeMillis();
//        LocationController.fetchLocationAddress(currentGroupCreateLocation, NearPersonAndGroupActivity.this);
//        TLRPC.TL_contacts_getLocated req = new TLRPC.TL_contacts_getLocated();
//        req.geo_point = new TLRPC.TL_inputGeoPoint();
//        req.geo_point.lat = location.getLatitude();
//        req.geo_point._long = location.getLongitude();
//        reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
//            reqId = 0;
//            if (showProgressRunnable != null) {
//                AndroidUtilities.cancelRunOnUIThread(showProgressRunnable);
//                showProgressRunnable = null;
//            }
//            showLoadingProgress(false);
//
//            if (response != null) {
//                FileLog.d("--------> location: response is ok");
//                TLRPC.Updates updates = (TLRPC.TL_updates) response;
//                getMessagesController().putUsers(updates.users, false);
//                getMessagesController().putChats(updates.chats, false);
//                users.clear();
//                chats.clear();
//                for (int a = 0, N = updates.updates.size(); a < N; a++) {
//                    TLRPC.Update baseUpdate = updates.updates.get(a);
//                    if (baseUpdate instanceof TLRPC.TL_updatePeerLocated) {
//                        TLRPC.TL_updatePeerLocated update = (TLRPC.TL_updatePeerLocated) baseUpdate;
//                        for (int b = 0, N2 = update.peers.size(); b < N2; b++) {
//                            TLRPC.TL_peerLocated peerLocated = update.peers.get(b);
//                            if (peerLocated.peer instanceof TLRPC.TL_peerUser) {
//                                users.add(peerLocated);
//                            } else {
//                                int chatId;
//                                if (peerLocated.peer instanceof TLRPC.TL_peerChat) {
//                                    chatId = peerLocated.peer.chat_id;
//                                } else {
//                                    chatId = peerLocated.peer.channel_id;
//                                }
//                                TLRPC.Chat chat = getMessagesController().getChat(chatId);
//                                if (chat != null) {
//                                    if (chat instanceof TLRPC.TL_channelForbidden)//forbidden类型的群组过滤掉不显示
//                                        continue;
//                                    chats.add(peerLocated);
//                                }
//                            }
//                        }
//                    }
//                }
//                checkForExpiredLocations(true);
//                updateRows();
//            }
//            if (shortPollRunnable != null) {
//                AndroidUtilities.cancelRunOnUIThread(shortPollRunnable);
//                AndroidUtilities.runOnUIThread(shortPollRunnable, SHORT_POLL_TIMEOUT);
//            }
//        }));
//        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listViewAdapter != null) {
            listViewAdapter.notifyDataSetChanged();
        }

        if (Build.VERSION.SDK_INT >= 23) {
            Activity activity = getParentActivity();
            if (activity != null) {
                if (activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // showPermissionAlert(false);
                    return;
                }
            }
        }
        getLocationController().startLocationLookupForPeopleNearby(false);
    }

    @Override
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResultFragment(requestCode, permissions, grantResults);
    }

    @Override
    public void onPause() {
        super.onPause();
        getLocationController().startLocationLookupForPeopleNearby(true);
    }
    @Override
    protected void onBecomeFullyVisible() {
        super.onBecomeFullyVisible();
        groupCreateActivity = null;
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.newLocationAvailable) {
            sendRequest(false);
        } else if (id == NotificationCenter.newPeopleNearbyAvailable) {
            TLRPC.TL_updatePeerLocated update = (TLRPC.TL_updatePeerLocated) args[0];
            for (int b = 0, N2 = update.peers.size(); b < N2; b++) {
                TLRPC.TL_peerLocated peerLocated = update.peers.get(b);
                boolean found = false;
                ArrayList<TLRPC.TL_peerLocated> arrayList;
                if (peerLocated.peer instanceof TLRPC.TL_peerUser) {
                    arrayList = users;
                } else {
                    arrayList = chats;
                }
                for (int a = 0, N = arrayList.size(); a < N; a++) {
                    TLRPC.TL_peerLocated old = arrayList.get(a);
                    if (old.peer.user_id != 0 && old.peer.user_id == peerLocated.peer.user_id || old.peer.chat_id != 0 && old.peer.chat_id == peerLocated.peer.chat_id || old.peer.channel_id != 0 && old.peer.channel_id == peerLocated.peer.channel_id) {
                        arrayList.set(a, peerLocated);
                        found = true;
                    }
                }
                if (!found) {
                    arrayList.add(peerLocated);
                }
            }
            checkForExpiredLocations(true);
            updateRows();
        } else if (id == NotificationCenter.needDeleteDialog) {
            if (fragmentView == null || isPaused) {
                return;
            }
            long dialogId = (Long) args[0];
            TLRPC.User user = (TLRPC.User) args[1];
            TLRPC.Chat chat = (TLRPC.Chat) args[2];
            boolean revoke = (Boolean) args[3];
            Runnable deleteRunnable = () -> {
                if (chat != null) {
                    if (ChatObject.isNotInChat(chat)) {
                        getMessagesController().deleteDialog(dialogId, 0, revoke);
                    } else {
                        getMessagesController().deleteUserFromChat((int) -dialogId, getMessagesController().getUser(getUserConfig().getClientUserId()), null, false, revoke);
                    }
                } else {
                    getMessagesController().deleteDialog(dialogId, 0, revoke);
                }
            };
                deleteRunnable.run();

        }
    }

    private void checkForExpiredLocations(boolean cache) {
        if (checkExpiredRunnable != null) {
            AndroidUtilities.cancelRunOnUIThread(checkExpiredRunnable);
            checkExpiredRunnable = null;
        }
        int currentTime = getConnectionsManager().getCurrentTime();
        int minExpired = Integer.MAX_VALUE;
        boolean changed = false;
        for (int a = 0; a < 2; a++) {
            ArrayList<TLRPC.TL_peerLocated> arrayList = a == 0 ? users : chats;
            for (int b = 0, N = arrayList.size(); b < N; b++) {
                TLRPC.TL_peerLocated peer = arrayList.get(b);
                if (peer.expires <= currentTime) {
                    arrayList.remove(b);
                    b--;
                    N--;
                    changed = true;
                } else {
                    minExpired = Math.min(minExpired, peer.expires);
                }
            }
        }
        if (changed && listViewAdapter != null) {
            updateRows();
        }
        if (changed || cache) {
            getLocationController().setCachedNearbyUsersAndChats(users, chats);
        }
        if (minExpired != Integer.MAX_VALUE) {
            AndroidUtilities.runOnUIThread(checkExpiredRunnable = () -> {
                checkExpiredRunnable = null;
                checkForExpiredLocations(false);
            }, (minExpired - currentTime) * 1000);
        }
    }

    public class HeaderCellProgress extends HeaderCell {

        private RadialProgressView progressView;

        public HeaderCellProgress(Context context) {
            super(context);

            setClipChildren(false);

            progressView = new RadialProgressView(context);
            progressView.setSize(AndroidUtilities.dp(14));
            progressView.setStrokeWidth(2);
            progressView.setAlpha(0.0f);
            progressView.setProgressColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
            addView(progressView, LayoutHelper.createFrame(50, 40, Gravity.TOP | (LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT), LocaleController.isRTL ? 2 : 0, 3, LocaleController.isRTL ? 0 : 2, 0));
        }
    }

    public class HintInnerCell extends FrameLayout {

        private ImageView imageView;
        private TextView messageTextView;

        public HintInnerCell(Context context) {
            super(context);

            imageView = new ImageView(context);
            imageView.setBackgroundDrawable(Theme.createCircleDrawable(AndroidUtilities.dp(74), Theme.getColor(Theme.key_chats_archiveBackground)));
            imageView.setImageDrawable(new ShareLocationDrawable(context, 2));
            imageView.setScaleType(ImageView.ScaleType.CENTER);
            addView(imageView, LayoutHelper.createFrame(74, 74, Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 27, 0, 0));

            messageTextView = new TextView(context);
            messageTextView.setTextColor(Theme.getColor(Theme.key_chats_message));
            messageTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            messageTextView.setGravity(Gravity.CENTER);
            messageTextView.setText(AndroidUtilities.replaceTags(LocaleController.formatString("PeopleNearbyInfo", R.string.PeopleNearbyInfo)));
            addView(messageTextView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT, 52, 125, 52, 27));
        }
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            return type == 0 || type == 2;
        }

        @Override
        public int getItemCount() {
            if (rowCount == 0)
                return 1;
            return rowCount;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            view = LayoutInflater.from(mContext).inflate(R.layout.item_near_person, null, false);
            view.setTag(viewType);
            view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(70)));
            return new RecyclerListView.Holder(view);
        }

        private String formatDistance(TLRPC.TL_peerLocated located) {
            return LocaleController.formatDistance(located.distance);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (!users.isEmpty() && position < users.size()) {
                TLRPC.TL_peerLocated peerLocated = users.get(position);
                TLRPC.UserFull userFull = MessagesController.getInstance(currentAccount).getUserFull(peerLocated.peer.user_id);
                TLRPC.User user = getMessagesController().getUser(peerLocated.peer.user_id);
                if (user != null) {
                    if (position == 0) {
                        holder.itemView.findViewById(R.id.tv_no_data).setVisibility(View.GONE);
                        holder.itemView.findViewById(R.id.iv_head_img).setVisibility(View.VISIBLE);
                        holder.itemView.findViewById(R.id.tv_nick_name).setVisibility(View.VISIBLE);
                        //holder.itemView.findViewById(R.id.tv_sign).setVisibility(View.VISIBLE);
                        holder.itemView.findViewById(R.id.tv_distance).setVisibility(View.VISIBLE);
                        //holder.itemView.findViewById(R.id.iv_sex).setVisibility(View.VISIBLE);
                    }
                    currrntStatus = formatDistance(peerLocated);
                    currentName = null;
                    update(user, 0, holder.itemView);
                }
            } else {
                holder.itemView.findViewById(R.id.tv_no_data).setVisibility(View.VISIBLE);
                holder.itemView.findViewById(R.id.iv_head_img).setVisibility(View.GONE);
                holder.itemView.findViewById(R.id.tv_nick_name).setVisibility(View.GONE);
                //holder.itemView.findViewById(R.id.tv_sign).setVisibility(View.GONE);
                holder.itemView.findViewById(R.id.tv_distance).setVisibility(View.GONE);
                //holder.itemView.findViewById(R.id.iv_sex).setVisibility(View.GONE);
                ((TextView) holder.itemView.findViewById(R.id.tv_no_data)).setText(AndroidUtilities.replaceTags(LocaleController.getString("PeopleNearbyEmpty", R.string.PeopleNearbyEmpty)));
            }
        }

        @Override
        public void onViewRecycled(RecyclerView.ViewHolder holder) {
            if (holder.itemView instanceof ManageChatUserCell) {
                ((ManageChatUserCell) holder.itemView).recycle();
            }
        }

        @Override
        public int getItemViewType(int position) {
            return position;
        }
    }


    private String lastName;
    private int lastStatus;
    private TLRPC.FileLocation lastAvatar;
    private boolean isAdmin;

    private AvatarDrawable avatarDrawable;

    private CharSequence currentName;
    private CharSequence currrntStatus;

    private int statusColor;
    private int statusOnlineColor;

    public void update(TLObject currentObject, int mask, View v) {
        TextView tv_nick = v.findViewById(R.id.tv_nick_name);
        TextView tv_distance = v.findViewById(R.id.tv_distance);
        BackupImageView iv_head_img = v.findViewById(R.id.iv_head_img);

        if (currentObject == null) {
            currrntStatus = null;
            currentName = null;
            tv_nick.setText("");
            tv_distance.setText("");
            iv_head_img.setImageDrawable(null);
            return;
        }
        if (currentObject instanceof TLRPC.User) {
            TLRPC.User currentUser = (TLRPC.User) currentObject;

            TLRPC.FileLocation photo = null;
            String newName = null;
            if (currentUser.photo != null) {
                photo = currentUser.photo.photo_small;
            }

            if (mask != 0) {
                boolean continueUpdate = false;
                if ((mask & MessagesController.UPDATE_MASK_AVATAR) != 0) {
                    if (lastAvatar != null && photo == null || lastAvatar == null && photo != null || lastAvatar != null && photo != null && (lastAvatar.volume_id != photo.volume_id || lastAvatar.local_id != photo.local_id)) {
                        continueUpdate = true;
                    }
                }
                if (currentUser != null && !continueUpdate && (mask & MessagesController.UPDATE_MASK_STATUS) != 0) {
                    int newStatus = 0;
                    if (currentUser.status != null) {
                        newStatus = currentUser.status.expires;
                    }
                    if (newStatus != lastStatus) {
                        continueUpdate = true;
                    }
                }
                if (!continueUpdate && currentName == null && lastName != null && (mask & MessagesController.UPDATE_MASK_NAME) != 0) {
                    newName = UserObject.getName(currentUser);
                    if (!newName.equals(lastName)) {
                        continueUpdate = true;
                    }
                }
                if (!continueUpdate) {
                    return;
                }
            }

            AvatarDrawable avatarDrawableNew = new AvatarDrawable();
            avatarDrawableNew.setInfo(currentUser);
            if (currentUser.status != null) {
                lastStatus = currentUser.status.expires;
            } else {
                lastStatus = 0;
            }

            if (currentName != null) {
                lastName = null;
                tv_nick.setText(currentName);
            } else {
                lastName = newName == null ? UserObject.getName(currentUser) : newName;
                tv_nick.setText(lastName);
            }
            if (currrntStatus != null) {
                tv_distance.setTextColor(statusColor);
                tv_distance.setText(currrntStatus);
            } else {
                if (currentUser.bot) {
                    tv_distance.setTextColor(statusColor);
                    if (currentUser.bot_chat_history || isAdmin) {
                        tv_distance.setText(LocaleController.getString("BotStatusRead", R.string.BotStatusRead));
                    } else {
                        tv_distance.setText(LocaleController.getString("BotStatusCantRead", R.string.BotStatusCantRead));
                    }
                } else {
                    if (currentUser.id == UserConfig.getInstance(currentAccount).getClientUserId() || currentUser.status != null && currentUser.status.expires > ConnectionsManager.getInstance(currentAccount).getCurrentTime() || MessagesController.getInstance(currentAccount).onlinePrivacy.containsKey(currentUser.id)) {
                        tv_distance.setTextColor(statusOnlineColor);
                        tv_distance.setText(LocaleController.getString("Online", R.string.Online));
                    } else {
                        tv_distance.setTextColor(statusColor);
                        tv_distance.setText(LocaleController.formatUserStatus(currentAccount, currentUser));
                    }
                }
            }
            lastAvatar = photo;
            iv_head_img.setRoundRadius(AndroidUtilities.dp(25));
            iv_head_img.setImage(ImageLocation.getForUser(currentUser, false), "50_50", avatarDrawableNew, currentUser);
        }
    }


    private class ListAdapterGroup extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        public ListAdapterGroup(Context context) {
            mContext = context;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            return type == 0 || type == 2;
        }

        @Override
        public int getItemCount() {
            return groupRowCount;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            view = LayoutInflater.from(mContext).inflate(R.layout.item_near_group, null, false);
            view.setTag(viewType);
            view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(70)));
            return new RecyclerListView.Holder(view);
        }

        private String formatDistance(TLRPC.TL_peerLocated located) {
            return LocaleController.formatDistance(located.distance);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (position == 0) {
                holder.itemView.findViewById(R.id.tv_create_group).setVisibility(View.VISIBLE);
                ((BackupImageView) holder.itemView.findViewById(R.id.iv_group_head_img)).setRoundRadius(AndroidUtilities.dp(25));
                ((BackupImageView) holder.itemView.findViewById(R.id.iv_group_head_img)).setImageDrawable(mContext.getResources().getDrawable(R.mipmap.ic_create_group));
            } else {
                holder.itemView.findViewById(R.id.tv_create_group).setVisibility(View.GONE);
                if (!chats.isEmpty() && position - 1 < chats.size()) {
                    TLRPC.TL_peerLocated peerLocated = chats.get(position - 1);
                    int chatId;
                    if (peerLocated.peer instanceof TLRPC.TL_peerChat) {
                        chatId = peerLocated.peer.chat_id;
                    } else {
                        chatId = peerLocated.peer.channel_id;
                    }
                    TLRPC.Chat chat = getMessagesController().getChat(chatId);
                    if (chat != null) {
                        String subtitle = formatDistance(peerLocated);
                        if (chat.participants_count != 0) {
                            subtitle = String.format("%1$s, %2$s", subtitle, LocaleController.formatPluralString("Members", chat.participants_count));
                        }
                        currrntStatus = subtitle;
                        currentName = null;
                        updateGroup(chat, 0, holder.itemView);
                    }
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
        public int getItemViewType(int position) {
            return position;
        }
    }

    private void updateGroup(TLObject currentObject, int mask, View v) {
        TextView tv_nick = v.findViewById(R.id.tv_nick_name);
        TextView tv_distance = v.findViewById(R.id.tv_distance);
        BackupImageView iv_head_img = v.findViewById(R.id.iv_group_head_img);

        if (currentObject == null) {
            currrntStatus = null;
            currentName = null;
            tv_nick.setText("");
            tv_distance.setText("");
            iv_head_img.setImageDrawable(null);
            return;
        }

        iv_head_img.setImageDrawable(null);
        TLRPC.Chat currentChat = (TLRPC.Chat) currentObject;
        TLRPC.FileLocation photo = null;
        String newName = null;
        if (currentChat.photo != null) {
            photo = currentChat.photo.photo_small;
        }

        if (mask != 0) {
            boolean continueUpdate = false;
            if ((mask & MessagesController.UPDATE_MASK_AVATAR) != 0) {
                if (lastAvatar != null && photo == null || lastAvatar == null && photo != null || lastAvatar != null && photo != null && (lastAvatar.volume_id != photo.volume_id || lastAvatar.local_id != photo.local_id)) {
                    continueUpdate = true;
                }
            }
            if (!continueUpdate && currentName == null && lastName != null && (mask & MessagesController.UPDATE_MASK_NAME) != 0) {
                newName = currentChat.title;
                if (!newName.equals(lastName)) {
                    continueUpdate = true;
                }
            }
            if (!continueUpdate) {
                return;
            }
        }
        AvatarDrawable avatarDrawableNew = new AvatarDrawable();
        avatarDrawableNew.setInfo(currentChat);


        if (currentName != null) {
            lastName = null;
            tv_nick.setText(currentName);
        } else {
            lastName = newName == null ? currentChat.title : newName;
            tv_nick.setText(lastName);
        }
        if (currrntStatus != null) {
            tv_distance.setTextColor(statusColor);
            tv_distance.setText(currrntStatus);
        } else {
            tv_distance.setTextColor(statusColor);
            if (currentChat.participants_count != 0) {
                tv_distance.setText(LocaleController.formatPluralString("Members", currentChat.participants_count));
            } else if (currentChat.has_geo) {
                tv_distance.setText(LocaleController.getString("MegaLocation", R.string.MegaLocation));
            } else if (TextUtils.isEmpty(currentChat.username)) {
                tv_distance.setText(LocaleController.getString("MegaPrivate", R.string.MegaPrivate));
            } else {
                tv_distance.setText(LocaleController.getString("MegaPublic", R.string.MegaPublic));
            }
        }
        lastAvatar = photo;
        iv_head_img.setRoundRadius(AndroidUtilities.dp(25));
        iv_head_img.setImage(ImageLocation.getForChat(currentChat, false), "50_50", avatarDrawableNew, currentChat);
    }
}
