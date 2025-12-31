package com.bjz.comm.net.bean;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Copyright (C), 2020
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020-01-21 15:06
 * @description:
 */
public class UnReadMsgBean implements Serializable {
    private long Sender;
    private long Owner;
    private long Receiver;
    private int ContentType;
    private long PostTime;
    private String Content;
    private String SourceContent;
    private String Thum;
    private long SourceForumID;
    private ArrayList<FCEntitysResponse> Entitys = new ArrayList<>();


    public long getPostTime() {
        return PostTime;
    }

    public void setPostTime(long postTime) {
        PostTime = postTime;
    }

    public long getOwner() {
        return Owner;
    }

    public void setOwner(long owner) {
        Owner = owner;
    }

    public long getReceiver() {
        return Receiver;
    }

    public void setReceiver(long receiver) {
        Receiver = receiver;
    }

    public long getSender() {
        return Sender;
    }

    public void setSender(long sender) {
        Sender = sender;
    }

    public int getContentType() {
        return ContentType;
    }

    public void setContentType(int contentType) {
        ContentType = contentType;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String content) {
        Content = content;
    }

    public String getSourceContent() {
        return SourceContent;
    }

    public void setSourceContent(String sourceContent) {
        SourceContent = sourceContent;
    }

    public String getThum() {
        return Thum;
    }

    public void setThum(String thum) {
        Thum = thum;
    }

    public long getSourceForumID() {
        return SourceForumID;
    }

    public void setSourceForumID(long sourceForumID) {
        SourceForumID = sourceForumID;
    }

    public ArrayList<FCEntitysResponse> getEntitys() {
        return Entitys;
    }

    public void setEntitys(ArrayList<FCEntitysResponse> entitys) {
        Entitys = entitys;
    }

    @Override
    public String toString() {
        return "UnReadMsgBean{" +
                "Sender=" + Sender +
                ", Owner=" + Owner +
                ", Receiver=" + Receiver +
                ", ContentType=" + ContentType +
                ", PostTime=" + PostTime +
                ", Content='" + Content + '\'' +
                ", SourceContent='" + SourceContent + '\'' +
                ", Thum='" + Thum + '\'' +
                ", SourceForumID=" + SourceForumID +
                ", Entitys=" + Entitys +
                '}';
    }
}
