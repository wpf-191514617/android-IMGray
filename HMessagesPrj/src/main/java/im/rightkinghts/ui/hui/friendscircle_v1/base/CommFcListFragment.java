package im.rightkinghts.ui.hui.friendscircle_v1.base;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.FcBgBean;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcVersionBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcCommItemPresenter;
import com.bjz.comm.net.utils.HttpUtils;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.friendscircle_v1.fcInterface.FcPageListRefreshListener;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPublishActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.FcDialogUtil;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcCommMenuDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcDoReplyDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;


public abstract class CommFcListFragment extends BaseFcFragment implements BaseFcContract.IFcCommItemView, FcDoReplyDialog.OnFcDoReplyListener {
    private String TAG = this.getClass().getSimpleName();
    protected RecyclerView.LayoutManager layoutManager;
    protected FcCommItemPresenter mCommItemPresenter;
    public FcVersionBean fcVersionBean;
    private FcPageListRefreshListener fcPageListRefreshListener;
    private FcCommMenuDialog dialogDeleteComment;
    private FcDoReplyDialog fcDoReplyDialog;

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mCommItemPresenter = new FcCommItemPresenter(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (fcDoReplyDialog != null) {
            fcDoReplyDialog.onDestroy();
        }
        if (mCommItemPresenter != null) {
            mCommItemPresenter.unSubscribeTask();
        }
    }

    public void setFcVersionBean(FcVersionBean fcVersionBean) {
        this.fcVersionBean = fcVersionBean;
    }

    public FcVersionBean getFcVersionBean() {
        return fcVersionBean;
    }

    public void setFcPageListRefreshListener(FcPageListRefreshListener fcPageListRefreshListener) {
        this.fcPageListRefreshListener = fcPageListRefreshListener;
    }

    public void startFcPublishActivity() {
        if (fcPageListRefreshListener != null) {
            fcPageListRefreshListener.startFcPublishActivity();
        } else {
            presentFragment(new FcPublishActivity());
        }
    }

    public void refreshDotStatus(int pageIndex) {
        if (fcPageListRefreshListener != null) {
            fcPageListRefreshListener.onRefreshed(pageIndex);
        }
    }

    /**
     * 显示删除评论dialog
     *
     * @param model
     * @param itemPosition
     * @param replyPosition
     */
    protected void showDeleteBottomSheet(RespFcListBean model, int itemPosition, int replyPosition) {
        if (getParentActivity() != null && model.getComments().get(replyPosition).getCreateBy() == getUserConfig().getCurrentUser().id) {
//            if (dialogDeleteComment == null) {
            List<String> list = new ArrayList<>();
            list.add(LocaleController.getString("Delete", R.string.Delete));
            dialogDeleteComment = new FcCommMenuDialog(getParentActivity(), list, null, Color.parseColor("#FFFF4D3B"), new FcCommMenuDialog.RecyclerviewItemClickCallBack() {
                @Override
                public void onRecyclerviewItemClick(int position) {
                    if (position == 0) {
                        deleteReply(model, itemPosition, replyPosition);
                    }
                }
            }, FcCommMenuDialog.STYLE_TRANS);
//            }
            if (dialogDeleteComment.isShowing()) {
                dialogDeleteComment.dismiss();
            } else {
                dialogDeleteComment.show();
            }
        }
    }

    protected void deleteReply(RespFcListBean model, int itemPosition, int replyPosition) {
        FcDialogUtil.chooseIsDeleteCommentDialog(this, dialog -> {
            doDeleteComment(model, itemPosition, replyPosition);
        }, null);
    }

    /**
     * 显示回复dialog
     *
     * @param hint
     * @param forumId
     * @param forumUId       发帖人id (排除自己是推荐人不能回复或评论)
     * @param isEnableAtUser 是否可以@
     * @param isComment      评论还是回复
     * @param isRecommend    是否是推荐帖子
     * @param requiredLevel  推荐帖子最低要求评论或回复等级
     */
    protected void showReplyFcDialog(String hint, long forumId, long forumUId, boolean isEnableAtUser, boolean isComment, boolean isRecommend, int requiredLevel) {
        if (fcDoReplyDialog == null) {
            fcDoReplyDialog = new FcDoReplyDialog(getParentActivity());
            fcDoReplyDialog.setListener(this);
        }
        fcDoReplyDialog.show(hint, forumId, isEnableAtUser, isComment);
    }

