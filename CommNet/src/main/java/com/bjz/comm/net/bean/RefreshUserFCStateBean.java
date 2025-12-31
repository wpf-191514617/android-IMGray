package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * 刷新用户朋友圈状态
 */
public class RefreshUserFCStateBean implements Serializable {
    private String Version;

    public String getVersion() {
        return Version;
    }

    public void setVersion(String version) {
        Version = version;
    }

    @Override
    public String toString() {
        return "RefreshUserFCStateBean{" +
                "Version='" + Version + '\'' +
                '}';
    }
}
