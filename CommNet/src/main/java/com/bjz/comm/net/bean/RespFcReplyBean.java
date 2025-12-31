package com.bjz.comm.net.bean;

import java.util.ArrayList;

/**
 * 评论列表
 */
public class RespFcReplyBean {
    private ArrayList<FcReplyBean> Comments;

    public ArrayList<FcReplyBean> getComments() {
        return Comments;
    }

    public void setComments(ArrayList<FcReplyBean> comments) {
        Comments = comments;
    }

    @Override
    public String toString() {
        return "RespFcReplyBean{" +
                "Comments=" + Comments +
                '}';
    }
}
