package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * 他人朋友圈主页列表返回实体类
 */
public class RespOthersFcListBean implements Parcelable, Serializable {
    private static final long serialVersionUID = -8486142001897485591L;

    private ArrayList<RespFcListBean> Forums;
    private long LastForumID;
    private boolean Finish;


    protected RespOthersFcListBean(Parcel in) {
        Forums = in.createTypedArrayList(RespFcListBean.CREATOR);
        LastForumID = in.readLong();
        Finish = in.readByte() != 0;
    }

    public static final Creator<RespOthersFcListBean> CREATOR = new Creator<RespOthersFcListBean>() {
        @Override
        public RespOthersFcListBean createFromParcel(Parcel in) {
            return new RespOthersFcListBean(in);
        }

        @Override
        public RespOthersFcListBean[] newArray(int size) {
            return new RespOthersFcListBean[size];
        }
    };

    public ArrayList<RespFcListBean> getForums() {
        return Forums;
    }

    public void setForums(ArrayList<RespFcListBean> forums) {
        Forums = forums;
    }

    public long getLastForumID() {
        return LastForumID;
    }

    public void setLastForumID(long lastForumID) {
        LastForumID = lastForumID;
    }

    public boolean isFinish() {
        return Finish;
    }

    public void setFinish(boolean finish) {
        Finish = finish;
    }

    @Override
    public String toString() {
        return "RespOthersFcListBean{" +
                "Forums=" + Forums +
                ", Finish=" + Finish +
                ", LastForumID=" + LastForumID +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeTypedList(Forums);
        dest.writeLong(LastForumID);
        dest.writeByte((byte) (Finish ? 1 : 0));
    }
}
