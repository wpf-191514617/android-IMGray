package im.rightkinghts.javaBean.fc;

import android.os.Parcel;
import android.os.Parcelable;

import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcMediaBean;
import com.bjz.comm.net.bean.TopicBean;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * 朋友圈发布实体类
 */
public class FriendsCirclePublishBean implements Serializable, Parcelable {

    private static final long serialVersionUID = 3097934312329920502L;
    private int ContentType;//1文字 2图片 3视频
    private long UserID;
    private String Content;
    private int Permission;
    private double Longitude;//经度
    private double Latitude;//纬度
    private String LocationName;//位置名称
    private String LocationAddress;//具体位置
    private String LocationCity;//城市名称
    private String Tips;
    private ArrayList<TopicBean> Topic;//发布的话题
    private ArrayList<FcMediaBean> Medias = new ArrayList<>();
    private ArrayList<FCEntitysRequest> Entitys = new ArrayList<>();
//    private ArrayList<Integer> Mention = new ArrayList<>();


    public FriendsCirclePublishBean() {
    }

    protected FriendsCirclePublishBean(Parcel in) {
        ContentType = in.readInt();
        UserID = in.readLong();
        Content = in.readString();
        Permission = in.readInt();
        Longitude = in.readDouble();
        Latitude = in.readDouble();
        LocationName = in.readString();
        LocationAddress = in.readString();
        LocationCity = in.readString();
        Tips = in.readString();
        Topic = in.createTypedArrayList(TopicBean.CREATOR);
        Medias = in.createTypedArrayList(FcMediaBean.CREATOR);
    }

    public static final Creator<FriendsCirclePublishBean> CREATOR = new Creator<FriendsCirclePublishBean>() {
        @Override
        public FriendsCirclePublishBean createFromParcel(Parcel in) {
            return new FriendsCirclePublishBean(in);
        }

        @Override
        public FriendsCirclePublishBean[] newArray(int size) {
            return new FriendsCirclePublishBean[size];
        }
    };

    public int getContentType() {
        return ContentType;
    }

    public void setContentType(int ContentType) {
        this.ContentType = ContentType;
    }

    public long getUserID() {
        return UserID;
    }

    public void setUserID(long UserID) {
        this.UserID = UserID;
    }

    public String getContent() {
        return Content;
    }

    public void setContent(String Content) {
        this.Content = Content;
    }

    public int getPermission() {
        return Permission;
    }

    public void setPermission(int Right) {
        this.Permission = Right;
    }

    public double getLongitude() {
        return Longitude;
    }

    public void setLongitude(double Longitude) {
        this.Longitude = Longitude;
    }

    public double getLatitude() {
        return Latitude;
    }

    public void setLatitude(double Latitude) {
        this.Latitude = Latitude;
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

    public String getTips() {
        return Tips;
    }

    public void setTips(String Tips) {
        this.Tips = Tips;
    }

    public ArrayList<FcMediaBean> getMedias() {
        return Medias;
    }

    public void setMedias(ArrayList<FcMediaBean> medias) {
        Medias = medias;
    }

    public ArrayList<FCEntitysRequest> getEntitys() {
        return Entitys;
    }

    public void setEntitys(ArrayList<FCEntitysRequest> entitys) {
        Entitys = entitys;
    }

//    public ArrayList<Integer> getMention() {
//        return Mention;
//    }
//
//    public void setMention(ArrayList<Integer> mention) {
//        Mention = mention;
//    }

    public ArrayList<TopicBean> getTopics() {
        return Topic;
    }

    public void setTopics(ArrayList<TopicBean> topics) {
        Topic = topics;
    }

    @Override
    public String toString() {
        return "FriendsCirclePublishBean{" +
                "ContentType=" + ContentType +
                ", UserID=" + UserID +
                ", Content='" + Content + '\'' +
                ", Permission=" + Permission +
                ", Longitude=" + Longitude +
                ", Latitude=" + Latitude +
                ", LocationName='" + LocationName + '\'' +
                ", LocationAddress='" + LocationAddress + '\'' +
                ", LocationCity='" + LocationCity + '\'' +
                ", Tips='" + Tips + '\'' +
                ", Medias=" + Medias +
                ", Entitys=" + Entitys +
                ", Topics=" + Topic +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(ContentType);
        dest.writeLong(UserID);
        dest.writeString(Content);
        dest.writeInt(Permission);
        dest.writeDouble(Longitude);
        dest.writeDouble(Latitude);
        dest.writeString(LocationName);
        dest.writeString(LocationAddress);
        dest.writeString(LocationCity);
        dest.writeString(Tips);
        dest.writeTypedList(Topic);
        dest.writeTypedList(Medias);
    }
}
