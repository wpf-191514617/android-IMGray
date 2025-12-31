package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * 用户相册
 */
public class RespFcAlbumListBean extends RecycleGridBean implements Serializable {
    private long ID;
    private long MainID;
    private int Ext;
    private String Thum;
    private String Name;
    private int Height;
    private int Width;
    private long CreateAt;

    public long getID() {
        return ID;
    }

    public void setID(long ID) {
        this.ID = ID;
    }

    public long getMainID() {
        return MainID;
    }

    public void setMainID(long mainID) {
        MainID = mainID;
    }

    public int getExt() {
        return Ext;
    }

    public void setExt(int ext) {
        Ext = ext;
    }

    public String getThum() {
        return Thum;
    }

    public void setThum(String thum) {
        Thum = thum;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public int getHeight() {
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

    @Override
    public String toString() {
        return "RespFcAlbumListBean{" +
                "ID=" + ID +
                ", MainID=" + MainID +
                ", Ext=" + Ext +
                ", Thum='" + Thum + '\'' +
                ", Name='" + Name + '\'' +
                ", Height=" + Height +
                ", Width=" + Width +
                ", CreateAt=" + CreateAt +
                '}';
    }
}
