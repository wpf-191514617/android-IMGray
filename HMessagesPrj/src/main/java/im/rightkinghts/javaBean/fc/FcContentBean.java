package im.rightkinghts.javaBean.fc;

import com.bjz.comm.net.bean.FcMediaBean;
import com.litesuits.orm.db.annotation.Mapping;
import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.annotation.Table;
import com.litesuits.orm.db.enums.AssignType;
import com.litesuits.orm.db.enums.Relation;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-10 20:31
 * @description:  朋友圈评论
 */
@Table("fclist_content_home")
public class FcContentBean implements Serializable {
    @PrimaryKey(AssignType.BY_MYSELF)
    private long ForumID;

    private String Content;
    private long PostTime;
    private int ContentType;
    private long SourceForumID;
    private long OwenerID;
    private String ReplyFromID;
    private String ReplyToID;
    private int LikeCount;
    private String ViewCount;
    private int ReplyCount;
    private int VideoWidth;
    private int VideoHeight;
    /**
     * 1	仅好友可见
     * 2	仅自己可见
     */
    private int Right;
    @Mapping(Relation.OneToMany)
    private ArrayList<FcMediaBean>  AttachList = new ArrayList<>();

    public int getRight() {
        return Right;
    }

    public void setRight(int right) {
        Right = right;
    }

    public int getVideoWidth() {
        return VideoWidth;
    }

    public void setVideoWidth(int videoWidth) {
        VideoWidth = videoWidth;
    }

    public int getVideoHeight() {
        return VideoHeight;
    }

    public void setVideoHeight(int videoHeight) {
        VideoHeight = videoHeight;
    }

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String content) {
        Content = content;
    }

    public long getPostTime() {
        return PostTime;
    }

    public void setPostTime(long postTime) {
        PostTime = postTime;
    }

    public int getContentType() {
        return ContentType;
    }

    public void setContentType(int contentType) {
        ContentType = contentType;
    }

    public long getSourceForumID() {
        return SourceForumID;
    }

    public void setSourceForumID(long sourceForumID) {
        SourceForumID = sourceForumID;
    }

    public long getOwenerID() {
        return OwenerID;
    }

    public void setOwenerID(long owenerID) {
        OwenerID = owenerID;
    }

    public String getReplyFromID() {
        return ReplyFromID;
    }

    public void setReplyFromID(String replyFromID) {
        ReplyFromID = replyFromID;
    }

    public String getReplyToID() {
        return ReplyToID;
    }

    public void setReplyToID(String replyToID) {
        ReplyToID = replyToID;
    }

    public int getLikeCount() {
        return LikeCount;
    }

    public void setLikeCount(int likeCount) {
        LikeCount = likeCount;
    }

    public String getViewCount() {
        return ViewCount;
    }

    public void setViewCount(String viewCount) {
        ViewCount = viewCount;
    }

    public int getReplyCount() {
        return ReplyCount;
    }

    public void setReplyCount(int replyCount) {
        ReplyCount = replyCount;
    }

    public ArrayList<FcMediaBean> getAttachList() {
        return AttachList;
    }

    public void setAttachList(ArrayList<FcMediaBean> attachList) {
        AttachList = attachList;
    }

    public ArrayList<String> getURLList() {
        return URLList;
    }

    public void setURLList(ArrayList<String> URLList) {
        this.URLList = URLList;
    }

    public ArrayList<String> getURLTypeList() {
        return URLTypeList;
    }

    public void setURLTypeList(ArrayList<String> URLTypeList) {
        this.URLTypeList = URLTypeList;
    }

    public ArrayList<String> getThumList() {
        return ThumList;
    }

    public void setThumList(ArrayList<String> thumList) {
        ThumList = thumList;
    }





    private ArrayList<String> URLList = new ArrayList<>();
    private ArrayList<String> URLTypeList = new ArrayList<>();
    private ArrayList<String> ThumList = new ArrayList<>();

    @Override
    public String toString() {
        return "FcContentBean{" +
                "ForumID=" + ForumID +
                ", Content='" + Content + '\'' +
                ", PostTime='" + PostTime + '\'' +
                ", ContentType=" + ContentType +
                ", SourceForumID=" + SourceForumID +
                ", OwenerID=" + OwenerID +
                ", ReplyFromID='" + ReplyFromID + '\'' +
                ", ReplyToID='" + ReplyToID + '\'' +
                ", LikeCount=" + LikeCount +
                ", ViewCount='" + ViewCount + '\'' +
                ", ReplyCount=" + ReplyCount +
                ", VideoWidth=" + VideoWidth +
                ", VideoHeight=" + VideoHeight +
                ", Right=" + Right +
                ", AttachList=" + AttachList +
                ", URLList=" + URLList +
                ", URLTypeList=" + URLTypeList +
                ", ThumList=" + ThumList +
                '}';
    }
}
