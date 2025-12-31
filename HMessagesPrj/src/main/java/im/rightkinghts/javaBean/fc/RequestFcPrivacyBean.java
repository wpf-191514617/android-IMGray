package im.rightkinghts.javaBean.fc;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-13 20:31
 * @description: 朋友圈隐私设置
 */
public class RequestFcPrivacyBean implements Serializable {
    private long UserID;
    private long IgnoreID;

    public RequestFcPrivacyBean(long userID, long ignoreID) {
        UserID = userID;
        IgnoreID = ignoreID;
    }

    public long getUserID() {
        return UserID;
    }

    public void setUserID(long userID) {
        UserID = userID;
    }

    public long getIgnoreID() {
        return IgnoreID;
    }

    public void setIgnoreID(long ignoreID) {
        IgnoreID = ignoreID;
    }
}
