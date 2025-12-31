package im.rightkinghts.messenger.utils;

import android.content.Context;

import com.bjz.comm.net.utils.HttpUtils;
import com.danikula.videocache.HttpProxyCacheServer;

import java.util.HashMap;
import java.util.Map;

public class VideoCacheUtils {
    private static HttpProxyCacheServer proxy = null;


    public static String getProxyUrl(Context context, String strOrgUrl) {
        if(proxy == null){
//            proxy = new HttpProxyCacheServer(context.getApplicationContext());
            //proxy = new HttpProxyCacheServer(context.getApplicationContext());
            proxy = new HttpProxyCacheServer.Builder(context.getApplicationContext())
                    .headerInjector(url -> {
                Map<String, String> map = new HashMap<>();

                map.put("user-agent", HttpUtils.getInstance().getUserAgentFC());
                return map;
            }).build();
        }

        return proxy.getProxyUrl(strOrgUrl);
    }
}
