package im.rightkinghts.ui.wallet.model;

public class WithdrawResBean {

    private long id;
    private long cashAmount;
    private long otherAmount;
    private long frozenCash;
    private long freezeOthers;
    private int userId;
    private long type;
    private String createTime;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCashAmount() {
        return cashAmount;
    }

    public void setCashAmount(long cashAmount) {
        this.cashAmount = cashAmount;
    }

    public long getOtherAmount() {
        return otherAmount;
    }

    public void setOtherAmount(long otherAmount) {
        this.otherAmount = otherAmount;
    }

    public long getFrozenCash() {
        return frozenCash;
    }

    public void setFrozenCash(long frozenCash) {
        this.frozenCash = frozenCash;
    }

    public long getFreezeOthers() {
        return freezeOthers;
    }

    public void setFreezeOthers(long freezeOthers) {
        this.freezeOthers = freezeOthers;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public long getType() {
        return type;
    }

    public void setType(long type) {
        this.type = type;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
