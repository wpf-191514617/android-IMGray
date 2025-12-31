package im.rightkinghts.ui.hui.packet;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.SpanUtils;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import butterknife.BindView;
import im.rightkinghts.javaBean.hongbao.UnifyBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.messenger.utils.status.StatusBarUtils;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.SerializedData;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCRedpacket;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hui.adapter.EditInputFilter;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;
import im.rightkinghts.ui.hui.mine.AboutAppActivity;
import im.rightkinghts.ui.hui.packet.bean.RepacketRequest;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletConfigBean;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.AesUtils;
import im.rightkinghts.ui.utils.number.StringUtils;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 11:54
 * @description: 单聊发送红包界面
 */
public class RedpktSendActivity extends BaseFragment {

    @BindView(R.id.tv_rpk_promet)
    MryTextView tvRpkPromet;
    @BindView(R.id.et_red_packet_amount)
    EditText etRedPacketAmount;
    @BindView(R.id.tv_red_packet_amount_hint)
    TextView tvRedPacketAmountHint;
    @BindView(R.id.tv_red_packet_unit)
    MryTextView tvRedPacketUnit;
    @BindView(R.id.ll_amount_layout)
    LinearLayout llAmountLayout;
    @BindView(R.id.et_red_packet_greet)
    EditText etRedPacketGreet;
    @BindView(R.id.tv_red_packet_greet_hint)
    TextView tvRedPacketGreetHint;
    @BindView(R.id.ll_remark_layout)
    LinearLayout llRemarkLayout;
    @BindView(R.id.tv_amount_show_view)
    TextView tvAmountShowView;
    @BindView(R.id.tv_amount_show_unit)
    MryTextView tvAmountShowUnit;
    @BindView(R.id.fl_amount_show_layout)
    FrameLayout flAmountShowLayout;
    @BindView(R.id.btn_red_packet_send)
    Button btnRedPacketSend;
    @BindView(R.id.tv_time_out_desc)
    TextView tvTimeOutDesc;

