package im.rightkinghts.ui.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.util.Base64;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.SerializedData;
import im.rightkinghts.tgnet.TLRPC;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/12/30 17:05
 * @description: app更新
 */

public class AppUpdater {
    public static final int Token = 1;
    public static final int Gur = 1;

    public static int pendingAppUpdateBuildVersion;
    public static long lastUpdateCheckTime;
    // app 安装或者上次更新时间
    public static long pendingAppUpdateInstallTime;

    // 忽略更新的时间 ，上次检测更新的时间
    public static long dismissCheckUpdateTime;

    // 更新检测响应
    public static TLRPC.TL_help_appUpdate pendingAppUpdate;

    public static boolean hasChecked;

    private static AppUpdater instance;
    private static int mAccount;
    private int mRequestToken;

    private AppUpdater() {
    }

    public static AppUpdater getInstance(int account) {
        synchronized (AppUpdater.class) {
            mAccount = account;
            if (instance == null) {
                instance = new AppUpdater();
            }
        }
        return instance;
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/30 19:40
     * Description: 检查更新
     */
    public void checkAppUpdate(OnForceUpdateCallback callback, boolean isClick) {
        TLRPC.TL_help_getAppUpdate req = new TLRPC.TL_help_getAppUpdate();
        req.source = "Android";
        mRequestToken = ConnectionsManager.getInstance(mAccount).sendRequest(req, (response, error) -> {
            hasChecked = true;
            lastUpdateCheckTime = System.currentTimeMillis();
            if (response instanceof TLRPC.TL_help_appUpdate) {
                final TLRPC.TL_help_appUpdate res = (TLRPC.TL_help_appUpdate) response;
                AndroidUtilities.runOnUIThread(() -> {
                    if (res.can_not_skip) {
                        // 强制更新
                        pendingAppUpdate = res;
                        pendingAppUpdateBuildVersion = BuildVars.BUILD_VERSION;
                        try {
                            PackageInfo packageInfo = ApplicationLoader.applicationContext.getPackageManager().getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
                            pendingAppUpdateInstallTime = Math.max(packageInfo.lastUpdateTime, packageInfo.firstInstallTime);
                        } catch (Exception e) {
                            FileLog.e(e);
                            pendingAppUpdateInstallTime = 0;
                        }
                        saveUpdateConfig();
                        if (callback != null) {
                            callback.onForce(res);
                        }
                    } else {
                        if (!isClick && Math.abs(System.currentTimeMillis() - dismissCheckUpdateTime) < 12 * 60 * 60 * 1000) {
                            return;
                        }
                        if (callback != null) {
                            callback.onNormal(res);
                        }
                    }
                });
            } else {
                callback.onNoUpdate();
            }
        });
    }

    public void cancel() {
        if (mRequestToken != 0) {
            ConnectionsManager.getInstance(mAccount).cancelRequest(mRequestToken, true);
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/30 19:41
     * Description: 保存更新配置
     */
    public void saveUpdateConfig() {
        SharedPreferences.Editor editor = getPreferences().edit();
        if (pendingAppUpdate != null) {
            try {
                SerializedData data = new SerializedData(pendingAppUpdate.getObjectSize());
                pendingAppUpdate.serializeToStream(data);
                String str = Base64.encodeToString(data.toByteArray(), Base64.DEFAULT);
                editor.putString("appUpdate", str);
                editor.putInt("appUpdateBuild", pendingAppUpdateBuildVersion);
                editor.putLong("appUpdateTime", pendingAppUpdateInstallTime);
//                editor.putLong("appUpdateCheckTime", lastUpdateCheckTime);
                data.cleanup();
            } catch (Exception ignore) {

            }
        } else {
            editor.remove("appUpdate");
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/30 19:41
     * Description: 加载更新配置
     */
    public void loadUpdateConfig() {
        SharedPreferences preferences = getPreferences();
        if (mAccount == 0) {
//            lastUpdateCheckTime = preferences.getLong("appUpdateCheckTime", System.currentTimeMillis());
            try {
                String update = preferences.getString("appUpdate", null);
                if (update != null) {
                    pendingAppUpdateBuildVersion = preferences.getInt("appUpdateBuild", BuildVars.BUILD_VERSION);
                    pendingAppUpdateInstallTime = preferences.getLong("appUpdateTime", System.currentTimeMillis());
                    byte[] arr = Base64.decode(update, Base64.DEFAULT);
                    if (arr != null) {
                        SerializedData data = new SerializedData(arr);
                        pendingAppUpdate = (TLRPC.TL_help_appUpdate) TLRPC.help_AppUpdate.TLdeserialize(data, data.readInt32(false), false);
                        data.cleanup();
                    }
                }
                if (pendingAppUpdate != null) {
                    long updateTime = 0;
                    try {
                        PackageInfo packageInfo = ApplicationLoader.applicationContext.getPackageManager().getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0);
                        updateTime = Math.max(packageInfo.lastUpdateTime, packageInfo.firstInstallTime);
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                    if (pendingAppUpdateBuildVersion != BuildVars.BUILD_VERSION || pendingAppUpdateInstallTime < updateTime) {
                        pendingAppUpdate = null;
                        AndroidUtilities.runOnUIThread(() -> saveUpdateConfig());
                    }
                }
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
    }

    private SharedPreferences getPreferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("update_config", Context.MODE_PRIVATE);
    }

    public interface OnForceUpdateCallback {
        void onForce(TLRPC.TL_help_appUpdate res);

        void onNormal(TLRPC.TL_help_appUpdate res);

        void onNoUpdate();
    }
}
