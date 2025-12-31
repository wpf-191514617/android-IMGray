package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-12-10 11:11
 * @description: 我的个人中心 数据统计
 */
public class ResponseFcActionCountBean implements Serializable {
    //动态
    private int UserPostforumCount;
    //点赞
    private int FirendLikeCount;
    //粉丝
    private int UserFans;
    //关注量
    private int UserFocus;

    public int getUserPostforumCount() {
        return UserPostforumCount;
    }

    public void setUserPostforumCount(int userPostforumCount) {
        UserPostforumCount = userPostforumCount;
    }

    public int getFirendLikeCount() {
        return FirendLikeCount;
    }

    public void setFirendLikeCount(int firendLikeCount) {
        FirendLikeCount = firendLikeCount;
    }

    public int getUserFans() {
        return UserFans;
    }

    public void setUserFans(int userFans) {
        UserFans = userFans;
    }

    public int getUserFocus() {
        return UserFocus;
    }

    public void setUserFocus(int userFocus) {
        UserFocus = userFocus;
    }
}
