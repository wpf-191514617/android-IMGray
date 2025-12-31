package im.rightkinghts.messenger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * Version: 1.0
 * CreateDate: 2019/10/2 11:19
 * Description:
 *      应用开机启动监听
 */
public class AppStartReceiver extends BroadcastReceiver {
    public void onReceive(Context context, Intent intent) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                ApplicationLoader.startPushService();
            }
        });
    }
}
