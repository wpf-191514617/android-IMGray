package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * Copyright (C), 2020
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020-01-20 17:11
 * @description:
 */
public class FcIgnoreBean implements Serializable {

    private long ID;
    private long UserID;
    private long FriendID;
    private int LookMe;
    private int LookFriend;
    private long CreateAt;
    private int SwitchType;

    public long getID() {
        return ID;
    }

    public void setID(long ID) {
        this.ID = ID;
    }

    public long getUserID() {
        return UserID;
    }

    public void setUserID(long userID) {
        UserID = userID;
    }

    public long getFriendID() {
        return FriendID;
    }

    public void setFriendID(long friendID) {
        FriendID = friendID;
    }

    public int getLookMe() {
        return LookMe;
    }

    public void setLookMe(int lookMe) {
        LookMe = lookMe;
    }

    public int getLookFriend() {
        return LookFriend;
    }

    public void setLookFriend(int lookFriend) {
        LookFriend = lookFriend;
    }

    public long getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(long createAt) {
        CreateAt = createAt;
    }

    public int getSwitchType() {
        return SwitchType;
    }

    public void setSwitchType(int switchType) {
        SwitchType = switchType;
    }
}
