package im.rightkinghts.ui.hui.hotGroup;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCHotChannel;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hui.chats.CreateGroupActivity;
import im.rightkinghts.ui.hui.decoration.TopBottomDecoration;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/4/20 3:12 PM
 * @last-modify-date: 2021/4/20 3:12 PM
 * @description: 热群推荐列表
 */
public class HotGroupRecommendActivity extends BaseFragment {

    private RecyclerListView rv;
    private PageSelectionAdapter<Item, PageHolder> adapter;


    @Override
    public View createView(Context context) {
        initActionBar();
        initView(context);
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.HotChannelRecommend));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(1, R.drawable.groups_create);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else {
                    Bundle args = new Bundle();
                    presentFragment(new CreateGroupActivity(args));
                }
            }
        });
    }

    private void initView(Context context) {
        FrameLayout root = new FrameLayout(context);
        root.setLayoutParams(LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        fragmentView = root;
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        rv = new RecyclerListView(context);
        root.addView(rv, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(10), 0, AndroidUtilities.dp(10), 10));
        rv.setLayoutManager(new LinearLayoutManager(context));
        rv.addItemDecoration(TopBottomDecoration.getDefaultTopBottomCornerBg(10, 10, 8));
        adapter = new PageSelectionAdapter<Item, PageHolder>(context) {
            @NonNull
            @Override
            public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
                return new PageHolder(LayoutInflater.from(getContext()).inflate(R.layout.hot_group_item_recommend_list, parent, false), 0);
            }

            @Override
            public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull Item item) {
                final BackupImageView ivAvatar = (BackupImageView) holder.getView(R.id.ivAvatar);
                final MryTextView tvTitle = (MryTextView) holder.getView(R.id.tvTitle);
                final MryTextView tvDescription = (MryTextView) holder.getView(R.id.tvDescription);
                final MryRoundButton tvTag = (MryRoundButton) holder.getView(R.id.tvTag);
                final MryRoundButton btn = (MryRoundButton) holder.getView(R.id.btn);
                final MryTextView tvCount = (MryTextView) holder.getView(R.id.tvCount);
                final View divider = holder.getView(R.id.divider);
                tvCount.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));

                ivAvatar.setRoundRadius(AndroidUtilities.dp(5));
                ivAvatar.setImageResource(R.drawable.bg_comment_grey_line);
                boolean isInThisGroup = false;
                if (item.chat != null) {
                    AvatarDrawable avatarDrawable = new AvatarDrawable();
                    ivAvatar.setImage(ImageLocation.getForChat(item.chat, false), "50_50", "", avatarDrawable, item.chat);
                    tvTitle.setText(item.chat.title);
                    TLRPC.Chat targetChat = getMessagesController().getChat(item.chat.id);
                    isInThisGroup = targetChat != null && !targetChat.left;

                    tvCount.setText(String.valueOf(item.chat.participants_count));
                }
                if (isInThisGroup) {
                    btn.setPrimaryRadiusAdjustBoundsStrokeStyle();
                    btn.setStrokeColors(ColorStateList.valueOf(0xffDDA972));
                    btn.setTextColor(0xffDDA972);
                    btn.setText(LocaleController.getString(R.string.EnterGroup));
                } else {
                    btn.setBackgroundResource(R.mipmap.hot_group_list_btn);
                    btn.setTextColor(0xffffffff);
                    btn.setText(LocaleController.getString(R.string.JoinNow));
                }
                if (item.groupAbout != null) {
                    if (!TextUtils.isEmpty(item.groupAbout.about)) {
                        holder.setGone(tvDescription, false);
                        tvDescription.setText(item.groupAbout.about);
                    } else {
                        holder.setGone(tvDescription, true);
                    }
                    if (!TextUtils.isEmpty(item.groupAbout.groupType)) {
                        holder.setGone(tvTag, false);
                        tvTag.setPrimaryRoundFillStyle(AndroidUtilities.dp(5));
                        tvTag.setBackgroundColor(0x10DDA972);
                        tvTag.setTextColor(0xffDDA972);
                        tvTag.setStrokeData(1, 0xffDDA972);
                        tvTag.setText(item.groupAbout.groupType);
                    } else {
                        holder.setGone(tvTag, true);
                    }
                } else {
                    holder.setGone(tvTag, true);
                    holder.setGone(tvDescription, true);
                }
                btn.setOnClickListener(v -> clickBtn(item.chat));
                holder.setGone(divider, position == getDataCount() - 1);
            }

            @Override
            public void loadData(int page) {
                HotGroupRecommendActivity.this.getData(page);
            }
        };
        rv.setAdapter(adapter);
        adapter.emptyAttachView(root);
        adapter.showLoading();
        getData(adapter.getStartPage());
    }

    private void getData(int page) {
        TLRPCHotChannel.TL_GetHotGroups req = new TLRPCHotChannel.TL_GetHotGroups();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null && response instanceof TLRPCHotChannel.TL_HotGroups) {
//                ToastUtils.show(LocaleController.getString(R.string.FunctionInMaintenance));
                TLRPCHotChannel.TL_HotGroups res = (TLRPCHotChannel.TL_HotGroups) response;
                List<Item> data = new ArrayList<>();
                for (TLRPCHotChannel.TL_HotGroupAbout a : res.getPeers()) {
                    data.add(new Item(a));
                }
                for (int i = 0; i < res.getChats().size(); i++) {
                    if (i < data.size()) {
                        data.get(i).chat = res.getChats().get(i);
                    }
                }
                if (adapter != null) {
                    adapter.addData(data);
                }
            } else {
                ToastUtils.show(R.string.NetworkError);
                if (adapter != null) {
                    adapter.showError(LocaleController.getString(R.string.NetworkError));
                }
            }
        })), classGuid);
    }

    private void clickBtn(TLRPC.Chat chat) {
        if (chat == null) return;
        TLRPC.Chat targetChat = getMessagesController().getChat(chat.id);
        if (targetChat != null) {
            if (targetChat.kicked) {
                WalletDialogUtil.showConfirmBtnWalletDialog(HotGroupRecommendActivity.this, LocaleController.getString(R.string.CannotJoinGroupWhenKickedOut));
                return;
            } else if (!targetChat.left) {
                Bundle args = new Bundle();
                args.putInt("chat_id", targetChat.id);
                presentFragment(new ChatActivity(args));
                return;
            }
        }
        joinChannel(chat);
    }

    /**
     * 加入群组
     */
    private void joinChannel(final TLRPC.Chat channel) {
        final TLRPC.TL_channels_joinChannel req = new TLRPC.TL_channels_joinChannel();
        req.channel = MessagesController.getInputChannel(channel);
        final int currentAccount = UserConfig.selectedAccount;
        AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setOnCancelListener(dialog -> {
            getConnectionsManager().cancelRequestsForGuid(classGuid);
        });
        progressDialog.show();
        int reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
            if (error != null) {
                AndroidUtilities.runOnUIThread(() -> {
                    if (progressDialog != null) progressDialog.dismiss();
                    WalletDialogUtil.showConfirmBtnWalletDialog(HotGroupRecommendActivity.this, LocaleController.getString("Tips", R.string.Tips),
                            LocaleController.getString(R.string.discovery_join_group_error), false, null, null);
                });
                return;
            }
            boolean hasJoinMessage = false;
            TLRPC.Updates updates = (TLRPC.Updates) response;
            for (int a = 0; a < updates.updates.size(); a++) {
                TLRPC.Update update = updates.updates.get(a);
                if (update instanceof TLRPC.TL_updateNewChannelMessage) {
                    if (((TLRPC.TL_updateNewChannelMessage) update).message.action instanceof TLRPC.TL_messageActionChatAddUser) {
                        hasJoinMessage = true;
                        break;
                    }
                }
            }
            MessagesController.getInstance(currentAccount).processUpdates(updates, false);
            if (!hasJoinMessage) {
                MessagesController.getInstance(currentAccount).generateJoinMessage(channel.id, true);
            }
            AndroidUtilities.runOnUIThread(() -> {
                if (progressDialog != null) progressDialog.dismiss();
                MessagesController.getInstance(currentAccount).loadFullChat(channel.id, 0, true);
                WalletDialogUtil.showSingleBtnWalletDialog(HotGroupRecommendActivity.this,
                        LocaleController.getString("Tips", R.string.Tips),
                        LocaleController.getString(R.string.discovery_join_group_success),
                        LocaleController.getString(R.string.OK),
                        false,
                        (dialog, which) -> {
                            channel.left = false;
                            Bundle args = new Bundle();
                            args.putInt("chat_id", channel.id);
                            presentFragment(new ChatActivity(args));
                        },
                        null);
                getData(adapter.getStartPage());
            }, 1000);
            MessagesStorage.getInstance(currentAccount).updateDialogsWithDeletedMessages(new ArrayList<>(), null, true, channel.id);
        });
        progressDialog.setOnCancelListener(dialog -> {
            getConnectionsManager().cancelRequest(reqId, true);
        });
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        rv = null;
        if (adapter != null) {
            adapter.destroy();
            adapter = null;
        }
    }

    private static class Item {
        TLRPC.Chat chat;
        TLRPCHotChannel.TL_HotGroupAbout groupAbout;

        Item(TLRPCHotChannel.TL_HotGroupAbout groupAbout) {
            this.groupAbout = groupAbout;
        }
    }
}
