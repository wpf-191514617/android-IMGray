package im.rightkinghts.javaBean.fc;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-14 11:28
 * @description:  把未读的评论跟未读的点赞 整合到一个对象中
 */
public class AllMsgBean implements Serializable {
    private long ForumID;
    private String Content;
    private long PostTime;
    private int ContentType;
    private long SourceForumID;
    private long ReplyToForumID;
    private long OwenerID;
    private long ReplyFromID;
    private long ReplyToID;



    //原朋友圈信息
    private long   fcForumID ;
    private String   fcContent ;
    private String   fcPath ;



    public AllMsgBean(long fcForumID,long forumID, String content, long postTime, int contentType, long sourceForumID, long replyToForumID, long owenerID, long replyFromID, long replyToID,  long likeUserID) {
        this.fcForumID = fcForumID;
        ForumID = forumID;
        Content = content;
        PostTime = postTime;
        ContentType = contentType;
        SourceForumID = sourceForumID;
        ReplyToForumID = replyToForumID;
        OwenerID = owenerID;
        ReplyFromID = replyFromID;
        ReplyToID = replyToID;
    }

    public long getFcForumID() {
        return fcForumID;
    }

    public void setFcForumID(long fcForumID) {
        this.fcForumID = fcForumID;
    }

    public String getFcContent() {
        return fcContent;
    }

    public void setFcContent(String fcContent) {
        this.fcContent = fcContent;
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

    public long getReplyToForumID() {
        return ReplyToForumID;
    }

    public void setReplyToForumID(long replyToForumID) {
        ReplyToForumID = replyToForumID;
    }

    public long getOwenerID() {
        return OwenerID;
    }

    public void setOwenerID(long owenerID) {
        OwenerID = owenerID;
    }

    public long getReplyFromID() {
        return ReplyFromID;
    }

    public void setReplyFromID(long replyFromID) {
        ReplyFromID = replyFromID;
    }

    public long getReplyToID() {
        return ReplyToID;
    }

    public void setReplyToID(long replyToID) {
        ReplyToID = replyToID;
    }

    public String getFcPath() {
        return fcPath;
    }

    public void setFcPath(String fcPath) {
        this.fcPath = fcPath;
    }


}
