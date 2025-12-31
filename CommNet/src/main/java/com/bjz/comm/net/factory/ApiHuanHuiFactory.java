package com.bjz.comm.net.factory;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.api.ApiHuanHui;
import com.bjz.comm.net.base.MyGsonConverterFactory;
import com.bjz.comm.net.utils.HttpUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;


/**
 * 网络请求工厂类
 */
public class ApiHuanHuiFactory {

    private final String TAG = ApiHuanHuiFactory.class.getSimpleName();

    private static volatile ApiHuanHuiFactory mInstance;

    public static ApiHuanHuiFactory getInstance() {
        if (mInstance == null) {
            synchronized (ApiHuanHuiFactory.class) {
                if (mInstance == null) {
                    mInstance = new ApiHuanHuiFactory();
                }
            }
        }
        return mInstance;
    }


    private final Retrofit mRetrofit;
    private ApiHuanHui mApiHuanHui;


    private ApiHuanHuiFactory() {
        OkHttpClient.Builder builder = new OkHttpClient().newBuilder();
        builder.connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                //.addInterceptor(new HeaderInterceptor())
                .protocols(Collections.unmodifiableList(Arrays.asList(Protocol.HTTP_2, Protocol.HTTP_1_1)))
                .sslSocketFactory(SSLSocketClient.getSSLSocketFactory())//配置
                .hostnameVerifier(SSLSocketClient.getHostnameVerifier());//配置

        if (BuildVars.LOG_VERSION) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(loggingInterceptor);
        }

        mRetrofit = new Retrofit.Builder()
                .baseUrl(HttpUtils.getInstance().getHuanHuiHostUrl())
                .client(builder.build())
                .addConverterFactory(MyGsonConverterFactory.create())
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                /*.callFactory(new CallFactoryProxy(builder.build()) {
                    @Nullable
                    @Override
                    protected HttpUrl getNewUrl(Request request) {
                        //判断url是否替换
                        Headers headers = request.headers();
                        if (headers != null && headers.size() > 0 && TextUtils.equals(headers.get("BaseUrl"), "self")) {
                            return null;
                        }
                        //请求的request
                        HttpUrl requestHttpUrl = request.url();
                        if (BuildVars.DEBUG_VERSION) {
                            Log.d(TAG, "requestFcUrl == " + requestHttpUrl.host());
                        }
                        //最新的url
                        HttpUrl newBaseUrl = HttpUrl.parse(HttpUtils.getInstance().getFcBaseUrl());
                        if (!TextUtils.equals(requestHttpUrl.host(), newBaseUrl.host())) {
                            if (BuildVars.DEBUG_VERSION) {
                                Log.d(TAG, "newBaseFcUrl == " + newBaseUrl.host());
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
                })*/
                .build();
    }

    public ApiHuanHui getApiHuanHui() {
        if (mApiHuanHui == null) {
            mApiHuanHui = mRetrofit.create(ApiHuanHui.class);
        }
        return mApiHuanHui;
    }

}
