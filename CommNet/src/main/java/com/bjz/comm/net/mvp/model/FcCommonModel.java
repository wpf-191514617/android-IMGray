package com.bjz.comm.net.mvp.model;


import com.bjz.comm.net.UrlConstant;
import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.IPResponse;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.utils.RxHelper;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.FileNameMap;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;

import io.reactivex.Observable;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;

/**
 * 朋友圈文件相关
 */
public class FcCommonModel implements BaseFcContract.IFcCommModel {
    private static final String TAG = FcCommonModel.class.getSimpleName();

    @Override
    public void unSubscribeTask() {
        RxHelper.getInstance().unSubscribeTask(TAG);
    }

    @Deprecated
    @Override
    public void getIpLocation(DataListener<IPResponse> listener) {
        Observable<IPResponse> observable = ApiFactory.getInstance().getApiCommon().getIpLocation(UrlConstant.GET_IP_LOCATION);
        RxHelper.getInstance().sendCommRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    @Override
    public void getUploadAddr(int location, DataListener<BResponse<ArrayList<String>>> listener) {
        Observable<BResponse<ArrayList<String>>> observable = ApiFactory.getInstance().getApiCommon().getUploadAddr(location);
        RxHelper.getInstance().sendRequest(TAG, observable, listener::onResponse, listener::onError);

    }

    @Override
    public void uploadFile(String url, String formKey, String name, File file, DataListener<BResponse<FcMediaResponseBean>> listener) {
        RequestBody fileBody = RequestBody.create(MediaType.parse(guessMimeType(file.getName())), file);
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("name", name)
                .addFormDataPart(formKey, file.getName(), fileBody)
                .build();
        Observable<BResponse<FcMediaResponseBean>> observable = ApiFactory.getInstance().getApiCommon().uploadFile(url, requestBody);
        RxHelper.getInstance().sendCommRequest(TAG, observable, listener::onResponse, listener::onError);
    }

    /**
     * 设置文件contentType
     *
     * @param path
     * @return
     */
    private String guessMimeType(String path) {
        FileNameMap fileNameMap = URLConnection.getFileNameMap();
        String contentTypeFor = null;
        try {
            contentTypeFor = fileNameMap.getContentTypeFor(URLEncoder.encode(path, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        if (contentTypeFor == null) {
            contentTypeFor = "application/octet-stream";
        }
        return contentTypeFor;
    }

    @Override
    public void downloadFile(String url, DataListener<ResponseBody> listener) {
        Observable<ResponseBody> observable = ApiFactory.getInstance().getApiCommon().downloadImg(url);
        RxHelper.getInstance().sendCommRequest(TAG, observable, listener::onResponse, listener::onError);
    }

}
