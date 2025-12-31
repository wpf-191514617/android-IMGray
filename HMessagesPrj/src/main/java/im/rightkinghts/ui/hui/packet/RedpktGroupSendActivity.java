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
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.SpanUtils;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import im.rightkinghts.javaBean.hongbao.UnifyBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.DataTools;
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
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.hui.adapter.EditInputFilter;
import im.rightkinghts.ui.hui.adapter.InputNumberFilter;
import im.rightkinghts.ui.hui.mine.AboutAppActivity;
import im.rightkinghts.ui.hui.packet.bean.RepacketRequest;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletConfigBean;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.SegmenteView;
import im.rightkinghts.ui.utils.AesUtils;
import im.rightkinghts.ui.utils.number.StringUtils;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/3 11:54
 * @description: 发送红包界面
 */
public class RedpktGroupSendActivity extends BaseFragment {

    public static final int RPT_GROUP_NORMAL = 1000;
    public static final int RPT_GROUP_RANDOM = 1001;
    public static final int RPT_GROUP_EXCLUSIVE = 1002;

    private WalletAccountInfo accountInfo;
    private TLRPC.ChatFull chatFull;
    private XAlertDialog progressView;
    private TLRPC.User selectedUser = null;
    private TLRPC.Chat toChat;
    private Context mContext;

    private Button btnRptSend;
    private SegmenteView segRptType;
    private LinearLayout llTargetLayout;
    private LinearLayout llPersonLayout;
    // 红包金额
    private ImageView ivCoinLogo;
    private TextView tvRptTypeText;
    private EditText etRptAmountEditView;
    private TextView tvRptAmountHint;
    // 红包细节
    private TextView tvRptTargetText;
    private EditText etRptTargetEditView;
    private TextView tvRptTargetHint;
    private TextView tvRptTargetUnit;
    private TextView tvRptPersonName;

    private TextView tvRptTypeDesc;
    private EditText etRptGreetEditView;
    private TextView tvRptGreetHint;

    private TextView tvRptMountText;
    private TextView tvRpkPromt;
    private TextView tvHongbaoUnit;

    private LinearLayout llPayPassword;
    private TextView[] mTvPasswords;
    private TextView tvForgotPassword;

    private LinearLayout llSelectedLayout;
    private BackupImageView bivUserSelected;
    private TextView tvUserName;
    private TextView tvMoneyUnit;

