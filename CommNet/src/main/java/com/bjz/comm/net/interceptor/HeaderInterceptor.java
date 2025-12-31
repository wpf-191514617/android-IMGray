package com.bjz.comm.net.interceptor;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.utils.HttpUtils;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * 添加头部信息
 */
public class HeaderInterceptor implements Interceptor {

    private final String TAG = HeaderInterceptor.class.getSimpleName();

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl httpUrl = request.url();
        //1：朋友圈    2：小程序    3：游戏game
        int addHeaderType = 0;
        if (httpUrl != null) {
            String host = httpUrl.host();
            if (HttpUtils.getInstance().getFcBaseUrl().contains(host)) {
                addHeaderType = 1;
            } else if (HttpUtils.getInstance().getMPBaseUrl().contains(host)) {
                addHeaderType = 2;
            } else if (HttpUtils.getInstance().getGameBaseUrl().contains(host)) {
                addHeaderType = 3;
            }
        }
        Request.Builder builder = request.newBuilder();
        //处理内部url的添加相应的header
        if (!BuildVars.DEBUG_VERSION) {
            //朋友圈
            if (addHeaderType == 1) {
                builder.addHeader("User-Agent", HttpUtils.getInstance().getUserAgentFC());
            }
            //小程序
            else if (addHeaderType == 2) {
                builder.addHeader("User-Agent", HttpUtils.getInstance().getUserAgentMP());
            }
            //游戏
            else if (addHeaderType == 3) {
                builder.addHeader("User-Agent", HttpUtils.getInstance().getUserAgentGame());
            }
        }
        if (addHeaderType != 0) {
            builder.addHeader("authorization", HttpUtils.getInstance().getAuthorization());
        }

        //本地连接测试
//        HttpUrl url = request.url();
//        int port = 8080;
//        String s = url.encodedPath();
//        if(s.startsWith("baseservice")) {
//            port = 8080;
//        }else if(s.startsWith("/commentservice")) {
//            port = 8081;
//        }else if(s.startsWith("/followservice")) {
//            port = 8083;
//        }else if(s.startsWith("/forumservice")) {
//            port = 8084;
//        }else if(s.startsWith("/mediaservice")) {
//            port = 8085;
//        }else if(s.startsWith("/thumbservice")) {
//            port = 8087;
//        }else if(s.startsWith("/topicservice")) {
//            port = 8088;
//        }else if(s.startsWith("/tokenservice")) {
//            port = 8089;
//
//        }
//
//        HttpUrl newHttpUrl = url.newBuilder()
//                .scheme(url.scheme())//http协议如：http或者https
//                .host(url.host())//主机地址
//                .port(port)//端口
//                .build();
//        builder.url(newHttpUrl);

        return chain.proceed(builder.build());
    }

}
