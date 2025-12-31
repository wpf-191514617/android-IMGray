package im.rightkinghts.ui.hui.packet.bean;

import java.util.ArrayList;

import im.rightkinghts.messenger.UserConfig;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/8 21:31
 * @description: 发送红包、检测红包状态、获取红包响应的数据结构
 */
public class RedpacketResponse {

    /**
     * 当前红包信息
     *
     * @see RedpacketBean
     */
    private RedpacketBean red;

    /**
     * 当前红包领取用户的id
     * 用于确认自己是否已经领取过该红，确定红包的显示样式
     */
    private ArrayList<Integer> userList;

    private int statusRecv = -1;

    /**
     * 该红包领取记录：为了兼容改版前发出的红包显示
     */
    private ArrayList<RedpacketDetailRecord> records;

    /**
     * 用于缓存中表示自己的领取状态
     * 1表示以领取
     * 0表示未领取
     * ps：默认值-1表示红包未在最终状态时，不使用缓存状态（可以在优化，但是红包信息无法达到最终的完整度）
     */
    private int selfStatus = -1;

    public RedpacketBean getRed() {
        return red;
    }

    public void setRed(RedpacketBean red) {
        this.red = red;
    }


    /**
     * 判断自己是否有领取过红包
     *
     * @return baolean 是否领取
     */
    public boolean isReceived() {
        if ((userList == null || userList.size() == 0) && (records == null || records.size() == 0)) {
            return false;
        }

        boolean finish = red.getStatusInt() == 1 || red.getStatusInt() == 2;
        if (finish) {
            // 当红包已经领取完或者过期的情况下,缓存状态
            if (selfStatus == 1) {
                return true;
            }
            if (selfStatus == 0) {
                return false;
            }
        }

        if (userList != null && userList.size() > 0) {
            for (Integer uid : userList) {
                if (uid == UserConfig.getInstance(UserConfig.selectedAccount).clientUserId) {
                    if (finish) {
                        selfStatus = 1;
                    }
                    return true;
                }
            }
        }

        if (records != null && records.size() > 0) {
            for (RedpacketDetailRecord record : records) {
                if (record.getUserIdInt() == UserConfig.getInstance(UserConfig.selectedAccount).clientUserId) {
                    if (finish) {
                        selfStatus = 1;
                    }
                    return true;
                }
            }
        }

        if (finish) {
            selfStatus = 0;
        }
        return false;
    }
}
