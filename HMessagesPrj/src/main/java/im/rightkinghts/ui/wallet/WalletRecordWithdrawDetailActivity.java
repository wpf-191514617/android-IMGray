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

public class WalletRecordWithdrawDetailActivity extends BaseFragment {


    private ImageView ivTradeIcon;
    private TextView tvTradeTitle;
    private TextView tvAmount;

    private ImageView ivStart;
    private ImageView ivEnd;
    private TextView tvStartTime;
    private TextView tvEnd;
    private TextView tvEndTime;


    private TextView tvTradeStatus;
    private TextView tvTradeAmount;
    private TextView tvTradeServiceCharge;
    private TextView tvTradeStartTime;
    private TextView tvTradeEndTitle;
    private TextView tvTradeEndTime;
    private TextView tvTradeChannel;
    private TextView tvTradeId;
    private LinearLayout reasonLayout;
    private TextView tvRechargeReason;


    private LinearLayout content;
    private LinearLayout emptyLayout;
    private SpinKitView loadView;
    private ImageView ivEmpty;
    private TextView tvEmpty;
    private TextView tvDesc;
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
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_record_withdraw_detail_layout, null);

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
        actionBar.setTitle(LocaleController.getString(R.string.Withdraw));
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
        ivTradeIcon = fragmentView.findViewById(R.id.ivTradeIcon);
        tvTradeTitle = fragmentView.findViewById(R.id.tvTradeTitle);
        tvAmount = fragmentView.findViewById(R.id.tvAmount);

        ivStart = fragmentView.findViewById(R.id.ivStart);
        ivEnd = fragmentView.findViewById(R.id.ivEnd);
        tvStartTime = fragmentView.findViewById(R.id.tvStartTime);
        tvEnd = fragmentView.findViewById(R.id.tvEnd);
        tvEndTime = fragmentView.findViewById(R.id.tvEndTime);

        tvTradeStatus = fragmentView.findViewById(R.id.tvTradeStatus);
        tvTradeAmount = fragmentView.findViewById(R.id.tvTradeAmount);
        tvTradeServiceCharge = fragmentView.findViewById(R.id.tvTradeServiceCharge);
        tvTradeStartTime = fragmentView.findViewById(R.id.tvTradeStartTime);
        tvTradeEndTitle = fragmentView.findViewById(R.id.tvTradeEndTitle);
        tvTradeEndTime = fragmentView.findViewById(R.id.tvTradeEndTime);
        tvTradeChannel = fragmentView.findViewById(R.id.tvTradeChannel);
        tvTradeId = fragmentView.findViewById(R.id.tvTradeId);
        reasonLayout = fragmentView.findViewById(R.id.reasonLayout);
        tvRechargeReason = fragmentView.findViewById(R.id.tvRechargeReason);


        content = fragmentView.findViewById(R.id.content);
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

    private void setHeaderInfo() {
        if (detailBean == null) {
            return;
        }

        int orderType = detailBean.getOrderType();
        ivTradeIcon.setImageResource(getTradeIcon(orderType, detailBean.getStatus()));

        ctrlTradeTitle();


        String withdrawAmount = "";
        if (TextUtils.isEmpty(detailBean.getServiceCharge())) {
            withdrawAmount = new BigDecimal(detailBean.getAmount())
                    .divide(new BigDecimal("100"))
                    .toString();
        } else {
            withdrawAmount = new BigDecimal(detailBean.getAmount() )
                    .add(new BigDecimal(detailBean.getServiceCharge()))
                    .divide(new BigDecimal("100"))
                    .toString();
        }

        SpanUtils.with(tvAmount)
                .append(detailBean.getDp())
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(withdrawAmount, 2))
                .create();

        ctrlSteps();

        ctrlDetails();
    }


    private void ctrlTradeTitle() {
        int status = detailBean.getStatus();
        String title = "";
        // if (status == 2) {
        //     title = LocaleController.getString(R.string.WithdrawalFailure);
        // } else {
        //     StringBuilder builder = new StringBuilder();
        //     if (!TextUtils.isEmpty(detailBean.getInstitutionName())) {
        //         builder.append(detailBean.getInstitutionName());
        //     }
        //
        //     String card = detailBean.getShortCardNumber();
        //     if (!TextUtils.isEmpty(card)) {
        //         builder.append("(");
        //         builder.append(card);
        //         builder.append(")");
        //     }
        //     if (TextUtils.isEmpty(builder)) {
        //         title = LocaleController.getString(R.string.WithdrawalSuccess);
        //     } else {
        //         title = String.format(LocaleController.getString(R.string.WithdrawalToFormat), builder.toString());
        //     }
        // }



        StringBuilder builder = new StringBuilder();
        if (!TextUtils.isEmpty(detailBean.getSubInstitutionName())) {
            builder.append(detailBean.getSubInstitutionName());
        }

        /*String card = detailBean.getShortCardNumber();
        if (!TextUtils.isEmpty(card)) {
            builder.append("(");
            builder.append(card);
            builder.append(")");
        }*/
        if (TextUtils.isEmpty(builder)) {
            if (status == 2) {
                title = LocaleController.getString(R.string.WithdrawalFailure);
            } else if (status == 1) {
                title = LocaleController.getString(R.string.WithdrawalSuccess);
            } else if (status == 0) {
                title = LocaleController.getString(R.string.Processing);
            }
        } else {
            title = String.format(LocaleController.getString(R.string.WithdrawalToFormat), builder.toString());
        }


        tvTradeTitle.setText(title);
    }


    private void ctrlSteps() {
        String createTime = detailBean.getCreateTime();
        if (!TextUtils.isEmpty(createTime)) {
            createTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", createTime, "HH:mm:ss " +
                    "dd/MM/yy");
        }

        tvStartTime.setText(createTime);


        String updateTime = detailBean.getUpdateTime();
        if (!TextUtils.isEmpty(updateTime)) {
            updateTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", updateTime, "HH:mm:ss " +
                    "dd/MM/yy");
        }
        tvEndTime.setText(updateTime);
        int status = detailBean.getStatus();
        if (status == 2) {
            ivStart.setImageResource(R.drawable.shape_withdraw_gray_circle);
            tvEnd.setText(LocaleController.getString(R.string.WithdrawalFailure));
            tvEnd.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
            ivEnd.setImageResource(R.mipmap.ic_withdraw_step_failed);
        } else if (status == 0) {
            ivStart.setImageResource(R.drawable.shape_withdraw_blue_circle);
            tvEnd.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
            tvEnd.setText(LocaleController.getString(R.string.WithdrawalToAccount));
            ivEnd.setImageResource(R.mipmap.ic_withdraw_step_processing);
        } else {
            ivStart.setImageResource(R.drawable.shape_withdraw_gray_circle);
            tvEnd.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
            tvEnd.setText(LocaleController.getString(R.string.WithdrawalToAccount));
            ivEnd.setImageResource(R.mipmap.ic_withdraw_step_success);
        }
    }


    private void ctrlDetails() {
        int status = detailBean.getStatus();
        if (status == 2) {
            tvTradeStatus.setText(LocaleController.getString(R.string.Failed));
            tvTradeEndTitle.setText(LocaleController.getString(R.string.FailureTime));
            tvRechargeReason.setText(LocaleController.getString(R.string.WithdrawalFailure));
            reasonLayout.setVisibility(View.GONE);
        } else if (status == 0){
            tvTradeStatus.setText(LocaleController.getString(R.string.Processing));
        }else {
            tvTradeStatus.setText(LocaleController.getString(R.string.Success));
            tvTradeEndTitle.setText(LocaleController.getString(R.string.PayBillArrivalTime));
            reasonLayout.setVisibility(View.GONE);
        }

        SpanUtils.with(tvTradeAmount)
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(new BigDecimal(detailBean.getAmount()).divide(new BigDecimal("100")).toString(), 2))
                .create();

        SpanUtils.with(tvTradeServiceCharge)
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(new BigDecimal(detailBean.getServiceCharge()).divide(new BigDecimal("100")).toString(), 2))
                .create();


        String createTime = detailBean.getCreateTime();
        if (!TextUtils.isEmpty(createTime)) {
            createTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", createTime, "HH:mm:ss " +
                    "dd/MM/yy");
        }

        tvTradeStartTime.setText(createTime);


        String updateTime = detailBean.getUpdateTime();
        if (!TextUtils.isEmpty(updateTime)) {
            updateTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", updateTime, "HH:mm:ss " +
                    "dd/MM/yy");
        }
        tvTradeEndTime.setText(updateTime);

        String chan = "";
        StringBuilder builder = new StringBuilder();
        if (!TextUtils.isEmpty(detailBean.getInstitutionName())) {
            builder.append(detailBean.getInstitutionName());
        }
        String card = detailBean.getShortCardNumber();
        if (!TextUtils.isEmpty(card)) {
            builder.append("(");
            builder.append(card);
            builder.append(")");
        }


        if (TextUtils.isEmpty(builder)) {
            chan = LocaleController.getString(R.string.UnKnown);
        } else {
            chan = builder.toString();
        }
        tvTradeChannel.setText(chan);
        tvTradeId.setText(detailBean.getOrderId());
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
                if (status == 0) {
                    return R.mipmap.transfer_waiting_icon;
                }else if (status == 1){
                    return R.mipmap.transfer_success_icon;
                }else {
                    return R.mipmap.ic_withdraw_failed;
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
            default:
                return R.mipmap.transfer_success_icon;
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
                return;
            }
            if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                TLApiModel<BillRecordDetailBean> parse = TLJsonResolve.parse3(result.data, BillRecordDetailBean.class);
                if (parse.isSuccess()) {
                    detailBean = parse.model;
                    AndroidUtilities.runOnUIThread(() -> {
                        showContent();
                        setHeaderInfo();
                    });
                } else {
                    AndroidUtilities.runOnUIThread(() -> showError());
                }
            }
        }), classGuid);


    }


}
