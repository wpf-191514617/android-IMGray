package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import com.bjz.comm.net.utils.HttpUtils;

/**
 * 图片，视频信息
 */
public class UrlInfoBean implements Parcelable {
    private long ForumID;
    private String URL;
    private int URLType;
    private String Thum;
    private long CreateTime;
    private float VideoHeight;
    private float VideoWidth;

    protected UrlInfoBean(Parcel in) {
        ForumID = in.readLong();
        URL = in.readString();
        URLType = in.readInt();
        Thum = in.readString();
        CreateTime = in.readLong();
        VideoHeight = in.readFloat();
        VideoWidth = in.readFloat();
    }

    public static final Creator<UrlInfoBean> CREATOR = new Creator<UrlInfoBean>() {
        @Override
        public UrlInfoBean createFromParcel(Parcel in) {
            return new UrlInfoBean(in);
        }

        @Override
        public UrlInfoBean[] newArray(int size) {
            return new UrlInfoBean[size];
        }
    };

    public UrlInfoBean(RespFcAlbumListBean bean) {
        ForumID = bean.getMainID();
        this.URL = HttpUtils.getInstance().getDownloadFileUrl() + bean.getName();
        this.URLType = bean.getExt();
        Thum = bean.getThum();
        CreateTime = bean.getCreateAt();
        VideoWidth = bean.getWidth();
        VideoHeight = bean.getHeight();
    }

    public UrlInfoBean(long forumID, String URL, int URLType, String thum, long createTime, int videoHeight, int videoWidth) {
        ForumID = forumID;
        this.URL = URL;
        this.URLType = URLType;
        Thum = thum;
        CreateTime = createTime;
        VideoHeight = videoHeight;
        VideoWidth = videoWidth;
    }

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public String getURL() {
        return URL;
    }

    public void setURL(String URL) {
        this.URL = URL;
    }

    public int getURLType() {
        return URLType;
    }

    public void setURLType(int URLType) {
        this.URLType = URLType;
    }

    public String getThum() {
        return Thum;
    }

    public void setThum(String thum) {
        Thum = thum;
    }

    public long getCreateTime() {
        return CreateTime;
    }

    public void setCreateTime(long createTime) {
        CreateTime = createTime;
    }

    public float getVideoHeight() {
        return VideoHeight;
    }

    public void setVideoHeight(float videoHeight) {
        VideoHeight = videoHeight;
    }

    public float getVideoWidth() {
        return VideoWidth;
    }

    public void setVideoWidth(float videoWidth) {
        VideoWidth = videoWidth;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(ForumID);
        dest.writeString(URL);
        dest.writeInt(URLType);
        dest.writeString(Thum);
        dest.writeLong(CreateTime);
        dest.writeFloat(VideoHeight);
        dest.writeFloat(VideoWidth);
    }

    @Override
    public String toString() {
        return "UrlInfoBean{" +
                "ForumID=" + ForumID +
                ", URL='" + URL + '\'' +
                ", URLType=" + URLType +
                ", Thum='" + Thum + '\'' +
                ", CreateTime=" + CreateTime +
                ", VideoHeight=" + VideoHeight +
                ", VideoWidth=" + VideoWidth +
                '}';
    }
}
