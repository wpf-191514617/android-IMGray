package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * 查询返回用户朋友圈权限设置
 */
public class RespFcIgnoreBean implements Serializable {

    private boolean LookMe;
    private boolean LookOther;

    public boolean isLookMe() {
        return LookMe;
    }

    public void setLookMe(boolean lookMe) {
        LookMe = lookMe;
    }

    public boolean isLookOther() {
        return LookOther;
    }

    public void setLookOther(boolean lookOther) {
        LookOther = lookOther;
    }
}
