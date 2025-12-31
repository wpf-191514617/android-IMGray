package im.rightkinghts.ui.hui.packet;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.blankj.utilcode.util.GsonUtils;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.javaBean.PayBillOverBean;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPCRedpacket;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryImageView;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020
 *
 * @date: 2020/9/3 17:32
 * 富文本——账单详情页面
 */
public class BillDetailsActivity extends BaseFragment {

    @BindView(R.id.ivIcon)
    ImageView ivIcon;
    @BindView(R.id.tvAmount)
    TextView tvAmount;

    @BindView(R.id.llIconView)
    LinearLayout llIconView;
    @BindView(R.id.ivIcon2)
    ImageView ivIcon2;
    @BindView(R.id.tvAmount2)
    TextView tvAmount2;

    //普通交易通知
    @BindView(R.id.llContainer)
    LinearLayout llContainer;
    @BindView(R.id.tvRowName1)
    MryTextView tvRowName1;
    @BindView(R.id.tvRowAddress1)
    MryTextView tvRowAddress1;
    @BindView(R.id.ivRowCopy1)
    MryImageView ivRowCopy1;
    @BindView(R.id.tvRowName2)
    MryTextView tvRowName2;
    @BindView(R.id.tvRowAddress2)
    MryTextView tvRowAddress2;
    @BindView(R.id.ivRowCopy2)
    MryImageView ivRowCopy2;
    @BindView(R.id.tvRowName3)
    MryTextView tvRowName3;
    @BindView(R.id.tvRowAddress3)
    MryTextView tvRowAddress3;
    @BindView(R.id.ivRowCopy3)
    MryImageView ivRowCopy3;
    @BindView(R.id.tvRowName4)
    MryTextView tvRowName4;
    @BindView(R.id.tvRowAddress4)
    MryTextView tvRowAddress4;
    @BindView(R.id.tvRowName5)
    MryTextView tvRowName5;
    @BindView(R.id.tvRowAddress5)
    MryTextView tvRowAddress5;
    @BindView(R.id.rlRow6)
    RelativeLayout rlRow6;
    @BindView(R.id.tvRowName6)
    MryTextView tvRowName6;
    @BindView(R.id.tvRowAddress6)
    MryTextView tvRowAddress6;
    @BindView(R.id.tvRowName7)
    MryTextView tvRowName7;
    @BindView(R.id.tvRowAddress7)
    MryTextView tvRowAddress7;
    @BindView(R.id.rlRow8)
    RelativeLayout rlRow8;
    @BindView(R.id.tvRowName8)
    MryTextView tvRowName8;
    @BindView(R.id.tvRowAddress8)
    MryTextView tvRowAddress8;

    //币币交易通知
    @BindView(R.id.llCurrencyContainer)
    LinearLayout llCurrencyContainer;
    @BindView(R.id.llCurrencyInfo1)
    LinearLayout llCurrencyInfo1;
    @BindView(R.id.rlCurrencyRow1)
    RelativeLayout rlCurrencyRow1;
    @BindView(R.id.rlCurrencyRow2)
    RelativeLayout rlCurrencyRow2;
    @BindView(R.id.rlCurrencyRow4)
    RelativeLayout rlCurrencyRow4;
    @BindView(R.id.rlCurrencyRow5)
    RelativeLayout rlCurrencyRow5;
    @BindView(R.id.tvRow1Name)
    TextView tvRow1Name;
    @BindView(R.id.tvRow1Info)
    MryTextView tvRow1Info;
    @BindView(R.id.tvRow2Name)
    TextView tvRow2Name;
    @BindView(R.id.tvRow2Info)
    MryTextView tvRow2Info;
    @BindView(R.id.tvRow3Name)
    TextView tvRow3Name;
    @BindView(R.id.tvRow3Info)
    MryTextView tvRow3Info;
    @BindView(R.id.tvRow4Name)
    TextView tvRow4Name;
    @BindView(R.id.tvRow4Info)
    MryTextView tvRow4Info;
    @BindView(R.id.tvRow5Name)
    TextView tvRow5Name;
    @BindView(R.id.tvRow5Info)
    MryTextView tvRow5Info;
    @BindView(R.id.tvRow6Name)
    TextView tvRow6Name;
    @BindView(R.id.tvRow6Info)
    MryTextView tvRow6Info;
    @BindView(R.id.ivRow6Copy)
    MryImageView ivRow6Copy;
    @BindView(R.id.tvRow7Name)
    TextView tvRow7Name;
    @BindView(R.id.tvRow7Info)
    MryTextView tvRow7Info;
    @BindView(R.id.tvRow8Name)
    TextView tvRow8Name;
    @BindView(R.id.tvRow8Info)
    MryTextView tvRow8Info;
    @BindView(R.id.tvRow9Name)
    TextView tvRow9Name;
    @BindView(R.id.tvRow9Info)
    MryTextView tvRow9Info;
    @BindView(R.id.tvRow10Name)
    TextView tvRow10Name;
    @BindView(R.id.tvRow10Info)
    MryTextView tvRow10Info;
    @BindView(R.id.tvRow11Name)
    TextView tvRow11Name;
    @BindView(R.id.tvRow11Info)
    MryTextView tvRow11Info;

