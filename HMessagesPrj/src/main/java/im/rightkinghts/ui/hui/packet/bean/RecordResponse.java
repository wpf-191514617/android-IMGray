package im.rightkinghts.ui.hui.packet.bean;

import java.util.ArrayList;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/16 11:30
 * @description:
 */
public class RecordResponse {

    /**
     * 红包记录列表
     */
    private ArrayList<RecordBean> record;
    /**
     * 相关信息
     */
    private RecordsInfo redCount;

    public RecordsInfo getRedCount() {
        return redCount;
    }

    public void setRedCount(RecordsInfo redCount) {
        this.redCount = redCount;
    }

    public ArrayList<RecordBean> getRecord() {
        return record;
    }

    public void setRecord(ArrayList<RecordBean> record) {
        this.record = record;
    }
}
