package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * Copyright (C), 2020
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020-01-20 16:46
 * @description:
 */
public class FcFocusBean implements Serializable {

    private String ID;
    private String UserID;
    private String FocusID;
    private String FocusDatetime;
    private int Enable;

    public String getID() {
        return ID;
    }

    public void setID(String ID) {
        this.ID = ID;
    }

    public String getUserID() {
        return UserID;
    }

    public void setUserID(String userID) {
        UserID = userID;
    }

    public String getFocusID() {
        return FocusID;
    }

    public void setFocusID(String focusID) {
        FocusID = focusID;
    }

    public String getFocusDatetime() {
        return FocusDatetime;
    }

    public void setFocusDatetime(String focusDatetime) {
        FocusDatetime = focusDatetime;
    }

    public int getEnable() {
        return Enable;
    }

    public void setEnable(int enable) {
        Enable = enable;
    }
}
