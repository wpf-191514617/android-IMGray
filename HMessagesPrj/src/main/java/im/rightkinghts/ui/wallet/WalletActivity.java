package im.rightkinghts.ui.wallet;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.ColorUtils;
import com.blankj.utilcode.util.SpanUtils;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AppTextView;
import im.rightkinghts.ui.components.TextCell;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletConfigBean;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.MryFrameLayout;
import im.rightkinghts.ui.load.SpinKitView;
import im.rightkinghts.ui.utils.number.MoneyUtil;
import im.rightkinghts.ui.wallet.utils.AnimationUtils;
import im.rightkinghts.ui.wallet.utils.ExceptionUtils;

public class WalletActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {


    private SmartRefreshLayout refreshLayout;
    private SpinKitView loadView;
    private LinearLayout tipLayout;
    private LinearLayout walletLayout;
    private ImageView ivTip;

    private AppTextView tvTotalTip;
    private AppTextView tvTips;
    private AppTextView tvDesc;
    private AppTextView btnSet;

    private ImageView ivHide;
    private TextView tvTotal;
    private TextView ivUnit;
    private AppTextView tvWithdraw;
    private AppTextView tvCharge;

    private TextCell bankCell;
    private TextCell recordCell;
    private MryFrameLayout withdrawLayout;
    private MryFrameLayout chargeLayout;
    private ActionBarMenuItem menuItem;


    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.walletInfoNeedReload);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.paymentPasswordDidSet);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.walletInfoNeedReload);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.paymentPasswordDidSet);
        ConnectionsManager.getInstance(currentAccount).cancelRequestsForGuid(classGuid);
    }


    @Override
    public View createView(Context context) {

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_layout, null);

        initActionBar();

        initViews();

        return fragmentView;
    }


    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.MyWallet));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        ActionBarMenu menu = actionBar.createMenu();
        menuItem = menu.addItem(1, R.mipmap.ic_more);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 1) {
                    WalletManagementActivity fragment = new WalletManagementActivity();
                    presentFragment(fragment);
                }
            }
        });
        menuItem.setVisibility(View.GONE);
        fragmentView.postDelayed(new Runnable() {
            @Override
            public void run() {
                loadWalletInfo();
            }
        }, 1000);

    }

    private boolean hide = true;

    private void initViews() {
        refreshLayout = fragmentView.findViewById(R.id.refreshLayout);
        loadView = fragmentView.findViewById(R.id.loadView);

        tipLayout = fragmentView.findViewById(R.id.tipLayout);
        tvTotalTip = fragmentView.findViewById(R.id.tvTotalTip);
        ivTip = fragmentView.findViewById(R.id.ivTip);
        tvTips = fragmentView.findViewById(R.id.tvTips);
        tvDesc = fragmentView.findViewById(R.id.tvDesc);
        btnSet = fragmentView.findViewById(R.id.btnSet);

        walletLayout = fragmentView.findViewById(R.id.walletLayout);
        ivHide = fragmentView.findViewById(R.id.ivHide);
        tvTotal = fragmentView.findViewById(R.id.tvTotal);
        ivUnit = fragmentView.findViewById(R.id.ivUnit);
        tvWithdraw = fragmentView.findViewById(R.id.tvWithdraw);
        tvCharge = fragmentView.findViewById(R.id.tvCharge);
        bankCell = fragmentView.findViewById(R.id.bankCell);
        recordCell = fragmentView.findViewById(R.id.recordCell);
        withdrawLayout = fragmentView.findViewById(R.id.withdrawLayout);
        chargeLayout = fragmentView.findViewById(R.id.chargeLayout);

        tipLayout.setVisibility(View.GONE);
        walletLayout.setVisibility(View.GONE);

        refreshLayout.setEnableLoadMore(false);
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                loadWalletInfo(true);
            }
        });

        SpanUtils.with(tvTotalTip)
                .append(LocaleController.getString(R.string.TotalAssets))
                .append("(")
                .append(LocaleController.getString(R.string.UnitCNY))
                .append(")")
                .create();

        bankCell.setData(R.mipmap.ic_bank_card, LocaleController.getString(R.string.BankCard), R.mipmap.icon_arrow_right, true);
        recordCell.setData(R.mipmap.ic_balance_change, LocaleController.getString(R.string.TransactionDetails2), R.mipmap.icon_arrow_right, true);

        bankCell.clearColorFilter();
        recordCell.clearColorFilter();

        bankCell.setTitleSize(16);
        recordCell.setTitleSize(16);
        bankCell.setTypeface(Typeface.DEFAULT_BOLD);
        recordCell.setTypeface(Typeface.DEFAULT_BOLD);

        bankCell.setBackground(Theme.getSelectorDrawable(false));
        recordCell.setBackground(Theme.getSelectorDrawable(false));
        tvWithdraw.setBackground(Theme.getSelectorDrawable(false));
        tvCharge.setBackground(Theme.getSelectorDrawable(false));

        showLoading();

        hideCash(true);

        tvWithdraw.setOnClickListener(view -> {
            if(BuildVars.ENABLE_CHARGE_WITHDRAW_TIP){
                WalletDialog dialog = new WalletDialog(getParentActivity());
                dialog.setMessage(LocaleController.getString(R.string.ContactKnotter), 16, true, false, false);
                dialog.setPositiveButton(LocaleController.getString(R.string.sure), null);
                showDialog(dialog);
            }else {
                WalletWithdrawActivity fragment = new WalletWithdrawActivity();
                presentFragment(fragment);
            }
        });

        // tvCharge.setOnClickListener(view -> presentFragment(new WalletChargeActivity()));


        tvCharge.setOnClickListener(view -> {
            if (BuildVars.ENABLE_CHARGE_WITHDRAW_TIP){
                WalletDialog dialog = new WalletDialog(getParentActivity());
                dialog.setMessage(LocaleController.getString(R.string.ContactKnotterPush), 16, true, false, false);
                dialog.setPositiveButton(LocaleController.getString(R.string.sure), null);
                showDialog(dialog);
            }else {
                presentFragment(new WalletTopUpActivity());
            }
        });

        bankCell.setOnClickListener(view -> presentFragment(new WalletBankCardsActivity()));

        recordCell.setOnClickListener(view -> presentFragment(new WalletRecordsActivity()));

        ivHide.setOnClickListener(view -> {
            hide = !hide;
            hideCash(hide);
        });

        if (BuildVars.HIDE_CHARGE_BUTTON){
            chargeLayout.setVisibility(View.GONE);
        }

        if (BuildVars.HIDE_WITHDRAW_BUTTON){
            withdrawLayout.setVisibility(View.GONE);
        }
    }


    private void hideCash(boolean hide) {
        if (hide) {
            tvTotal.setText("******");
            ivUnit.setVisibility(View.GONE);
            ivHide.setImageResource(R.mipmap.ic_wallet_total_no_view);
        } else {
            tvTotal.setText(MoneyUtil.formatToString(getWalletController().getAccountInfo().getCashAmount() / 100, 2));
            ivUnit.setVisibility(View.VISIBLE);
            ivHide.setImageResource(R.mipmap.ic_wallet_total_view);
        }
    }


    private void showLoading() {
        tipLayout.setVisibility(View.VISIBLE);
        walletLayout.setVisibility(View.GONE);

        ivTip.setVisibility(View.GONE);
        loadView.setVisibility(View.VISIBLE);

        tvTips.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
        tvTips.setText(LocaleController.getString(R.string.NowLoading));
        tvDesc.setVisibility(View.GONE);
        btnSet.setVisibility(View.GONE);
    }


    private void showCreateTip() {
        menuItem.setVisibility(View.GONE);
        walletLayout.setVisibility(View.GONE);
        tipLayout.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.GONE);
        AnimationUtils.executeAlphaScaleDisplayAnimation(tipLayout);
        ivTip.setVisibility(View.VISIBLE);
        tvDesc.setVisibility(View.VISIBLE);
        btnSet.setVisibility(View.VISIBLE);

        tvTips.setTextColor(ColorUtils.getColor(R.color.text_primary_color));

        tvTips.setText("钱包未创建");
        tvDesc.setText("点击下方按钮创建钱包");
        btnSet.setText("创建钱包");

        btnSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createWallet();
            }
        });
    }

    private void showLockTip() {
        menuItem.setVisibility(View.GONE);
        walletLayout.setVisibility(View.GONE);
        tipLayout.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.GONE);
        AnimationUtils.executeAlphaScaleDisplayAnimation(tipLayout);

        ivTip.setVisibility(View.VISIBLE);
        tvDesc.setVisibility(View.VISIBLE);
        btnSet.setVisibility(View.GONE);

        tvTips.setTextColor(ColorUtils.getColor(R.color.text_primary_color));

        tvTips.setText(LocaleController.getString(R.string.AccountHadBeenForzen));
        tvDesc.setText(LocaleController.getString(R.string.FreezeTips));

    }


    private void loadWalletInfo(){
        loadWalletInfo(false);
    }


    private void loadWalletInfo(boolean refresh) {
        TLRPCWallet.TL_getPaymentAccountInfo req = new TLRPCWallet.TL_getPaymentAccountInfo();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (refresh) {
                refreshLayout.finishRefresh();
            }
            if (error != null) {
                if (loadView != null) {
                    loadView.stop();
                    loadView.setVisibility(View.GONE);
                }
                showError();
                ExceptionUtils.handleGetAccountInfoError(error.text);
            } else if (response instanceof TLRPCWallet.TL_paymentAccountInfoNotExist) {
                createWallet();
            } else {
                if (loadView != null) {
                    loadView.stop();
                    loadView.setVisibility(View.GONE);
                }
                TLApiModel<WalletAccountInfo> model = TLJsonResolve.parse(response, WalletAccountInfo.class);
                if (model.isSuccess()) {
                    WalletAccountInfo accountInfo = model.model;

                    getWalletController().setAccountInfo(accountInfo);

                    WalletConfigBean.setWalletAccountInfo(accountInfo);
                    WalletConfigBean.setConfigValue(model.model.getRiskList());
                    // 账户是否锁定
                    if (accountInfo.isLocked()) {
                        showLockTip();
                        return;
                    }
                    showAccountInfo(refresh);
                } else {
                    showError();
                    // parseError(0, model.message);
                    ExceptionUtils.handleGetAccountInfoError(model.message);
                }
            }
        })), classGuid);
    }

    private void createWallet() {
        TLRPCWallet.TL_createAccount req = new TLRPCWallet.TL_createAccount();

        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    if (loadView != null) {
                        loadView.stop();
                        loadView.setVisibility(View.GONE);
                    }
                    if (error != null) {
                        showError();
                        ToastUtils.show(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentAccountInfo) {
                        TLApiModel<WalletAccountInfo> model = TLJsonResolve.parse(response, WalletAccountInfo.class);
                        if (model.isSuccess()) {
                            WalletAccountInfo accountInfo = model.model;
                            WalletConfigBean.setWalletAccountInfo(accountInfo);
                            WalletConfigBean.setConfigValue(model.model.getRiskList());

                            getWalletController().setAccountInfo(accountInfo);

                            showAccountInfo(false);
                        } else {
                            showError();
                            ExceptionUtils.handleCreateAccountError(model.message);
                        }
                    }
                }
            });

        }), classGuid);
    }

    private void showAccountInfo(boolean refresh) {
        menuItem.setVisibility(View.VISIBLE);
        walletLayout.setVisibility(View.VISIBLE);
        tipLayout.setVisibility(View.GONE);
        if (!refresh) {
            AnimationUtils.executeAlphaScaleDisplayAnimation(walletLayout);
        }

        hideCash(hide);
    }






    private void showPasswordTip() {
        menuItem.setVisibility(View.GONE);
        walletLayout.setVisibility(View.GONE);
        tipLayout.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.GONE);

        ivTip.setVisibility(View.VISIBLE);
        tvDesc.setVisibility(View.VISIBLE);
        btnSet.setVisibility(View.VISIBLE);

        tvTips.setTextColor(ColorUtils.getColor(R.color.text_primary_color));

        tvTips.setText(LocaleController.getString(R.string.NoPaymentPassword));
        tvDesc.setText(LocaleController.getString(R.string.ThisFunNeedPayPassword));

    }

    private void showError() {
        menuItem.setVisibility(View.GONE);
        walletLayout.setVisibility(View.GONE);
        tipLayout.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.GONE);

        AnimationUtils.executeAlphaScaleDisplayAnimation(tipLayout);

        ivTip.setVisibility(View.VISIBLE);
        ivTip.setImageResource(R.mipmap.ic_data_ex);
        tvDesc.setVisibility(View.VISIBLE);
        btnSet.setVisibility(View.VISIBLE);

        tvTips.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
        tvTips.setText(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));

        tvDesc.setText(LocaleController.getString(R.string.ClickTheButtonToTryAgain));

        btnSet.setText(LocaleController.getString(R.string.Refresh));

        btnSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getWalletController().getAccountInfo() == null) {
                    showLoading();
                    loadWalletInfo();
                    return;
                }
            }
        });
    }


    /**
     * 处理错误信息
     *
     * @param errorMsg 错误信息
     */
    private void parseError(int errorCode, String errorMsg) {
        WalletDialogUtil.showConfirmBtnWalletDialog(this, WalletErrorUtil.getErrorDescription(errorMsg));
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.walletInfoNeedReload) {
            showLoading();
            loadWalletInfo();
        } else if (id == NotificationCenter.paymentPasswordDidSet) {
            if (getWalletController().getAccountInfo() != null) {
                getWalletController().getAccountInfo().setIsSetPayWord("1");
            }
        }
    }
}
