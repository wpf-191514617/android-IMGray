package com.bjz.comm.net.mvp.presenter;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.model.FcPageMineModel;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

/**
 * 我的朋友圈
 */
public class FcPageMinePresenter implements BaseFcContract.IFcPageMinePresenter {
    BaseFcContract.IFcPageMineView mView;
    private FcPageMineModel model = null;

    public FcPageMinePresenter(BaseFcContract.IFcPageMineView view) {
        this.mView = view;
        if (model == null) {
            model = new FcPageMineModel();
        }
    }


    @Override
    public void getFCList(int limit, long forumID) {
        model.getFCList(limit, forumID, new DataListener<BResponse<ArrayList<RespFcListBean>>>() {
            @Override
            public void onResponse(BResponse<ArrayList<RespFcListBean>> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.getFCListSucc(result.Data == null ? new ArrayList<>() : result.Data);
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
    public void setFcBackground(String homeBackground) {
        model.setFcBackground(homeBackground, new DataListener<BResponseNoData>() {
            @Override
            public void onResponse(BResponseNoData result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.setFcBackgroundSucc(homeBackground, result.Message);
                    } else {
                        mView.setFcBackgroundFailed(result.Message);
                    }
                } else {
                    mView.setFcBackgroundFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.setFcBackgroundFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }


    @Override
    public void unSubscribeTask() {
        model.unSubscribeTask();
    }
}
