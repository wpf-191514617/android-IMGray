package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * 数字钱包token
 */
public class DigitalTokenBean implements Parcelable {
    //小程序id
    private int id;
    //token
    private String token;
    //客户端上传给服务器的随机16字节字符串
    private String clientNonce;
    //服务器返回16字节字符串
    private String serverNonce;
    //服务器是否已经开通数字钱包(true表示已经开通数字钱包，false为未开通)
    private boolean digitalWallet;
    //过期时间
    private int expire;

    public DigitalTokenBean() {
    }

    public DigitalTokenBean(String token, String clientNonce, String serverNonce, boolean digitalWallet, int expire) {
        this.id = id;
        this.token = token;
        this.clientNonce = clientNonce;
        this.serverNonce = serverNonce;
        this.digitalWallet = digitalWallet;
        this.expire = expire;
    }

    public DigitalTokenBean(int id, String token, String clientNonce, String serverNonce, boolean digitalWallet, int expire) {
        this.id = id;
        this.token = token;
        this.clientNonce = clientNonce;
        this.serverNonce = serverNonce;
        this.digitalWallet = digitalWallet;
        this.expire = expire;
    }

    protected DigitalTokenBean(Parcel in) {
        id = in.readInt();
        token = in.readString();
        clientNonce = in.readString();
        serverNonce = in.readString();
        digitalWallet = in.readByte() != 0;
        expire = in.readInt();
    }

    public static final Creator<DigitalTokenBean> CREATOR = new Creator<DigitalTokenBean>() {
        @Override
        public DigitalTokenBean createFromParcel(Parcel in) {
            return new DigitalTokenBean(in);
        }

        @Override
        public DigitalTokenBean[] newArray(int size) {
            return new DigitalTokenBean[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getClientNonce() {
        return clientNonce;
    }

    public void setClientNonce(String clientNonce) {
        this.clientNonce = clientNonce;
    }

    public String getServerNonce() {
        return serverNonce;
    }

    public void setServerNonce(String serverNonce) {
        this.serverNonce = serverNonce;
    }

    public boolean isDigitalWallet() {
        return digitalWallet;
    }

    public void setDigitalWallet(boolean digitalWallet) {
        this.digitalWallet = digitalWallet;
    }

    public int getExpire() {
        return expire;
    }

    public void setExpire(int expire) {
        this.expire = expire;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(token);
        dest.writeString(clientNonce);
        dest.writeString(serverNonce);
        dest.writeByte((byte) (digitalWallet ? 1 : 0));
        dest.writeInt(expire);
    }

    @Override
    public String toString() {
        return "DigitalTokenBean{" +
                "id='" + id + '\'' +
                "token='" + token + '\'' +
                ", clientNonce='" + clientNonce + '\'' +
                ", serverNonce='" + serverNonce + '\'' +
                ", digitalWallet='" + digitalWallet + '\'' +
                ", expire=" + expire +
                '}';
    }
}
