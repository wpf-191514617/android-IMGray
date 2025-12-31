package im.rightkinghts.ui.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.fm.openinstall.OpenInstall;
import com.fm.openinstall.listener.AppInstallAdapter;
import com.fm.openinstall.listener.AppWakeUpAdapter;
import com.fm.openinstall.model.AppData;

import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.MessagesController;

public class OpenInstallUitl {

    public static final String TAG = "OpenInstallUitl";

    private static volatile OpenInstallUitl Instance;

    public static OpenInstallUitl getInstance() {
        if (Instance == null) {
            synchronized (OpenInstallUitl.class) {
                if (Instance == null) {
                    Instance = new OpenInstallUitl();
                }
            }
        }
        return Instance;
    }

    public static void init(Context context) {
        if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) {
            OpenInstall.init(context);
        }
    }

    public static void reportRegister() {
        if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) {
            OpenInstall.reportRegister();
        }
    }

    public static void reportEffectPoint(String pointId, long pointValue) {
        if (BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) {
            OpenInstall.reportEffectPoint(pointId, pointValue);
        }
    }


    private AppWakeUpAdapter wakeUpcallback;

    private AppInstallAdapter installCallback;

    private OpenInstallUitl() {
    }

    private String openChannel;

    public String getOpenChannel() {
        return openChannel;
    }

    public void getInstallOrWakeUp(Intent intent) {
        if (!BuildVars.ENABLE_SUPPORT_OPEN_INSTALL) return;
        final SharedPreferences sp = MessagesController.getGlobalMainSettings();
        if (sp != null) {
            if (installCallback == null) {
                installCallback = new AppInstallAdapter() {
                    @SuppressLint("ApplySharedPref")
                    @Override
                    public void onInstall(AppData appData) {
                        FileLog.d(TAG, "onInstall ---> " + ", appData=" + (appData != null ? appData.toString() : "null"));
                        if (appData != null) {
                            openChannel = appData.channel;
                            SharedPreferences.Editor editor = sp.edit();
                            if (editor != null) {
                                boolean needC = false;
                                if (!TextUtils.isEmpty(appData.data)) {
                                    editor.putString("Op_data", appData.data);
                                    needC = true;
                                }
                                if (!TextUtils.isEmpty(appData.channel)) {
                                    editor.putString("Op_channel", appData.channel);
                                    needC = true;
                                }
                                if (needC) editor.commit();
                            }
                        }
                    }
                };
            }
            OpenInstall.getInstall(installCallback);
        }

        if (wakeUpcallback == null) {
            wakeUpcallback = new AppWakeUpAdapter() {
                @Override
                public void onWakeUp(AppData appData) {
                    FileLog.d(TAG, "onWakeUp ---> " + ", appData=" + (appData != null ? appData.toString() : "null"));
                }
            };
        }
        OpenInstall.getWakeUpAlwaysCallback(intent, wakeUpcallback);
    }

    public void onDestroy() {
        wakeUpcallback = null;
        installCallback = null;
    }

}