    private List<Integer> mNumbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, -10, 0, -11));
    private int notEmptyTvCount;
    private int typeRpt = 1001;
    private int reqId = -1;

    public RedpktGroupSendActivity(Bundle args) {
        super(args);
    }

    public void setAccountInfo(WalletAccountInfo accountInfo) {
        this.accountInfo = accountInfo;
    }

    @Override
    public boolean onFragmentCreate() {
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
    public View createView(Context context) {
        mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_hongbao_group_send_layout, null, false);
        fragmentView.setBackgroundColor(0xFFFAFAFA);
        initActionBar();
        initView();
        updateView();

        return fragmentView;
    }

    @Override
    protected void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        super.onTransitionAnimationEnd(isOpen, backward);
        if (isOpen && accountInfo == null) {
            getAccountInfo();
        }
    }

    public void setToChat(TLRPC.Chat toChat) {
        this.toChat = toChat;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("redpacket_send", R.string.redpacket_send));
        actionBar.setTitleColor(0xffffffff);
        actionBar.setItemsBackgroundColor(0xffffffff, false);
        actionBar.setItemsBackgroundColor(0xffffffff, true);
        actionBar.setItemsColor(0xffffffff, false);
        actionBar.setItemsColor(0xffffffff, true);
        actionBar.setBackground(gameActionBarBackgroundDrawable);
        actionBar.setAllowOverlayTitle(true);
        //actionBar.setCastShadows(false);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.getBackButton().setOnClickListener(v -> finishFragment());

    }

    private void resetAmountPromt() {
        tvRpkPromt.setVisibility(View.GONE);
        tvRptTypeText.setTextColor(0xff000000);
        etRptAmountEditView.setTextColor(0xff000000);
        tvHongbaoUnit.setTextColor(0xff000000);
    }

    private void resetCountPromt() {
        tvRpkPromt.setVisibility(View.GONE);
        tvRptTargetText.setTextColor(0xff000000);
        etRptTargetEditView.setTextColor(0xff000000);
        tvRptTargetUnit.setTextColor(0xff000000);
    }

    private void showAmountPromt(String text) {
        tvRpkPromt.setVisibility(View.VISIBLE);
        tvRpkPromt.setText(text);
        tvRptTypeText.setTextColor(0xfffe5548);
        etRptAmountEditView.setTextColor(0xfffe5548);
        tvHongbaoUnit.setTextColor(0xfffe5548);
    }

    private void showCountPromt(String text) {
        tvRpkPromt.setVisibility(View.VISIBLE);
        if (!TextUtils.isEmpty(text)) {
            tvRpkPromt.setText(text);
        }
        tvRptTargetText.setTextColor(0xfffe5548);
        etRptTargetEditView.setTextColor(0xfffe5548);
        tvRptTargetUnit.setTextColor(0xfffe5548);
    }

    private boolean updateAmountPromt() {

        if (typeRpt == RPT_GROUP_NORMAL) {
            String sAmount = etRptAmountEditView.getText().toString().trim();
            if (sAmount.length() <= 0) {
                resetAmountPromt();
                return false;
            }
            BigDecimal amount = new BigDecimal(sAmount);
            int ret = amount.compareTo(new BigDecimal("0.01"));
            if (ret < 0) {
                if (BuildVars.EDITION == BuildVars.EDITION_PERSONAL) {
                    showAmountPromt(LocaleController.getString("redpacket_single_limit_personal", R.string.redpacket_single_limit_personal2));
                } else {
                    showAmountPromt(LocaleController.getString("redpacket_single_limit_enterprise", R.string.redpacket_single_limit_enterprise));
                }
                return false;
            }
            ret = amount.compareTo(new BigDecimal(BuildVars.MAX_REDPKT));
            if (ret > 0) {
                showAmountPromt(LocaleController.getString(R.string.SingleRedPacketAmoutCannotExceeds) + " " +
                        BuildVars.MAX_REDPKT +
                        LocaleController.getString(R.string.HotCoin));
                return false;
            }
            resetAmountPromt();

            String sCount = etRptTargetEditView.getText().toString().trim();
            if (sCount.length() <= 0) {
                resetCountPromt();
                return false;
            }
            int parseInt = Integer.parseInt(sCount);
            if (parseInt < 1 || parseInt > 500) {
                showCountPromt(LocaleController.getString("redpacket_number_not_zero", R.string.redpacket_number_not_zero));
                return false;
            }
            resetCountPromt();

            ret = amount.multiply(new BigDecimal(sCount)).compareTo(new BigDecimal(BuildVars.MAX_REDPKT));
            if (ret > 0) {
                showAmountPromt(LocaleController.getString(R.string.SingleRedPacketAmoutCannotExceeds) + " " +
                        BuildVars.MAX_REDPKT +
                        LocaleController.getString(R.string.HotCoin));
                showCountPromt("");
                return false;
            }
            resetAmountPromt();
            resetCountPromt();
            return true;

        } else if (typeRpt == RPT_GROUP_RANDOM) {
            String sAmount = etRptAmountEditView.getText().toString().trim();
            if (sAmount.length() <= 0) {
                resetAmountPromt();
                return false;
            }
            // 获取总金额
            BigDecimal amount = new BigDecimal(sAmount);
            int ret = amount.compareTo(new BigDecimal(BuildVars.MAX_REDPKT));
            if (ret > 0) {
                showAmountPromt(LocaleController.getString(R.string.SingleRedPacketAmoutCannotExceeds) + " " +
                        BuildVars.MAX_REDPKT +
                        LocaleController.getString(R.string.HotCoin));
                return false;
            } else {
                resetAmountPromt();
            }

            String count = etRptTargetEditView.getText().toString();
            if (count.length() <= 0) {
                resetCountPromt();
                return false;
            }

            int parseInt = Integer.parseInt(count);
            if (parseInt < 1 || parseInt > 500) {
                showCountPromt(LocaleController.getString("redpacket_number_not_zero", R.string.redpacket_number_not_zero));
                return false;
            }
            resetCountPromt();

            BigDecimal multiply = amount.divide(new BigDecimal(count), 6, RoundingMode.CEILING);
            ret = multiply.compareTo(new BigDecimal("0.01"));
            if (ret < 0) {
                if (BuildVars.EDITION == BuildVars.EDITION_PERSONAL) {
                    showAmountPromt(LocaleController.getString("redpacket_single_limit_personal", R.string.redpacket_single_limit_personal));
                    showCountPromt("");
                } else {
                    showAmountPromt(LocaleController.getString("redpacket_single_limit_enterprise", R.string.redpacket_single_limit_enterprise));
                    showCountPromt("");
                }
                return false;
            }
            resetAmountPromt();
            resetCountPromt();
            return true;

        } else if (typeRpt == RPT_GROUP_EXCLUSIVE) {
            String sAmount = etRptAmountEditView.getText().toString().trim();
            if (sAmount.length() <= 0) {
                resetAmountPromt();
                return false;
            }
            BigDecimal amount = new BigDecimal(sAmount);
            int ret = amount.compareTo(new BigDecimal("0.01"));
            if (ret < 0) {
                showAmountPromt(LocaleController.getString("redpacket_single_limit_personal", R.string.redpacket_single_limit_personal3));
                return false;
            }
            ret = amount.compareTo(new BigDecimal("100000"));
            if (ret > 0) {
                showAmountPromt(LocaleController.getString(R.string.SingleRedPacketAmoutCannotExceeds) + " " +
                        BuildVars.MAX_REDPKT +
                        LocaleController.getString(R.string.HotCoin));
                return false;
            }

            resetAmountPromt();
            return selectedUser != null;
        }

        return false;
    }

    private void updateView() {
        etRptAmountEditView.setText("");
        etRptGreetEditView.setText("");
        etRptTargetEditView.setText("");

        selectedUser = null;

        resetAmountPromt();
        resetCountPromt();

        if (typeRpt == RPT_GROUP_NORMAL) {
            tvRptTypeText.setVisibility(View.VISIBLE);
            ivCoinLogo.setVisibility(View.INVISIBLE);
            tvRptTypeText.setText(LocaleController.getString("repacket_single_amount", R.string.repacket_single_amount));
            tvRptAmountHint.setText(LocaleController.getString("redpacket_amount", R.string.redpacket_amount));
        } else if (typeRpt == RPT_GROUP_RANDOM) {
            tvRptTypeText.setVisibility(View.VISIBLE);
            ivCoinLogo.setVisibility(View.INVISIBLE);
            tvRptTypeText.setText(LocaleController.getString("redpacket_total_amount", R.string.redpacket_total_amount));
            tvRptAmountHint.setText(LocaleController.getString("redpacket_amount", R.string.redpacket_amount));
        } else if (typeRpt == RPT_GROUP_EXCLUSIVE) {
            // tvRptTypeText.setText(LocaleController.getString("redpacket_group_amount", R.string.redpacket_group_amount));
            tvRptTypeText.setVisibility(View.INVISIBLE);
            ivCoinLogo.setVisibility(View.VISIBLE);
            tvRptAmountHint.setText(LocaleController.getString("redpacket_amount", R.string.redpacket_amount));
        }

        if (typeRpt == RPT_GROUP_NORMAL) {
            tvRptTargetText.setText(LocaleController.getString("redpacket_count", R.string.redpacket_count));
            tvRptTargetUnit.setText(LocaleController.getString("redpacket_each", R.string.redpacket_each));
            tvRptTargetHint.setText(LocaleController.formatString("group_person_number", R.string.group_person_number, chatFull != null ? chatFull.participants_count : 0));
            llTargetLayout.setVisibility(View.VISIBLE);
            llPersonLayout.setVisibility(View.GONE);
        } else if (typeRpt == RPT_GROUP_RANDOM) {
            tvRptTargetText.setText(LocaleController.getString("redpacket_count", R.string.redpacket_count));
            tvRptTargetUnit.setText(LocaleController.getString("redpacket_each", R.string.redpacket_each));
            tvRptTargetHint.setText(LocaleController.formatString("group_person_number", R.string.group_person_number, chatFull != null ? chatFull.participants_count : 0));
            llTargetLayout.setVisibility(View.VISIBLE);
            llPersonLayout.setVisibility(View.GONE);
        } else if (typeRpt == RPT_GROUP_EXCLUSIVE) {
            tvRptTargetText.setText(LocaleController.getString("redpacket_recipients", R.string.redpacket_recipients));
            tvRptTargetHint.setText(LocaleController.getString("redpacket_choose_person", R.string.redpacket_choose_person));
            tvRptTargetUnit.setText(LocaleController.getString("redpacket_each", R.string.redpacket_each));
            llTargetLayout.setVisibility(View.GONE);
            llPersonLayout.setVisibility(View.VISIBLE);

            llSelectedLayout.setVisibility(View.GONE);
            tvRptPersonName.setVisibility(View.VISIBLE);
        }

        if (typeRpt == RPT_GROUP_NORMAL) {
            // tvRptTypeDesc.setText(LocaleController.getString("redpacket_equal_per", R.string.redpacket_equal_per));
            tvRptTypeDesc.setText("");
        } else if (typeRpt == RPT_GROUP_RANDOM) {
            tvRptTypeDesc.setText("");
            // tvRptTypeDesc.setText(LocaleController.getString("redpacket_random", R.string.redpacket_random));
        } else if (typeRpt == RPT_GROUP_EXCLUSIVE) {
            tvRptTypeDesc.setText(LocaleController.getString("redpacket_special", R.string.redpacket_special));
        }
    }

    @SuppressLint("SetTextI18n")
    private void initView() {

        segRptType = fragmentView.findViewById(R.id.segRptType);
        llPersonLayout = fragmentView.findViewById(R.id.llPersonLayout);
        llTargetLayout = fragmentView.findViewById(R.id.llTargetLayout);
        llSelectedLayout = fragmentView.findViewById(R.id.ll_selected_layout);
        bivUserSelected = fragmentView.findViewById(R.id.iv_user_selected);
        tvUserName = fragmentView.findViewById(R.id.tv_user_name);
        tvRptMountText = fragmentView.findViewById(R.id.tvRptMountText);
        ivCoinLogo = fragmentView.findViewById(R.id.ivCoinLogo);
        tvRptTypeText = fragmentView.findViewById(R.id.tvRptTypeText);
        etRptAmountEditView = fragmentView.findViewById(R.id.etRptAmountEditView);
        tvRptAmountHint = fragmentView.findViewById(R.id.tvRptAmountHint);
        tvRpkPromt = fragmentView.findViewById(R.id.tvRpkPromt);
        tvHongbaoUnit = fragmentView.findViewById(R.id.tvHongbaoUnit);
        tvRptTargetText = fragmentView.findViewById(R.id.tvRptTargetText);
        etRptTargetEditView = fragmentView.findViewById(R.id.etRptTargetEditView);
        tvRptTargetHint = fragmentView.findViewById(R.id.tvRptTargetHint);
        tvRptTargetUnit = fragmentView.findViewById(R.id.tvRptTargetUnit);
        tvRptPersonName = fragmentView.findViewById(R.id.tvRptPersonName);
        tvRptTypeDesc = fragmentView.findViewById(R.id.tvRptTypeDesc);
        etRptGreetEditView = fragmentView.findViewById(R.id.etRptGreetEditView);
        tvRptGreetHint = fragmentView.findViewById(R.id.tvRptGreetHint);
        btnRptSend = fragmentView.findViewById(R.id.btnRptSend);
        tvMoneyUnit = fragmentView.findViewById(R.id.tvMoneyUnit);

        tvRpkPromt.setVisibility(View.GONE);
        segRptType.setOnSelectionChangedListener(checkedId -> {
            /*if (checkedId % 3 == 1) {
                typeRpt = RPT_GROUP_RANDOM;
            } else if (checkedId % 3 == 2) {
                typeRpt = RPT_GROUP_NORMAL;
            } else if (checkedId % 3 == 0) {
                typeRpt = RPT_GROUP_EXCLUSIVE;
            }*/

            int parseInt = Integer.parseInt(segRptType.getChecked());
            if (parseInt == 0) {
                typeRpt = RPT_GROUP_RANDOM;
            } else if (parseInt == 1) {
                typeRpt = RPT_GROUP_NORMAL;
            } else if (parseInt == 2) {
                typeRpt = RPT_GROUP_EXCLUSIVE;
            }
            updateView();
        });

        tvHongbaoUnit.setText(LocaleController.getString(R.string.UnitCNY));
        tvMoneyUnit.setText(LocaleController.getString(R.string.UnitCNY));

        String[] items = {LocaleController.getString("redpacket_group_random", R.string.redpacket_group_random), LocaleController.getString("redpacket_group_common", R.string.redpacket_group_common), LocaleController.getString("redpacket_group_exclusive", R.string.redpacket_group_exclusive)};
        String[] values = {"0", "1", "2"};

        try {
            segRptType.setItems(items, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
        tvRptGreetHint.setText(LocaleController.getString("redpacket_greetings_tip", R.string.redpacket_greetings_tip));

        etRptAmountEditView.setFilters(new InputFilter[]{new EditInputFilter()});

        etRptAmountEditView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 更新总金额
                tvRptAmountHint.setText(s.length() > 0 ? "" : LocaleController.getString("redpacket_amount", R.string.redpacket_amount));
                updateTotal();

                if (updateAmountPromt()) {
                    btnRptSend.setEnabled(true);
                    //btnRptSend.setBackground(Theme.createSimpleSelectorRoundRectDrawable(AndroidUtilities.dp(8), 0xFFFE5548, 0xFFB55342));
                } else {
                    //btnRptSend.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), 0xFFE58492));
                    btnRptSend.setEnabled(false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        etRptTargetEditView.setFilters(new InputFilter[]{new InputNumberFilter(-1)});
        etRptTargetEditView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvRptTargetHint.setText(s.length() > 0 ? "" : LocaleController.formatString("group_person_number", R.string.group_person_number, chatFull != null ? chatFull.participants_count : 0));
                updateTotal();

                if (updateAmountPromt()) {
                    btnRptSend.setEnabled(true);
                    //btnRptSend.setBackground(Theme.createSimpleSelectorRoundRectDrawable(AndroidUtilities.dp(8), 0xFFFE5548, 0xFFB55342));
                } else {
                    //btnRptSend.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), 0xFFE58492));
                    btnRptSend.setEnabled(false);
                }

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        etRptGreetEditView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    tvRptGreetHint.setText("");
                } else {
                    tvRptGreetHint.setText(LocaleController.getString("redpacket_greetings_tip", R.string.redpacket_greetings_tip));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        llPersonLayout.setOnClickListener(v -> {
            // TODO: 2020/1/14 选择联系人
            SelecteContactsActivity selectedContactActivity = new SelecteContactsActivity(null);
            selectedContactActivity.setChatInfo(chatFull);
            //selectedContactActivity.setParticipants(chatFull.participants.participants);
            selectedContactActivity.setDelegate(user -> {
                if (user != null) {
                    selectedUser = user;
                    if (updateAmountPromt()) {
                        btnRptSend.setEnabled(true);
                        //btnRptSend.setBackground(Theme.createSimpleSelectorRoundRectDrawable(AndroidUtilities.dp(8), 0xFFFE5548, 0xFFB55342));
                    } else {
                        //btnRptSend.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), 0xFFE58492));
                        btnRptSend.setEnabled(false);
                    }

                    llSelectedLayout.setVisibility(View.VISIBLE);
                    tvRptPersonName.setVisibility(View.GONE);

                    AvatarDrawable avatarDrawable = new AvatarDrawable();
                    avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                    avatarDrawable.setInfo(user);
                    bivUserSelected.setRoundRadius(AndroidUtilities.dp(32));
                    bivUserSelected.getImageReceiver().setCurrentAccount(currentAccount);
                    bivUserSelected.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);

                    tvUserName.setText(user.first_name);
                }
            });
            presentFragment(selectedContactActivity);
        });

        //btnRptSend.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), 0xFFE58492));
        btnRptSend.setEnabled(false);
        btnRptSend.setOnClickListener(v -> {
            createPayAlert(accountInfo.getCashAmount() / 100);
        });

        tvRptTargetHint.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
        tvRptAmountHint.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
        tvRptPersonName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
        tvRptGreetHint.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
        btnRptSend.setText(LocaleController.getString(R.string.redpacket_add_money));

        ((TextView) fragmentView.findViewById(R.id.tvTimeoutDesc)).setText(LocaleController.getString(R.string.RedPacketsWillReturnWhenNotReceivedIn24Hours));
    }

    @SuppressLint("SetTextI18n")
    private void updateTotal() {
        if (typeRpt == RPT_GROUP_NORMAL) {
            if (TextUtils.isEmpty(etRptAmountEditView.getText())) {
                tvRptMountText.setText("0.00");
                return;
            }
            if (TextUtils.isEmpty(etRptTargetEditView.getText())) {
                tvRptMountText.setText("0.00");
                return;
            }
            String strSingal = etRptAmountEditView.getText().toString().trim();
            String strCount = etRptTargetEditView.getText().toString().trim();
            BigDecimal bigSingal = new BigDecimal(strSingal);
            BigDecimal bitCount = new BigDecimal(strCount);

            tvRptMountText.setText(DataTools.format2Decimals(bigSingal.multiply(bitCount).toString()));
        } else if (typeRpt == RPT_GROUP_RANDOM) {
            if (TextUtils.isEmpty(etRptAmountEditView.getText())) {
                tvRptMountText.setText("0.00");
                return;
            }
            /*if (TextUtils.isEmpty(etRptTargetEditView.getText())) {
                tvRptMountText.setText("0.00");
                return;
            }*/

            tvRptMountText.setText(DataTools.format2Decimals(etRptAmountEditView.getText().toString().trim()));

        } else if (typeRpt == RPT_GROUP_EXCLUSIVE) {
            if (TextUtils.isEmpty(etRptAmountEditView.getText())) {
                tvRptMountText.setText("0.00");
                return;
            }
            tvRptMountText.setText(DataTools.format2Decimals(etRptAmountEditView.getText().toString().trim()));

        }
    }

    @SuppressLint({"SetTextI18n", "DefaultLocale"})
    private void createPayAlert(double balance) {

        BottomSheet.Builder builder = new BottomSheet.Builder(getParentActivity());
        builder.setApplyTopPadding(false);
        builder.setApplyBottomPadding(false);
        View sheet = LayoutInflater.from(getParentActivity()).inflate(R.layout.layout_hongbao_pay_pwd, null, false);
        builder.setCustomView(sheet);

        ImageView ivAlertClose = sheet.findViewById(R.id.ivAlertClose);
        ivAlertClose.setOnClickListener(v -> dismissCurrentDialog());

        TextView tvTitle = sheet.findViewById(R.id.tvTitle);
        if (typeRpt == RPT_GROUP_EXCLUSIVE) {
//            tvTitle.setText("专属红包，总金额");
//             tvTitle.setText(LocaleController.getString(R.string.redpacket_group_exclusive) + LocaleController.getString(R.string.Comma) + LocaleController.getString(R.string.HotCoinTotal));
            tvTitle.setText(LocaleController.getString(R.string.redpacket_group_exclusive));
        } else {
//            tvTitle.setText(String.format("%s个红包，总金额", etRptTargetEditView.getText().toString().trim()));
            tvTitle.setText(String.format("%s" + LocaleController.getString(R.string.redpacket_each) + LocaleController.getString(R.string.RedPacket) + LocaleController.getString(R.string.Comma) + LocaleController.getString(R.string.HotCoinTotal)
                    , etRptTargetEditView.getText().toString().trim()));
        }

        TextView tvShowMoneyView = sheet.findViewById(R.id.tvShowMoneyView);
        tvShowMoneyView.setTextColor(0xFFFE5548);
        tvShowMoneyView.setText(DataTools.format2Decimals(tvRptMountText.getText().toString().trim()));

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
        spanTvBalance.setForegroundColor(0xff000000)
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
                    int total = new BigDecimal(tvRptMountText.getText().toString().trim()).multiply(new BigDecimal("100")).intValue();
                    String count = etRptTargetEditView.getText().toString().trim();
                    sendRedpacket(String.valueOf(total), encrypt, toChat.id, toChat.title, typeRpt == RPT_GROUP_EXCLUSIVE ? 1 : Integer.parseInt(count));
                }
            } else if (position == 11) {
                if (notEmptyTvCount == mTvPasswords.length) {
                    tvForgotPassword.setText(LocaleController.getString("PasswordRecovery", R.string.PasswordRecovery));
                    tvForgotPassword.setTextColor(0xFF268CFF);
                    tvForgotPassword.setEnabled(true);

                    llPayPassword.setBackgroundResource(R.drawable.shape_pay_password_bg);
                    llPayPassword.setDividerDrawable(getParentActivity().getResources().getDrawable(R.drawable.shape_pay_password_divider));

                    for (TextView mTvPassword : mTvPasswords) {
                        mTvPassword.setTextColor(0xFF000000);
                    }
                }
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

    private void finish() {
        AndroidUtilities.runOnUIThread(this::finishFragment);
    }

    /**
     * 获取账户信息
     */
    private void getAccountInfo() {
        progressView = new XAlertDialog(getParentActivity(), 5);
        TLRPCWallet.TL_getPaymentAccountInfo req = new TLRPCWallet.TL_getPaymentAccountInfo();
        reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                progressView.dismiss();
                WalletDialogUtil.showConfirmBtnWalletDialog(
                        RedpktGroupSendActivity.this,
                        WalletErrorUtil.getErrorDescription(LocaleController.formatString("SystemIsBusyAndTryAgainLater", R.string.SystemIsBusyAndTryAgainLater), error.text),
                        true, (DialogInterface.OnDismissListener) dialog -> finish());
            } else {
                progressView.dismiss();
                if (response instanceof TLRPCWallet.TL_paymentAccountInfoNotExist) {
                    WalletDialogUtil.showWalletDialog(
                            RedpktGroupSendActivity.this,
                            "",
//                            LocaleController.formatString("AccountInfoNotCompleted", R.string.AccountInfoNotCompleted, "发送红包", "发送红包"),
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
                                    RedpktGroupSendActivity.this,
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
                                    RedpktGroupSendActivity.this,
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
                                    RedpktGroupSendActivity.this,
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
                                    RedpktGroupSendActivity.this,
                                    "",
                                    LocaleController.getString("PayPasswordNor", R.string.PayPasswordNor),
                                    LocaleController.getString("Close", R.string.Close),
                                    LocaleController.getString("redpacket_goto_set", R.string.redpacket_goto_set),
                                    (dialogInterface, i) -> finish(),
                                    (dialogInterface, i) -> AndroidUtilities.runOnUIThread(() -> {
                                        //presentFragment(new PayPasswordStepOneEnterUserInfoActivity(TYPE_PAY_PASSWORD_SET, this));
                                    }),
                                    dialog -> finish()
                            );
                            return;
                        }
                    } else {
                        WalletDialogUtil.showConfirmBtnWalletDialog(
                                RedpktGroupSendActivity.this,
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
     * 发送群红包
     *
     * @param
     * @return
     *
     * @date 2020/1/13 19:40
     */
    private void sendRedpacket(String total, String pwd, int chatId, String chatName, int count) {
        TLRPCRedpacket.CL_messages_sendRptTransfer req = new TLRPCRedpacket.CL_messages_sendRptTransfer();
        req.flags = 3;
        req.trans = 0;
        req.type = 0;

        TLRPC.InputPeer inputPeer = new TLRPC.TL_inputPeerChannel();
        inputPeer.channel_id = toChat.id;
        inputPeer.access_hash = toChat.access_hash;
        req.peer = inputPeer;

        RepacketRequest bean = new RepacketRequest();
        bean.setOutTradeNo("android_" + getUserConfig().clientUserId + StringUtils.getRandomString(16) + getConnectionsManager().getCurrentTime());
        bean.setNonceStr(StringUtils.getRandomString(32));
        bean.setBody(String.format(LocaleController.formatString("redpacket_send_in_group", R.string.redpacket_send_in_group, chatName)));
        bean.setDetail("");
        bean.setAttach("");
        bean.setTotalFee(total);
        bean.setTradeType(UnifyBean.TRADE_REDPKG_TYPE);
        bean.setRemarks(TextUtils.isEmpty(etRptGreetEditView.getText()) ? "" : etRptGreetEditView.getText().toString().trim());
        bean.setInitiator(String.valueOf(getUserConfig().getClientUserId()));
        bean.setPayPassWord(pwd);
        bean.setBusinessKey(UnifyBean.BUSINESS_KEY_REDPACKET);
        bean.setRecipient(String.valueOf(chatId));
        bean.setVersion(UnifyBean.REDPACKET_TRANSFER_API_VERSION);

        if (typeRpt == RPT_GROUP_NORMAL) {
            bean.setRedType(UnifyBean.REDPKG_GROUP_TYPE);
            bean.setGrantType(UnifyBean.REDPKG_SEND_FIXAMOUNT_TYPE);
        } else if (typeRpt == RPT_GROUP_RANDOM) {
            bean.setRedType(UnifyBean.REDPKG_GROUP_TYPE);
            bean.setGrantType(UnifyBean.REDPKG_SEND_RANDOM_TYPE);
        } else if (typeRpt == RPT_GROUP_EXCLUSIVE) {
            bean.setRedType(UnifyBean.REDPKG_GROUP_PERSON_TYPE);
            bean.setGrantType(UnifyBean.REDPKG_SEND_FIXAMOUNT_TYPE);
        }
        bean.setGroups(String.valueOf(chatId));
        bean.setGroupsName(chatName);
        if (typeRpt == RPT_GROUP_NORMAL) {
            String singal = new BigDecimal(etRptAmountEditView.getText().toString().trim()).multiply(new BigDecimal("100")).toString();
            bean.setFixedAmount(singal);
        } else {
            bean.setFixedAmount(total);
        }
        if (typeRpt == RPT_GROUP_EXCLUSIVE) {
            if (selectedUser != null) {
                bean.setRecipient(String.valueOf(selectedUser.id));
            }
        }
        bean.setNumber(count);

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
                                    RedpktGroupSendActivity.this,
                                    "",
                                    LocaleController.getString("BalanceIsNotEnough", R.string.BalanceIsNotEnough),
                                    LocaleController.getString(R.string.ChangeHotCoinCount),
                                    LocaleController.getString(R.string.ChargeAmount),
                                    (dialogInterface, i) -> {
                                        etRptAmountEditView.requestFocus();
                                        etRptAmountEditView.setSelection(etRptAmountEditView.getText().length());
                                        AndroidUtilities.runOnUIThread(() -> AndroidUtilities.showKeyboard(etRptAmountEditView), 300);

                                    },
                                    (dialogInterface, i) -> {
//                                        presentFragment(new RechargeActivityEdtion2());
                                    },
                                    null
                            );
                            walletDialog.getNegativeButton().setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
                        });
                    } else if ("ACCOUNT_HAS_BEEN_FROZEN_CODE".equals(error.text) || "PAY_PASSWORD_MAX_ACCOUNT_FROZEN".equals(error.text)) {
                        dismissCurrentDialog();
                        WalletDialogUtil.showWalletDialog(
                                RedpktGroupSendActivity.this,
                                "",
                                WalletErrorUtil.getErrorDescription(error.text),
                                LocaleController.getString("Confirm", R.string.Confirm),
                                LocaleController.getString("ContactCustomerService", R.string.ContactCustomerService),
                                null,
//                                (dialogInterface, i) -> performService(RedpktGroupSendActivity.this),
                                (dialogInterface, i) -> presentFragment(new AboutAppActivity()),
                                null
                        );
                    }
                    //单个红包金额超过上限
                    else if (error.text.contains("EXCEED_RED_PACKET_ONCE_MAX_MONEY")) {
                        dismissCurrentDialog();
                        WalletDialogUtil.showSingleBtnWalletDialog(
                                RedpktGroupSendActivity.this,
                                WalletErrorUtil.getErrorDescription(error.text),
                                LocaleController.getString("Confirm", R.string.Confirm),
                                false,
                                (dialogInterface, i) -> etRptAmountEditView.setText(""),
                                null
                        );
                    } else {
                        dismissCurrentDialog();
                        WalletErrorUtil.parseErrorDialog(RedpktGroupSendActivity.this, error.text);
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

    public void setParticipants(TLRPC.ChatFull chatFull) {
        this.chatFull = chatFull;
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
