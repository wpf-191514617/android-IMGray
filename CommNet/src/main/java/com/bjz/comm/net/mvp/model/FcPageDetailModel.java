package com.bjz.comm.net.mvp.model;


import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.RespFcLikesBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.RespFcReplyBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.utils.RxHelper;

import io.reactivex.Observable;

/**
 * 朋友圈详情页
 */
public class FcPageDetailModel implements BaseFcContract.IFcPageDetailModel {
    private static final String TAG = FcPageDetailModel.class.getSimpleName();

    @Override
    public void unSubscribeTask() {
        RxHelper.getInstance().unSubscribeTask(TAG);
    }


    @Override
    public void getDetail(long forumID, long forumUserId, DataListener<BResponse<RespFcListBean>> listener) {
        Observable<BResponse<RespFcListBean>> observable = ApiFactory.getInstance().getApiMomentForum().getDetail(forumID, forumUserId);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void getComments(long forumID, long commentId, long forumUserId, int limit, DataListener<BResponse<RespFcReplyBean>> listener) {
        Observable<BResponse<RespFcReplyBean>> observable = ApiFactory.getInstance().getApiMomentForum().getComments(forumID, commentId, forumUserId, limit, 2);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void getReplyList(FcReplyBean parentFcReplyBean, long commentId, int limit, DataListener<BResponse<RespFcReplyBean>> listener) {
        Observable<BResponse<RespFcReplyBean>> observable = ApiFactory.getInstance().getApiMomentForum().getReplyList(parentFcReplyBean.getForumID(), commentId, parentFcReplyBean.getCommentID(), parentFcReplyBean.getCreateBy(), limit);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void getLikeUserList(long forumId, long thumbId, int limit, DataListener<BResponse<RespFcLikesBean>> listener) {
        Observable<BResponse<RespFcLikesBean>> observable = ApiFactory.getInstance().getApiMomentForum().getLikeUserList(forumId, thumbId, 1, limit);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }
}
