package im.rightkinghts.ui.wallet.model;

import java.util.ArrayList;

public class PayChannelsResBean {

    private String channelCode;
    private ArrayList<PayTypeListBean> payTypeList;

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public ArrayList<PayTypeListBean> getPayTypeList() {
        return payTypeList;
    }

    public void setPayTypeList(ArrayList<PayTypeListBean> payTypeList) {
        this.payTypeList = payTypeList;
    }
}
