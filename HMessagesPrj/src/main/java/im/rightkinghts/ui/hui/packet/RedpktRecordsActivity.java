package im.rightkinghts.ui.hui.packet;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.blankj.utilcode.util.SpanUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.tgnet.ParamsUtil;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCRedpacket;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.dialogs.BottomDialog;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hui.packet.bean.RecordBean;
import im.rightkinghts.ui.hui.packet.bean.RecordResponse;
import im.rightkinghts.ui.utils.number.StringUtils;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 16:46
 * @description: 红包记录
 */
public class RedpktRecordsActivity extends BaseFragment implements View.OnClickListener {
    //收到的红包
    private static final int RECEIVER_TYPE = 1;
    //发出的红包
    private static final int SEND_TYPE = 0;

    private Context mContext;

    private TextView mTvReceive;
    private TextView mTvSend;
    private View mIndicatorReceive;
    private View mIndicatorSend;
    private LinearLayout mLlSelectTime;
    private TextView mTvTimeText;
    private BackupImageView mIvAvatar;
    private TextView mTvRedPacketNum;
    private TextView mTvCGNum;
    private TextView mTvLuckyTimes;
    private TextView tvMoneyUnit;
    private RecyclerListView mListView;
    private MyAdapter mAdapter;
    private TLRPC.User user;

    private int selectedTime;
    private int currentType = -1;
    private int requestId;


