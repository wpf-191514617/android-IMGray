package com.bjz.comm.net.api;

import com.bjz.comm.net.bean.ResponseAccessTokenBean;
import com.bjz.comm.net.bean.ResponseBaiduTranslateBean;

import io.reactivex.Observable;
import okhttp3.RequestBody;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface ApiTranslate {


    @POST
    Observable<ResponseAccessTokenBean> accessToken(
            @Url String url,
            @Query("grant_type") String grant_type,
            @Query("client_id") String client_id,
            @Query("client_secret") String client_secret
    );

    @POST
    Observable<ResponseBaiduTranslateBean> translate(
            @Url String url,
            @Body RequestBody body
    );

    @POST
    @Headers({"format:pcm", "rate:16000"})
    Observable<ResponseBaiduTranslateBean> translate(
            @Url String url,
            @Body RequestBody body,
            @Query("cuid") String cuid,
            @Query("token") String token,
            @Query("dev_pid") int dev_pid,
            @Query("lan") long lan
    );
}
