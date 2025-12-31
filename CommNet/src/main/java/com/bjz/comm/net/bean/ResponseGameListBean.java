package com.bjz.comm.net.bean;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @description: 游戏大厅返回数据
 */
public class ResponseGameListBean implements Serializable {
    private int code;
    private String msg;
    private String requestId;
    private ArrayList<MiniGameBean> data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public ArrayList<MiniGameBean> getData() {
        return data;
    }

    public void setData(ArrayList<MiniGameBean> data) {
        this.data = data;
    }
}