    private List<Integer> mNumbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, -10, 0, -11));


    private int userId;
    private WalletAccountInfo accountInfo;
    private XAlertDialog progressView;
    private TLRPC.User targetUser;
    private Context mContext;
    private TextView tvForgotPassword;
    private LinearLayout llPayPassword;
    private TextView[] mTvPasswords;

    private boolean inited;
    private int reqId;
    private int notEmptyTvCount;

    public RedpktSendActivity(Bundle args) {
        super(args);
    }

    public void setAccountInfo(WalletAccountInfo accountInfo) {
        this.accountInfo = accountInfo;
    }

    @Override
    public boolean onFragmentCreate() {
        if (arguments != null) {
            userId = arguments.getInt("user_id", 0);
        }
        if (userId > 0) {
            targetUser = getMessagesController().getUser(userId);
        }
        return true;
    }

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    public void onResume() {
        super.onResume();
        getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }

    @Override
    public void onFragmentDestroy() {
        if (Theme.getCurrentTheme().isDark()) {
            StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), false);
        } else {
            StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), true);
        }

        super.onFragmentDestroy();
        getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER);
    }

    @Override
    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        super.onTransitionAnimationEnd(isOpen, backward);
        if (isOpen && accountInfo == null) {
            getAccountInfo();
        }
    }

    @Override
    public View createView(Context context) {
        mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_hongbao_send_layout, null, false);
        fragmentView.setBackgroundColor(0xFFFAFAFA);
        useButterKnife();
        initActionBar();
        initView();

        StatusBarUtils.setStatusBarDarkTheme(getParentActivity(), false);

        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.redpacket_send));
        actionBar.setTitleColor(0xffffffff);
        actionBar.setItemsBackgroundColor(0xffffffff, false);
        actionBar.setItemsBackgroundColor(0xffffffff, true);
        actionBar.setItemsColor(0xffffffff, false);
        actionBar.setItemsColor(0xffffffff, true);
        actionBar.setBackground(gameActionBarBackgroundDrawable);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.getBackButton().setOnClickListener(v -> finishFragment());
    }

    private void initView() {
        btnRedPacketSend.setEnabled(false);
        btnRedPacketSend.setText(LocaleController.getString(R.string.SendHotCoin));
        tvRpkPromet.setVisibility(View.GONE);
        tvRedPacketGreetHint.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
        tvTimeOutDesc.setText(LocaleController.getString(R.string.RedPacketsWillReturnWhenNotReceivedIn24Hours));

        tvRedPacketAmountHint.setText(LocaleController.getString(R.string.redpacket_amount));


        etRedPacketAmount.setFilters(new InputFilter[]{new EditInputFilter()});
        etRedPacketAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvAmountShowView.setText(DataTools.format2Decimals(s.toString()));
                if (s.length() > 0) {
                    tvRedPacketAmountHint.setText("");
                    //btnRedPacketSend.setEnabled(inited);

                    BigDecimal amount = new BigDecimal(s.toString().trim());
                    int ret = amount.compareTo(new BigDecimal("0.01"));
                    boolean isMaxAmountSingleOnce = false;
                    //不为0表示成功获取到风控信息
                    if (WalletConfigBean.getInstance().getRedPacketMaxMoneySingleTime() != 0) {
                        if (amount.compareTo(new BigDecimal(WalletConfigBean.getInstance().getRedPacketMaxMoneySingleTime()).divide(new BigDecimal(100))) > 0) {
                            isMaxAmountSingleOnce = true;
                            ret = -1;
                        }
                    }
                    updateEditLayout(ret, isMaxAmountSingleOnce);
                    if (ret >= 0) {
                        btnRedPacketSend.setEnabled(true);
                    } else {
                        btnRedPacketSend.setEnabled(false);
                    }
                } else {
                    updateEditLayout(0, false);
                    tvRedPacketAmountHint.setText(LocaleController.getString(R.string.redpacket_amount));
                    btnRedPacketSend.setEnabled(false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        etRedPacketGreet.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    tvRedPacketGreetHint.setText("");
                } else {
                    tvRedPacketGreetHint.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        btnRedPacketSend.setOnClickListener(v -> {
            createPayAlert(accountInfo.getCashAmount() / 100);
        });

        tvRedPacketUnit.setText(LocaleController.getString(R.string.UnitCNY));
        tvAmountShowUnit.setText(LocaleController.getString(R.string.UnitCNY));
    }

    /**
     * 动态更改金额输入框的显示内容：
     * 默认显示当前账户的余额；
     *
     * @param ret                   和0.01的比较结果：  <0 -- 小于0.01
     * @param isMaxAmountSingleOnce 是否来自单次转账最大金额的风控值
     */
    @SuppressLint("SetTextI18n")
    private void updateEditLayout(int ret, boolean isMaxAmountSingleOnce) {
        if (ret < 0) {
            tvRpkPromet.setVisibility(View.VISIBLE);
            etRedPacketAmount.setTextColor(0xfffe5548);
            tvRedPacketUnit.setTextColor(0xfffe5548);
            if (isMaxAmountSingleOnce) {
                tvRpkPromet.setText(LocaleController.getString(R.string.SingleRedPacketAmoutCannotExceeds) + " " +
                        //MoneyUtil.formatToDouble(WalletConfigBean.getInstance().getRedPacketMaxMoneySingleTime() / 100, 0) +
                        new DecimalFormat("#").format(WalletConfigBean.getInstance().getRedPacketMaxMoneySingleTime() / 100) +
                        LocaleController.getString(R.string.HotCoin));
            } else {
                tvRpkPromet.setText(LocaleController.getString(R.string.redpacket_single_limit_personal3) + LocaleController.getString(R.string.HotCoin));
            }
            return;
        }
        tvRpkPromet.setVisibility(View.GONE);
        etRedPacketAmount.setTextColor(0xff000000);
        tvRedPacketUnit.setTextColor(0xff000000);
        tvRedPacketGreetHint.setTextColor(0xffcccccc);

    }

    /**
     * 创建密码支付对话框
     */
    @SuppressLint({"DefaultLocale", "SetTextI18n"})
    private void createPayAlert(double balance) {

        BottomSheet.Builder builder = new BottomSheet.Builder(getParentActivity());
        builder.setApplyTopPadding(false);
        builder.setApplyBottomPadding(false);
        View sheet = LayoutInflater.from(getParentActivity()).inflate(R.layout.layout_hongbao_pay_pwd, null, false);
        builder.setCustomView(sheet);

        ImageView ivAlertClose = sheet.findViewById(R.id.ivAlertClose);
        ivAlertClose.setOnClickListener(v -> dismissCurrentDialog());

        TextView tvTitle = sheet.findViewById(R.id.tvTitle);
        tvTitle.setText(LocaleController.getString(R.string.CgCoinRedpacket));

        TextView tvShowMoneyView = sheet.findViewById(R.id.tvShowMoneyView);
        tvShowMoneyView.setTextColor(0xFFFE5548);
        tvShowMoneyView.setText(DataTools.format2Decimals(etRedPacketAmount.getText().toString().trim()));

        TextView tvMoneyUnit = sheet.findViewById(R.id.tvMoneyUnit);

        TextView tvPayMode = sheet.findViewById(R.id.tvPayMode);
        tvPayMode.setTextColor(0xFF999999);
        tvPayMode.setText(LocaleController.getString(R.string.HotCoinPay));
        TextView tvBlance = sheet.findViewById(R.id.tvBlance);
        SpanUtils spanTvBalance = SpanUtils.with(tvBlance);
        spanTvBalance
                .setVerticalAlign(SpanUtils.ALIGN_CENTER)
                .append(LocaleController.getString(R.string.friendscircle_publish_remain))
                .setForegroundColor(0xFF999999)
                .append(" (")
                .setForegroundColor(0xFF999999);

        spanTvBalance.append(String.format("%.2f", balance));
        tvMoneyUnit.setText(LocaleController.getString(R.string.UnitCNY));
        spanTvBalance
                .setForegroundColor(0xff000000)
                .append(")").setForegroundColor(0xFF999999)
                .create();

        tvForgotPassword = sheet.findViewById(R.id.tvForgotPassword);
        tvForgotPassword.setText(LocaleController.getString(R.string.PasswordRecovery));
        tvForgotPassword.setOnClickListener(v -> {
//            presentFragment(new PayPasswordStepOneEnterUserInfoActivity(TYPE_PAY_PASSWORD_RESET, this));
        });
        llPayPassword = sheet.findViewById(R.id.ll_pay_password);
        mTvPasswords = new TextView[6];
        mTvPasswords[0] = sheet.findViewById(R.id.tv_password_1);
        mTvPasswords[1] = sheet.findViewById(R.id.tv_password_2);
        mTvPasswords[2] = sheet.findViewById(R.id.tv_password_3);
        mTvPasswords[3] = sheet.findViewById(R.id.tv_password_4);
        mTvPasswords[4] = sheet.findViewById(R.id.tv_password_5);
        mTvPasswords[5] = sheet.findViewById(R.id.tv_password_6);

        GridView gvKeyboard = sheet.findViewById(R.id.gvKeyboard);
        gvKeyboard.setAdapter(new MyAdapter());

        gvKeyboard.setOnItemClickListener((parent, view, position, id) -> {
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

                    String encrypt = AesUtils.encrypt(password.toString().trim());
                    BigDecimal bigTotal = new BigDecimal(etRedPacketAmount.getText().toString().trim());
                    int total = bigTotal.multiply(new BigDecimal("100")).intValue();
                    sendRedpacket(targetUser, String.valueOf(total), encrypt);
                }
            } else if (position == 11) {
                for (int i = mTvPasswords.length - 1; i >= 0; i--) {
                    if (!TextUtils.isEmpty(mTvPasswords[i].getText())) {
                        mTvPasswords[i].setText(null);
                        notEmptyTvCount--;
                        break;
                    }
                }
            }
        });

        Dialog dialog = showDialog(builder.create());
        dialog.setOnDismissListener(dialog1 -> notEmptyTvCount = 0);
    }

    /**
     * 发送单聊红包
     *
     * @param targetUser 接收对象
     * @param total      总金额
     * @param pwd        密码
     */
    private void sendRedpacket(TLRPC.User targetUser, String total, String pwd) {
        TLRPCRedpacket.CL_messages_sendRptTransfer req = new TLRPCRedpacket.CL_messages_sendRptTransfer();
        req.flags = 3;
        req.trans = 0;
        req.type = 0;
        req.peer = getMessagesController().getInputPeer(targetUser.id);

        RepacketRequest bean = new RepacketRequest();
        bean.setOutTradeNo("android_" + getUserConfig().clientUserId + StringUtils.getRandomString(16) + getConnectionsManager().getCurrentTime());
        bean.setNonceStr(StringUtils.getRandomString(32));
        bean.setBody(String.format("给%s发红包", targetUser.first_name));
        bean.setDetail("");
        bean.setAttach("");
        bean.setTotalFee(total);
        bean.setTradeType(UnifyBean.TRADE_REDPKG_TYPE);
        bean.setRemarks(TextUtils.isEmpty(etRedPacketGreet.getText()) ? "" : etRedPacketGreet.getText().toString().trim());
        bean.setInitiator(String.valueOf(getUserConfig().getClientUserId()));
        bean.setPayPassWord(pwd);
        bean.setBusinessKey(UnifyBean.BUSINESS_KEY_REDPACKET);

        bean.setRecipient(String.valueOf(targetUser.id));
        bean.setVersion(UnifyBean.REDPACKET_TRANSFER_API_VERSION);
        bean.setRedType(UnifyBean.REDPKG_PERSON_TYPE);
        bean.setGrantType(UnifyBean.REDPKG_SEND_FIXAMOUNT_TYPE);
        bean.setNumber(1);

        TLRPC.TL_dataJSON data = new TLRPC.TL_dataJSON();
        data.data = new Gson().toJson(bean);
        req.redPkg = data;
        req.random_id = getSendMessagesHelper().getNextRandomId();

        progressView = new XAlertDialog(getParentActivity(), 5);
        reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            progressView.dismiss();
            AndroidUtilities.runOnUIThread(() -> {
                if (error != null) {
                    if (error.text == null) {
                        error.text = "";
                    }
                    error.text = error.text.replace("\n", "");
                    if (error.text.contains("ACCOUNT_PASSWORD_IN_MINUTES,ERROR_TIMES,WILL_BE_FROZEN")) {
                        String[] split = error.text.split("_");
                        String min = split[split.length - 2];
                        String time = split[split.length - 1];
                        AndroidUtilities.runOnUIThread(() -> {
                            tvForgotPassword.setText(LocaleController.formatString("PassswordErrorText", R.string.PassswordErrorText, time));
                            tvForgotPassword.setTextColor(0xFFFE5548);
                            tvForgotPassword.setEnabled(false);
                            llPayPassword.setBackgroundResource(R.drawable.shape_pay_password_error_bg);
                            llPayPassword.setDividerDrawable(getParentActivity().getResources().getDrawable(R.drawable.shape_pay_password_error_divider));
                            for (TextView mTvPassword : mTvPasswords) {
                                mTvPassword.setTextColor(0xFFFE5548);
                            }
                        });
                        AndroidUtilities.runOnUIThread(() -> {
                            tvForgotPassword.setText(LocaleController.getString("PasswordRecovery", R.string.PasswordRecovery));
                            tvForgotPassword.setTextColor(0xFF268CFF);
                            tvForgotPassword.setEnabled(true);

                            llPayPassword.setBackgroundResource(R.drawable.shape_pay_password_bg);
                            llPayPassword.setDividerDrawable(getParentActivity().getResources().getDrawable(R.drawable.shape_pay_password_divider));

                            for (TextView mTvPassword : mTvPasswords) {
                                mTvPassword.setText(null);
                                mTvPassword.setTextColor(0xFF000000);
                                notEmptyTvCount = 0;
                            }
                        }, 2500);
                    } else if ("NOT_SUFFICIENT_FUNDS".equals(error.text)) {
                        AndroidUtilities.runOnUIThread(() -> {
                            dismissCurrentDialog();
                            WalletDialog walletDialog = WalletDialogUtil.showWalletDialog(
                                    RedpktSendActivity.this,
                                    "",
                                    LocaleController.getString("BalanceIsNotEnough", R.string.BalanceIsNotEnough),
                                    LocaleController.getString(R.string.ChangeHotCoinCount),
                                    LocaleController.getString(R.string.ChargeAmount),
                                    (dialogInterface, i) -> {
                                        etRedPacketAmount.requestFocus();
                                        etRedPacketAmount.setSelection(etRedPacketAmount.getText().length());
                                        AndroidUtilities.runOnUIThread(() -> AndroidUtilities.showKeyboard(etRedPacketAmount), 300);
                                    },
                                    (dialogInterface, i) -> {
//                                        presentFragment(new RechargeActivityEdtion2());
                                    },
                                    null
                            );
                        });
                    } else if ("ACCOUNT_HAS_BEEN_FROZEN_CODE".equals(error.text) || "PAY_PASSWORD_MAX_ACCOUNT_FROZEN".equals(error.text)) {
                        dismissCurrentDialog();
                        WalletDialogUtil.showWalletDialog(
                                RedpktSendActivity.this,
                                "",
                                WalletErrorUtil.getErrorDescription(error.text),
                                LocaleController.getString("Confirm", R.string.Confirm),
                                LocaleController.getString("ContactCustomerService", R.string.ContactCustomerService),
                                null,
                                (dialogInterface, i) -> presentFragment(new AboutAppActivity()),
                                null
                        );
                    } else if ("MUTUALCONTACTNEED".equals(error.text)) {
                        AndroidUtilities.runOnUIThread(() -> {
                            dismissCurrentDialog();
                            WalletDialogUtil.showWalletDialog(
                                    RedpktSendActivity.this,
                                    "",
                                    LocaleController.getString("AddContactsTip", R.string.AddContactsTip),
                                    LocaleController.getString("GoVerify", R.string.GoVerify),
                                    LocaleController.getString("Confirm", R.string.Confirm),
                                    (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> presentFragment(new AddContactsInfoActivity(null, targetUser))),
                                    null,
                                    null
                            );
                        });
                    } else if (error.text.contains("EXCEED_RED_PACKET_ONCE_MAX_MONEY")) {
                        //单个红包金额超过上限
                        dismissCurrentDialog();
                        WalletDialogUtil.showSingleBtnWalletDialog(
                                RedpktSendActivity.this,
                                WalletErrorUtil.getErrorDescription(error.text),
                                LocaleController.getString("Confirm", R.string.Confirm),
                                false,
                                (dialogInterface, i) -> etRedPacketAmount.setText(""),
                                null
                        );
                    } else {
                        AndroidUtilities.runOnUIThread(() -> {
                            dismissCurrentDialog();
                            WalletDialogUtil.showConfirmBtnWalletDialog(RedpktSendActivity.this, WalletErrorUtil.getErrorDescription(error.text));
                        });
                    }
                    return;
                }
                if (response instanceof TLRPC.Updates) {
                    TLRPC.Updates updates = (TLRPC.Updates) response;
                    getMessagesController().processUpdates(updates, false);
                    finishFragment();
                }
            });
        });

        progressView.setOnCancelListener(dialog -> getConnectionsManager().cancelRequest(reqId, true));
        try {
            progressView.show();
            progressView.setLoadingText(LocaleController.getString(R.string.Sending));
        } catch (Exception e) {
            FileLog.e(e);
        }
    }


    /**
     * 获取钱包的账户信息
     */
    @SuppressLint("SetTextI18n")
    private void getAccountInfo() {
        progressView = new XAlertDialog(getParentActivity(), 5);
        TLRPCWallet.TL_getPaymentAccountInfo req = new TLRPCWallet.TL_getPaymentAccountInfo();
        reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                progressView.dismiss();
                WalletDialogUtil.showConfirmBtnWalletDialog(
                        RedpktSendActivity.this,
                        WalletErrorUtil.getErrorDescription(LocaleController.formatString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater), error.text),
                        true,
                        (DialogInterface.OnDismissListener) dialog -> finish());
            } else {
                progressView.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentAccountInfoNotExist) {
                    WalletDialogUtil.showWalletDialog(
                            RedpktSendActivity.this,
                            "",
                            LocaleController.formatString("AccountInfoNotCompleted", R.string.AccountInfoNotCompleted, LocaleController.getString(R.string.SendRedPackets), LocaleController.getString(R.string.SendRedPackets)),
                            LocaleController.getString("Close", R.string.Close),
                            LocaleController.getString("GoToWalletCenter", R.string.GoToWalletCenter),
                            (dialogInterface, i) -> finish(),
                            (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> {
//                                presentFragment(new WalletMainActivity());
                            }),
                            dialog -> finish()
                    );
                } else {
                    TLApiModel<WalletAccountInfo> model = TLJsonResolve.parse(response, WalletAccountInfo.class);
                    if (model.isSuccess()) {
                        accountInfo = model.model;
                        WalletConfigBean.setWalletAccountInfo(accountInfo);
                        WalletConfigBean.setConfigValue(model.model.getRiskList());
                        /*if (accountInfo.isLocked()) {
                            WalletDialogUtil.showWalletDialog(
                                    RedpktSendActivity.this,
                                    null,
                                    LocaleController.getString("AccountLockedText", R.string.AccountLockedText),
                                    LocaleController.getString("ForgotPassword", R.string.ForgotPassword),
                                    LocaleController.getString("Confirm", R.string.Confirm),
                                    v -> finish(),
                                    v -> AndroidUtilities.runOnUIThread(() -> presentFragment(new FindBackPasswordActivity())),
                                    dialog -> finish()
                            );
                            return;
                        }*/
                        if (!accountInfo.hasNormalAuth()) {
                            WalletDialogUtil.showWalletDialog(
                                    RedpktSendActivity.this,
                                    "",
                                    LocaleController.getString("BasicAuthNor", R.string.BasicAuthNor),
                                    LocaleController.getString("Close", R.string.Close),
                                    LocaleController.getString("GoToAuth", R.string.GoToAuth),
                                    null,
                                    (dialogInterface, i) -> {
//                                        presentFragment(new AddBankCardStepOneEnterHoldUserNameActivity(this));
                                    },
                                    null
                            );
                            return;
                        }

                        if (!accountInfo.hasBindBank()) {
                            // 未绑定银行卡
                            WalletDialogUtil.showWalletDialog(
                                    RedpktSendActivity.this,
                                    "",
                                    LocaleController.getString("BankBindNor", R.string.BankBindNor),
                                    LocaleController.getString("Close", R.string.Close),
                                    LocaleController.getString("GoToBind", R.string.GoToBind),
                                    (dialogInterface, i) -> finish(),
                                    (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> {
//                                        presentFragment(new AddBankCardStepOneEnterHoldUserNameActivity(this));
                                    }),
                                    dialog -> finish()
                            );
                            return;
                        }

                        if (!accountInfo.hasPaypassword()) {
                            // 未设置支付密码
                            WalletDialogUtil.showWalletDialog(
                                    RedpktSendActivity.this,
                                    "",
                                    LocaleController.getString("PayPasswordNor", R.string.PayPasswordNor),
                                    LocaleController.getString("Close", R.string.Close),
                                    LocaleController.getString("redpacket_goto_set", R.string.redpacket_goto_set),
                                    (dialogInterface, i) -> finish(),
                                    (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> {
//                                        presentFragment(new PayPasswordStepOneEnterUserInfoActivity(TYPE_PAY_PASSWORD_SET, this));
                                    }),
                                    dialog -> finish()
                            );
                            return;
                        }

                        inited = true;
                    } else {
                        WalletDialogUtil.showConfirmBtnWalletDialog(
                                RedpktSendActivity.this,
                                WalletErrorUtil.getErrorDescription(LocaleController.formatString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater), model.message),
                                true,
                                (DialogInterface.OnDismissListener) dialog -> finish());
                    }
                }
            }
        });
        progressView.setOnCancelListener(dialog -> {
            getConnectionsManager().cancelRequest(reqId, true);
            finish();
        });
        try {
            progressView.show();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    /**
     * 联系客服
     *
     * @param fragment
     */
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
            final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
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

    private void finish() {
        AndroidUtilities.runOnUIThread(this::finishFragment);
    }

    private class MyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return mNumbers.size();
        }

        @Override
        public Integer getItem(int position) {
            return mNumbers.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = View.inflate(mContext, R.layout.item_password_number, null);
                holder = new ViewHolder();
                holder.tvNumber = convertView.findViewById(R.id.btn_number);
                holder.ivDelete = convertView.findViewById(R.id.iv_delete);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }
            if (position < 9 || position == 10) {
                holder.tvNumber.setText(String.valueOf(mNumbers.get(position)));
                holder.tvNumber.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
            } else if (position == 9) {
                holder.tvNumber.setVisibility(View.INVISIBLE);
            } else if (position == 11) {
                holder.tvNumber.setVisibility(View.INVISIBLE);
                holder.ivDelete.setVisibility(View.VISIBLE);
            }
            return convertView;
        }
    }

    class ViewHolder {
        TextView tvNumber;
        ImageView ivDelete;
    }

}
