package com.bjz.comm.net.premission;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bjz.comm.net.BuildVars;
import com.bjz.comm.net.R;

import java.util.ArrayList;
import java.util.List;

import pub.devrel.easypermissions.AppSettingsDialog;
import pub.devrel.easypermissions.EasyPermissions;

/**
 * 小程序中权限请求窗口
 */
public class PermissionActivity extends AppCompatActivity implements EasyPermissions.PermissionCallbacks {

    private static final String TAG = "PermissionLog";

    private String[] permissions;
    private List<String> addTexts = new ArrayList<>();
    private int permissionSize = 0;
    private boolean isFirst = true;
    @SuppressLint("HandlerLeak")
    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what == 11) {
                onBackPressed();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            permissions = savedInstanceState.getStringArray("permissions");
        }
        initPermission(getIntent());
    }

    private void initPermission(Intent intent) {
        if (permissions == null) {
            permissions = intent.getStringArrayExtra("permissions");
        }
        EasyPermissions.requestPermissions(this, getCurPermission(), 10, permissions);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (BuildVars.DEBUG_VERSION) {
            Log.e(TAG, getClass().getSimpleName() + " ===> onResume");
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        initPermission(intent);
    }

    @SuppressLint("StringFormatInvalid")
    private String getCurPermission() {
        addTexts.clear();
        permissionSize = 0;
        StringBuilder builder = new StringBuilder();
        for (String value : permissions) {
            String per = getPermission(value);
            if (!addTexts.contains(per)) {
                addTexts.add(per);
                builder.append(per);
                builder.append("-");
                permissionSize++;
            }
        }
        builder.delete(builder.length() - 1, builder.length());
        return String.format(getString(R.string.need_permission), builder.toString());
    }

    @SuppressLint("StringFormatInvalid")
    private String getListPermission(List<String> perms) {
        addTexts.clear();
        StringBuilder builder = new StringBuilder();
        for (String value : perms) {
            String per = getPermission(value);
            if (!addTexts.contains(per)) {
                addTexts.add(per);
                builder.append(per);
                builder.append("-");
            }
        }
        builder.delete(builder.length() - 1, builder.length());
        return String.format(getString(R.string.need_permission), builder.toString());
    }

    private String getPermission(String permission) {
        String value = "";
        switch (permission) {
            case Manifest.permission.WRITE_CONTACTS://联系人组
            case Manifest.permission.GET_ACCOUNTS:
            case Manifest.permission.READ_CONTACTS:
                value = getString(R.string.linkman);
                break;
            case Manifest.permission.READ_CALL_LOG://电话权限
            case Manifest.permission.READ_PHONE_STATE:
            case Manifest.permission.CALL_PHONE:
            case Manifest.permission.WRITE_CALL_LOG:
            case Manifest.permission.USE_SIP:
            case Manifest.permission.PROCESS_OUTGOING_CALLS:
            case Manifest.permission.ADD_VOICEMAIL:
                value = getString(R.string.call_phone);
                break;
            case Manifest.permission.READ_CALENDAR://日历
            case Manifest.permission.WRITE_CALENDAR:
                value = getString(R.string.calendar);
                break;
            case Manifest.permission.CAMERA://相机
                value = getString(R.string.camera);
                break;
            case Manifest.permission.BODY_SENSORS://传感器
                value = getString(R.string.sensors);
                break;
            case Manifest.permission.ACCESS_FINE_LOCATION://定位
            case Manifest.permission.ACCESS_COARSE_LOCATION:
                value = getString(R.string.location);
                break;
            case Manifest.permission.READ_EXTERNAL_STORAGE://内存
            case Manifest.permission.WRITE_EXTERNAL_STORAGE:
                value = getString(R.string.storage);
                break;
            case Manifest.permission.RECORD_AUDIO://麦克风
                value = getString(R.string.record);
                break;
            case Manifest.permission.READ_SMS://短信
            case Manifest.permission.RECEIVE_WAP_PUSH:
            case Manifest.permission.RECEIVE_MMS:
            case Manifest.permission.RECEIVE_SMS:
            case Manifest.permission.SEND_SMS:
                value = getString(R.string.get_phone_info);
                break;
        }

        return value;

    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArray("permissions", permissions);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
        if (BuildVars.DEBUG_VERSION) {
            Log.e(TAG, getClass().getSimpleName() + " ===> onPermissionsGranted-成功" + perms.toString());
        }
        if (permissions.length == perms.size()) {
            PermissionManager.getInstance(this).requestPermissionSuccess();
            onBackPressed();
        } else {
            handler.sendEmptyMessageDelayed(11, 500);
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
        if (BuildVars.DEBUG_VERSION) {
            Log.e(TAG, getClass().getSimpleName() + " ===> onPermissionsDenied-失败" + perms.toString());
        }
        if (EasyPermissions.somePermissionPermanentlyDenied(this, perms) && isFirst) {
            isFirst = false;
            new AppSettingsDialog.Builder(this)
                    .setRationale(String.format(getString(R.string.permission_message), getListPermission(perms)))
                    .setPositiveButton(getString(R.string.insure))
                    .setNegativeButton(getString(R.string.quit))
                    .build()
                    .show();
        }
        PermissionManager.getInstance(this).requestPermissionFail();
        handler.removeCallbacksAndMessages(null);
        onBackPressed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (BuildVars.DEBUG_VERSION) {
            Log.e(TAG, getClass().getSimpleName() + " ===> onDestroy");
        }
    }
}
