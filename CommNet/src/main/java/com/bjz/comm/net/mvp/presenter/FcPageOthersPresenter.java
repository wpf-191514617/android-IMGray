package com.bjz.comm.net.mvp.presenter;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespOthersFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.model.FcPageOthersModel;
import com.bjz.comm.net.utils.RxHelper;

/**
 * 非关注好友朋友圈
 */
public class FcPageOthersPresenter implements BaseFcContract.IFcPageOthersPresenter {
    private BaseFcContract.IFcPageOthersView mView;
    private FcPageOthersModel model = null;

    public FcPageOthersPresenter(BaseFcContract.IFcPageOthersView view) {
        this.mView = view;
        if (model == null) {
            model = new FcPageOthersModel();
        }
    }


    @Override
    public void getActionCount(long userId) {
        model.getActionCount(userId, new DataListener<BResponse<RespFcUserStatisticsBean>>() {
            @Override
            public void onResponse(BResponse<RespFcUserStatisticsBean> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.getActionCountSucc(result.Data);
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
    public void checkIsFollowed(long followUID) {
        model.checkIsFollowed(followUID, new DataListener<BResponse<Boolean>>() {
            @Override
            public void onResponse(BResponse<Boolean> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.checkIsFollowedSucc(result.Data);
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
    public void getFCList(int limit, long forumID, long userId, int roundNum) {
        model.getFCList(limit, forumID, userId, roundNum, new DataListener<BResponse<RespOthersFcListBean>>() {
            @Override
            public void onResponse(BResponse<RespOthersFcListBean> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.getFCListSucc(result.Code, result.Data);
                    } else {
                        mView.getFCListFailed(result.Message);
                    }

                } else {
                    mView.getFCListFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getFCListFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void unSubscribeTask() {
        model.unSubscribeTask();
    }
}
