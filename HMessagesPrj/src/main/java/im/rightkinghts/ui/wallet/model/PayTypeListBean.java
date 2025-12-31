package im.rightkinghts.ui.wallet.model;

import java.io.Serializable;

public class PayTypeListBean implements Serializable {
    private String belongType;
    private String payType;
    private AmountRulesBean amountRules;
    private String rate;
    private String name;
    private int supportId;
    private int templateId;

    public String getBelongType() {
        return belongType;
    }

    public void setBelongType(String belongType) {
        this.belongType = belongType;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public AmountRulesBean getAmountRules() {
        return amountRules;
    }

    public void setAmountRules(AmountRulesBean amountRules) {
        this.amountRules = amountRules;
    }

    public String getRate() {
        return rate;
    }

    public void setRate(String rate) {
        this.rate = rate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSupportId() {
        return supportId;
    }

    public void setSupportId(int supportId) {
        this.supportId = supportId;
    }

    public int getTemplateId() {
        return templateId;
    }

    public void setTemplateId(int templateId) {
        this.templateId = templateId;
    }
}
