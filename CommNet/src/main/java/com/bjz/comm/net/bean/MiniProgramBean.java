package com.bjz.comm.net.bean;

import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.annotation.Table;
import com.litesuits.orm.db.enums.AssignType;

import java.io.Serializable;

/**
 * @description: 小程序实体类
 */
@Table("mp_list_all")
public class MiniProgramBean implements Serializable {

    /**
     * ID : 3
     * Name : 电影
     * Classtify : 1
     * CreateAt : 2020-05-22T16:22:18+08:00
     * CreateBy : 1
     * Language : 1
     * Score : 0
     * State : 0
     * Version : 1
     * Size : 444
     * DownloadURL : bfe0ee0e66234cc4efe35bc5b79f71208b726e86.wgt
     * DownloadCount : 0
     * Introduction : 一款看电影APP
     * Slogan : 急速畅影
     * Logo : f1309fd2f97d4c8d8e6f72c0600f701628eb787b.jpg
     * VersionCreateAt : 2020-05-22T16:24:27+08:00
     */
    @PrimaryKey(AssignType.BY_MYSELF)
    private int ID;
    private String Name;
    private int Classtify;
    private String CreateAt;
    private String CreateBy;
    private String Language;
    private int Score;
    private int State;//0:下架  1：正常
    private int Version;
    private int Size;
    private String DownloadURL;
    private int DownloadCount;
    private String Introduction;
    private String Slogan;
    private String Logo;
    private String VersionCreateAt;
    private String FileName;
    //扩展字段--------启动小程序的id名
    private String AppId;
    //扩展字段--------本地wgt保存路径
    private String FilePath;
    //扩展字段--------是否需要请求token
    private boolean IsNeedRqToken;
    //扩展字段--------小程序启动路径
    private String AppRouterPath;
    //拓展字段------------小程序请求token数据
    private DigitalTokenBean digitalTokenBean;

    public MiniProgramBean(int ID) {
        this.ID = ID;
    }

    public MiniProgramBean(int ID, boolean isNeedToken, String appRouterPath) {
        this.ID = ID;
        this.IsNeedRqToken = isNeedToken;
        this.AppRouterPath = appRouterPath;
    }

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public String getName() {
        return Name;
    }

    public void setName(String Name) {
        this.Name = Name;
    }

    public int getClasstify() {
        return Classtify;
    }

    public void setClasstify(int Classtify) {
        this.Classtify = Classtify;
    }

    public String getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(String CreateAt) {
        this.CreateAt = CreateAt;
    }

    public String getCreateBy() {
        return CreateBy;
    }

    public void setCreateBy(String CreateBy) {
        this.CreateBy = CreateBy;
    }

    public String getLanguage() {
        return Language;
    }

    public void setLanguage(String Language) {
        this.Language = Language;
    }

    public int getScore() {
        return Score;
    }

    public void setScore(int Score) {
        this.Score = Score;
    }

    public int getState() {
        return State;
    }

    public void setState(int State) {
        this.State = State;
    }

    public int getVersion() {
        return Version;
    }

    public void setVersion(int Version) {
        this.Version = Version;
    }

    public int getSize() {
        return Size;
    }

    public void setSize(int Size) {
        this.Size = Size;
    }

    public String getDownloadURL() {
        return DownloadURL;
    }

    public void setDownloadURL(String DownloadURL) {
        this.DownloadURL = DownloadURL;
    }

    public int getDownloadCount() {
        return DownloadCount;
    }

    public void setDownloadCount(int DownloadCount) {
        this.DownloadCount = DownloadCount;
    }

    public String getIntroduction() {
        return Introduction;
    }

    public void setIntroduction(String Introduction) {
        this.Introduction = Introduction;
    }

    public String getSlogan() {
        return Slogan;
    }

    public void setSlogan(String Slogan) {
        this.Slogan = Slogan;
    }

    public String getLogo() {
        return Logo;
    }

    public void setLogo(String Logo) {
        this.Logo = Logo;
    }

    public String getVersionCreateAt() {
        return VersionCreateAt;
    }

    public void setVersionCreateAt(String VersionCreateAt) {
        this.VersionCreateAt = VersionCreateAt;
    }

    public String getFileName() {
        return FileName;
    }

    public void setFileName(String fileName) {
        FileName = fileName;
    }

    public String getAppId() {
        return AppId;
    }

    public void setAppId(String appId) {
        AppId = appId;
    }

    public String getFilePath() {
        return FilePath;
    }

    public void setFilePath(String filePath) {
        FilePath = filePath;
    }


    public boolean isNeedRqToken() {
        return IsNeedRqToken;
    }

    public void setNeedRqToken(boolean needRqToken) {
        IsNeedRqToken = needRqToken;
    }

    public String getAppRouterPath() {
        return AppRouterPath;
    }

    public void setAppRouterPath(String appRouterPath) {
        AppRouterPath = appRouterPath;
    }

    public DigitalTokenBean getDigitalTokenBean() {
        return digitalTokenBean;
    }

    public void setDigitalTokenBean(DigitalTokenBean digitalTokenBean) {
        this.digitalTokenBean = digitalTokenBean;
    }

    @Override
    public String toString() {
        return "MiniProgramBean{" +
                "ID=" + ID +
                ", Name='" + Name + '\'' +
                ", Classtify=" + Classtify +
                ", CreateAt='" + CreateAt + '\'' +
                ", CreateBy='" + CreateBy + '\'' +
                ", Language='" + Language + '\'' +
                ", Score=" + Score +
                ", State=" + State +
                ", Version=" + Version +
                ", Size=" + Size +
                ", DownloadURL='" + DownloadURL + '\'' +
                ", DownloadCount=" + DownloadCount +
                ", Introduction='" + Introduction + '\'' +
                ", Slogan='" + Slogan + '\'' +
                ", Logo='" + Logo + '\'' +
                ", VersionCreateAt='" + VersionCreateAt + '\'' +
                ", FileName='" + FileName + '\'' +
                ", AppId='" + AppId + '\'' +
                ", FilePath='" + FilePath + '\'' +
                ", IsNeedRqToken='" + IsNeedRqToken + '\'' +
                ", AppRouterPath='" + AppRouterPath + '\'' +
                '}';
    }
}
