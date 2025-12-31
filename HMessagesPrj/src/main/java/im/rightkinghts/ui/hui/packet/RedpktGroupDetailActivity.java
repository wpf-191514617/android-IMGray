package im.rightkinghts.ui.hui.packet;

import android.content.Context;
import android.graphics.Color;
import android.text.Html;
import android.text.Layout;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;

import butterknife.BindView;
import im.rightkinghts.javaBean.hongbao.RedTransOperation;
import im.rightkinghts.javaBean.hongbao.UnifyBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.messenger.utils.TextTool;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCRedpacket;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.packet.bean.RedpacketBean;
import im.rightkinghts.ui.hui.packet.bean.RedpacketDetailRecord;
import im.rightkinghts.ui.hui.packet.bean.RedpacketDetailResponse;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.number.StringUtils;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 16:46
 * @description: 红包记录
 */
public class RedpktGroupDetailActivity extends BaseFragment {

    private final int rpt_record = 101;

    @BindView(R.id.rcy_rpk_history)
    RecyclerListView rcyRpkHistory;
    @BindView(R.id.tv_rpk_back_desc)
    TextView tvRpkBackDesc;
    private MryTextView rptView;

    private int headerRow = -1;
    private int headerSessionRow = -1;
    private int recordStart = -1;
    private int recordEnd = -1;
    private int rowCount = 0;

