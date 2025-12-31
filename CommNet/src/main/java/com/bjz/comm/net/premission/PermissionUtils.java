package com.bjz.comm.net.premission;

import android.Manifest;

/**
 */
public interface PermissionUtils {
    /**
     * 联系人权限
     */
    String LINKMAIN= Manifest.permission.READ_CONTACTS;
    /**
     * 电话状态，以及拨打电话权限
     */
    String PHONE_STATE= Manifest.permission.READ_PHONE_STATE;
    /**
     * 日历权限
     */
    String CALENDAR= Manifest.permission.READ_CALENDAR;
    /**
     * 相机权限
     */
    String CAMERA= Manifest.permission.CAMERA;
    /**
     * 传感器
     */
    String BODY_SENSORS= Manifest.permission.BODY_SENSORS;
    /**
     * 定位权限
     */
    String FINE_LOCATION= Manifest.permission.ACCESS_FINE_LOCATION;
    /**
     * 存储权限
     */
    String EXTERNAL_STORAGE= Manifest.permission.WRITE_EXTERNAL_STORAGE;
    /**
     * 麦克风
     */
    String RECORD_AUDIO= Manifest.permission.RECORD_AUDIO;
    /**
     * 短信
     */
    String SMS= Manifest.permission.READ_SMS;
    /**
     * 相机和本地存储权限
     */
    String[] CAMERA_AND_FINE_LOCATION=new String[]{CAMERA,FINE_LOCATION};

}
