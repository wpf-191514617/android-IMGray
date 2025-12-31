package im.rightkinghts.ui.hui.packet;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;

import butterknife.BindView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.cells.ChatMessageCell;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.packet.bean.RedpacketResponse;

/**
 * Copyright (C), 2019
 *
 *
 * @date: 2019/12/3 16:46
 * @description: <p>
 * 单聊红包详情{@link ChatActivity#onRedpkgTransferClick(ChatMessageCell, MessageObject)}
 * 显示每个红包的领取情况,可以从红包信息中直接获取到领取人情况，直接显示
 * </p>
 */
public class RedpktDetailActivity extends BaseFragment {

    private final int rpt_record = 101;

    @BindView(R.id.ivRptAvatar)
    BackupImageView ivRptAvatar;
    @BindView(R.id.tvRptName)
    TextView tvRptName;
    @BindView(R.id.tvRptGreet)
    TextView tvRptGreet;
    @BindView(R.id.tvRptState)
    TextView tvRptState;
    @BindView(R.id.llUserLayout)
    LinearLayout llUserLayout;
    @BindView(R.id.biv_receiver_avatar)
    BackupImageView bivReceiverAvatar;
    @BindView(R.id.tv_rpk_name)
    TextView tvRpkName;
    @BindView(R.id.tv_rpk_amount)
    TextView tvRpkAmount;
    @BindView(R.id.tv_rpk_receive_time)
    TextView tvRpkReceiveTime;
    @BindView(R.id.fl_rpk_record_layout)
    FrameLayout flRpkRecordLayout;
    @BindView(R.id.tv_rpk_back_desc)
    TextView tvRpkBackDesc;

    private RedpacketResponse bean;
    private TLRPC.User sender;
    private TextView rptView;

    public void setBean(RedpacketResponse bean) {
        this.bean = bean;
        sender = getMessagesController().getUser(Integer.parseInt(bean.getRed().getInitiatorUserId()));
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_redpkg_state_layout, null, false);
        fragmentView.setBackgroundColor(0xffFAFAFA);
        useButterKnife();
        initActionBar();
        initViews();
        return fragmentView;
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
        rptView = new TextView(getParentActivity());
        rptView.setText(LocaleController.getString(R.string.RedPacketRecords));
        rptView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        rptView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        rptView.setTextColor(0xffffffff);
        rptView.setGravity(Gravity.CENTER);
        menu.addItemView(rpt_record, rptView);

    }

    @SuppressLint("SetTextI18n")
    private void initViews() {
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
        avatarDrawable.setInfo(sender);
        ivRptAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
        ivRptAvatar.getImageReceiver().setCurrentAccount(currentAccount);
        ivRptAvatar.setImage(ImageLocation.getForUser(sender, false), "50_50", avatarDrawable, sender);
        tvRptName.setText(UserObject.getName(sender));

        if (BuildVars.IS_SHOW_RED_PACKET_AMOUNT){
            tvRptState.setVisibility(View.VISIBLE);
        }else {
            tvRptState.setVisibility(View.GONE);
        }

        tvRpkBackDesc.setText(LocaleController.getString(R.string.RedPacketsWillReturnWhenNotReceivedIn24Hours));

        if (bean != null) {
            if (bean.getRed().getRemarks() != null) {
                if (TextUtils.isEmpty(bean.getRed().getRemarks())) {
                    tvRptGreet.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
                }else {
                    tvRptGreet.setText(bean.getRed().getRemarks());
                }
            }else {
                tvRptGreet.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
            }
            String transTotal = "";
            if (bean.getRed().getTotalFee() != null && !TextUtils.isEmpty(bean.getRed().getTotalFee())) {
                BigDecimal bitTotal = new BigDecimal(bean.getRed().getTotalFee());
                transTotal = DataTools.format2Decimals(bitTotal.multiply(new BigDecimal("0.01")).toString());
            }

            if (bean.getRed().getStatus() != null && !TextUtils.isEmpty(bean.getRed().getStatus())) {
                if ("0".equals(bean.getRed().getStatus())) {
                    StringBuilder builder = new StringBuilder("");
                    builder.append("1")
                            .append(LocaleController.getString(R.string.redpacket_each))
                            .append(LocaleController.getString(R.string.RedPacket))
                            .append(LocaleController.getString(R.string.TotalSingleWords))
                            .append("%s")
                            .append(LocaleController.getString(R.string.UnitCNY))
                            .append(LocaleController.getString(R.string.Comma))
                            .append("%s");
                    tvRptState.setText(String.format(builder.toString(), transTotal, LocaleController.getString(R.string.WaitToReceived)));
                } else if ("1".equals(bean.getRed().getStatus())) {
                    StringBuilder builder = new StringBuilder("");
                    builder.append(LocaleController.getString(R.string.AlreadyReceive))
                            .append("1/1")
                            .append(LocaleController.getString(R.string.redpacket_each))
                            .append(LocaleController.getString(R.string.Comma))
                            .append(LocaleController.getString(R.string.TotalSingleWords))
                            .append("%s")
                            .append(LocaleController.getString(R.string.UnitCNY))
                            .append("/%s")
                            .append(LocaleController.getString(R.string.UnitCNY));
                    tvRptState.setText(String.format(builder.toString(), transTotal, transTotal));
                    flRpkRecordLayout.setVisibility(View.VISIBLE);

                    TLRPC.User receiver = getMessagesController().getUser(Integer.parseInt(bean.getRed().getRecipientUserId()));

                    AvatarDrawable recvAvatar = new AvatarDrawable();
                    recvAvatar.setTextSize(AndroidUtilities.dp(16));
                    recvAvatar.setInfo(receiver);

                    bivReceiverAvatar.setRoundRadius(AndroidUtilities.dp(32));
                    bivReceiverAvatar.getImageReceiver().setCurrentAccount(currentAccount);
                    bivReceiverAvatar.setImage(ImageLocation.getForUser(receiver, false), "50_50", recvAvatar, receiver);

                    tvRpkName.setText(receiver.first_name);
                    tvRpkAmount.setText(transTotal);

                    if (bean.getRed() != null && bean.getRed().getCompleteTime() != null) {
                        tvRpkReceiveTime.setText(bean.getRed().getCompleteTimeFormat());
                    }
                    tvRpkBackDesc.setVisibility(View.GONE);
                } else {
                    StringBuilder builder = new StringBuilder("");
                    builder.append(LocaleController.getString(R.string.RedpacketHadExpired))
                            .append(LocaleController.getString(R.string.FullStop))
                            .append(LocaleController.getString(R.string.AlreadyReceive))
                            .append("0/1")
                            .append(LocaleController.getString(R.string.redpacket_each))
                            .append(LocaleController.getString(R.string.Comma))
                            .append(LocaleController.getString(R.string.TotalSingleWords))
                            .append("0.00/%s")
                            .append(LocaleController.getString(R.string.UnitCNY));
                    tvRptState.setText(String.format(builder.toString(), transTotal));
                }
            }
        }
    }
}