    private ArrayList<RedpacketDetailRecord> records;
    private ListAdapter listAdapter;

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_redpkg_group_state_layout, null, false);
        fragmentView.setBackgroundColor(0xffFAFAFA);
        useButterKnife();
        initActionBar();
        updateRows();
        initViews();
        return fragmentView;
    }

    @Override
    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        super.onTransitionAnimationEnd(isOpen, backward);
        if (isOpen) {
            getRecords();
        }
    }

    private void initActionBar() {
        actionBar.setAddToContainer(false);
        FrameLayout frameLayout = (FrameLayout) fragmentView;
        frameLayout.addView(actionBar);

        actionBar.setTitle(LocaleController.getString(R.string.DetailsOfRedPackets));
        actionBar.setTitleColor(Color.WHITE);
        actionBar.setItemsColor(Color.WHITE, false);
        actionBar.setBackgroundColor(Color.TRANSPARENT);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setCastShadows(false);

        actionBar.setBackButtonImage(R.mipmap.ic_back_white);
        actionBar.getBackButton().setOnClickListener(v -> finishFragment());
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == rpt_record) {
                    RedpktRecordsActivity recordsActivity = new RedpktRecordsActivity();
                    presentFragment(recordsActivity);
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        rptView = new MryTextView(getParentActivity());
        rptView.setMryText(R.string.RedPacketRecords);
        rptView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        rptView.setBold();
        rptView.setTextColor(0xffffffff);
        rptView.setGravity(Gravity.CENTER);
        menu.addItemView(rpt_record, rptView);

    }

    private TLRPC.Chat chat;
    private RedpacketBean bean;
    private boolean isRandom;

    public void setBean(RedpacketBean bean) {
        this.bean = bean;
        if (bean != null && bean.getGrantType() != null) {
            isRandom = "1".equals(bean.getGrantType());
        }
    }

    public void setChat(TLRPC.Chat chat) {
        this.chat = chat;
    }

    private int messageId;

    public void setMessageId(int mid) {
        this.messageId = mid;
    }

    private void updateRows() {
        headerRow = -1;
        headerSessionRow = -1;
        rowCount = 0;
        headerRow = rowCount++;
        headerSessionRow = rowCount++;
        if (records != null && records.size() > 0) {
            Log.d("bond", "size = " + records.size());
            rowCount += records.size();
        }
    }

    private void initViews() {
        rcyRpkHistory.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        listAdapter = new ListAdapter(getParentActivity());
        rcyRpkHistory.setAdapter(listAdapter);

        tvRpkBackDesc.setText(LocaleController.getString(R.string.RedPacketsWillReturnWhenNotReceivedIn24Hours));

    }

    private boolean isLoading;
    private boolean isLoaded;

    /**
     * 获取红包记录
     *
     *
     * @description：
     */
    private void getRecords() {
        if (isLoading) {
            return;
        }
        isLoading = true;
        TLRPCRedpacket.CL_message_rpkTransferCheck req = new TLRPCRedpacket.CL_message_rpkTransferCheck();
        req.trans = 0;
        if (chat != null) {
            int redType = bean.getRedTypeInt();
            if (redType == 0) {
                req.type = 2;
            } else if (redType == 1) {
                req.type = 1;
            } else if (redType == 2) {
                req.type = 3;
            }

            /*if ("0".equals(bean.getGrantType())) {
                req.type = 2;
            } else if ("1".equals(bean.getGrantType())) {
                req.type = 1;
            } else if ("2".equals(bean.getGrantType())) {
                req.type = 3;
            }*/
        } else {
            req.type = 0;
        }
        req.flags = 2;
        TLRPC.InputPeer inputPeer = new TLRPC.TL_inputPeerChannel();
        inputPeer.channel_id = chat.id;
        inputPeer.access_hash = chat.access_hash;
        req.peer = inputPeer;
        req.id = messageId;
        RedTransOperation detailBean = new RedTransOperation(
                bean.getSerialCode(),
                getUserConfig().clientUserId + "",
                chat == null ? "" : String.valueOf(chat.id),
                StringUtils.getNonceStr(getConnectionsManager().getCurrentTime()),
                UnifyBean.BUSINESS_KEY_REDPACKET_DETAIL,
                UnifyBean.API_VERSION);
        TLRPC.TL_dataJSON dataJSON = new TLRPC.TL_dataJSON();
        dataJSON.data = new Gson().toJson(detailBean);
        req.data = dataJSON;
        XAlertDialog progressView = new XAlertDialog(getParentActivity(), 5);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            AndroidUtilities.runOnUIThread(() -> progressView.dismiss());
            isLoading = false;
            if (error != null) {
                if (BuildVars.RELEASE_VERSION) {
                    WalletDialogUtil.showConfirmBtnWalletDialog(RedpktGroupDetailActivity.this, WalletErrorUtil.getErrorDescription(error.text));
                } else {
                    AlertsCreator.showSimpleToast(RedpktGroupDetailActivity.this, WalletErrorUtil.getErrorDescription(LocaleController.formatString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater), error.text));
                }
                return;
            }
            if (response instanceof TLRPC.TL_updates) {
                TLRPC.TL_updates updates = (TLRPC.TL_updates) response;
                for (TLRPC.Update update : updates.updates) {
                    if (update instanceof TLRPCRedpacket.CL_updateRpkTransfer) {
                        TLRPCRedpacket.CL_updateRpkTransfer rpkTransfer = (TLRPCRedpacket.CL_updateRpkTransfer) update;
                        TLApiModel<RedpacketDetailResponse> parse = TLJsonResolve.parse(rpkTransfer.data, RedpacketDetailResponse.class);
                        if (parse.isSuccess() || "20004".equals(parse.code) || "20013".equals(parse.code) || "20008".equals(parse.code)) {
                            RedpacketDetailResponse retBean = parse.model;
                            if (retBean != null) {
                                isLoaded = true;
                                bean = retBean.getRed();
                                records = retBean.getRecord();
                                groupsRecords(records);
                                updateRows();
                                AndroidUtilities.runOnUIThread(() -> listAdapter.notifyDataSetChanged());
                            }
                            return;
                        } else {
                            if (BuildVars.RELEASE_VERSION) {
                                WalletErrorUtil.parseErrorDialog(RedpktGroupDetailActivity.this, LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
                            } else {
                                WalletErrorUtil.parseErrorDialog(RedpktGroupDetailActivity.this, parse.code, parse.message);
                            }
                            return;
                        }
                    }
                }
            }
        });
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
        progressView.setOnCancelListener(hintDialog -> getConnectionsManager().cancelRequest(reqId, true));
        progressView.show();
    }

    private void groupsRecords(ArrayList<RedpacketDetailRecord> record) {
        if (record == null || record.size() <= 0) {
            return;
        }
        Collections.sort(record, (o1, o2) -> {
            if (o1.getCreatTimeLong() > o2.getCreatTimeLong()) {
                return 1;
            } else if (o1.getCreatTimeLong() < o2.getCreatTimeLong()) {
                return -1;
            }
            return 0;
        });
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        public ListAdapter(Context mContext) {
            this.mContext = mContext;
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            int itemViewType = holder.getItemViewType();
            return itemViewType == 2;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            if (viewType == 0){
                view = LayoutInflater.from(mContext).inflate(R.layout.item_redpkg_state_header_layout, null);
                view.setBackgroundColor(0xffffffff);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }else {
                if (viewType == 1){
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_red_packet_group_info_layout, null);
                    view.setBackgroundColor(0xffffffff);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT,BuildVars.IS_SHOW_RED_PACKET_AMOUNT? AndroidUtilities.dp(70): AndroidUtilities.dp(0)));
                }else {
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_red_packet_records, null);
                    view.setBackgroundColor(0xffffffff);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(72)));
                }
            }

