package im.rightkinghts.ui.hui.visualcall;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.os.Build;

public class CallNetWorkReceiver extends BroadcastReceiver {
    private NetworkInfo wifiNetworkInfo;
    private NetworkInfo dataNetworkInfo;
    private NetWorkStateCallBack mCallBack;
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            ConnectivityManager connMgr = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            wifiNetworkInfo = connMgr.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            dataNetworkInfo = connMgr.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
        } else {
            ConnectivityManager connMgr = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network[] networks = connMgr.getAllNetworks();
            for (int i = 0; i < networks.length; i++) {
                NetworkInfo networkInfo = connMgr.getNetworkInfo(networks[i]);
                if (networkInfo.getType() == ConnectivityManager.TYPE_WIFI) {
                    wifiNetworkInfo = networkInfo;
                } else if (networkInfo.getType() == ConnectivityManager.TYPE_MOBILE) {
                    dataNetworkInfo = networkInfo;
                }
            }
        }
        if (wifiNetworkInfo != null && wifiNetworkInfo.isConnected() || dataNetworkInfo != null && dataNetworkInfo.isConnected()) {
            if(mCallBack != null)
                mCallBack.onNetWorkConnected();
        } else {
            if(mCallBack != null)
                mCallBack.onNetWorkDisconnected();
        }
    }

    public void setCallBack(NetWorkStateCallBack mCallBack) {
        this.mCallBack = mCallBack;
    }

    public interface NetWorkStateCallBack{
        void onNetWorkConnected();
        void onNetWorkDisconnected();
    }
}
