package com.bjz.comm.net.api;

import com.bjz.comm.net.bean.BResponseBool;
import com.bjz.comm.net.bean.MiniProgramBean;
import com.bjz.comm.net.bean.ResponseMProgramListBean;

import java.util.HashMap;

import io.reactivex.Observable;
import okhttp3.ResponseBody;
import retrofit2.http.GET;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;
import retrofit2.http.Streaming;

/**
 * 小程序相关
 */
public interface ApiMiniProgram {

    /**
     * 获取小程序商城首页列表
     *
     * @param map
     * @return
     */
    @GET("appletapi/app/all")
    Observable<BResponseBool<ResponseMProgramListBean>> getList(
            @QueryMap HashMap<String, Object> map
    );


    /**
     * 获取小程序信息
     *
     * @param Id
     * @return
     */
    @GET("appletapi/app/check")
    Observable<BResponseBool<MiniProgramBean>> queryInfo(
            @Query("ID") int Id
    );


    /**
     * 下载wgt文件
     *
     * @return
     */
    @Streaming
    @GET("appletapi/base/download")
    Observable<ResponseBody> downloadWgt(
            @Query("name") String name
    );
}