    @Override
    public void onPause() {
        dismissFcDoReplyDialog();
        super.onPause();
    }


    protected void dismissFcDoReplyDialog() {
        if (fcDoReplyDialog != null && fcDoReplyDialog.isShowing()) {
            fcDoReplyDialog.saveUnPostContent();
            fcDoReplyDialog.dismiss();
        }
    }

    @Override
    public void startFragment(BaseFragment baseFragment) {
        if (baseFragment != null) {
            presentFragment(baseFragment);
        }
    }

    /**
     * 设置用户头像
     *
     * @param backupImageView
     * @param userId
     */
    protected void setUserAvatarImg(BackupImageView backupImageView, long userId) {
        TLRPC.User mUser = getAccountInstance().getMessagesController().getUser((int) userId);
        KLog.d("---------用户" + (mUser == null));
        FileLog.d("头像不显示 " + (mUser == null));
        if (mUser != null) {
            AvatarDrawable avatarDrawable = new AvatarDrawable(mUser, true);
            backupImageView.setImage(ImageLocation.getForUser(mUser, false), "50_50", avatarDrawable, mUser);
        }
    }

    /**
     * 获取背景图片
     *
     * @return
     */
    protected void loadFcBackground(long id) {
        if (getUserConfig().getCurrentUser().id == id) {
            SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("systemConfig", Context.MODE_PRIVATE);
            String backStr = sharedPreferences.getString("fc_bg" + getUserConfig().getCurrentUser().id, "");
            KLog.d("-------getBG    " + backStr + "   ' " + "fc_bg" + getUserConfig().getCurrentUser().id);
            if (TextUtils.isEmpty(backStr)) {
                mCommItemPresenter.getFCBackground(id);
            } else {
                setFcBackground(backStr);
            }
        } else {
            mCommItemPresenter.getFCBackground(id);
        }
    }

    @Override
    public void getFcBackgroundSucc(FcBgBean result) {
        if (result != null) {
            if (TextUtils.isEmpty(result.getHomeBackground())) {
                setFcBackground("");
            } else {
                setFcBackground(HttpUtils.getInstance().getDownloadFileUrl() + result.getHomeBackground());
                if (getUserConfig().getCurrentUser().id == result.getUserID()) {
                    saveFcBackground(HttpUtils.getInstance().getDownloadFileUrl() + result.getHomeBackground());
                }
            }
        }
    }

    /**
     * 获取背景图片
     *
     * @return
     */
    protected void saveFcBackground(String path) {
        SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("systemConfig", Context.MODE_PRIVATE);
        boolean back = sharedPreferences.edit().putString("fc_bg" + getUserConfig().getCurrentUser().id, path).commit();
    }

    /**
     * 设置朋友圈背景
     *
     * @param path
     */
    protected void setFcBackground(String path) {
    }

    /**
     * 关注
     *
     * @param mRespFcListBean
     */
    protected void doFollow(int position, RespFcListBean mRespFcListBean) {
        mCommItemPresenter.doFollow(mRespFcListBean.getCreateBy(), position);
    }

