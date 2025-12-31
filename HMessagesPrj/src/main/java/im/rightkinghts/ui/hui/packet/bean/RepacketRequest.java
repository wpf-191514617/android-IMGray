package im.rightkinghts.ui.hui.packet.bean;

import im.rightkinghts.javaBean.hongbao.UnifyBean;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/4 11:48
 * @description: 紅包发送数据结构, 基础信息部分在UnifyBean
 */
public class RepacketRequest extends UnifyBean {

    private String redType;                  // 红包类型(0个人：1群，2群个人) tradeType为1必填项
    private String grantType;                // 红包发放类型(0固定 1手气 ) tradeType为1必填项 当为固定的时候 固定金额*数量需要=总金额
    private String groups;                   // 群号 (redType为1,2必填项)
    private String groupsName;               // 群号名字 (redType为1,2必填项)
    private String fixedAmount;              // 固定金额 (grantType:0必填项) (单位分)
    private Integer number;                  // 红包数量 (必填项)

    public void setRedType(String redType) {
        this.redType = redType;
    }

    public void setGrantType(String grantType) {
        this.grantType = grantType;
    }

    public void setGroups(String groups) {
        this.groups = groups;
    }

    public void setGroupsName(String groupsName) {
        this.groupsName = groupsName;
    }

    public void setFixedAmount(String fixedAmount) {
        this.fixedAmount = fixedAmount;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
}
