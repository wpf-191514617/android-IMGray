package com.bjz.comm.net.bean;


public class BResponseBool<T> {
    public String Code;
    public String Message;
    private boolean State;
    public T Data;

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

    public void setState(boolean state) {
        State = state;
    }

    public boolean isState() {
        return State;
    }


}
