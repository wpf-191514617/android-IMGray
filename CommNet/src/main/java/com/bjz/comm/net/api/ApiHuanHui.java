package com.bjz.comm.net.api;

import com.bjz.comm.net.bean.HuanHuiUploadFileResponseBean;

import io.reactivex.Observable;
import okhttp3.RequestBody;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * 换汇
 */
public interface ApiHuanHui {

    /**
     * 上传文件
     */
    @POST("pub/upload")
    Observable<HuanHuiUploadFileResponseBean> uploadFile(@Header("Accept") String accpet, @Header("Accept-Encoding") String encoding, @Body RequestBody body);


}
