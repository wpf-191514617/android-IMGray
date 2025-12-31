package im.rightkinghts.ui.hui.cdnvip;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.UiThread;
import androidx.recyclerview.widget.GridLayoutManager;

import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.ScreenUtils;
import com.blankj.utilcode.util.SpanUtils;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DataTools;
import im.rightkinghts.javaBean.cdnVip.CdnVipInfoBean;
import im.rightkinghts.javaBean.cdnVip.CdnVipUnitPriceBean;
import im.rightkinghts.tgnet.ParamsUtil;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCCdn;
import im.rightkinghts.tgnet.TLRPCFriendsHub;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.ActionBarMenuItem;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.adapter.KeyboardAdapter;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hui.mine.AboutAppActivity;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletConfigBean;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.MryLinearLayout;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.AesUtils;
import im.rightkinghts.ui.utils.number.NumberUtil;
import im.rightkinghts.ui.fragments.MeFragmentV2;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/3/2 3:00 PM
 * @last-modify-date: 2021/3/2 3:00 PM
 * @description: Cdn Vip中心
 */
public class CdnVipCenterActivity extends BaseFragment implements CdnVipDetailsActivity.Delegate {

    @BindView(R.id.actionBarContainer)
    FrameLayout actionBarContainer;
    @BindView(R.id.ivAvatar)
    BackupImageView ivAvatar;
    @BindView(R.id.tvUserName)
    MryTextView tvUserName;
    @BindView(R.id.llBottom)
    View llBottom;
    @BindView(R.id.ivBgTop)
    ImageView ivBgTop;
    @BindView(R.id.ivBgBottom)
    ImageView ivBgBottom;
    @BindView(R.id.tvVipTop)
    MryTextView tvVipTop;
    @BindView(R.id.tvStatusOrTime)
    MryTextView tvStatusOrTime;
    @BindView(R.id.card)
    View card;
    @BindView(R.id.tvTime)
    MryTextView tvTime;
    @BindView(R.id.tvUnitPrice)
    MryTextView tvUnitPrice;
    @BindView(R.id.tvTips)
    MryTextView tvTips;
    @BindView(R.id.btn)
    MryTextView btn;
    @BindView(R.id.tvTeQuan)
    MryTextView tvTeQuan;
    @BindView(R.id.rv)
    RecyclerListView rv;
    @BindView(R.id.tvBottomTips)
    TextView tvBottomTips;

