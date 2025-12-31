package com.bjz.comm.net.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * Copyright (C), 2020,
 *
 * @version: 1.0
 * @create-date: 2020/9/19 15:21
 * @last-modify-date: 2020/9/19 15:21
 * @description:
 */
public class RespTopicBean {

    private List<Item> Topics;

    public List<Item> getTopics() {
        return Topics == null ? new ArrayList<>() : Topics;
    }

    public static class Item {
        public int ID;
        public int TopicID;
        public String TopicName;
        public int TypeID;
        public int Status;
        public int Tag;//1,新 2,推荐
        public String Subtitle;
    }
}
