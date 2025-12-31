package com.bjz.comm.net.mvp.presenter;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.RespFcAlbumListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.model.FCPageAlbumListModel;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

/**
 * 获取朋友圈相册列表
 */
public class FCAlbumListPresenter implements BaseFcContract.IFcPageAlbumListPresenter {
    private BaseFcContract.IFcPageAlbumListView mView;
    private FCPageAlbumListModel model = null;

    public FCAlbumListPresenter(BaseFcContract.IFcPageAlbumListView view) {
        this.mView = view;
        if (model == null) {
            model = new FCPageAlbumListModel();
        }
    }

    @Override
    public void unSubscribeTask() {
        model.unSubscribeTask();
    }

    @Override
    public void getAlbumList(int userId, long id, int limit) {
        model.getAlbumList(userId, id, limit, new DataListener<BResponse<ArrayList<RespFcAlbumListBean>>>() {
            @Override
            public void onResponse(BResponse<ArrayList<RespFcAlbumListBean>> result) {
                if (result != null) {
                    if (result.isState()) {
                        mView.getAlbumListSucc(result.Data == null ? new ArrayList<>() : result.Data);
                    } else {
                        mView.getAlbumListFailed(result.Message);
                    }
                } else {
                    mView.getAlbumListFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getAlbumListFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }
}