    //法币交易通知
    @BindView(R.id.llFiatContainer)
    LinearLayout llFiatContainer;
    @BindView(R.id.llFiatInfo1)
    LinearLayout llFiatInfo1;
    @BindView(R.id.tvFiatRow1Name)
    TextView tvFiatRow1Name;
    @BindView(R.id.tvFiatRow1Info)
    MryTextView tvFiatRow1Info;
    @BindView(R.id.tvFiatRow2Name)
    TextView tvFiatRow2Name;
    @BindView(R.id.tvFiatRow2Info)
    MryTextView tvFiatRow2Info;
    @BindView(R.id.tvFiatRow3Name)
    TextView tvFiatRow3Name;
    @BindView(R.id.tvFiatRow3Info)
    MryTextView tvFiatRow3Info;
    @BindView(R.id.tvFiatRow4Name)
    TextView tvFiatRow4Name;
    @BindView(R.id.tvFiatRow4Info)
    MryTextView tvFiatRow4Info;
    @BindView(R.id.tvFiatRow5Name)
    TextView tvFiatRow5Name;
    @BindView(R.id.tvFiatRow5Info)
    MryTextView tvFiatRow5Info;
    @BindView(R.id.tvFiatRow6Name)
    TextView tvFiatRow6Name;
    @BindView(R.id.tvFiatRow6Info)
    MryTextView tvFiatRow6Info;
    @BindView(R.id.tvFiatRow7Name)
    TextView tvFiatRow7Name;
    @BindView(R.id.tvFiatRow7Info)
    MryTextView tvFiatRow7Info;
    @BindView(R.id.tvFiatRow8Name)
    TextView tvFiatRow8Name;
    @BindView(R.id.tvFiatRow8Info)
    MryTextView tvFiatRow8Info;
    @BindView(R.id.tvFiatRow9Name)
    TextView tvFiatRow9Name;
    @BindView(R.id.tvFiatRow9Info)
    MryTextView tvFiatRow9Info;
    @BindView(R.id.tvFiatRow10Name)
    TextView tvFiatRow10Name;
    @BindView(R.id.tvFiatRow10Info)
    MryTextView tvFiatRow10Info;


    private MessageObject mMessageObject;
    private Context mContext;
    private PayBillOverBean bean;
    private Toast toast;

    public BillDetailsActivity(MessageObject message) {
        this.mMessageObject = message;
    }

