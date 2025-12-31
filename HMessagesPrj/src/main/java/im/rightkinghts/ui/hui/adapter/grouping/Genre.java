package im.rightkinghts.ui.hui.adapter.grouping;


import java.util.List;

import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.expand.models.ExpandableGroup;

public class Genre extends ExpandableGroup<Artist> {

    private int groupId;
    private int orderId;

    public Genre(TLRPCContacts.TL_contactsGroupInfo groupInfo, List<Artist> items) {
        super(groupInfo.title, items);
        this.groupId = groupInfo.group_id;
        this.orderId = groupInfo.order_id;
    }

    public int getGroupId() {
        return this.groupId;
    }

    public int getOrderId() {
        return this.orderId;
    }

    public int getOnlineCount() {
        int onlineCount = 0;
        MessagesController messagesController = MessagesController.getInstance(UserConfig.selectedAccount);
        for (Artist artist : getItems()) {
            TLRPC.User user = messagesController.getUser(artist.getUserId());
            if (user.id == UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId() || user.status != null && user.status.expires > ConnectionsManager.getInstance(UserConfig.selectedAccount).getCurrentTime() || MessagesController.getInstance(UserConfig.selectedAccount).onlinePrivacy.containsKey(user.id)) {
                onlineCount++;
            }
        }
        return onlineCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Genre)) {
            return false;
        }
        Genre genre = (Genre) o;
        return this.groupId == genre.getGroupId();
    }

    @Override
    public int hashCode() {
        int result = getTitle() != null ? getTitle().hashCode() : 0;
        return 31 * result;
//        return groupId;
    }
}

