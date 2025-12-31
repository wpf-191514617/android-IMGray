package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @author: qiangqiang
 * @version: 1.0
 * @create-date: 2019-12-10 11:11
 * @description: 我的个人中心 数据统计  朋友圈背景  用户信息
 */
public class RespFcUserStatisticsBean implements Parcelable {
    //动态
    private int ForumCount;
    //点赞
    private int ThumbCount;
    //粉丝
    private int FansCount;
    //关注量
    private int FollowCount;
    //背景图
    private String HomeBackground;
    private FcUserInfoBean User;

    protected RespFcUserStatisticsBean(Parcel in) {
        ForumCount = in.readInt();
        ThumbCount = in.readInt();
        FansCount = in.readInt();
        FollowCount = in.readInt();
        HomeBackground = in.readString();
        User = in.readParcelable(FcUserInfoBean.class.getClassLoader());
    }

    public static final Creator<RespFcUserStatisticsBean> CREATOR = new Creator<RespFcUserStatisticsBean>() {
        @Override
        public RespFcUserStatisticsBean createFromParcel(Parcel in) {
            return new RespFcUserStatisticsBean(in);
        }

        @Override
        public RespFcUserStatisticsBean[] newArray(int size) {
            return new RespFcUserStatisticsBean[size];
        }
    };

    public int getForumCount() {
        return Math.max(ForumCount, 0);
    }

    public void setForumCount(int forumCount) {
        ForumCount = forumCount;
    }

    public int getThumbCount() {
        return Math.max(ThumbCount, 0);
    }

    public void setThumbCount(int thumbCount) {
        ThumbCount = thumbCount;
    }

    public int getFansCount() {
        return Math.max(FansCount, 0);
    }

    public void setFansCount(int fansCount) {
        FansCount = fansCount;
    }

    public int getFollowCount() {
        return Math.max(FollowCount, 0);
    }

    public void setFollowCount(int followCount) {
        FollowCount = followCount;
    }

    public String getHomeBackground() {
        return HomeBackground;
    }

    public void setHomeBackground(String homeBackground) {
        HomeBackground = homeBackground;
    }

    public FcUserInfoBean getUser() {
        return User;
    }

    public void setUser(FcUserInfoBean user) {
        User = user;
    }

    @Override
    public String toString() {
        return "RespFcUserStatisticsBean{" +
                "ForumCount=" + ForumCount +
                ", ThumbCount=" + ThumbCount +
                ", FansCount=" + FansCount +
                ", FollowCount=" + FollowCount +
                ", HomeBackground='" + HomeBackground + '\'' +
                ", User=" + User +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(ForumCount);
        dest.writeInt(ThumbCount);
        dest.writeInt(FansCount);
        dest.writeInt(FollowCount);
        dest.writeString(HomeBackground);
        dest.writeParcelable(User, flags);
    }
}
