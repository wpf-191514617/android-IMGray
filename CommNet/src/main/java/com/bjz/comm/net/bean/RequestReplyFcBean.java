package com.bjz.comm.net.bean;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-12-09 19:50
 * @description: 朋友圈回复
 */
public class RequestReplyFcBean implements Serializable {
    //帖子主键
    private long ForumID;
    //发帖人id
    private long ForumUser;
    //上级(回复)id
    private long SupID;
    //上级(回复)用户id
    private long SupUser;
    //评论或回复对象(帖子，评论，回复)id
    private long ReplayID;
    //评论或回复对象(帖子，评论，回复)用户id
    private long ReplayUID;
    //评论主键
    private long CommentID;
    //回复内容
    private String Content;
    //推荐帖子要求评论或回复的用户等级
    private int LimitVIP;
    private ArrayList<FCEntitysRequest> Entitys;


    public RequestReplyFcBean() {

    }

    public RequestReplyFcBean(long forumID, long forumUser, long replayID, long replayUID, long supID, long supUser, String content, int limitVIP) {
        ForumID = forumID;
        ForumUser = forumUser;
        SupID = supID;
        SupUser = supUser;
        ReplayID = replayID;
        ReplayUID = replayUID;
        Content = content;
        LimitVIP = limitVIP;
    }

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public long getForumUser() {
        return ForumUser;
    }

    public void setForumUser(long forumUser) {
        ForumUser = forumUser;
    }

    public long getSupID() {
        return SupID;
    }

    public void setSupID(long supID) {
        SupID = supID;
    }

    public long getSupUser() {
        return SupUser;
    }

    public void setSupUser(long supUser) {
        SupUser = supUser;
    }

    public long getReplayID() {
        return ReplayID;
    }

    public void setReplayID(long replayID) {
        ReplayID = replayID;
    }

    public long getReplayUID() {
        return ReplayUID;
    }

    public void setReplayUID(long replayUID) {
        ReplayUID = replayUID;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String content) {
        Content = content;
    }

    public long getCommentID() {
        return CommentID;
    }

    public void setCommentID(long commentID) {
        CommentID = commentID;
    }

    public int getLimitVIP() {
        return LimitVIP;
    }

    public void setLimitVIP(int limitVIP) {
        LimitVIP = limitVIP;
    }

    public ArrayList<FCEntitysRequest> getEntitys() {
        return Entitys;
    }

    public void setEntitys(ArrayList<FCEntitysRequest> entitys) {
        Entitys = entitys;
    }

    @Override
    public String toString() {
        return "RequestReplyFcBean{" +
                "ForumID=" + ForumID +
                ", ForumUser=" + ForumUser +
                ", SupID=" + SupID +
                ", SupUser=" + SupUser +
                ", ReplayID=" + ReplayID +
                ", ReplayUID=" + ReplayUID +
                ", CommentID=" + CommentID +
                ", Content='" + Content + '\'' +
                ", LimitVIP=" + LimitVIP +
                ", Entitys=" + Entitys +
                '}';
    }
}