    @Override
    public View createView(Context context) {
        this.mContext = context;
        fragmentView = LayoutInflater.from(mContext).inflate(R.layout.activity_bill_details_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initActionBar();
        initViews();
        return fragmentView;
    }

    @SuppressLint("SetTextI18n")
    private void initViews() {
        llContainer.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        llCurrencyInfo1.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        llFiatInfo1.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        if (mMessageObject.type == MessageObject.TYPE_PAYBILL) {
            TLRPCRedpacket.CL_messagesPayBillOverMedia media = (TLRPCRedpacket.CL_messagesPayBillOverMedia) mMessageObject.messageOwner.media;
            String data = TLJsonResolve.getData(media.data);
            bean = GsonUtils.fromJson(data, PayBillOverBean.class);
            String commodity = "";
            String money = "";
            if (bean.coin_code.contains("-")) {
                String[] split = bean.coin_code.split("-");
                commodity = split[0];
                money = split[1];
            } else {
                commodity = bean.coin_code;
            }
            switch (commodity) {
                case "BTC":
                    ivIcon.setImageResource(R.mipmap.icon_paybill_big);
                    break;
                case "ETH":
                    ivIcon.setImageResource(R.mipmap.icon_paybill_eth_big);
                    break;
                case "USDT":
                    ivIcon.setImageResource(R.mipmap.icon_paybill_usdt_big);
                    break;
                case "LTC":
                    ivIcon.setImageResource(R.mipmap.icon_paybill_ltc_big);
                    break;

            }
            switch (money) {
                case "BTC":
                    ivIcon2.setImageResource(R.mipmap.icon_paybill_big);
                    break;
                case "ETH":
                    ivIcon2.setImageResource(R.mipmap.icon_paybill_eth_big);
                    break;
                case "USDT":
                    ivIcon2.setImageResource(R.mipmap.icon_paybill_usdt_big);
                    break;
                case "LTC":
                    ivIcon2.setImageResource(R.mipmap.icon_paybill_ltc_big);
                    break;
            }
            //普通交易
            tvRowName1.setText(LocaleController.getString("PayBillTargetAddress", R.string.PayBillTargetAddress));
            tvRowAddress1.setText(TextUtils.isEmpty(bean.deal_with) ? "" : bean.deal_with);
            tvRowName2.setText("TxID");
            tvRowAddress2.setText(TextUtils.isEmpty(bean.deal_txId) ? "" : bean.deal_txId);
            tvRowName3.setText(LocaleController.getString("PayBillOrderNumber", R.string.PayBillOrderNumber));
            tvRowAddress3.setText(TextUtils.isEmpty(bean.order_id) ? "" : bean.order_id);
            tvRowName4.setText(LocaleController.getString("PayBillTargetType", R.string.PayBillTargetType));
            tvRowAddress4.setText(LocaleController.getString("PayBillWithdraw", R.string.PayBillWithdraw));
            tvRowName5.setText(LocaleController.getString("PayBillCurrencyType", R.string.PayBillCurrencyType));
            tvRowAddress5.setText(commodity);
            tvRowName6.setText(LocaleController.getString("PayBillHandlingFee", R.string.PayBillHandlingFee));
            tvRowAddress6.setText("¥" + setMoneyFormat(TextUtils.isEmpty(bean.deal_fees) ? "0" : bean.deal_fees));
            tvRowName7.setText(LocaleController.getString("PayBillTransferTime", R.string.PayBillTransferTime));
            tvRowAddress7.setText(bean.getCreate24HEndTimeFormat());
            tvRowName8.setText(LocaleController.getString("PayBillSummary2", R.string.PayBillSummary2));
            tvRowAddress8.setText(TextUtils.isEmpty(bean.deal_message) ? "" : bean.deal_message);

            //币币交易
            tvRow1Name.setText(LocaleController.getString("PayBillEntryCurrency", R.string.PayBillEntryCurrency));
            tvRow1Info.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.deal_num) ? "0" : bean.deal_num)) + " (" + commodity + ")");
            tvRow2Name.setText(LocaleController.getString("PayBillPaymentCurrency", R.string.PayBillPaymentCurrency));
            tvRow2Info.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount)) + " (" + money + ")");
            tvRow3Name.setText(LocaleController.getString("PayBillTransactionType", R.string.PayBillTransactionType));
//            tvRow3Info.setText(TextUtils.isEmpty(bean.deal_type) ? LocaleController.getString("PayBillMarketBuy", R.string.PayBillMarketBuy) : bean.deal_type);
            tvRow4Name.setText(LocaleController.getString("PayBillAverageBuyingPrice", R.string.PayBillAverageBuyingPrice));
            tvRow4Info.setText("1 " + commodity + " = " + (TextUtils.isEmpty(bean.buy_avg) ? "0" : bean.buy_avg) + " " + money);
            tvRow5Name.setText(LocaleController.getString("PayBillHandlingFee", R.string.PayBillHandlingFee));
