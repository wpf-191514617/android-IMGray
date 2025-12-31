package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * @好友请求实体类
 */
public class FCEntitysRequest implements Serializable {
    private int UserID;
    //先取user的first_name，如果发布朋友圈列表有重复，则first_name(username)
    private String UserName;
    private long AccessHash;
    //真实id姓名
    private String realName;

    public FCEntitysRequest(String userName, int userID, long accessHash) {
        this.UserName = userName;
        this.UserID = userID;
        this.AccessHash = accessHash;
    }

    public FCEntitysRequest(String userName, String realName, int userID, long accessHash) {
        this.UserName = userName;
        this.realName = realName;
        this.UserID = userID;
        this.AccessHash = accessHash;
    }

    public int getUserID() {
        return UserID;
    }

    public void setUserID(int userID) {
        UserID = userID;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public long getAccessHash() {
        return AccessHash;
    }

    public void setAccessHash(long accessHash) {
        AccessHash = accessHash;
    }

    @Override
    public String toString() {
        return "FCEntitysResponse{" +
                ", UserID=" + UserID +
                ", UserName='" + UserName + '\'' +
                ", AccessHash=" + AccessHash +
                '}';
    }
}
