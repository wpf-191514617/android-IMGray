package com.bjz.comm.net.mvp.model;


import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.utils.JsonCreateUtils;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

import io.reactivex.Observable;
import okhttp3.RequestBody;

/**
 * 我的朋友圈
 */
public class FcPageMineModel implements BaseFcContract.IFcPageMineModel {
    private static final String TAG = FcPageMineModel.class.getSimpleName();

    @Override
    public void getFCList(int limit, long forumID, DataListener<BResponse<ArrayList<RespFcListBean>>> listener) {
        Observable<BResponse<ArrayList<RespFcListBean>>> observable = ApiFactory.getInstance().getApiMomentForum().getMyFCList(limit, forumID);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void getActionCount(long userId, DataListener<BResponse<RespFcUserStatisticsBean>> listener) {
        Observable<BResponse<RespFcUserStatisticsBean>> observable = ApiFactory.getInstance().getApiMomentForum().getActionCount(userId);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void setFcBackground(String homeBackground, DataListener<BResponseNoData> listener) {
        RequestBody requestBody = JsonCreateUtils.build()
                .addParam("HomeBackground", homeBackground)
                .getHttpBody();
        Observable<BResponseNoData> observable = ApiFactory.getInstance().getApiMomentForum().setFcBackground(requestBody);
        RxHelper.getInstance().sendCommRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void unSubscribeTask() {
        RxHelper.getInstance().unSubscribeTask(TAG);
    }


}
