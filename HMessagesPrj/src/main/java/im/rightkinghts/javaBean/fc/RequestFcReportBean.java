package im.rightkinghts.javaBean.fc;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-09 10:02
 * @description: 朋友圈举报  请求
 */
public class RequestFcReportBean implements Serializable {
    private long UserID;
    private long ForumID;
    private long ReportType;//举报类别
    private String ReportString;
    public RequestFcReportBean( ) {

    }

    public RequestFcReportBean(long userID, long forumID, long reportType, String reportString) {
        UserID = userID;
        ForumID = forumID;
        ReportType = reportType;
        ReportString = reportString;
    }

    public long getUserID() {
        return UserID;
    }

    public void setUserID(long userID) {
        UserID = userID;
    }

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public long getReportType() {
        return ReportType;
    }

    public void setReportType(long reportType) {
        ReportType = reportType;
    }

    public String getReportString() {
        return ReportString;
    }

    public void setReportString(String reportString) {
        ReportString = reportString;
    }
}
