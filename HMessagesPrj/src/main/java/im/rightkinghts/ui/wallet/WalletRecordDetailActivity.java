package im.rightkinghts.ui.wallet;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.ColorUtils;
import com.blankj.utilcode.util.SpanUtils;

import java.math.BigDecimal;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.AppTextView;
import im.rightkinghts.ui.load.SpinKitView;
import im.rightkinghts.ui.utils.number.MoneyUtil;
import im.rightkinghts.ui.wallet.model.BillRecordDetailBean;
import im.rightkinghts.ui.wallet.model.BillRecordResBillListBean;
import im.rightkinghts.ui.wallet.model.Constants;
import im.rightkinghts.ui.wallet.utils.AnimationUtils;

public class WalletRecordDetailActivity extends BaseFragment {


    private ImageView ivTradeIcon;
    private TextView tvTitle;
    private TextView tvAmount;

    private LinearLayout fullLayout;
    private TextView tvFullRedPacket;


    private LinearLayout tradeDescLayout;
    private TextView tvTradeDesc;


    private TextView tvTradeStatus;
    private TextView tvTradeTime;
    private TextView tvTradeId;


    private LinearLayout content;
    private LinearLayout emptyLayout;
    private SpinKitView loadView;
    private ImageView ivEmpty;
    private TextView tvEmpty;
    private TextView tvDesc;
    private AppTextView tvOrderId;
    private AppTextView tvTradeTimeDesc;
    private AppTextView btnEmpty;


    BillRecordResBillListBean bean;
    BillRecordDetailBean detailBean;

    public void setBean(BillRecordResBillListBean bean) {
        this.bean = bean;
    }

    @Override
    public boolean onFragmentCreate() {
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_record_detail_layout, null);

        initActionBar();

        initViews();

        showLoading();

        fragmentView.postDelayed(new Runnable() {
            @Override
            public void run() {
                loadRecordDetail();
            }
        }, 1000);

