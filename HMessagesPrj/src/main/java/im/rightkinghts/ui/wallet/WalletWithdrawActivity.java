package im.rightkinghts.ui.wallet;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;

import com.blankj.utilcode.util.ColorUtils;
import com.blankj.utilcode.util.SpanUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.SerializedData;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.AppTextView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.TextCell;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.WalletChannelAlert;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.load.SpinKitView;
import im.rightkinghts.ui.utils.AesUtils;
import im.rightkinghts.ui.utils.number.MoneyUtil;
import im.rightkinghts.ui.utils.number.StringUtils;
import im.rightkinghts.ui.wallet.adapter.PasswordKeyboardAdapter;
import im.rightkinghts.ui.wallet.model.AmountRulesBean;
import im.rightkinghts.ui.wallet.model.BankCardListResBean;
import im.rightkinghts.ui.wallet.model.Constants;
import im.rightkinghts.ui.wallet.model.PayChannelBean;
import im.rightkinghts.ui.wallet.model.PayChannelsResBean;
import im.rightkinghts.ui.wallet.model.PayTypeListBean;
import im.rightkinghts.ui.wallet.model.WithdrawResBean;
import im.rightkinghts.ui.wallet.utils.AnimationUtils;
import im.rightkinghts.ui.wallet.utils.CacheUtils;
import im.rightkinghts.ui.wallet.utils.ExceptionUtils;

public class WalletWithdrawActivity extends BaseFragment {

    private LinearLayout emptyLayout;
    private SpinKitView loadView;
    private ImageView ivEmpty;
    private TextView tvEmpty;
    private TextView tvDesc;
    private AppTextView btnEmpty;


    private LinearLayout container;
    private TextCell cardCell;
    private TextView tvAll;
    private TextView tvBalance;
    private TextView tvServiceCharge;
    private TextView tvServiceChargeDesc;
    private EditText etAmount;
    private AppTextView btn;


    private PayChannelBean selectedPayType;


    @Override
    public boolean onFragmentCreate() {
        return super.onFragmentCreate();
    }


    private void setBtnEnable(boolean enable) {
        btn.setEnabled(enable);
        if (enable) {
            btn.setTextColor(ColorUtils.getColor(R.color.text_white_color));
            btn.setBackgroundResource(R.drawable.btn_primary_selector);
        } else {
            btn.setTextColor(ColorUtils.getColor(R.color.text_secondary_color));
            btn.setBackgroundResource(R.drawable.shape_rect_round_white);
        }
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_withdraw_layout, null);


        emptyLayout = fragmentView.findViewById(R.id.emptyLayout);
        loadView = fragmentView.findViewById(R.id.loadView);
        ivEmpty = fragmentView.findViewById(R.id.ivEmpty);
        tvEmpty = fragmentView.findViewById(R.id.tvEmpty);
        tvDesc = fragmentView.findViewById(R.id.tvDesc);
        btnEmpty = fragmentView.findViewById(R.id.btnEmpty);


        container = fragmentView.findViewById(R.id.container);
        cardCell = fragmentView.findViewById(R.id.cardCell);
        tvAll = fragmentView.findViewById(R.id.tvAll);
        tvBalance = fragmentView.findViewById(R.id.tvBalance);
        etAmount = fragmentView.findViewById(R.id.etAmount);
        btn = fragmentView.findViewById(R.id.btn);
        tvServiceCharge = fragmentView.findViewById(R.id.tvServiceCharge);
        tvServiceChargeDesc = fragmentView.findViewById(R.id.tvServiceChargeDesc);


