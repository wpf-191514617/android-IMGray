package im.rightkinghts.ui.hui.transfer;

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
import android.widget.Button;
import android.widget.EditText;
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
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.SerializedData;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCRedpacket;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.adapter.EditInputFilter;
import im.rightkinghts.ui.hui.adapter.KeyboardAdapter;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;
import im.rightkinghts.ui.hui.mine.AboutAppActivity;
import im.rightkinghts.ui.hui.transfer.bean.TransferRequest;
import im.rightkinghts.ui.hui.transfer.bean.TransferResponse;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletConfigBean;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.utils.AesUtils;
import im.rightkinghts.ui.utils.number.NumberUtil;
import im.rightkinghts.ui.utils.number.StringUtils;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @date: 2019/12/3 16:54
 * @description: 发送转账界面
 */
public class TransferSendActivity extends BaseFragment {

    @BindView(R.id.bivTransferAvatar)
    BackupImageView bivTransferAvatar;
    @BindView(R.id.tvTransferName)
    TextView tvTransferName;
    @BindView(R.id.tvPromtText)
    TextView tvPromtText;
    @BindView(R.id.etTransferAmountView)
    EditText etTransferAmountView;
    @BindView(R.id.tvTransferHintView)
    TextView tvTransferHintView;
    @BindView(R.id.tvHongbaoUnit)
    TextView tvHongbaoUnit;
    @BindView(R.id.etTransferText)
    EditText etTransferText;
    @BindView(R.id.btnSendTransferView)
    Button btnSendTransferView;
    @BindView(R.id.tvTransferHintText)
    TextView tvTransferHintText;

