package im.rightkinghts.ui.hui.packet.bean;

import java.util.ArrayList;

/**
 * 查看红包详情的响应数据
 */
public class RedpacketDetailResponse {

    private RedpacketBean red;                              // 红包信息
    private ArrayList<RedpacketDetailRecord> record;        // 红包领取记录

    public RedpacketBean getRed() {
        return red;
    }

    public ArrayList<RedpacketDetailRecord> getRecord() {
        return record;
    }

}
