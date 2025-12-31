package im.rightkinghts.ui.hui.transfer;

import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.SpanUtils;
import com.google.gson.Gson;

import java.math.BigDecimal;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.javaBean.hongbao.UnifyBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.tgnet.ParamsUtil;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCRedpacket;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.transfer.bean.TransferOperation;
import im.rightkinghts.ui.hui.transfer.bean.TransferResponse;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.number.NumberUtil;
import im.rightkinghts.ui.utils.number.StringUtils;

/**
 * Copyright (C), 2019
 * <p>
 * author : J
 * date: 2019/12/3 16:54
 * description: 转账界面 具体状态查看{@link TransferResponse.Status}
 */
public class TransferStatusActivity extends BaseFragment {

    @BindView(R.id.ivTransferStateImg)
    ImageView ivTransferStateImg;
    @BindView(R.id.tvTransferStateText)
    TextView tvTransferStateText;
    @BindView(R.id.tvTransferAmount)
    MryTextView tvTransferAmount;
    @BindView(R.id.tvHongbaoType)
    TextView tvHongbaoType;
    @BindView(R.id.btnTransferStateButton)
    MryRoundButton btnTransferStateButton;
    @BindView(R.id.tvWallet)
    TextView tvWallet;
    @BindView(R.id.tvRefuseTransfer)
    TextView tvRefuseTransfer;
    @BindView(R.id.llTransferAboutLayout)
    LinearLayout llTransferAboutLayout;
    @BindView(R.id.tvTransferTime)
    TextView tvTransferTime;
    @BindView(R.id.tvActionTime)
    TextView tvActionTime;
    @BindView(R.id.tvRemarks)
    TextView tvRemarks;

    private TLRPC.User targetUser;
    private TLRPC.Message message;
    private TransferResponse transResponse;

    private String total;
    private int mTokenReq;
    private boolean isSender;
    private boolean complete;

    public void setMessage(TLRPC.Message message) {
        this.message = message;
    }

    public void setTargetUser(TLRPC.User user) {
        targetUser = user;
    }

    public void setSender(boolean sender) {
        isSender = sender;
    }

    public void setTransResponse(TransferResponse transResponse) {
        setTransResponse(transResponse, false);
    }

