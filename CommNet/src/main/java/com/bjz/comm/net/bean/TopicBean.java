package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;

public class TopicBean implements Parcelable, Serializable {
    private static final long serialVersionUID = -5341889615601952280L;
    private String TopicName;
    private int TopicID;

    public TopicBean(String topicName, int topicId) {
        TopicName = topicName;
        TopicID = topicId;
    }

    protected TopicBean(Parcel in) {
        TopicName = in.readString();
        TopicID = in.readInt();
    }

    public static final Creator<TopicBean> CREATOR = new Creator<TopicBean>() {
        @Override
        public TopicBean createFromParcel(Parcel in) {
            return new TopicBean(in);
        }

        @Override
        public TopicBean[] newArray(int size) {
            return new TopicBean[size];
        }
    };

    public String getTopicName() {
        return TopicName;
    }

    public void setTopicName(String topicName) {
        TopicName = topicName;
    }

    public int getTopicId() {
        return TopicID;
    }

    public void setTopicId(int topicId) {
        TopicID = topicId;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(TopicName);
        dest.writeInt(TopicID);
    }
}