    private List<Integer> mNumbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, -10, 0, -11));
    private XAlertDialog progressView;

    // 钱包信息
    private WalletAccountInfo accountInfo;
    // 接收用户
    private TLRPC.User targetUser;
    private Context mContext;

    private LinearLayout llPayPassword;
    private TextView[] mTvPasswords;
    private TextView tvForgotPassword;

    private int notEmptyTvCount;
    private int reqId = -1;

    public TransferSendActivity(Bundle args) {
        super(args);
    }

    public void setAccountInfo(WalletAccountInfo accountInfo) {
        this.accountInfo = accountInfo;
    }

    @Override
    public boolean onFragmentCreate() {
        if (arguments != null) {
            int userId = arguments.getInt("user_id", 0);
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
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_transfer_send_layout, null, false);
        useButterKnife();
        initActionBar();
        initView();
        return fragmentView;
    }

    /**
     * 初始化标题栏
     */
    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("Transfer", R.string.Transfer));
        actionBar.setCastShadows(false);
        actionBar.setBackgroundColor(0xFFFFFFFF);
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

    /**
     * 动态更改金额输入框的显示内容：
     * 默认显示当前账户的余额；
     *
     * @param result                和0.01的比较结果：  <0 -- 小于0.01
     * @param isMaxAmountSingleOnce 是否来自单次转账最大金额的风控值
     */
    @SuppressLint("SetTextI18n")
    private void updateEditLayout(int result, boolean isMaxAmountSingleOnce) {
        if (result < 0) {
            // 小于0.01 或者 大于风控中的单次最大转账金额
            tvPromtText.setVisibility(View.VISIBLE);
            etTransferAmountView.setTextColor(0xfffe5548);
            tvHongbaoUnit.setTextColor(0xfffe5548);
            if (isMaxAmountSingleOnce) {

                tvPromtText.setText(LocaleController.getString(R.string.SingleTransferAmoutCannotExceeds) + " " +
                        new DecimalFormat("#").format(WalletConfigBean.getInstance().getTransferMaxMoneySingleTime() / 100) +
                        LocaleController.getString(R.string.HotCoin));

            } else {
                tvPromtText.setText(LocaleController.getString(R.string.TransferAmountMin001) + LocaleController.getString(R.string.HotCoin));
            }
            return;
        }
        tvPromtText.setVisibility(View.GONE);
        etTransferAmountView.setTextColor(0xff000000);
        tvHongbaoUnit.setTextColor(0xff000000);
    }

    /**
     * 初始化UI显示
     */
    @SuppressLint("SetTextI18n")
    private void initView() {
        tvHongbaoUnit.setText(LocaleController.getString(R.string.UnitCNY));
        // 接收方信息显示
        if (targetUser != null) {
            AvatarDrawable avatarDrawable = new AvatarDrawable();
            avatarDrawable.setTextSize(AndroidUtilities.dp(16));
            avatarDrawable.setInfo(targetUser);
            bivTransferAvatar.setRoundRadius(AndroidUtilities.dp(7));
            bivTransferAvatar.getImageReceiver().setCurrentAccount(currentAccount);
            bivTransferAvatar.setImage(ImageLocation.getForUser(targetUser, false), "50_50", avatarDrawable, targetUser);
            tvTransferName.setText(UserObject.getName(targetUser));
        }

        btnSendTransferView.setEnabled(false);
        btnSendTransferView.setText(LocaleController.getString(R.string.ConfirmedTransfer));


        tvTransferHintText.setText(LocaleController.getString(R.string.TransferMessageTip));

        etTransferAmountView.setFilters(new InputFilter[]{new EditInputFilter()});
        etTransferAmountView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    BigDecimal amount = new BigDecimal(s.toString().trim());
                    int ret = amount.compareTo(new BigDecimal("0.01"));
                    boolean isMaxAmountSingleOnce = false;
                    //不为0表示成功获取到风控信息
                    if (WalletConfigBean.getInstance().getTransferMaxMoneySingleTime() != 0) {
                        if (amount.compareTo(new BigDecimal(WalletConfigBean.getInstance().getTransferMaxMoneySingleTime()).divide(new BigDecimal(100))) > 0) {
                            isMaxAmountSingleOnce = true;
                            ret = -1;
                        }
                    }
                    updateEditLayout(ret, isMaxAmountSingleOnce);
                    if (ret >= 0) {
                        btnSendTransferView.setEnabled(true);
                    } else {
                        btnSendTransferView.setEnabled(false);
                    }
                    tvTransferHintView.setVisibility(View.GONE);
                } else {
                    updateEditLayout(0, false);
                    btnSendTransferView.setEnabled(false);
                    tvTransferHintView.setVisibility(View.VISIBLE);
                    tvTransferHintView.setText(LocaleController.getString("Remain", R.string.friendscircle_publish_remain) + " " + NumberUtil.replacesSientificE(accountInfo.getCashAmount() / 100, "#0.00"));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        if (accountInfo != null) {
            tvTransferHintView.setVisibility(View.VISIBLE);
            tvTransferHintView.setText(LocaleController.getString("Remain", R.string.friendscircle_publish_remain)+ " " + NumberUtil.replacesSientificE(accountInfo.getCashAmount() / 100, "#0.00"));
        }
        etTransferText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        etTransferText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    tvTransferHintText.setVisibility(View.GONE);
                } else {
                    tvTransferHintText.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        btnSendTransferView.setOnClickListener(v -> {
            if (accountInfo == null) {
                return;
            }
            createPayAlert();
        });
    }

    /**
     * 创建密码支付对话框
     */
    @SuppressLint("SetTextI18n")
    private void createPayAlert() {
        BottomSheet.Builder builder = new BottomSheet.Builder(getParentActivity());
        builder.setApplyTopPadding(false);
        builder.setApplyBottomPadding(false);
        View sheet = LayoutInflater.from(getParentActivity()).inflate(R.layout.layout_hongbao_pay_pwd, null, false);
        builder.setCustomView(sheet);

        ImageView ivAlertClose = sheet.findViewById(R.id.ivAlertClose);
        ivAlertClose.setOnClickListener(v -> dismissCurrentDialog());

        TextView tvTitle = sheet.findViewById(R.id.tvTitle);
        if (targetUser != null) {
            tvTitle.setText(LocaleController.formatString("TransferToSomeone", R.string.TransferToSomeone, UserObject.getName(targetUser)));
        } else {
            tvTitle.setText(LocaleController.getString("Transfer", R.string.Transfer));
        }
        TextView tvShowMoneyView = sheet.findViewById(R.id.tvShowMoneyView);
        tvShowMoneyView.setTextColor(0xFFFE5548);
        tvShowMoneyView.setText(DataTools.format2Decimals(etTransferAmountView.getText().toString().trim()));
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

        spanTvBalance.append(NumberUtil.replacesSientificE(accountInfo.getCashAmount() / 100, "#0.00"));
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
        gvKeyboard.setAdapter(new KeyboardAdapter(mNumbers, getParentActivity()));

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
                    BigDecimal bigTotal = new BigDecimal(etTransferAmountView.getText().toString().trim());
                    int total = bigTotal.multiply(new BigDecimal("100")).intValue();
                    sendTransfer(UserObject.getName(targetUser), String.valueOf(total), encrypt);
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
     * 发送转账消息
     *
     * @param dest  转账对象的名字
     * @param total 转账的金额
     * @param pwd   密码
     */
    private void sendTransfer(String dest, String total, String pwd) {
        TLRPCRedpacket.CL_messages_sendRptTransfer req = new TLRPCRedpacket.CL_messages_sendRptTransfer();
        req.flags = 2;
        req.trans = 1;
        req.peer = getMessagesController().getInputPeer(targetUser.id);

        TransferRequest bean = new TransferRequest();
        bean.setOutTradeNo(StringUtils.getTradeNo(getUserConfig().clientUserId, getConnectionsManager().getCurrentTime()));
        bean.setNonceStr(StringUtils.getNonceStr(getConnectionsManager().getCurrentTime()));
        bean.setBody(LocaleController.formatString("TransferCreateToSomeone", R.string.TransferCreateToSomeone, dest));
        bean.setDetail("");
        bean.setAttach("");
        bean.setTotalFee(total);
        bean.setTradeType(UnifyBean.TRADE_TRANSF_TYPE);
        bean.setRemarks(TextUtils.isEmpty(etTransferText.getText()) ? "" : etTransferText.getText().toString().trim());
        bean.setInitiator(String.valueOf(getUserConfig().getClientUserId()));
        bean.setPayPassWord(pwd);
        bean.setBusinessKey(UnifyBean.BUSINESS_KEY_TRANSFER);
        bean.setVersion(UnifyBean.REDPACKET_TRANSFER_API_VERSION);
        bean.setRecipient(String.valueOf(targetUser.id));

        TLRPC.TL_dataJSON data = new TLRPC.TL_dataJSON();
        data.data = new Gson().toJson(bean);
        req.redPkg = data;
        req.random_id = getSendMessagesHelper().getNextRandomId();
        progressView = new XAlertDialog(getParentActivity(), 5);
        getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            progressView.dismiss();
            if (error != null) {
                if (error.text == null) {
                    error.text = "";
                }
                error.text = error.text.replace("\n", "");
                if (error.text.contains("ACCOUNT_PASSWORD_IN_MINUTES,ERROR_TIMES,WILL_BE_FROZEN")) {
                    // 密码输入错误，未冻结
                    String[] split = error.text.split("_");
                    String min = split[split.length - 2];
                    String time = split[split.length - 1];
                    AndroidUtilities.runOnUIThread(() -> {
                        tvForgotPassword.setText(LocaleController.formatString("PassswordErrorText", R.string.PassswordErrorText, time));
                        tvForgotPassword.setTextColor(0xFFD63B52);
                        tvForgotPassword.setEnabled(false);
                        llPayPassword.setBackgroundResource(R.drawable.shape_pay_password_error_bg);
                        llPayPassword.setDividerDrawable(getParentActivity().getResources().getDrawable(R.drawable.shape_pay_password_error_divider));
                        for (TextView mTvPassword : mTvPasswords) {
                            mTvPassword.setTextColor(0xFFD63B52);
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
                    // 余额不足
                    AndroidUtilities.runOnUIThread(() -> {
                        dismissCurrentDialog();
                        WalletDialogUtil.showWalletDialog(
                                TransferSendActivity.this,
                                "",
                                LocaleController.getString("BalanceIsNotEnough", R.string.BalanceIsNotEnough),
                                LocaleController.getString(R.string.ChangeHotCoinCount),
                                LocaleController.getString(R.string.ChargeAmount),
                                (dialogInterface, i) -> {
                                    etTransferAmountView.requestFocus();
                                    etTransferAmountView.setSelection(etTransferAmountView.getText().length());
                                    AndroidUtilities.runOnUIThread(() -> AndroidUtilities.showKeyboard(etTransferAmountView), 300);
                                },
                                (dialogInterface, i) -> {
                                    //                                    presentFragment(new RechargeActivityEdtion2());
                                },
                                null
                        );
                    });
                } else if ("ACCOUNT_HAS_BEEN_FROZEN_CODE".equals(error.text) || "PAY_PASSWORD_MAX_ACCOUNT_FROZEN".equals(error.text)) {
                    // 账户被冻结
                    AndroidUtilities.runOnUIThread(() -> {
                        dismissCurrentDialog();
                        WalletDialogUtil.showWalletDialog(
                                TransferSendActivity.this,
                                "",
                                WalletErrorUtil.getErrorDescription(error.text),
                                LocaleController.getString("Confirm", R.string.Confirm),
                                LocaleController.getString("ContactCustomerService", R.string.ContactCustomerService),
                                null,
                                (dialogInterface, i) -> presentFragment(new AboutAppActivity()),
                                null
                        );
                    });
                } else if ("MUTUALCONTACTNEED".equals(error.text)) {
                    AndroidUtilities.runOnUIThread(() -> {
                        dismissCurrentDialog();
                        WalletDialogUtil.showWalletDialog(
                                TransferSendActivity.this,
                                "",
                                LocaleController.getString("AddContactsTip", R.string.AddContactsTip),
                                LocaleController.getString("GoVerify", R.string.GoVerify),
                                LocaleController.getString("Confirm", R.string.Confirm),
                                (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> presentFragment(new AddContactsInfoActivity(null, targetUser))),
                                null,
                                null
                        );
                    });
                } else if (error.text.contains("EXCEED_TRANSFER_ONCE_MAX_MONEY")) {
                    //单次转账金额超过上限
                    dismissCurrentDialog();
                    WalletDialogUtil.showSingleBtnWalletDialog(
                            TransferSendActivity.this,
                            WalletErrorUtil.getErrorDescription(error.text),
                            LocaleController.getString("Confirm", R.string.Confirm),
                            true,
                            (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> {
                                etTransferAmountView.setText("");
                            }),
                            null
                    );
                } else {
                    AndroidUtilities.runOnUIThread(() -> {
                        dismissCurrentDialog();
                        WalletDialogUtil.showConfirmBtnWalletDialog(TransferSendActivity.this, WalletErrorUtil.getErrorDescription(error.text));
                    });
                }
                return;
            }

            if (response instanceof TLRPC.Updates) {
                TLRPC.Updates updates = (TLRPC.Updates) response;
                getMessagesController().processUpdates(updates, false);
                if (updates.updates != null) {
                    for (TLRPC.Update u : updates.updates) {
                        if (u instanceof TLRPCRedpacket.CL_updateRpkTransfer) {
                            TLApiModel<TransferResponse> parseResponse = TLJsonResolve.parse(((TLRPCRedpacket.CL_updateRpkTransfer) u).data,
                                    TransferResponse.class);
                            if (!parseResponse.isSuccess()) {
                                WalletErrorUtil.parseErrorToast(LocaleController.getString("TransferFailure", R.string.TransferFailure), parseResponse.message);
                                return;
                            }
                            AndroidUtilities.runOnUIThread(() -> {
                                dismissCurrentDialog();
                                //跳转到转账成功页面
                                TransferStatusActivity transferStatusActivity = new TransferStatusActivity();
                                transferStatusActivity.setTargetUser(targetUser);
                                transferStatusActivity.setTransResponse(parseResponse.model, true);
                                transferStatusActivity.setSender(true);
                                presentFragment(transferStatusActivity, true);
                            });
                            break;
                        }
                    }
                }
            }
        }), classGuid);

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
     * 最后版本中基本没得用
     */
    @SuppressLint("SetTextI18n")
    private void getAccountInfo() {
        progressView = new XAlertDialog(getParentActivity(), 5);
        TLRPCWallet.TL_getPaymentAccountInfo req = new TLRPCWallet.TL_getPaymentAccountInfo();
        getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                progressView.dismiss();
                WalletDialogUtil.showConfirmBtnWalletDialog(
                        TransferSendActivity.this,
                        BuildVars.RELEASE_VERSION ? LocaleController.getString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater)
                                : WalletErrorUtil.getErrorDescription(LocaleController.formatString("SystemIsBusyAndTryAgainLater",
                                R.string.SystemIsBusyAndTryAgainLater), error.text),
                        true,
                        (DialogInterface.OnDismissListener) dialog -> finish());
            } else {
                progressView.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentAccountInfoNotExist) {
                    // 未开通钱包账户
                    WalletDialogUtil.showWalletDialog(
                            TransferSendActivity.this,
                            "",
                            LocaleController.formatString("AccountInfoNotCompleted", R.string.AccountInfoNotCompleted, "转账", "转账"),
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
                        if (!accountInfo.hasNormalAuth()) {
                            WalletDialogUtil.showWalletDialog(
                                    TransferSendActivity.this,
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
                                    TransferSendActivity.this,
                                    null,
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
                                    TransferSendActivity.this,
                                    "",
                                    LocaleController.getString("PayPasswordNor", R.string.PayPasswordNor),
                                    LocaleController.getString("Close", R.string.Close),
                                    LocaleController.getString("redpacket_goto_set", R.string.redpacket_goto_set),
                                    (dialogInterface, i) -> finish(),
                                    (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> {
                                        //                                        presentFragment(new PayPasswordStepOneEnterUserInfoActivity
                                        //                                        (TYPE_PAY_PASSWORD_SET, this));
                                    }),
                                    dialog -> finish()
                            );
                            return;
                        }

                        AndroidUtilities.runOnUIThread(() -> {
                            tvTransferHintView.setVisibility(View.VISIBLE);
                            tvTransferHintView.setText(LocaleController.getString(R.string.friendscircle_publish_remain) + NumberUtil.replacesSientificE(accountInfo.getCashAmount() / 100, "#0.00"));
                            etTransferAmountView.setEnabled(true);
                        });
                    } else {
                        WalletDialogUtil.showConfirmBtnWalletDialog(
                                TransferSendActivity.this,
                                WalletErrorUtil.getErrorDescription(LocaleController.formatString("SystemIsBusyAndTryAgainLater",
                                        R.string.SystemIsBusyAndTryAgainLater), model.message),
                                true, (DialogInterface.OnDismissListener) dialog -> finish());
                    }
                }
            }
        }), classGuid);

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
}
