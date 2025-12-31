package com.bjz.comm.net.bean;

import java.io.Serializable;
import java.util.List;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-11-30 16:14
 * @description:
 */
public class FriendsCircleHomeBean implements Serializable {
    public FriendsCircleHomeBean() {

    }


    String name;
    String nickname;

    int imageId;
    int avatarId;
    List<String> pics;


//    public ArrayList<FriendsCircleCommentBean> mComment; // 评论列表
//
//    public ArrayList<FriendsCircleCommentBean> getComment() {
//        return mComment;
//    }
//
//    public void setComment(ArrayList<FriendsCircleCommentBean> comment) {
//        mComment = comment;
//    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getImageId() {
        return imageId;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public int getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(int avatarId) {
        this.avatarId = avatarId;
    }

    public List<String> getPics() {
        return pics;
    }

    public void setPics(List<String> pics) {
        this.pics = pics;
    }
}
