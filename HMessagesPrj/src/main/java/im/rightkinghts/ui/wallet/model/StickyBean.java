package im.rightkinghts.ui.wallet.model;

public class StickyBean {

    private int type;

    private String dateTime;

    private BillRecordResBillListBean bean;

    private BillRecordResStatisticsBean statistics;


    public StickyBean(String dateTime, BillRecordResStatisticsBean statistics, int type) {
        this.dateTime = dateTime;
        this.type = type;
        this.statistics = statistics;
    }


    public StickyBean(BillRecordResBillListBean bean, int type) {
        this.bean = bean;
        this.type = type;
    }


    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public BillRecordResBillListBean getBean() {
        return bean;
    }

    public void setBean(BillRecordResBillListBean bean) {
        this.bean = bean;
    }

    public BillRecordResStatisticsBean getStatistics() {
        return statistics;
    }

    public void setStatistics(BillRecordResStatisticsBean statistics) {
        this.statistics = statistics;
    }

    public int getType() {
        return type;
    }
}
