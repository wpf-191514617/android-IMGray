package com.bjz.comm.net.mvp.presenter;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.FcBgBean;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.model.FcCommItemModel;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

/**
 * 朋友圈公共请求类
 */
public class FcCommItemPresenter implements BaseFcContract.IFcCommItemPresenter {
    private String TAG = FcCommItemPresenter.class.getSimpleName();
    private BaseFcContract.IFcCommItemView mView;
    private final FcCommItemModel model;

    public FcCommItemPresenter(BaseFcContract.IFcCommItemView view) {
        this.mView = view;
        model = new FcCommItemModel();
    }

    @Override
    public void getFCBackground(long userId) {
        model.getFcBackgroundUrl(userId, new DataListener<BResponse<FcBgBean>>() {
            @Override
            public void onResponse(BResponse<FcBgBean> result) {
                if (result != null && result.isState()) {
                    mView.getFcBackgroundSucc(result.Data);
                }
            }

            @Override
            public void onError(Throwable throwable) {
//                mView.onError(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doFollow(long followUID, int position) {
        model.doFollow(followUID, new DataListener<BResponseNoData>() {
            @Override
            public void onResponse(BResponseNoData result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doFollowSucc(followUID, position, result.Message);
                    } else {
                        mView.doFollowFailed(result.Message);
                    }
                } else {
                    mView.doFollowFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doFollowFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doCancelFollowed(long followUID, int position) {
        model.doCancelFollowed(followUID, new DataListener<BResponseNoData>() {
            @Override
            public void onResponse(BResponseNoData result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doCancelFollowedSucc(followUID, position, result.Message);
                    } else {
                        mView.doCancelFollowedFailed(result.Message);
                    }
                } else {
                    mView.doCancelFollowedFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doCancelFollowedFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doLike(long forumID, long forumUID, long commentID, long commentUID, int position) {
        model.doLike(forumID, forumUID, commentID, commentUID, new DataListener<BResponse<FcLikeBean>>() {
            @Override
            public void onResponse(BResponse<FcLikeBean> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doLikeSucc(result.Data, forumID, position, result.Message);
                    } else {
                        mView.doLikeFailed(position, result.Message);
                    }
                } else {
                    mView.doLikeFailed(position, null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doLikeFailed(position, RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doCancelLike(long forumID, long forumUID, long commentID, long commentUID, int position) {
        model.doCancelLike(forumID, forumUID, commentID, commentUID, new DataListener<BResponse<FcLikeBean>>() {
            @Override
            public void onResponse(BResponse<FcLikeBean> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doCancelLikeSucc(result.Data, forumID, position, result.Message);
                    } else {
                        mView.doCancelLikeFailed(position, result.Message);
                    }
                } else {
                    mView.doCancelLikeFailed(position, null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doCancelLikeFailed(position, RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doDeleteItem(long forumID, int position) {
        model.doDeleteItem(forumID, new DataListener<BResponseNoData>() {
            @Override
            public void onResponse(BResponseNoData result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doDeleteItemSucc(forumID, position, result.Message);
                    } else {
                        mView.doDeleteItemFailed(result.Message);
                    }
                } else {
                    mView.doDeleteItemFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doDeleteItemFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doIgnoreItem(long forumID, int position) {
        model.doIgnoreItem(forumID, new DataListener<BResponseNoData>() {
            @Override
            public void onResponse(BResponseNoData result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doIgnoreItemSucc(forumID, position, result.Message);
                    } else {
                        mView.doIgnoreItemFailed(result.Message);
                    }
                } else {
                    mView.doDeleteItemFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doDeleteItemFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doSetItemPermission(long forumID, int permission, int position) {
        model.doSetItemPermission(forumID, permission, new DataListener<BResponseNoData>() {
            @Override
            public void onResponse(BResponseNoData result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doSetItemPermissionSucc(forumID, permission, position, result.Message);
                    } else {
                        mView.doSetItemPermissionFailed(result.Message);
                    }
                } else {
                    mView.doSetItemPermissionFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doSetItemPermissionFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }


    @Override
    public void doAddIgnoreUser(ArrayList<FcIgnoreUserBean> ignores) {
        model.doAddIgnoreUser(ignores, new DataListener<BResponse<ArrayList<FcIgnoreUserBean>>>() {
            @Override
            public void onResponse(BResponse<ArrayList<FcIgnoreUserBean>> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doAddIgnoreUserSucc(ignores, result.Message);
                    } else {
                        mView.onError(result.Message);
                    }
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.doAddIgnoreUserFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doDeleteIgnoreUser(ArrayList<FcIgnoreUserBean> ignores) {
        model.doDeleteIgnoreUser(ignores, new DataListener<BResponse<ArrayList<FcIgnoreUserBean>>>() {
            @Override
            public void onResponse(BResponse<ArrayList<FcIgnoreUserBean>> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doDeleteIgnoreUserSucc(ignores, result.Message);
                    } else {
                        mView.onError(result.Message);
                    }
                } else {
                    mView.onError(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.onError(RxHelper.getInstance().getErrorInfo(throwable));

            }
        });
    }

    @Override
    public void doReply(RequestReplyFcBean bean, int replyParentPosition) {
        model.doReply(bean, new DataListener<BResponse<FcReplyBean>>() {
            @Override
            public void onResponse(BResponse<FcReplyBean> result) {
                if (result != null) {
                    if (result.isState() && result.Data != null) {
                        mView.doReplySucc(result.Data, replyParentPosition);
                    } else {
                        mView.doReplyFailed(replyParentPosition, bean.getSupID() == 0 && bean.getSupUser() == 0, result.Code, result.Message);
                    }
                } else {
                    mView.doReplyFailed(replyParentPosition, bean.getSupID() == 0 && bean.getSupUser() == 0, null, null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.onError(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void doDeleteComment(long commentID, long forumID, long forumUser, int parentId, int childId) {
        model.doDeleteComment(commentID, forumID, forumUser, new DataListener<BResponseNoData>() {
            @Override
            public void onResponse(BResponseNoData result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.doDeleteReplySucc(forumID, commentID, parentId, childId);
                    } else {
                        mView.onError(result.Message);
                    }
                } else {
                    mView.onError(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.onError(RxHelper.getInstance().getErrorInfo(throwable));

            }
        });
    }


    @Override
    public void unSubscribeTask() {
        model.unSubscribeTask();
    }
}
