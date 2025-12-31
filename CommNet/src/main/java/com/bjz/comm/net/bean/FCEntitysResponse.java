package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;

/**
 * 超链接返回实体类
 */
//@Table("fc_list_entitys")
public class FCEntitysResponse implements Parcelable, Serializable {
    private static final long serialVersionUID = -1514867824432041313L;
    //    @PrimaryKey(AssignType.AUTO_INCREMENT)
    private int id;
    private int UserID;
    //先取user的first_name，如果发布朋友圈列表有重复，则first_name(username)
    private String UserName;
    private long AccessHash;
    private int Type;
    private int Offset;
    private int Limit;
    //(Unicode编码)
    private int UOffset;
    private int ULimit;

    public FCEntitysResponse(String userName, int userID, long accessHash) {
        this.UserName = userName;
        this.UserID = userID;
        this.AccessHash = accessHash;
    }

    protected FCEntitysResponse(Parcel in) {
        id = in.readInt();
        UserID = in.readInt();
        UserName = in.readString();
        AccessHash = in.readLong();
        Type = in.readInt();
        Offset = in.readInt();
        Limit = in.readInt();
        UOffset = in.readInt();
        ULimit = in.readInt();
    }

    public static final Creator<FCEntitysResponse> CREATOR = new Creator<FCEntitysResponse>() {
        @Override
        public FCEntitysResponse createFromParcel(Parcel in) {
            return new FCEntitysResponse(in);
        }

        @Override
        public FCEntitysResponse[] newArray(int size) {
            return new FCEntitysResponse[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserID() {
        return UserID;
    }

    public void setUserID(int userID) {
        UserID = userID;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public long getAccessHash() {
        return AccessHash;
    }

    public void setAccessHash(long accessHash) {
        AccessHash = accessHash;
    }

    public int getType() {
        return Type;
    }

    public void setType(int type) {
        Type = type;
    }

    public int getOffset() {
        return Offset;
    }

    public void setOffset(int offset) {
        Offset = offset;
    }

    public int getLimit() {
        return Limit;
    }

    public void setLimit(int limit) {
        Limit = limit;
    }

    public int getUOffset() {
        return UOffset;
    }

    public void setUOffset(int UOffset) {
        this.UOffset = UOffset;
    }

    public int getULimit() {
        return ULimit;
    }

    public void setULimit(int ULimit) {
        this.ULimit = ULimit;
    }

    @Override
    public String toString() {
        return "FCEntitysResponse{" +
                "id=" + id +
                ", UserID=" + UserID +
                ", UserName='" + UserName + '\'' +
                ", AccessHash=" + AccessHash +
                ", Type=" + Type +
                ", Offset=" + Offset +
                ", Limit=" + Limit +
                ", UOffset=" + UOffset +
                ", ULimit=" + ULimit +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(UserID);
        dest.writeString(UserName);
        dest.writeLong(AccessHash);
        dest.writeInt(Type);
        dest.writeInt(Offset);
        dest.writeInt(Limit);
        dest.writeInt(UOffset);
        dest.writeInt(ULimit);
    }
}
