package im.rightkinghts.ui.wallet.model;

import java.io.Serializable;

public class PayChannelBean implements Serializable {



    private String channelCode;
    private PayTypeListBean payType;

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public PayTypeListBean getPayType() {
        return payType;
    }

    public void setPayType(PayTypeListBean payType) {
        this.payType = payType;
    }
}