    @Override
    public void doFollowSucc(long userId, int position, String msg) {
        FcToastUtils.show(LocaleController.getString("friendscircle_attention_user_succ", R.string.friendscircle_attention_user_succ));
        doFollowAfterViewChange(position, true);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcFollowStatusUpdate, TAG, userId, true);
    }

    @Override
    public void doFollowFailed(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_attention_user_fail", R.string.friendscircle_attention_user_fail) : msg);
    }

    /**
     * 点击关注或者取消关注后界面的变化
     */
    protected void doFollowAfterViewChange(int position, boolean isFollow) {
    }

    /**
     * 取消关注
     *
     * @param mRespFcListBean
     */
    protected void doCancelFollowed(int position, RespFcListBean mRespFcListBean) {
        mCommItemPresenter.doCancelFollowed(mRespFcListBean.getCreateBy(), position);
    }

    @Override
    public void doCancelFollowedSucc(long userId, int position, String msg) {
        FcToastUtils.show(msg);
        doFollowAfterViewChange(position, false);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcFollowStatusUpdate, TAG, userId, false);
    }

    @Override
    public void doCancelFollowedFailed(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_attention_user_cancel_fail", R.string.friendscircle_attention_user_cancel_fail) : msg);
    }

    /**
     * 点赞
     */
    protected void doLike(int position, RespFcListBean model) {
        mCommItemPresenter.doLike(model.getForumID(), getUserConfig().getCurrentUser().id, -1, -1, position);
    }

    @Override
    public void doLikeSucc(FcLikeBean data, long forumID, int position, String msg) {
        FcToastUtils.show(LocaleController.getString("SOKULF1", R.string.SOKULF1));
        doLikeAfterViewChange(position, true, data);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcLikeStatusUpdate, TAG, data, true);
    }

    @Override
    public void doLikeFailed(int position, String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail) : msg);
        doLikeAfterViewChange(position, false, null);
    }

    /**
     * 取消点赞
     */
    protected void doCancelLikeFc(int position, RespFcListBean mRespFcListBean) {
        mCommItemPresenter.doCancelLike(mRespFcListBean.getForumID(), mRespFcListBean.getCreateBy(), -1, -1, position);
    }

    @Override
    public void doCancelLikeSucc(FcLikeBean data, long forumID, int position, String msg) {
        FcToastUtils.show(LocaleController.getString("SOKUUF1", R.string.SOKUUF1));
        doLikeAfterViewChange(position, false, data);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcLikeStatusUpdate, TAG, data, false);
    }

    @Override
    public void doCancelLikeFailed(int position, String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail) : msg);
        doLikeAfterViewChange(position, false, null);
    }

    /**
     * 点赞或取消点赞后界面的变化
     */
    protected void doLikeAfterViewChange(int position, boolean isLike, FcLikeBean data) {
    }

    /**
     * 删除此条动态
     */
    protected void doDeleteItem(int position, RespFcListBean mRespFcListBean) {
        mCommItemPresenter.doDeleteItem(mRespFcListBean.getForumID(), position);
    }

    @Override
    public void doDeleteItemSucc(long forumID, int position, String msg) {
        FcToastUtils.show(LocaleController.getString("fc_delete_item_succ", R.string.fc_delete_item_succ));
        doDeleteItemAfterViewChange(forumID, position);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcIgnoreOrDeleteItem, TAG, forumID);
    }


    @Override
    public void doDeleteItemFailed(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("fc_delete_item_failed", R.string.fc_delete_item_failed) : msg);
    }

    /**
     * 删除一条朋友圈后界面的变化
     */
    protected void doDeleteItemAfterViewChange(long forumId, int position) {
    }

    /**
     * 设置私密状态
     *
     * @param mRespFcListBean
     * @param status
     */
    protected void setFcItemPermission(RespFcListBean mRespFcListBean, int status, int position) {
        mCommItemPresenter.doSetItemPermission(mRespFcListBean.getForumID(), status, position);
    }

    @Override
    public void doSetItemPermissionSucc(long forumId, int permission, int position, String msg) {
        if (permission == 1) {
            FcToastUtils.show(LocaleController.getString("fc_set_fc_content_public_succ", R.string.fc_set_fc_content_public_succ));
        } else if (permission == 2) {
            FcToastUtils.show(LocaleController.getString("fc_set_fc_content_private_succ", R.string.fc_set_fc_content_private_succ));
        }
        doSetItemPermissionAfterViewChange(forumId, permission, position);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcPermissionStatusUpdate, TAG, forumId, permission);
    }

    @Override
    public void doSetItemPermissionFailed(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_set_fail", R.string.friendscircle_set_fail) : msg);
    }

    /**
     * 设置一条朋友圈隐私、公开后界面的变化
     *
     * @param permission 1好友可见   2好友不可见
     * @param forumId
     * @param position
     */
    protected void doSetItemPermissionAfterViewChange(long forumId, int permission, int position) {
    }

    /**
     * 隐藏此条动态
     */
    protected void doIgnoreItem(int position, RespFcListBean mRespFcListBean) {
        mCommItemPresenter.doIgnoreItem(mRespFcListBean.getForumID(), position);
    }

    @Override
    public void doIgnoreItemSucc(long forumID, int position, String msg) {
        FcToastUtils.show(LocaleController.getString("friendscircle_hide_dynamic_success", R.string.friendscircle_hide_dynamic_success));
        doIgnoreItemAfterViewChange(forumID, position);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcIgnoreOrDeleteItem, TAG, forumID);

    }

    @Override
    public void doIgnoreItemFailed(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_hide_dynamic_fail", R.string.friendscircle_hide_dynamic_fail) : msg);
    }

    /**
     * 隐藏一条朋友圈后界面的变化
     */
    protected void doIgnoreItemAfterViewChange(long forumId, int position) {
    }

    /**
     * 添加忽略用户
     *
     * @param ignores
     */
    protected void doAddIgnoreUser(ArrayList<FcIgnoreUserBean> ignores) {
        mCommItemPresenter.doAddIgnoreUser(ignores);
    }

    @Override
    public void doAddIgnoreUserSucc(ArrayList<FcIgnoreUserBean> ignores, String msg) {
        FcToastUtils.show(msg);
        doSetIgnoreUserAfterViewChange(true, ignores);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcIgnoreUser, TAG, ignores);
    }

    @Override
    public void doAddIgnoreUserFailed(String msg) {
        FcToastUtils.show(msg);
    }

    /**
     * 取消忽略用户
     *
     * @param
     * @param ignores
     */
    private void doDeleteIgnoreUser(ArrayList<FcIgnoreUserBean> ignores) {
        mCommItemPresenter.doDeleteIgnoreUser(ignores);
    }

    @Override
    public void doDeleteIgnoreUserSucc(ArrayList<FcIgnoreUserBean> ignores, String msg) {
        FcToastUtils.show(msg);
        doSetIgnoreUserAfterViewChange(false, ignores);
    }

    @Override
    public void doDeleteIgnoreUserFiled(String msg) {
        FcToastUtils.show(msg);
    }

    /**
     * 设置对方朋友圈屏蔽后界面的变化
     */
    protected void doSetIgnoreUserAfterViewChange(boolean isIgnore, ArrayList<FcIgnoreUserBean> ignores) {
    }

    /**
     * 回复
     */
    public void doReplyFc(RequestReplyFcBean requestReplyFcBean, int replyParentPosition) {
        mCommItemPresenter.doReply(requestReplyFcBean, replyParentPosition);
    }

    @Override
    public void doReplySucc(FcReplyBean data, int replyParentPosition) {
        if (data != null && data.getReplayID() == data.getForumID() && data.getReplayUID() == data.getForumUser()) {//评论
            FcToastUtils.show(LocaleController.getString(R.string.friendscircle_home_comment_success));
        } else {//回复
            FcToastUtils.show(LocaleController.getString(R.string.friendscircle_home_reply_success));
        }
        doReplySuccAfterViewChange(data, replyParentPosition);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcReplyItem, TAG, data);
    }

    @Override
    public void doReplyFailed(int replyParentPosition, boolean isComment, String code, String msg) {
        if (TextUtils.isEmpty(msg)) {
            if (isComment) {//评论
                onError(LocaleController.getString(R.string.friendscircle_home_comment_fail));
            } else {//回复
                onError(LocaleController.getString(R.string.friendscircle_home_reply_fail));
            }
        } else {
            onError(msg);
        }
    }

    /**
     * 回复后界面的变化
     */
    protected void doReplySuccAfterViewChange(FcReplyBean data, int replyParentPosition) {
    }

    /**
     * 删除评论
     */
    public void doDeleteComment(RespFcListBean model, int itemPosition, int replyPosition) {
        ArrayList<FcReplyBean> comments = model.getComments();
        if (comments != null && comments.size() > 0) {
            FcReplyBean fcReplyBean = comments.get(replyPosition);
            if (fcReplyBean != null) {
                long commentID = fcReplyBean.getCommentID();
                long forumID = fcReplyBean.getForumID();
                long forumUser = fcReplyBean.getForumUser();
                mCommItemPresenter.doDeleteComment(commentID, forumID, forumUser, itemPosition, replyPosition);
            }
        }
    }

    @Override
    public void doDeleteReplySucc(long forumId, long commentId, int parentPosition, int childPosition) {
        FcToastUtils.show(LocaleController.getString(R.string.fc_delete_item_succ));
        doDeleteReplySuccAfterViewChange(forumId, commentId, parentPosition, childPosition);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcDeleteReplyItem, TAG, forumId, commentId);
    }

    /**
     * 回复后界面的变化
     */
    protected void doDeleteReplySuccAfterViewChange(long forumId, long commentId, int parentPosition, int childPosition) {
    }


    @Override
    public void onError(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_publish_server_busy", R.string.friendscircle_publish_server_busy) : msg);
    }

    public String getTAG() {
        return TAG;
    }
}
