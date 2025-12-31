package com.bjz.comm.net.mvp.presenter;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.model.FcPageRecommendModel;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

/**
 * 朋友圈推荐
 */
public class FcPageRecommendPresenter implements BaseFcContract.IFcPageRecommendPresenter {
    BaseFcContract.IFcPageRecommendView mView;
    private FcPageRecommendModel model = null;

    public FcPageRecommendPresenter(BaseFcContract.IFcPageRecommendView view) {
        this.mView = view;
        if (model == null) {
            model = new FcPageRecommendModel();
        }
    }


    @Override
    public void getFcList(int limit, long forumID) {
        model.getFcList(limit, forumID, new DataListener<BResponse<ArrayList<RespFcListBean>>>() {
            @Override
            public void onResponse(BResponse<ArrayList<RespFcListBean>> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.getFcListSucc(result.Data == null ? new ArrayList<>() : result.Data);
                    } else {
                        mView.getFcListFailed(result.Message);
                    }
                } else {
                    mView.getFcListFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getFcListFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }


    @Override
    public void unSubscribeTask() {
        model.unSubscribeTask();
    }
}
