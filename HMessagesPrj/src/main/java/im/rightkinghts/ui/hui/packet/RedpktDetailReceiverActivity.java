package im.rightkinghts.ui.hui.packet;

import android.content.Context;
import android.graphics.Color;
import android.text.Html;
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
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.messenger.utils.TextTool;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.packet.bean.RedpacketResponse;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 16:46
 * @description: 红包记录
 */
public class RedpktDetailReceiverActivity extends BaseFragment {

    @BindView(R.id.biv_rpk_avatar)
    BackupImageView bivRpkAvatar;
    @BindView(R.id.tv_rpk_name)
    TextView tvRpkName;
    @BindView(R.id.tv_rpk_greet)
    TextView tvRpkGreet;
    @BindView(R.id.tv_rpk_amount)
    TextView tvRpkAmount;
    @BindView(R.id.tv_rpk_desc)
    TextView tvRpkDesc;
    @BindView(R.id.llUserLayout)
    LinearLayout llUserLayout;

    private RedpacketResponse bean;
    private TLRPC.User sender;

    // 标题栏右侧菜单
    private MryTextView rptView;

    private final int rpt_record = 101;

    public void setBean(RedpacketResponse bean) {
        this.bean = bean;
        sender = getMessagesController().getUser(Integer.parseInt(bean.getRed().getInitiatorUserId()));
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_redpkg_receiver_state_layout, null, false);
        fragmentView.setBackgroundColor(0xffFAFAFA);
        useButterKnife();
        initActionBar();
        initViews();
        return fragmentView;
    }

    /**
     * 初始化标题栏
     */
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

    /**
     * 初始化头部显示
     */
    private void initViews() {
        if (sender != null) {
            AvatarDrawable avatarDrawable = new AvatarDrawable();
            avatarDrawable.setTextSize(AndroidUtilities.dp(16));
            avatarDrawable.setInfo(sender);
            bivRpkAvatar.setRoundRadius(AndroidUtilities.dp(7));
            bivRpkAvatar.getImageReceiver().setCurrentAccount(currentAccount);
            bivRpkAvatar.setImage(ImageLocation.getForUser(sender, false), "50_50", avatarDrawable, sender);
            tvRpkName.setText(UserObject.getName(sender));
        }
        if (bean != null) {
            if (bean.getRed().getRemarks() != null) {
                if (TextUtils.isEmpty(bean.getRed().getRemarks())) {
                    tvRpkGreet.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
                }else {
                    tvRpkGreet.setText(bean.getRed().getRemarks());
                }
            }else {
                tvRpkGreet.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
            }
            String transTotal = "";
            if (bean.getRed().getTotalFee() != null && !TextUtils.isEmpty(bean.getRed().getTotalFee())) {
                BigDecimal bitTotal = new BigDecimal(bean.getRed().getTotalFee());
                transTotal = DataTools.format2Decimals(bitTotal.divide(new BigDecimal("100")).toString());

            }
            TextTool.Builder builder = TextTool.getBuilder("");
            builder.append(transTotal).setForegroundColor(0xfffff2a8);
            builder.append(LocaleController.getString(R.string.UnitCNY));
            builder.setProportion(0.5f).into(tvRpkAmount);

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
            tvRpkDesc.setMovementMethod(LinkMovementMethod.getInstance());*/
            // TextTool.getBuilder("")
            //         .append("可在")
            //         .append(LocaleController.getString(R.string.Wallet))/*.setClickSpan(jumpToWallet)*/
            //         .setForegroundColor(0xfffff2a8)
            //         .append(LocaleController.getString(R.string.SeeDetails))
            //         .into(tvRpkDesc);

            tvRpkDesc.setText(Html.fromHtml(LocaleController.getString(R.string.ViewWalletBalance)));

        }
    }

}
