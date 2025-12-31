package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * 用户相册
 */
public class ResponseFcAlbumlistBean extends RecycleGridBean implements Serializable {

    /**
     * ID : 939473
     * ForumID : 328017
     * Index : 5
     * URL : https://timgsa.baidu.com/timg?image&quality=80&size=b9999_10000&sec=1582782433046&di=81a8d8b42828b8fb6ced1bb59649d522&imgtype=0&src=http%3A%2F%2Fa2.att.hudong.com%2F36%2F48%2F19300001357258133412489354717.jpg
     * URLType : 1
     * Thum : https://timgsa.baidu.com/timg?image&quality=80&size=b9999_10000&sec=1582782433046&di=81a8d8b42828b8fb6ced1bb59649d522&imgtype=0&src=http%3A%2F%2Fa2.att.hudong.com%2F36%2F48%2F19300001357258133412489354717.jpg
     * Region :
     * FileSize : 0
     * FileName :
     * ThumSize : 0
     * CreateTime : 1579575570
     * URLKeyHash :
     * ThumbKeyHash :
     * PicHeight : 0
     * PicWidth : 0
     * VideoDuration : 0
     * VideoHeight : 0
     * VideoWidth : 0
     */

    private int ID;
    private int ForumID;
    private int Index;
    private String URL;
    private int URLType;
    private String Thum;
    private String Region;
    private int FileSize;
    private String FileName;
    private int ThumSize;
    private long CreateTime;
    private String URLKeyHash;
    private String ThumbKeyHash;
    private int PicHeight;
    private int PicWidth;
    private int VideoDuration;
    private int VideoHeight;
    private int VideoWidth;

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public int getForumID() {
        return ForumID;
    }

    public void setForumID(int ForumID) {
        this.ForumID = ForumID;
    }

    public int getIndex() {
        return Index;
    }

    public void setIndex(int Index) {
        this.Index = Index;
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

    public void setThum(String Thum) {
        this.Thum = Thum;
    }

    public String getRegion() {
        return Region;
    }

    public void setRegion(String Region) {
        this.Region = Region;
    }

    public int getFileSize() {
        return FileSize;
    }

    public void setFileSize(int FileSize) {
        this.FileSize = FileSize;
    }

    public String getFileName() {
        return FileName;
    }

    public void setFileName(String FileName) {
        this.FileName = FileName;
    }

    public int getThumSize() {
        return ThumSize;
    }

    public void setThumSize(int ThumSize) {
        this.ThumSize = ThumSize;
    }

    public long getCreateTime() {
        return CreateTime;
    }

    public void setCreateTime(long CreateTime) {
        this.CreateTime = CreateTime;
    }

    public String getURLKeyHash() {
        return URLKeyHash;
    }

    public void setURLKeyHash(String URLKeyHash) {
        this.URLKeyHash = URLKeyHash;
    }

    public String getThumbKeyHash() {
        return ThumbKeyHash;
    }

    public void setThumbKeyHash(String ThumbKeyHash) {
        this.ThumbKeyHash = ThumbKeyHash;
    }

    public int getPicHeight() {
        return PicHeight;
    }

    public void setPicHeight(int PicHeight) {
        this.PicHeight = PicHeight;
    }

    public int getPicWidth() {
        return PicWidth;
    }

    public void setPicWidth(int PicWidth) {
        this.PicWidth = PicWidth;
    }

    public int getVideoDuration() {
        return VideoDuration;
    }

    public void setVideoDuration(int VideoDuration) {
        this.VideoDuration = VideoDuration;
    }

    public int getVideoHeight() {
        return VideoHeight;
    }

    public void setVideoHeight(int VideoHeight) {
        this.VideoHeight = VideoHeight;
    }

    public int getVideoWidth() {
        return VideoWidth;
    }

    public void setVideoWidth(int VideoWidth) {
        this.VideoWidth = VideoWidth;
    }

    @Override
    public String toString() {
        return "ResponseFcAlbumlistBean{" +
                "ID=" + ID +
                ", ForumID=" + ForumID +
                ", Index=" + Index +
                ", URL='" + URL + '\'' +
                ", URLType=" + URLType +
                ", Thum='" + Thum + '\'' +
                ", Region='" + Region + '\'' +
                ", FileSize=" + FileSize +
                ", FileName='" + FileName + '\'' +
                ", ThumSize=" + ThumSize +
                ", CreateTime=" + CreateTime +
                ", URLKeyHash='" + URLKeyHash + '\'' +
                ", ThumbKeyHash='" + ThumbKeyHash + '\'' +
                ", PicHeight=" + PicHeight +
                ", PicWidth=" + PicWidth +
                ", VideoDuration=" + VideoDuration +
                ", VideoHeight=" + VideoHeight +
                ", VideoWidth=" + VideoWidth +
                '}';
    }
}
