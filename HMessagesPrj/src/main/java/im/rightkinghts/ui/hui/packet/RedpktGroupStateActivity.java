package im.rightkinghts.ui.hui.packet;

import android.content.Context;
import android.graphics.Color;
import android.text.Layout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.math.BigDecimal;
import java.util.ArrayList;

import butterknife.BindView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.messenger.utils.TextTool;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.packet.bean.RedpacketBean;
import im.rightkinghts.ui.hui.packet.bean.RedpacketDetailRecord;
import im.rightkinghts.ui.hui.packet.bean.RedpacketDetailResponse;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 16:46
 * @description: 红包记录
 */
public class RedpktGroupStateActivity extends BaseFragment {

    @BindView(R.id.rcy_rpk_history)
    RecyclerListView rcyRpkHistory;
    @BindView(R.id.tv_rpk_back_desc)
    TextView tvRpkBackDesc;

    private MryTextView rptView;

    private final int rpt_record = 101;

    private MessageObject messageObject;
    private TLRPC.User targetUser;
    private RedpacketDetailResponse bean;
    private boolean isRandom;

    private int headerRow = -1;
    private int headerSessionRow = -1;
    private int recordStart = -1;
    private int recordEnd = -1;
    private int rowCount = 0;

    private ArrayList<RedpacketDetailRecord> records;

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

    public void setBean(RedpacketDetailResponse bean) {
        this.bean = bean;
        records = bean.getRecord();
        if (bean.getRed() != null && bean.getRed().getGrantType() != null) {
            isRandom = "1".equals(bean.getRed().getGrantType());
        }
    }

    public void setMessageObject(MessageObject messageObject) {
        this.messageObject = messageObject;
    }