//            tvRow5Info.setText(setMoneyFormat((TextUtils.isEmpty(bean.deal_fees) ? "0" : bean.deal_fees)) + " (" + commodity + ")");
            tvRow6Name.setText(LocaleController.getString("PayBillOrderNumber", R.string.PayBillOrderNumber));
            tvRow6Info.setText(TextUtils.isEmpty(bean.order_id) ? "" : bean.order_id);
            tvRow7Name.setText(LocaleController.getString("PayBillCommissionTime", R.string.PayBillCommissionTime));
            tvRow7Info.setText(bean.getCreate24HDealTimeFormat());
            tvRow8Name.setText(LocaleController.getString("PayBillTransactionTime", R.string.PayBillTransactionTime));
            tvRow8Info.setText(bean.getCreate24HEndTimeFormat());
            tvRow9Name.setText(LocaleController.getString("PayBillCommission", R.string.PayBillCommission));
            tvRow9Info.setText((TextUtils.isEmpty(bean.mandate_num) ? "" : bean.mandate_num) + " (" + commodity + ")");
            tvRow10Name.setText(LocaleController.getString("PayBillVolume", R.string.PayBillVolume));
            tvRow10Info.setText((TextUtils.isEmpty(bean.deal_num) ? "" : bean.deal_num) + " (" + commodity + ")");
            tvRow11Name.setText(LocaleController.getString("PayBillSummary2", R.string.PayBillSummary2));
            tvRow11Info.setText(TextUtils.isEmpty(bean.deal_message) ? "" : bean.deal_message);

            //法币交易
            tvFiatRow1Name.setText(LocaleController.getString("PayBillPaymentAmount", R.string.PayBillPaymentAmount));
            tvFiatRow1Info.setText(setMoneyFormat(TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount) + " (" + money + ")");
            tvFiatRow2Name.setText(LocaleController.getString("PayBillBuyPrice2", R.string.PayBillBuyPrice2));
            tvFiatRow2Info.setText(setMoneyFormat(TextUtils.isEmpty(bean.buy_avg) ? "0" : bean.buy_avg) + " (" + money + ")");
            tvFiatRow3Name.setText(LocaleController.getString("PayBillTransactionParty", R.string.PayBillTransactionParty));
            String formAddress = "";
            if (TextUtils.isEmpty(bean.deal_from)) {
                formAddress = LocaleController.getString("PayBillTheStrongestCurrencyMerchant", R.string.PayBillTheStrongestCurrencyMerchant);
            } else {
                if (bean.deal_from.length() > 13) {
                    formAddress = bean.deal_from.substring(0, 12) + "...";
                } else {
                    formAddress = bean.deal_from;
                }
            }
            tvFiatRow3Info.setText(formAddress);
            tvFiatRow4Name.setText(LocaleController.getString("PayBillHandlingFee", R.string.PayBillHandlingFee));
            tvFiatRow4Info.setText(setMoneyFormat(TextUtils.isEmpty(bean.deal_fees) ? "0" : bean.deal_fees));
            tvFiatRow5Name.setText(LocaleController.getString("PayBillOrderNumber", R.string.PayBillOrderNumber));
            tvFiatRow5Info.setText(TextUtils.isEmpty(bean.order_id) ? "0" : bean.order_id);
            tvFiatRow6Name.setText(LocaleController.getString("PayBillOrderTime", R.string.PayBillOrderTime));
            tvFiatRow6Info.setText(bean.getCreate24HDealTimeFormat());
            tvFiatRow7Name.setText(LocaleController.getString("PayBillTransactionTime", R.string.PayBillTransactionTime));
            tvFiatRow7Info.setText(bean.getCreate24HEndTimeFormat());
            tvFiatRow8Name.setText(LocaleController.getString("PayBillPaymentTime", R.string.PayBillPaymentTime));
            tvFiatRow8Info.setText(getDate(TextUtils.isEmpty(bean.payment_time) ? "0" : bean.payment_time));
            tvFiatRow9Name.setText(LocaleController.getString("PayBillReleaseTime", R.string.PayBillReleaseTime));
            tvFiatRow9Info.setText(getDate(TextUtils.isEmpty(bean.pass_time) ? "0" : bean.pass_time));
            tvFiatRow10Name.setText(LocaleController.getString("PayBillSummary", R.string.PayBillSummary));
            tvFiatRow10Info.setText(TextUtils.isEmpty(bean.deal_message) ? "0" : bean.deal_message);
            switch (media.deal_code) {
                case 1://支付通知
                case 3://发起提现通知(转出发起)
                case 4://提现到账通知(转出到账)
                case 6://转账发起通知(数字货币转账)
                    tvAmount.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount)));
                    rlRow6.setVisibility(View.VISIBLE);
                    llIconView.setVisibility(View.GONE);
                    llContainer.setVisibility(View.VISIBLE);
                    llCurrencyContainer.setVisibility(View.GONE);
                    llFiatContainer.setVisibility(View.GONE);
                    break;
                case 2://充值通知
                case 7://转账到账通知(数字货币转账)
                    tvAmount.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount)));
                    tvRowName1.setText(LocaleController.getString("PayBillSourceAddress", R.string.PayBillSourceAddress));
                    tvRowAddress1.setText(TextUtils.isEmpty(bean.deal_from) ? "" : bean.deal_from);
                    tvRowName4.setText(LocaleController.getString("PayBillTransferType", R.string.PayBillTransferType));
                    tvRowAddress4.setText(LocaleController.getString("PayBillRechargeTransferIn", R.string.PayBillRechargeTransferIn));
                    tvRowName7.setText(LocaleController.getString("PayBillArrivalTime", R.string.PayBillArrivalTime));
                    rlRow6.setVisibility(View.GONE);
                    llIconView.setVisibility(View.GONE);
                    llContainer.setVisibility(View.VISIBLE);
                    llCurrencyContainer.setVisibility(View.GONE);
                    llFiatContainer.setVisibility(View.GONE);
                    break;
                case 5://退款通知
                    tvAmount.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount)));
                    tvRowName1.setText(LocaleController.getString("PayBillSourceAddress", R.string.PayBillSourceAddress));
                    tvRowAddress1.setText(TextUtils.isEmpty(bean.deal_from) ? "" : bean.deal_from);
                    tvRowName4.setText(LocaleController.getString("PayBillReturnType", R.string.PayBillReturnType));
                    tvRowAddress4.setText(LocaleController.getString("PayBillTransactionFailed", R.string.PayBillTransactionFailed));
                    tvRowName7.setText(LocaleController.getString("PayBillReturnTime", R.string.PayBillReturnTime));
                    rlRow6.setVisibility(View.GONE);
                    llIconView.setVisibility(View.GONE);
                    llContainer.setVisibility(View.VISIBLE);
                    llCurrencyContainer.setVisibility(View.GONE);
                    llFiatContainer.setVisibility(View.GONE);
                    break;
                case 8://币币买入
                    tvAmount.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.gain_amount) ? "0" : bean.gain_amount)));
                    tvAmount2.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount)));
                    if (!TextUtils.isEmpty(bean.deal_type)) {
                        switch (bean.deal_type) {
                            case "1":
                                tvAmount2.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_num) ? "0" : bean.deal_num)));
                                tvRow2Info.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_num) ? "0" : bean.deal_num)) + "(" + money + ")");
                                tvRow3Info.setText(LocaleController.getString("PayBillMarketBuy", R.string.PayBillMarketBuy));
                                tvRow9Info.setText((TextUtils.isEmpty(bean.mandate_num) ? "" : bean.mandate_num) + " (" + money + ")");
                                tvRow10Info.setText((TextUtils.isEmpty(bean.deal_num) ? "" : bean.deal_num) + " (" + money + ")");
                                break;
                            case "2":
                                tvRow2Info.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount)) + "(" + money + ")");
                                tvRow3Info.setText(LocaleController.getString("PayBillLimitBuy", R.string.PayBillLimitBuy));
                                break;
                        }
                    }
                    tvRow1Info.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.gain_amount) ? "0" : bean.gain_amount)) + "(" + commodity + ")");
