package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * @好友实体类
 */
public class FcEntitysBean implements Serializable {
    private int userID;
    private String nickName;
    private String userName;
    private String showName;
    private long accessHash;
    private int offsetStart;
    private int offsetEnd;

    public FcEntitysBean(int userID, String nickName, String userName, String showName, long accessHash, int offsetStart, int offsetEnd) {
        this.userID = userID;
        this.nickName = nickName;
        this.userName = userName;
        this.showName = showName;
        this.accessHash = accessHash;
        this.offsetStart = offsetStart;
        this.offsetEnd = offsetEnd;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getShowName() {
        return showName;
    }

    public void setShowName(String showName) {
        this.showName = showName;
    }

    public long getAccessHash() {
        return accessHash;
    }

    public void setAccessHash(long accessHash) {
        this.accessHash = accessHash;
    }

    public int getOffsetStart() {
        return offsetStart;
    }

    public void setOffsetStart(int offsetStart) {
        this.offsetStart = offsetStart;
    }

    public int getOffsetEnd() {
        return offsetEnd;
    }

    public void setOffsetEnd(int offsetEnd) {
        this.offsetEnd = offsetEnd;
    }
}