    @Override
    public boolean onFragmentCreate() {
        user = UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser();
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_hongbao_records_layout, null, false);
        fragmentView.setBackgroundColor(0xffFAFAFA);
        fragmentView.setOnTouchListener((v, event) -> true);
        initActionBar();
        initView();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("RedPacketRecords", R.string.RedPacketRecords));
        actionBar.setTitleColor(Color.WHITE);
        actionBar.setItemsColor(Color.WHITE, false);
        actionBar.setBackground(gameActionBarBackgroundDrawable);
        actionBar.setCastShadows(false);
        actionBar.setBackButtonImage(R.mipmap.ic_back_white);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void initView() {
        mTvReceive = fragmentView.findViewById(R.id.tv_receive);
        mTvSend = fragmentView.findViewById(R.id.tv_send);
        mIndicatorReceive = fragmentView.findViewById(R.id.indicator_receive);
        mIndicatorSend = fragmentView.findViewById(R.id.indicator_send);

        mIndicatorReceive.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(3), mContext.getResources().getColor(R.color.color_red_packet_default)));
        mIndicatorSend.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(3), mContext.getResources().getColor(R.color.color_red_packet_default)));

        mLlSelectTime = fragmentView.findViewById(R.id.ll_select_time);
        mTvTimeText = fragmentView.findViewById(R.id.tv_time_text);
        mIvAvatar = fragmentView.findViewById(R.id.iv_avatar);
        mTvRedPacketNum = fragmentView.findViewById(R.id.tv_red_packet_num);
        mTvCGNum = fragmentView.findViewById(R.id.tv_CG_num);
        mTvLuckyTimes = fragmentView.findViewById(R.id.tv_lucky_times);
        tvMoneyUnit = fragmentView.findViewById(R.id.tvMoneyUnit);


        mTvTimeText.setTextColor(mContext.getResources().getColor(R.color.color_red_packet_default));

        mTvReceive.setOnClickListener(this);
        mTvSend.setOnClickListener(this);
        mLlSelectTime.setOnClickListener(this);

        tvMoneyUnit.setText(LocaleController.getString(R.string.UnitCNY));

        initListView();
        initAvatar();
        switchUI(RECEIVER_TYPE);
    }

    private void initListView() {
        mListView = fragmentView.findViewById(R.id.rv_records);
        mListView.setLayoutManager(new LinearLayoutManager(mContext));
        mAdapter = new MyAdapter(mContext);
        if (mAdapter.getAdapterStateView() != null) {
            mAdapter.getAdapterStateView().getView().setBackgroundColor(0xffffffff);
        }
        mListView.setAdapter(mAdapter);
        mListView.setOnItemClickListener((view, position) -> {

        });
    }

    private void initAvatar() {
        AvatarDrawable avatarDrawable = new AvatarDrawable();
        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
        avatarDrawable.setInfo(user);
        avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
        mIvAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
        mIvAvatar.getImageReceiver().setCurrentAccount(currentAccount);
        mIvAvatar.setImage(ImageLocation.getForUser(user, false), "32_32", avatarDrawable, user);
    }

    @SuppressLint("SimpleDateFormat")
    private void requestRecords(int page) {
        AlertDialog dialog = null;
        if (page == Constants.PAGE_START_OFFSET) {
            dialog = new AlertDialog(mContext, 3);
            dialog.setOnCancelListener(dialog1 -> {
                if (requestId != 0) {
                    getConnectionsManager().cancelRequest(requestId, true);
                }
            });
            showDialog(dialog);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        String startTime = "";
        int timeType;
        String endTime = sdf.format(calendar.getTimeInMillis());
        if (selectedTime == 0 || selectedTime == 1 || selectedTime == 2) {
            if (selectedTime == 0) {
                calendar.set(Calendar.MONTH, month - 5);
            } else if (selectedTime == 1) {
                calendar.set(Calendar.MONTH, month - 2);
            }
            startTime = new SimpleDateFormat("yyyy-MM").format(calendar.getTimeInMillis()) + "-01";
            timeType = 1;
        } else {
            calendar.set(Calendar.DAY_OF_MONTH, day - 7);
            startTime = sdf.format(calendar.getTimeInMillis());
            timeType = 2;
        }
        TLRPCRedpacket.CL_message_rpkTransferHistory req = new TLRPCRedpacket.CL_message_rpkTransferHistory();
        req.flags = 2;
        req.trans = 0;
        req.data = new TLRPC.TL_dataJSON();
        req.data.data = ParamsUtil.toUserIdJson("red_records",
                new String[]{
                        "type",
                        "startTime",
                        "endTime",
                        "page",
                        "size",
                        "nonceStr",
                        "timeType"
                },
                currentType,
                startTime,
                endTime,
                page,
                Constants.PAGE_SIZE,
                StringUtils.getRandomString(20) + getConnectionsManager().getCurrentTime(),
                timeType
        );

        /*req.data.data = ParamsUtil.toJson(
                new String[]{
                        "type",
                        "startTime",
                        "endTime",
                        "page",
                        "size",
                        "nonceStr",
                        "timeType",
                        "user_id",
                        "bussinessKey",
                        "version"
                },
                currentType,
                startTime,
                endTime,
                page,
                Constants.PAGE_SIZE,
                StringUtils.getNonceStr(getConnectionsManager().getCurrentTime()),
                timeType,
                getUserConfig().clientUserId,
                UnifyBean.BUSINESS_KEY_REDPACKET_RECORDS,
                UnifyBean.API_VERSION
        );*/

        AlertDialog finalDialog = dialog;
        getConnectionsManager().bindRequestToGuid(requestId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (finalDialog != null) {
                finalDialog.dismiss();
            }
            if (error != null) {
                ToastUtils.show(error.text);
            } else {
                if (response instanceof TLRPC.TL_updates) {
                    TLRPC.TL_updates updates = (TLRPC.TL_updates) response;
                    if (updates.updates != null && updates.updates.size() > 0) {
                        TLRPC.Update update = updates.updates.get(0);
                        if (update instanceof TLRPCRedpacket.CL_updateRpkTransfer) {
                            TLRPCRedpacket.CL_updateRpkTransfer recordMedia = (TLRPCRedpacket.CL_updateRpkTransfer) update;
                            TLApiModel<RecordResponse> parse = TLJsonResolve.parse(recordMedia.data, RecordResponse.class);
                            if ("0".equals(parse.code)) {
                                RecordResponse ret = parse.model;
                                initData(ret);
                            } else {
                                ToastUtils.show(parse.message);
                            }
                        }

                    }
                }
            }
        })), classGuid);
    }

    private void initData(RecordResponse response) {
        String RedPacketNum = "";
        switch (currentType) {
            case RECEIVER_TYPE: {
                BigDecimal bigDecimal = new BigDecimal(response.getRedCount().getTotaFee());
                mTvCGNum.setText(DataTools.format2Decimals(bigDecimal.divide(new BigDecimal("100")).toString()));
                String LuckyTimes = String.format(LocaleController.getString("LuckyTimes", R.string.LuckyTimes), response.getRedCount().getIsOptimumCount());
                mTvLuckyTimes.setText(Html.fromHtml(LuckyTimes));
                mTvLuckyTimes.setVisibility(View.VISIBLE);
                RedPacketNum = String.format(LocaleController.getString("TotalReceivedFormat", R.string.TotalReceivedFormat), UserObject.getName(user),response.getRedCount().getRedCont());
                break;
            }
            case SEND_TYPE: {
                BigDecimal bigDecimal = new BigDecimal(response.getRedCount().getTotaFee());
                mTvCGNum.setText(DataTools.format2Decimals(bigDecimal.divide(new BigDecimal("100")).toString()));
                mTvLuckyTimes.setVisibility(View.GONE);
                RedPacketNum = String.format(LocaleController.getString("TotalSentFormat", R.string.TotalSentFormat), UserObject.getName(user),
                        response.getRedCount().getRedCont());
                break;
            }
        }
        // String RedPacketNum = String.format(LocaleController.getString("RedPacketNum", R.string.RedPacketNum), UserObject.getName(user), state, response.getRedCount().getRedCont());
        mTvRedPacketNum.setText(Html.fromHtml(RedPacketNum));
        mAdapter.addData(response.getRecord());
    }

    private void switchUI(int state) {
        if (currentType == state) {
            return;
        }
        currentType = state;
        switch (currentType) {
            case RECEIVER_TYPE:
                mTvReceive.setTextColor(mContext.getResources().getColor(R.color.color_red_packet_default));
                mTvSend.setTextColor(Color.BLACK);
                mTvReceive.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
                mTvSend.setTypeface(Typeface.DEFAULT);
                mIndicatorReceive.setVisibility(View.VISIBLE);
                mIndicatorSend.setVisibility(View.GONE);
                break;
            case SEND_TYPE:
                mTvSend.setTextColor(mContext.getResources().getColor(R.color.color_red_packet_default));
                mTvReceive.setTextColor(Color.BLACK);
                mTvSend.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
                mTvReceive.setTypeface(Typeface.DEFAULT);
                mIndicatorSend.setVisibility(View.VISIBLE);
                mIndicatorReceive.setVisibility(View.GONE);
                break;
        }
        mAdapter.reLoadData();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_receive:
                switchUI(RECEIVER_TYPE);
                break;
            case R.id.tv_send:
                switchUI(SEND_TYPE);
                break;
            case R.id.ll_select_time:
                BottomDialog dialog = new BottomDialog(mContext);
                dialog.addDialogItem(new BottomDialog.NormalTextItem(0, LocaleController.getString(R.string.TimeWithinHalfAYear), true));
                dialog.addDialogItem(new BottomDialog.NormalTextItem(1, LocaleController.getString(R.string.TimeWithinThreeMonths), true));
                dialog.addDialogItem(new BottomDialog.NormalTextItem(2, LocaleController.getString(R.string.TimeWithinOneMonths), true));
                dialog.addDialogItem(new BottomDialog.NormalTextItem(3, LocaleController.getString(R.string.TimeWithinSevenDays), false));
                // dialog.setCancelButtonColor(mContext.getResources().getColor(R.color.color_red_packet_default));
                dialog.setOnItemClickListener((id, v1) -> {
                    BottomDialog.NormalTextItem item = (BottomDialog.NormalTextItem) v1;
                    mTvTimeText.setText(item.getContent());
                    selectedTime = id;
                    mAdapter.reLoadData();
                    dialog.dismiss();
                });
                showDialog(dialog);
                break;
        }
    }

    @Override
    public void onFragmentDestroy() {
        if (mAdapter != null) {
            mAdapter.destroy();
            mAdapter = null;
        }
        super.onFragmentDestroy();
    }


    private class MyAdapter extends PageSelectionAdapter<RecordBean, ViewHolder> {

        MyAdapter(Context context) {
            super(context);
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(mContext).inflate(R.layout.item_red_packet_records, parent, false);
//            view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            view.setBackgroundColor(Color.WHITE);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolderForChild(@NonNull ViewHolder holder, int position, @NonNull RecordBean item) {
            // 0固定 1手气；2：群个人
            int redType = item.getRedType();
            int grantType = item.getGrantType();
            int status = item.getStatus();
            StringBuilder builder = new StringBuilder();
            switch (currentType) {
                case SEND_TYPE: {
                    holder.ivAvatar.setVisibility(View.GONE);
                    holder.ivAvatarDefault.setVisibility(View.VISIBLE);

                    if (redType == 0) {
                        holder.ivAvatarDefault.setImageResource(R.mipmap.icon_rpk_persernal);
                        holder.ivAvatarDefault.setBackgroundDrawable(Theme.createCircleDrawable(AndroidUtilities.dp(45), 0xffFAA857));
                    } else if (redType == 1) {
                        if (grantType == 0) {
                            holder.ivAvatarDefault.setImageResource(R.mipmap.icon_rpk_normal);
                            holder.ivAvatarDefault.setBackgroundDrawable(Theme.createCircleDrawable(AndroidUtilities.dp(45), 0xffD63B52));
                        } else {
                            holder.ivAvatarDefault.setImageResource(R.mipmap.icon_rpk_random);
                            holder.ivAvatarDefault.setBackgroundDrawable(Theme.createCircleDrawable(AndroidUtilities.dp(45), 0xffD63B52));
                        }
                    } else {
                        holder.ivAvatarDefault.setImageResource(R.mipmap.icon_rpk_group_personal);
                        holder.ivAvatarDefault.setBackgroundDrawable(Theme.createCircleDrawable(AndroidUtilities.dp(45), 0xffFFDFAE));
                    }

                    if (redType == 0) {
                        builder.append(LocaleController.getString(R.string.redpacket_group_person));
                    } else if (redType == 1) {
                        if (grantType == 0) {
                            builder.append(LocaleController.getString(R.string.redpacket_group_common));
                        } else {
                            builder.append(LocaleController.getString(R.string.redpacket_group_random));
                        }
                    } else {
                        builder.append(LocaleController.getString(R.string.redpacket_group_exclusive));
                    }

                    holder.tvTypeAndFrom.setText(builder.toString());

                    BigDecimal bigDecimal = new BigDecimal(item.getTotalFee());
                    holder.tvCGNum.setText(DataTools.format2Decimals(bigDecimal.divide(new BigDecimal("100")).toString()));
                    if (status == 1) {
                        holder.tvState.setText(LocaleController.getString(R.string.redpacket_all_already_received));
                    } else if (status == 2) {
                        BigDecimal backDecimal = new BigDecimal(item.getSurplusAmount());
                        SpanUtils spanUtils = SpanUtils.with(holder.tvState)
                                .append(LocaleController.getString(R.string.ReturnSpace))
                                .setForegroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3))
                                .append(DataTools.format2Decimals(backDecimal.divide(new BigDecimal("100")).toString()))
                                .setForegroundColor(0xffD63B52)
                                .append(" ");
                        /*if (BuildVars.EDITION == BuildVars.EDITION_PERSONAL) {
                            spanUtils.append(LocaleController.getString(R.string.UnitMoneyYuan));
                        } else {
                            spanUtils.append("CG");
                        }*/
                        spanUtils.
                                setForegroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3))
                                .create();
                    } else {
                        holder.tvState.setText(LocaleController.getString(R.string.Unclaimed));
                    }
                    holder.tvTime.setText(item.getCreateTime());

                    break;
                }
                case RECEIVER_TYPE: {
                    holder.ivAvatar.setVisibility(View.VISIBLE);
                    holder.ivAvatarDefault.setVisibility(View.GONE);

                    TLRPC.User sender = getMessagesController().getUser(Integer.parseInt(item.getInitiatorUserId()));
                    if (sender != null) {
                        AvatarDrawable avatarDrawable = new AvatarDrawable();
                        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                        avatarDrawable.setInfo(sender);
                        holder.ivAvatar.setRoundRadius(AndroidUtilities.dp(7));
                        holder.ivAvatar.getImageReceiver().setCurrentAccount(currentAccount);
                        holder.ivAvatar.setImage(ImageLocation.getForUser(sender, false), "50_50", avatarDrawable, sender);
                    }

                    if (redType == 0) {
                        builder.append(LocaleController.getString(R.string.RedPackagePersonaleFrom));
                    } else if (redType == 1) {
                        if (grantType == 0) {
                            builder.append(LocaleController.getString(R.string.RedPackageNormalFrom));
                        } else {
                            builder.append(LocaleController.getString(R.string.RedPackageLuckyFrom));
                        }
                    } else {
                        builder.append(LocaleController.getString(R.string.RedPackageDesignatedFrom));
                    }

                    if (sender != null) {
                        builder.append(UserObject.getName(sender));
                    } else {
                        builder.append(LocaleController.getString(R.string.UnKnown));
                    }
                    holder.tvTypeAndFrom.setText(builder.toString());

                    BigDecimal bigDecimal = new BigDecimal(item.getReceiveTotalFee());
                    holder.tvCGNum.setText(DataTools.format2Decimals(bigDecimal.multiply(new BigDecimal("0.01")).toString()));

                    holder.tvState.setText(LocaleController.getString("AlreadyReceived", R.string.AlreadyReceive));
                    holder.tvTime.setText(item.getCreateTime());
                    break;
                }
            }
        }

        @Override
        public void loadData(int page) {
            super.loadData(page);
            requestRecords(page);
        }
    }

    private static class ViewHolder extends PageHolder {
        BackupImageView ivAvatar;
        ImageView ivAvatarDefault;
        TextView tvTypeAndFrom;
        TextView tvTime;
        TextView tvCGNum;
        TextView tvState;
        ImageView ivBest;

        ViewHolder(@NonNull View itemView) {
            super(itemView, 0);
            ivAvatar = itemView.findViewById(R.id.iv_avatar);
            ivAvatarDefault = itemView.findViewById(R.id.iv_default_avatar);
            tvTypeAndFrom = itemView.findViewById(R.id.tv_type_and_from);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvCGNum = itemView.findViewById(R.id.tv_CG_num);
            tvState = itemView.findViewById(R.id.tv_state);
            ivBest = itemView.findViewById(R.id.iv_best);
        }
    }
}
