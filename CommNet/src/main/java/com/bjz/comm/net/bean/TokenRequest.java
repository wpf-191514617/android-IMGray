package com.bjz.comm.net.bean;

/**
 * 获取token
 */
public class TokenRequest {
    private String Token;
    private int flag;

    public String getToken() {
        return Token;
    }

    public void setToken(String token) {
        Token = token;
    }

    public void setFlag(int flag) {
        this.flag = flag;
    }

    public int getFlag() {
        return flag;
    }
}
