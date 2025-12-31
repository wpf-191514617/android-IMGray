package com.bjz.comm.net.bean;


public class BResponseNoData {
    public String Code;
    public String Message;
    private int State;

    public boolean isState() {
        return State == 200;
    }

    public int getState() {
        return State;
    }

    public String getCode() {
        return Code;
    }

    public void setCode(String code) {
        Code = code;
    }

    public String getMessage() {
        return Message;
    }

    public void setMessage(String message) {
        Message = message;
    }

    public void setState(int state) {
        State = state;
    }
}
