package im.rightkinghts.keepalive;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;

public class ScreenReceiver extends BroadcastReceiver {

    private Handler mHandler = new Handler(Looper.getMainLooper());
    private CheckTopTask mCheckTopTask = new CheckTopTask(ApplicationLoader.applicationContext);


    @Override
    public void onReceive(final Context context, Intent intent) {
        String action = intent.getAction();
        // 这里可以启动一些服务
        try {
            if (Intent.ACTION_SCREEN_OFF.equals(action)) {
                CheckTopTask.startForeground(context);
                if (mHandler != null) {
                    mHandler.postDelayed(mCheckTopTask, 3000);
                }
            } else if (Intent.ACTION_USER_PRESENT.equals(action) || Intent.ACTION_SCREEN_ON.equals(action)) {
                OnePxActivity onePxActivity = OnePxActivity.instance != null ? OnePxActivity.instance.get() : null;
                if (onePxActivity != null) {
                    onePxActivity.finishSelf();
                }
                if (mHandler != null) {
                    mHandler.removeCallbacks(mCheckTopTask);
                }
            }
        } catch (Throwable e) {
            FileLog.e("ScreenReceiver onReceive error:" + e.toString());
        }
    }
}