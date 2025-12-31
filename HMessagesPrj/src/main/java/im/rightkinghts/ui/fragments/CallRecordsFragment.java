package im.rightkinghts.ui.fragments;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.util.Log;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.socks.library.KLog;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ColorRelativeLayout;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.components.voip.VoIPHelper;
import im.rightkinghts.ui.dialogs.DialogCommonList;
import im.rightkinghts.ui.hcells.MryDividerCell;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.decoration.TopBottomDecoration;
import im.rightkinghts.ui.hui.visualcall.VisualCallActivity;
import im.rightkinghts.ui.hviews.MryEmptyTextProgressView;
import im.rightkinghts.ui.hviews.swipelist.SlidingItemMenuRecyclerView;
import im.rightkinghts.ui.newcall.AddNewCallActivity;

/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/8/13 10:01
 * @last-modify-date: 2020/8/13 10:01
 * @description: 通话记录页面
 */
public class CallRecordsFragment extends BaseFmts implements NotificationCenter.NotificationCenterDelegate, View.OnClickListener{
    private View tabContainer;
    private SlidingItemMenuRecyclerView listView;
    private LinearLayoutManager layoutManager;
    private TextView m_tvCurrent, m_tvAll, m_tvCancel;
    private ListAdapter listViewAdapter;
    private boolean loading;
    private boolean firstLoaded;
    private boolean endReached;
    private static final int TYPE_OUT = 0;
    private static final int TYPE_IN = 1;
    private static final int TYPE_MISSED = 2;
    private MryEmptyTextProgressView emptyView;
    private ArrayList<CallLogRow> calls = new ArrayList<>();          //adapter使用的数据集，具体根据用户选择的选项卡来填充
    private ArrayList<CallLogRow> allCalls = new ArrayList<>();             //所有通话记录数据集
    private ArrayList<CallLogRow> cancelCalls = new ArrayList<>();                //未接通话记录数据集

    private TLRPC.User lastCallUser;
    private RelativeLayout mRlBack;
    private ImageView mIvAdd;
    private ImageView mIvBack;

    private class CallLogRow {

