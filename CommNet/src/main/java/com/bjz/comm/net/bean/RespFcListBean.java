package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import com.bjz.comm.net.expandViewModel.ExpandableStatusFix;
import com.bjz.comm.net.expandViewModel.StatusType;
import com.google.gson.annotations.SerializedName;
import com.litesuits.orm.db.annotation.Ignore;
import com.litesuits.orm.db.annotation.Mapping;
import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.enums.AssignType;
import com.litesuits.orm.db.enums.Relation;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * 朋友圈返回实体类
 */
public class RespFcListBean implements Parcelable, Serializable, ExpandableStatusFix {
    private static final long serialVersionUID = -8486142001897485591L;
    @PrimaryKey(AssignType.BY_MYSELF)
    private long ForumID;
    // 1文字 2图片 3视频
    private int ContentType;
    private long CreateBy;
    private long CreateAt;
    private int CommentCount;
    private String Content;
    //权限 1公开 2私密 3朋友 4粉丝 5指定部分可见 6不给谁看，5和6需要传 "PermissionUser"
    private int Permission;
    private ArrayList<String> PermissionUser = new ArrayList<>();
    //经度
    private double Longitude;
    //纬度
    private double Latitude;
    //位置名称
    private String LocationName;
    //具体位置
    private String LocationAddress;
    //城市名称
    private String LocationCity;

    //点赞次数
    private int ThumbUp;
    private boolean HasThumb;
    private long thumbId;
    private boolean HasFollow;
    //是否是推荐发帖用户(发帖时新增数据库),否则普通用户发帖
    private boolean IsRecommend;
    //推荐帖子要求评论或回复的用户等级
    private int LimitVIP;

    //帖子用户信息
    @SerializedName("Creator")
    private FcUserInfoBean CreatorUser;

    @Mapping(Relation.OneToMany)
    private ArrayList<FcReplyBean> Comments = new ArrayList<>();
    //    @Mapping(Relation.OneToMany)
    @Ignore
    private ArrayList<FcLikeBean> Likeds = new ArrayList<>();
    @Mapping(Relation.OneToMany)
    private ArrayList<FcMediaBean> Medias = new ArrayList<>();
    private ArrayList<FCEntitysResponse> Entitys = new ArrayList<>();
    private ArrayList<TopicBean> Topic;
    @Ignore
    private ArrayList<FcUserInfoBean> ThumbUserInfos = new ArrayList<>();
    //拓展字段-----标记内容里的超链接
    private StatusType statusType;

    public RespFcListBean() {
    }

    public RespFcListBean(RespFcListBean response) {
        this.ForumID = response.getForumID();
        this.ContentType = response.getContentType();
        this.CreateBy = response.getCreateBy();
        this.CreateAt = response.getCreateAt();
        this.CommentCount = response.getCommentCount();
        this.Content = response.getContent();
        this.Permission = response.getPermission();
        this.Longitude = response.getLongitude();
        this.Latitude = response.getLatitude();
        this.LocationName = response.getLocationName();
        this.LocationAddress = response.getLocationAddress();
        this.LocationCity = response.getLocationCity();

        this.ThumbUp = response.getThumbUp();
        this.HasThumb = response.isHasThumb();
        this.thumbId = response.getThumbId();
        this.HasFollow = response.isHasFollow();
        this.IsRecommend = response.isRecommend();
        this.LimitVIP = response.getRequiredVipLevel();

        this.CreatorUser = response.getCreatorUser();
        this.Comments = response.getComments();
        this.Likeds = response.getLikeds();
        this.Medias = response.getMedias();
        this.Entitys = response.getEntitys();
        this.Topic = response.getTopic();
    }

    protected RespFcListBean(Parcel in) {
        ForumID = in.readLong();
        ContentType = in.readInt();
        CreateBy = in.readLong();
        CreateAt = in.readLong();
        CommentCount = in.readInt();
        Content = in.readString();
        Permission = in.readInt();
        PermissionUser = in.createStringArrayList();
        Longitude = in.readDouble();
        Latitude = in.readDouble();
        LocationName = in.readString();
        LocationAddress = in.readString();
        LocationCity = in.readString();
        ThumbUp = in.readInt();
        HasThumb = in.readByte() != 0;
        thumbId = in.readLong();
        HasFollow = in.readByte() != 0;
        IsRecommend = in.readByte() != 0;
        LimitVIP = in.readInt();
        CreatorUser = in.readParcelable(FcUserInfoBean.class.getClassLoader());
        Comments = in.createTypedArrayList(FcReplyBean.CREATOR);
        Likeds = in.createTypedArrayList(FcLikeBean.CREATOR);
        Medias = in.createTypedArrayList(FcMediaBean.CREATOR);
        Entitys = in.createTypedArrayList(FCEntitysResponse.CREATOR);
        Topic = in.createTypedArrayList(TopicBean.CREATOR);
        ThumbUserInfos = in.createTypedArrayList(FcUserInfoBean.CREATOR);
    }