        return fragmentView;
    }

    private void initActionBar() {
        if (bean != null) {
            actionBar.setTitle(getTitle(bean.getOrderType()));
        } else {
            actionBar.setTitle(LocaleController.getString(R.string.PayBillDetails));
        }
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

    }

    private void initViews() {
        content = fragmentView.findViewById(R.id.content);
        ivTradeIcon = fragmentView.findViewById(R.id.ivTradeIcon);
        tvTitle = fragmentView.findViewById(R.id.tvTitle);
        tvAmount = fragmentView.findViewById(R.id.tvAmount);

        tradeDescLayout = fragmentView.findViewById(R.id.tradeDescLayout);
        tvTradeDesc = fragmentView.findViewById(R.id.tvTradeDesc);
        fullLayout = fragmentView.findViewById(R.id.fullLayout);
        tvFullRedPacket = fragmentView.findViewById(R.id.tvFullRedPacket);
        tvTradeStatus = fragmentView.findViewById(R.id.tvTradeStatus);
        tvTradeTime = fragmentView.findViewById(R.id.tvTradeTime);
        tvTradeId = fragmentView.findViewById(R.id.tvTradeId);

        tvTradeTimeDesc = fragmentView.findViewById(R.id.tvTradeTimeDesc);


        emptyLayout = fragmentView.findViewById(R.id.emptyLayout);
        loadView = fragmentView.findViewById(R.id.loadView);
        ivEmpty = fragmentView.findViewById(R.id.ivEmpty);
        tvEmpty = fragmentView.findViewById(R.id.tvEmpty);
        tvDesc = fragmentView.findViewById(R.id.tvDesc);
        btnEmpty = fragmentView.findViewById(R.id.btnEmpty);

    }

    private void showLoading() {
        content.setVisibility(View.GONE);

        emptyLayout.setVisibility(View.VISIBLE);
        ivEmpty.setVisibility(View.GONE);
        tvDesc.setVisibility(View.GONE);
        btnEmpty.setVisibility(View.GONE);
        loadView.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.VISIBLE);

        tvEmpty.setText(LocaleController.getString(R.string.NowLoading));
        tvEmpty.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));

    }

    private void showContent() {
        content.setVisibility(View.VISIBLE);
        emptyLayout.setVisibility(View.GONE);
        AnimationUtils.executeAlphaScaleDisplayAnimation(content);
    }

    private void showError() {
        content.setVisibility(View.GONE);

        emptyLayout.setVisibility(View.VISIBLE);
        AnimationUtils.executeAlphaScaleDisplayAnimation(emptyLayout);
        ivEmpty.setVisibility(View.VISIBLE);
        tvDesc.setVisibility(View.VISIBLE);
        btnEmpty.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.VISIBLE);

        tvEmpty.setText(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
        tvEmpty.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
        tvDesc.setText(LocaleController.getString(R.string.ClickTheButtonToTryAgain));

        btnEmpty.setText(LocaleController.getString(R.string.Refresh));
        btnEmpty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showLoading();
                loadRecordDetail();
            }
        });
    }


    private void initDatas() {
        if (detailBean == null) {
            return;
        }

        setHeaderInfo();


    }

    private void setHeaderInfo() {
        int orderType = detailBean.getOrderType();
        ivTradeIcon.setImageResource(getTradeIcon(orderType, detailBean.getStatus()));

        ctrlTradeDesc();

        SpanUtils.with(tvAmount)
                .append(detailBean.getDp())
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(new BigDecimal(detailBean.getAmount()).divide(new BigDecimal("100")).toString(), 2))
                .create();

        ctrlViews();
    }


    private void ctrlTradeDesc() {
        int orderType = detailBean.getOrderType();
        String target = "";

        if (!TextUtils.isEmpty(bean.getGroupsNumber())) {
            TLRPC.Chat chat = getMessagesController().getChat(Integer.parseInt(bean.getGroupsNumber()));
            if (chat != null) {
                target = chat.title;
            }
            if (TextUtils.isEmpty(target) && !TextUtils.isEmpty(detailBean.getGroupsName())) {
                target = detailBean.getGroupsName();
            }
        }

        if (TextUtils.isEmpty(target) && !TextUtils.isEmpty(detailBean.getEffectUserId())) {
            TLRPC.User user = getMessagesController().getUser(Integer.parseInt(detailBean.getEffectUserId()));
            if (user != null) {
                target = user.first_name;
            }

            if (TextUtils.isEmpty(target) && !TextUtils.isEmpty(detailBean.getEffectUserName())) {
                target = detailBean.getEffectUserName();
            }
        }



        tvTitle.setText(getTitleDesc(orderType, target));
    }


    private void ctrlViews() {

        int orderType = detailBean.getOrderType();

        initFullLayout();

        initStatus();

        tvTradeId.setText(detailBean.getOrderId());

        tvTradeTimeDesc.setText(getTradeTimeStr(orderType));

        tvTradeTime.setText(getTradeTime());

        initTradeDesc();

    }

    private void initFullLayout() {
        if (detailBean.isGroupRedPacketRefund()) {
            if (detailBean.isPartialRefund()) {
                fullLayout.setVisibility(View.VISIBLE);
                SpanUtils.with(tvFullRedPacket)
                        .append("￥").setTypeface(Typeface.MONOSPACE)
                        .append(MoneyUtil.formatToString(new BigDecimal(detailBean.getOriginalAmount()).divide(new BigDecimal("100")).toString(), 2))
                        .create();
            } else {
                fullLayout.setVisibility(View.GONE);
            }
        } else {
            fullLayout.setVisibility(View.GONE);
        }
    }


    private void initTradeDesc() {
        int orderType = detailBean.getOrderType();
        if (orderType == 7) {
            tradeDescLayout.setVisibility(View.VISIBLE);
            if (detailBean.getRefundTypeInt() == 0) {
                tvTradeDesc.setText(LocaleController.getString(R.string.ManualRefund));
            } else {
                tvTradeDesc.setText(LocaleController.getString(R.string.OverTimeRefund));
            }
        } else {
            tradeDescLayout.setVisibility(View.GONE);
        }
    }


    private String getTradeTime() {
        if (detailBean == null) {
            return "";
        }
        int orderType = detailBean.getOrderType();
        switch (orderType) {
            case 5:
            case 8:
            case 12:
            case 7: {
                String updateTime = detailBean.getUpdateTime();
                if (!TextUtils.isEmpty(updateTime)) {
                    updateTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", updateTime, "HH:mm:ss " +
                            "dd/MM/yy");
                }
                return updateTime;
            }
            default: {
                String createTime = detailBean.getCreateTime();
                if (!TextUtils.isEmpty(createTime)) {
                    createTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", createTime, "HH:mm:ss " +
                            "dd/MM/yy");
                }
                return createTime;
            }

        }


    }


    private String getTradeTimeStr(int type) {
        switch (type) {
            case 0:
            case 5:
                return LocaleController.getString(R.string.PayBillArrivalTime);
            case 6:
                return LocaleController.getString(R.string.TransferTime);
            case 7:
                return LocaleController.getString(R.string.RefundTime);
            case 8:
                return LocaleController.getString(R.string.PayBillArrivalTime);
            case 9:
            case 10:
            case 11:
                return LocaleController.getString(R.string.PaidTime);
            case 12:
                return LocaleController.getString(R.string.PayBillArrivalTime);
            case 13:
            case 21:
                return LocaleController.getString(R.string.PayBillArrivalTime);
            case 25:
                return LocaleController.getString(R.string.DebitTime);
            case 26:
            case 27:
                return LocaleController.getString(R.string.PayBillArrivalTime);
            default:
                return LocaleController.getString(R.string.UnKnown);
        }
    }


    private void initStatus() {
        if (detailBean == null) {
            tvTradeStatus.setText(LocaleController.getString(R.string.UnKnown));
            return;
        }
        SpanUtils span = SpanUtils.with(tvTradeStatus);

        int type = detailBean.getOrderType();

        if (type == 5 || type == 8 || type == 13 || type == 21) {
            span.append(LocaleController.getString(R.string.ArrivaledAccount));
        } else if (type == 0 || type == 6 || type == 9 || type == 10 || type == 11 || type == 25 || type == 26 || type == 27) {
            span.append(LocaleController.getString(R.string.Success));
        } else if (type == 7) {
            tvTradeStatus.setTextColor(ColorUtils.getColor(R.color.text_red_color));
            span.append(LocaleController.getString(R.string.Refunded));
            String amount = detailBean.getAmount();
            if (TextUtils.isEmpty(amount)) {
                amount = "0";
            }
            span.append(" ").append("￥").setTypeface(Typeface.MONOSPACE);
            span.append(MoneyUtil.formatToString(new BigDecimal(amount).divide(new BigDecimal("100")).toString(), 2));
        } else if (type == 12) {
            tvTradeStatus.setTextColor(ColorUtils.getColor(R.color.text_red_color));
            if (detailBean.isPersonalRedPacketRefund()) {
                span.append(LocaleController.getString(R.string.Refunded));
            }else {
                if (detailBean.isPartialRefund()) {
                    span.append(LocaleController.getString(R.string.PartiallyRefunded));
                }else {
                    span.append(LocaleController.getString(R.string.FullyRefunded));
                }
            }
            String amount = detailBean.getAmount();
            if (TextUtils.isEmpty(amount)) {
                amount = "0";
            }
            span.append(" ").append("￥").setTypeface(Typeface.MONOSPACE);
            span.append(MoneyUtil.formatToString(new BigDecimal(amount).divide(new BigDecimal("100")).toString(), 2));

        } else {
            span.append(LocaleController.getString(R.string.UnKnown));
        }
        span.create();
    }


    private int getTradeIcon(int type, int status) {
        switch (type) {
            case 0:
                if (status == 0 || status == 1) {
                    return R.mipmap.ic_top_up_success;
                } else {
                    return R.mipmap.ic_top_up_failed;
                }
            case 1:
                if (status == 0 || status == 1) {
                    return R.mipmap.transfer_success_icon;
                } else {
                    return R.mipmap.ic_transfer_failed;
                }
            case 5:
            case 6:
            case 7:
                return R.mipmap.ic_bill_detail_trasfer;
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
                return R.mipmap.ic_bill_detail_packet;
            case 13:
            case 21:
            case 25:
                return R.mipmap.ic_back_top_up;
            case 26:
            case 27:
                return R.mipmap.ic_order_live;
            default:
                return R.mipmap.transfer_success_icon;
        }
    }

    private String getTitle(int type) {
        switch (type) {
            case 0:
                return LocaleController.getString(R.string.TopUp);
            case 5:
            case 6:
            case 7:
                return LocaleController.getString(R.string.Transfer);
            case 8:
            case 9:
            case 10:
            case 11:
                return LocaleController.getString(R.string.RedPacket);
            case 12:
                return LocaleController.getString(R.string.RefundRedPacketsWithOut_);
            case 13:
            case 21:
                return LocaleController.getString(R.string.BackstageAccount);
            case 25:
                return LocaleController.getString(R.string.BackOfficeAccount);
            case 26:
            case 27:
                return LocaleController.getString(R.string.LiveReward);
            default:
                return LocaleController.getString(R.string.PayBillDetails);
        }
    }


    private String getTitleDesc(int type, String target) {
        switch (type) {
            case 0:
                return LocaleController.getString(R.string.TopUpToWallet);
            case 5:
                return String.format(LocaleController.getString(R.string.TransferFromSomebody), target);
            case 6:
            case 7:
                return String.format(LocaleController.getString(R.string.TransferToSombody), target);
            case 8:
                return String.format(LocaleController.getString(R.string.RedPacketFromSomebody), target);
            case 9:
            case 10:
            case 11:
                return String.format(LocaleController.getString(R.string.RedPacketToSomebody), target);
            case 12:
                return String.format(LocaleController.getString(R.string.RedPacketRefundFromSomebody), target);
                // return String.format(LocaleController.getString(R.string.RedPacketToSomebodyReturned), target);
            case 13:
            case 21:
                return LocaleController.getString(R.string.BackstageAccount);
            case 25:
                return LocaleController.getString(R.string.BackOfficeAccount);

            case 26:
                return String.format(LocaleController.getString(R.string.LiveRewardToFormat), target);
            case 27:
                return String.format(LocaleController.getString(R.string.LiveRewardFromFormat), target);
            default:
                return LocaleController.getString(R.string.UnKnown);
        }
    }

    private String getTradeDesc(int type, String target) {
        switch (type) {
            case 5:
                return String.format(LocaleController.getString(R.string.SombodyTransferToYou), target);
            case 6:
            case 7:
                return String.format(LocaleController.getString(R.string.YouTransferToSomebody), target);
            case 8:
                return String.format(LocaleController.getString(R.string.RedPacketFromSomebody), target);
            case 9:
            case 10:
            case 11:
                return String.format(LocaleController.getString(R.string.RedPacketToSomebody), target);
            case 12:
                return String.format(LocaleController.getString(R.string.RedPacketToSomebodyReturned), target);
            case 13:
            case 21:
                return LocaleController.getString(R.string.BackgroundTopUp);
            default:
                return LocaleController.getString(R.string.UnKnown);
        }
    }


    private void loadRecordDetail() {
        if (bean == null) {
            return;
        }
        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_ORDER_DETAIL);
        builder.addParam("userId", getUserConfig().clientUserId);
        builder.addParam("orderId", bean.getOrderId());
        builder.addParam("orderType", bean.getOrderType());
        // builder.addParam("status", bean.getStatus());
        TLRPCWallet.TL_paymentTrans req = builder.build();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                AndroidUtilities.runOnUIThread(() -> showError());
                // ExceptionUtils.handlePayChannelException(error.text);
                return;
            }
            if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                TLApiModel<BillRecordDetailBean> parse = TLJsonResolve.parse3(result.data, BillRecordDetailBean.class);
                if (parse.isSuccess()) {
                    detailBean = parse.model;
                    AndroidUtilities.runOnUIThread(() -> {
                        showContent();
                        initDatas();
                    });
                } else {
                    AndroidUtilities.runOnUIThread(() -> showError());
                }
            }
        }), classGuid);
    }


}
