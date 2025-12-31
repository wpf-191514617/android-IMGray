package com.bjz.comm.net.bean;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * 获取朋友圈未读列表
 */
public class FcUnreadMsgBean implements Serializable {
    private ArrayList<Integer> Sender;
    private int Count;

    public ArrayList<Integer> getSender() {
        return Sender;
    }

    public void setSender(ArrayList<Integer> sender) {
        Sender = sender;
    }

    public int getCount() {
        return Count;
    }

    public void setCount(int count) {
        Count = count;
    }
}
