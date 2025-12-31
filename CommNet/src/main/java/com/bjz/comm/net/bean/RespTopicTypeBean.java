package com.bjz.comm.net.bean;

/**
 * Copyright (C), 2020,
 *
 * @version: 1.0
 * @create-date: 2020/9/18 11:49
 * @last-modify-date: 2020/9/18 11:49
 * @description: 关注类型top
 */
public class RespTopicTypeBean {
    public int ID;
    public long TopicTypeID;
    public String TopicTypeName;
    public int Status;

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public long getTopicTypeID() {
        return TopicTypeID;
    }

    public void setTopicTypeID(long topicTypeID) {
        TopicTypeID = topicTypeID;
    }

    public String getTopicTypeName() {
        return TopicTypeName;
    }

    public void setTopicTypeName(String topicTypeName) {
        TopicTypeName = topicTypeName;
    }

    public int getStatus() {
        return Status;
    }

    public void setStatus(int status) {
        Status = status;
    }

    @Override
    public String toString() {
        return "RespTopicTypeBean{" +
                "ID=" + ID +
                ", TopicTypeID=" + TopicTypeID +
                ", TopicTypeName='" + TopicTypeName + '\'' +
                ", Status=" + Status +
                '}';
    }
}