//            switch (viewType) {
//                case 0:
//                    view = LayoutInflater.from(mContext).inflate(R.layout.item_redpkg_state_header_layout, null);
//                    view.setBackgroundColor(0xffffffff);
//                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
//                    break;
//                case 1:
//                    /*view = new TextView(mContext);
//                    view.setBackgroundColor(0xfffafafa);
//                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(48)));*/
//
//                    view = LayoutInflater.from(mContext).inflate(R.layout.item_red_packet_group_info_layout, null);
//                    view.setBackgroundColor(0xffffffff);
//                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(70)));
//
//                    break;
//                default:
//                    view = LayoutInflater.from(mContext).inflate(R.layout.item_red_packet_records, null);
//                    view.setBackgroundColor(0xffffffff);
//                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(72)));
//                    break;
//            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow) {
                return 0;
            } else if (position == headerSessionRow) {
                return 1;
            }
            return 2;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            switch (position) {
                case 0: {
                    BackupImageView ivRptAvatar = holder.itemView.findViewById(R.id.ivRptAvatar);
                    BackupImageView zsAvatar = holder.itemView.findViewById(R.id.zsAvatar);
                    LinearLayout zsLayout = holder.itemView.findViewById(R.id.zsLayout);
                    TextView zsText = holder.itemView.findViewById(R.id.zsText);
                    TextView tvRptName = holder.itemView.findViewById(R.id.tvRptName);
                    TextView tvRptGreet = holder.itemView.findViewById(R.id.tvRptGreet);
                    TextView tvReceivedCount = holder.itemView.findViewById(R.id.tvReceivedCount);
                    TextView tvReceivedPromt = holder.itemView.findViewById(R.id.tvReceivedPromt);
                    ImageView ivHotCoinLogo = holder.itemView.findViewById(R.id.ivHotCoinLogo);
                    TLRPC.User sender = getMessagesController().getUser(Integer.parseInt(bean.getInitiatorUserId()));
                    if (sender != null) {
                        AvatarDrawable avatarDrawable = new AvatarDrawable();
                        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                        avatarDrawable.setInfo(sender);
                        ivRptAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
                        ivRptAvatar.getImageReceiver().setCurrentAccount(currentAccount);
                        ivRptAvatar.setImage(ImageLocation.getForUser(sender, false), "50_50", avatarDrawable, sender);
                        tvRptName.setText(UserObject.getName(sender, 16));

                        int redType = bean.getRedTypeInt();

                        if (redType == 2 && (sender.id == getUserConfig().getCurrentUser().id || (sender.id != getUserConfig().getCurrentUser().id && bean.getRecipientUserIdInt() != getUserConfig().getCurrentUser().id))) {
                            TLRPC.User recvUser = getMessagesController().getUser(bean.getRecipientUserIdInt());
                            if (recvUser != null) {
                                zsLayout.setVisibility(View.VISIBLE);
                                AvatarDrawable recvDrawable = new AvatarDrawable();
                                recvDrawable.setTextSize(AndroidUtilities.dp(16));
                                recvDrawable.setInfo(sender);
                                zsAvatar.setRoundRadius(AndroidUtilities.dp(3f));
                                zsAvatar.getImageReceiver().setCurrentAccount(currentAccount);
                                zsAvatar.setImage(ImageLocation.getForUser(recvUser, false), "50_50", recvDrawable, recvUser);
                                zsText.setText(UserObject.getName(recvUser, 10)  + LocaleController.getString("Exclusive", R.string.Exclusive));
                            }
                        }

                    }

                    if (bean.getRemarks() != null && !TextUtils.isEmpty(bean.getRemarks())) {
                        tvRptGreet.setText(bean.getRemarks());
                        tvRptGreet.setTextColor(0xFFFFFFFF);
                    } else {
                        tvRptGreet.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
                        tvRptGreet.setTextColor(0xFFFFFFFF);
                    }

                    // tvRptGreet.setText(bean.getRemarks());

                    if (bean.getIsReceived() == 0 || (isLoading || !isLoaded)) {
                        tvReceivedCount.setVisibility(View.GONE);
                        tvReceivedPromt.setVisibility(View.GONE);
                        ivHotCoinLogo.setVisibility(View.GONE);
                    } else {
                        tvReceivedCount.setVisibility(View.VISIBLE);
                        tvReceivedPromt.setVisibility(View.VISIBLE);
                        ivHotCoinLogo.setVisibility(View.VISIBLE);
                        BigDecimal bigDecimal = new BigDecimal(String.valueOf(bean.getMoney()));
                        TextTool.Builder textBuilder = TextTool.getBuilder("")
                                .setContext(getParentActivity())
                                .setBold().setAlign(Layout.Alignment.ALIGN_CENTER)
                                .append(DataTools.format2Decimals(bigDecimal.divide(new BigDecimal("100")).toString())).setForegroundColor(0xFFFFF2A8).setProportion(2)
                                .append(LocaleController.getString(R.string.UnitCNY));
                        textBuilder.into(tvReceivedCount);

                        /*ClickableSpan jumpToWallet = new ClickableSpan() {
                            @Override
                            public void onClick(View widget) {
                                presentFragment(new WalletMainActivity(), true);
                            }

                            @Override
                            public void updateDrawState(TextPaint ds) {
                                ds.setColor(0xff007aff);
                                ds.setUnderlineText(false);
                            }
                        };
                        tvReceivedPromt.setMovementMethod(LinkMovementMethod.getInstance());*/
                        /*TextTool.getBuilder("")
                                .setContext(getParentActivity())
                                .setBold().setAlign(Layout.Alignment.ALIGN_CENTER)
                                .append(LocaleController.getString(R.string.SaveToBalanceAndDetails)).setForegroundColor(0xFFFFFFFF)
                                .append(LocaleController.getString(R.string.Wallet)).setForegroundColor(0xfffff2a8)*//*.setClickSpan(jumpToWallet)*//*
                                .append(LocaleController.getString(R.string.TransferSeeIn)).setForegroundColor(0xFFFFFFFF)
                                .into(tvReceivedPromt);*/

                        // TextTool.getBuilder("")
                        //         .append("可在")
                        //         .append(LocaleController.getString(R.string.Wallet))/*.setClickSpan(jumpToWallet)*/
                        //         .setForegroundColor(0xfffff2a8)
                        //         .append(LocaleController.getString(R.string.SeeDetails))
                        //         .into(tvReceivedPromt);

                        tvReceivedPromt.setText(Html.fromHtml(LocaleController.getString(R.string.ViewWalletBalance)));



                    }



                    break;
                }
                case 1: {
                    TextView cell = holder.itemView.findViewById(R.id.tvRecvStatus);
                    if (cell != null) {
                        cell.setPadding(AndroidUtilities.dp(16), 0, AndroidUtilities.dp(16), 0);
                        cell.setGravity(Gravity.CENTER_VERTICAL);
                        BigDecimal total = new BigDecimal(bean.getTotalFee());
                        BigDecimal extal = new BigDecimal(bean.getSurplusAmount());
                        BigDecimal subtract = total.subtract(extal);
                        int redType = Integer.parseInt(bean.getRedType());
                        int status = Integer.parseInt(bean.getStatus());
                        StringBuilder builder = new StringBuilder("");
                        if (redType == 2) {
                            if (status == 0) {
                                builder.append("1")
                                        .append(LocaleController.getString(R.string.redpacket_each))
                                        .append(LocaleController.getString(R.string.RedPacket))
                                        .append(LocaleController.getString(R.string.TotalSingleWords))
                                        .append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()))
                                        .append(LocaleController.getString(R.string.UnitCNY))
                                        .append("，")
                                        .append(LocaleController.getString(R.string.WaitToReceived));
                            } else if (status == 1) {
                                builder.append(LocaleController.getString(R.string.AlreadyReceive))
                                        .append("1/1")
                                        .append(LocaleController.getString(R.string.redpacket_each))
                                        .append("，")
                                        .append(LocaleController.getString(R.string.TotalSingleWords))
                                        .append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()))
                                        .append("/")
                                        .append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()))
                                        .append(LocaleController.getString(R.string.UnitCNY));
                                tvRpkBackDesc.setVisibility(View.GONE);
                            } else {
                                builder.append(LocaleController.getString(R.string.RedpacketHadExpired))
                                        .append(LocaleController.getString(R.string.FullStop))
                                        .append(LocaleController.getString(R.string.AlreadyReceive))
                                        .append("0/1")
                                        .append(LocaleController.getString(R.string.redpacket_each))
                                        .append(LocaleController.getString(R.string.Comma))
                                        .append(LocaleController.getString(R.string.TotalSingleWords))
                                        .append("0.00/")
                                        .append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()))
                                        .append(LocaleController.getString(R.string.UnitCNY));

                            }
                        } else {
                            if (status == 0) {
                                if (records == null || records.size() == 0) {
                                    builder.append(bean.getNumber())
                                            .append(LocaleController.getString(R.string.redpacket_each))
                                            .append(LocaleController.getString(R.string.RedPacket))
                                            .append(LocaleController.getString(R.string.TotalSingleWords))
                                            .append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()))
                                            .append(LocaleController.getString(R.string.UnitCNY))
                                            .append(LocaleController.getString(R.string.Comma))
                                            .append(LocaleController.getString(R.string.WaitToReceived));
                                } else {
                                    builder.append(LocaleController.getString(R.string.AlreadyReceive));
                                    builder.append(bean.getNumber() - bean.getSurplusNumber());
                                    builder.append("/");
                                    builder.append(bean.getNumber());
                                    builder.append(LocaleController.getString("Each", R.string.redpacket_each));
                                    builder.append(",");
                                    builder.append(LocaleController.getString(R.string.TotalSingleWords));
                                    builder.append(DataTools.format2Decimals(subtract.divide(new BigDecimal("100")).toString()));
                                    builder.append("/");
                                    builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                                    builder.append(LocaleController.getString(R.string.UnitCNY));
                                }
                            } else if (status == 1) {
                                builder.append(bean.getNumber())
                                        .append(LocaleController.getString(R.string.redpacket_each))
                                        .append(LocaleController.getString(R.string.RedPacket));
                                    /*.append(LocaleController.getString(R.string.TotalSingleWords));
                            builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                            if (BuildVars.EDITION == BuildVars.EDITION_PERSONAL) {
                                builder.append(LocaleController.getString(R.string.UnitMoneyYuan));
                            } else {
                                builder.append("CG");
                            }*/
                                builder.append(LocaleController.getString(R.string.Comma)).append(bean.getDuration());
                                tvRpkBackDesc.setVisibility(View.GONE);
                            } else {
                                builder.append(LocaleController.getString(R.string.RedpacketHadExpired))
                                        .append(LocaleController.getString(R.string.Comma))
                                        .append(LocaleController.getString(R.string.AlreadyReceive))
                                        .append(bean.getNumber() - bean.getSurplusNumber())
                                        .append("/")
                                        .append(bean.getNumber())
                                        .append(LocaleController.getString(R.string.Comma))
                                        .append(LocaleController.getString(R.string.TotalSingleWords));
                                builder.append(DataTools.format2Decimals(subtract.multiply(new BigDecimal("0.01")).toString()));
                                builder.append("/");
                                builder.append(DataTools.format2Decimals(total.multiply(new BigDecimal("0.01")).toString()));
                                builder.append(LocaleController.getString(R.string.UnitCNY));
                            }
                        }
                        cell.setText(builder.toString());
                    }
                    break;
                }
                default: {
                    BackupImageView ivAvatar = holder.itemView.findViewById(R.id.iv_avatar);
                    TextView tvName = holder.itemView.findViewById(R.id.tv_type_and_from);
                    TextView tvCGnum = holder.itemView.findViewById(R.id.tv_CG_num);
                    TextView tvCollectTime = holder.itemView.findViewById(R.id.tv_time);
                    TextView tvFeatureBest = holder.itemView.findViewById(R.id.tv_state);
                    RedpacketDetailRecord redpkgRecord = records.get(position - 2);
                    ImageView ivFeatureImage = holder.itemView.findViewById(R.id.iv_best);
                    TLRPC.User receiver = getMessagesController().getUser(Integer.parseInt(redpkgRecord.getUserId()));
                    if (receiver != null) {
                        AvatarDrawable avatarDrawable = new AvatarDrawable();
                        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                        avatarDrawable.setInfo(receiver);
                        ivAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
                        ivAvatar.getImageReceiver().setCurrentAccount(currentAccount);
                        ivAvatar.setImage(ImageLocation.getForUser(receiver, false), "50_50", avatarDrawable, receiver);
                        tvName.setText(receiver.first_name);
                    }
                    BigDecimal money = new BigDecimal(redpkgRecord.getTotalFee());
                    tvCGnum.setText(DataTools.format2Decimals(money.divide(new BigDecimal("100")).toString()));
                    tvCollectTime.setText(redpkgRecord.getCreateTimeFormat());
                    if ("1".equals(redpkgRecord.getIsOptimum()) && isRandom) {
                        tvFeatureBest.setVisibility(View.VISIBLE);
                        ivFeatureImage.setVisibility(View.VISIBLE);
                        tvFeatureBest.setText(LocaleController.getString(R.string.BestOfLuck));
                        tvFeatureBest.setTextColor(0xFFFEB148);
                    } else {
                        tvFeatureBest.setText("");
                        ivFeatureImage.setVisibility(View.GONE);
                    }
                    break;
                }
            }
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }
    }


}
