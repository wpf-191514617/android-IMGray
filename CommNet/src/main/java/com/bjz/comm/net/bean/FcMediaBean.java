package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.annotation.Table;
import com.litesuits.orm.db.enums.AssignType;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-12-09 10:02
 * @description: 朋友圈媒体   图片  或者  视频
 */
@Table("fc_list_media")
public class FcMediaBean implements Parcelable, Serializable {
    private static final long serialVersionUID = 7425577064178720227L;
    @PrimaryKey(AssignType.AUTO_INCREMENT)
    private int id;
    private String Name;
    // 1=表示图片(bmp、jpg、jpeg、png) 2=视频(mp4) 3=动图
    private int Ext;
    private String Thum;
    private int Height;
    private int Width;
    private int Seq;
    private long CreateAt;

    public FcMediaBean() {
    }

    public FcMediaBean(int seq, String name, int ext, String thum) {
        this.Seq = seq;
        Name = name;
        Ext = ext;
        Thum = thum;
    }

    protected FcMediaBean(Parcel in) {
        id = in.readInt();
        Name = in.readString();
        Ext = in.readInt();
        Thum = in.readString();
        Height = in.readInt();
        Width = in.readInt();
        Seq = in.readInt();
        CreateAt = in.readLong();
    }

    public static final Creator<FcMediaBean> CREATOR = new Creator<FcMediaBean>() {
        @Override
        public FcMediaBean createFromParcel(Parcel in) {
            return new FcMediaBean(in);
        }

        @Override
        public FcMediaBean[] newArray(int size) {
            return new FcMediaBean[size];
        }
    };

    public String getName() {
        return Name;
    }

    public void setName(String url) {
        this.Name = url;
    }

    public int getExt() {
        return Ext;
    }

    public void setExt(int ext) {
        this.Ext = ext;
    }

    public String getThum() {
        return Thum;
    }

    public void setThum(String thum) {
        Thum = thum;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getHeight() {
        return Height;
    }

    public void setHeight(int height) {
        Height = height;
    }

    public int getWidth() {
        return Width;
    }

    public void setWidth(int width) {
        Width = width;
    }

    public long getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(long createAt) {
        CreateAt = createAt;
    }

    public int getSeq() {
        return Seq;
    }

    public void setSeq(int seq) {
        Seq = seq;
    }

    @Override
    public String toString() {
        return "FcMediaBean{" +
                "id=" + id +
                ", Seq='" + Seq + '\'' +
                ", Name='" + Name + '\'' +
                ", Ext='" + Ext + '\'' +
                ", Thum='" + Thum + '\'' +
                ", Height=" + Height +
                ", Width=" + Width +
                ", CreateAt=" + CreateAt +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(Name);
        dest.writeInt(Ext);
        dest.writeString(Thum);
        dest.writeInt(Height);
        dest.writeInt(Width);
        dest.writeInt(Seq);
        dest.writeLong(CreateAt);
    }
}