        public TLRPC.User user;
        public List<TLRPC.Message> calls;
        public int type;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.didReceiveNewMessages);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.messagesDeleted);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.didReceiveNewMessages);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.messagesDeleted);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_new_call, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initTitleBar();
        initView(context);
        return fragmentView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getCalls(0, 50);
    }

    private void initTitleBar() {
        FrameLayout flTitleBarContainer = fragmentView.findViewById(R.id.fl_title_bar_container);
        flTitleBarContainer.setBackground(defaultActionBarBackgroundDrawable);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) flTitleBarContainer.getLayoutParams();
        layoutParams.height = ActionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight;
        flTitleBarContainer.setLayoutParams(layoutParams);
        flTitleBarContainer.setPadding(0, AndroidUtilities.statusBarHeight, 0, 0);

        mRlBack = fragmentView.findViewById(R.id.rl_back);
        mIvBack = fragmentView.findViewById(R.id.iv_back);
        mIvAdd = fragmentView.findViewById(R.id.iv_add);
        mIvBack.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.MULTIPLY));
        mIvBack.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_actionBarDefaultSelector)));
        mIvAdd.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.MULTIPLY));
        mIvAdd.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_actionBarDefaultSelector)));

        m_tvAll = fragmentView.findViewById(R.id.tv_all_call);
        m_tvCancel = fragmentView.findViewById(R.id.tv_cancel_call);
        m_tvCurrent = m_tvAll;
    }

    private void initView(Context context) {
        tabContainer = fragmentView.findViewById(R.id.tabContainer);
        FrameLayout flContainer = fragmentView.findViewById(R.id.fl_container);
        flContainer.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        emptyView = new MryEmptyTextProgressView(context);
        emptyView.setText(LocaleController.getString("NoCallRecords", R.string.NoCallRecords));
        emptyView.setTopImage(R.mipmap.img_empty_default);
        flContainer.addView(emptyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        listView = new SlidingItemMenuRecyclerView(context);
        listView.addItemDecoration(new TopBottomDecoration());
        listView.setEmptyView(emptyView);
        listView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        listView.setVerticalScrollBarEnabled(false);
        listView.setAdapter(listViewAdapter = new ListAdapter(context));
        listView.setLayoutManager(layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setVerticalScrollbarPosition(LocaleController.isRTL ? RecyclerListView.SCROLLBAR_POSITION_LEFT : RecyclerListView.SCROLLBAR_POSITION_RIGHT);
        listView.setGlowColor(Theme.getColor(Theme.key_avatar_backgroundActionBarBlue));
        flContainer.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        listView.setOnItemClickListener((view, position) -> {
            Log.e("tag","position-->"+position);
            if (position < 0 || position >= calls.size()) {
                return;
            }
            /*CallLogRow row = calls.get(position);
            Bundle args = new Bundle();
            args.putInt("user_id", row.user.id);
            args.putInt("message_id", row.calls.get(0).id);
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.closeChats);
            presentFragment(new ChatActivity(args));*/
            CallLogRow row = calls.get(position);
            showAlert(row.user);
        });
        listView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                int firstVisibleItem = layoutManager.findFirstVisibleItemPosition();
                int visibleItemCount = firstVisibleItem == RecyclerView.NO_POSITION ? 0 : Math.abs(layoutManager.findLastVisibleItemPosition() - firstVisibleItem) + 1;
                if (visibleItemCount > 0) {
                    int totalItemCount = listViewAdapter.getItemCount();
                    if (!endReached && !loading && !calls.isEmpty() && firstVisibleItem + visibleItemCount >= totalItemCount - 5) {
                        final CallLogRow row = calls.get(calls.size() - 1);
                        //FIXME 因为服务器返回的通话记录数据无序，所以这里再分页取数据的时候固定传calls列表里的最后一个数据的id是有问题的。   ps:等服务器做排序处理
                        AndroidUtilities.runOnUIThread(() -> getCalls(row.calls.get(row.calls.size() - 1).id, 100));
                    }
                }

//                if (floatingButton.getVisibility() != View.GONE) {
//                    final View topChild = recyclerView.getChildAt(0);
//                    int firstViewTop = 0;
//                    if (topChild != null) {
//                        firstViewTop = topChild.getTop();
//                    }
//                    boolean goingDown;
//                    boolean changed = true;
//                    if (prevPosition == firstVisibleItem) {
//                        final int topDelta = prevTop - firstViewTop;fwq
//                        goingDown = firstViewTop < prevTop;
//                        changed = Math.abs(topDelta) > 1;
//                    } else {
//                        goingDown = firstVisibleItem > prevPosition;
//                    }
//                    if (changed && scrollUpdated) {
//                        hideFloatingButton(goingDown);
//                    }
//                    prevPosition = firstVisibleItem;
//                    prevTop = firstViewTop;
//                    scrollUpdated = true;
//                }
            }
        });

        if (loading) {
            emptyView.showProgress();
        } else {
            emptyView.showTextView();
        }

        initListener();
        changeTabState(m_tvCurrent);
    }

    private void initListener() {
        m_tvAll.setOnClickListener(this);
        m_tvCancel.setOnClickListener(this);
        mRlBack.setOnClickListener(this);
        mIvAdd.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_all_call:
                if (m_tvCurrent.getId() != v.getId()) {
                    changeTabState(v);
                    m_tvCurrent = m_tvAll;
                    emptyView.setTopImage(R.mipmap.img_empty_default);
                    emptyView.setText(LocaleController.getString("NoCallRecords", R.string.NoCallRecords));
                    if (listViewAdapter != null) {
                        calls.clear();
                        calls.addAll(allCalls);
                        listViewAdapter.notifyDataSetChanged();
                    }
                }
                break;
            case R.id.tv_cancel_call:
                if (m_tvCurrent.getId() != v.getId()) {
                    changeTabState(v);
                    m_tvCurrent = m_tvCancel;
                    emptyView.setText(LocaleController.getString("NoCancelCallLog", R.string.NoCancelCallLog));
                    // TODO: 2020/4/16 更换未接来电的图片
                    if (listViewAdapter != null)
                        if (listViewAdapter != null) {
                            calls.clear();
                            calls.addAll(cancelCalls);
                            listViewAdapter.notifyDataSetChanged();

                        }
                }
                break;
            case R.id.rl_back:
//                finishFragment();
                break;
            case R.id.iv_add:
                presentFragment(new AddNewCallActivity());
                break;
        }
    }

    private void changeTabState(@NotNull View view) {
        if (view.getId() == m_tvAll.getId()) {
            if (tabContainer.getBackground() != null) {
                tabContainer.getBackground().setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText), PorterDuff.Mode.SRC_IN));
            }
            m_tvAll.setTextColor(Color.WHITE);
            m_tvAll.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), 0, Theme.getColor(Theme.key_windowBackgroundWhiteBlueText)));
            m_tvCancel.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            m_tvCancel.setBackground(Theme.createRoundRectDrawable(0, AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), Color.TRANSPARENT));
        } else {
            if (tabContainer.getBackground() != null) {
                tabContainer.getBackground().setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText), PorterDuff.Mode.SRC_IN));
            }
            m_tvCancel.setTextColor(Color.WHITE);
            m_tvCancel.setBackground(Theme.createRoundRectDrawable(0, AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhiteBlueText)));
            m_tvAll.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
            m_tvAll.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), 0, AndroidUtilities.dp(5), 0, Color.TRANSPARENT));
        }
    }
    @Override
    @SuppressWarnings("unchecked")
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.didReceiveNewMessages && firstLoaded) {
            boolean scheduled = (Boolean) args[2];
            if (scheduled) {
                return;
            }
            ArrayList<MessageObject> arr = (ArrayList<MessageObject>) args[1];
            for (MessageObject msg : arr) {
                if (msg.messageOwner.action instanceof TLRPC.TL_messageActionPhoneCall) {
                    int userID = msg.messageOwner.from_id == UserConfig.getInstance(currentAccount).getClientUserId() ? msg.messageOwner.to_id.user_id : msg.messageOwner.from_id;
                    int callType = msg.messageOwner.from_id == UserConfig.getInstance(currentAccount).getClientUserId() ? TYPE_OUT : TYPE_IN;
                    TLRPC.PhoneCallDiscardReason reason = msg.messageOwner.action.reason;
                    if (callType == TYPE_IN && (reason instanceof TLRPC.TL_phoneCallDiscardReasonMissed || reason instanceof TLRPC.TL_phoneCallDiscardReasonBusy ||
                            msg.messageOwner.action.duration == -3 || msg.messageOwner.action.duration == -4 || msg.messageOwner.action.duration == -5)) {
                        callType = TYPE_MISSED;
                    }
                    if (calls.size() > 0) {
                        CallLogRow topRow = calls.get(0);
                        if (topRow.user.id == userID && topRow.type == callType) {
                            if (m_tvCurrent == m_tvAll || topRow.type == TYPE_MISSED) {
                                topRow.calls.add(0, msg.messageOwner);
                                listViewAdapter.notifyItemChanged(0);
                            }
                            continue;
                        }
                    }
                    CallLogRow row = new CallLogRow();
                    row.calls = new ArrayList<>();
                    row.calls.add(msg.messageOwner);
                    row.user = MessagesController.getInstance(currentAccount).getUser(userID);
                    row.type = callType;
                    if (m_tvCurrent == m_tvAll || row.type == TYPE_MISSED) {
                        if (!calls.contains(row)) {
                            calls.add(0, row);
                            listViewAdapter.notifyItemInserted(0);
                        }
                    }
                    if (!allCalls.contains(row)) {
                        allCalls.add(0, row);
                    }
                    if (row.type == TYPE_MISSED) {
                        if (!cancelCalls.contains(row)) {
                            cancelCalls.add(0, row);
                        }
                    }
                }
            }
        } else if (id == NotificationCenter.messagesDeleted && firstLoaded) {
            boolean scheduled = (Boolean) args[2];
            if (scheduled) {
                return;
            }
            boolean didChange = false;
            ArrayList<Integer> ids = (ArrayList<Integer>) args[0];
            Iterator<CallLogRow> itrtr = calls.iterator();
            while (itrtr.hasNext()) {
                CallLogRow row = itrtr.next();
                Iterator<TLRPC.Message> msgs = row.calls.iterator();
                while (msgs.hasNext()) {
                    TLRPC.Message msg = msgs.next();
                    if (ids.contains(msg.id)) {
                        didChange = true;
                        msgs.remove();
                    }
                }
                if (row.calls.size() == 0) {
                    itrtr.remove();
                    allCalls.remove(row);
                    if (m_tvCurrent == m_tvCancel) {
                        cancelCalls.remove(row);
                    }
                }
            }
            if (didChange && listViewAdapter != null)
                listViewAdapter.notifyDataSetChanged();
        }
    }

    private void getCalls(int max_id, final int count) {
        if (loading) {
            return;
        }
        loading = true;
        if (emptyView != null && !firstLoaded) {
            emptyView.showProgress();
        }
        if (listViewAdapter != null) {
            listViewAdapter.notifyDataSetChanged();
        }
        TLRPC.TL_messages_search req = new TLRPC.TL_messages_search();
        req.limit = count;
        req.peer = new TLRPC.TL_inputPeerEmpty();
        req.filter = new TLRPC.TL_inputMessagesFilterPhoneCalls();
        req.q = "";
        req.offset_id = max_id;
        int reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                SparseArray<TLRPC.User> users = new SparseArray<>();
                TLRPC.messages_Messages msgs = (TLRPC.messages_Messages) response;
                endReached = msgs.messages.isEmpty();
                for (int a = 0; a < msgs.users.size(); a++) {
                    TLRPC.User user = msgs.users.get(a);
                    users.put(user.id, user);
                }
                CallLogRow currentRow = allCalls.size() > 0 ? allCalls.get(allCalls.size() - 1) : null;
                for (int a = 0; a < msgs.messages.size(); a++) {
                    TLRPC.Message msg = msgs.messages.get(a);
                    if (msg.action == null || msg.action instanceof TLRPC.TL_messageActionHistoryClear) {
                        continue;
                    }
                    int callType = msg.from_id == UserConfig.getInstance(currentAccount).getClientUserId() ? TYPE_OUT : TYPE_IN;
                    TLRPC.PhoneCallDiscardReason reason = msg.action.reason;
                    if (callType == TYPE_IN && (reason instanceof TLRPC.TL_phoneCallDiscardReasonMissed || reason instanceof TLRPC.TL_phoneCallDiscardReasonBusy ||
                            msg.action.duration == -3 || msg.action.duration == -4 || msg.action.duration == -5)) {
                        callType = TYPE_MISSED;
                    }
                    int userID = msg.from_id == UserConfig.getInstance(currentAccount).getClientUserId() ? msg.to_id.user_id : msg.from_id;
                    if (currentRow == null || currentRow.user.id != userID || currentRow.type != callType) {
                        if (currentRow != null && !allCalls.contains(currentRow)) {
                            allCalls.add(currentRow);
                            if (currentRow.type == TYPE_MISSED) {
                                if (!cancelCalls.contains(currentRow)) {
                                    cancelCalls.add(currentRow);
                                }
                            }
                        }
                        CallLogRow row = new CallLogRow();
                        row.calls = new ArrayList<>();
                        row.user = users.get(userID);
                        row.type = callType;
                        currentRow = row;
                    }
                    currentRow.calls.add(msg);
                }
                if (currentRow != null && currentRow.calls.size() > 0 && !allCalls.contains(currentRow)) {
                    allCalls.add(currentRow);
                    if (currentRow.type == TYPE_MISSED) {
                        if (!cancelCalls.contains(currentRow)) {
                            cancelCalls.add(currentRow);
                        }
                    }
                }

            } else {
                endReached = true;
            }
            loading = false;
            firstLoaded = true;
            if (emptyView != null) {
                emptyView.showTextView();
            }
            if (listViewAdapter != null) {
                calls.clear();
                if(m_tvCurrent == m_tvCancel){
                    calls.addAll(cancelCalls);
                }else {
                    calls.addAll(allCalls);
                }
                listViewAdapter.notifyDataSetChanged();
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors);
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId, classGuid);
    }

    private void confirmAndDelete(final CallLogRow row) {
        if (getParentActivity() == null)
            return;
        new AlertDialog.Builder(getParentActivity())
                .setTitle(LocaleController.getString("AppName", R.string.AppName))
                .setMessage(LocaleController.getString("ConfirmDeleteCallLog", R.string.ConfirmDeleteCallLog))
                .setPositiveButton(LocaleController.getString("Delete", R.string.Delete), (dialog, which) -> {
                    ArrayList<Integer> ids = new ArrayList<>();
                    for (TLRPC.Message msg : row.calls) {
                        ids.add(msg.id);
                    }
                    MessagesController.getInstance(currentAccount).deleteMessages(ids, null, null, 0, 0, false, false);
                })
                .setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null)
                .show()
                .setCanceledOnTouchOutside(true);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listViewAdapter != null) {
            listViewAdapter.notifyDataSetChanged();
        }
    }

    private void showAlert(TLRPC.User user) {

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


    private class ListAdapter extends RecyclerListView.SelectionAdapter {
        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public int getItemCount() {
            return calls.size();
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {

            ColorTextView tvCallType = holder.itemView.findViewById(R.id.tv_call_type);
            ColorTextView tvName = holder.itemView.findViewById(R.id.tv_nick_name);
            CallLogRow row = calls.get(position);
            TLRPC.Message last = row.calls.get(0);
            SpannableString subtitle;
            String ldir = LocaleController.isRTL ? "\u202b" : "";
            subtitle = new SpannableString(ldir + "  " + LocaleController.formatDateCallLog(last.date));

            Drawable drawable;
            KLog.d("onbindview = " + row.calls.get(0).date + " " + (row.calls.size() > 1 ? row.calls.get(1).date : ""));
            switch (row.type) {
                case TYPE_OUT:
                    if ((last.action.flags & 4) != 0) {
                        drawable = mContext.getResources().getDrawable(R.drawable.new_call_video_out);
                        drawable.setBounds(0, 0, 42, 42);
                        tvCallType.setText(LocaleController.getString("new_call_video_out", R.string.new_call_video_out));
                    } else {
                        drawable = mContext.getResources().getDrawable(R.mipmap.ic_new_call_out);
                        drawable.setBounds(0, 0, 42, 42);
                        tvCallType.setText(LocaleController.getString("new_call_voice_out", R.string.new_call_voice_out));
                    }
                    tvCallType.setCompoundDrawables(drawable, null, null, null);
                    tvName.setTextColor(0xff333333);
                    //cell.setContentDescription(LocaleController.getString("CallMessageOutgoing", R.string.CallMessageOutgoing));
                    break;
                case TYPE_IN:
                    if (last.action.duration != -3 && last.action.duration != -4 && last.action.duration != -5) {
                        if ((last.action.flags & 4) != 0) {
                            drawable = mContext.getResources().getDrawable(R.drawable.new_call_video_in);
                            drawable.setBounds(0, 0, 42, 42);
                            tvCallType.setText(LocaleController.getString("new_call_video_in", R.string.new_call_video_in));
                        } else {
                            drawable = mContext.getResources().getDrawable(R.mipmap.ic_new_call_in);
                            drawable.setBounds(0, 0, 42, 42);
                            tvCallType.setText(LocaleController.getString("new_call_voice_in", R.string.new_call_voice_in));
                        }
                        tvName.setTextColor(0xff333333);
                    } else {
                        if ((last.action.flags & 4) != 0) {
                            drawable = mContext.getResources().getDrawable(R.drawable.new_call_video_no_answer);
                            drawable.setBounds(0, 0, 42, 42);
                            tvCallType.setText(LocaleController.getString("new_call_video_no_answer", R.string.new_call_video_no_answer));
                        } else {
                            drawable = mContext.getResources().getDrawable(R.mipmap.ic_new_call_cancel);
                            drawable.setBounds(0, 0, 42, 42);
                            tvCallType.setText(LocaleController.getString("new_call_voice_no_answer", R.string.new_call_voice_no_answer));
                        }
                        tvName.setTextColor(0xfff74c31);
                    }
                    tvCallType.setCompoundDrawables(drawable, null, null, null);
                    //cell.setContentDescription(LocaleController.getString("CallMessageIncoming", R.string.CallMessageIncoming));
                    break;
                case TYPE_MISSED:
                    if ((last.action.flags & 4) != 0) {
                        drawable = mContext.getResources().getDrawable(R.drawable.new_call_video_no_answer);
                        drawable.setBounds(0, 0, 42, 42);
                        tvCallType.setText(LocaleController.getString("new_call_video_no_answer", R.string.new_call_video_no_answer));
                    } else {
                        drawable = mContext.getResources().getDrawable(R.mipmap.ic_new_call_cancel);
                        drawable.setBounds(0, 0, 42, 42);
                        tvCallType.setText(LocaleController.getString("new_call_voice_no_answer", R.string.new_call_voice_no_answer));
                    }
                    tvName.setTextColor(0xfff74c31);
                    tvCallType.setCompoundDrawables(drawable, null, null, null);
                    //cell.setContentDescription(LocaleController.getString("CallMessageIncomingMissed", R.string.CallMessageIncomingMissed));
                    break;
            }
            //cell.setData(row.user, null, null, subtitle, false, false);
            ((ColorTextView) (holder.itemView.findViewById(R.id.tv_date))).setText(subtitle);

            AvatarDrawable avatarDrawable = new AvatarDrawable();
            avatarDrawable.setInfo(row.user);

            BackupImageView iv_header = holder.itemView.findViewById(R.id.iv_head_img);
            iv_header.setImage(ImageLocation.getForUser(row.user, false), "50_50", avatarDrawable, row.user);
            iv_header.setRoundRadius(AndroidUtilities.dp(7.5f));
            holder.itemView.findViewById(R.id.iv_more).setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putInt("user_id", row.user.id);
                presentFragment(new NewProfileActivity(bundle));
            });
            holder.itemView.findViewById(R.id.iv_more).setTag(row);
            tvName.setText(UserObject.getName(row.user));
            tvName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            ColorRelativeLayout rlContent = holder.itemView.findViewById(R.id.rl_content);
            MryDividerCell divider = holder.itemView.findViewById(R.id.divider);
            if (getItemCount() == 1) {
                rlContent.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                divider.setVisibility(View.GONE);
            } else {
                if (position == 0) {
                    rlContent.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else if (position == getItemCount() - 1) {
                    divider.setVisibility(View.GONE);
                    rlContent.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else {
                    rlContent.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
//                    不能去掉，由于切换所有通话和未接通话两个状态，item数量可能不会相等，会导致条目斜划线不显示
                    divider.setVisibility(View.VISIBLE);
                }
            }

            TextView btnDelete = holder.itemView.findViewById(R.id.btnDelete);
            btnDelete.setOnClickListener(v -> {
                if (position < 0 || position >= calls.size()) {
                    return;
                }
                final CallLogRow callLogRow = calls.get(position);
                ArrayList<String> items = new ArrayList<>();
                items.add(LocaleController.getString("Delete", R.string.Delete));
                if (VoIPHelper.canRateCall((TLRPC.TL_messageActionPhoneCall) callLogRow.calls.get(0).action)) {
                    items.add(LocaleController.getString("CallMessageReportProblem", R.string.CallMessageReportProblem));
                }
                new AlertDialog.Builder(getParentActivity())
                        .setTitle(LocaleController.getString("Calls", R.string.Calls))
                        .setItems(items.toArray(new String[0]), (dialog, which) -> {
                            switch (which) {
                                case 0:
                                    confirmAndDelete(row);
                                    break;
                                case 1:
                                    VoIPHelper.showRateAlert(getParentActivity(), (TLRPC.TL_messageActionPhoneCall) callLogRow.calls.get(0).action);
                                    break;
                            }
                        })
                        .show();
            });
        }


        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @Override
        public int getItemViewType(int position) {
            return position;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_new_call, parent, false);
            RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(71));
            layoutParams.leftMargin = AndroidUtilities.dp(10);
            layoutParams.rightMargin = AndroidUtilities.dp(10);
            view.setLayoutParams(layoutParams);
            ((ImageView) view.findViewById(R.id.iv_more)).setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_featuredStickers_addButton), PorterDuff.Mode.MULTIPLY));
            ((BackupImageView) view.findViewById(R.id.iv_head_img)).setRoundRadius(AndroidUtilities.dp(7.5f));
            return new RecyclerListView.Holder(view);
        }
    }


    private View.OnClickListener callBtnClickListener = v -> {
        CallLogRow row = (CallLogRow) v.getTag();

        List<String> list = new ArrayList<>();
        list.add(LocaleController.getString("menu_voice_chat", R.string.menu_voice_chat));
        list.add(LocaleController.getString("menu_video_chat", R.string.menu_video_chat));
        List<Integer> list1 = new ArrayList<>();
        list1.add(R.drawable.menu_voice_call);
        list1.add(R.drawable.menu_video_call);
        DialogCommonList dialogCommonList = new DialogCommonList(getParentActivity(), list, list1, Color.parseColor("#222222"), position -> {
            if (position == 0) {
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    if (row.user.mutual_contact) {
                        int currentConnectionState = ConnectionsManager.getInstance(currentAccount).getConnectionState();
                        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
                            ToastUtils.show(LocaleController.getString("visual_call_no_network", R.string.visual_call_no_network));
                        } else {
                            Intent intent = new Intent();
                            intent.setClass(getParentActivity(), VisualCallActivity.class);
                            intent.putExtra("CallType", 1);
                            ArrayList<Integer> ArrInputPeers = new ArrayList<>();
                            ArrInputPeers.add(row.user.id);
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
                    if (row.user.mutual_contact) {
                        int currentConnectionState = ConnectionsManager.getInstance(currentAccount).getConnectionState();
                        if (currentConnectionState == ConnectionsManager.ConnectionStateWaitingForNetwork || currentConnectionState == ConnectionsManager.ConnectionStateConnecting) {  //没网
                            ToastUtils.show(LocaleController.getString("visual_call_no_network", R.string.visual_call_no_network));
                        } else {
                            Intent intent = new Intent();
                            intent.setClass(getParentActivity(), VisualCallActivity.class);
                            intent.putExtra("CallType", 2);
                            ArrayList<Integer> ArrInputPeers = new ArrayList<>();
                            ArrInputPeers.add(row.user.id);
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
    };

}
