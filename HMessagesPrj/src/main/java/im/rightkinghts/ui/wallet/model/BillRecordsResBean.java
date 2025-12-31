package im.rightkinghts.ui.wallet.model;

import java.util.ArrayList;

public class BillRecordsResBean {

    private String dateTime;

    private ArrayList<BillRecordResBillListBean> billList;

    private BillRecordResStatisticsBean statistics;


    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public ArrayList<BillRecordResBillListBean> getBillList() {
        return billList;
    }

    public void setBillList(ArrayList<BillRecordResBillListBean> billList) {
        this.billList = billList;
    }

    public BillRecordResStatisticsBean getStatistics() {
        return statistics;
    }

    public void setStatistics(BillRecordResStatisticsBean statistics) {
        this.statistics = statistics;
    }
}
