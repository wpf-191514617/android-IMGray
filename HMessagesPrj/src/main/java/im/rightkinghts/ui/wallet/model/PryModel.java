package im.rightkinghts.ui.wallet.model;

public class PryModel {

    private int type;       // 1 提现     2、支付
    private String amount;      // 操作金额
    private String rate;        // 手续费比例

    public PryModel(int type, String amount, String rate) {
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    public int getType() {
        return type;
    }

    public String getAmount() {
        return amount;
    }

    public String getRate() {
        return rate;
    }
}
