package com.bjz.comm.net.mvp.presenter;

import android.text.TextUtils;
import android.util.Log;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.UrlConstant;
import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.IPResponse;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.model.FcCommonModel;
import com.bjz.comm.net.utils.FileUtils;
import com.bjz.comm.net.utils.RxHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import io.reactivex.Observable;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;

/**
 * 朋友圈公共
 */
public class FcCommonPresenter implements BaseFcContract.IFcCommPresenter {
    private String TAG = FcCommonPresenter.class.getSimpleName();
    BaseFcContract.IFcCommView mView;
    private FcCommonModel model = null;
    private String uploadUrl;

    public FcCommonPresenter(BaseFcContract.IFcCommView view) {
        this.mView = view;
        if (model == null) {
            model = new FcCommonModel();
        }
    }

    @Override
    public void unSubscribeTask() {
        model.unSubscribeTask();
        uploadUrl = null;
    }

    @Override
    public void getUploadAddr(int location, File file, DataListener<BResponse<FcMediaResponseBean>> listener) {
        model.getUploadAddr(location, new DataListener<BResponse<ArrayList<String>>>() {//获取地址
            @Override
            public void onResponse(BResponse<ArrayList<String>> result) {
                if (result != null) {
                    if (result.isState() && result.Data != null) {
                        ArrayList<String> data = result.Data;
                        if (data.size() > 0 && !TextUtils.isEmpty(data.get(0))) {
                            uploadUrl = data.get(0) + UrlConstant.PUBLISH_FILE_UPLOAD_URL;
                            uploadFile(file, listener);
                        } else {
                            mView.getUploadUrlFailed(null);
                        }
                    } else {
                        mView.getUploadUrlFailed(result.Message);
                    }
                } else {
                    mView.getUploadUrlFailed(null);
                }
            }

            @Override
            public void onError(Throwable throwable) {
                mView.getUploadUrlFailed(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    @Override
    public void uploadFile(File file, DataListener<BResponse<FcMediaResponseBean>> listener) {
        if (TextUtils.isEmpty(uploadUrl)) {
            /**
             * 已弃用，jerry说的：你也把ip-api.com这个访问给去掉location 填 0 或1 都可以
             * @last-modifier: S
             * @last-modify-date: 2021/04/18
             */
            /*model.getIpLocation(new DataListener<IPResponse>() {//获取ip定位
                @Override
                public void onResponse(IPResponse result) {
                    if (result != null) {
                        if (TextUtils.equals(result.status, "success")) {
                            int location = 0;//0是大陆1是国外
                            if (!TextUtils.equals(result.countryCode, "CN")) {
                                location = 1;
                            }
                            getUploadAddr(location, file, listener);
                        }
                    } else {
                        mView.getUploadUrlFailed(null);
                    }
                }

                @Override
                public void onError(Throwable throwable) {
                    mView.getUploadUrlFailed(RxHelper.getInstance().getErrorInfo(throwable));
                }
            });*/
            getUploadAddr(0, file, listener);
        } else {
            if (listener == null) {
                model.uploadFile(uploadUrl, "file", FileUtils.getInstance().getPicName(file), file, new DataListener<BResponse<FcMediaResponseBean>>() {
                    @Override
                    public void onResponse(BResponse<FcMediaResponseBean> result) {
                        if (result != null) {
                            if (result.isState()) {
                                mView.onUploadFileSucc(result.Data, result.Message);
                            } else {
                                mView.onUploadFileError(result.Message);

                            }
                        } else {
                            mView.onUploadFileError(null);
                        }
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        mView.onUploadFileError(RxHelper.getInstance().getErrorInfo(throwable));
                    }
                });
            } else {
                model.uploadFile(uploadUrl, "file", FileUtils.getInstance().getPicName(file), file, listener);
            }
        }
    }

    @Override
    public void downloadFile(String url, String dirPath, String fileName) {
        if (BuildVars.LOG_VERSION) {
            Log.d("FcDownloadPic", "downloadFile ===> "
                    + " , url = " + url
                    + " , dirPath = " + dirPath
                    + " , fileName = " + fileName
            );
        }
        model.downloadFile(url, new DataListener<ResponseBody>() {
            @Override
            public void onResponse(ResponseBody result) {
                if (result != null) {
                    Observable.create((ObservableOnSubscribe<File>) emitter -> {
                        File file = saveFile(result, dirPath, fileName);
                        emitter.onNext(file);
                    })
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(new Observer<File>() {
                                @Override
                                public void onSubscribe(Disposable d) {

                                }

                                @Override
                                public void onNext(File file) {
                                    if (file != null) {
                                        mView.onDownloadFileSucc(file);
                                    } else {
                                        mView.onDownloadFileError("文件保存异常");
                                    }
                                }

                                @Override
                                public void onError(Throwable e) {
                                    mView.onDownloadFileError("文件保存异常");
                                }

                                @Override
                                public void onComplete() {

                                }
                            });
                }

            }

            @Override
            public void onError(Throwable throwable) {
                mView.onDownloadFileError(RxHelper.getInstance().getErrorInfo(throwable));
            }
        });
    }

    public File saveFile(ResponseBody response, String dirPath, String fileName) throws IOException {
        InputStream is = null;
        byte[] buf = new byte[2048];
        int len = 0;
        FileOutputStream fos = null;
        try {
            is = response.byteStream();
            long sum = 0;
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File file = new File(dir, fileName);
            fos = new FileOutputStream(file);
            while ((len = is.read(buf)) != -1) {
                sum += len;
                fos.write(buf, 0, len);
            }
            fos.flush();
            return file;
        } finally {
            try {
                response.close();
                if (is != null) is.close();
            } catch (IOException e) {
            }
            try {
                if (fos != null) fos.close();
            } catch (IOException e) {
            }

        }
    }
}
