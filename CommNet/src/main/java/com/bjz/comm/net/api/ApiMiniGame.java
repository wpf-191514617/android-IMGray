package com.bjz.comm.net.api;

import java.util.HashMap;

import io.reactivex.Observable;
import okhttp3.ResponseBody;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.QueryMap;
import retrofit2.http.Streaming;
import retrofit2.http.Url;

/**
 * 游戏相关
 */
public interface ApiMiniGame {

    /**
     * 获取小游戏大厅列表
     *
     * @param map
     * @return
     */
    @GET("api/v1/public/gameList")
    Observable<String> getList(
            @QueryMap HashMap<String, Object> map
    );

    /**
     * 下载wgt文件
     *
     * @return
     */
    @Headers("RequestUrl:self")
    @Streaming
    @GET
    Observable<ResponseBody> downloadZip(
            @Url String url
    );
}
