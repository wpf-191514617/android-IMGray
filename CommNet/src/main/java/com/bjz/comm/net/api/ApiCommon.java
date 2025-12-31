package com.bjz.comm.net.api;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.IPResponse;

import java.util.ArrayList;

import io.reactivex.Observable;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Streaming;
import retrofit2.http.Url;

/**
 * 朋友圈公共
 */
public interface ApiCommon {

    /**
     * 判断ip在国内还是国外
     *
     * @param url
     * @return
     */
    @Deprecated
    @GET
    @Headers({"BaseUrl:self"})
//使用自己的url，不做替换
    Observable<IPResponse> getIpLocation(
            @Url String url
    );

    /**
     * 获取上传的地址
     *
     * @param location
     * @return
     */
    @GET("basesvc/uploadurl")
    Observable<BResponse<ArrayList<String>>> getUploadAddr(
            @Query("Location") int location
    );

    /**
     * 上传文件
     *
     * @param url
     * @param body
     * @return
     */
    @POST
    @Headers({"BaseUrl:self"})
    Observable<BResponse<FcMediaResponseBean>> uploadFile(
            @Url String url,
            @Body RequestBody body
    );


    /**
     * 下载图片
     *
     * @param fileUrl
     * @return
     */
    @Streaming
    @GET
    @Headers({"BaseUrl:self"})
    Observable<ResponseBody> downloadImg(@Url String fileUrl);

    /**
     * 获取发现页轮播图数据
     */
    @GET()
    @Headers({"BaseUrl:self"})
    Observable<ResponseBody> getDiscoveryPageBannerData(@Url String url);
}
