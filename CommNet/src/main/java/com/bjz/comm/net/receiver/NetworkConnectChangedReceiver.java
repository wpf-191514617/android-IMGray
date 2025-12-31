package com.bjz.comm.net.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.bjz.comm.net.BuildVars;


/**
 * 监听网络状态
 */
public class NetworkConnectChangedReceiver extends BroadcastReceiver {

    private static final String TAG = NetworkConnectChangedReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        switch (intent.getAction()) {
            // 监听网络连接，包括wifi和移动数据的打开和关闭,以及连接上可用的连接都会接到监听
            case ConnectivityManager.CONNECTIVITY_ACTION:
                if (BuildVars.DEBUG_VERSION) {
                    Log.e(TAG, "action: ConnectivityManager.CONNECTIVITY_ACTION");
                }
                //获取联网状态的NetworkInfo对象
                NetworkInfo info = intent
                        .getParcelableExtra(ConnectivityManager.EXTRA_NETWORK_INFO);
                if (info != null) {
                    //如果当前的网络连接成功并且网络连接可用
                    if (NetworkInfo.State.CONNECTED == info.getState() && info.isAvailable()) {
                        // 网络连接上
                        if (BuildVars.DEBUG_VERSION) {
                            Log.e(TAG, "网络连接上");
                        }
                        if (listener != null) {
                            listener.onNetWorkStateChange(true);
                        }

                    } else {
                        // 网络断开
                        if (BuildVars.DEBUG_VERSION) {
                            Log.e(TAG, "网络断开");
                        }
                        if (listener != null) {
                            listener.onNetWorkStateChange(false);
                        }
                    }
                }
                break;
        }
    }


    public interface OnNetWorkStateListener {
        void onNetWorkStateChange(boolean isConnected);
    }

    private OnNetWorkStateListener listener;

    public void setNetWorkStateListener(OnNetWorkStateListener listener) {
        this.listener = listener;
    }
}