        tvAll.setBackground(Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(4), ColorUtils.getColor(R.color.btn_primary_color)));

        setBtnEnable(false);

        btnEmpty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showLoading();
                loadPayChannels();
            }
        });

        etAmount.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        etAmount.setHint(LocaleController.getString(R.string.PleaseInputWithdrawalMoneyAmount));
        etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                setBtnEnable(!TextUtils.isEmpty(charSequence) && selectedPayType != null && bankBean != null);
                if (TextUtils.isEmpty(charSequence)) {
                    tvServiceCharge.setText("0.00");
                    return;
                }
                String amount = charSequence.toString().trim();
                String rate = "0";
                if (selectedPayType != null && selectedPayType.getPayType() != null && selectedPayType.getPayType().getRate() != null) {
                    rate = selectedPayType.getPayType().getRate();
                    if (TextUtils.isEmpty(rate)) {
                        rate = "0";
                    }
                }
                if ("0".equals(rate)) {
                    tvServiceCharge.setText("0.00");
                } else {
                    BigDecimal multiply = new BigDecimal(amount).multiply(new BigDecimal(rate).divide(new BigDecimal("1000")));
                    if (multiply.compareTo(new BigDecimal("0.10")) >= 0) {
                        tvServiceCharge.setText(MoneyUtil.formatToString(multiply.setScale(2, BigDecimal.ROUND_UP).toString(), 2, false));
                    } else {
                        tvServiceCharge.setText("0.10");
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        tvAll.setText(LocaleController.getString(R.string.WithdrawAll));
        tvAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getWalletController().getAccountInfo() != null) {

                    String s = calcMaxValue();
                    etAmount.setText(s);
                    // etAmount.setText(MoneyUtil.formatToString(getWalletController().getAccountInfo().getCashAmount() / 100, 2, false));
                    etAmount.setSelection(etAmount.getText().length());
                }
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (AndroidUtilities.isKeyboardShowed(etAmount)) {
                    AndroidUtilities.hideKeyboard(etAmount);
                }

                if (getWalletController().getAccountInfo() != null && !getWalletController().getAccountInfo().hasPaypassword()) {
                    WalletDialogUtil.showWalletDialog(
                            WalletWithdrawActivity.this,
                            "",
                            String.format(LocaleController.getString(R.string.PayPasswordNotSetTips), LocaleController.getString("Withdrawal",
                                    R.string.Withdrawal)),
                            LocaleController.getString("Close", R.string.Close),
                            LocaleController.getString("redpacket_goto_set", R.string.redpacket_goto_set),
                            null,
                            (dialogInterface, i) -> {
                                Bundle args = new Bundle();
                                args.putInt("step", 0);
                                args.putInt("type", WalletPaymentPasswordActivity.TYPE_SET_PASSWORD);
                                presentFragment(new WalletPaymentPasswordActivity(args));
                            },
                            null);
                    return;
                }


                if (checkRules()) {
                    // String rate = selectedPayType.getPayType().getRate();
                    // PryModel model = new PryModel(1, etAmount.getText().toString().trim(), rate);
                    // WalletPayAlert payAlert = new WalletPayAlert(getParentActivity(), model);
                    // payAlert.setOnForgotClickListener(new WalletPayAlert.OnForgotClickListener() {
                    //     @Override
                    //     public void onClick(View v) {
                    //         // Bundle args = new Bundle();
                    //         // args.putInt("step", 0);
                    //         // args.putInt("type", WalletPaymentPasswordActivity.TYPE_RESET_PASSWORD);
                    //         // presentFragment(new WalletPaymentPasswordActivity(args));
                    //
                    //         WalletDialogUtil.showSingleBtnWalletDialog(
                    //                 WalletWithdrawActivity.this,
                    //                 LocaleController.getString(R.string.ForgetPassword),
                    //                 LocaleController.getString(R.string.PleaseContactRelevantStaff),
                    //                 LocaleController.getString(R.string.Understood),
                    //                 true,
                    //                 null, null);
                    //
                    //     }
                    // });
                    // payAlert.setOnInputDoneListener(new WalletPayAlert.OnInputDoneListener() {
                    //     @Override
                    //     public void onCompleteDelegate(String pwd) {
                    //         doWithdraw(pwd);
                    //     }
                    // });
                    // showDialog(payAlert);

                    createPayAlert();

                }
            }
        });

        cardCell.clearColorFilter();
        cardCell.setBackground(Theme.getSelectorDrawable(false));
        cardCell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDialog(new WalletChannelAlert(getParentActivity(),
                        WalletWithdrawActivity.this,
                        payList,
                        selectedPayType,
                        WalletChannelAlert.TYPE_WITHDRAW,
                        new WalletChannelAlert.ChannelAlertDelegate() {
                            @Override
                            public void onSelected(PayChannelBean bean) {
                                setSelectedType(bean);

                                WalletBankCardsActivity fragment = new WalletBankCardsActivity();
                                fragment.setBean(bean);
                                fragment.setBankBean(bankBean);
                                fragment.setDelegate(new WalletBankCardsActivity.BankCardDelegate() {
                                    @Override
                                    public void onSelected(BankCardListResBean bean) {
                                        bankBean = bean;
                                        setSelectedType(selectedPayType);

                                        CacheUtils cacheUtils = CacheUtils.get(getParentActivity());
                                        cacheUtils.put("selected_channel", selectedPayType);
                                        cacheUtils.put("selected_bank", bankBean);

                                    }
                                });
                                presentFragment(fragment);
                            }
                        }));
            }
        });

        initActionBar();

        initAccountInfo();

        showLoading();

        loadPayChannels();

        CacheUtils cacheUtils = CacheUtils.get(getParentActivity());
        selectedPayType = (PayChannelBean) cacheUtils.getAsObject("selected_channel");
        bankBean = (BankCardListResBean) cacheUtils.getAsObject("selected_bank");

        if (selectedPayType != null && bankBean != null) {
            setSelectedType(selectedPayType);
        } else {
            setSelectedType(null);
        }


        return fragmentView;
    }

    private BankCardListResBean bankBean;


    public void performService(BaseFragment fragment) {
        int currentAccount = fragment.getCurrentAccount();
        final SharedPreferences preferences = MessagesController.getMainSettings(currentAccount);
        int uid = preferences.getInt("support_id", 0);
        TLRPC.User supportUser = null;
        if (uid != 0) {
            supportUser = MessagesController.getInstance(currentAccount).getUser(uid);
            if (supportUser == null) {
                String userString = preferences.getString("support_user", null);
                if (userString != null) {
                    try {
                        byte[] datacentersBytes = Base64.decode(userString, Base64.DEFAULT);
                        if (datacentersBytes != null) {
                            SerializedData data = new SerializedData(datacentersBytes);
                            supportUser = TLRPC.User.TLdeserialize(data, data.readInt32(false), false);
                            if (supportUser != null && supportUser.id == 333000) {
                                supportUser = null;
                            }
                            data.cleanup();
                        }
                    } catch (Exception e) {
                        FileLog.e(e);
                        supportUser = null;
                    }
                }
            }
        }
        if (supportUser == null) {
            final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 3);
            progressDialog.show();
            TLRPC.TL_help_getSupport req = new TLRPC.TL_help_getSupport();
            ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
                if (error == null) {
                    final TLRPC.TL_help_support res = (TLRPC.TL_help_support) response;
                    AndroidUtilities.runOnUIThread(() -> {
                        SharedPreferences.Editor editor = preferences.edit();
                        editor.putInt("support_id", res.user.id);
                        SerializedData data = new SerializedData();
                        res.user.serializeToStream(data);
                        editor.putString("support_user", Base64.encodeToString(data.toByteArray(), Base64.DEFAULT));
                        editor.commit();
                        data.cleanup();
                        try {
                            progressDialog.dismiss();
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                        ArrayList<TLRPC.User> users = new ArrayList<>();
                        users.add(res.user);
                        MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, true, true);
                        MessagesController.getInstance(currentAccount).putUser(res.user, false);
                        Bundle args = new Bundle();
                        args.putInt("user_id", res.user.id);
                        fragment.presentFragment(new ChatActivity(args));
                    });
                } else {
                    AndroidUtilities.runOnUIThread(() -> {
                        try {
                            progressDialog.dismiss();
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                    });
                }
            });
        } else {
            MessagesController.getInstance(currentAccount).putUser(supportUser, true);
            Bundle args = new Bundle();
            args.putInt("user_id", supportUser.id);
            fragment.presentFragment(new ChatActivity(args));
        }
    }


    private String calcMaxValue() {
        double cashAmount = getWalletController().getAccountInfo().getCashAmount();


        if (selectedPayType == null) {
            return MoneyUtil.formatToString(new BigDecimal(String.valueOf(cashAmount)).divide(new BigDecimal("100")).toString(), 2, false);
        }
        if (selectedPayType.getPayType() == null) {
            return MoneyUtil.formatToString(new BigDecimal(String.valueOf(cashAmount)).divide(new BigDecimal("100")).toString(), 2, false);
        }
        String rate = selectedPayType.getPayType().getRate();
        if (rate == null || TextUtils.isEmpty(rate)) {
            rate = "0";
        }
        String s = new BigDecimal(String.valueOf(cashAmount)).divide(new BigDecimal("1").add(new BigDecimal(rate).divide(new BigDecimal("1000"))), 0,
                BigDecimal.ROUND_DOWN).toString();
        BigDecimal multiply = new BigDecimal(s).multiply(new BigDecimal(rate).divide(new BigDecimal("1000")));
        if (multiply.compareTo(new BigDecimal("0.10")) >= 0) {
            return MoneyUtil.formatToString(new BigDecimal(s).divide(new BigDecimal("100")).toString(), 2, false);
        } else {
            // return MoneyUtil.formatToString(new BigDecimal(String.valueOf(cashAmount)).divide(new BigDecimal("100").subtract(new BigDecimal("0.10")))
            // .toString(), 2, false);
            if ("0".equals(rate)) {
                return MoneyUtil.formatToString(new BigDecimal(String.valueOf(cashAmount)).divide(new BigDecimal("100")).toString(), 2, false);
            }
            return MoneyUtil.formatToString(new BigDecimal(String.valueOf(cashAmount)).divide(new BigDecimal("100")).subtract(new BigDecimal("0.10")).toString(), 2, false);
        }

    }


    private boolean checkRules() {
        String amount = etAmount.getText().toString().trim();


        BigDecimal bigAmount = new BigDecimal(amount).multiply(new BigDecimal("100"));

        String fee = tvServiceCharge.getText().toString();
        if (getWalletController().getAccountInfo() != null) {
            if (new BigDecimal(amount).add(new BigDecimal(fee)).compareTo(new BigDecimal(getWalletController().getAccountInfo().getCashAmount()).divide(new BigDecimal("100"))) > 0) {
                ToastUtils.show(LocaleController.getString(R.string.YourBalanceIsNotEnough));
                return false;
            }
        }

        String minAmount = "";
        String maxAmount = "";

        if (selectedPayType != null && selectedPayType.getPayType() != null && selectedPayType.getPayType().getAmountRules() != null) {
            AmountRulesBean amountRules = selectedPayType.getPayType().getAmountRules();
            minAmount = amountRules.getMinAmount();
            maxAmount = amountRules.getMaxAmount();
        }

        if (!TextUtils.isEmpty(minAmount)) {
            if (bigAmount.compareTo(new BigDecimal(minAmount).multiply(new BigDecimal("100"))) < 0) {
                ToastUtils.show(String.format(LocaleController.getString(R.string.WithdrawAmountNotLessThan), MoneyUtil.formatToString(minAmount, 2, false)));
                return false;
            }
        }

        if (!TextUtils.isEmpty(maxAmount)) {
            if (bigAmount.compareTo(new BigDecimal(maxAmount).multiply(new BigDecimal("100"))) > 0) {
                ToastUtils.show(String.format(LocaleController.getString(R.string.WithdrawAmountNotGreaterThan), MoneyUtil.formatToString(maxAmount, 2,
                        false)));
                return false;
            }
        }


        return true;
    }


    private void showLoading() {
        container.setVisibility(View.GONE);
        btnEmpty.setVisibility(View.GONE);
        tvDesc.setVisibility(View.GONE);
        emptyLayout.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.VISIBLE);
        tvEmpty.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
        tvEmpty.setText(LocaleController.getString(R.string.NowLoading));
        ivEmpty.setVisibility(View.GONE);

    }

    private void showError() {
        emptyLayout.setVisibility(View.VISIBLE);
        container.setVisibility(View.GONE);
        tvDesc.setVisibility(View.GONE);
        loadView.setVisibility(View.GONE);

        AnimationUtils.executeAlphaScaleDisplayAnimation(emptyLayout);
        ivEmpty.setVisibility(View.VISIBLE);
        ivEmpty.setImageResource(R.mipmap.ic_data_ex);

        btnEmpty.setVisibility(View.VISIBLE);
        tvEmpty.setText(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
        tvEmpty.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
        tvDesc.setText(LocaleController.getString(R.string.ClickTheButtonToTryAgain));
        btnEmpty.setText(LocaleController.getString(R.string.Refresh));
    }


    private void showContainer() {
        emptyLayout.setVisibility(View.GONE);
        container.setVisibility(View.VISIBLE);
        AnimationUtils.executeAlphaScaleDisplayAnimation(container);
    }

    private void check() {
        if (loadingPayChannels) {
            return;
        }
        if (channelInited) {
            showContainer();
        } else {
            showError();
        }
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


    private void initAccountInfo() {
        if (getWalletController().getAccountInfo() != null) {
            StringBuilder builder = new StringBuilder();
            builder.append(MoneyUtil.formatToString(getWalletController().getAccountInfo().getCashAmount() / 100, 2));
            tvBalance.setText(builder);
        }
    }


    private boolean loadingPayChannels;

    private boolean channelInited;


    private void loadPayChannels() {
        loadingPayChannels = true;
        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_PAY_CHANNELS);
        builder.addParam("belongType", "withdraw");
        builder.addParam("company", BuildVars.COMPANY_TAG);
        TLRPCWallet.TL_paymentTrans req = builder.build();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {

            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    loadingPayChannels = false;
                    if (error != null) {
                        ExceptionUtils.handlePayChannelException(error.text);
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<PayChannelsResBean> parse = TLJsonResolve.parse(result.data, PayChannelsResBean.class);
                        if (parse.isSuccess()) {
                            channelInited = true;
                            List<PayChannelsResBean> modelList = parse.modelList;
                            if (modelList != null && !modelList.isEmpty()) {
                                parsePayChannel(modelList);
                            }
                        } else {
                            ExceptionUtils.handlePayChannelException(parse.message);
                        }
                    }
                    check();
                }
            });
        }), classGuid);
    }

    private ArrayList<PayChannelBean> payList = new ArrayList<>();


    private void parsePayChannel(List<PayChannelsResBean> modelList) {
        if (modelList == null || modelList.isEmpty()) {
            return;
        }
        for (int i = 0; i < modelList.size(); i++) {
            PayChannelsResBean payChannelsResBean = modelList.get(i);
            if (payChannelsResBean == null || payChannelsResBean.getPayTypeList() == null || payChannelsResBean.getPayTypeList().isEmpty()) {
                continue;
            }
            ArrayList<PayTypeListBean> payTypeList = payChannelsResBean.getPayTypeList();
            if (payTypeList == null || payTypeList.isEmpty()) {
                continue;
            }
            for (int j = 0; j < payTypeList.size(); j++) {
                PayChannelBean bean = new PayChannelBean();
                bean.setChannelCode(payChannelsResBean.getChannelCode());
                bean.setPayType(payTypeList.get(j));
                payList.add(bean);
            }
        }
    }

    private void doWithdraw(String pwd) {
        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_WITHDRAW_ORDER);
        builder.addParam("userId", getUserConfig().clientUserId);
        builder.addParam("amount", new BigDecimal(etAmount.getText().toString().trim()).multiply(new BigDecimal("100")).toString());
        builder.addParam("bankId", bankBean.getId());
        builder.addParam("channelCode", selectedPayType.getChannelCode());
        builder.addParam("payPassword", AesUtils.encrypt(pwd));
        builder.addParam("withdrawType", selectedPayType.getPayType().getPayType());
        builder.addParam("requestId", StringUtils.getWithdrawStr());
        TLRPCWallet.TL_paymentTrans req = builder.build();

        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);

        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    progressDialog.dismiss();
                    if (error != null) {
                        if (handleSpecialException(error.text)) {
                            ExceptionUtils.handlePayChannelException(error.text);
                        }
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<WithdrawResBean> parse = TLJsonResolve.parse(result.data, WithdrawResBean.class);
                        if (parse.isSuccess()) {
                            if (payAlert != null) {
                                payAlert.dismiss();
                            }
                            WithdrawResBean withdrawResBean = parse.model;
                            getNotificationCenter().postNotificationName(NotificationCenter.walletInfoNeedReload);
                            finishFragment();
                        } else {
                            if (parse.message.contains("ACCOUNT_PASSWORD_IN_MINUTES,ERROR_TIMES,WILL_BE_FROZEN")) {
                                String[] split = parse.message.split("_");
                                String min = split[split.length - 2];
                                String time = split[split.length - 1];
                                AndroidUtilities.runOnUIThread(() -> {
                                    tvForgotPassword.setText(LocaleController.formatString("PassswordInputErrorText", R.string.PassswordInputErrorText, time));
                                    tvForgotPassword.setTextColor(ColorUtils.getColor(R.color.text_red_color));
                                    tvForgotPassword.setEnabled(false);
                                    for (TextView mTvPassword : mTvPasswords) {
                                        mTvPassword.setTextColor(ColorUtils.getColor(R.color.text_red_color));
                                    }
                                });
                                AndroidUtilities.runOnUIThread(() -> {
                                    tvForgotPassword.setText(LocaleController.getString("PasswordRecovery", R.string.PasswordRecovery));
                                    tvForgotPassword.setTextColor(ColorUtils.getColor(R.color.text_blue_color));
                                    tvForgotPassword.setEnabled(true);
                                    for (TextView mTvPassword : mTvPasswords) {
                                        mTvPassword.setText(null);
                                        mTvPassword.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
                                        notEmptyTvCount = 0;
                                    }
                                }, 2500);
                            } else if (handleSpecialException(parse.message)) {
                                ExceptionUtils.handlePayChannelException(parse.message);
                            }
                        }
                    }
                }
            }, 1000);
        });
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequest(reqId, true));
        progressDialog.show();
    }


    private boolean handleSpecialException(String text) {
        if (payAlert != null) {
            payAlert.dismiss();
        }

        if ("ACCOUNT_HAS_BEEN_FROZEN_CODE".equals(text)) {
            WalletDialogUtil.showConfirmBtnWalletDialog(
                    WalletWithdrawActivity.this,
                    LocaleController.getString(R.string.AccountHadBeenForzen),
                    LocaleController.getString(R.string.AccountHasBeenFrozenTip),
                    true, null, null
            );
            return false;
        }
        return true;
    }


    private void setSelectedType(PayChannelBean bean) {
        if (bean == null) {
            cardCell.setImageColorFilter(ColorUtils.getColor(R.color.icon_secondary_color));
            cardCell.setText(LocaleController.getString(R.string.SelecteWithdrawMethod), true, false);
            tvServiceCharge.setText("**");
            updateRate();
            return;
        }
        cardCell.clearColorFilter();
        etAmount.setText("");

        StringBuilder builder = new StringBuilder();

        selectedPayType = bean;
        String bankCode = selectedPayType.getPayType().getName();
        builder.append(bankCode);
        if (bankBean != null) {
            builder.append("-");
            builder.append(bankBean.getReactType());
            if (!TextUtils.isEmpty(bankBean.getShortCardNumber())) {
                builder.append("(").append(bankBean.getShortCardNumber()).append(")");
            }
        }

        cardCell.setText(builder.toString(), true, false);
        updateRate();
    }

    private void updateRate() {
        if (selectedPayType != null) {
            String rate = selectedPayType.getPayType().getRate();
            String min = "0.10";
            if (TextUtils.isEmpty(rate)) {
                rate = "0";
                min = "0.00";
            }


            SpanUtils.with(tvServiceChargeDesc)
                    .append("(")
                    .append(LocaleController.getString(R.string.Rate))
                    .append(MoneyUtil.formatToString(new BigDecimal(rate).divide(new BigDecimal("10")).toString(), 2))
                    .append("%,")
                    .append(LocaleController.getString(R.string.MinValue))
                    .append("￥").setTypeface(Typeface.MONOSPACE)
                    .append(min)
                    .append(")")
                    .create();
        } else {
            SpanUtils.with(tvServiceChargeDesc)
                    .append("(")
                    .append(LocaleController.getString(R.string.Rate))
                    .append("**")
                    .append("%,")
                    .append(LocaleController.getString(R.string.MinValue))
                    .append("￥").setTypeface(Typeface.MONOSPACE)
                    .append("0.00")
                    .append(")")
                    .create();
        }
    }

    private TextView[] mTvPasswords;
    private List<Integer> mNumbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, -10, 0, -11));
    private int notEmptyTvCount;
    private AppTextView tvForgotPassword;

    private void createPayAlert() {
        BottomSheet.Builder builder = new BottomSheet.Builder(getParentActivity(), 2);
        builder.setApplyTopPadding(false);
        builder.setApplyBottomPadding(false);
        View sheet = LayoutInflater.from(getParentActivity()).inflate(R.layout.layout_pay_alert_layout, null, false);
        builder.setCustomView(sheet);

        ImageView ivClose = sheet.findViewById(R.id.iv_back);
        ivClose.setBackground(Theme.createSelectorDrawable(ColorUtils.getColor(R.color.click_selector)));
        ivClose.setOnClickListener(v -> dismissCurrentDialog());

        TextView tvTitle = sheet.findViewById(R.id.tv_title);
        TextView tvAction = sheet.findViewById(R.id.tvAction);
        TextView tvAmount = sheet.findViewById(R.id.tvAmount);
        TextView tvService = sheet.findViewById(R.id.tvService);
        TextView tvRate = sheet.findViewById(R.id.tvRate);
        tvForgotPassword = sheet.findViewById(R.id.tv_forgot_password);

        tvTitle.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvTitle.setText(LocaleController.getString(R.string.PayPassword));
        tvAction.setText(LocaleController.getString(R.string.WithdrawalToBankCard));

        String amount = etAmount.getText().toString().trim();

        SpanUtils.with(tvAmount)
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(amount, 2, false))
                .create();

        String rate = selectedPayType.getPayType().getRate();
        BigDecimal bigRate = new BigDecimal(amount).multiply(new BigDecimal(rate).divide(new BigDecimal("1000")));
        String serviceCharge = "";
        if (bigRate.compareTo(new BigDecimal("0.1")) < 0) {
            serviceCharge = "0.1";
        } else {
            serviceCharge = bigRate.setScale(2, BigDecimal.ROUND_UP).toString();
        }

        SpanUtils.with(tvService)
                // .append("￥").setTypeface(Typeface.MONOSPACE)
                .append(MoneyUtil.formatToString(serviceCharge, 2))
                .append(LocaleController.getString(R.string.UnitMoneyYuan))
                .create();

        tvRate.setText(MoneyUtil.formatToString(new BigDecimal(rate).divide(new BigDecimal("10")).toString(), 2) + "%");

        tvForgotPassword.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tvForgotPassword.setOnClickListener(v -> {
            WalletDialogUtil.showSingleBtnWalletDialog(
                    WalletWithdrawActivity.this,
                    LocaleController.getString(R.string.ForgetPassword),
                    LocaleController.getString(R.string.PleaseContactRelevantStaff),
                    LocaleController.getString(R.string.Understood),
                    true,
                    null, null);
        });

        mTvPasswords = new TextView[6];
        mTvPasswords[0] = sheet.findViewById(R.id.tv_password_1);
        mTvPasswords[1] = sheet.findViewById(R.id.tv_password_2);
        mTvPasswords[2] = sheet.findViewById(R.id.tv_password_3);
        mTvPasswords[3] = sheet.findViewById(R.id.tv_password_4);
        mTvPasswords[4] = sheet.findViewById(R.id.tv_password_5);
        mTvPasswords[5] = sheet.findViewById(R.id.tv_password_6);

        mTvPasswords[0].setBackgroundResource(R.drawable.shape_payment_password_gray_bg);
        mTvPasswords[1].setBackgroundResource(R.drawable.shape_payment_password_gray_bg);
        mTvPasswords[2].setBackgroundResource(R.drawable.shape_payment_password_gray_bg);
        mTvPasswords[3].setBackgroundResource(R.drawable.shape_payment_password_gray_bg);
        mTvPasswords[4].setBackgroundResource(R.drawable.shape_payment_password_gray_bg);
        mTvPasswords[5].setBackgroundResource(R.drawable.shape_payment_password_gray_bg);

        RecyclerListView gvKeyboard = sheet.findViewById(R.id.keyboardList);
        gvKeyboard.setLayoutManager(new GridLayoutManager(getParentActivity(), 3));
        gvKeyboard.setAdapter(new PasswordKeyboardAdapter(getParentActivity(), mNumbers));
        gvKeyboard.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (position < 9 || position == 10) {
                    if (notEmptyTvCount == mTvPasswords.length) {
                        return;
                    }
                    for (TextView textView : mTvPasswords) {
                        if (TextUtils.isEmpty(textView.getText())) {
                            textView.setText(String.valueOf(mNumbers.get(position)));
                            notEmptyTvCount++;
                            break;
                        }
                    }
                    if (notEmptyTvCount == mTvPasswords.length) {
                        StringBuilder password = new StringBuilder();
                        for (TextView textView : mTvPasswords) {
                            String text = textView.getText().toString();
                            if (!TextUtils.isEmpty(text)) {
                                password.append(text);
                            }
                        }
                        doWithdraw(password.toString());
                    }
                } else if (position == 11) {
                    if (notEmptyTvCount == 0) {
                        return;
                    }
                    for (int i = mTvPasswords.length - 1; i >= 0; i--) {
                        if (!TextUtils.isEmpty(mTvPasswords[i].getText())) {
                            mTvPasswords[i].setText(null);
                            notEmptyTvCount--;
                            break;
                        }
                    }
                }
            }
        });
        payAlert = showDialog(builder.create());
        payAlert.setCanceledOnTouchOutside(false);
        payAlert.setCancelable(false);
        payAlert.setOnDismissListener(dialog1 -> notEmptyTvCount = 0);

    }

    private Dialog payAlert;


}
