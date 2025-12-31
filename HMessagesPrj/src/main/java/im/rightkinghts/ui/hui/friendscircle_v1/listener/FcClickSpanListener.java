package im.rightkinghts.ui.hui.friendscircle_v1.listener;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;

import com.bjz.comm.net.bean.FCEntitysResponse;
import com.bjz.comm.net.expandViewModel.LinkType;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.browser.Browser;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.view.expandTextView.ExpandableTextView;


/**
 * 处理朋友圈文字内容的点击事件
 */
public class FcClickSpanListener implements ExpandableTextView.OnLinkClickListener {

    private final Context mContext;
    private final int mGuid;
    private FcItemActionClickListener listener;

    public FcClickSpanListener(Context context, int guid, FcItemActionClickListener listener) {
        this.mContext = context;
        this.mGuid = guid;
        this.listener = listener;
    }

    @Override
    public void onLinkClickListener(LinkType type, String content, String selfContent, FCEntitysResponse entityPosition) {
        switch (type) {
            case LINK_TYPE:
                if (!TextUtils.isEmpty(content) && mContext != null) {
                    if ((content.contains("tel:") && TextUtils.isDigitsOnly(content.replace("tel:", ""))) || TextUtils.isDigitsOnly(content)) {//电话号码
                        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse(content));
                        mContext.startActivity(intent);
                    } else {//url
                        if (Browser.isInternalUrl(content, null)) {
                            Browser.openUrl(mContext, content, true);
                        } else {
                            String realUrl = content;
                            if (!realUrl.contains("://") && (!realUrl.startsWith("http://") || !realUrl.startsWith("https://"))) {
                                realUrl = "http://" + realUrl;
                            }
                            Intent intent = new Intent();
                            intent.setAction("android.intent.action.VIEW");
                            Uri content_url = Uri.parse(realUrl);
                            intent.setData(content_url);
                            mContext.startActivity(intent);
                        }
                    }
                }
                break;
            case MENTION_TYPE:
                if (entityPosition != null) {
                    getUserInfo(entityPosition);
                }
                break;
            case SELF:

                break;
        }
    }

    /**
     * @param fcEntitysResponse
     *
     * @create-date 2019/11/4 11:32
     * <p>
     * @description 获取用户信息
     */
    private void getUserInfo(FCEntitysResponse fcEntitysResponse) {
        boolean clientActivated = UserConfig.getInstance(UserConfig.selectedAccount).isClientActivated();
        if (!clientActivated) {
            return;
        }
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(UserConfig.selectedAccount);
        MessagesController messagesController = MessagesController.getInstance(UserConfig.selectedAccount);
        if (connectionsManager != null && messagesController != null && mGuid != 0) {
            TLRPC.TL_users_getFullUser req = new TLRPC.TL_users_getFullUser();
            TLRPC.TL_inputUser user = new TLRPC.TL_inputUser();
            user.user_id = fcEntitysResponse.getUserID();
            user.access_hash = fcEntitysResponse.getAccessHash();
            req.id = user;
            int reqId = connectionsManager.sendRequest(req, (response, error) -> {
                if (error == null) {
                    AndroidUtilities.runOnUIThread(() -> {
                        TLRPC.UserFull userFull = (TLRPC.UserFull) response;
                        MessagesController.getInstance(UserConfig.selectedAccount).putUser(userFull.user, false);
                        Bundle bundle = new Bundle();//跳转个人信息页面
                        bundle.putInt("user_id", userFull.user.id);
                        if (listener != null) {
                            listener.onPresentFragment(new NewProfileActivity(bundle));
                        }
                    });
                }
            });
            connectionsManager.bindRequestToGuid(reqId, mGuid);
        }
    }
}
