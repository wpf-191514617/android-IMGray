package im.rightkinghts.keepalive;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;

import java.util.List;

import im.rightkinghts.messenger.FileLog;

class CheckTopTask implements Runnable {
    private Context context;

    CheckTopTask(Context context) {
        this.context = context;
    }

    static void startForeground(Context context) {
        try {
            Intent intent = new Intent(context, OnePxActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            FileLog.e("CheckTopTask startForeground error:" + e.toString());
        }
    }

    @Override
    public void run() {
        boolean foreground = isForeground(context);
        if (!foreground) {
            startForeground(context);
        }
    }

    private boolean isForeground(Context context) {
        try {
            ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.RunningAppProcessInfo> runningAppProcesses = activityManager.getRunningAppProcesses();
            if (runningAppProcesses != null) {
                int myPid = android.os.Process.myPid();
                for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : runningAppProcesses) {
                    if (runningAppProcessInfo.pid == myPid) {
                        return runningAppProcessInfo.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
                    }
                }
            }
        } catch (Exception e) {
            FileLog.e("CheckTopTask isForeground error:" + e.toString());
        }
        return false;
    }

}