    public void setTargetUser(TLRPC.User targetUser) {
        this.targetUser = targetUser;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.DetailsOfRedPackets));
        actionBar.setTitleColor(Color.WHITE);
        actionBar.setItemsColor(Color.WHITE, false);
        actionBar.setBackgroundColor(0xFFD63B52);
        actionBar.setAllowOverlayTitle(true);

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

    private void updateRows() {

        headerRow = rowCount++;
        headerSessionRow = rowCount++;
        if (records != null && records.size() > 0) {
            recordStart = rowCount++;
            recordEnd = recordStart + records.size() - 1;
            rowCount += records.size() - 1;
        }
    }

    private void initViews() {
        rcyRpkHistory.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        rcyRpkHistory.setAdapter(new ListAdapter(getParentActivity()));

        tvRpkBackDesc.setText(LocaleController.getString(R.string.RedPacketsWillReturnWhenNotReceivedIn24Hours));
        if (bean != null && bean.getRecord() != null && bean.getRed() != null) {
            tvRpkBackDesc.setVisibility(bean.getRed().getNumber() == bean.getRecord().size() ? View.GONE : View.VISIBLE);
        }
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
            switch (viewType) {
                case 0:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_redpkg_state_header_layout, null);
                    view.setBackgroundColor(0xffffffff);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    break;
                case 1:
                    view = new TextView(mContext);
                    view.setBackgroundColor(0xfffafafa);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(48)));
                    break;
                default:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_red_packet_records, null);
                    view.setBackgroundColor(0xffffffff);
                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(72)));
                    break;
            }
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
                    TextView tvRptName = holder.itemView.findViewById(R.id.tvRptName);
                    TextView tvRptGreet = holder.itemView.findViewById(R.id.tvRptGreet);
                    TextView tvReceivedCount = holder.itemView.findViewById(R.id.tvReceivedCount);
                    TextView tvReceivedPromt = holder.itemView.findViewById(R.id.tvReceivedPromt);
                    TLRPC.User sender = getMessagesController().getUser(Integer.parseInt(bean.getRed().getInitiatorUserId()));
                    if (sender != null) {
                        AvatarDrawable avatarDrawable = new AvatarDrawable();
                        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                        avatarDrawable.setInfo(sender);
                        ivRptAvatar.setRoundRadius(AndroidUtilities.dp(32));
                        ivRptAvatar.getImageReceiver().setCurrentAccount(currentAccount);
                        ivRptAvatar.setImage(ImageLocation.getForUser(sender, false), "50_50", avatarDrawable, sender);
                        tvRptName.setText(sender.first_name);
                    }
                    // tvRptGreet.setText(bean.getRed().getRemarks());

                    if (bean.getRed().getRemarks() != null && !TextUtils.isEmpty(bean.getRed().getRemarks())) {
                        tvRptGreet.setText(bean.getRed().getRemarks());
                        tvRptGreet.setTextColor(0xFFFFFFFF);
                    } else {
                        tvRptGreet.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
                        tvRptGreet.setTextColor(0xFFFFFFFF);
                    }

                    if (bean.getRed().getIsReceived() == 0) {
                        tvReceivedCount.setVisibility(View.GONE);
                        tvReceivedPromt.setVisibility(View.GONE);
                    } else {
                        tvReceivedCount.setVisibility(View.VISIBLE);
                        tvReceivedPromt.setVisibility(View.VISIBLE);

                        BigDecimal bigDecimal = new BigDecimal(String.valueOf(bean.getRed().getMoney()));
                        //tvReceivedCount.setText(DataTools.format2Decimals(bigDecimal.divide(new BigDecimal("100")).toString()));
                        TextTool.Builder textBuilder = TextTool.getBuilder("")
                                .setContext(getParentActivity())
                                .setBold().setAlign(Layout.Alignment.ALIGN_CENTER)
                                .append(DataTools.format2Decimals(bigDecimal.divide(new BigDecimal("100")).toString())).setForegroundColor(0xFFD63B52).setProportion(2);
                        textBuilder.append(LocaleController.getString(R.string.UnitCNY));
                        textBuilder.into(tvReceivedCount);

                        ClickableSpan jumpToWallet = new ClickableSpan() {
                            @Override
                            public void onClick(View widget) {
//                                presentFragment(new WalletMainActivity(), true);
                            }

                            @Override
                            public void updateDrawState(TextPaint ds) {
                                ds.setColor(0xff007aff);
                                ds.setUnderlineText(false);
                            }
                        };
                        tvReceivedPromt.setMovementMethod(LinkMovementMethod.getInstance());
                        TextTool.getBuilder("")
                                .setContext(getParentActivity())
                                .setBold().setAlign(Layout.Alignment.ALIGN_CENTER)
                                .append(LocaleController.getString(R.string.SaveToBalanceAndDetails)).setForegroundColor(0xFF999999)
                                .append(LocaleController.getString(R.string.Wallet)).setForegroundColor(0xff268CFF).setClickSpan(jumpToWallet)
                                .append(LocaleController.getString(R.string.TransferSeeIn)).setForegroundColor(0xFF999999)
                                .into(tvReceivedPromt);
                    }
                    break;
                }
                case 1: {
                    TextView cell = (TextView) holder.itemView;
                    cell.setPadding(AndroidUtilities.dp(16), 0, AndroidUtilities.dp(16), 0);
                    cell.setGravity(Gravity.CENTER_VERTICAL);

                    BigDecimal total = new BigDecimal(bean.getRed().getTotalFee());
                    BigDecimal extal = new BigDecimal(bean.getRed().getSurplusAmount());
                    BigDecimal subtract = total.subtract(extal);

                    int redType = Integer.parseInt(bean.getRed().getRedType());
                    int status = Integer.parseInt(bean.getRed().getStatus());

                    StringBuilder builder = new StringBuilder("");
                    if (redType == 2) {
                        if (status == 0) {
                            builder.append("1")
                                    .append(LocaleController.getString(R.string.redpacket_each))
                                    .append(LocaleController.getString(R.string.RedPacket))
                                    .append(LocaleController.getString(R.string.TotalSingleWords));
                            builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                            builder.append(LocaleController.getString(R.string.UnitCNY));
                            builder.append("，")
                                    .append(LocaleController.getString(R.string.WaitToReceived));
                        } else if (status == 1) {
                            builder.append(LocaleController.getString(R.string.AlreadyReceive))
                                    .append("1/1")
                                    .append(LocaleController.getString(R.string.redpacket_each))
                                    .append("，")
                                    .append(LocaleController.getString(R.string.TotalSingleWords));
                            builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                            builder.append("/");
                            builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                            builder.append(LocaleController.getString(R.string.UnitCNY));
                        } else {
                            builder.append(LocaleController.getString(R.string.RedpacketHadExpired))
                                    .append(LocaleController.getString(R.string.FullStop))
                                    .append(LocaleController.getString(R.string.AlreadyReceive))
                                    .append("0/1")
                                    .append(LocaleController.getString(R.string.redpacket_each))
                                    .append(LocaleController.getString(R.string.Comma))
                                    .append(LocaleController.getString(R.string.TotalSingleWords))
                                    .append("0.00/");
                            builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                            builder.append(LocaleController.getString(R.string.UnitCNY));
                        }

                    } else {
                        if (status == 0) {
                            if (bean.getRecord() == null || bean.getRecord() != null && bean.getRecord().size() == 0) {
                                builder.append(bean.getRed().getNumber())
                                        .append(LocaleController.getString(R.string.redpacket_each))
                                        .append(LocaleController.getString(R.string.RedPacket))
                                        .append(LocaleController.getString(R.string.TotalSingleWords));
                                builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                                builder.append(LocaleController.getString(R.string.UnitCNY));
                                builder.append(LocaleController.getString(R.string.Comma))
                                        .append(LocaleController.getString(R.string.WaitToReceived));
                            } else {
                                builder.append(LocaleController.getString(R.string.AlreadyReceive));
                                builder.append(bean.getRed().getNumber() - bean.getRed().getSurplusNumber());
                                builder.append("/");
                                builder.append(bean.getRed().getNumber());
                                builder.append(LocaleController.getString(R.string.TotalSingleWords));
                                builder.append(DataTools.format2Decimals(subtract.divide(new BigDecimal("100")).toString()));
                                builder.append("/");
                                builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                                builder.append(LocaleController.getString(R.string.UnitCNY));
                            }
                        } else if (status == 1) {
                            RedpacketBean res = bean.getRed();
                            builder.append(res.getNumber())
                                    .append(LocaleController.getString(R.string.redpacket_each))
                                    .append(LocaleController.getString(R.string.RedPacket));
                                    /*.append(LocaleController.getString(R.string.TotalSingleWords));
                            builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                            if (BuildVars.EDITION == BuildVars.EDITION_PERSONAL) {
                                builder.append(LocaleController.getString(R.string.UnitMoneyYuan));
                            } else {
                                builder.append("CG");
                            }*/
                            builder.append(LocaleController.getString(R.string.Comma)).append(res.getDuration());
                        } else {
                            builder.append(LocaleController.getString(R.string.RedpacketHadExpired))
                                    .append(LocaleController.getString(R.string.Comma))
                                    .append(LocaleController.getString(R.string.AlreadyReceive))
                                    .append(bean.getRed().getNumber() - bean.getRed().getSurplusNumber())
                                    .append("/")
                                    .append(bean.getRed().getNumber())
                                    .append(LocaleController.getString(R.string.Comma))
                                    .append(LocaleController.getString(R.string.TotalSingleWords));
                            builder.append(DataTools.format2Decimals(subtract.divide(new BigDecimal("100")).toString()));
                            builder.append("/");
                            builder.append(DataTools.format2Decimals(total.divide(new BigDecimal("100")).toString()));
                            builder.append(LocaleController.getString(R.string.UnitCNY));
                        }
                    }
                    cell.setText(builder.toString());
                    break;
                }
                default: {
                    BackupImageView ivAvatar = holder.itemView.findViewById(R.id.iv_avatar);
                    TextView tvName = holder.itemView.findViewById(R.id.tv_type_and_from);
                    TextView tvCGnum = holder.itemView.findViewById(R.id.tv_CG_num);
                    TextView tvCollectTime = holder.itemView.findViewById(R.id.tv_time);
                    TextView tvFeatureBest = holder.itemView.findViewById(R.id.tv_state);
                    TextView tvMoneyUnit = holder.itemView.findViewById(R.id.tvMoneyUnit);
                    RedpacketDetailRecord redpkgRecord = records.get(position - 2);
                    ImageView ivFeatureImage = holder.itemView.findViewById(R.id.iv_best);

                    TLRPC.User receiver = getMessagesController().getUser(Integer.parseInt(redpkgRecord.getUserId()));
                    if (receiver != null) {
                        AvatarDrawable avatarDrawable = new AvatarDrawable();
                        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                        avatarDrawable.setInfo(receiver);
                        ivAvatar.setRoundRadius(AndroidUtilities.dp(32));
                        ivAvatar.getImageReceiver().setCurrentAccount(currentAccount);
                        ivAvatar.setImage(ImageLocation.getForUser(receiver, false), "50_50", avatarDrawable, receiver);
                        tvName.setText(receiver.first_name);
                    }
                    BigDecimal money = new BigDecimal(redpkgRecord.getTotalFee());
                    tvCGnum.setText(DataTools.format2Decimals(money.divide(new BigDecimal("100")).toString()));
                    tvMoneyUnit.setText(LocaleController.getString(R.string.UnitCNY));
                    //tvCollectTime.setText(redpkgRecord.getCreateTime());
//                    tvCollectTime.setText(TimeUtils.getTimeString(Long.parseLong(redpkgRecord.getCreateTime()), "MM月dd日 HH:mm"));
                    tvCollectTime.setText(redpkgRecord.getCreateTimeFormat());
                    if ("1".equals(redpkgRecord.getIsOptimum()) && isRandom) {
                        tvFeatureBest.setVisibility(View.VISIBLE);
                        ivFeatureImage.setVisibility(View.VISIBLE);
                        tvFeatureBest.setText(LocaleController.getString(R.string.BestOfLuck));
                        tvFeatureBest.setTextColor(0xFFD63B52);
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
