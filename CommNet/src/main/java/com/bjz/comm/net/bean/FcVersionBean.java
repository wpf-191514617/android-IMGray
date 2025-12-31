package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * 获取用户朋友圈版本号（是否有发布新的朋友圈）
 */
public class FcVersionBean implements Serializable {
    private boolean RecommendState;
    private boolean FriendState;
    private boolean FollowState;
    private int FriendUID;


    public boolean isRecommendState() {
        return RecommendState;
    }

    public void setRecommendState(boolean recommendState) {
        RecommendState = recommendState;
    }

    public boolean isFriendState() {
        return FriendState;
    }

    public void setFriendState(boolean friendState) {
        FriendState = friendState;
    }

    public boolean isFollowState() {
        return FollowState;
    }

    public void setFollowState(boolean followState) {
        FollowState = followState;
    }

    public int getFriendUID() {
        return FriendUID;
    }

    public void setFriendUID(int friendUID) {
        FriendUID = friendUID;
    }

    @Override
    public String toString() {
        return "FcVersionBean{" +
                ", RecommendState=" + RecommendState +
                ", FriendState=" + FriendState +
                ", FriendUID=" + FriendUID +
                ", FollowState=" + FollowState +
                '}';
    }
}
