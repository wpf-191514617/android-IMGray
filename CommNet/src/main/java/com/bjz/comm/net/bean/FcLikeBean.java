package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-12-10 20:19
 * @description: 点赞数据
 */
//@Table("fc_list_like")
public class FcLikeBean implements Parcelable, Serializable {
    private static final long serialVersionUID = -5288893082273507011L;
    //    @PrimaryKey(AssignType.BY_MYSELF)
    private long ThumbID;
    private long ForumID;
    private long ForumUID;
    private long CommentID;
    private long CommentUID;
    private long CreateAt;
    private long CreateBy;
    private int UpDown;
    private FcUserInfoBean Creator;


    public FcLikeBean() {
    }


    protected FcLikeBean(Parcel in) {
        ThumbID = in.readLong();
        ForumID = in.readLong();
        ForumUID = in.readLong();
        CommentID = in.readLong();
        CommentUID = in.readLong();
        CreateAt = in.readLong();
        CreateBy = in.readLong();
        UpDown = in.readInt();
        Creator = in.readParcelable(FcUserInfoBean.class.getClassLoader());
    }

    public static final Parcelable.Creator<FcLikeBean> CREATOR = new Creator<FcLikeBean>() {
        @Override
        public FcLikeBean createFromParcel(Parcel in) {
            return new FcLikeBean(in);
        }

        @Override
        public FcLikeBean[] newArray(int size) {
            return new FcLikeBean[size];
        }
    };

    public long getThumbID() {
        return ThumbID;
    }

    public void setThumbID(long thumbID) {
        ThumbID = thumbID;
    }

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public long getForumUID() {
        return ForumUID;
    }

    public void setForumUID(long forumUID) {
        ForumUID = forumUID;
    }

    public long getCommentID() {
        return CommentID;
    }

    public void setCommentID(long commentID) {
        CommentID = commentID;
    }

    public long getCommentUID() {
        return CommentUID;
    }

    public void setCommentUID(long commentUID) {
        CommentUID = commentUID;
    }

    public long getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(long createAt) {
        CreateAt = createAt;
    }

    public long getCreateBy() {
        return CreateBy;
    }

    public void setCreateBy(long createBy) {
        CreateBy = createBy;
    }

    public int getUpDown() {
        return UpDown;
    }

    public void setUpDown(int upDown) {
        UpDown = upDown;
    }

    public FcUserInfoBean getCreator() {
        return Creator;
    }

    public void setCreator(FcUserInfoBean creator) {
        Creator = creator;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(ThumbID);
        dest.writeLong(ForumID);
        dest.writeLong(ForumUID);
        dest.writeLong(CommentID);
        dest.writeLong(CommentUID);
        dest.writeLong(CreateAt);
        dest.writeLong(CreateBy);
        dest.writeInt(UpDown);
        dest.writeParcelable(Creator, flags);
    }
}
