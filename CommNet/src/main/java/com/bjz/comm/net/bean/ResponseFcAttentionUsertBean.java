package com.bjz.comm.net.bean;

import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.annotation.Table;
import com.litesuits.orm.db.enums.AssignType;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-12-10 11:11
 * @description: 朋友圈 获取关注用户
 */
@Table("fc_myfocus_user")
public class ResponseFcAttentionUsertBean implements Serializable {
    @PrimaryKey(AssignType.BY_MYSELF)
    private int ID;
    private int UserID;
    private int FocusID;
    private int FocusDatatime;
    /**
     * 1是关注
     * 0是未关注
     */
    private int Enable;

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public int getUserID() {
        return UserID;
    }

    public void setUserID(int userID) {
        UserID = userID;
    }

    public int getFocusId() {
        return FocusID;
    }

    public void setFocusId(int focusId) {
        FocusID = focusId;
    }

    public int getFocusDatatime() {
        return FocusDatatime;
    }

    public void setFocusDatatime(int focusDatatime) {
        FocusDatatime = focusDatatime;
    }

    public int getEnable() {
        return Enable;
    }

    public void setEnable(int enable) {
        Enable = enable;
    }
}
