package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * 朋友圈背景
 */
public class FcBgBean implements Serializable {
    private int UserID;
    private String HomeBackground;

    public int getUserID() {
        return UserID;
    }

    public void setUserID(int userID) {
        UserID = userID;
    }

    public String getHomeBackground() {
        return HomeBackground;
    }

    public void setHomeBackground(String homeBackground) {
        HomeBackground = homeBackground;
    }
}
