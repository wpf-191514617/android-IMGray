package com.bjz.comm.net.bean;

import java.util.List;

/**
 * Copyright (C), 2020,
 *
 * @version: 1.0
 * @create-date: 2020/9/28 15:58
 * @last-modify-date: 2020/9/28 15:58
 * @description: 获取关注的用户
 */
public class ResponseFcAttentionUsertBeanV1 {

    public List<Follows> Follows;
    public List<FcUserInfoBean> Users;

    public class Follows {

        public int ID;
        public double FollowID;
        public double FollowUID;
        public double CreateAt;
        public double CreateBy;
        //互相关注
        public int EachOther;

        @Override
        public String toString() {
            return "Follows{" +
                    "ID=" + ID +
                    ", FollowID=" + FollowID +
                    ", FollowUID=" + FollowUID +
                    ", CreateAt=" + CreateAt +
                    ", CreateBy=" + CreateBy +
                    ", EachOther=" + EachOther +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "ResponseFcAttentionUsertBeanV1{" +
                "Follows=" + Follows +
                ", Users=" + Users +
                '}';
    }
}
