package com.bjz.comm.net.bean;

import java.io.Serializable;

/**
 * 是否关注
 */
public class RespFcFollowBean implements Serializable {
    private boolean HasFollow;

    public boolean isHasFollow() {
        return HasFollow;
    }

    public void setHasFollow(boolean hasFollow) {
        HasFollow = hasFollow;
    }
}