    public static final Creator<RespFcListBean> CREATOR = new Creator<RespFcListBean>() {
        @Override
        public RespFcListBean createFromParcel(Parcel in) {
            return new RespFcListBean(in);
        }

        @Override
        public RespFcListBean[] newArray(int size) {
            return new RespFcListBean[size];
        }
    };

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public int getContentType() {
        return ContentType;
    }

    public void setContentType(int contentType) {
        ContentType = contentType;
    }

    public long getCreateBy() {
        return CreateBy;
    }

    public void setCreateBy(long createBy) {
        CreateBy = createBy;
    }

    public long getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(long createAt) {
        CreateAt = createAt;
    }

    public int getCommentCount() {
        return CommentCount;
    }

    public void setCommentCount(int commentCount) {
        CommentCount = commentCount;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String content) {
        Content = content;
    }

    public int getPermission() {
        return Permission;
    }

    public void setPermission(int permission) {
        Permission = permission;
    }

    public ArrayList<String> getPermissionUser() {
        return PermissionUser;
    }

    public void setPermissionUser(ArrayList<String> permissionUser) {
        PermissionUser = permissionUser;
    }

    public double getLongitude() {
        return Longitude;
    }

    public void setLongitude(double longitude) {
        Longitude = longitude;
    }

    public double getLatitude() {
        return Latitude;
    }

    public void setLatitude(double latitude) {
        Latitude = latitude;
    }

    public String getLocationName() {
        return LocationName;
    }

    public void setLocationName(String locationName) {
        LocationName = locationName;
    }

    public String getLocationAddress() {
        return LocationAddress;
    }

    public void setLocationAddress(String locationAddress) {
        LocationAddress = locationAddress;
    }

    public String getLocationCity() {
        return LocationCity;
    }

    public void setLocationCity(String locationCity) {
        LocationCity = locationCity;
    }

    public int getThumbUp() {
        return ThumbUp;
    }

    public void setThumbUp(int thumbUp) {
        ThumbUp = thumbUp;
    }

    public boolean isHasThumb() {
        return HasThumb;
    }

    public void setHasThumb(boolean hasThumb) {
        HasThumb = hasThumb;
    }

    public long getThumbId() {
        return thumbId;
    }

    public void setThumbId(long thumbId) {
        this.thumbId = thumbId;
    }

    public boolean isHasFollow() {
        return HasFollow;
    }

    public void setHasFollow(boolean hasFollow) {
        HasFollow = hasFollow;
    }

    public boolean isRecommend() {
        return IsRecommend;
    }

    public void setRecommend(boolean recommend) {
        IsRecommend = recommend;
    }

    public int getRequiredVipLevel() {
        return LimitVIP;
    }

    public void setRequiredVipLevel(int level) {
        LimitVIP = level;
    }

    public FcUserInfoBean getCreatorUser() {
        return CreatorUser;
    }

    public void setCreatorUser(FcUserInfoBean creatorUser) {
        CreatorUser = creatorUser;
    }

    public ArrayList<FcReplyBean> getComments() {
        return Comments;
    }

    public void setComments(ArrayList<FcReplyBean> comments) {
        Comments = comments;
    }

    public ArrayList<FcLikeBean> getLikeds() {
        return Likeds;
    }

    public void setLikeds(ArrayList<FcLikeBean> likeds) {
        Likeds = likeds;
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

    public ArrayList<TopicBean> getTopic() {
        return Topic;
    }

    public void setTopic(ArrayList<TopicBean> topic) {
        Topic = topic;
    }

    public ArrayList<FcUserInfoBean> getThumbUserInfos() {
        return ThumbUserInfos;
    }

    public void setThumbUserInfos(ArrayList<FcUserInfoBean> thumbUserInfos) {
        ThumbUserInfos = thumbUserInfos;
    }

    @Override
    public StatusType getStatusType() {
        return statusType;
    }

    @Override
    public void setStatusType(StatusType statusType) {
        this.statusType = statusType;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(ForumID);
        dest.writeInt(ContentType);
        dest.writeLong(CreateBy);
        dest.writeLong(CreateAt);
        dest.writeInt(CommentCount);
        dest.writeString(Content);
        dest.writeInt(Permission);
        dest.writeStringList(PermissionUser);
        dest.writeDouble(Longitude);
        dest.writeDouble(Latitude);
        dest.writeString(LocationName);
        dest.writeString(LocationAddress);
        dest.writeString(LocationCity);
        dest.writeInt(ThumbUp);
        dest.writeByte((byte) (HasThumb ? 1 : 0));
        dest.writeLong(thumbId);
        dest.writeByte((byte) (HasFollow ? 1 : 0));
        dest.writeByte((byte) (IsRecommend ? 1 : 0));
        dest.writeInt(LimitVIP);
        dest.writeParcelable(CreatorUser, flags);
        dest.writeTypedList(Comments);
        dest.writeTypedList(Likeds);
        dest.writeTypedList(Medias);
        dest.writeTypedList(Entitys);
        dest.writeTypedList(Topic);
        dest.writeTypedList(ThumbUserInfos);
    }
}
