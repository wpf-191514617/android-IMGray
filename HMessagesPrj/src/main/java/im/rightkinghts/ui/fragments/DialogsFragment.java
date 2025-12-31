package im.rightkinghts.ui.fragments;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScrollerMiddle;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.DialogObject;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.NotificationsController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.XiaomiUtilities;
import im.rightkinghts.network.NetWorkManager;
import im.rightkinghts.network.OSSChat;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChannelCreateActivity;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.DialogsActivity;
import im.rightkinghts.ui.NewContactActivity;
import im.rightkinghts.ui.ProxyListActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.ActionBarMenuSubItem;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BackDrawable;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.MenuDrawable;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.adapters.DialogsSearchAdapter;
import im.rightkinghts.ui.cell.FmtDialogCell;
import im.rightkinghts.ui.cells.AccountSelectCell;
import im.rightkinghts.ui.cells.HintDialogCell;
import im.rightkinghts.ui.cells.ProfileSearchCell;
import im.rightkinghts.ui.cells.UserCell;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ChatActivityEnterView;
import im.rightkinghts.ui.components.CubicBezierInterpolator;
import im.rightkinghts.ui.components.DialogsItemAnimator;
import im.rightkinghts.ui.components.EmptyTextProgressView;
import im.rightkinghts.ui.components.JoinGroupAlert;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.NumberTextView;
import im.rightkinghts.ui.components.PacmanAnimation;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.SizeNotifierFrameLayout;
import im.rightkinghts.ui.components.StickersAlert;
import im.rightkinghts.ui.components.UndoView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.BottomDialog;
import im.rightkinghts.ui.dialogs.ReStartTipDialog;
import im.rightkinghts.ui.fragments.adapter.FmtDialogsAdapter;
import im.rightkinghts.ui.hui.chats.CreateGroupActivity;
import im.rightkinghts.ui.hui.chats.NewChatActivity;
import im.rightkinghts.ui.hui.chats.StartChatActivity;
import im.rightkinghts.ui.hui.contacts.AddContactsActivity;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;
import im.rightkinghts.ui.hui.discovery.QrScanActivity;
import im.rightkinghts.ui.hui.visualcall.ThreadUtils;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.slidemenu.SwipeLayout;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/9/26 21:15
 * Description: 聊天界面
 */
public class DialogsFragment extends BaseFmts implements NotificationCenter.NotificationCenterDelegate {

    private onRefreshMainInterface mainInterface;
    public DialogsFragment(onRefreshMainInterface mainInterface){
        this.mainInterface = mainInterface;
    }
    private static final String TAG = "****** J ****** DialogsFragment **** : ";
    private View divider;

    private int dialogsType;


    public void setDilogsType(int dialogsType) {
        this.dialogsType = dialogsType;
        if (dialogsAdapter != null) {
            dialogsAdapter.setDialogsType(dialogsType);
            dialogsAdapter.notifyDataSetChanged();
        }
    }

    public interface FmtConsumDelegate {
        void changeUnreadCount(int count);

        /**
         * 编辑状态的监听回调
         *
         * @param isEdit          是否处于编辑状态（多选操作）  true:处于     false:不处于
         * @param hasCanReadCount 在处于编辑状态的情况下是否有可以标记为“已读”的项，不管有没有勾选
         */
        void onEditModelChange(boolean isEdit, boolean hasCanReadCount);

        /**
         * 编辑状态下勾选的回调
         *
         * @param hasCanReadCount    在处于编辑状态的情况下是否有可以标记为“已读”的项，不管有没有勾选。作为改变字体颜色的依据
         * @param selectDialogsCount 勾选的数量
         * @param canReadCount       勾选的项中有可以标记为“已读”的数量
         */
        void onUpdateState(boolean hasCanReadCount, int selectDialogsCount, int canReadCount);
    }

    private FmtConsumDelegate delegate;

    public void setDelegate(FmtConsumDelegate delegate) {
        this.delegate = delegate;
    }

    private RecyclerListView listView;
    private LinearLayoutManager layoutManager;
    private FmtDialogsAdapter dialogsAdapter;
    private DialogsSearchAdapter dialogsSearchAdapter;
    private EmptyTextProgressView searchEmptyView;
    private RadialProgressView progressView;
    private ActionBarMenuItem passcodeItem;
    private UndoView[] undoView = new UndoView[2];

    private ActionBarMenuItem createNewChat;

    private int lastItemsCount;
    private int messagesCount;

    private PacmanAnimation pacmanAnimation;

    private FmtDialogCell slidingView;
    private FmtDialogCell movingView;
    private boolean allowMoving;
    private boolean movingWas;
    private boolean waitingForScrollFinished;
    private boolean allowSwipeDuringCurrentTouch;

    private MenuDrawable menuDrawable;
    private BackDrawable backDrawable;

    private NumberTextView selectedDialogsCountTextView;
    private ArrayList<View> actionModeViews = new ArrayList<>();
    private ActionBarMenuItem deleteItem;
    private ActionBarMenuItem pinItem;
    private ActionBarMenuItem muteItem;
    private ActionBarMenuSubItem archiveItem;
    private ActionBarMenuSubItem clearItem;
    private ActionBarMenuSubItem readItem;

    private RecyclerView sideMenu;
    private ChatActivityEnterView commentView;
    private ActionBarMenuItem switchItem;

    private static ArrayList<TLRPC.Dialog> frozenDialogsList;
    private boolean dialogsListFrozen;
    private int dialogRemoveFinished;
    private int dialogInsertFinished;
    private int dialogChangeFinished;
    private DialogsItemAnimator dialogsItemAnimator;

    private AlertDialog permissionDialog;
    private boolean askAboutContacts = true;

    private long searchDialogId;
    private TLObject searchObject;

    private boolean checkPermission = true;

    private int currentConnectionState;

    private String selectAlertString;
    private String selectAlertStringGroup;
    private String addToGroupAlertString;
    private boolean resetDelegate = true;

    public static boolean[] dialogsLoaded = new boolean[UserConfig.MAX_ACCOUNT_COUNT];
    private boolean searching;
    private boolean searchWas;
    private String searchString;
    private long openedDialogId;
    private boolean cantSendToChannels;
    private boolean allowSwitchAccount;
    private boolean checkCanWrite;

    private int canReadCount;
    private int canPinCount;
    private int canMuteCount;
    private int canUnmuteCount;
    private int canClearCacheCount;

    private int folderId;

    // action 菜单
    private final static int item_edit_chat = 9999;
    private final static int item_edit_chat_completed = 9997;
    private final static int item_login_on_computer = 9998;
    private final static int create_new_chat = 11;
    private final static int refresh_line = 5;

    // action 子菜单
    private final static int item_start_chat = 1000;
    private final static int item_start_group = 1001;
    private final static int item_start_channel = 1002;
    private final static int item_add_contact = 1003;
    private final static int item_camera_scan = 1004;
    private final static int item_server = 1005;

    private boolean allowScrollToHiddenView;
    private int totalConsumedAmount;
    private boolean startedScrollAtTop;
    private ContentView contentView;
    private FrameLayout containerLayout;
    private MrySearchView searchView;
    private SharedPreferences notificationsSettingsSP;

    private FrameLayout searchLayout;


