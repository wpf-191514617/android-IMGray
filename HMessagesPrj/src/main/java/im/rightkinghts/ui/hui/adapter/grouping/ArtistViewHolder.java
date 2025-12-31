package im.rightkinghts.ui.hui.adapter.grouping;

import android.os.Bundle;
import android.view.View;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.expand.models.ExpandableGroup;
import im.rightkinghts.ui.expand.viewholders.ChildViewHolder;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.slidemenu.SwipeLayout;


public class ArtistViewHolder extends ChildViewHolder {

    private Artist artist;
    private Genre genre;
    private GenreAdapter adapter;
    private BackupImageView ivAvatar;
    private MryTextView tvName;
    private MryTextView tvStatus;
    private TLRPC.User user;

    public ArtistViewHolder(View itemView) {
        super(itemView);
        SwipeLayout swipeLayout = (SwipeLayout) itemView;
        swipeLayout.setItemWidth(AndroidUtilities.dp(86));
        View content = swipeLayout.getMainLayout();
        ivAvatar = content.findViewById(R.id.iv_item_artist_avatar);
        tvName = content.findViewById(R.id.list_item_artist_name);
        tvStatus = content.findViewById(R.id.list_item_artist_status);

        int[] rightColors = new int[]{
                0xfff74c31
        };
        String[] rightTexts = new String[]{
                LocaleController.getString(R.string.RemoveFromGrouping)
        };
        int[] rightTextColors = new int[]{
                0xffffffff
        };

        swipeLayout.setRightTexts(rightTexts);
        swipeLayout.setRightTextColors(rightTextColors);
        swipeLayout.setRightColors(rightColors);

        swipeLayout.setTextSize(AndroidUtilities.sp2px(14));

        swipeLayout.rebuildLayout();

        swipeLayout.setOnSwipeItemClickListener((left, index) -> {
            if (!left) {
                if (index == 0) {
                    if (genre.getGroupId() != 0) {
                        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(UserConfig.selectedAccount);
                        AlertDialog alertDialog = new AlertDialog(adapter.getActivity().getParentActivity(), 3);
                        TLRPCContacts.TL_setUserGroup req = new TLRPCContacts.TL_setUserGroup();
                        req.group_id = 0;
                        TLRPCContacts.TL_inputPeerUserChange inputPeer = new TLRPCContacts.TL_inputPeerUserChange();
                        inputPeer.access_hash = user.access_hash;
                        inputPeer.user_id = user.id;
                        inputPeer.fist_name = user.first_name;
                        req.users.add(inputPeer);
                        int reqId = connectionsManager.sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                            alertDialog.dismiss();
                            if (error == null) {
                                if (response instanceof TLRPC.TL_boolTrue) {
//                                    NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.groupingChanged);
                                } else {
                                    ToastUtils.show("移出失败，请稍后重试");
                                }
                            } else {
                                ToastUtils.show(error.text);
                            }
                        }));
                        connectionsManager.bindRequestToGuid(reqId, adapter.getActivity().getClassGuid());
                        alertDialog.setOnDismissListener(dialog1 -> connectionsManager.cancelRequest(reqId, true));
                        adapter.getActivity().showDialog(alertDialog);
                    }
                }
            }
        });

        content.setOnClickListener(v -> {
            if (!swipeLayout.isExpanded()) {
                if (user != null) {
                    Bundle bundle = new Bundle();
                    bundle.putInt("user_id", user.id);
                    adapter.getActivity().presentFragment(new NewProfileActivity(bundle));
                }
            } else {
                swipeLayout.collapseAll(true);
            }
        });
    }

    public void setUserData(Artist artist, Genre genre, GenreAdapter genreAdapter) {
        this.artist = artist;
        this.genre = genre;
        this.adapter = genreAdapter;
        initData();
    }

    private void initData() {
        SwipeLayout swipeLayout = (SwipeLayout) itemView;
        swipeLayout.setSwipeEnabled(genre.getGroupId() != 0);

        List<? extends ExpandableGroup> groups = adapter.getGroups();
        Genre genre = (Genre) groups.get(groups.size() - 1);
        if (this.genre.getGroupId() == genre.getGroupId()) {
            List<Artist> artists = this.genre.getItems();
            if (artist.getUserId() == artists.get(artists.size() - 1).getUserId()) {
                itemView.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
            }
        } else {
            itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        }

        user = MessagesController.getInstance(UserConfig.selectedAccount).getUser(artist.getUserId());
        if (user != null) {
            AvatarDrawable avatarDrawable = new AvatarDrawable(user);
            ivAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
            ivAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);

            tvName.setText(UserObject.getName(user));

            if (user.id == UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId() || user.status != null && user.status.expires > ConnectionsManager.getInstance(UserConfig.selectedAccount).getCurrentTime() || MessagesController.getInstance(UserConfig.selectedAccount).onlinePrivacy.containsKey(user.id)) {
                tvStatus.setTextColor(Theme.getColor(Theme.key_color_42B71E));
                tvStatus.setText(LocaleController.getString("Online", R.string.Online));
            } else {
                tvStatus.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
                tvStatus.setText(LocaleController.formatUserStatus(UserConfig.selectedAccount, user));
            }
        }
    }
}
