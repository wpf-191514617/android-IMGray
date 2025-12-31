package com.bjz.comm.net.bean;

import java.util.ArrayList;

/**
 * 详情页点赞用户信息返回
 */
public class RespFcLikesBean {
    private ArrayList<FcLikeBean> Thumbs;
    private ArrayList<FcUserInfoBean> UserInfo;

    public ArrayList<FcLikeBean> getThumbs() {
        return Thumbs;
    }

    public void setThumbs(ArrayList<FcLikeBean> thumbs) {
        Thumbs = thumbs;
    }

    public ArrayList<FcUserInfoBean> getUserInfo() {
        return UserInfo;
    }

    public void setUserInfo(ArrayList<FcUserInfoBean> userInfo) {
        UserInfo = userInfo;
    }
}
