package com.bjz.comm.net.mvp.presenter;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.RespFcLikesBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.RespFcReplyBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.model.FcPageDetailModel;
import com.bjz.comm.net.utils.RxHelper;

/**
 * 朋友圈详情页
 */
public class FcPageDetailPresenter implements BaseFcContract.IFcPageDetailPresenter {
    BaseFcContract.IFcPageDetailView mView;
    private FcPageDetailModel model = null;

    public FcPageDetailPresenter(BaseFcContract.IFcPageDetailView view) {
        this.mView = view;
        if (model == null) {
            model = new FcPageDetailModel();
        }
    }

    @Override
    public void unSubscribeTask() {
        model.unSubscribeTask();
    }

    @Override
    public void getDetail(long forumID, long forumUserId) {
        model.getDetail(forumID, forumUserId, new DataListener<BResponse<RespFcListBean>>() {
            @Override
            public void onResponse(BResponse<RespFcListBean> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.getDetailSucc(result.Data);
                    } else {
                        mView.getDetailFailed(result.Message);
                    }
                } else {
                    mView.getDetailFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getDetailFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void getComments(long forumID, long commentId, long forumUserId, int limit) {
        model.getComments(forumID, commentId, forumUserId, limit, new DataListener<BResponse<RespFcReplyBean>>() {
            @Override
            public void onResponse(BResponse<RespFcReplyBean> result) {
                if (result != null && result.Data != null) {
                    if (result.isState()) {
                        mView.getCommentsSucc(result.Data.getComments());
                    } else {
                        mView.getCommentsFailed(result.Message);
                    }
                } else {
                    mView.getCommentsFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getCommentsFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void getReplyList(FcReplyBean parentFcReplyBean, int parentFcReplyPosition, long commentId, int limit) {
        model.getReplyList(parentFcReplyBean, commentId, limit, new DataListener<BResponse<RespFcReplyBean>>() {
            @Override
            public void onResponse(BResponse<RespFcReplyBean> result) {
                if (result != null && result.Data != null) {
                    if (result.isState()) {
                        mView.getReplyListSucc(parentFcReplyBean, parentFcReplyPosition, result.Data.getComments());
                    } else {
                        mView.getReplyListFailed(parentFcReplyBean, parentFcReplyPosition, result.Message);
                    }
                } else {
                    mView.getReplyListFailed(parentFcReplyBean, parentFcReplyPosition, null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getReplyListFailed(parentFcReplyBean, parentFcReplyPosition, RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void getLikeUserList(long forumId, long thumbId, int limit) {
        model.getLikeUserList(forumId, thumbId, limit, new DataListener<BResponse<RespFcLikesBean>>() {
            @Override
            public void onResponse(BResponse<RespFcLikesBean> result) {
                if (result != null && result.Data != null) {
                    if (result.isState()) {
                        mView.getLikeUserListSucc(result.Data);
                    } else {
                        mView.getLikeUserListFiled(result.Message);
                    }
                } else {
                    mView.getLikeUserListFiled(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getLikeUserListFiled(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }
}
