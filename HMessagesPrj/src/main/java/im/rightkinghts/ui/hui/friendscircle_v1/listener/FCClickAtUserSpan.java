package im.rightkinghts.ui.hui.friendscircle_v1.listener;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextPaint;
import android.view.View;
import android.widget.TextView;

import com.bjz.comm.net.bean.FCEntitysResponse;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPageOthersActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanAtUserCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickAtUserSpan;


/**
 * 自定义朋友圈@好友点击操作
 */
public class FCClickAtUserSpan extends ClickAtUserSpan {
    private SpanAtUserCallBack spanClickCallBack;
    private FCEntitysResponse mFcEntitysResponse;
    private int guid;

    public FCClickAtUserSpan(int guid, FCEntitysResponse FCEntitysResponse, int color, SpanAtUserCallBack spanClickCallBack) {
        super(FCEntitysResponse, color, spanClickCallBack);
        this.spanClickCallBack = spanClickCallBack;
        this.guid = guid;
        this.mFcEntitysResponse = FCEntitysResponse;
    }

    @Override
    public void onClick(View view) {
        super.onClick(view);
        if (view instanceof TextView) {
            ((TextView) view).setHighlightColor(Color.TRANSPARENT);
        }
        if (spanClickCallBack != null && mFcEntitysResponse != null && mFcEntitysResponse.getUserID() != 0 && mFcEntitysResponse.getAccessHash() != 0) {
            spanClickCallBack.onPresentFragment(new FcPageOthersActivity(mFcEntitysResponse.getUserID(), mFcEntitysResponse.getAccessHash()));
//            getUserInfo();
        }
    }

    /**
     *
     * @create-date 2019/11/4 11:32
     * <p>
     * @description 获取用户信息
     */
    private void getUserInfo() {
        boolean clientActivated = UserConfig.getInstance(UserConfig.selectedAccount).isClientActivated();
        if (!clientActivated) {
            return;
        }
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(UserConfig.selectedAccount);
        MessagesController messagesController = MessagesController.getInstance(UserConfig.selectedAccount);
        if (connectionsManager != null && messagesController != null && guid != 0) {
            TLRPC.TL_users_getFullUser req = new TLRPC.TL_users_getFullUser();
            TLRPC.TL_inputUser user = new TLRPC.TL_inputUser();
            user.user_id = mFcEntitysResponse.getUserID();
            user.access_hash = mFcEntitysResponse.getAccessHash();
            req.id = user;
            int reqId = connectionsManager.sendRequest(req, (response, error) -> {
                if (error == null) {
                    AndroidUtilities.runOnUIThread(() -> {
                        TLRPC.UserFull userFull = (TLRPC.UserFull) response;
                        MessagesController.getInstance(UserConfig.selectedAccount).putUser(userFull.user, false);
//                    if (userFull.user.self || userFull.user.contact) {
                        Bundle bundle = new Bundle();//跳转个人信息页面
                        bundle.putInt("user_id", userFull.user.id);
                        if (spanClickCallBack != null) {
                            spanClickCallBack.onPresentFragment(new NewProfileActivity(bundle));
                        }
//                    } else {
//                        Bundle bundle = new Bundle();//跳转添加好友页面
//                        bundle.putInt("from_type", AddContactsInfoActivity.FROM_USERNAME_SEARCH);
//                        mBaseFragment.presentFragment(new AddContactsInfoActivity(bundle, userFull.user));
//                    }
                    });
                }
            });
            connectionsManager.bindRequestToGuid(reqId, guid);
        }
    }

    @Override
    public void updateDrawState(TextPaint ds) {
        super.updateDrawState(ds);
    }

}