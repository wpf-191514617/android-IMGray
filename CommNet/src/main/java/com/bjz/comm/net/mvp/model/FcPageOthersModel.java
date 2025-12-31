package com.bjz.comm.net.mvp.model;


import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespOthersFcListBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.utils.RxHelper;

import io.reactivex.Observable;

/**
 * 非关注好友朋友圈
 */
public class FcPageOthersModel implements BaseFcContract.IFcPageOthersModel {
    private static final String TAG = FcPageOthersModel.class.getSimpleName();

    @Override
    public void getActionCount(long userId, DataListener<BResponse<RespFcUserStatisticsBean>> listener) {
        Observable<BResponse<RespFcUserStatisticsBean>> observable = ApiFactory.getInstance().getApiMomentForum().getActionCount(userId);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void getFCList(int limit, long forumID, long userId, int roundNum, DataListener<BResponse<RespOthersFcListBean>> listener) {
        Observable<BResponse<RespOthersFcListBean>> observable = ApiFactory.getInstance().getApiMomentForum().getOthersFCList(limit, forumID, userId, roundNum);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void checkIsFollowed(long followUID, DataListener<BResponse<Boolean>> listener) {
        Observable<BResponse<Boolean>> observable = ApiFactory.getInstance().getApiMomentForum().checkUserIsFollowed(followUID);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }


    @Override
    public void unSubscribeTask() {
        RxHelper.getInstance().unSubscribeTask(TAG);
    }


}
