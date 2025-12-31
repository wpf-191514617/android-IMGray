package im.rightkinghts.ui.wallet.model;

public class BillRecordResStatisticsBean {

    private String dateTime;
    private int incomeAmount;
    private int expenditureAmount;

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public int getIncomeAmount() {
        return incomeAmount;
    }

    public void setIncomeAmount(int incomeAmount) {
        this.incomeAmount = incomeAmount;
    }

    public int getExpenditureAmount() {
        return expenditureAmount;
    }

    public void setExpenditureAmount(int expenditureAmount) {
        this.expenditureAmount = expenditureAmount;
    }
}