    private void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if (key.equals("badgeNumberMuted") || key.equals("badgeNumberMessages")) {
            if (delegate != null) {
                delegate.changeUnreadCount(getUnreadCount());
            }
        }
    }

    private class ContentView extends SizeNotifierFrameLayout {

        private int inputFieldHeight;

        public ContentView(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int widthSize = MeasureSpec.getSize(widthMeasureSpec);
            int heightSize = MeasureSpec.getSize(heightMeasureSpec);

            setMeasuredDimension(widthSize, heightSize);
            heightSize -= getPaddingTop();

            measureChildWithMargins(actionBar, widthMeasureSpec, 0, heightMeasureSpec, 0);

            int keyboardSize = getKeyboardHeight();
            int childCount = getChildCount();

            if (commentView != null) {
                measureChildWithMargins(commentView, widthMeasureSpec, 0, heightMeasureSpec, 0);
                Object tag = commentView.getTag();
                if (tag != null && tag.equals(2)) {
                    if (keyboardSize <= AndroidUtilities.dp(20) && !AndroidUtilities.isInMultiwindow) {
                        heightSize -= commentView.getEmojiPadding();
                    }
                    inputFieldHeight = commentView.getMeasuredHeight();
                } else {
                    inputFieldHeight = 0;
                }
            }

            for (int i = 0; i < childCount; i++) {
                View child = getChildAt(i);
                if (child == null || child.getVisibility() == GONE || child == commentView || child == actionBar) {
                    continue;
                }
                if (child == listView || child == progressView || child == searchEmptyView) {
                    if (searchView != null && searchView.isSearchFieldVisible()) {
                        int contentWidthSpec = MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.AT_MOST);
                        int contentHeightSpec = MeasureSpec.makeMeasureSpec(Math.max(AndroidUtilities.dp(10), heightSize - inputFieldHeight + AndroidUtilities.dp(2)), MeasureSpec.AT_MOST);
                        child.measure(contentWidthSpec, contentHeightSpec);
                    } else {
                        measureChildWithMargins(child, widthMeasureSpec, 0, heightMeasureSpec, 0);
                    }
                } else if (commentView != null && commentView.isPopupView(child)) {
                    if (AndroidUtilities.isInMultiwindow) {
                        if (AndroidUtilities.isTablet()) {
                            child.measure(MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(Math.min(AndroidUtilities.dp(320), heightSize - inputFieldHeight - AndroidUtilities.statusBarHeight + getPaddingTop()), MeasureSpec.EXACTLY));
                        } else {
                            child.measure(MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(heightSize - inputFieldHeight - AndroidUtilities.statusBarHeight + getPaddingTop(), MeasureSpec.EXACTLY));
                        }
                    } else {
                        child.measure(MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(child.getLayoutParams().height, MeasureSpec.EXACTLY));
                    }
                } else {
                    measureChildWithMargins(child, widthMeasureSpec, 0, heightMeasureSpec, 0);
                }
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            final int count = getChildCount();

            int paddingBottom;
            Object tag = commentView != null ? commentView.getTag() : null;
            if (tag != null && tag.equals(2)) {
                paddingBottom = getKeyboardHeight() <= AndroidUtilities.dp(20) && !AndroidUtilities.isInMultiwindow ? commentView.getEmojiPadding() : 0;
            } else {
                paddingBottom = 0;
            }
            setBottomClip(paddingBottom);

            for (int i = 0; i < count; i++) {
                final View child = getChildAt(i);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                final LayoutParams lp = (LayoutParams) child.getLayoutParams();

                final int width = child.getMeasuredWidth();
                final int height = child.getMeasuredHeight();

                int childLeft;
                int childTop;

                int gravity = lp.gravity;
                if (gravity == -1) {
                    gravity = Gravity.TOP | Gravity.LEFT;
                }

                final int absoluteGravity = gravity & Gravity.HORIZONTAL_GRAVITY_MASK;
                final int verticalGravity = gravity & Gravity.VERTICAL_GRAVITY_MASK;

                switch (absoluteGravity & Gravity.HORIZONTAL_GRAVITY_MASK) {
                    case Gravity.CENTER_HORIZONTAL:
                        childLeft = (r - l - width) / 2 + lp.leftMargin - lp.rightMargin;
                        break;
                    case Gravity.RIGHT:
                        childLeft = r - width - lp.rightMargin;
                        break;
                    case Gravity.LEFT:
                    default:
                        childLeft = lp.leftMargin;
                }

                switch (verticalGravity) {
                    case Gravity.TOP:
                        childTop = lp.topMargin + getPaddingTop();
                        break;
                    case Gravity.CENTER_VERTICAL:
                        childTop = ((b - paddingBottom) - t - height) / 2 + lp.topMargin - lp.bottomMargin;
                        break;
                    case Gravity.BOTTOM:
                        childTop = ((b - paddingBottom) - t) - height - lp.bottomMargin;
                        break;
                    default:
                        childTop = lp.topMargin;
                }

                if (commentView != null && commentView.isPopupView(child)) {
                    if (AndroidUtilities.isInMultiwindow) {
                        childTop = commentView.getTop() - child.getMeasuredHeight() + AndroidUtilities.dp(1);
                    } else {
                        childTop = commentView.getBottom();
                    }
                }
                if (child == listView) {
                    //childTop = childTop + ActionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight;
                    child.layout(childLeft, childTop, childLeft + width, childTop + height);
                } else {
                    child.layout(childLeft, childTop, childLeft + width, childTop + height);
                }
            }

            notifyHeightChanged();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (action == MotionEvent.ACTION_DOWN) {
                    int currentPosition = layoutManager.findFirstVisibleItemPosition();
                    startedScrollAtTop = currentPosition <= 1;
                } else {
                    if (actionBar.isActionModeShowed()) {
                        allowMoving = true;
                    }
                }
                totalConsumedAmount = 0;
                allowScrollToHiddenView = false;
            }
            return super.onInterceptTouchEvent(ev);
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            cantSendToChannels = arguments.getBoolean("cantSendToChannels", false);
            selectAlertString = arguments.getString("selectAlertString");
            selectAlertStringGroup = arguments.getString("selectAlertStringGroup");
            addToGroupAlertString = arguments.getString("addToGroupAlertString");
            allowSwitchAccount = arguments.getBoolean("allowSwitchAccount");
            checkCanWrite = arguments.getBoolean("checkCanWrite", true);
            folderId = arguments.getInt("folderId", 0);
            resetDelegate = arguments.getBoolean("resetDelegate", true);
            messagesCount = arguments.getInt("messagesCount", 0);
        }

        askAboutContacts = MessagesController.getGlobalNotificationsSettings().getBoolean("askAboutContacts", true);
        SharedConfig.loadProxyList();


        if (searchString == null) {
            currentConnectionState = getConnectionsManager().getConnectionState();

            getNotificationCenter().addObserver(this, NotificationCenter.dialogsNeedReload);
            NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.emojiDidLoad);
            NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.closeSearchByActiveAction);
            getNotificationCenter().addObserver(this, NotificationCenter.updateInterfaces);
            getNotificationCenter().addObserver(this, NotificationCenter.encryptedChatUpdated);
            getNotificationCenter().addObserver(this, NotificationCenter.contactsDidLoad);
            getNotificationCenter().addObserver(this, NotificationCenter.appDidLogout);
            getNotificationCenter().addObserver(this, NotificationCenter.openedChatChanged);
            getNotificationCenter().addObserver(this, NotificationCenter.notificationsSettingsUpdated);
            getNotificationCenter().addObserver(this, NotificationCenter.messageReceivedByAck);
            getNotificationCenter().addObserver(this, NotificationCenter.messageReceivedByServer);
            getNotificationCenter().addObserver(this, NotificationCenter.messageSendError);
            getNotificationCenter().addObserver(this, NotificationCenter.needReloadRecentDialogsSearch);
            getNotificationCenter().addObserver(this, NotificationCenter.replyMessagesDidLoad);
            getNotificationCenter().addObserver(this, NotificationCenter.reloadHints);
            getNotificationCenter().addObserver(this, NotificationCenter.didUpdateConnectionState);
            getNotificationCenter().addObserver(this, NotificationCenter.dialogsUnreadCounterChanged);
            getNotificationCenter().addObserver(this, NotificationCenter.needDeleteDialog);
            getNotificationCenter().addObserver(this, NotificationCenter.folderBecomeEmpty);

            NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.pushRemoteOpenChat);
            NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.didSetPasscode);
            ApplicationLoader.mbytMessageReged = 1;
        }

        if (!dialogsLoaded[currentAccount]) {
            getMessagesController().loadGlobalNotificationsSettings();
            getMessagesController().loadDialogs(folderId, 0, 100, true);
            getMessagesController().loadHintDialogs();
            getContactsController().checkInviteText();
            getMediaDataController().loadRecents(MediaDataController.TYPE_FAVE, false, true, false);
            getMediaDataController().checkFeaturedStickers();
            dialogsLoaded[currentAccount] = true;
        }
        getMessagesController().loadPinnedDialogs(folderId, 0, null);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initData();
    }

    @Override
    protected void lazyLoadData() {
        super.lazyLoadData();
        initData();
    }

    @Override
    public void onResume() {
        super.onResume();}

    @Override
    public void onResumeForBaseFragment() {
        super.onResumeForBaseFragment();
//        initData();
//        getFullUser();
        isPaused = false;
        if (dialogsAdapter != null && !dialogsListFrozen) {
            dialogsAdapter.notifyDataSetChanged();
        }
        if (commentView != null) {
            commentView.onResume();
        }
        if (folderId == 0) {
            getMediaDataController().checkStickers(MediaDataController.TYPE_EMOJI);
        }
        if (dialogsSearchAdapter != null) {
            dialogsSearchAdapter.notifyDataSetChanged();
        }
        if (checkPermission && Build.VERSION.SDK_INT >= 23) {
            Activity activity = getParentActivity();
            if (activity != null) {
                checkPermission = false;
                boolean hasNotStoragePermission = activity.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED;
                if (hasNotStoragePermission) {
                    if (hasNotStoragePermission && activity.shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
                        builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                        builder.setMessage(LocaleController.getString("PermissionStorage", R.string.PermissionStorage));
                        builder.setNegativeButton(LocaleController.getString("PermissionOpenSettings", R.string.PermissionOpenSettings), (dialog, which) -> {
                            try {
                                Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                intent.setData(Uri.parse("package:" + ApplicationLoader.applicationContext.getPackageName()));
                                startActivity(intent);
                            } catch (Exception e) {
                                FileLog.e(e);
                            }
                        });
                        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), null);

                        showDialog(permissionDialog = builder.create());
                    } else {
                        askForPermissons(true);
                    }
                }
            }
        } else if (XiaomiUtilities.isMIUI() && Build.VERSION.SDK_INT >= 19 && !XiaomiUtilities.isCustomPermissionGranted(XiaomiUtilities.OP_SHOW_WHEN_LOCKED)) {
            if (getActivity() == null) {
                return;
            }
            if (MessagesController.getGlobalNotificationsSettings().getBoolean("askedAboutMiuiLockscreen", false)) {
                return;
            }
            showDialog(new AlertDialog.Builder(getActivity())
                    .setTitle(LocaleController.getString("AppName", R.string.AppName))
                    .setMessage(LocaleController.getString("PermissionXiaomiLockscreen", R.string.PermissionXiaomiLockscreen))
                    .setPositiveButton(LocaleController.getString("PermissionOpenSettings", R.string.PermissionOpenSettings), (dialog, which) -> {
                        Intent intent = XiaomiUtilities.getPermissionManagerIntent();
                        if (intent != null) {
                            try {
                                getActivity().startActivity(intent);
                            } catch (Exception x) {
                                try {
                                    intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                    intent.setData(Uri.parse("package:" + ApplicationLoader.applicationContext.getPackageName()));
                                    getActivity().startActivity(intent);
                                } catch (Exception xx) {
                                    FileLog.e(xx);
                                }
                            }
                        }
                    })
                    .setNegativeButton(LocaleController.getString("ContactsPermissionAlertNotNow", R.string.ContactsPermissionAlertNotNow), (dialog, which) -> MessagesController.getGlobalNotificationsSettings().edit().putBoolean("askedAboutMiuiLockscreen", true).commit())
                    .create());
        }

    }

    @TargetApi(Build.VERSION_CODES.M)
    private void askForPermissons(boolean alert) {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        ArrayList<String> permissons = new ArrayList<>();

        if (activity.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permissons.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            permissons.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (permissons.isEmpty()) {
            return;
        }
        String[] items = permissons.toArray(new String[0]);
        try {
            activity.requestPermissions(items, 1);
        } catch (Exception ignore) {
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        isPaused = true;
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
        }

        if (commentView != null) {
            commentView.onResume();
        }
        if (undoView[0] != null) {
            undoView[0].hide(true, 0);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (searchString == null) {
            getNotificationCenter().removeObserver(this, NotificationCenter.dialogsNeedReload);
            NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.emojiDidLoad);
            NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.closeSearchByActiveAction);
            getNotificationCenter().removeObserver(this, NotificationCenter.updateInterfaces);
            getNotificationCenter().removeObserver(this, NotificationCenter.encryptedChatUpdated);
            getNotificationCenter().removeObserver(this, NotificationCenter.contactsDidLoad);
            getNotificationCenter().removeObserver(this, NotificationCenter.appDidLogout);
            getNotificationCenter().removeObserver(this, NotificationCenter.openedChatChanged);
            getNotificationCenter().removeObserver(this, NotificationCenter.notificationsSettingsUpdated);
            getNotificationCenter().removeObserver(this, NotificationCenter.messageReceivedByAck);
            getNotificationCenter().removeObserver(this, NotificationCenter.messageReceivedByServer);
            getNotificationCenter().removeObserver(this, NotificationCenter.messageSendError);
            getNotificationCenter().removeObserver(this, NotificationCenter.needReloadRecentDialogsSearch);
            getNotificationCenter().removeObserver(this, NotificationCenter.replyMessagesDidLoad);
            getNotificationCenter().removeObserver(this, NotificationCenter.reloadHints);
            getNotificationCenter().removeObserver(this, NotificationCenter.didUpdateConnectionState);
            getNotificationCenter().removeObserver(this, NotificationCenter.dialogsUnreadCounterChanged);
            getNotificationCenter().removeObserver(this, NotificationCenter.needDeleteDialog);
            getNotificationCenter().removeObserver(this, NotificationCenter.folderBecomeEmpty);

            //NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.pushRemoteOpenChat);
            NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.didSetPasscode);
        }
        if (commentView != null) {
            commentView.onDestroy();
        }
        if (undoView[0] != null) {
            undoView[0].hide(true, 0);
        }
        if (notificationsSettingsSP != null) {
            notificationsSettingsSP.unregisterOnSharedPreferenceChangeListener(this::onSharedPreferenceChanged);
            notificationsSettingsSP = null;
        }

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        searching = false;
        searchWas = false;
        pacmanAnimation = null;
        AndroidUtilities.runOnUIThread(() -> Theme.createChatResources(context, false));

        containerLayout = new FrameLayout(context);
        containerLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = containerLayout;

        initActionBar(containerLayout);
        initView(containerLayout);
        initSearchView(containerLayout);
        initListener();
        return fragmentView;
    }

    private void toggleEditModel() {
        isEditModel = !isEditModel;

        actionBar.showActionMode();
        if (isEditModel) {
            actionBar.setBackTitle(LocaleController.getString(R.string.Done));
        } else {
            actionBar.setBackButtonImage(R.mipmap.ic_edit);
        }
        AndroidUtilities.clearDrawableAnimation(actionBar.getBackButton());
        AndroidUtilities.clearDrawableAnimation(actionBar.getBackTitleTextView());
        AndroidUtilities.clearDrawableAnimation(createNewChat);
        int pivotY = ActionBar.getCurrentActionBarHeight() / 2;
        AnimatorSet animatorSet = new AnimatorSet();
        ArrayList<Animator> animators = new ArrayList<>();
        AnimatorListenerAdapter listener = new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                if (isEditModel) {
                    if (actionBar.getBackTitleTextView() != null) {
                        actionBar.getBackTitleTextView().setVisibility(View.VISIBLE);
                    }
                } else {
                    if (actionBar.getBackButton() != null) {
                        actionBar.getBackButton().setVisibility(View.VISIBLE);
                    }
                    if (createNewChat != null) {
                        createNewChat.setVisibility(View.VISIBLE);
                    }
                }
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!isEditModel) {
                    if (actionBar.getBackTitleTextView() != null) {
                        actionBar.getBackTitleTextView().setVisibility(View.GONE);
                    }
                } else {
                    if (actionBar.getBackButton() != null) {
                        actionBar.getBackButton().setVisibility(View.GONE);
                    }
                    if (createNewChat != null) {
                        createNewChat.setVisibility(View.GONE);
                    }
                }
            }
        };
        if (actionBar.getBackButton() != null) {
            actionBar.getBackButton().setTag(-1);
            actionBar.getBackButton().setPivotY(pivotY);
            Animator animator = ObjectAnimator.ofFloat(actionBar.getBackButton(), View.SCALE_Y, isEditModel ? 1.0f : 0.1f, isEditModel ? 0.1f : 1.0f);
            animator.addListener(listener);
            animators.add(animator);
        }
        if (actionBar.getBackTitleTextView() != null) {
            actionBar.getBackTitleTextView().setOnClickListener(v -> toggleEditModel());
            actionBar.getBackTitleTextView().setPivotY(pivotY);
            Animator animator = ObjectAnimator.ofFloat(actionBar.getBackTitleTextView(), View.SCALE_Y, isEditModel ? 0.1f : 1.0f, isEditModel ? 1.0f : 0.1f);
            animator.addListener(listener);
            animators.add(animator);
        }
        if (createNewChat != null) {
            createNewChat.setPivotY(pivotY);
            Animator animator = ObjectAnimator.ofFloat(createNewChat, View.SCALE_Y, isEditModel ? 1.0f : 0.1f, isEditModel ? 0.1f : 1.0f);
            animator.addListener(listener);
            animators.add(animator);
        }
        animatorSet.playTogether(animators);
        animatorSet.setDuration(250);
        animatorSet.start();
        if (isEditModel) {
            updateCounters(false, false);
        } else {
            hideActionPanel();
        }

        dialogsAdapter.setEdit(isEditModel);
        dialogsAdapter.notifyDataSetChanged();

        /*int count = listView.getChildCount();
        for (int i = 0; i < count; i++) {
            View childAt = listView.getChildAt(i);
            if (childAt instanceof SwipeLayout) {
                FmtDialogCell cell = (FmtDialogCell) ((SwipeLayout) childAt).getMainLayout();
                cell.setIsEdit(isEditModel);
                if (isEditModel) {
                    //cell.openLeft();
                    cell.setChecked(false, false);
                } else {
                    //cell.close();
                }
            }
        }*/
        if (delegate != null) {
            delegate.onEditModelChange(isEditModel, getCanReadCountInAllDialogs() > 0);
        }
    }

    private void initActionBar(FrameLayout containerLayout) {
        actionBar = createActionBar();
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString("Chats", R.string.Chats));
        actionBar.setCastShadows(true);
        containerLayout.addView(actionBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        ActionBarMenu menu = actionBar.createMenu();
        if (searchString == null && folderId == 0) {
            passcodeItem = menu.addItem(1, R.drawable.lock_close);
            updatePasscodeButton();
        }

        actionBar.setBackButtonImage(R.mipmap.ic_edit);
        menu.addItem(refresh_line, "切换线路");
        createNewChat = menu.addItem(create_new_chat, R.mipmap.ic_add_circle);
        createNewChat.addSubItem(item_start_chat, R.mipmap.fmt_dialog_menu_chat, LocaleController.getString("StartChats", R.string.StartChats));
        createNewChat.addSubItem(item_start_group, R.mipmap.fmt_dialog_menu_group, LocaleController.getString("NewGroup", R.string.NewGroup));
        /**
         * 根据MC的说法，不要频道
         * @
         * @last-modify-date: 2020-04-17 16:33
         */
//        createNewChat.addSubItem(item_start_channel, R.mipmap.fmt_dialog_mene_channel, LocaleController.getString("NewChannel", R.string.NewChannel));
//        createNewChat.addSubItem(item_add_contact, R.mipmap.fmt_dialog_menu_add, LocaleController.getString("AddFriends", R.string.AddFriends));
        if (BuildVars.OPEN_ADD_FRIENDS) {
            createNewChat.addSubItem(item_add_contact, R.mipmap.fmt_dialog_menu_add, LocaleController.getString("AddFriends", R.string.AddFriends));
        }
        createNewChat.addSubItem(item_camera_scan, R.mipmap.fmt_dialog_menu_scan, LocaleController.getString("Scan", R.string.Scan));
        if (BuildVars.ENABLE_ME_ONLINE_SERVICE) {
            createNewChat.addSubItem(item_server, R.drawable.fmt_mev2_service, LocaleController.getString("OnlineService", R.string.OnlineService));
        }
        if (folderId != 0) {
            actionBar.setTitle(LocaleController.getString("ArchivedChats", R.string.ArchivedChats));
        }
        actionBar.setSupportsHolidayImage(true);


        actionBar.setTitleActionRunnable(() -> {
            if (isEditModel) {
                return;
            }
            //listView.smoothScrollToPosition(hasHiddenArchive() ? 1 : 0);
            layoutManager.scrollToPositionWithOffset(hasHiddenArchive() ? 1 : 0, AndroidUtilities.dp(55));
        });

        if (allowSwitchAccount && UserConfig.getActivatedAccountsCount() > 1) {
            switchItem = menu.addItemWithWidth(1, 0, AndroidUtilities.dp(56));
            AvatarDrawable avatarDrawable = new AvatarDrawable();
            avatarDrawable.setTextSize(AndroidUtilities.dp(12));

            BackupImageView imageView = new BackupImageView(context);
            imageView.setRoundRadius(AndroidUtilities.dp(18));
            switchItem.addView(imageView, LayoutHelper.createFrame(36, 36, Gravity.CENTER));

            TLRPC.User user = getUserConfig().getCurrentUser();
            avatarDrawable.setInfo(user);
            imageView.getImageReceiver().setCurrentAccount(currentAccount);
            imageView.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);

            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                TLRPC.User u = AccountInstance.getInstance(a).getUserConfig().getCurrentUser();
                if (u != null) {
                    AccountSelectCell cell = new AccountSelectCell(context);
                    cell.setAccount(a, true);
                    switchItem.addSubItem(10 + a, cell, AndroidUtilities.dp(230), AndroidUtilities.dp(48));
                }
            }
        }

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    toggleEditModel();
                } else if (id == 1) {
                    SharedConfig.appLocked = !SharedConfig.appLocked;
                    SharedConfig.saveConfig();
                    updatePasscodeButton();
                } else if (id == 2) {
                    presentFragment(new ProxyListActivity());
                } else if (id == create_new_chat) {
                    presentFragment(new NewChatActivity(null));
                } else if (id >= 10 && id < 10 + UserConfig.MAX_ACCOUNT_COUNT) {
                    if (getParentActivity() == null) {
                        return;
                    }
                } else if (id == item_start_chat) {
                    presentFragment(new StartChatActivity(null));
                } else if (id == item_start_group) {
                    Bundle args = new Bundle();
                    presentFragment(new CreateGroupActivity(args));
                } else if (id == item_start_channel) {
                    Bundle args = new Bundle();
                    args.putInt("step", 0);
                    presentFragment(new ChannelCreateActivity(args));
                } else if (id == item_add_contact) {
                    presentFragment(new AddContactsActivity());
                } else if (id == item_camera_scan) {
                    presentFragment(new QrScanActivity());
                }else if (id == refresh_line){
                    restartApplication();
                }else if (id == item_server){
                    getServerUrl();
                }
            }
        });
    }

    private void getServerUrl() {
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        showDialog(progressDialog);
        OSSChat.getInstance().sendOSSRequest(new OSSChat.OSSChatCallback() {
            @Override
            public void onSuccess(String url) {
                progressDialog.dismiss();
                Log.d("bond", "客服链接 = " + url);
//                presentFragment(DiscoveryJumpToPage.toPage("联系客服", url));
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                intent.putExtra(android.provider.Browser.EXTRA_CREATE_NEW_TAB, true);
                intent.putExtra(android.provider.Browser.EXTRA_APPLICATION_ID, getParentActivity().getPackageName());
                getParentActivity().startActivity(intent);
            }

            @Override
            public void onFail() {
                progressDialog.dismiss();
                ToastUtils.show("获取客服链接失败");
            }
        });
    }

    private int refreshNum = 0;
    private void restartApplication() {
        refreshNum ++;
        Log.d("bond","点击次数 = " + refreshNum);
        if (refreshNum >= 3){
            refreshNum = 0;
            showReStartTipDialog();
        }else {
            showProgressDialog();
            ThreadUtils.runOnSubThread(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    disDialig();
                }
                disDialig();
            });
            NetWorkManager.getInstance().restartApplication();
        }

    }

    private void showReStartTipDialog() {

        new ReStartTipDialog((FragmentActivity) context, () -> {
            // 重启应用
            ToastUtils.show("重启应用");
            restartApp();

        }).show();

    }

    private void disDialig() {
        AndroidUtilities.runOnUIThread(this::dismissCurrentDialog);
    }

    private void showProgressDialog() {
        AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        showDialog(progressDialog);
    }

    private void restartApp() {

        FragmentActivity activity = (FragmentActivity) getParentActivity(); // Or getActivity() if getParentActivity() isn't a standard method
        if (activity == null) {
            return;
        }

        Context context = activity.getApplicationContext();
        PackageManager packageManager = context.getPackageManager();
        String packageName = context.getPackageName();

        Intent intent = packageManager.getLaunchIntentForPackage(packageName);
        if (intent == null) {
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);

        android.os.Process.killProcess(android.os.Process.myPid());
    }
    boolean isEditModel = false;

    private void initSearchView(FrameLayout containerLayout) {

        searchLayout = new FrameLayout(context);
        containerLayout.addView(searchLayout, LayoutHelper.createFrameWithActionBar(LayoutHelper.MATCH_PARENT, 55));

        searchView = new MrySearchView(context);
        searchView.setHintText(LocaleController.getString("SearchMessageOrUser", R.string.SearchMessageOrUser));
        searchLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 35, Gravity.START, 10, 10, 10, 10));

        searchLayout.setBackgroundColor(Theme.getColor(Theme.key_searchview_solidColor));
        searchView.setEditTextBackground(getParentActivity().getDrawable(R.drawable.shape_edit_bg));

        divider = new View(context);
        divider.setBackground(getResources().getDrawable(R.drawable.header_shadow).mutate());
        containerLayout.addView(divider, LayoutHelper.createFrameWithActionBar(LayoutHelper.MATCH_PARENT, 1));

        searchView.setiSearchViewDelegate(new MrySearchView.ISearchViewDelegate() {
            @Override
            public void onStart(boolean focus) {
                if (focus) {
                    hideTitle();
                } else {
                    showTitle();
                }
                if (contentView != null) {
                    contentView.requestLayout();
                }
            }

            @Override
            public void onSearchExpand() {
//                searchLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                searchLayout.setBackgroundColor(Theme.getColor(Theme.key_searchview_solidColor));
                searching = true;
                if (switchItem != null) {
                    switchItem.setVisibility(View.GONE);
                }

                if (listView != null) {
                    if (searchString != null) {
                        listView.setEmptyView(searchEmptyView);
                        progressView.setVisibility(View.GONE);
                    }
                }
                updatePasscodeButton();
                actionBar.setBackButtonContentDescription(LocaleController.getString("AccDescrGoBack", R.string.AccDescrGoBack));
            }

            @Override
            public boolean canCollapseSearch() {
                if (switchItem != null) {
                    switchItem.setVisibility(View.VISIBLE);
                }

                if (searchString != null) {
                    //finishFragment();
                    return false;
                }
                return true;
            }

            @Override
            public void onSearchCollapse() {
//                searchLayout.setBackgroundColor(Color.TRANSPARENT);
                searchLayout.setBackgroundColor(Theme.getColor(Theme.key_searchview_solidColor));
                searching = false;
                searchWas = false;
                if (listView != null) {
                    listView.setEmptyView(folderId == 0 ? progressView : null);
                    searchEmptyView.setVisibility(View.GONE);

                    if (listView.getAdapter() != dialogsAdapter) {
                        listView.setAdapter(dialogsAdapter);
                        dialogsAdapter.notifyDataSetChanged();
                    }
                }
                if (dialogsSearchAdapter != null) {
                    dialogsSearchAdapter.searchDialogs(null);
                }
                updatePasscodeButton();
                if (menuDrawable != null) {
                    actionBar.setBackButtonContentDescription(LocaleController.getString("AccDescrOpenMenu", R.string.AccDescrOpenMenu));
                }
            }

            @Override
            public void onTextChange(String text) {
                //String text = editText.getText().toString();
                //搜索框中输入搜索字符触发搜索
                if (text.length() != 0 || dialogsSearchAdapter != null && dialogsSearchAdapter.hasRecentRearch()) {
                    searchWas = true;
                    if (dialogsSearchAdapter != null && listView.getAdapter() != dialogsSearchAdapter) {
                        listView.setAdapter(dialogsSearchAdapter);
                        dialogsSearchAdapter.notifyDataSetChanged();
                    }
                    if (searchEmptyView != null && listView.getEmptyView() != searchEmptyView) {
                        progressView.setVisibility(View.GONE);
                        listView.setEmptyView(searchEmptyView);
                    }
                    //searchEmptyView.showProgress();
                    dialogsSearchAdapter.searchDialogs(text);
                }
            }

            @Override
            public void onActionSearch(String trim) {

            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initView(FrameLayout containerLayout) {

        contentView = new ContentView(context);
        containerLayout.addView(contentView, LayoutHelper.createFrameWithActionBar(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        contentView.setBackgroundColor(Color.TRANSPARENT);

        dialogsItemAnimator = new DialogsItemAnimator() {
            @Override
            public void onRemoveFinished(RecyclerView.ViewHolder item) {
                if (dialogRemoveFinished == 2) {
                    dialogRemoveFinished = 1;
                }
            }

            @Override
            public void onAddFinished(RecyclerView.ViewHolder item) {
                if (dialogInsertFinished == 2) {
                    dialogInsertFinished = 1;
                }
            }

            @Override
            public void onChangeFinished(RecyclerView.ViewHolder item, boolean oldItem) {
                if (dialogChangeFinished == 2) {
                    dialogChangeFinished = 1;
                }
            }

            @Override
            protected void onAllAnimationsDone() {
                if (dialogRemoveFinished == 1 || dialogInsertFinished == 1 || dialogChangeFinished == 1) {
                    onDialogAnimationFinished();
                }
            }
        };

        listView = new RecyclerListView(context) {

            private boolean firstLayout = true;
            private boolean ignoreLayout;

            @Override
            protected void dispatchDraw(Canvas canvas) {
                super.dispatchDraw(canvas);
                if (slidingView != null && pacmanAnimation != null) {
                    pacmanAnimation.draw(canvas, slidingView.getTop() + slidingView.getMeasuredHeight() / 2);
                }
            }

            @Override
            public void setAdapter(Adapter adapter) {
                super.setAdapter(adapter);
                firstLayout = true;
            }

            private void checkIfAdapterValid() {
                if (listView != null && dialogsAdapter != null && listView.getAdapter() == dialogsAdapter && lastItemsCount != dialogsAdapter.getItemCount()) {
                    ignoreLayout = true;
                    dialogsAdapter.notifyDataSetChanged();
                    ignoreLayout = false;
                }
            }

            @Override
            public void setPadding(int left, int top, int right, int bottom) {
                super.setPadding(left, top, right, bottom);
                if (searchEmptyView != null) {
                    searchEmptyView.setPadding(left, top, right, bottom);
                }
            }

            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                if (firstLayout && getMessagesController().dialogsLoaded) {
                    if (hasHiddenArchive()) {
                        ignoreLayout = true;
                        layoutManager.scrollToPositionWithOffset(1, AndroidUtilities.dp(55));
                        ignoreLayout = false;
                    }
                    firstLayout = false;
                }
                checkIfAdapterValid();
                super.onMeasure(widthSpec, heightSpec);
            }

            @Override
            protected void onLayout(boolean changed, int l, int t, int r, int b) {
                super.onLayout(changed, l, t, r, b);
                if ((dialogRemoveFinished != 0 || dialogInsertFinished != 0 || dialogChangeFinished != 0) && !dialogsItemAnimator.isRunning()) {
                    onDialogAnimationFinished();
                }
            }

            @Override
            public boolean drawChild(Canvas canvas, View child, long drawingTime) {
//                if (child instanceof FmtDialogCell) {
//                    ((FmtDialogCell) child).drawCheckBox(canvas);
//                }
                return super.drawChild(canvas, child, drawingTime);
            }

            @Override
            public void requestLayout() {
                if (ignoreLayout) {
                    return;
                }
                super.requestLayout();
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                if (waitingForScrollFinished || dialogRemoveFinished != 0 || dialogInsertFinished != 0 || dialogChangeFinished != 0) {
                    return false;
                }
                int action = e.getAction();

                boolean result = super.onTouchEvent(e);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    if (allowScrollToHiddenView) {
                        int currentPosition = layoutManager.findFirstVisibleItemPosition();
                        if (currentPosition == 1) {
                            View view = layoutManager.findViewByPosition(currentPosition);
                            int height = AndroidUtilities.dp(SharedConfig.useThreeLinesLayout ? 77 : 71) / 4 * 3;
                            int diff = view.getTop() + view.getMeasuredHeight();
                            if (view != null) {
                                if (diff < height) {
                                    listView.smoothScrollBy(0, diff + AndroidUtilities.dp(55), CubicBezierInterpolator.EASE_OUT_QUINT);
                                } else {
                                    listView.smoothScrollBy(0, view.getTop() + AndroidUtilities.dp(55), CubicBezierInterpolator.EASE_OUT_QUINT);
                                }
                            }
                        }
                        allowScrollToHiddenView = false;
                    }
                }

                return result;
            }

            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                if (waitingForScrollFinished || dialogRemoveFinished != 0 || dialogInsertFinished != 0 || dialogChangeFinished != 0) {
                    return false;
                }

                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    allowSwipeDuringCurrentTouch = !actionBar.isActionModeShowed();
                    checkIfAdapterValid();
                }

                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    if (isEditModel) {
                        return true;
                    }
                    if (getLongPressCalled()) {
                        return true;
                    }
                }
                return super.onInterceptTouchEvent(e);
            }
        };

        listView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        listView.setItemAnimator(dialogsItemAnimator);
        listView.setVerticalScrollBarEnabled(false);
        listView.setInstantClick(true);
        listView.setTag(4);
        layoutManager = new LinearLayoutManager(context) {
            @Override
            public void smoothScrollToPosition(RecyclerView recyclerView, RecyclerView.State state, int position) {
                if (hasHiddenArchive() && position == 1) {
                    super.smoothScrollToPosition(recyclerView, state, position);
                } else {
                    LinearSmoothScrollerMiddle linearSmoothScroller = new LinearSmoothScrollerMiddle(recyclerView.getContext());
                    linearSmoothScroller.setTargetPosition(position);
                    startSmoothScroll(linearSmoothScroller);
                }
            }

            @Override
            public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
                if (listView.getAdapter() == dialogsAdapter && !allowScrollToHiddenView && folderId == 0 && dy < 0 && getMessagesController().hasHiddenArchive()) {
                    int currentPosition = layoutManager.findFirstVisibleItemPosition();
                    int offset = computeVerticalScrollOffset(state);

                    if (currentPosition == 0) {
                        View view = layoutManager.findViewByPosition(currentPosition);
                        if (view != null && view.getBottom() <= AndroidUtilities.dp(63)) {
                            currentPosition = 1;
                        }
                    }
                    if (currentPosition != 0 && currentPosition != RecyclerView.NO_POSITION) {
                        View view = layoutManager.findViewByPosition(currentPosition);
                        if (view != null) {
                            int dialogHeight = AndroidUtilities.dp(SharedConfig.useThreeLinesLayout ? 77 : 71) + 1;
                            int canScrollDy = -view.getTop() + (currentPosition - 1) * dialogHeight + AndroidUtilities.dp(55);
                            int positiveDy = Math.abs(dy);
                            if (canScrollDy < positiveDy) {
                                totalConsumedAmount += Math.abs(dy);
                                dy = -canScrollDy;
                                if (startedScrollAtTop && totalConsumedAmount >= AndroidUtilities.dp(150)) {
                                    allowScrollToHiddenView = true;
                                    try {
                                        listView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
                                    } catch (Exception ignore) {

                                    }
                                }
                            }
                        }
                    }
                }
                return super.scrollVerticallyBy(dy, recycler, state);
            }
        };

        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);

        listView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                super.getItemOffsets(outRect, view, parent, state);
                int position = parent.getChildAdapterPosition(view);
                if (position == 0) {
                    outRect.top = AndroidUtilities.dp(55);
                }
                RecyclerView.Adapter adapter = parent.getAdapter();
                if (adapter instanceof FmtDialogsAdapter) {
                    if (position == adapter.getItemCount() - 1) {
                        outRect.bottom = AndroidUtilities.dp(10);
                    }
                }
            }
        });

        listView.setLayoutManager(layoutManager);
        listView.setVerticalScrollbarPosition(LocaleController.isRTL ? RecyclerListView.SCROLLBAR_POSITION_LEFT : RecyclerListView.SCROLLBAR_POSITION_RIGHT);

        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                AndroidUtilities.dp(10), 0, AndroidUtilities.dp(10), 0));


        searchEmptyView = new EmptyTextProgressView(context);
        searchEmptyView.setVisibility(View.GONE);
        searchEmptyView.setShowAtCenter(true);
        searchEmptyView.setTopImage(R.drawable.settings_noresults);
        searchEmptyView.setText(LocaleController.getString("SettingsNoResults", R.string.SettingsNoResults));
        contentView.addView(searchEmptyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        progressView = new RadialProgressView(context);
        progressView.setVisibility(View.GONE);
        contentView.addView(progressView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));
    }

    private void initListener() {
        listView.setOnItemClickListener((clickView, position) -> {
            if (listView == null || listView.getAdapter() == null || getParentActivity() == null) {
                return;
            }

            long dialog_id = 0;
            int message_id = 0;
            boolean isGlobalSearch = false;
            RecyclerView.Adapter adapter = listView.getAdapter();
            if (adapter == dialogsAdapter) {
                TLObject object = dialogsAdapter.getItem(position);
                if (object instanceof TLRPC.User) {
                    dialog_id = ((TLRPC.User) object).id;
                } else if (object instanceof TLRPC.Dialog) {
                    TLRPC.Dialog dialog = (TLRPC.Dialog) object;
                    if (dialog instanceof TLRPC.TL_dialogFolder) {
                        if (actionBar.isActionModeShowed()) {
                            return;
                        }
                        TLRPC.TL_dialogFolder dialogFolder = (TLRPC.TL_dialogFolder) dialog;
                        Bundle args = new Bundle();
                        args.putInt("folderId", dialogFolder.folder.id);
                        presentFragment(new DialogsActivity(args));
                        return;
                    }
                    dialog_id = dialog.id;
                    if (isEditModel) {
                        SwipeLayout swipeLayout = (SwipeLayout) clickView;
                        View view = swipeLayout.getMainLayout();
                        showOrUpdateActionMode(dialog, view);
                        return;
                    }

                    if (dialogsType == 9) {
                        getMessagesController().dialogsUnreadOnly.remove(dialog);
                        dialogsAdapter.notifyItemRemoved(position);
                    } else {
                        getMessagesController().dialogsUnreadOnly.remove(dialog);
                    }

                } else if (object instanceof TLRPC.TL_recentMeUrlChat) {
                    dialog_id = -((TLRPC.TL_recentMeUrlChat) object).chat_id;
                } else if (object instanceof TLRPC.TL_recentMeUrlUser) {
                    dialog_id = ((TLRPC.TL_recentMeUrlUser) object).user_id;
                } else if (object instanceof TLRPC.TL_recentMeUrlChatInvite) {
                    TLRPC.TL_recentMeUrlChatInvite chatInvite = (TLRPC.TL_recentMeUrlChatInvite) object;
                    TLRPC.ChatInvite invite = chatInvite.chat_invite;
                    if (invite.chat == null && (!invite.channel || invite.megagroup) || invite.chat != null && (!ChatObject.isChannel(invite.chat) || invite.chat.megagroup)) {
                        String hash = chatInvite.url;
                        int index = hash.indexOf('/');
                        if (index > 0) {
                            hash = hash.substring(index + 1);
                        }
                        showDialog(new JoinGroupAlert(getParentActivity(), invite, hash, getCurrentFragment()));
                        return;
                    } else {
                        if (invite.chat != null) {
                            dialog_id = -invite.chat.id;
                        } else {
                            return;
                        }
                    }
                } else if (object instanceof TLRPC.TL_recentMeUrlStickerSet) {
                    TLRPC.StickerSet stickerSet = ((TLRPC.TL_recentMeUrlStickerSet) object).set.set;
                    TLRPC.TL_inputStickerSetID set = new TLRPC.TL_inputStickerSetID();
                    set.id = stickerSet.id;
                    set.access_hash = stickerSet.access_hash;
                    showDialog(new StickersAlert(getParentActivity(), getCurrentFragment(), set, null, null));
                    return;
                } else if (object instanceof TLRPC.TL_recentMeUrlUnknown) {
                    return;
                } else {
                    return;
                }
            } else if (adapter == dialogsSearchAdapter) {
                Object obj = dialogsSearchAdapter.getItem(position);
                isGlobalSearch = dialogsSearchAdapter.isGlobalSearch(position);
                if (obj instanceof TLRPC.User) {
                    dialog_id = ((TLRPC.User) obj).id;
                    searchDialogId = dialog_id;
                    searchObject = (TLRPC.User) obj;
                } else if (obj instanceof TLRPC.Chat) {
                    dialog_id = -((TLRPC.Chat) obj).id;
                    searchDialogId = dialog_id;
                    searchObject = (TLRPC.Chat) obj;
                } else if (obj instanceof TLRPC.EncryptedChat) {
                    dialog_id = ((long) ((TLRPC.EncryptedChat) obj).id) << 32;
                    searchDialogId = dialog_id;
                    searchObject = (TLRPC.EncryptedChat) obj;
                } else if (obj instanceof MessageObject) {
                    MessageObject messageObject = (MessageObject) obj;
                    dialog_id = messageObject.getDialogId();
                    message_id = messageObject.getId();
                    dialogsSearchAdapter.addHashtagsFromMessage(dialogsSearchAdapter.getLastSearchString());
                } else if (obj instanceof String) {
                    String str = (String) obj;
                    if (dialogsSearchAdapter.isHashtagSearch()) {
                        //actionBar.openSearchField(str, false);
                        searchView.openSearchField(str);
                    } else if (!str.equals("section")) {
                        NewContactActivity activity = new NewContactActivity();
                        activity.setInitialPhoneNumber(str);
                        presentFragment(activity);
                    }
                }
            }

            if (dialog_id == 0) {
                return;
            }

            Bundle args = new Bundle();
            int lower_part = (int) dialog_id;
            int high_id = (int) (dialog_id >> 32);
            if (lower_part != 0) {
                if (lower_part > 0) {
                    args.putInt("user_id", lower_part);
                    if (searching || searchWas) {
                        TLRPC.User user = getMessagesController().getUser(lower_part);
                        if (!user.contact && !user.bot && !getMessagesController().isSupportUser(user)) {
                            presentFragment(new AddContactsInfoActivity(null, user));
                            return;
                        }
                    }
                } else if (lower_part < 0) {
                    if (message_id != 0) {
                        TLRPC.Chat chat = getMessagesController().getChat(-lower_part);
                        if (chat != null && chat.migrated_to != null) {
                            args.putInt("migrated_to", lower_part);
                            lower_part = -chat.migrated_to.channel_id;
                        }
                    }
                    args.putInt("chat_id", -lower_part);
                }
            } else {
                args.putInt("enc_id", high_id);
            }
            if (message_id != 0) {
                args.putInt("message_id", message_id);
            } else if (!isGlobalSearch) {
                closeSearch();
            } else {
                if (searchObject != null) {
                    dialogsSearchAdapter.putRecentSearch(searchDialogId, searchObject);
                    searchObject = null;
                }
            }
            if (AndroidUtilities.isTablet()) {
                if (openedDialogId == dialog_id && adapter != dialogsSearchAdapter) {
                    return;
                }
                if (dialogsAdapter != null) {
                    dialogsAdapter.setOpenedDialogId(openedDialogId = dialog_id);
                    updateVisibleRows(MessagesController.UPDATE_MASK_SELECT_DIALOG);
                }
            }
            if (searchString != null) {
                if (getMessagesController().checkCanOpenChat(args, getCurrentFragment())) {
                    getNotificationCenter().postNotificationName(NotificationCenter.closeChats);
                    presentFragment(new ChatActivity(args));
                }
            } else {
                if (getMessagesController().checkCanOpenChat(args, getCurrentFragment())) {
                    presentFragment(new ChatActivity(args));
                }
            }
        });

        listView.setOnItemLongClickListener(new RecyclerListView.OnItemLongClickListenerExtended() {
            @Override
            public boolean onItemClick(View clickView, int position, float x, float y) {
                if (getParentActivity() == null || isEditModel) {
                    return false;
                }

                RecyclerView.Adapter adapter = listView.getAdapter();
                if (adapter == dialogsSearchAdapter) {
                    return false;
                }

                final TLRPC.Dialog dialog;
                ArrayList<TLRPC.Dialog> dialogs = getDialogsArray(currentAccount, dialogsType, folderId, dialogsListFrozen);
                position = dialogsAdapter.fixPosition(position);
                if (position < 0 || position >= dialogs.size()) {
                    return false;
                }
                dialog = dialogs.get(position);

                if (dialog instanceof TLRPC.TL_dialogFolder) {
                    return false;
                }

                SwipeLayout swipeLayout = (SwipeLayout) clickView;
                View view = swipeLayout.getMainLayout();
                if (!AndroidUtilities.isTablet() && view instanceof FmtDialogCell) {
                    FmtDialogCell cell = (FmtDialogCell) view;
                    long dialog_id = cell.getDialogId();
                    Bundle args = new Bundle();
                    int lower_part = (int) dialog_id;
                    int high_id = (int) (dialog_id >> 32);
                    int message_id = cell.getMessageId();
                    if (lower_part != 0) {
                        if (lower_part > 0) {
                            args.putInt("user_id", lower_part);
                        } else if (lower_part < 0) {
                            if (message_id != 0) {
                                TLRPC.Chat chat = getMessagesController().getChat(-lower_part);
                                if (chat != null && chat.migrated_to != null) {
                                    args.putInt("migrated_to", lower_part);
                                    lower_part = -chat.migrated_to.channel_id;
                                }
                            }
                            args.putInt("chat_id", -lower_part);
                        }
                    } else {
                        return false;
                    }

                    if (message_id != 0) {
                        args.putInt("message_id", message_id);
                    }
                    if (searchString != null) {
                        if (getMessagesController().checkCanOpenChat(args, getCurrentFragment())) {
                            getNotificationCenter().postNotificationName(NotificationCenter.closeChats);
                            presentFragmentAsPreview(new ChatActivity(args));
                        }
                    } else {
                        if (getMessagesController().checkCanOpenChat(args, getCurrentFragment())) {
                            presentFragmentAsPreview(new ChatActivity(args));
                        }
                    }
                }

                return true;
            }

            @Override
            public void onLongClickRelease() {
                finishPreviewFragment();
            }

            @Override
            public void onMove(float dx, float dy) {
                movePreviewFragment(dy);
            }

        });

        listView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    if (searching && searchWas) {
                        AndroidUtilities.hideKeyboard(getParentActivity().getCurrentFocus());
                    }
                }
                if (waitingForScrollFinished && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    waitingForScrollFinished = false;
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                int firstVisibleItem = layoutManager.findFirstVisibleItemPosition();
                int visibleItemCount = Math.abs(layoutManager.findLastVisibleItemPosition() - firstVisibleItem) + 1;
                int totalItemCount = recyclerView.getAdapter().getItemCount();
                dialogsItemAnimator.onListScroll(-dy);

                if (searching && searchWas) {
                    if (visibleItemCount > 0 && layoutManager.findLastVisibleItemPosition() == totalItemCount - 1 && !dialogsSearchAdapter.isMessagesSearchEndReached()) {
                        dialogsSearchAdapter.loadMoreSearchMessages();
                    }
                    return;
                }
                if (visibleItemCount > 0) {
                    if (layoutManager.findLastVisibleItemPosition() >= getDialogsArray(currentAccount, dialogsType, folderId, dialogsListFrozen).size() - 10) {
                        boolean fromCache = !getMessagesController().isDialogsEndReached(folderId);
                        if (fromCache || !getMessagesController().isServerDialogsEndReached(folderId)) {
                            AndroidUtilities.runOnUIThread(() -> getMessagesController().loadDialogs(folderId, -1, 100, fromCache));
                        }
                    }
                }


                boolean hasHiddenArchive = hasHiddenArchive();
                int off = recyclerView.computeVerticalScrollOffset();

                divider.setVisibility((off > AndroidUtilities.dp(55f)) ? View.VISIBLE : View.GONE);
                if (off >= 0) {
                    if (hasHiddenArchive && firstVisibleItem != 1) {
                        int m = off - AndroidUtilities.dp(55);
                        if (m >= 0) {
                            searchLayout.setScrollY(Math.min(m, AndroidUtilities.dp(55f)));
                        } else {
                            searchLayout.setScrollY(0);
                        }
                    } else {
                        searchLayout.setScrollY(Math.min(off, AndroidUtilities.dp(55f)));
                    }

                }
            }
        });

        notificationsSettingsSP = MessagesController.getNotificationsSettings(currentAccount);
        notificationsSettingsSP.registerOnSharedPreferenceChangeListener(this::onSharedPreferenceChanged);
    }

    private void initData() {
        if (searchString == null) {
            dialogsAdapter = new FmtDialogsAdapter(context, dialogsType, folderId) {
                @Override
                public void notifyDataSetChanged() {
                    lastItemsCount = getItemCount();
                    super.notifyDataSetChanged();
                }
            };
            dialogsAdapter.setDelegate(new FmtDialogsAdapter.FmtDialogDelegate() {
                @Override
                public void onItemMenuClick(boolean left, int index, long dialog_id, int i) {
                    performMenuClick(left, index, dialog_id, i);
                }
            });


            if (AndroidUtilities.isTablet() && openedDialogId != 0) {
                dialogsAdapter.setOpenedDialogId(openedDialogId);
            }
            listView.setAdapter(dialogsAdapter);
        }

        int type = 1;
        if (searchString != null) {
            type = 2;
        }

        dialogsSearchAdapter = new DialogsSearchAdapter(context, type, 0, AndroidUtilities.dp(20));
        dialogsSearchAdapter.setDelegate(new DialogsSearchAdapter.DialogsSearchAdapterDelegate() {
            @Override
            public void searchStateChanged(boolean search) {
                if (searching && searchWas && searchEmptyView != null) {
                    if (search) {
                        searchEmptyView.showProgress();
                    } else {
                        searchEmptyView.showTextView();
                    }
                }
            }

            @Override
            public void didPressedOnSubDialog(long did) {
                int lower_id = (int) did;
                Bundle args = new Bundle();
                if (lower_id > 0) {
                    args.putInt("user_id", lower_id);
                } else {
                    args.putInt("chat_id", -lower_id);
                }
                closeSearch();
                if (AndroidUtilities.isTablet()) {
                    if (dialogsAdapter != null) {
                        dialogsAdapter.setOpenedDialogId(openedDialogId = did);
                        updateVisibleRows(MessagesController.UPDATE_MASK_SELECT_DIALOG);
                    }
                }
                if (searchString != null) {
                    if (getMessagesController().checkCanOpenChat(args, getCurrentFragment())) {
                        getNotificationCenter().postNotificationName(NotificationCenter.closeChats);
                        presentFragment(new ChatActivity(args));
                    }
                } else {

                    TLRPC.User user = getMessagesController().getUser(lower_id);
                    if (user != null && !user.contact && !user.bot && !getMessagesController().isSupportUser(user)) {
                        presentFragment(new AddContactsInfoActivity(null, user));
                        return;
                    }

                    if (getMessagesController().checkCanOpenChat(args, getCurrentFragment())) {
                        presentFragment(new ChatActivity(args));
                    }
                }
            }

            @Override
            public void needRemoveHint(final int did) {
                if (getParentActivity() == null) {
                    return;
                }
                TLRPC.User user = getMessagesController().getUser(did);
                if (user == null) {
                    return;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle(LocaleController.getString("ChatHintsDeleteAlertTitle", R.string.ChatHintsDeleteAlertTitle));
                builder.setMessage(AndroidUtilities.replaceTags(LocaleController.formatString("ChatHintsDeleteAlert", R.string.ChatHintsDeleteAlert, ContactsController.formatName(user.first_name, user.last_name))));
                builder.setPositiveButton(LocaleController.getString("StickersRemove", R.string.StickersRemove), (dialogInterface, i) -> getMediaDataController().removePeer(did));
                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                AlertDialog dialog = builder.create();
                showDialog(dialog);
                TextView button = (TextView) dialog.getButton(DialogInterface.BUTTON_POSITIVE);
                if (button != null) {
                    button.setTextColor(Theme.getColor(Theme.key_dialogTextRed2));
                }
            }

            @Override
            public void needClearList() {
                AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                builder.setTitle(LocaleController.getString("ClearSearchAlertTitle", R.string.ClearSearchAlertTitle));
                builder.setMessage(LocaleController.getString("ClearSearchAlert", R.string.ClearSearchAlert));
                builder.setPositiveButton(LocaleController.getString("ClearButton", R.string.ClearButton).toUpperCase(), (dialogInterface, i) -> {
                    if (dialogsSearchAdapter.isRecentSearchDisplayed()) {
                        dialogsSearchAdapter.clearRecentSearch();
                    } else {
                        dialogsSearchAdapter.clearRecentHashtags();
                    }
                });
                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                AlertDialog dialog = builder.create();
                showDialog(dialog);
                TextView button = (TextView) dialog.getButton(DialogInterface.BUTTON_POSITIVE);
                if (button != null) {
                    button.setTextColor(Theme.getColor(Theme.key_dialogTextRed2));
                }
            }
        });

        listView.setEmptyView(folderId == 0 ? progressView : null);
        if (searchString != null) {
            //actionBar.openSearchField(searchString, false);
            searchView.openSearchField(searchString);
        }


        for (int a = 0; a < 2; a++) {
            undoView[a] = new UndoView(context) {
                @Override
                public void setTranslationY(float translationY) {
                    super.setTranslationY(translationY);
                    if (this == undoView[0] && undoView[1].getVisibility() != VISIBLE) {
                        float diff = getMeasuredHeight() + AndroidUtilities.dp(8) - translationY;

                    }
                }

                @Override
                protected boolean canUndo() {
                    return !dialogsItemAnimator.isRunning();
                }
            };
            contentView.addView(undoView[a], LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM | Gravity.LEFT, 8, 0, 8, 8));
        }

        if (folderId != 0) {
            actionBar.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultArchived));
            listView.setGlowColor(Theme.getColor(Theme.key_actionBarDefaultArchived));
            actionBar.setTitleColor(Theme.getColor(Theme.key_actionBarDefaultArchivedTitle));
            actionBar.setItemsColor(Theme.getColor(Theme.key_actionBarDefaultArchivedIcon), false);
            actionBar.setItemsBackgroundColor(Theme.getColor(Theme.key_actionBarDefaultArchivedSelector), false);
            actionBar.setSearchTextColor(Theme.getColor(Theme.key_actionBarDefaultArchivedSearch), false);
            actionBar.setSearchTextColor(Theme.getColor(Theme.key_actionBarDefaultArchivedSearchPlaceholder), true);
        }

    }

    private void hideTitle() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(containerLayout, "translationY", 0, -ActionBar.getCurrentActionBarHeight());
        animator.setDuration(300);
        animator.start();
        actionBar.setVisibility(View.INVISIBLE);
    }

    private void showTitle() {
        ObjectAnimator animator = ObjectAnimator.ofFloat(containerLayout, "translationY", -ActionBar.getCurrentActionBarHeight(), 0);
        animator.start();
        actionBar.setVisibility(View.VISIBLE);
    }

    public NotificationCenter getNotificationCenter() {
        return getAccountInstance().getNotificationCenter();
    }

    private boolean waitingForDialogsAnimationEnd() {
        return dialogsItemAnimator.isRunning() || dialogRemoveFinished != 0 || dialogInsertFinished != 0 || dialogChangeFinished != 0;
    }

    protected RecyclerListView getListView() {
        return listView;
    }

    private UndoView getUndoView() {
        if (undoView[0].getVisibility() == View.VISIBLE) {
            UndoView old = undoView[0];
            undoView[0] = undoView[1];
            undoView[1] = old;
            old.hide(true, 2);
            //ContentView contentView = (ContentView) fragmentView;
            if (undoView[0].getParent() != null) {
                ((ViewGroup) undoView[0].getParent()).removeView(undoView[0]);
            }
            contentView.addView(undoView[0]);
        }
        return undoView[0];
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.dialogsNeedReload) {
            if (dialogsListFrozen) {
                return;
            }
            //checkUnreadCount(true);
            if (dialogsAdapter != null) {
                if (dialogsAdapter.isDataSetChanged() || args.length > 0) {
                    dialogsAdapter.notifyDataSetChanged();
                } else {
                    updateVisibleRows(MessagesController.UPDATE_MASK_NEW_MESSAGE);
                }
            }
            if (listView != null) {
                try {
                    if (listView.getAdapter() == dialogsAdapter) {
                        searchEmptyView.setVisibility(View.GONE);
                        listView.setEmptyView(folderId == 0 ? progressView : null);
                    } else {
                        if (searching && searchWas) {
                            listView.setEmptyView(searchEmptyView);
                        } else {
                            searchEmptyView.setVisibility(View.GONE);
                            listView.setEmptyView(null);
                        }
                        progressView.setVisibility(View.GONE);
                    }
                } catch (Exception e) {
                    FileLog.e(e);
                }
            }

            if (delegate != null) {
                delegate.changeUnreadCount(getUnreadCount());
            }

        } else if (id == NotificationCenter.emojiDidLoad) {
            updateVisibleRows(0);
        } else if (id == NotificationCenter.closeSearchByActiveAction) {
            if (actionBar != null) {
                //                actionBar.closeSearchField();
                searchView.closeSearchField();
            }
        } else if (id == NotificationCenter.updateInterfaces) {
            Integer mask = (Integer) args[0];
            updateVisibleRows(mask);
            if (delegate != null) {
                delegate.changeUnreadCount(getUnreadCount());
            }

        } else if (id == NotificationCenter.appDidLogout) {
            dialogsLoaded[currentAccount] = false;
        } else if (id == NotificationCenter.encryptedChatUpdated) {
            updateVisibleRows(0);
        } else if (id == NotificationCenter.contactsDidLoad) {
            if (dialogsListFrozen) {
                return;
            }
            if (getMessagesController().getDialogs(folderId).isEmpty()) {
                if (dialogsAdapter != null) {
                    dialogsAdapter.notifyDataSetChanged();
                }
            } else {
                updateVisibleRows(0);
            }
        } else if (id == NotificationCenter.openedChatChanged) {
            if (AndroidUtilities.isTablet()) {
                boolean close = (Boolean) args[1];
                long dialog_id = (Long) args[0];
                if (close) {
                    if (dialog_id == openedDialogId) {
                        openedDialogId = 0;
                    }
                } else {
                    openedDialogId = dialog_id;
                }
                if (dialogsAdapter != null) {
                    dialogsAdapter.setOpenedDialogId(openedDialogId);
                }
                updateVisibleRows(MessagesController.UPDATE_MASK_SELECT_DIALOG);
            }
        } else if (id == NotificationCenter.notificationsSettingsUpdated) {
            updateVisibleRows(0);
            if (delegate != null) {
                delegate.changeUnreadCount(getUnreadCount());
            }
        } else if (id == NotificationCenter.messageReceivedByAck || id == NotificationCenter.messageReceivedByServer || id == NotificationCenter.messageSendError) {
            updateVisibleRows(MessagesController.UPDATE_MASK_SEND_STATE);
        } else if (id == NotificationCenter.didSetPasscode) {
            updatePasscodeButton();
        } else if (id == NotificationCenter.needReloadRecentDialogsSearch) {
            if (dialogsSearchAdapter != null) {
                dialogsSearchAdapter.loadRecentSearch();
            }
        } else if (id == NotificationCenter.replyMessagesDidLoad) {
            updateVisibleRows(MessagesController.UPDATE_MASK_MESSAGE_TEXT);
        } else if (id == NotificationCenter.reloadHints) {
            if (dialogsSearchAdapter != null) {
                dialogsSearchAdapter.notifyDataSetChanged();
            }
        } else if (id == NotificationCenter.didUpdateConnectionState) {
            int state = AccountInstance.getInstance(account).getConnectionsManager().getConnectionState();
            if (currentConnectionState != state) {
                currentConnectionState = state;
            }
        } else if (id == NotificationCenter.dialogsUnreadCounterChanged) {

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
                MessagesController.getInstance(currentAccount).checkIfFolderEmpty(folderId);
            };
            if (undoView[0] != null) {
                getUndoView().showWithAction(dialogId, UndoView.ACTION_DELETE, deleteRunnable);
            } else {
                deleteRunnable.run();
            }
        } else if (id == NotificationCenter.folderBecomeEmpty) {
            int fid = (Integer) args[0];
            if (folderId == fid && folderId != 0) {
                //finishFragment();
            }
        } else if (id == NotificationCenter.pushRemoteOpenChat) {
            if (getActivity() == null) {
                new Thread(() -> {
                    while (true) {
                        if (getActivity() != null) {
                            AndroidUtilities.runOnUIThread(() -> jumpToChatWindow(Integer.parseInt(String.valueOf(args[0]))));
                            break;
                        }
                        try {
                            Thread.sleep(50);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                    }
                }).start();
            } else {
                jumpToChatWindow(Integer.parseInt(String.valueOf(args[0])));
            }

        }
    }

    private void jumpToChatWindow(int dialog_id) {
        Bundle args = new Bundle();
        int lower_part = (int) dialog_id;
        int high_id = (int) (dialog_id >> 32);
        if (lower_part != 0) {
            if (lower_part > 0) {
                args.putInt("user_id", lower_part);
            } else if (lower_part < 0) {
                args.putInt("chat_id", -lower_part);
            }
        } else {
            args.putInt("enc_id", high_id);
        }
        if (getMessagesController().checkCanOpenChat(args, getCurrentFragment())) {
            presentFragment(new ChatActivity(args));
        }
    }

    private void setDialogsListFrozen(boolean frozen) {
        if (dialogsListFrozen == frozen) {
            return;
        }
        if (frozen) {
            frozenDialogsList = new ArrayList<>(getDialogsArray(currentAccount, dialogsType, folderId, false));
        } else {
            frozenDialogsList = null;
        }
        dialogsListFrozen = frozen;
        dialogsAdapter.setDialogsListFrozen(frozen);
        if (!frozen) {
            dialogsAdapter.notifyDataSetChanged();
        }
    }

    private int getUnreadCount() {
        int count = 0;
        //全局未读数是否统计
        ArrayList<TLRPC.Dialog> dialogsArray = getDialogsArray(currentAccount, dialogsType, folderId, false);
        if (dialogsArray == null) {
            return 0;
        }
        NotificationsController controller = getNotificationsController();
        for (TLRPC.Dialog dialog : dialogsArray) {
            //判断关闭通知的聊天是否在统计范围之内
            if (controller.showBadgeNumber) {
                if (controller.showBadgeMessages) {
                    if (!controller.showBadgeMuted) {
                        if (dialog.notify_settings != null && (dialog.notify_settings.silent || dialog.notify_settings.mute_until > getConnectionsManager().getCurrentTime())) {
                            continue;
                        }
                    }
                    count += dialog.unread_count;
                } else {
                    if (!controller.showBadgeMuted) {
                        if (dialog.notify_settings != null && (dialog.notify_settings.silent || dialog.notify_settings.mute_until > getConnectionsManager().getCurrentTime())) {
                            continue;
                        }
                    }
                    if (dialog.unread_count != 0) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    /*public static ArrayList<TLRPC.Dialog> getDialogsArray(int currentAccount, int folderId, boolean frozen) {
        if (frozen && frozenDialogsList != null) {
            return frozenDialogsList;
        }
        MessagesController messagesController = AccountInstance.getInstance(currentAccount).getMessagesController();
        return messagesController.getDialogs(folderId);
    }*/

    public static ArrayList<TLRPC.Dialog> getDialogsArray(int currentAccount, int dialogsType, int folderId, boolean frozen) {
        if (frozen && frozenDialogsList != null) {
            return frozenDialogsList;
        }
        MessagesController messagesController = AccountInstance.getInstance(currentAccount).getMessagesController();
        if (dialogsType == 0) {
            return messagesController.getDialogs(folderId);
        } else if (dialogsType == 1) {
            return messagesController.dialogsServerOnly;
        } else if (dialogsType == 2) {
            return messagesController.dialogsCanAddUsers;
        } else if (dialogsType == 3) {
            return messagesController.dialogsForward;
        } else if (dialogsType == 4) {
            return messagesController.dialogsUsersOnly;
        } else if (dialogsType == 5) {
            return messagesController.dialogsChannelsOnly;
        } else if (dialogsType == 6) {
            return messagesController.dialogsGroupsOnly;
        } else if (dialogsType == 9) {
            return messagesController.dialogsUnreadOnly;
        } else if (dialogsType == 7) {
            ArrayList<TLRPC.Dialog> dialogs = new ArrayList<>();
            for (TLRPC.Dialog dialog : messagesController.dialogsForward) {
                long dialogId = dialog.id;
                if (dialogId != 0) {
                    int lower_id = (int) dialogId;
                    if (lower_id != 0) {
                        dialogs.add(dialog);
                    }
                }
            }
            return dialogs;
        } else if (dialogsType == 8) {
            ArrayList<TLRPC.Dialog> dialogs = new ArrayList<>();
            ArrayList<TLRPC.Dialog> dialogsTemp = messagesController.getDialogs(folderId);
            for (TLRPC.Dialog dialog : dialogsTemp) {
                if (dialog.unread_mentions_count != 0 || dialog.unread_count != 0) {
                    dialogs.add(dialog);
                }
            }
            return dialogs;
        }
        return null;
    }


    public void setSideMenu(RecyclerView recyclerView) {
        sideMenu = recyclerView;
        sideMenu.setBackgroundColor(Theme.getColor(Theme.key_chats_menuBackground));
        sideMenu.setGlowColor(Theme.getColor(Theme.key_chats_menuBackground));
    }

    private void updatePasscodeButton() {
        if (passcodeItem == null) {
            return;
        }
        if (SharedConfig.passcodeHash.length() != 0 && !searching) {
            passcodeItem.setVisibility(View.VISIBLE);
            if (SharedConfig.appLocked) {
                passcodeItem.setIcon(R.drawable.lock_close);
                passcodeItem.setContentDescription(LocaleController.getString("AccDescrPasscodeUnlock", R.string.AccDescrPasscodeUnlock));
            } else {
                passcodeItem.setIcon(R.drawable.lock_open);
                passcodeItem.setContentDescription(LocaleController.getString("AccDescrPasscodeLock", R.string.AccDescrPasscodeLock));
            }
        } else {
            passcodeItem.setVisibility(View.GONE);
        }
    }

    private void updateDialogIndices() {
        if (listView == null || listView.getAdapter() != dialogsAdapter) {
            return;
        }
        ArrayList<TLRPC.Dialog> dialogs = getDialogsArray(currentAccount, dialogsType, folderId, false);
        int count = listView.getChildCount();
        for (int a = 0; a < count; a++) {
            View child = listView.getChildAt(a);
            if (child instanceof SwipeLayout) {
                SwipeLayout swipeLayout = (SwipeLayout) child;
                FmtDialogCell dialogCell = (FmtDialogCell) swipeLayout.getMainLayout();
                TLRPC.Dialog dialog = getMessagesController().dialogs_dict.get(dialogCell.getDialogId());
                if (dialog == null) {
                    continue;
                }
                int index = dialogs.indexOf(dialog);
                if (index < 0) {
                    continue;
                }
                dialogCell.setDialogIndex(index);
            }
        }
    }

    private void updateSwipeLayout(SwipeLayout swipeLayout, long dialog_id) {
        TLRPC.Dialog dialog = getMessagesController().dialogs_dict.get(dialog_id);
        if (dialog != null && !(dialog instanceof TLRPC.TL_dialogFolder)) {
            swipeLayout.setTextAtIndex(true, 1, dialog.pinned ? LocaleController.getString(R.string.UnpinFromTop) : LocaleController.getString(R.string.PinToTop));
            swipeLayout.setIconAtIndex(true, 1, dialog.pinned ? R.drawable.msg_unpin : R.drawable.msg_pin);
            swipeLayout.setbackgroudAtIndex(true, 1, Theme.getColor(Theme.key_accentSuccess));
            final boolean isDialogMuted = MessagesController.getInstance(UserConfig.selectedAccount).isDialogMuted(dialog.id);
            swipeLayout.setTextAtIndex(false, 0, isDialogMuted ? LocaleController.getString(R.string.ChatsUnmute) : LocaleController.getString(R.string.ChatsMute));
            swipeLayout.setIconAtIndex(false, 0, isDialogMuted ? R.drawable.msg_unmute : R.drawable.msg_mute);
            swipeLayout.setbackgroudAtIndex(false, 0, Theme.getColor(Theme.key_accentOrange));
        }
    }

    private void updateVisibleRows(int mask) {
        if (listView == null || dialogsListFrozen) {
            return;
        }
        int count = listView.getChildCount();
        for (int a = 0; a < count; a++) {
            View child = listView.getChildAt(a);
            if (child instanceof SwipeLayout) {


                if (listView.getAdapter() != dialogsSearchAdapter) {
                    SwipeLayout swipeLayout = (SwipeLayout) child;
                    FmtDialogCell cell = (FmtDialogCell) swipeLayout.getMainLayout();

                    if ((mask & MessagesController.UPDATE_MASK_REORDER) != 0) {
                        cell.onReorderStateChanged(actionBar.isActionModeShowed(), true);
                    }
                    if ((mask & MessagesController.UPDATE_MASK_CHECK) != 0) {
                        cell.setChecked(false, (mask & MessagesController.UPDATE_MASK_CHAT) != 0);
                    } else {
                        if ((mask & MessagesController.UPDATE_MASK_NEW_MESSAGE) != 0) {
                            cell.checkCurrentDialogIndex(dialogsListFrozen);
                            if (AndroidUtilities.isTablet()) {
                                cell.setDialogSelected(cell.getDialogId() == openedDialogId);
                            }
                            updateSwipeLayout(swipeLayout, cell.getDialogId());
                        } else if ((mask & MessagesController.UPDATE_MASK_SELECT_DIALOG) != 0) {
                            if (AndroidUtilities.isTablet()) {
                                cell.setDialogSelected(cell.getDialogId() == openedDialogId);
                            }
                        } else {
                            cell.update(mask);
                            updateSwipeLayout(swipeLayout, cell.getDialogId());
                        }
                        ArrayList<Long> selectedDialogs = dialogsAdapter.getSelectedDialogs();
                        if (selectedDialogs != null) {
                            cell.setChecked(selectedDialogs.contains(cell.getDialogId()), false);
                        }
                    }
                }
            } else if (child instanceof UserCell) {
                ((UserCell) child).update(mask);
            } else if (child instanceof ProfileSearchCell) {
                ((ProfileSearchCell) child).update(mask);
            } else if (child instanceof RecyclerListView) {
                RecyclerListView innerListView = (RecyclerListView) child;
                int count2 = innerListView.getChildCount();
                for (int b = 0; b < count2; b++) {
                    View child2 = innerListView.getChildAt(b);
                    if (child2 instanceof HintDialogCell) {
                        ((HintDialogCell) child2).update(mask);
                    }
                }
            }
        }
    }

    private boolean hasHiddenArchive() {
        return listView.getAdapter() == dialogsAdapter && folderId == 0 && getMessagesController().hasHiddenArchive();
    }

    public void setSearchString(String string) {
        searchString = string;
    }

    private void onDialogAnimationFinished() {
        dialogRemoveFinished = 0;
        dialogInsertFinished = 0;
        dialogChangeFinished = 0;
        AndroidUtilities.runOnUIThread(() -> {
            if (folderId != 0 && frozenDialogsList.isEmpty()) {
                listView.setEmptyView(null);
                progressView.setVisibility(View.INVISIBLE);
                // finishFragment();
            }
            setDialogsListFrozen(false);
            updateDialogIndices();
        });
    }

    private boolean validateSlowModeDialog(long dialogId) {
        if (messagesCount <= 1 && (commentView == null || commentView.getVisibility() != View.VISIBLE || TextUtils.isEmpty(commentView.getFieldText()))) {
            return true;
        }
        int lowerId = (int) dialogId;
        if (lowerId >= 0) {
            return true;
        }
        TLRPC.Chat chat = getMessagesController().getChat(-lowerId);
        if (chat != null && !ChatObject.hasAdminRights(chat) && chat.slowmode_enabled) {
            AlertsCreator.showSimpleAlert(getCurrentFragment(), LocaleController.getString("Slowmode", R.string.Slowmode), LocaleController.getString("SlowmodeSendError", R.string.SlowmodeSendError));
            return false;
        }
        return true;
    }

    public void movePreviewFragment(float dy) {
        parentLayout.movePreviewFragment(dy);
    }

    public void finishPreviewFragment() {
        parentLayout.finishPreviewFragment();
    }

    public boolean presentFragmentAsPreview(BaseFragment fragment) {
        return parentLayout != null && parentLayout.presentFragmentAsPreview(fragment);
    }

    /**
     * item 侧滑子菜单点击处理
     *
     * @param left      是否左侧菜单
     * @param index     从左至右 0 ~
     * @param dialog_id 当前view承载的dialog内容
     * @param position  当前点击的item的位置
     * @date 2019/12/18 2:04
     */
    private void performMenuClick(boolean left, int index, long dialog_id, int position) {
        if (getParentActivity() == null) {
            return;
        }

        if (left) {
            if (index == 0) {
                TLRPC.Dialog dialog = (TLRPC.Dialog) dialogsAdapter.getItem(position);
                TLRPC.Dialog dialogTemp = getMessagesController().dialogs_dict.get(dialog_id);
                View view = layoutManager.findViewByPosition(position);
                if (view instanceof SwipeLayout) {
                    SwipeLayout swipeLayout = (SwipeLayout) view;
                    boolean hasUnread = dialog.unread_count != 0 || dialog.unread_mark;
                    String text = !hasUnread ? LocaleController.getString("MarkAsRead", R.string.MarkAsRead) : LocaleController.getString("MarkAsUnread", R.string.MarkAsUnread);
                    int icon = !hasUnread ? R.drawable.msg_markread : R.drawable.msg_markunread;
                    swipeLayout.setTextAtIndex(left, index, text);
                    swipeLayout.setIconAtIndex(left, index, icon);
                    swipeLayout.setbackgroudAtIndex(left, index, !hasUnread ? Theme.getColor(Theme.key_accentBlue) : Theme.getColor(Theme.key_neutralWeak));
                    swipeLayout.setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true);
                }
                if (dialog.unread_count != 0 || dialog.unread_mark) {
                    getMessagesController().markMentionsAsRead(dialog.id);
                    getMessagesController().markDialogAsRead(dialog.id, dialog.top_message, dialog.top_message, dialog.last_message_date, false, 0, true, 0);
                } else {
                    getMessagesController().markDialogAsUnread(dialog.id, null, 0);
                }
            } else if (index == 1) {
                View view = layoutManager.findViewByPosition(position);
                SwipeLayout swipeLayout = (SwipeLayout) view;


                boolean scrollToTop = false;
                TLRPC.Dialog dialog = (TLRPC.Dialog) dialogsAdapter.getItem(position);

                if (!dialog.pinned) {
                    int pinnedCount = 0;
                    int pinnedSecretCount = 0;

                    int newPinnedCount = 0;
                    int newPinnedSecretCount = 0;
                    ArrayList<TLRPC.Dialog> dialogs = getMessagesController().getDialogs(folderId);
                    for (int a = 0, N = dialogs.size(); a < N; a++) {
                        TLRPC.Dialog itemDialog = dialogs.get(a);
                        if (itemDialog instanceof TLRPC.TL_dialogFolder) {
                            continue;
                        }
                        int lower_id = (int) dialog.id;
                        if (itemDialog.pinned) {
                            if (lower_id == 0) {
                                pinnedSecretCount++;
                            } else {
                                pinnedCount++;
                            }
                        } else {
                            break;
                        }
                    }
                    int lower_id = (int) dialog.id;
                    if (lower_id == 0) {
                        newPinnedSecretCount++;
                    } else {
                        newPinnedCount++;
                    }

                    int maxPinnedCount;
                    if (folderId != 0) {
                        maxPinnedCount = getMessagesController().maxFolderPinnedDialogsCount;
                    } else {
                        maxPinnedCount = getMessagesController().maxPinnedDialogsCount;
                    }
                    if (newPinnedSecretCount + pinnedSecretCount > maxPinnedCount || newPinnedCount + pinnedCount > maxPinnedCount) {
                        AlertsCreator.showSimpleAlert(getCurrentFragment(), LocaleController.formatString("PinToTopLimitReached", R.string.PinToTopLimitReached, LocaleController.formatPluralString("Chats", maxPinnedCount)));
                        AndroidUtilities.shakeView(pinItem, 2, 0);
                        Vibrator v = (Vibrator) getParentActivity().getSystemService(Context.VIBRATOR_SERVICE);
                        if (v != null) {
                            v.vibrate(200);
                        }
                        return;
                    }
                }

                if (!dialog.pinned) {
                    if (getMessagesController().pinDialog(dialog.id, true, null, -1)) {
                        //                        String text = LocaleController.getString("UnpinFromTop", R.string.UnpinFromTop);
                        //                        int icon = R.drawable.msg_unpin;
                        //                        swipeLayout.setTextAtIndex(left, index, text);
                        //                        swipeLayout.setIconAtIndex(left, index, icon);
                        swipeLayout.setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true);
                        scrollToTop = true;
                    }
                } else {
                    if (getMessagesController().pinDialog(dialog.id, false, null, -1)) {
                        //                        String text = LocaleController.getString("PinToTop", R.string.PinToTop);
                        //                        int icon = R.drawable.msg_pin;
                        //                        swipeLayout.setTextAtIndex(left, index, text);
                        //                        swipeLayout.setIconAtIndex(left, index, icon);
                        swipeLayout.setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true);
                        scrollToTop = true;
                    }
                }
                getMessagesController().reorderPinnedDialogs(folderId, null, 0);
                if (scrollToTop) {
                    layoutManager.scrollToPositionWithOffset(hasHiddenArchive() ? 1 : 0, AndroidUtilities.dp(55));
                }
            }
        } else {
            if (index == 0) {

                TLRPC.Dialog dialog = (TLRPC.Dialog) dialogsAdapter.getItem(position);

                View view = layoutManager.findViewByPosition(position);

                if (getMessagesController().isDialogMuted(dialog.id)) {
                    getNotificationsController().setDialogNotificationsSettings(dialog.id, NotificationsController.SETTING_MUTE_UNMUTE);
                    if (view instanceof SwipeLayout) {
                        SwipeLayout swipeLayout = (SwipeLayout) view;
                        String text = LocaleController.getString("ChatsMute", R.string.ChatsMute);
                        int icon = R.drawable.msg_mute;
                        swipeLayout.setTextAtIndex(left, index, text);
                        swipeLayout.setIconAtIndex(left, index, icon);
                        swipeLayout.setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true);
                    }
                } else {
                    NotificationsController.getInstance(UserConfig.selectedAccount).setDialogNotificationsSettings(dialog.id, NotificationsController.SETTING_MUTE_FOREVER);
                    ((SwipeLayout) view).setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true);
                    /*showDialog(AlertsCreator.createMuteAlert(getParentActivity(), dialog.id));
                    BottomSheet.Builder builder = new BottomSheet.Builder(context);
                    builder.setTitle(LocaleController.getString("Notifications", R.string.Notifications));
                    CharSequence[] items = new CharSequence[]{
                            LocaleController.formatString("MuteFor", R.string.MuteFor, LocaleController.formatPluralString("Hours", 1)),
                            LocaleController.formatString("MuteFor", R.string.MuteFor, LocaleController.formatPluralString("Hours", 8)),
                            LocaleController.formatString("MuteFor", R.string.MuteFor, LocaleController.formatPluralString("Days", 2)),
                            LocaleController.getString("MuteDisable", R.string.MuteDisable)
                    };
                    SwipeLayout swipeLayout = (SwipeLayout) view;
                    builder.setItems(items, (dialogInterface, i) -> {

                                String text = LocaleController.getString("ChatsUnmute", R.string.ChatsUnmute);
                                int icon = R.drawable.msg_unmute;
                                swipeLayout.setTextAtIndex(left, index, text);
                                swipeLayout.setIconAtIndex(left, index, icon);


                                int setting;
                                if (i == 0) {
                                    setting = NotificationsController.SETTING_MUTE_HOUR;
                                } else if (i == 1) {
                                    setting = NotificationsController.SETTING_MUTE_8_HOURS;
                                } else if (i == 2) {
                                    setting = NotificationsController.SETTING_MUTE_2_DAYS;
                                } else {
                                    setting = NotificationsController.SETTING_MUTE_FOREVER;
                                }
                                NotificationsController.getInstance(UserConfig.selectedAccount).setDialogNotificationsSettings(dialog.id, setting);
                            }
                    );
                    showDialog(builder.create(), dialog1 -> swipeLayout.setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true));*/
                }
            } else if (index == 1) {
                TLRPC.Dialog dialog = (TLRPC.Dialog) dialogsAdapter.getItem(position);

                TLRPC.Chat chat;
                TLRPC.User user = null;
                int lower_id = (int) dialog.id;
                int high_id = (int) (dialog.id >> 32);
                if (lower_id != 0) {
                    if (lower_id > 0) {
                        user = getMessagesController().getUser(lower_id);
                        chat = null;
                    } else {
                        chat = getMessagesController().getChat(-lower_id);
                    }
                } else {
                    TLRPC.EncryptedChat encryptedChat = getMessagesController().getEncryptedChat(high_id);
                    chat = null;
                    if (encryptedChat != null) {
                        user = getMessagesController().getUser(encryptedChat.user_id);
                    } else {
                        user = new TLRPC.TL_userEmpty();
                    }
                }
                if (chat == null && user == null) {
                    return;
                }
                boolean isBot = user != null && user.bot && !MessagesController.isSupportUser(user);


                View view = layoutManager.findViewByPosition(position);

                SwipeLayout swipeLayout = (SwipeLayout) view;
                BottomDialog bottomDialog = new BottomDialog(getParentActivity());
                bottomDialog.setTitleDivider(false);
                bottomDialog.setDialogTextColor(getParentActivity().getResources().getColor(R.color.color_item_menu_red_f74c31));
                bottomDialog.setCancelButtonColor(getParentActivity().getResources().getColor(R.color.color_text_black_222222));
                bottomDialog.addDialogItem(new BottomDialog.NormalTextItem(0, LocaleController.getString("ClearHistory", R.string.ClearHistory), true));
                bottomDialog.addDialogItem(new BottomDialog.NormalTextItem(1, LocaleController.getString("Delete", R.string.Delete), false));
                TLRPC.User finalUser = user;
                bottomDialog.setOnItemClickListener((id, v) -> {
                    switch (id) {
                        case 0:
                            AlertsCreator.createClearOrDeleteDialogAlert(getCurrentFragment(), true, chat, finalUser, lower_id == 0, (param) -> {
                                //hideActionMode(false);
                                //订阅清空消息缓存的操作
                                if (ChatObject.isChannel(chat) && (!chat.megagroup || !TextUtils.isEmpty(chat.username))) {
                                    // FIXME: 2019/11/26 在{@link MessagesStorage#addFilesToDelete()}方法中没有实现具体的删除message obj类型的实现，其中message.media=null
                                    getMessagesController().deleteDialog(dialog.id, 2, param);
                                } else {  //删除聊天历史记录
                                    getUndoView().showWithAction(dialog.id, UndoView.ACTION_CLEAR, () -> {
                                        getMessagesController().deleteDialog(dialog.id, 1, param);
                                    });
                                }
                            });

                            bottomDialog.dismiss();
                            break;
                        case 1:
                            AlertsCreator.createClearOrDeleteDialogAlert(getCurrentFragment(), false, chat, finalUser, lower_id == 0, (param) -> {
                                //hideActionMode(false);
                                if(BuildVars.APP_OUT_GROUP){
                                    if (folderId != 0 && getDialogsArray(currentAccount, dialogsType, folderId, false).size() == 1) {
                                        progressView.setVisibility(View.INVISIBLE);
                                    }
                                    getUndoView().showWithAction(dialog.id, UndoView.ACTION_DELETE, () -> {
                                        if (chat != null) {
                                            if (ChatObject.isNotInChat(chat)) {
                                                getMessagesController().deleteDialog(dialog.id, 0, param);
                                            } else {
                                                TLRPC.User currentUser = getMessagesController().getUser(getUserConfig().getClientUserId());
                                                getMessagesController().deleteUserFromChat((int) -dialog.id, currentUser, null);
                                            }
                                        } else {
                                            getMessagesController().deleteDialog(dialog.id, 0, param);
                                        /*if (isBot) {
                                            getMessagesController().blockUser((int) dialog.id);
                                        }*/
                                            //删除对话时，不对机器人进行屏蔽
//                                        if (isBot) {
//                                            getMessagesController().blockUser((int) dialog.id);
//                                        }
                                        }
                                        if (AndroidUtilities.isTablet()) {
                                            getNotificationCenter().postNotificationName(NotificationCenter.closeChats, dialog.id);
                                        }
                                        MessagesController.getInstance(currentAccount).checkIfFolderEmpty(folderId);
                                    });
                                }
                            });
                            bottomDialog.dismiss();
                            break;
                    }
                });
                bottomDialog.show();
                bottomDialog.setOnDismissListener(dialog12 -> swipeLayout.setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true));
            } else if (index == 2) {
                ArrayList<Long> copy = new ArrayList<>();
                copy.add(dialog_id);
                getMessagesController().addDialogToFolder(copy, folderId == 0 ? 1 : 0, -1, null, 0);
                if (folderId == 0) {
                    SharedPreferences preferences = MessagesController.getGlobalMainSettings();
                    boolean hintShowed = preferences.getBoolean("archivehint_l", false) || SharedConfig.archiveHidden;
                    if (!hintShowed) {
                        preferences.edit().putBoolean("archivehint_l", true).commit();
                    }
                    int undoAction;
                    if (hintShowed) {
                        undoAction = copy.size() > 1 ? UndoView.ACTION_ARCHIVE_FEW : UndoView.ACTION_ARCHIVE;
                    } else {
                        undoAction = copy.size() > 1 ? UndoView.ACTION_ARCHIVE_FEW_HINT : UndoView.ACTION_ARCHIVE_HINT;
                    }
                    getUndoView().showWithAction(0, undoAction, null, () -> getMessagesController().addDialogToFolder(copy, folderId == 0 ? 0 : 1, -1, null, 0));
                } else {
                    ArrayList<TLRPC.Dialog> dialogs = getMessagesController().getDialogs(folderId);
                    if (dialogs.isEmpty()) {
                        listView.setEmptyView(null);
                        progressView.setVisibility(View.INVISIBLE);
                        //finishFragment();
                    }
                }
                View view = layoutManager.findViewByPosition(position);
                SwipeLayout swipeLayout = (SwipeLayout) view;
                swipeLayout.setItemState(SwipeLayout.ITEM_STATE_COLLAPSED, true);

            }
        }
    }


    public void showDeleteOrClearSheet() {
        BottomDialog bottomDialog = new BottomDialog(getParentActivity());
        bottomDialog.setDialogTextColor(getParentActivity().getResources().getColor(R.color.color_item_menu_red_f74c31));
        bottomDialog.setCancelButtonColor(getParentActivity().getResources().getColor(R.color.color_text_black_222222));
        ArrayList<Long> selectedDialogs = dialogsAdapter.getSelectedDialogs();
        int count = selectedDialogs.size();
        bottomDialog.addDialogItem(new BottomDialog.NormalTextItem(0, String.format(LocaleController.getString("DeleteManyDialogs", R.string.DeleteManyDialogs), count), true));
        bottomDialog.setOnItemClickListener((id, v) -> {
            switch (id) {
                /*case 0:
                    perfromSelectedDialogsAction(3);
                    bottomDialog.dismiss();
                    break;*/
                case 0:
                    perfromSelectedDialogsAction(2);
                    bottomDialog.dismiss();
                    break;
            }
        });
        bottomDialog.show();
    }


    /**
     * @param action 1:归档
     *               2：删除
     *               3：清历史
     *               4 标为已读
     */
    public void perfromSelectedDialogsAction(int action) {
        if (getParentActivity() == null) {
            return;
        }
        ArrayList<Long> selectedDialogs = dialogsAdapter.getSelectedDialogs();
        int count = selectedDialogs.size();
        if (count <= 0) {
            //如果是“全部已读”操作
            if (action == 4) {
                selectedDialogs = dialogsAdapter.getAllDialogIdsList();
                count = selectedDialogs.size();
                if (count <= 0) {
                    return;
                } else {
                    updateCounters(true, false);
                }
            } else {
                return;
            }
        }

        if (action == 1) {
            ArrayList<Long> copy = new ArrayList<>(selectedDialogs);
            getMessagesController().addDialogToFolder(copy, folderId == 0 ? 1 : 0, -1, null, 0);
            toggleEditModel();
            if (folderId == 0) {
                SharedPreferences preferences = MessagesController.getGlobalMainSettings();
                boolean hintShowed = preferences.getBoolean("archivehint_l", false) || SharedConfig.archiveHidden;
                if (!hintShowed) {
                    preferences.edit().putBoolean("archivehint_l", true).commit();
                }
                int undoAction;
                if (hintShowed) {
                    undoAction = copy.size() > 1 ? UndoView.ACTION_ARCHIVE_FEW : UndoView.ACTION_ARCHIVE;
                } else {
                    undoAction = copy.size() > 1 ? UndoView.ACTION_ARCHIVE_FEW_HINT : UndoView.ACTION_ARCHIVE_HINT;
                }
                getUndoView().showWithAction(0, undoAction, null, () -> getMessagesController().addDialogToFolder(copy, folderId == 0 ? 0 : 1, -1, null, 0));
            } else {
                ArrayList<TLRPC.Dialog> dialogs = getMessagesController().getDialogs(folderId);
                if (dialogs.isEmpty()) {
                    listView.setEmptyView(null);
                    progressView.setVisibility(View.INVISIBLE);
                }
            }
            return;
        } else {

            for (int a = 0; a < count; a++) {
                long selectedDialog = selectedDialogs.get(a);
                TLRPC.Dialog dialog = getMessagesController().dialogs_dict.get(selectedDialog);
                if (dialog == null) {
                    continue;
                }
                TLRPC.Chat chat;
                TLRPC.User user = null;
                int lower_id = (int) selectedDialog;
                int high_id = (int) (selectedDialog >> 32);
                if (lower_id != 0) {
                    if (lower_id > 0) {
                        user = getMessagesController().getUser(lower_id);
                        chat = null;
                    } else {
                        chat = getMessagesController().getChat(-lower_id);
                    }
                } else {
                    TLRPC.EncryptedChat encryptedChat = getMessagesController().getEncryptedChat(high_id);
                    chat = null;
                    if (encryptedChat != null) {
                        user = getMessagesController().getUser(encryptedChat.user_id);
                    } else {
                        user = new TLRPC.TL_userEmpty();
                    }
                }
                if (chat == null && user == null) {
                    continue;
                }
                boolean isBot = user != null && user.bot && !MessagesController.isSupportUser(user);
                if (action == 4) {
                    if (canReadCount != 0) {
                        getMessagesController().markMentionsAsRead(selectedDialog);
                        getMessagesController().markDialogAsRead(selectedDialog, dialog.top_message, dialog.top_message, dialog.last_message_date, false, 0, true, 0);
                    } else {
                        getMessagesController().markDialogAsUnread(selectedDialog, null, 0);
                    }
                } else if (action == 2 || action == 3) {
                    if (count == 1) {
                        AlertsCreator.createClearOrDeleteDialogAlert(getCurrentFragment(), action == 3, chat, user, lower_id == 0, (param) -> {
                            toggleEditModel();
                            if (action == 3 && ChatObject.isChannel(chat) && (!chat.megagroup || !TextUtils.isEmpty(chat.username))) {
                                getMessagesController().deleteDialog(selectedDialog, 2, param);
                            } else {
                                if (action == 2 && folderId != 0 && getDialogsArray(currentAccount, dialogsType, folderId, false).size() == 1) {
                                    progressView.setVisibility(View.INVISIBLE);
                                }
                                getUndoView().showWithAction(selectedDialog, action == 3 ? UndoView.ACTION_CLEAR : UndoView.ACTION_DELETE, () -> {
                                    if (action == 3) {
                                        getMessagesController().deleteDialog(selectedDialog, 1, param);
                                    } else {
                                        if (chat != null) {
                                            if (ChatObject.isNotInChat(chat)) {
                                                getMessagesController().deleteDialog(selectedDialog, 0, param);
                                            } else {
                                                TLRPC.User currentUser = getMessagesController().getUser(getUserConfig().getClientUserId());
                                                getMessagesController().deleteUserFromChat((int) -selectedDialog, currentUser, null);
                                            }
                                        } else {
                                            getMessagesController().deleteDialog(selectedDialog, 0, param);
                                            if (isBot) {
                                                getMessagesController().blockUser((int) selectedDialog);
                                            }
                                        }
                                        if (AndroidUtilities.isTablet()) {
                                            getNotificationCenter().postNotificationName(NotificationCenter.closeChats, selectedDialog);
                                        }
                                        MessagesController.getInstance(currentAccount).checkIfFolderEmpty(folderId);
                                    }
                                });
                            }
                        });
                        return;
                    } else {
                        if (action == 3 && canClearCacheCount != 0) {
                            getMessagesController().deleteDialog(selectedDialog, 2, false);
                        } else {
                            if (action == 3) {
                                getMessagesController().deleteDialog(selectedDialog, 1, false);
                            } else {
                                if (chat != null) {
                                    if (ChatObject.isNotInChat(chat)) {
                                        getMessagesController().deleteDialog(selectedDialog, 0, false);
                                    } else {
                                        TLRPC.User currentUser = getMessagesController().getUser(getUserConfig().getClientUserId());
                                        getMessagesController().deleteUserFromChat((int) -selectedDialog, currentUser, null);
                                    }
                                } else {
                                    getMessagesController().deleteDialog(selectedDialog, 0, false);
                                    if (isBot) {
                                        getMessagesController().blockUser((int) selectedDialog);
                                    }
                                }
                                if (AndroidUtilities.isTablet()) {
                                    getNotificationCenter().postNotificationName(NotificationCenter.closeChats, selectedDialog);
                                }
                            }
                        }
                    }
                }
            }


        }

        toggleEditModel();
    }

    private void updateCounters(boolean markAllAsRead, boolean hide) {
        int canClearHistoryCount = 0;
        int canDeleteCount = 0;
        int canUnpinCount = 0;
        int canArchiveCount = 0;
        int canUnarchiveCount = 0;
        canUnmuteCount = 0;
        canMuteCount = 0;
        canPinCount = 0;
        canReadCount = 0;
        canClearCacheCount = 0;
        if (hide) {
            return;
        }
        ArrayList<Long> selectedDialogs;
        if (!markAllAsRead) {
            selectedDialogs = dialogsAdapter.getSelectedDialogs();
        } else {
            selectedDialogs = dialogsAdapter.getAllDialogIdsList();
        }
        int count = selectedDialogs.size();
        for (int a = 0; a < count; a++) {
            TLRPC.Dialog dialog = getMessagesController().dialogs_dict.get(selectedDialogs.get(a));
            if (dialog == null) {
                continue;
            }

            long selectedDialog = dialog.id;
            boolean pinned = dialog.pinned;
            boolean hasUnread = dialog.unread_count != 0 || dialog.unread_mark;
            if (getMessagesController().isDialogMuted(selectedDialog)) {
                canUnmuteCount++;
            } else {
                canMuteCount++;
            }

            if (hasUnread) {
                canReadCount++;
            }

            if (folderId == 1) {
                canUnarchiveCount++;
            } else if (selectedDialog != getUserConfig().getClientUserId() && selectedDialog != 777000 && !getMessagesController().isProxyDialog(selectedDialog, false)) {
                canArchiveCount++;
            }

            int lower_id = (int) selectedDialog;
            int high_id = (int) (selectedDialog >> 32);

            if (DialogObject.isChannel(dialog)) {
                final TLRPC.Chat chat = getMessagesController().getChat(-lower_id);
                CharSequence[] items;
                if (getMessagesController().isProxyDialog(dialog.id, true)) {
                    canClearCacheCount++;
                } else {
                    if (pinned) {
                        canUnpinCount++;
                    } else {
                        canPinCount++;
                    }
                    if (chat != null && chat.megagroup) {
                        if (TextUtils.isEmpty(chat.username)) {
                            canClearHistoryCount++;
                        } else {
                            canClearCacheCount++;
                        }
                        canDeleteCount++;
                    } else {
                        canClearCacheCount++;
                        canDeleteCount++;
                    }
                }
            } else {
                final boolean isChat = lower_id < 0 && high_id != 1;
                TLRPC.User user;
                TLRPC.Chat chat = isChat ? getMessagesController().getChat(-lower_id) : null;
                if (lower_id == 0) {
                    TLRPC.EncryptedChat encryptedChat = getMessagesController().getEncryptedChat(high_id);
                    if (encryptedChat != null) {
                        user = getMessagesController().getUser(encryptedChat.user_id);
                    } else {
                        user = new TLRPC.TL_userEmpty();
                    }
                } else {
                    user = !isChat && lower_id > 0 && high_id != 1 ? getMessagesController().getUser(lower_id) : null;
                }
                final boolean isBot = user != null && user.bot && !MessagesController.isSupportUser(user);

                if (pinned) {
                    canUnpinCount++;
                } else {
                    canPinCount++;
                }
                canClearHistoryCount++;
                canDeleteCount++;
            }
        }
    }

    /**
     * 获取在处于编辑的情况下全部对话中可以标记为“已读”的数量，不管有没有勾选
     */
    private int getCanReadCountInAllDialogs() {
        int canReadCount = 0;
        if (isEditModel) {
            ArrayList<Long> dialogs = dialogsAdapter.getAllDialogIdsList();
            for (int a = 0; a < dialogs.size(); a++) {
                TLRPC.Dialog dialog = getMessagesController().dialogs_dict.get(dialogs.get(a));
                if (dialog == null) {
                    continue;
                }
                boolean hasUnread = dialog.unread_count != 0 || dialog.unread_mark;
                if (hasUnread) {
                    canReadCount++;
                }
            }
        }
        return canReadCount;
    }

    private void hideActionMode(boolean animateCheck) {
        actionBar.hideActionMode();
        if (menuDrawable != null) {
            actionBar.setBackButtonContentDescription(LocaleController.getString("AccDescrOpenMenu", R.string.AccDescrOpenMenu));
        }
        dialogsAdapter.getSelectedDialogs().clear();
        if (menuDrawable != null) {
            menuDrawable.setRotation(0, true);
        } else if (backDrawable != null) {
            backDrawable.setRotation(0, true);
        }
        allowMoving = false;
        if (movingWas) {
            getMessagesController().reorderPinnedDialogs(folderId, null, 0);
            movingWas = false;
        }
        updateCounters(false, true);
        dialogsAdapter.onReorderStateChanged(false);
        updateVisibleRows(MessagesController.UPDATE_MASK_REORDER | MessagesController.UPDATE_MASK_CHECK | (animateCheck ? MessagesController.UPDATE_MASK_CHAT : 0));
    }


    private void hideActionPanel() {
        dialogsAdapter.getSelectedDialogs().clear();
        updateCounters(false, true);
        dialogsAdapter.onReorderStateChanged(false);
    }

    private int getPinnedCount() {
        int pinnedCount = 0;
        ArrayList<TLRPC.Dialog> dialogs = getMessagesController().getDialogs(folderId);
        for (int a = 0, N = dialogs.size(); a < N; a++) {
            TLRPC.Dialog dialog = dialogs.get(a);
            if (dialog instanceof TLRPC.TL_dialogFolder) {
                continue;
            }
            int lower_id = (int) dialog.id;
            if (dialog.pinned) {
                pinnedCount++;
            } else {
                break;
            }
        }
        return pinnedCount;
    }

    /**
     * @version: 2019/10/11 14:12
     * <p>
     * @deprecated: 更新
     * @param:
     * @return:
     */
    private void showOrUpdateActionMode(TLRPC.Dialog dialog, View cell) {
        dialogsAdapter.addOrRemoveSelectedDialog(dialog.id, cell);
        updateCounters(false, false);
        if (delegate != null) {
            delegate.onUpdateState(getCanReadCountInAllDialogs() > 0, dialogsAdapter.getSelectedDialogs().size(), canReadCount);
        }
    }

    private void closeSearch() {
        if (AndroidUtilities.isTablet()) {
            if (searchView != null && searchView.isSearchFieldVisible()) {
                //actionBar.closeSearchField();
                searchView.closeSearchField();
            }
            if (searchObject != null) {
                dialogsSearchAdapter.putRecentSearch(searchDialogId, searchObject);
                searchObject = null;
            }
        } else {
            closeSearchView(true);
        }


    }

    public void closeSearchView(boolean anim) {
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField(anim);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (searchView != null && searchView.isSearchFieldVisible()) {
            searchView.closeSearchField();
            return true;
        }
        /*if (actionBar.isActionModeShowed()) {
            hideActionMode(true);
            return true;
        }*/
        if (isEditModel) {
            toggleEditModel();
            return true;
        }
        return super.onBackPressed();
    }


    public static class ComputerLoginView extends AppCompatImageView {

        private boolean mIsLogin;
        private Paint mPointPaint;
        private RectF mRectF;
        private float mWidth;
        private int color;

        public ComputerLoginView(Context context) {
            super(context);
            mPointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mPointPaint.setStyle(Paint.Style.FILL);
            mPointPaint.setStrokeWidth(AndroidUtilities.dp(3));
            mWidth = AndroidUtilities.dp(8);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float centerX = (float) w / 2;
            float left = centerX + AndroidUtilities.dp(5);
            float top = centerX - AndroidUtilities.dp(10);
            mRectF = new RectF(left, top, left + mWidth, top + mWidth);
        }

        private void updatePaint() {
            if (Theme.isThemeDefault()) {
                color = 0xff57ffbd;
            } else {
                color = Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton);
            }
            mPointPaint.setColor(color);
        }

        public void updateLoginStatus(boolean isLogin) {
            if (mIsLogin == isLogin) {
                return;
            }
            mIsLogin = isLogin;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (mIsLogin) {
                updatePaint();
                canvas.drawRoundRect(mRectF, mWidth / 2, mWidth / 2, mPointPaint);
            }
        }
    }
}
