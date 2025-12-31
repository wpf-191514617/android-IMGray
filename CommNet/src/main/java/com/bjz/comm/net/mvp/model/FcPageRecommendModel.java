package com.bjz.comm.net.mvp.model;


import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

import io.reactivex.Observable;

/**
 * 朋友圈推荐
 */
public class FcPageRecommendModel implements BaseFcContract.IFcPageRecommendModel {
    private static final String TAG = FcPageRecommendModel.class.getSimpleName();

    @Override
    public void getFcList(int limit, long forumID, DataListener<BResponse<ArrayList<RespFcListBean>>> listener) {
        Observable<BResponse<ArrayList<RespFcListBean>>> observable = ApiFactory.getInstance().getApiMomentForum().getHomePageRecommendList(limit, forumID);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }


    @Override
    public void unSubscribeTask() {
        RxHelper.getInstance().unSubscribeTask(TAG);
    }


}
