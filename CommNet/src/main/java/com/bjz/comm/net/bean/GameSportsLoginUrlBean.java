package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class GameSportsLoginUrlBean implements Parcelable {
    /**
     * loginurl : https://xj-sb-asia-w3.prdasbbwla2.com/zh-cn/sports?sni=v2wu5mdrxftuu33pt4fpv5qn
     */

    private String loginurl;

    public GameSportsLoginUrlBean() {
    }

    protected GameSportsLoginUrlBean(Parcel in) {
        loginurl = in.readString();
    }

    public static final Creator<GameSportsLoginUrlBean> CREATOR = new Creator<GameSportsLoginUrlBean>() {
        @Override
        public GameSportsLoginUrlBean createFromParcel(Parcel in) {
            return new GameSportsLoginUrlBean(in);
        }

        @Override
        public GameSportsLoginUrlBean[] newArray(int size) {
            return new GameSportsLoginUrlBean[size];
        }
    };

    public String getLoginurl() {
        return loginurl;
    }

    public void setLoginurl(String loginurl) {
        this.loginurl = loginurl;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(loginurl);
    }
}
