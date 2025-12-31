package com.bjz.comm.net.factory;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.api.ApiMiniProgram;
import com.bjz.comm.net.base.CallFactoryProxy;
import com.bjz.comm.net.interceptor.HeaderInterceptor;
import com.bjz.comm.net.utils.HttpUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;


/**
 * 小程序网络请求工厂类
 */
public class ApiMPFactory {
    private final String TAG = ApiMPFactory.class.getSimpleName();
    private static ApiMPFactory mInstance;
    private final Retrofit mRetrofit;
    private ApiMiniProgram mApiMiniProgram;

    public static ApiMPFactory getInstance() {
        if (mInstance == null) {
            synchronized (ApiMPFactory.class) {
                if (mInstance == null) {
                    mInstance = new ApiMPFactory();
                }
            }
        }
        return mInstance;
    }

    private ApiMPFactory() {
        OkHttpClient.Builder builder = new OkHttpClient().newBuilder();
        builder.connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(new HeaderInterceptor())
                .protocols(Collections.unmodifiableList(Arrays.asList(Protocol.HTTP_2, Protocol.HTTP_1_1)))
                .sslSocketFactory(SSLSocketClient.getSSLSocketFactory())//配置
                .hostnameVerifier(SSLSocketClient.getHostnameVerifier());//配置

        if (BuildVars.LOG_VERSION) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(loggingInterceptor);
        }

        mRetrofit = new Retrofit.Builder()
                .baseUrl(HttpUtils.getInstance().getMPBaseUrl())
//                .client(builder.build())
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .callFactory(new CallFactoryProxy(builder.build()) {
                    @Nullable
                    @Override
                    protected HttpUrl getNewUrl(Request request) {
                        HttpUrl requestHttpUrl = request.url();//请求的request
                        HttpUrl newBaseUrl = HttpUrl.parse(HttpUtils.getInstance().getMPBaseUrl());//最新的url
                        if (!TextUtils.equals(requestHttpUrl.host(), newBaseUrl.host())) {
                            //重建新的HttpUrl，配置成我们需要的
                            HttpUrl newHttpUrl = requestHttpUrl
                                    .newBuilder()
                                    .scheme(newBaseUrl.scheme())
                                    .host(newBaseUrl.host())    //新的url的域名
                                    .port(newBaseUrl.port())
                                    .build();
                            return newHttpUrl;
                        }
                        return null;
                    }
                })
                .build();
    }

    public ApiMiniProgram getApiMiniProgram() {
        if (mApiMiniProgram == null) {
            mApiMiniProgram = mRetrofit.create(ApiMiniProgram.class);
        }
        return mApiMiniProgram;
    }


}
