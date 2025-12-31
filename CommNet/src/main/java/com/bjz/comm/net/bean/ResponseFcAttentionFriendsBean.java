package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-12-10 11:11
 * @description: 我关注的好友 最近哪些发了朋友圈
 */
public class ResponseFcAttentionFriendsBean implements Serializable {

    private long UserID;
    private long FocusID;

    private long FocusDatetime;

    public long getUserID() {
        return UserID;
    }

    public void setUserID(long userID) {
        UserID = userID;
    }

    public long getFocusID() {
        return FocusID;
    }

    public void setFocusID(long focusID) {
        FocusID = focusID;
    }

    public long getFocusDatetime() {
        return FocusDatetime;
    }

    public void setFocusDatetime(long focusDatetime) {
        FocusDatetime = focusDatetime;
    }
}
