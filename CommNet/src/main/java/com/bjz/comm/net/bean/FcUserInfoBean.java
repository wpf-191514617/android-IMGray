package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * 朋友圈用户信息
 */
public class FcUserInfoBean implements Parcelable, Serializable {

    private static final long serialVersionUID = -5042866721105262380L;
    @SerializedName("user_id")
    private int userId;
    @SerializedName("access_hash")
    private long accessHash;
    @SerializedName("first_name")
    private String firstName;
    @SerializedName("last_name")
    private String lastName;
    private int sex;
    private String username;
    private int birthday;
    private AvatarPhotoBean photo;


    public FcUserInfoBean() {
    }


    protected FcUserInfoBean(Parcel in) {
        userId = in.readInt();
        accessHash = in.readLong();
        firstName = in.readString();
        lastName = in.readString();
        sex = in.readInt();
        username = in.readString();
        birthday = in.readInt();
    }

    public static final Creator<FcUserInfoBean> CREATOR = new Creator<FcUserInfoBean>() {
        @Override
        public FcUserInfoBean createFromParcel(Parcel in) {
            return new FcUserInfoBean(in);
        }

        @Override
        public FcUserInfoBean[] newArray(int size) {
            return new FcUserInfoBean[size];
        }
    };

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public long getAccessHash() {
        return accessHash;
    }

    public void setAccessHash(long accessHash) {
        this.accessHash = accessHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getBirthday() {
        return birthday;
    }

    public void setBirthday(int birthday) {
        this.birthday = birthday;
    }

    public AvatarPhotoBean getPhoto() {
        return photo;
    }

    public void setPhoto(AvatarPhotoBean photo) {
        this.photo = photo;
    }


    @Override
    public String toString() {
        return "FcUserInfoBean{" +
                "userId=" + userId +
                ", accessHash=" + accessHash +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", sex=" + sex +
                ", username='" + username + '\'' +
                ", birthday=" + birthday +
                ", photo=" + photo +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(userId);
        dest.writeLong(accessHash);
        dest.writeString(firstName);
        dest.writeString(lastName);
        dest.writeInt(sex);
        dest.writeString(username);
        dest.writeInt(birthday);
    }
}
