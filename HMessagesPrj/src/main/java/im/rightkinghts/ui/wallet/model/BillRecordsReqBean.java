package im.rightkinghts.ui.wallet.model;

import java.util.ArrayList;

public class BillRecordsReqBean {


    private String businessKey;
    private int userId;
    private String date;
    private ArrayList<Integer> orderTypes = new ArrayList<>();
    private int pageNum;
    private int pageSize;

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public ArrayList<Integer> getOrderTypes() {
        return orderTypes;
    }

    public void setOrderTypes(ArrayList<Integer> orderTypes) {
        this.orderTypes = orderTypes;
    }

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }
}
