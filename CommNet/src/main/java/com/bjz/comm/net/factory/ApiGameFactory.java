package com.bjz.comm.net.factory;

import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.Nullable;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.api.ApiMiniGame;
import com.bjz.comm.net.base.CallFactoryProxy;
import com.bjz.comm.net.base.MyGsonConverterFactory;
import com.bjz.comm.net.interceptor.HeaderInterceptor;
import com.bjz.comm.net.utils.HttpUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;


/**
 * 游戏网络请求工厂类
 */
public class ApiGameFactory {
    private final String TAG = ApiGameFactory.class.getSimpleName();
    private static ApiGameFactory mInstance;
    private final Retrofit mRetrofit;
    private ApiMiniGame mApiMiniGame;

    public static ApiGameFactory getInstance() {
        if (mInstance == null) {
            synchronized (ApiGameFactory.class) {
                if (mInstance == null) {
                    mInstance = new ApiGameFactory();
                }
            }
        }
        return mInstance;
    }

    private ApiGameFactory() {
        OkHttpClient.Builder builder = new OkHttpClient().newBuilder();
        builder.connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .protocols(Collections.unmodifiableList(Arrays.asList(Protocol.HTTP_2, Protocol.HTTP_1_1)))
                .addInterceptor(new HeaderInterceptor());

        if (BuildVars.LOG_VERSION) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(loggingInterceptor);
        }

        mRetrofit = new Retrofit.Builder()
                .baseUrl(HttpUtils.getInstance().getGameBaseUrl())
//                .client(builder.build())
                .addConverterFactory(MyGsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .callFactory(new CallFactoryProxy(builder.build()) {
                    @Nullable
                    @Override
                    protected HttpUrl getNewUrl(Request request) {
                        Headers headers = request.headers();
                        if (headers != null && headers.size() > 0 && TextUtils.equals(headers.get("RequestUrl"), "self")) {
                            return null;
                        }
                        //请求的request
                        HttpUrl requestHttpUrl = request.url();
                        if (BuildVars.DEBUG_VERSION) {
                            Log.d(TAG, "requestGameUrl == " + requestHttpUrl.host());
                        }
                        //最新的url
                        HttpUrl newBaseUrl = HttpUrl.parse(HttpUtils.getInstance().getGameBaseUrl());
                        if (!TextUtils.equals(requestHttpUrl.host(), newBaseUrl.host())) {
                            if (BuildVars.DEBUG_VERSION) {
                                Log.d(TAG, "newBaseGameUrl == " + newBaseUrl.host());
                            }
                            //重建新的HttpUrl，配置成我们需要的
                            HttpUrl newHttpUrl = requestHttpUrl
                                    .newBuilder()
                                    .scheme(newBaseUrl.scheme())
                                    //新的url的域名
                                    .host(newBaseUrl.host())
                                    .port(newBaseUrl.port())
                                    .build();
                            return newHttpUrl;
                        }
                        return null;
                    }
                })
                .build();
    }

    public ApiMiniGame getApiMiniGame() {
        if (mApiMiniGame == null) {
            mApiMiniGame = mRetrofit.create(ApiMiniGame.class);
        }
        return mApiMiniGame;
    }


}
