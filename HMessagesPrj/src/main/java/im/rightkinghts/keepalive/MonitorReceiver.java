package im.rightkinghts.keepalive;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import im.rightkinghts.messenger.FileLog;

public class MonitorReceiver extends BroadcastReceiver {

    @SuppressLint("UnsafeProtectedBroadcastReceiver")
    @Override
    public void onReceive(Context context, Intent intent) {
        FileLog.d("MonitorReceiver onReceive(): intent: " + intent.toUri(0));
        try {
            Intent target = new Intent(context, DaemonService.class);
            context.startService(target);
        } catch (Throwable e) {
            FileLog.e("MonitorReceiver onReceive error:" + e.toString());
        }
    }

//    IntentFilter intentFilter = new IntentFilter();
//    intentFilter.addAction("android.intent.action.USER_PRESENT");
//    intentFilter.addAction("android.net.conn.CONNECTIVITY_CHANGE");
//    intentFilter.addAction("android.intent.action.MEDIA_MOUNTED");
//    intentFilter.addAction("android.intent.action.MEDIA_UNMOUNTED");
//    intentFilter.addAction("android.intent.action.SCREEN_ON");
//    intentFilter.addAction("android.intent.action.SCREEN_OFF");
//    intentFilter.addAction("android.intent.action.PACKAGE_ADDED");
//    intentFilter.addAction("android.intent.action.PACKAGE_REMOVED");
//    intentFilter.addAction("android.intent.action.ACTION_POWER_CONNECTED");
//    intentFilter.addAction("android.intent.action.ACTION_POWER_DISCONNECTED");
//    try {
//        context.registerReceiver(this.f2933a, intentFilter);
//    } catch (Exception e) {
//    }

}