    private LinearLayout llPayPassword;
    private TextView[] mTvPasswords;
    private TextView tvForgotPassword;
    private int notEmptyTvCount;
    private List<Integer> mNumbers = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, -10, 0, -11));

    private PageSelectionAdapter<Integer, PageHolder> adapter;
    private TLRPC.User user;
    private CdnVipInfoBean cdnVipInfoBean;
    private WalletAccountInfo accountInfo;
    private String cdnPrice;


    @Override
    public boolean onFragmentCreate() {
        user = getMessagesController().getUser(getUserConfig().getClientUserId());
        return user != null;
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_cdn_vip_center, null, false);
        useButterKnife();
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar(fragmentView.findViewById(R.id.actionBarContainer));
        initView(context);
        initRv(context);
        fragmentView.postDelayed(this::getUserCdnVipInfo, 300);
        return fragmentView;
    }

    private void initActionBar(View container) {
        actionBar.setAddToContainer(false);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setBackgroundColor(0);
        actionBar.setTitle(LocaleController.getString(R.string.VipCenter));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else {
                    presentFragment(new CdnVipDetailsActivity(cdnVipInfoBean).setDelegate(CdnVipCenterActivity.this));
                }
            }
        });
        ActionBarMenu menuView = actionBar.createMenu();
        ActionBarMenuItem item = menuView.addItem(1, LocaleController.getString(R.string.MemberDetails));
        ((TextView) item.getContentView()).setTypeface(null);
        ((TextView) item.getContentView()).setTextSize(14);
        actionBarContainer.addView(actionBar, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM));
    }

    private void initView(Context context) {
        ivAvatar.setRoundRadius(AndroidUtilities.dp(8));
        ivAvatar.setImage(ImageLocation.getForUser(user, false), "65_65", new AvatarDrawable(user), user);
        tvUserName.setText(UserObject.getName(user));
        tvVipTop.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        llBottom.bringToFront();
        if (Theme.getCurrentTheme() != null && Theme.getCurrentTheme().isDark()) {
            ivBgTop.setColorFilter(new PorterDuffColorFilter(AndroidUtilities.alphaColor(0.1f, Theme.getColor(Theme.key_windowBackgroundGray)),
                    PorterDuff.Mode.MULTIPLY));
            ivBgBottom.setColorFilter(new PorterDuffColorFilter(AndroidUtilities.alphaColor(0.1f, Theme.getColor(Theme.key_windowBackgroundGray)),
                    PorterDuff.Mode.MULTIPLY));
        }
        if (ScreenUtils.getAppScreenHeight() >= 2340) {
            int size = ScreenUtils.getScreenHeight() - AndroidUtilities.dp(160);
            llBottom.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, size));
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tvBottomTips.getLayoutParams();
            lp.height = 0;
            lp.weight = 1;
            tvBottomTips.setLayoutParams(lp);
        }
        card.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvTips.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        tvBottomTips.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        SpanUtils.with(tvTime)
                .append("30")
                .setFontSize(45, true)
                .append(LocaleController.getString(R.string.TimeUnitOfDay))
                .setFontSize(20, true)
                .setVerticalAlign(SpanUtils.ALIGN_BOTTOM)
                .create();
        SpanUtils.with(tvBottomTips)
                .append(LocaleController.getString(R.string.CdbVipBottomTips1))
                .append(LocaleController.getString(R.string.AppVIPMembershipAgreement))
                .setClickSpan(new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        // TODO: 2021/3/4
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        ds.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
                        ds.setUnderlineText(true);
                    }
                })
                .append(LocaleController.getString(R.string.CdbVipBottomTips3))
                .append(LocaleController.getString(R.string.CdbVipBottomTips2) + LocaleController.getString(R.string.MemberServiceAgreement))
                .setClickSpan(new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        // TODO: 2021/3/4
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        ds.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
                        ds.setUnderlineText(true);
                    }
                })
                .create();
    }

    private void initRv(Context context) {
        rv.setLayoutManager(new GridLayoutManager(context, 2));
        adapter = new PageSelectionAdapter<Integer, PageHolder>(context) {
            @NonNull
            @Override
            public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
                return new PageHolder(LayoutInflater.from(getContext()).inflate(R.layout.item_cdb_vip_center, parent, false));
            }

            @Override
            public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull Integer item) {
                final MryLinearLayout card = (MryLinearLayout) holder.itemView;
                card.setBorderColor(Theme.getColor(Theme.key_divider));
                card.setBorderWidth(1);
                card.setRadius(AndroidUtilities.dp(5));
                card.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                holder.setTextColorThemeGray(R.id.tv1);
                holder.setTextColorThemeGray(R.id.tv2);
                if (position == 0 || position == 1) {
                    holder.setGone(R.id.tv2, false);
                    holder.setImageResId(R.id.iv, position == 0 ? R.mipmap.cv_center_tequan1 : R.mipmap.cv_center_tequan2);
                    holder.setText(R.id.tv1,
                            position == 0
                                    ? LocaleController.getString(R.string.CdnVipTeQuan1)
                                    : LocaleController.getString(R.string.CdnVipTeQuan2));
                    holder.setText(R.id.tv2,
                            position == 0
                                    ? LocaleController.getString(R.string.CdnVipTeQuan1_1)
                                    : LocaleController.getString(R.string.CdnVipTeQuan2_1));
                } else {
                    holder.setImageResId(R.id.iv, position == 2 ? R.mipmap.cv_center_tequan3 : R.mipmap.cv_center_tequan4);
                    holder.setText(R.id.tv1,
                            position == 2
                                    ? LocaleController.getString(R.string.CdnVipTeQuan3)
                                    : LocaleController.getString(R.string.CdnVipTeQuan4));
                    holder.setGone(R.id.tv2, true);
                }
            }

            @Override
            protected boolean isEnableForChild(@NonNull PageHolder holder) {
                return false;
            }
        };
        adapter.setData(new ArrayList<>(Arrays.asList(0, 1, 2, 3)));
        rv.setAdapter(adapter);
    }

    /**
     * 获取用户cdn vip信息
     */
    private void getUserCdnVipInfo() {
        TLRPCCdn.TL_getUserCdnVipInfo req = new TLRPCCdn.TL_getUserCdnVipInfo();
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequestsForGuid(classGuid));
        progressDialog.show();
        final int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            parseCdnVipInfo(progressDialog, error, response, 0);
        });
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
    }

    /**
     * 处理返回的用户vip信息
     *
     * @param progressDialog 加载对话框
     * @param error          错误
     * @param response       服务器应答数据
     * @param type           0：需要去获取{@link #getCdnVipUnitPrice(AlertDialog)}方法    1：直接进行结果处理
     */
    @UiThread
    private void parseCdnVipInfo(final AlertDialog progressDialog, TLRPC.TL_error error, TLObject response, int type) {
        AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                if (progressDialog != null) {
                    progressDialog.dismiss();
                }
                parseError(0, error.text);
            } else if (response instanceof TLRPCCdn.TL_userCdnVipInfo) {
                try {
                    cdnVipInfoBean = GsonUtils.fromJson(((TLRPCCdn.TL_userCdnVipInfo) response).vip_info.data, CdnVipInfoBean.class);
                    setViewData();
                    if (type == 0) {
                        getCdnVipUnitPrice(progressDialog);
                    }
                    //直接进行结果处理
                    else if (type == 1) {
                        if (progressDialog != null) {
                            progressDialog.dismiss();
                        }
                        WalletDialogUtil.showConfirmBtnWalletDialog(CdnVipCenterActivity.this,
                                LocaleController.getString(R.string.AppCdnVipOpenSuccess), true,
                                null, null);
                        /**
                         * 更新{@link MeFragmentV2}中的用户名旁的vip图标
                         */
                        getNotificationCenter().postNotificationName(NotificationCenter.cdnVipBuySuccess);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (progressDialog != null) {
                        progressDialog.dismiss();
                    }
                    parseError(0, e.getMessage());
                }
            }
        });
    }

    /**
     * 修改UI数据
     */
    @SuppressLint("SetTextI18n")
    private void setViewData() {
        if (cdnVipInfoBean != null && cdnVipInfoBean.cdnVipIsAvailable()) {
            btn.setText(LocaleController.getString(R.string.SeeCdnVipDetails));
            tvVipTop.setBackgroundResource(R.mipmap.cv_center_top_is_vip_true);
            tvVipTop.setTextColor(0xffAC6E1D);
            tvStatusOrTime.setText(LocaleController.getString(R.string.AlreadyIsCdnVip));
            if (cdnVipInfoBean.isAutoPay()) {
                tvTips.setText(LocaleController.getString(R.string.CdnVipCenterTips2));
            } else {
                tvTips.setText(LocaleController.getString(R.string.CdnVipExpirationTime) + cdnVipInfoBean.getEndTimeFormat());
            }
        } else {
            btn.setText(LocaleController.getString(R.string.OpenAppVIPNow));
            tvVipTop.setBackgroundResource(R.mipmap.cv_center_top_is_vip_false);
            tvVipTop.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            tvStatusOrTime.setText(LocaleController.getString(R.string.ChooseTheOpeningTime));
            tvTips.setText(LocaleController.getString(R.string.CdnVipCenterTips));
        }
    }

    /**
     * 获取cnd vip的单价
     */
    @SuppressLint("SetTextI18n")
    private void getCdnVipUnitPrice(final AlertDialog progressDialog) {
        TLRPCFriendsHub.TL_GetOtherConfig req = new TLRPCFriendsHub.TL_GetOtherConfig();
        final int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (progressDialog != null) {
                progressDialog.dismiss();
            }
            if (error != null) {
                parseError(0, error.text);
            } else {
                TLRPCFriendsHub.TL_OtherConfig result = (TLRPCFriendsHub.TL_OtherConfig) response;
                try {
                    if (result.data != null && !TextUtils.isEmpty(result.data.data)) {
                        JSONObject jsonObject = new JSONObject(result.data.data);
                        CdnVipUnitPriceBean bean = GsonUtils.fromJson(result.data.data, CdnVipUnitPriceBean.class);
                        if (bean.getCdnPrice().size() > 0) {
                            cdnPrice = bean.getCdnPrice().get(0).getPriceStandard(0);
                            tvUnitPrice.setText("¥" + cdnPrice);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    parseError(0, e.getMessage());
                }
            }
        }));
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
    }

    /**
     * 开通cdn Vip
     */
    private void openCdnVip(String payPwd) {
        TLRPCCdn.TL_payCdnVip req = new TLRPCCdn.TL_payCdnVip();
        req.req_info = new TLRPC.TL_dataJSON();
        req.req_info.data = ParamsUtil.toJson(
                new String[]{"payformonth", "level", "paypassword"},
                1, cdnVipInfoBean != null ? cdnVipInfoBean.level : 1, payPwd
        );
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequestsForGuid(classGuid));
        progressDialog.show();
        final int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            parseCdnVipInfo(progressDialog, error, response, 1);
        });
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
    }

    /**
     * 获取用户钱包账户信息
     */
    private void getUserAccountInfo() {
        TLRPCWallet.TL_getPaymentAccountInfo req = new TLRPCWallet.TL_getPaymentAccountInfo();
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequestsForGuid(classGuid));
        progressDialog.show();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (progressDialog != null) {
                progressDialog.dismiss();
            }
            if (error != null) {
                parseError(error.code, error.text);
            }
            // 未开通钱包账户
            else if (response instanceof TLRPCWallet.TL_paymentAccountInfoNotExist) {
                WalletDialogUtil.showWalletDialog(
                        CdnVipCenterActivity.this,
                        "",
                        LocaleController.formatString("AccountInfoNotCompleted",
                                R.string.AccountInfoNotCompleted, LocaleController.getString(R.string.BuyCdnVip),
                                LocaleController.getString(R.string.Retry)),
                        LocaleController.getString("Close", R.string.Close),
                        LocaleController.getString("GoToWalletCenter", R.string.GoToWalletCenter),
                        null,
                        (dialogInterface, i) -> {
                        },
                        null);
            } else {
                TLApiModel<WalletAccountInfo> model = TLJsonResolve.parse(response, WalletAccountInfo.class);
                if (model.isSuccess()) {
                    accountInfo = model.model;
                    WalletConfigBean.setWalletAccountInfo(accountInfo);
                    WalletConfigBean.setConfigValue(model.model.getRiskList());
                    // 账户是否锁定
                    if (accountInfo.isLocked()) {
                        WalletDialogUtil.showWalletDialog(
                                CdnVipCenterActivity.this,
                                "",
                                LocaleController.getString(R.string.PleaseContractServerToFindPayPasswordOrTryIt24HoursLater),
                                LocaleController.getString(R.string.Close),
                                LocaleController.getString(R.string.ContactCustomerService),
                                null,
                                (dialogInterface, i) -> {
                                    presentFragment(new AboutAppActivity());
                                },
                                null
                        );
                        return;
                    }
                    // 账户是否实名认证
                    if (!accountInfo.hasNormalAuth()) {
                        WalletDialogUtil.showWalletDialog(
                                CdnVipCenterActivity.this,
                                "",
                                LocaleController.formatString("BankCardNotBindTips", R.string.BankCardNotBindTips, LocaleController.getString(R.string.BuyCdnVip)),
                                LocaleController.getString("Close", R.string.Close),
                                LocaleController.getString("GoToBind", R.string.GoToBind),
                                null,
                                (dialogInterface, i) -> {
                                },
                                null);
                        return;
                    }
                    // 是否绑定银行卡
                    if (!accountInfo.hasBindBank()) {
                        WalletDialogUtil.showWalletDialog(
                                CdnVipCenterActivity.this,
                                "",
                                LocaleController.formatString("BankCardNotBindTips", R.string.BankCardNotBindTips, LocaleController.getString(R.string.BuyCdnVip)),
                                LocaleController.getString("Close", R.string.Close),
                                LocaleController.getString("GoToBind", R.string.GoToBind),
                                null,
                                (dialogInterface, i) -> {
                                },
                                null);
                        return;
                    }
                    // 是否设置支付密码
                    if (!accountInfo.hasPaypassword()) {
                        WalletDialogUtil.showWalletDialog(
                                CdnVipCenterActivity.this,
                                "",
                                LocaleController.formatString("PayPasswordNotSetTips", R.string.PayPasswordNotSetTips, LocaleController.getString(R.string.BuyCdnVip)),
                                LocaleController.getString("Close", R.string.Close),
                                LocaleController.getString("redpacket_goto_set", R.string.redpacket_goto_set),
                                null,
                                (dialogInterface, i) -> {
                                },
                                null);
                        return;
                    }
                    showPayPwdDialog();
                } else {
                    parseError(0, model.message);
                }
            }
        })), classGuid);
    }

    /**
     * 创建密码支付对话框
     */
    @SuppressLint("SetTextI18n")
    private void showPayPwdDialog() {
        BottomSheet.Builder builder = new BottomSheet.Builder(getParentActivity());
        builder.setApplyTopPadding(false);
        builder.setApplyBottomPadding(false);
        View sheet = LayoutInflater.from(getParentActivity()).inflate(R.layout.layout_hongbao_pay_pwd, null, false);
        builder.setCustomView(sheet);

        ImageView ivAlertClose = sheet.findViewById(R.id.ivAlertClose);
        ivAlertClose.setOnClickListener(v -> dismissCurrentDialog());

        TextView tvTitle = sheet.findViewById(R.id.tvTitle);
        tvTitle.setText(LocaleController.getString("AppCdnVipServiceMothlySubscription", R.string.AppCdnVipServiceMothlySubscription));
        TextView tvShowMoneyView = sheet.findViewById(R.id.tvShowMoneyView);
        tvShowMoneyView.setTextColor(0xFFFE5548);
        tvShowMoneyView.setText(DataTools.format2Decimals(cdnPrice));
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
        if (BuildVars.EDITION == BuildVars.EDITION_PERSONAL) {
            spanTvBalance.append(NumberUtil.replacesSientificE(accountInfo.getCashAmount() / 100, "#0.00"));
            tvMoneyUnit.setText(LocaleController.getString(R.string.HotCoin));
        } else {
            spanTvBalance.append(NumberUtil.replacesSientificE(accountInfo.getCashAmount() / 100, "#0.00"));
            tvMoneyUnit.setText("CG");
        }
        spanTvBalance
                .setForegroundColor(0xff000000)
                .append(")").setForegroundColor(0xFF999999)
                .create();

        tvForgotPassword = sheet.findViewById(R.id.tvForgotPassword);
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
                    openCdnVip(encrypt);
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

    @OnClick({R.id.btn})
    void onClick(View v) {
        if (cdnVipInfoBean != null) {
            if (cdnVipInfoBean.cdnVipIsAvailable()) {
                presentFragment(new CdnVipDetailsActivity(cdnVipInfoBean).setDelegate(this));
            } else if (!TextUtils.isEmpty(cdnPrice)) {
                getUserAccountInfo();
            }
        }
    }

    /**
     * 处理错误信息
     *
     * @param errorMsg 错误信息
     */
    private void parseError(int errorCode, String errorMsg) {
        WalletDialogUtil.showConfirmBtnWalletDialog(this, WalletErrorUtil.getErrorDescription(errorMsg));
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
    }

    @Override
    public void onResult(CdnVipInfoBean cdnVipInfoBean) {
        if (cdnVipInfoBean != null) {
            this.cdnVipInfoBean = cdnVipInfoBean;
            setViewData();
        }
    }
}
