package com.bjz.comm.net.mvp.model;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespFcAlbumListBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

import io.reactivex.Observable;

public class FCPageAlbumListModel implements BaseFcContract.IFcPageAlbumListModel {
    private static final String TAG = FCPageAlbumListModel.class.getSimpleName();

    @Override
    public void getAlbumList(int userId, long id, int limit, DataListener<BResponse<ArrayList<RespFcAlbumListBean>>> listener) {
        Observable<BResponse<ArrayList<RespFcAlbumListBean>>> observable = ApiFactory.getInstance().getApiMomentForum().getFcAlbumList(userId, id, limit);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void unSubscribeTask() {
        RxHelper.getInstance().unSubscribeTask(TAG);
    }
}
