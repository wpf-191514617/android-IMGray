package com.bjz.comm.net.mvp.model;


import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.FcBgBean;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.utils.JsonCreateUtils;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

import io.reactivex.Observable;
import okhttp3.RequestBody;

/**
 * 朋友圈内容处理公共
 */
public class FcCommItemModel implements BaseFcContract.IFcCommItemModel {
    private static final String TAG = FcCommItemModel.class.getSimpleName();


    @Override
    public void getFcBackgroundUrl(long userId, DataListener<BResponse<FcBgBean>> listener) {
        Observable<BResponse<FcBgBean>> observable = ApiFactory.getInstance().getApiMomentForum().getFCBackground(userId);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doFollow(long followUID, DataListener<BResponseNoData> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("FollowUID", followUID)
                .getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doFollow(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doCancelFollowed(long followUID, DataListener<BResponseNoData> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("FollowUID", followUID)
                .getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doCancelFollowed(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doLike(long forumID, long forumUID, long commentID, long commentUID, DataListener<BResponse<FcLikeBean>> listener) {
        JsonCreateUtils.MapForJsonObject build = JsonCreateUtils.build();
//        build.addParam("ForumID", forumID)
//                .addParam("ForumUID", forumUID)
//                .addParam("UpDown", 1);//1点赞2踩
//        if (commentID != -1 && commentUID != -1) {
//            build.addParam("CommentID", commentID)
//                    .addParam("CommentUID", commentUID);
//        }
        build.addParam("ForumID", forumID)
                .addParam("UpDown", 1);//1点赞2踩
        if (commentID != -1 && commentUID != -1) {
            build.addParam("CommentID", commentID);
        }
        RequestBody requestBody = build.getHttpBody();
        Observable<BResponse<FcLikeBean>> observable = ApiFactory.getInstance().getApiMomentForum().doLike(requestBody);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doCancelLike(long forumID, long forumUID, long commentID, long commentUID, DataListener<BResponse<FcLikeBean>> listener) {
        JsonCreateUtils.MapForJsonObject build = JsonCreateUtils.build();
        build.addParam("ForumID", forumID);
        build.addParam("ForumUID", forumUID);
        if (commentID != -1 && commentUID != -1) {
            build.addParam("CommentID", commentID);
            build.addParam("CommentUID", commentUID);
        }
        RequestBody requestBody = build.getHttpBody();
        Observable<BResponse<FcLikeBean>> observable = ApiFactory.getInstance().getApiMomentForum().doCancelLike(requestBody);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doDeleteItem(long forumID, DataListener<BResponseNoData> listener) {
        RequestBody requestBody = JsonCreateUtils.build().addParam("ForumID", forumID).getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doDeleteItem(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doIgnoreItem(long forumID, DataListener<BResponseNoData> listener) {
        RequestBody requestBody = JsonCreateUtils.build().addParam("ForumID", forumID).getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doIgnoreItem(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doSetItemPermission(long forumID, int permission, DataListener<BResponseNoData> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("ForumID", forumID)
                .addParam("Permission", permission)
                .getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().doSetItemPermission(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, listener::onResponse, listener::onError);
    }


    @Override
    public void doAddIgnoreUser(ArrayList<FcIgnoreUserBean> ignores, DataListener<BResponse<ArrayList<FcIgnoreUserBean>>> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("Ignores", ignores)
                .getHttpBody();
        Observable<BResponse<ArrayList<FcIgnoreUserBean>>> observable = ApiFactory.getInstance().getApiMomentForum().doAddIgnoreUser(requestBody);
        RxHelper.getInstance().sendCommRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doDeleteIgnoreUser(ArrayList<FcIgnoreUserBean> ignores, DataListener<BResponse<ArrayList<FcIgnoreUserBean>>> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("Ignores", ignores)
                .getHttpBody();
        Observable<BResponse<ArrayList<FcIgnoreUserBean>>> observable = ApiFactory.getInstance().getApiMomentForum().doDeleteIgnoreUser(requestBody);
        RxHelper.getInstance().sendCommRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doReply(RequestReplyFcBean bean, DataListener<BResponse<FcReplyBean>> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("ForumID", bean.getForumID())
                .addParam("ForumUser", bean.getForumUser())
                .addParam("SupID", bean.getSupID())
                .addParam("SupUser", bean.getSupUser())
                .addParam("ReplayID", bean.getReplayID())
                .addParam("ReplayUID", bean.getReplayUID())
                .addParam("Content", bean.getContent())
                .addParam("Entitys", bean.getEntitys())
                .getHttpBody();
        Observable<BResponse<FcReplyBean>> observable = ApiFactory.getInstance().getApiMomentForum().replyForum(requestBody);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void doDeleteComment(long commentID, long forumID, long forumUser, DataListener<BResponseNoData> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("CommentID", commentID)
                .addParam("ForumID", forumID)
                .addParam("ForumUser", forumUser)
                .getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().deleteReplyForum(requestBody);
        RxHelper.getInstance().sendRequestNoData(TAG, observable, listener::onResponse, listener::onError);
    }


    @Override
    public void unSubscribeTask() {
        RxHelper.getInstance().unSubscribeTask(TAG);
    }


}
