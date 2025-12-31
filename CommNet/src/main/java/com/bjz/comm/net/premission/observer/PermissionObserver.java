package com.bjz.comm.net.premission.observer;

/**
 * 权限请求观察者
 */
public interface PermissionObserver {
    /**
     * 权限申请成功回调
     * @param flag 传入标记flag
     */
    void onRequestPermissionSuccess(int flag);

    /**
     * 权限申请失败回调
     * @param flag flag
     */
    void onRequestPermissionFail(int flag);
}
