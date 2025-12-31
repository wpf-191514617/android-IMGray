package com.bjz.comm.net.premission;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.premission.observer.PermissionObserver;

import java.lang.ref.WeakReference;

import pub.devrel.easypermissions.EasyPermissions;


/**
 * 权限申请管理
 */
public class PermissionManager {
    private static final String TAG = "PermissionLog";

    private static volatile PermissionManager install;

    public static PermissionManager getInstance(Context context) {
        if (install == null) {
            synchronized (PermissionManager.class) {
                install = new PermissionManager(context.getApplicationContext());
            }
        }
        return install;
    }

    private Context context;
    private WeakReference<PermissionObserver> permissionObs;
    private int flag;

    public PermissionManager(Context context) {
        this.context = context;
    }


    /**
     * 请求权限
     *
     * @param permissionObs 权限处理回调
     * @param permissions   具体权限
     */
    public void requestPermission(PermissionObserver permissionObs, int flag, String... permissions) {
        if (BuildVars.DEBUG_VERSION) {
            Log.d(TAG, getClass().getSimpleName() + " ===> flag = " + flag);
        }
        if (this.permissionObs != null && this.permissionObs.get() != null) {
            this.permissionObs.clear();
        }
        this.permissionObs = new WeakReference<>(permissionObs);
        this.flag = flag;
        if (EasyPermissions.hasPermissions(context, permissions)) {
            requestPermissionSuccess();
        } else {
            Intent intent = new Intent(context, PermissionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("permissions", permissions);
            context.startActivity(intent);
        }
    }

    /**
     * 请求权限成功通知
     */
    public void requestPermissionSuccess() {
        if (permissionObs == null || permissionObs.get() == null) return;
        permissionObs.get().onRequestPermissionSuccess(flag);
    }

    /**
     * 请求权限失败通知
     */
    public void requestPermissionFail() {
        if (permissionObs == null || permissionObs.get() == null) return;
        permissionObs.get().onRequestPermissionFail(flag);
    }
}