    public void setTransResponse(TransferResponse transResponse, boolean complete) {
        this.transResponse = transResponse;
        this.complete = complete;
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_transfer_status_layout, null, false);
        actionBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        useButterKnife();
        initActionBar();
        initView();
        initState();
        updateViews();
        return fragmentView;
    }

    private void initActionBar() {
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

    private void initView() {
        tvTransferAmount.setBold();
        tvRefuseTransfer.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        tvTransferTime.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        tvActionTime.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        btnTransferStateButton.setPrimaryRoundFillStyle(AndroidUtilities.dp(25));
        btnTransferStateButton.setBackgroundColor(0xff3BBCFF);
        btnTransferStateButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
    }

    private void initState() {
        if (transResponse == null && message != null && message.media instanceof TLRPCRedpacket.CL_messagesRpkTransferMedia) {
            TLApiModel<TransferResponse> parse = TLJsonResolve.parse(((TLRPCRedpacket.CL_messagesRpkTransferMedia) message.media).data, TransferResponse.class);
            transResponse = parse.model;
        }
        if (transResponse == null || targetUser == null) return;

        isSender = transResponse.getInitiatorUserIdInt() == getUserConfig().getClientUserId();
        if (NumberUtil.isNumber(transResponse.getTotalFee())) {
            BigDecimal bitTotal = new BigDecimal(transResponse.getTotalFee());
            total = DataTools.format2Decimals(bitTotal.divide(new BigDecimal("100")).toString());
        }
        if (!isSender && NumberUtil.isNumber(transResponse.getInitiatorUserId())) {
            targetUser = getMessagesController().getUser(Integer.parseInt(transResponse.getInitiatorUserId()));
        } else if (NumberUtil.isNumber(transResponse.getRecipientUserId())) {
            targetUser = getMessagesController().getUser(Integer.parseInt(transResponse.getRecipientUserId()));
        }
        tvTransferAmount.setText(total);
        tvHongbaoType.setText(LocaleController.getString(R.string.UnitCNY));
    }

    private void updateViews() {
        if (transResponse == null) return;

        TransferResponse.Status state = transResponse.getState();

        if (!TextUtils.isEmpty(transResponse.getRemarks())) {
            tvRemarks.setText(transResponse.getRemarks());
            tvRemarks.setVisibility(View.VISIBLE);
        } else {
            tvRemarks.setVisibility(View.GONE);
        }
        //支付完成，等待收款
        if (state == TransferResponse.Status.NONE || complete) {
            ivTransferStateImg.setImageResource(R.mipmap.transfer_success_icon);
            btnTransferStateButton.setVisibility(View.VISIBLE);
            btnTransferStateButton.setText(LocaleController.getString("Done", R.string.Done));
            tvTransferStateText.setText(LocaleController.formatString("PayCompleate", R.string.PayCompleate, UserObject.getName(targetUser, 10)));
            tvRefuseTransfer.setVisibility(View.GONE);
            tvRefuseTransfer.setText(LocaleController.getString("RefundWhenNotReceiveMoneyInOneDay", R.string.RefundWhenNotReceiveMoneyInOneDay));
            tvActionTime.setVisibility(View.GONE);
            //tvTransferTime.setText(LocaleController.formatString("TransferTimeWithColon", R.string.TransferTimeWithColon, transResponse.getCreateTimeFormat()));
        } else if (state == TransferResponse.Status.WAITING) {
            //等待接收
            ivTransferStateImg.setImageResource(R.mipmap.transfer_waiting_icon);
            tvActionTime.setVisibility(View.GONE);
            String text;
            if (isSender) {
                text = LocaleController.formatString("WaitingToReceiveMoney", R.string.WaitingToReceiveMoney, UserObject.getName(targetUser, 10));
                btnTransferStateButton.setVisibility(View.GONE);
                tvRefuseTransfer.setText(LocaleController.getString("RefundWhenNotReceiveMoneyInOneDay", R.string.RefundWhenNotReceiveMoneyInOneDay));
                tvRefuseTransfer.setVisibility(View.VISIBLE);
                tvTransferTime.setText(LocaleController.formatString("TransferTimeWithColon", R.string.TransferTimeWithColon, transResponse.getCreateTimeFormat()));

            } else {
                text = LocaleController.getString("WaitReceiveTransferMonney", R.string.WaitReceiveTransferMonney);
                btnTransferStateButton.setVisibility(View.VISIBLE);
                SpanUtils.with(tvRefuseTransfer)
                        .append(LocaleController.getString("RefundWhenNotConfirmInOneDay", R.string.RefundWhenNotConfirmInOneDay))
                        .setForegroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3))
                        .append(LocaleController.getString("TransferRefundNow", R.string.TransferRefundNow))
                        .setClickSpan(new ClickableSpan() {
                            @Override
                            public void onClick(@NonNull View widget) {
                                showRefuseDialog();
                            }

                            @Override
                            public void updateDrawState(@NonNull TextPaint ds) {
                                super.updateDrawState(ds);
                                ds.setUnderlineText(false);
                                ds.setColor(Color.parseColor("#ff268CFF"));
                            }
                        })
                        .setForegroundColor(Color.parseColor("#ff268CFF"))
                        .create();
                tvTransferTime.setText(LocaleController.formatString("TransferTimeWithColon", R.string.TransferTimeWithColon, transResponse.getCreateTimeFormat()));
            }
            tvRefuseTransfer.setVisibility(View.VISIBLE);
            tvTransferStateText.setText(text);
            btnTransferStateButton.setText(LocaleController.getString("ConfirmReceiptMoney", R.string.ConfirmReceiptMoney));
        } else if (state == TransferResponse.Status.RECEIVED) {
            //已接收
            btnTransferStateButton.setVisibility(View.GONE);
            tvRefuseTransfer.setVisibility(View.GONE);
            ivTransferStateImg.setImageResource(R.mipmap.transfer_success_icon);
            tvTransferStateText.setText(LocaleController.getString("ReceivableMoney", R.string.ReceivableMoney));
            if (!isSender) {
                tvWallet.setVisibility(View.VISIBLE);
//                 SpanUtils.with(tvWallet)
//                         .append("可在")
//                         .setForegroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
//                         .append(LocaleController.getString("Wallet", R.string.Wallet))
//                         .setClickSpan(new ClickableSpan() {
//                             @Override
//                             public void onClick(@NonNull View widget) {
// //                                presentFragment(new WalletMainActivity(), true);
//                             }
//
//                             @Override
//                             public void updateDrawState(@NonNull TextPaint ds) {
//                                 super.updateDrawState(ds);
//                                 ds.setUnderlineText(false);
//                                 ds.setColor(Color.parseColor("#ff007aff"));
//                             }
//                         })
//                         .setForegroundColor(Color.parseColor("#ff007aff"))
//                         .append(LocaleController.getString(R.string.SeeDetails))
//                         .create();

                tvWallet.setText(Html.fromHtml(LocaleController.getString(R.string.ViewWalletBalance)));



            }
            tvTransferTime.setText(LocaleController.formatString("TransferTimeWithColon", R.string.TransferTimeWithColon, transResponse.getCreateTimeFormat()));
            tvTransferTime.setVisibility(View.VISIBLE);
            if (transResponse.getCollectTimeFormat() != null) {
                tvActionTime.setVisibility(View.VISIBLE);
                tvActionTime.setText(LocaleController.formatString("TransferReceivedTimeWithColon", R.string.TransferReceivedTimeWithColon, transResponse.getCollectTimeFormat()));
            } else {
                tvActionTime.setVisibility(View.GONE);
            }
        } else if (state == TransferResponse.Status.REFUSED || state == TransferResponse.Status.TIMEOUT) {
            //退还 超时
            btnTransferStateButton.setVisibility(View.GONE);
            tvRefuseTransfer.setVisibility(View.GONE);
            ivTransferStateImg.setImageResource(R.mipmap.transfer_back_icon);
            String text;
            if (isSender) {
                text = LocaleController.formatString("TransferRefundByOtherSide", R.string.TransferRefundByOtherSide, UserObject.getName(targetUser, 10));
            } else {
                if (state == TransferResponse.Status.REFUSED) {
                    text = LocaleController.getString(R.string.YouHaveRefused);
                } else {
                    text = LocaleController.getString("TransferRefunded", R.string.TransferRefunded);
                }
            }
            tvTransferStateText.setText(text);

            if (isSender) {
                tvWallet.setVisibility(View.VISIBLE);
                SpanUtils.with(tvWallet)
                        .append(LocaleController.getString("TransferRefundedWithComm", R.string.TransferRefundedWithComm))
                        .setForegroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                        .append(LocaleController.getString("Wallet", R.string.Wallet))
                        .setClickSpan(new ClickableSpan() {
                            @Override
                            public void onClick(@NonNull View widget) {
//                                presentFragment(new WalletMainActivity(), true);
                            }

                            @Override
                            public void updateDrawState(@NonNull TextPaint ds) {
                                super.updateDrawState(ds);
                                ds.setUnderlineText(false);
                                ds.setColor(Color.parseColor("#fffe5548"));
                            }
                        })
                        .setForegroundColor(Color.parseColor("#fffe5548"))
                        .create();
            } else {
                tvWallet.setVisibility(View.GONE);
            }

            tvTransferTime.setText(LocaleController.formatString("TransferTimeWithColon", R.string.TransferTimeWithColon, transResponse.getCreateTimeFormat()));
            tvTransferTime.setVisibility(View.VISIBLE);
            if (transResponse.getCancelTimeFormat() != null) {
                tvActionTime.setVisibility(View.VISIBLE);
                tvActionTime.setText(LocaleController.formatString("TransferRefundedTimeWithColon", R.string.TransferRefundedTimeWithColon, transResponse.getCancelTimeFormat()));
            } else {
                tvActionTime.setVisibility(View.GONE);
            }
            btnTransferStateButton.setVisibility(View.GONE);
        }
    }

    /**
     * 收款
     */
    private void receiveTransfer() {
        if (message == null || transResponse == null) return;
        btnTransferStateButton.setEnabled(false);

        TLRPCRedpacket.CL_messages_rpkTransferReceive transferReceive = new TLRPCRedpacket.CL_messages_rpkTransferReceive();
        transferReceive.trans = 1;
        transferReceive.peer = getMessagesController().getInputPeer(transResponse.getInitiatorUserIdInt());
        transferReceive.id = message.id;
        transferReceive.flags = 2;

        TransferOperation receiveTransfer = new TransferOperation(
                transResponse.getSerialCode(),
                transResponse.getRecipientUserId(),
                StringUtils.getNonceStr(getConnectionsManager().getCurrentTime()),
                UnifyBean.BUSINESS_KEY_TRANSFER_RECEIVE,
                UnifyBean.API_VERSION);

        TLRPC.TL_dataJSON dataJSON = new TLRPC.TL_dataJSON();
        dataJSON.data = new Gson().toJson(receiveTransfer);
        transferReceive.data = dataJSON;
        XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        getConnectionsManager().bindRequestToGuid(mTokenReq = getConnectionsManager().sendRequest(transferReceive, (response, error) -> {
            progressDialog.dismiss();
            if (error != null) {
                if ("REPEATED_REQUESTS".equals(error.text)) {
                    WalletDialogUtil.showSingleBtnWalletDialog(
                            TransferStatusActivity.this,
                            LocaleController.getString("OtherDeviceDoSame", R.string.OtherDeviceSureTransfer),
                            LocaleController.getString("Back", R.string.Back),
                            false,
                            (dialogInterface, i) -> AndroidUtilities.runOnUIThread(this::finishFragment));
                } else {
                    WalletErrorUtil.parseErrorDialog(TransferStatusActivity.this, error.text, false, LocaleController.getString("Back", R.string.Back), (dialogInterface, i) -> AndroidUtilities.runOnUIThread(this::finishFragment));
                }
                AndroidUtilities.runOnUIThread(() -> btnTransferStateButton.setEnabled(true));
                return;
            }
            if (response instanceof TLRPC.Updates) {
                TLRPC.Updates updates = (TLRPC.Updates) response;
                for (TLRPC.Update u : updates.updates) {
                    if (u instanceof TLRPCRedpacket.CL_updateRpkTransfer) {
                        TLApiModel<TransferResponse> parseResponse = TLJsonResolve.parse(((TLRPCRedpacket.CL_updateRpkTransfer) u).data, TransferResponse.class);
                        if (!parseResponse.isSuccess()) {
                            // 当出错时，可能出现领取过期转账的原因
                            if ("EXCLUSIVE_PLEASE_BIND_FIRST_BANKINFO".equals(parseResponse.message)) {
                                WalletDialogUtil.showWalletDialog(
                                        TransferStatusActivity.this,
                                        null,
                                        LocaleController.getString(R.string.BankBindNorRecv),
                                        LocaleController.getString("Close", R.string.Close),
                                        LocaleController.getString("GoToBind", R.string.GoToBind),
                                        null,
                                        (dialogInterface, i) -> {
//                                            presentFragment(new AddBankCardStepOneEnterHoldUserNameActivity());
                                        },
                                        null
                                );
                                return;
                            } else if ("THE_TRANSFER_IS_NOT_AVAILABLE".equals(parseResponse.message) || "THE_TRANSFER_HAS_BEEN_CANCELLED".equals(parseResponse.message)) {
                                WalletErrorUtil.parseErrorDialog(TransferStatusActivity.this, parseResponse.message, false, LocaleController.getString("Back", R.string.Back), (dialogInterface, i) -> AndroidUtilities.runOnUIThread(this::finishFragment));
                                return;
                            } else if ("TRANSFER_COMPLETED_ERROR_CODE".equals(parseResponse.message)) {
                                transResponse = parseResponse.model;
                                MessagesController.getInstance(currentAccount).processUpdates(updates, false);
                                AndroidUtilities.runOnUIThread(this::updateViews);
                                break;
                            } else if ("REPEATED_REQUESTS".equals(parseResponse.message)) {
                                WalletDialogUtil.showSingleBtnWalletDialog(
                                        TransferStatusActivity.this,
                                        LocaleController.getString("OtherDeviceDoSame", R.string.OtherDeviceSureTransfer),
                                        LocaleController.getString("Back", R.string.Back),
                                        false,
                                        (dialogInterface, i) -> AndroidUtilities.runOnUIThread(this::finishFragment));
                            } else {
                                WalletErrorUtil.parseErrorDialog(TransferStatusActivity.this, parseResponse.message, false, LocaleController.getString("Back", R.string.Back), (dialogInterface, i) -> AndroidUtilities.runOnUIThread(this::finishFragment));
                                AndroidUtilities.runOnUIThread(() -> btnTransferStateButton.setEnabled(true));
                                return;
                            }
                        } else {
                            // 如果领取红包成功，直接更新消息和ui
                            transResponse = parseResponse.model;
                            MessagesController.getInstance(currentAccount).processUpdates(updates, false);
                            AndroidUtilities.runOnUIThread(this::updateViews);
                            break;
                        }
                    } else if (u instanceof TLRPC.TL_updateEditMessage) {
                        TLRPC.TL_updateEditMessage update = (TLRPC.TL_updateEditMessage) u;
                        if (update.message.media instanceof TLRPCRedpacket.CL_messagesRpkTransferMedia) {
                            TLRPCRedpacket.CL_messagesRpkTransferMedia media = (TLRPCRedpacket.CL_messagesRpkTransferMedia) update.message.media;
                            TLApiModel<TransferResponse> parseResponse = TLJsonResolve.parse(media.data, TransferResponse.class);
                            if ("THE_TRANSFER_IS_NOT_AVAILABLE".equals(parseResponse.message)) {
                                parseResponse.code = "0";
                                parseResponse.message = "SUCCESS_CODE";
                                media.data.data = ParamsUtil.toJson(parseResponse);
                                ((TLRPC.TL_updateEditMessage) u).message.media = media;
                                transResponse = parseResponse.model;
                                MessagesController.getInstance(currentAccount).processUpdates(updates, false);
                                AndroidUtilities.runOnUIThread(this::updateViews);
                            }
                        }
                    }
                }
            }
        }), classGuid);
        progressDialog.setOnCancelListener(dialog -> {
            getConnectionsManager().cancelRequest(mTokenReq, true);
            btnTransferStateButton.setEnabled(true);
        });
        try {
            progressDialog.show();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    /**
     * 退还
     */
    private void refuseTransfer() {
        if (message == null || transResponse == null) return;
        tvRefuseTransfer.setEnabled(false);

        TLRPCRedpacket.CL_messages_rpkTransferRefuse transferReceive = new TLRPCRedpacket.CL_messages_rpkTransferRefuse();
        transferReceive.trans = 1;
        transferReceive.peer = getMessagesController().getInputPeer(targetUser.id);
        transferReceive.id = message.id;
        transferReceive.flags = 2;

        TransferOperation refuseTransfer = new TransferOperation(
                transResponse.getSerialCode(),
                transResponse.getRecipientUserId(),
                StringUtils.getNonceStr(getConnectionsManager().getCurrentTime()),
                UnifyBean.BUSINESS_KEY_TRANSFER_REFUSE,
                UnifyBean.API_VERSION);

        TLRPC.TL_dataJSON dataJSON = new TLRPC.TL_dataJSON();
        dataJSON.data = new Gson().toJson(refuseTransfer);
        transferReceive.data = dataJSON;

        XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        getConnectionsManager().bindRequestToGuid(mTokenReq = getConnectionsManager().sendRequest(transferReceive, (response, error) -> {
            progressDialog.dismiss();
            if (error != null) {
                if ("TRANSFER_NON_CANCELLING_ERROR_CODE".equals(error.text)) {
                    ToastUtils.show(LocaleController.getString("HaveRecievedCantRefuse", R.string.HaveRecievedCantRefuse));
                } else if ("TRANSFER_CANCELLING_ERROR_CODE".equals(error.text)) {
                    ToastUtils.show(LocaleController.getString("HaveRefusedCantRefuse", R.string.HaveRefusedCantRefuse));
                } else if ("REPEATED_REQUESTS".equals(error.text)) {
                    WalletDialogUtil.showSingleBtnWalletDialog(
                            TransferStatusActivity.this,
                            LocaleController.getString(R.string.OtherDeviceDoRefuse),
                            LocaleController.getString("Back", R.string.Back),
                            false,
                            (dialogInterface, i) -> AndroidUtilities.runOnUIThread(this::finishFragment));
                } else {
                    ToastUtils.showFormat(R.string.TransferRefundMoneyFailed, error.text != null ? error.text : "");
                }
                AndroidUtilities.runOnUIThread(() -> tvRefuseTransfer.setEnabled(true));
                return;
            }
            if (response instanceof TLRPC.Updates) {
                TLRPC.Updates updates = (TLRPC.Updates) response;
                for (TLRPC.Update u : updates.updates) {
                    if (u instanceof TLRPCRedpacket.CL_updateRpkTransfer) {
                        TLApiModel<TransferResponse> parseResponse = TLJsonResolve.parse(((TLRPCRedpacket.CL_updateRpkTransfer) u).data, TransferResponse.class);
                        if (!parseResponse.isSuccess()) {
                            if ("REPEATED_REQUESTS".equals(parseResponse.message)) {
                                WalletDialogUtil.showSingleBtnWalletDialog(
                                        TransferStatusActivity.this,
                                        "您的其它设备正在进行退款!",
                                        LocaleController.getString("Back", R.string.Back),
                                        false,
                                        (dialogInterface, i) -> AndroidUtilities.runOnUIThread(this::finishFragment));
                            } else {
                                ToastUtils.showFormat(R.string.TransferRefundMoneyFailed, parseResponse.message != null ? parseResponse.message : "");
                            }
                            AndroidUtilities.runOnUIThread(() -> tvRefuseTransfer.setEnabled(true));
                            return;
                        }
                        transResponse = parseResponse.model;
                        break;
                    }
                }
                MessagesController.getInstance(currentAccount).processUpdates(updates, false);
                AndroidUtilities.runOnUIThread(this::updateViews);
            }
        }), classGuid);
        progressDialog.setOnCancelListener(dialog -> {
            getConnectionsManager().cancelRequest(mTokenReq, true);
            tvRefuseTransfer.setEnabled(true);
        });
        try {
            progressDialog.show();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    /**
     * 退还转账
     */
    private void showRefuseDialog() {
        if (transResponse == null) return;
        TLRPC.User user = getMessagesController().getUser(transResponse.getInitiatorUserIdInt());
        String refuseText = "";
        if (user != null) {
            refuseText = LocaleController.formatString("TransferWhetherRefundTo", R.string.TransferWhetherRefundTo, UserObject.getName(user, 10));
        }
        WalletDialogUtil.showWalletDialog(
                TransferStatusActivity.this,
                "",
                refuseText,
                LocaleController.getString("Cancel", R.string.Cancel),
                LocaleController.getString("RefundTo", R.string.RefundTo),
                null,
                (dialogInterface, i) -> refuseTransfer(),
                null);
    }

    @OnClick({R.id.tvWallet, R.id.btnTransferStateButton})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tvWallet:
                break;
            case R.id.btnTransferStateButton:
                if (complete) {
                    finishFragment();
                } else {
                    receiveTransfer();
                }
                break;
        }
    }

}