//                    tvRow3Info.setText(TextUtils.isEmpty(bean.deal_type) ? LocaleController.getString("PayBillMarketBuy", R.string.PayBillMarketBuy) : bean.deal_type);
                    tvRow4Info.setText("1 " + commodity + " = " + bean.buy_avg + " " + money);
                    tvRow5Info.setText(setMoneyFormat((TextUtils.isEmpty(bean.deal_fees) ? "0" : bean.deal_fees)) + " (" + commodity + ")");
                    llContainer.setVisibility(View.GONE);
                    llCurrencyContainer.setVisibility(View.VISIBLE);
                    llFiatContainer.setVisibility(View.GONE);
                    break;
                case 9://币币卖出
                    switch (money) {
                        case "BTC":
                            ivIcon.setImageResource(R.mipmap.icon_paybill_big);
                            break;
                        case "ETH":
                            ivIcon.setImageResource(R.mipmap.icon_paybill_eth_big);
                            break;
                        case "USDT":
                            ivIcon.setImageResource(R.mipmap.icon_paybill_usdt_big);
                            break;
                        case "LTC":
                            ivIcon.setImageResource(R.mipmap.icon_paybill_ltc_big);
                            break;

                    }
                    switch (commodity) {
                        case "BTC":
                            ivIcon2.setImageResource(R.mipmap.icon_paybill_big);
                            break;
                        case "ETH":
                            ivIcon2.setImageResource(R.mipmap.icon_paybill_eth_big);
                            break;
                        case "USDT":
                            ivIcon2.setImageResource(R.mipmap.icon_paybill_usdt_big);
                            break;
                        case "LTC":
                            ivIcon2.setImageResource(R.mipmap.icon_paybill_ltc_big);
                            break;
                    }
                    tvAmount.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.gain_amount) ? "0" : bean.gain_amount)));
                    tvAmount2.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_num) ? "0" : bean.deal_num)));
                    tvRow1Info.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.gain_amount) ? "0" : bean.gain_amount)) + "(" + money + ")");
                    tvRow2Info.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_num) ? "0" : bean.deal_num)) + "(" + commodity + ")");
                    if (!TextUtils.isEmpty(bean.deal_type)) {
                        switch (bean.deal_type) {
                            case "1":
                                tvRow3Info.setText(LocaleController.getString("PayBillSellAtMarketPrice", R.string.PayBillSellAtMarketPrice));
                                break;
                            case "2":
                                tvRow3Info.setText(LocaleController.getString("PayBillSellLimit", R.string.PayBillSellLimit));
                                break;
                        }
                    }
                    tvRow4Info.setText("1 " + commodity + " = " + (TextUtils.isEmpty(bean.sell_avg) ? "0" : bean.sell_avg) + " " + money);
                    tvRow5Info.setText(setMoneyFormat((TextUtils.isEmpty(bean.deal_fees) ? "0" : bean.deal_fees)) + " (" + money + ")");
                    llContainer.setVisibility(View.GONE);
                    llCurrencyContainer.setVisibility(View.VISIBLE);
                    llFiatContainer.setVisibility(View.GONE);
                    break;
                case 10://币币退回
                    tvAmount.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.deal_amount) ? "0" : bean.deal_amount)));
                    if (!TextUtils.isEmpty(bean.deal_type)) {
                        switch (bean.deal_type) {
                            case "101":
                                tvRow3Info.setText(LocaleController.getString("PayBillMarketBuy", R.string.PayBillMarketBuy));
                                break;
                            case "102":
                                tvRow3Info.setText(LocaleController.getString("PayBillSellAtMarketPrice", R.string.PayBillSellAtMarketPrice));
                                break;
                            case "103":
                                tvRow3Info.setText(LocaleController.getString("PayBillLimitBuy", R.string.PayBillLimitBuy));
                                break;
                            case "104":
                                tvRow3Info.setText(LocaleController.getString("PayBillSellLimit", R.string.PayBillSellLimit));
                                break;
                        }
                    }
                    tvRow5Name.setText(LocaleController.getString("PayBillReturnType", R.string.PayBillReturnType));
                    tvRow5Info.setText(LocaleController.getString("PayBillDelegateTimeout", R.string.PayBillDelegateTimeout));
                    tvRow8Name.setText(LocaleController.getString("PayBillReturnTime", R.string.PayBillReturnTime));
                    llIconView.setVisibility(View.GONE);
                    rlCurrencyRow1.setVisibility(View.GONE);
                    rlCurrencyRow2.setVisibility(View.GONE);
                    rlCurrencyRow4.setVisibility(View.GONE);
                    rlCurrencyRow5.setVisibility(View.GONE);
                    llContainer.setVisibility(View.GONE);
                    llCurrencyContainer.setVisibility(View.VISIBLE);
                    llFiatContainer.setVisibility(View.GONE);
                    break;
                case 11://法币买入
                    tvAmount.setText("+" + setMoneyFormat((TextUtils.isEmpty(bean.deal_num) ? "0" : bean.deal_num)));
                    if (!TextUtils.isEmpty(bean.deal_type)) {
                        switch (bean.deal_type) {
                            case "1":
                                tvRow3Info.setText(LocaleController.getString("PayBillMarketBuy", R.string.PayBillMarketBuy));
                                break;
                            case "2":
                                tvRow3Info.setText(LocaleController.getString("PayBillLimitBuy", R.string.PayBillLimitBuy));
                                break;
                        }
                    }
                    llIconView.setVisibility(View.GONE);
                    llContainer.setVisibility(View.GONE);
                    llCurrencyContainer.setVisibility(View.GONE);
                    llFiatContainer.setVisibility(View.VISIBLE);
                    break;
                case 12://法币卖出
                    tvAmount.setText("-" + setMoneyFormat((TextUtils.isEmpty(bean.deal_num) ? "0" : bean.deal_num)));
                    tvFiatRow1Name.setText(LocaleController.getString("PayBillAmountReceived", R.string.PayBillAmountReceived));
                    tvFiatRow2Name.setText(LocaleController.getString("PayBillSellPrice", R.string.PayBillSellPrice));
                    tvFiatRow2Info.setText(setMoneyFormat(TextUtils.isEmpty(bean.sell_avg) ? "0" : bean.sell_avg) + " (" + money + ")");
                    if (!TextUtils.isEmpty(bean.deal_type)) {
                        switch (bean.deal_type) {
                            case "1":
                                tvRow3Info.setText(LocaleController.getString("PayBillSellAtMarketPrice", R.string.PayBillSellAtMarketPrice));
                                break;
                            case "2":
                                tvRow3Info.setText(LocaleController.getString("PayBillSellLimit", R.string.PayBillSellLimit));
                                break;
                        }
                    }
                    llIconView.setVisibility(View.GONE);
                    llContainer.setVisibility(View.GONE);
                    llCurrencyContainer.setVisibility(View.GONE);
                    llFiatContainer.setVisibility(View.VISIBLE);
                    break;
            }
        }
    }

    @OnClick({R.id.ivRowCopy1, R.id.ivRowCopy2, R.id.ivRowCopy3, R.id.ivRow6Copy, R.id.ivFiat5Copy})
    public void onViewClicked(View view) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
        String dealTxId = "";
        switch (view.getId()) {
            case R.id.ivRowCopy1:
                dealTxId = bean.deal_with;
                break;
            case R.id.ivRowCopy2:
                dealTxId = bean.deal_txId;
                break;
            case R.id.ivRowCopy3:
                dealTxId = bean.order_id;
                break;
            case R.id.ivRow6Copy:
                dealTxId = bean.order_id;
                break;
            case R.id.ivFiat5Copy:
                dealTxId = bean.order_id;
                break;
        }
        android.content.ClipData clip = android.content.ClipData.newPlainText("label", dealTxId);
        clipboard.setPrimaryClip(clip);
        /*View toastRoot = LayoutInflater.from(mContext).inflate(R.layout.toast_pay_bill_copy_view, null);
        if(null == toast){
            toast = new Toast(mContext);
            toast.setView(toastRoot);
            TextView tvToast = toastRoot.findViewById(R.id.tvCopy);
            tvToast.setText(LocaleController.getString("CopySuccess", R.string.CopySuccess));
        }
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.CENTER, 0, 0);
        toast.show();*/
        ToastUtils.show(LocaleController.getString("CopySuccess", R.string.CopySuccess));
    }

    public String getDate(String data) {
        Integer date = Integer.parseInt(data);
        if (date < 60) {
            return date + LocaleController.getString("PayBillSecond", R.string.PayBillSecond);
        } else if (date > 60 && date < 3600) {
            int m = date / 60;
            int s = date % 60;
            return m + LocaleController.getString("PayBillMinute", R.string.PayBillMinute) + s + LocaleController.getString("PayBillSecond", R.string.PayBillSecond);
        } else {
            int h = date / 3600;
            int m = (date % 3600) / 60;
            int s = (date % 3600) % 60;
            return h + LocaleController.getString("PayBillHour", R.string.PayBillHour) + m + LocaleController.getString("PayBillMinute", R.string.PayBillMinute) + s + LocaleController.getString("PayBillSecond", R.string.PayBillSecond);
        }

    }

    /**
     * 支付富文本-格式化金额
     */
    public String setMoneyFormat(String data) {
//        String number1 = "";
//        String number2 = "";
//        String res = "";
//        if (NumberUtil.isNumber(data)) {
//            if (data.contains(".")) {
//                String[] split = data.split("\\.");
//                number1 = split[0];
//                number2 = split[1];
//
//                res = MoneyUtil.formatToString(new BigDecimal(String.valueOf(number1)).multiply(new BigDecimal("1")).toString(), 0);
//                if (number2.length() > 8) {
//                    number2 = number2.substring(0, 8);
//                }
//                return res + "." + number2;
//            } else {
//                number1 = data;
//                res = MoneyUtil.formatToString(new BigDecimal(String.valueOf(number1)).multiply(new BigDecimal("1")).toString(), 0);
//                return res;
//            }
//        } else {
//            return "";
//        }
        return data;
    }

    private void initActionBar() {
        if (mMessageObject.type == MessageObject.TYPE_PAYBILL) {
            TLRPCRedpacket.CL_messagesPayBillOverMedia media = (TLRPCRedpacket.CL_messagesPayBillOverMedia) mMessageObject.messageOwner.media;
            switch (media.deal_code) {
                case 1://支付通知
                case 3://发起提现通知(转出发起)
                case 4://提现到账通知(转出到账)
                case 6://转账发起通知(数字货币转账)
                case 2://充值通知
                case 7://转账到账通知(数字货币转账)
                case 5://退款通知
                    actionBar.setTitle(LocaleController.getString("PayBillDetails", R.string.PayBillDetails));
                    break;
                case 8://币币买入
                    actionBar.setTitle(LocaleController.getString("PayBillEntrustedBuyDetails", R.string.PayBillEntrustedBuyDetails));
                    break;
                case 9://币币卖出
                    actionBar.setTitle(LocaleController.getString("PayBillEntrustedSellingDetails", R.string.PayBillEntrustedSellingDetails));
                    break;
                case 10://币币退回
                    actionBar.setTitle(LocaleController.getString("PayBillEntrustedReturnDetails", R.string.PayBillEntrustedReturnDetails));
                    break;
                case 11://法币买入
                    actionBar.setTitle(LocaleController.getString("PayBillFiatPurchaseDetails", R.string.PayBillFiatPurchaseDetails));
                    break;
                case 12://法币卖出
                    actionBar.setTitle(LocaleController.getString("PayBillFiatCurrencySaleDetails", R.string.PayBillFiatCurrencySaleDetails));
                    break;
            }
        }
        actionBar.setCastShadows(false);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }
}
