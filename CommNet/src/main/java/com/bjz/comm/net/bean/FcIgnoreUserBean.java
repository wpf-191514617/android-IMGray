package com.bjz.comm.net.bean;

import java.io.Serializable;

public class FcIgnoreUserBean implements Serializable {

    /**
     * CreateAt : 0
     * CreateBy : 0
     * ID : 0
     * IgnoreID : 0
     * Look : 0
     * UserID : 0
     */

    private long CreateAt;
    private long CreateBy;
    private long ID;
    private long IgnoreID;
    private int Look;
    private long UserID;

    public FcIgnoreUserBean() {
    }

    /**
     * @param userID 忽略用户id
     * @param look   1不让他看 2不看他的
     */
    public FcIgnoreUserBean(long userID, int look) {
        UserID = userID;
        Look = look;
    }

    public long getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(long createAt) {
        CreateAt = createAt;
    }

    public long getCreateBy() {
        return CreateBy;
    }

    public void setCreateBy(long createBy) {
        CreateBy = createBy;
    }

    public long getID() {
        return ID;
    }

    public void setID(long ID) {
        this.ID = ID;
    }

    public long getIgnoreID() {
        return IgnoreID;
    }

    public void setIgnoreID(long ignoreID) {
        IgnoreID = ignoreID;
    }

    public int getLook() {
        return Look;
    }

    public void setLook(int look) {
        Look = look;
    }

    public long getUserID() {
        return UserID;
    }

    public void setUserID(long userID) {
        UserID = userID;
    }

    @Override
    public String toString() {
        return "FcIgnoreUserBean{" +
                "CreateAt=" + CreateAt +
                ", CreateBy=" + CreateBy +
                ", ID=" + ID +
                ", IgnoreID=" + IgnoreID +
                ", Look=" + Look +
                ", UserID=" + UserID +
                '}';
    }
}
