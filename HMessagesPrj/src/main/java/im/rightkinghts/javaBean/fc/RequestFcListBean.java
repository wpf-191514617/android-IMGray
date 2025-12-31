package im.rightkinghts.javaBean.fc;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-09 19:50
 * @description: 请求朋友圈主页列表
 */
public class RequestFcListBean implements Serializable {
    private long   UserID  ;
    /**
     * 偏移位置
     */
    private int   OffsetNo;
    /**
     * 最大行数
     */
    private int   LimitCount;
    /**
     * OrderID
     */
    private int   OrderID = 1;

    public RequestFcListBean( ) {

    }
    public RequestFcListBean(long userID, int offsetNo, int limitCount ) {
        UserID = userID;
        OffsetNo = offsetNo;
        LimitCount = limitCount;
    }

    public long getUserID() {
        return UserID;
    }

    public void setUserID(long userID) {
        UserID = userID;
    }

    public int getOffsetNo() {
        return OffsetNo;
    }

    public void setOffsetNo(int offsetNo) {
        OffsetNo = offsetNo;
    }

    public int getLimitCount() {
        return LimitCount;
    }

    public void setLimitCount(int limitCount) {
        LimitCount = limitCount;
    }

    public int getOrderID() {
        return OrderID;
    }

    public void setOrderID(int orderID) {
        OrderID = orderID;
    }
}
