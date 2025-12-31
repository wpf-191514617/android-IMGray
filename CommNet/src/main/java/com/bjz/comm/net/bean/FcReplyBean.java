package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.annotation.Table;
import com.litesuits.orm.db.enums.AssignType;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @version: 1.0
 * @create-date: 2019-12-10 20:19
 * @description: 回复列表
 */
@Table("fc_list_reply")
public class FcReplyBean implements Parcelable, Serializable {
    private static final long serialVersionUID = -1340199269049097918L;
    @PrimaryKey(AssignType.BY_MYSELF)
    //评论主键
    private long CommentID;
    //内容
    private String Content;
    //1文字 2图片 3视频
    private int ContentType;
    //帖子主键
    private long ForumID;
    //发帖人id
    private long ForumUser;
    //上级(回复)id
    private long SupID;
    //上级(回复)用户id
    private long SupUser;
    //评论或回复对象(帖子，评论，回复)id
    private long ReplayID;
    //评论或回复对象(帖子，评论，回复)用户id
    private long ReplayUID;
    //回复人(我自己的)id
    private long CreateBy;
    //回复或评论时间
    private long CreateAt;
    //回复状态
    private int Status;
    //子评论数
    private int SubComments;
    //是否点赞
    private boolean HasThumb;
    //点赞次数
    private int ThumbUp;
    private ArrayList<FcMediaBean> Medias = new ArrayList<>();
    private ArrayList<FCEntitysResponse> Entitys = new ArrayList<>();
    //被回复的人
    private FcUserInfoBean ReplayUser;
    //用户信息
    private FcUserInfoBean Creator;
    //子评论
    private ArrayList<FcReplyBean> SubComment = new ArrayList<>();

    public FcReplyBean() {
    }

    public FcReplyBean(long forumID, long forumUser, long commentID, long supID, long supUser, long replayID, long replayUID) {
        ForumID = forumID;
        ForumUser = forumUser;
        CommentID = commentID;
        SupID = supID;
        SupUser = supUser;
        ReplayID = replayID;
        ReplayUID = replayUID;
    }

    public FcReplyBean(String content, int contentType, long forumID, long forumUser, long commentID, long supID, long supUser, long replayID, long replayUID, long createBy, long createAt, int status, int subComments, boolean hasThumb, int thumbUp, ArrayList<FcMediaBean> medias, ArrayList<FCEntitysResponse> entitys, FcUserInfoBean replayUser, FcUserInfoBean creator, ArrayList<FcReplyBean> SubComment) {
        Content = content;
        ContentType = contentType;
        ForumID = forumID;
        ForumUser = forumUser;
        CommentID = commentID;
        SupID = supID;
        SupUser = supUser;
        ReplayID = replayID;
        ReplayUID = replayUID;
        CreateBy = createBy;
        CreateAt = createAt;
        Status = status;
        SubComments = subComments;
        HasThumb = hasThumb;
        ThumbUp = thumbUp;
        Medias = medias;
        Entitys = entitys;
        ReplayUser = replayUser;
        Creator = creator;
        this.SubComment = SubComment;
    }

    protected FcReplyBean(Parcel in) {
        CommentID = in.readLong();
        Content = in.readString();
        ContentType = in.readInt();
        ForumID = in.readLong();
        ForumUser = in.readLong();
        SupID = in.readLong();
        SupUser = in.readLong();
        ReplayID = in.readLong();
        ReplayUID = in.readLong();
        CreateBy = in.readLong();
        CreateAt = in.readLong();
        Status = in.readInt();
        SubComments = in.readInt();
        HasThumb = in.readByte() != 0;
        ThumbUp = in.readInt();
        ReplayUser = in.readParcelable(FcUserInfoBean.class.getClassLoader());
        Creator = in.readParcelable(FcUserInfoBean.class.getClassLoader());
        SubComment = in.createTypedArrayList(FcReplyBean.CREATOR);
    }

    public static final Parcelable.Creator<FcReplyBean> CREATOR = new Creator<FcReplyBean>() {
        @Override
        public FcReplyBean createFromParcel(Parcel in) {
            return new FcReplyBean(in);
        }

        @Override
        public FcReplyBean[] newArray(int size) {
            return new FcReplyBean[size];
        }
    };

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public long getCommentID() {
        return CommentID;
    }

