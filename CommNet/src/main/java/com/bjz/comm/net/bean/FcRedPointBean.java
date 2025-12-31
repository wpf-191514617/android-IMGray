package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * Copyright (C), 2020
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020-02-27 10:22
 * @description:
 */
public class FcRedPointBean implements Serializable {
    private int Sender;
    private long ForumID;

    public int getSender() {
        return Sender;
    }

    public void setSender(int sender) {
        Sender = sender;
    }

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    @Override
    public String toString() {
        return "FcRedPointBean{" +
                "Sender=" + Sender +
                ", ForumID=" + ForumID +
                '}';
    }
}
