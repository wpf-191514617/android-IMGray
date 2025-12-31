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

public class WalletRecordWithdrawReturnDetailActivity extends BaseFragment {


    private ImageView ivTradeIcon;
    private TextView tvTradeTitle;
    private TextView tvAmount;



    private TextView tvTradeStatus;
    private TextView tvTradeServiceCharge;
    private TextView tvTradeStartTime;
    private TextView tvTradeId;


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
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_record_withdraw_return_detail_layout, null);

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
        actionBar.setTitle(LocaleController.getString(R.string.RefundStr));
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


        tvTradeStatus = fragmentView.findViewById(R.id.tvTradeStatus);
        tvTradeServiceCharge = fragmentView.findViewById(R.id.tvTradeServiceCharge);
        tvTradeStartTime = fragmentView.findViewById(R.id.tvTradeStartTime);
        tvTradeId = fragmentView.findViewById(R.id.tvTradeId);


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
        ivTradeIcon.setImageResource(getTradeIcon(orderType));

        tvTradeTitle.setText(LocaleController.getString(R.string.WithdrawalFailedRefund));





        ctrlDetails();
    }



    private void ctrlDetails() {

        String returnStr = new BigDecimal(detailBean.getAmount()).add(new BigDecimal(detailBean.getServiceCharge())).divide(new BigDecimal("100")).toString();

        SpanUtils.with(tvAmount)
                .append(detailBean.getDp())
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(returnStr, 2))
                .create();


        SpanUtils.with(tvTradeStatus)
                .append(LocaleController.getString(R.string.Refunded))
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(returnStr, 2))
                .create();



        SpanUtils.with(tvTradeServiceCharge)
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(new BigDecimal(detailBean.getServiceCharge()).divide(new BigDecimal("100")).toString(), 2))
                .create();

        String updateTime = detailBean.getUpdateTime();
        if (!TextUtils.isEmpty(updateTime)) {
            updateTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", updateTime, "HH:mm:ss " +
                    "dd/MM/yy");
        }
        tvTradeStartTime.setText(updateTime);
        tvTradeId.setText(detailBean.getOrderId());
    }

    private int getTradeIcon(int type) {
        switch (type) {
            case 3:
                return R.mipmap.ic_transfer_refund;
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
