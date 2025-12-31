package im.rightkinghts.ui.hui.cdnvip;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.GsonUtils;

import java.util.List;

import im.rightkinghts.javaBean.cdnVip.CdnVipDetailsListBean;
import im.rightkinghts.javaBean.cdnVip.CdnVipInfoBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPCCdn;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.MryLinearLayout;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/3/4 2:46 PM
 * @last-modify-date: 2021/3/4 2:46 PM
 * @description: Cdn Vip会员详情页
 */
public class CdnVipDetailsActivity extends BaseFragment {

    private RecyclerListView rv;
    private MryEmptyView emptyView;
    private Adapter adapter;
    private List<CdnVipDetailsListBean.Item> data;

    private CdnVipInfoBean cdnVipInfoBean;

    private Delegate delegate;

    public CdnVipDetailsActivity(CdnVipInfoBean cdnVipInfoBean) {
        this.cdnVipInfoBean = cdnVipInfoBean;
    }

    @Override
    public boolean onFragmentCreate() {
        return cdnVipInfoBean != null;
    }

    @Override
    public View createView(Context context) {
        actionBar = createActionBar(context);
        actionBar.setTitle(LocaleController.getString(R.string.MemberDetails));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        actionBar.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        FrameLayout container = new FrameLayout(context);
        container.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        fragmentView = container;
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        emptyView = new MryEmptyView(context);
        emptyView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        emptyView.attach(container);
        emptyView.setEmptyResId(R.mipmap.img_empty_default);
        emptyView.setEmptyText(LocaleController.getString(R.string.YouDonottHaveRecordYet));
        emptyView.showLoading();
        rv = new RecyclerListView(context);
        container.addView(rv, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        rv.setLayoutManager(new LinearLayoutManager(context));
        adapter = new Adapter();
        rv.setAdapter(adapter);
        fragmentView.postDelayed(this::getData, 300);
        return fragmentView;
    }

    /**
     * 获取列表数据
     */
    private void getData() {
        TLRPCCdn.TL_getUserCdnVipPayRecords req = new TLRPCCdn.TL_getUserCdnVipPayRecords();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                parseError(error.code, error.text);
            } else if (response instanceof TLRPCCdn.TL_userCdnPayList) {
                try {
                    CdnVipDetailsListBean bean = GsonUtils.getGson().fromJson(((TLRPCCdn.TL_userCdnPayList) response).pay_list.data, CdnVipDetailsListBean.class);
                    if (bean != null) {
                        data = bean.getInfoList();
                    }
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                    if (emptyView != null) {
                        if (data == null || data.isEmpty()) {
                            emptyView.showEmpty();
                        } else {
                            emptyView.showContent();
                        }
                    }
                } catch (Exception e) {
                    parseError(0, e.getMessage());
                }
            }
        })), classGuid);
    }

    /**
     * 开启或关闭自动续费功能，现在只有关闭功能，没有关闭后再次开启功能
     */
    private void openOrCloseAutoPay() {
        if (cdnVipInfoBean == null) return;
        TLRPCCdn.TL_setCdnVipAutoPay req = new TLRPCCdn.TL_setCdnVipAutoPay();
        final boolean isOpenAutoPay = cdnVipInfoBean.isAutoPay();
        req.is_open = !isOpenAutoPay;
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequestsForGuid(classGuid));
        progressDialog.show();
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (progressDialog != null) {
                progressDialog.dismiss();
            }
            if (error != null) {
                parseError(1, error.text);
            } else if (response instanceof TLRPCCdn.TL_userCdnVipInfo) {
                try {
                    ToastUtils.show(LocaleController.getString(isOpenAutoPay ? R.string.CdnVipAutomaticCloseSuccess :
                            R.string.CdnVipAutomaticOpenSuccess));
                    CdnVipInfoBean cdnVipInfoBean = GsonUtils.fromJson(((TLRPCCdn.TL_userCdnVipInfo) response).vip_info.data, CdnVipInfoBean.class);
                    CdnVipDetailsActivity.this.cdnVipInfoBean = cdnVipInfoBean;
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                    if (delegate != null) {
                        delegate.onResult(cdnVipInfoBean);
                    }
                } catch (Exception e) {
                    parseError(1, e.getMessage());
                }
            }
        })), classGuid);
    }

    /**
     * 错误处理
     *
     * @param errorCode 0：来自获取列表数据    1：来自关闭自动续费功能
     * @param errorMsg  错误信息
     */
    private void parseError(int errorCode, String errorMsg) {
        if (errorCode == 1) {
            WalletDialogUtil.showConfirmBtnWalletDialog(CdnVipDetailsActivity.this,
                    LocaleController.getString(cdnVipInfoBean.isAutoPay() ? R.string.CdnVipAutomaticCloseFailed :
                            R.string.CdnVipAutomaticOpenFailed));
        } else {
            WalletDialogUtil.showConfirmBtnWalletDialog(this, WalletErrorUtil.getErrorDescription(errorMsg));
        }
    }

    /**
     * 设置回调
     */
    public CdnVipDetailsActivity setDelegate(Delegate delegate) {
        this.delegate = delegate;
        return this;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        adapter = null;
    }


    /**
     * {@link #rv}的适配器
     */
    private class Adapter extends RecyclerListView.SelectionAdapter {

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }

        @SuppressLint("SetTextI18n")
        @NonNull
        @Override
        public PageHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == 0) {
                return new PageHolder(LayoutInflater.from(getParentActivity()).inflate(R.layout.item_cdn_vip_details, parent, false));
            } else {
                MryTextView tv = new MryTextView(getParentActivity());
                tv.setTextSize(13);
                tv.setGravity(Gravity.CENTER);
                tv.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(60)));
                tv.setText(LocaleController.getString(R.string.friends_circle_location_search_nomore_hint) + "~");
                tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
                return new PageHolder(tv, 0);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder1, int position) {
            if (holder1.getItemViewType() != 0 || cdnVipInfoBean == null) return;
            final PageHolder holder = (PageHolder) holder1;
            final MryLinearLayout root = (MryLinearLayout) holder.itemView;
            root.setRadius(AndroidUtilities.dp(10));
            final MryRoundButton btn = (MryRoundButton) holder.getView(R.id.btn);
            btn.setTextColor(0xffffffff);
            final CdnVipDetailsListBean.Item item = data.get(position);
            //如果vip信息有效
            if (cdnVipInfoBean.cdnVipIsAvailable()) {
                //只有第一个才有机会显示"关闭自动续费"按钮
                if (position == 0) {
                    holder.setText(R.id.tvStatus, LocaleController.getString(R.string.AppVip));
                    //当已经开启了自动续费功能后，显示"关闭自动续费"按钮
                    if (cdnVipInfoBean.isAutoPay()) {
                        btn.setText(LocaleController.getString(R.string.TurnOffAutomaticRenewal));
                        btn.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton));
                        btn.setOnClickListener(v -> {
                            WalletDialogUtil.showWalletDialog(CdnVipDetailsActivity.this, "",
                                    LocaleController.getString(R.string.CdnVipConfirmToCloseAutomicRenewal),
                                    LocaleController.getString(R.string.Cancel),
                                    LocaleController.getString(R.string.OK),
                                    null,
                                    (dialog, which) -> openOrCloseAutoPay(), null);
                        });
                        holder.setGone(btn, false);
                        holder.setGone(R.id.tvMoney, true);
                        holder.setText(R.id.tvExprieTime, item.getBgnTimeFormat() + LocaleController.getString(R.string.SoFar));
                        return;
                    }
                } else {
                    holder.setText(R.id.tvStatus, LocaleController.getString(R.string.AppVip) + "(" + LocaleController.getString(R.string.RequestExpired) + ")");
                }
            } else {
                holder.setText(R.id.tvStatus, LocaleController.getString(R.string.AppVip) + "(" + LocaleController.getString(R.string.RequestExpired) + ")");
            }
            btn.setOnClickListener(null);
            holder.setGone(btn, true);
            holder.setGone(R.id.tvMoney, false);
            holder.setText(R.id.tvMoney, item.getMoney());
            holder.setText(R.id.tvExprieTime, item.getBgnTimeFormat() + "-" + item.getEndTimeFormat());
        }

        @Override
        public int getItemViewType(int position) {
            return position == getItemCount() - 1 ? 1 : 0;
        }

        /**
         * 默认有数据的情况下+1，以显示"没有更多了"项
         */
        @Override
        public int getItemCount() {
            return data == null ? 0 : data.size() + 1;
        }
    }


    /**
     * 回调，{@link CdnVipCenterActivity}，修改相应的UI
     */
    public interface Delegate {
        void onResult(CdnVipInfoBean cdnVipInfoBean);
    }
}
