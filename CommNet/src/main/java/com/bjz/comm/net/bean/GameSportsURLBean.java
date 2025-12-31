package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class GameSportsURLBean implements Parcelable {

    /**
     * status : 1
     * msg : SUCCESS
     * data : {"loginurl":"https://xj-sb-asia-w3.prdasbbwla2.com/zh-cn/sports?sni=v2wu5mdrxftuu33pt4fpv5qn"}
     */

    private int status;
    private String msg;
    private GameSportsLoginUrlBean data;

    public GameSportsURLBean() {
    }

    protected GameSportsURLBean(Parcel in) {
        status = in.readInt();
        msg = in.readString();
    }

    public static final Creator<GameSportsURLBean> CREATOR = new Creator<GameSportsURLBean>() {
        @Override
        public GameSportsURLBean createFromParcel(Parcel in) {
            return new GameSportsURLBean(in);
        }

        @Override
        public GameSportsURLBean[] newArray(int size) {
            return new GameSportsURLBean[size];
        }
    };

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public GameSportsLoginUrlBean getData() {
        return data;
    }

    public void setData(GameSportsLoginUrlBean data) {
        this.data = data;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(status);
        dest.writeString(msg);
    }
}
