package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * @好友实体类
 */
public class AtUserBean implements Serializable {
    private int userID;
    //先取user的first_name，如果发布朋友圈列表有重复，则first_name(username)
    private String nickName;
    private String userName;
    private String showName;
    private long accessHash;

    public AtUserBean(String nickName, String userName, int userID, long accessHash) {
        this.nickName = nickName;
        this.userName = userName;
        this.userID = userID;
        this.accessHash = accessHash;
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

    @Override
    public String toString() {
        return "AtUserBean{" +
                "userID=" + userID +
                ", nickName='" + nickName + '\'' +
                ", userName='" + userName + '\'' +
                ", showName='" + showName + '\'' +
                ", accessHash=" + accessHash +
                '}';
    }
}