    public void setCommentID(long commentID) {
        CommentID = commentID;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String content) {
        Content = content;
    }

    public int getContentType() {
        return ContentType;
    }

    public void setContentType(int contentType) {
        ContentType = contentType;
    }

    public long getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(long createAt) {
        CreateAt = createAt;
    }

    public long getForumUser() {
        return ForumUser;
    }

    public void setForumUser(long forumUser) {
        ForumUser = forumUser;
    }

    public long getCreateBy() {
        return CreateBy;
    }

    public void setCreateBy(long createBy) {
        CreateBy = createBy;
    }

    public long getReplayID() {
        return ReplayID;
    }

    public void setReplayID(long replayID) {
        ReplayID = replayID;
    }

    public long getReplayUID() {
        return ReplayUID;
    }

    public void setReplayUID(long replayUID) {
        ReplayUID = replayUID;
    }

    public long getSupID() {
        return SupID;
    }

    public void setSupID(long supID) {
        SupID = supID;
    }

    public long getSupUser() {
        return SupUser;
    }

    public void setSupUser(long supUser) {
        SupUser = supUser;
    }

    public int getStatus() {
        return Status;
    }

    public void setStatus(int status) {
        Status = status;
    }

    public int getSubComments() {
        return SubComments;
    }

    public void setSubComments(int subComments) {
        SubComments = subComments;
    }

    public boolean isHasThumb() {
        return HasThumb;
    }

    public void setHasThumb(boolean hasThumb) {
        HasThumb = hasThumb;
    }

    public int getThumbUp() {
        return ThumbUp;
    }

    public void setThumbUp(int thumbUp) {
        ThumbUp = thumbUp;
    }

    public ArrayList<FcMediaBean> getMedias() {
        return Medias;
    }

    public void setMedias(ArrayList<FcMediaBean> medias) {
        Medias = medias;
    }

    public ArrayList<FCEntitysResponse> getEntitys() {
        return Entitys;
    }

    public void setEntitys(ArrayList<FCEntitysResponse> entitys) {
        Entitys = entitys;
    }

    public FcUserInfoBean getCreator() {
        return Creator;
    }

    public void setCreator(FcUserInfoBean creator) {
        Creator = creator;
    }

    public FcUserInfoBean getReplayUser() {
        return ReplayUser;
    }

    public void setReplayUser(FcUserInfoBean replayUser) {
        ReplayUser = replayUser;
    }

    public ArrayList<FcReplyBean> getSubComment() {
        return SubComment;
    }

    public void setSubComment(ArrayList<FcReplyBean> subComment) {
        this.SubComment = subComment;
    }

    @Override
    public String toString() {
        return "FcReplyBean{" +
                "ForumID=" + ForumID +
                ", CommentID=" + CommentID +
                ", Content='" + Content + '\'' +
                ", ContentType=" + ContentType +
                ", CreateAt=" + CreateAt +
                ", ForumUser=" + ForumUser +
                ", CreateBy=" + CreateBy +
                ", ReplayID=" + ReplayID +
                ", ReplayUID=" + ReplayUID +
                ", SupID=" + SupID +
                ", SupUser=" + SupUser +
                ", Status=" + Status +
                ", SubComments=" + SubComments +
                ", HasThumb=" + HasThumb +
                ", ThumbUp=" + ThumbUp +
                ", Medias=" + Medias +
                ", Entitys=" + Entitys +
                ", Creator=" + Creator +
                ", ReplayUser=" + ReplayUser +
                ", childFcReplyBean=" + SubComment +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(CommentID);
        dest.writeString(Content);
        dest.writeInt(ContentType);
        dest.writeLong(ForumID);
        dest.writeLong(ForumUser);
        dest.writeLong(SupID);
        dest.writeLong(SupUser);
        dest.writeLong(ReplayID);
        dest.writeLong(ReplayUID);
        dest.writeLong(CreateBy);
        dest.writeLong(CreateAt);
        dest.writeInt(Status);
        dest.writeInt(SubComments);
        dest.writeByte((byte) (HasThumb ? 1 : 0));
        dest.writeInt(ThumbUp);
        dest.writeParcelable(ReplayUser, flags);
        dest.writeParcelable(Creator, flags);
        dest.writeTypedList(SubComment);
    }
}
