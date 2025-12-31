package im.rightkinghts.ui.wallet;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.blankj.utilcode.util.ColorUtils;
import com.tablayout.SlidingScaleTabLayout;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.components.AppTextView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.SimpleTextWatcher;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.wallet_public.bean.WalletAccountInfo;
import im.rightkinghts.ui.hviews.NoScrollViewPager;
import im.rightkinghts.ui.load.SpinKitView;
import im.rightkinghts.ui.wallet.cell.BtnChargeCell;
import im.rightkinghts.ui.wallet.model.AmountRulesBean;
import im.rightkinghts.ui.wallet.model.ChargeResBean;
import im.rightkinghts.ui.wallet.model.Constants;
import im.rightkinghts.ui.wallet.model.PayChannelBean;
import im.rightkinghts.ui.wallet.model.PayChannelsResBean;
import im.rightkinghts.ui.wallet.model.PayTypeListBean;
import im.rightkinghts.ui.wallet.utils.AnimationUtils;
import im.rightkinghts.ui.wallet.utils.ExceptionUtils;

public class WalletTopUpActivity extends BaseFragment {

    private LinearLayout emptyLayout;
    private SpinKitView loadView;
    private ImageView ivEmpty;
    private TextView tvEmpty;
    private TextView tvDesc;
    private AppTextView btnEmpty;

    private LinearLayout container;
    private SlidingScaleTabLayout tabLayout;
    private NoScrollViewPager viewPager;
    private Adapter adapter;
    private ViewPager.OnPageChangeListener onPageChangeListener;

    @Override
    public boolean canBeginSlide() {
        if (payList == null) {
            return true;
        }
        if (payList.size() == 0) {
            return true;
        }
        if (viewPager.getCurrentItem() == 0) {
            return true;
        }
        return false;
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_top_up_layout, null, false);
        initActionBar();
        initViews();

        showLoading();

        loadPayChannels();

        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.TopUp));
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

    }

    private void initViews() {
        emptyLayout = fragmentView.findViewById(R.id.emptyLayout);
        loadView = fragmentView.findViewById(R.id.loadView);
        ivEmpty = fragmentView.findViewById(R.id.ivEmpty);
        tvEmpty = fragmentView.findViewById(R.id.tvEmpty);
        tvDesc = fragmentView.findViewById(R.id.tvDesc);
        btnEmpty = fragmentView.findViewById(R.id.btnEmpty);

        container = fragmentView.findViewById(R.id.container);
        tabLayout = fragmentView.findViewById(R.id.tabLayout);
        viewPager = fragmentView.findViewById(R.id.viewPager);

        tabLayout.setTextUnSelectColor(ColorUtils.getColor(R.color.tab_normal_text));
        tabLayout.setTextSelectColor(ColorUtils.getColor(R.color.tab_active_text));
        tabLayout.setIndicatorColor(ColorUtils.getColor(R.color.tab_indicator));
        viewPager.setEnScroll(true);
        viewPager.setOffscreenPageLimit(1);
        viewPager.addOnPageChangeListener(onPageChangeListener = new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                notifyInnerRvAdapter(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });

        adapter = new Adapter();
        viewPager.setAdapter(adapter);
        tabLayout.setViewPager(viewPager);

    }

    private void showLoading() {
        container.setVisibility(View.GONE);
        btnEmpty.setVisibility(View.GONE);
        tvDesc.setVisibility(View.GONE);
        emptyLayout.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.VISIBLE);
        tvEmpty.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
        tvEmpty.setText(LocaleController.getString(R.string.NowLoading));
        ivEmpty.setVisibility(View.GONE);

    }

    private void showError() {
        emptyLayout.setVisibility(View.VISIBLE);
        container.setVisibility(View.GONE);
        tvDesc.setVisibility(View.GONE);
        loadView.setVisibility(View.GONE);
        AnimationUtils.executeAlphaScaleDisplayAnimation(emptyLayout);
        ivEmpty.setVisibility(View.VISIBLE);
        ivEmpty.setImageResource(R.mipmap.ic_data_ex);

        btnEmpty.setVisibility(View.VISIBLE);
        tvEmpty.setText(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
        tvEmpty.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
        tvDesc.setText(LocaleController.getString(R.string.ClickTheButtonToTryAgain));
        btnEmpty.setText(LocaleController.getString(R.string.Refresh));
    }

    private void showContainer() {
        emptyLayout.setVisibility(View.GONE);
        container.setVisibility(View.VISIBLE);
        AnimationUtils.executeAlphaScaleDisplayAnimation(container);
    }


    private boolean loadingPayChannels;


    private void loadPayChannels() {
        if (loadingPayChannels) {
            return;
        }
        loadingPayChannels = true;
        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_PAY_CHANNELS);
        builder.addParam("belongType", "topup");
        builder.addParam("company", BuildVars.COMPANY_TAG);
        TLRPCWallet.TL_paymentTrans req = builder.build();

        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {

            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    loadingPayChannels = false;
                    if (error != null) {
                        showError();
                        ExceptionUtils.handlePayChannelException(error.text);
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<PayChannelsResBean> parse = TLJsonResolve.parse(result.data, PayChannelsResBean.class);
                        if (parse.isSuccess()) {
                            showContainer();
                            List<PayChannelsResBean> modelList = parse.modelList;
                            if (modelList != null || !modelList.isEmpty()) {
                                parsePayChannel(modelList);
                            }
                        } else {
                            showError();
                            ExceptionUtils.handlePayChannelException(parse.message);
                        }
                    }
                }
            });
        }), classGuid);
    }

    private ArrayList<PayChannelBean> payList = new ArrayList<>();


    private void parsePayChannel(List<PayChannelsResBean> modelList) {
        if (modelList == null || modelList.isEmpty()) {
            return;
        }
        for (int i = 0; i < modelList.size(); i++) {
            PayChannelsResBean payChannelsResBean = modelList.get(i);
            if (payChannelsResBean == null || payChannelsResBean.getPayTypeList() == null || payChannelsResBean.getPayTypeList().isEmpty()) {
                continue;
            }
            ArrayList<PayTypeListBean> payTypeList = payChannelsResBean.getPayTypeList();
            if (payTypeList == null || payTypeList.isEmpty()) {
                continue;
            }
            for (int j = 0; j < payTypeList.size(); j++) {
                PayChannelBean bean = new PayChannelBean();
                bean.setChannelCode(payChannelsResBean.getChannelCode());
                bean.setPayType(payTypeList.get(j));
                payList.add(bean);
            }
        }
        notifyAdapter();
    }

    private void notifyAdapter() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
            viewPager.setOffscreenPageLimit(adapter.getCount());
        }
        if (tabLayout != null) {
            tabLayout.notifyDataSetChanged();
        }
        notifyInnerRvAdapter(viewPager.getCurrentItem());
    }


    private void notifyInnerRvAdapter(int position) {
        if (adapter != null && payList != null && position < payList.size()) {
            PayChannelBean itemData = payList.get(position);
            fragmentView.postDelayed(() -> {
                InnerPage innerPage = adapter.getItem(position);
                if (innerPage != null) {
                    innerPage.setItemData(itemData);
                }
                adapter.setData(itemData);
            }, 200);
        }

    }


    public class InnerPage extends FrameLayout {

        private EditText etMoney;
        private AppTextView btn;
        private RecyclerListView listView;
        private NumberAdapter adapter;

        private PayChannelBean itemData;


        @SuppressLint("ClickableViewAccessibility")
        public InnerPage(@NonNull Context context) {
            super(context);
            inflate(context, R.layout.wallet_recharge_inner_page, this);
            etMoney = findViewById(R.id.etMoney);
            listView = findViewById(R.id.listView);
            btn = findViewById(R.id.btn);


            listView.setLayoutManager(new GridLayoutManager(context, 3));
            listView.setAdapter(adapter = new NumberAdapter(context));

            listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
                @Override
                public void onItemClick(View view, int position) {
                    Integer integer = adapter.getValue(position);
                    etMoney.setText(String.valueOf(integer));
                    etMoney.setSelection(etMoney.getText().toString().length());
                    clearChecked();
                    if (view instanceof BtnChargeCell) {
                        BtnChargeCell cell = (BtnChargeCell) view;
                        cell.setChecked(true);
                    }
                }
            });


            etMoney.addTextChangedListener(new SimpleTextWatcher() {
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    setBtnEnable(!TextUtils.isEmpty(s) && itemData != null);
                }
            });
            btn.setOnClickListener(v -> {
                if (AndroidUtilities.isKeyboardShowed(etMoney)) {
                    AndroidUtilities.hideKeyboard(etMoney);
                }

                if (itemData == null) {
                    return;
                }
                PayTypeListBean payType = itemData.getPayType();
                if (payType == null) {
                    return;
                }

                String amount = etMoney.getText().toString().trim();
                String bigAmount = new BigDecimal(amount).multiply(new BigDecimal("100")).toString();

                AmountRulesBean amountRules = payType.getAmountRules();
                if (amountRules != null && !TextUtils.isEmpty(bigAmount)) {
                    String maxAmount = amountRules.getMaxAmount();
                    String minAmount = amountRules.getMinAmount();
                    if (!"0".equals(maxAmount) && !TextUtils.isEmpty(maxAmount)) {
                        if (new BigDecimal(bigAmount).compareTo(new BigDecimal(maxAmount).multiply(new BigDecimal("100"))) > 0) {
                            ToastUtils.show("最大值" + maxAmount);
                            return;
                        }
                    }

                    if (!"0".equals(minAmount) && !TextUtils.isEmpty(minAmount)) {
                        if (new BigDecimal(bigAmount).compareTo(new BigDecimal(minAmount).multiply(new BigDecimal("100"))) < 0) {
                            ToastUtils.show("最小值" + minAmount);
                            return;
                        }
                    }
                }

                doCharge(bigAmount);

            });

            setBtnEnable(false);

            updateViewData();
        }


        private void doCharge(String amount) {

            TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
            builder.setBusinessKey(Constants.KEY_PAY_CHARGE);
            builder.addParam("amount", amount);
            builder.addParam("userId", getUserConfig().clientUserId);
            builder.addParam("channelCode", itemData.getChannelCode());
            builder.addParam("payType", itemData.getPayType().getPayType());
            TLRPCWallet.TL_paymentTrans req = builder.build();

            getConnectionsManager().sendRequest(req, ((response, error) -> {
                if (error != null) {
                    // ToastUtils.show("充值接口请求失败");
                    ExceptionUtils.handlePayChannelException(error.text);
                    return;
                }
                if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                    TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                    TLApiModel<ChargeResBean> parse = TLJsonResolve.parse(result.data, ChargeResBean.class);
                    if (parse.isSuccess()) {
                        ChargeResBean model = parse.model;
                        AndroidUtilities.runOnUIThread(new Runnable() {
                            @Override
                            public void run() {
                                presentFragment(new WalletRechargeH5Activity(1, model.getAction()), true);
                            }
                        });
                    } else {
                        if ("-1".equals(parse.code)) {
                            ToastUtils.show(LocaleController.getString(R.string.RechargeFailed));
                        } else {
                            ExceptionUtils.handlePayChannelException(parse.message);
                        }
                    }
                }
            }));

            // Bundle args = new Bundle();
            // args.putInt("status", 0);
            // args.putString("amount", etAmount.getText().toString().trim());
            // presentFragment(new WalletChargeStatusActivity(args));
        }


        private void setBtnEnable(boolean enable) {
            btn.setEnabled(enable);
            if (enable) {
                btn.setTextColor(ColorUtils.getColor(R.color.text_white_color));
                btn.setBackgroundResource(R.drawable.btn_primary_selector);
            } else {
                btn.setTextColor(ColorUtils.getColor(R.color.text_secondary_color));
                btn.setBackgroundResource(R.drawable.shape_rect_round_white);
            }
        }


        private void clearChecked() {
            int childCount = listView.getChildCount();
            for (int i = 0; i < childCount; i++) {
                View childAt = listView.getChildAt(i);
                if (childAt instanceof BtnChargeCell) {
                    BtnChargeCell cell = (BtnChargeCell) childAt;
                    cell.setChecked(false);
                }
            }
        }


        private void updateViewData() {
            WalletAccountInfo accountInfo = getWalletController().getAccountInfo();
            if (accountInfo == null)
                return;
            updateBtnEnable();
        }


        private void updateBtnEnable() {
            if (btn == null || etMoney == null)
                return;
            if (itemData != null) {

            }
            btn.setEnabled(false);
        }

        void setItemData(PayChannelBean itemData) {
            this.itemData = itemData;
            if (itemData != null) {
                if (itemData.getPayType() != null) {
                    PayTypeListBean payType = itemData.getPayType();
                    if (payType.getAmountRules() != null) {
                        if (payType.getAmountRules().getSelf() == 1) {
                            etMoney.setEnabled(true);
                            etMoney.setHint(LocaleController.getString(R.string.PleaseInputRechargeMoneyAmount));
                        } else {
                            etMoney.setEnabled(false);
                            etMoney.setHint(LocaleController.getString(R.string.PleaseSelectRechargeMoneyAmount));
                        }
                        String amount = payType.getAmountRules().getAmount();
                        ArrayList<Integer> integers = new ArrayList<>();
                        if (!TextUtils.isEmpty(amount) && !"0".equals(amount)) {
                            String[] split = amount.split(",");
                            if (split != null && split.length > 0) {
                                for (int i = 0; i < split.length; i++) {
                                    integers.add(Integer.parseInt(split[i]));
                                }
                            }
                        } else {
                            integers.add(50);
                            integers.add(100);
                            integers.add(200);
                            integers.add(500);
                            integers.add(800);
                            integers.add(1000);
                        }
                        if (adapter != null) {
                            adapter.setNumberList(integers);
                            adapter.notifyDataSetChanged();
                        }
                    }
                }
            }
        }


        @NonNull
        String getInputText() {
            return etMoney != null && etMoney.getText() != null ? etMoney.getText().toString().trim() : "";
        }


        void onDestroy() {
            removeAllViews();
            if (etMoney != null && etWatcher != null) {
                etMoney.removeTextChangedListener(etWatcher);
                etWatcher = null;
            }

            btn = null;
            etMoney = null;
            adapter = null;
        }


        private TextWatcher etWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                updateBtnEnable();
            }
        };
    }


    private class NumberAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        private ArrayList<Integer> numberList = new ArrayList<>();


        public NumberAdapter(Context mContext) {
            this.mContext = mContext;
        }

        public void setNumberList(ArrayList<Integer> numberList) {
            this.numberList = numberList;
        }

        public Integer getValue(int position) {
            return this.numberList.get(position);
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = new BtnChargeCell(mContext);
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            BtnChargeCell cell = (BtnChargeCell) holder.itemView;
            cell.setText(numberList.get(position) + LocaleController.getString(R.string.UnitMoneyYuan));
        }

        @Override
        public int getItemCount() {
            return numberList.size();
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }
    }


    private class Adapter extends PagerAdapter {

        private final SparseArray<InnerPage> viewCaches;

        public Adapter() {
            viewCaches = new SparseArray<>();
        }

        @Nullable
        InnerPage getItem(int position) {
            return viewCaches.get(position);
        }


        void setData(PayChannelBean itemData) {
            if (viewPager == null || itemData == null)
                return;

        }

        @NonNull
        @Override
        public CharSequence getPageTitle(int position) {
            return payList != null && position < payList.size() ? payList.get(position).getPayType().getName() : "";
        }

        @Override
        public int getCount() {
            return payList != null ? payList.size() : 0;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            InnerPage innerCell = getItem(position);
            if (innerCell == null) {
                innerCell = new InnerPage(container.getContext());
                viewCaches.put(position, innerCell);
            }
            if (innerCell.getParent() != null) {
                ViewGroup parent = (ViewGroup) innerCell.getParent();
                parent.removeView(innerCell);
            }
            AndroidUtilities.showKeyboard(innerCell.etMoney);
            container.addView(innerCell, 0);
            return innerCell;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @Override
        public void destroyItem(ViewGroup container, int position, @NonNull Object object) {
            container.removeView((View) object);
        }

        @Override
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
        }

        void onDestroy() {
            for (int i = 0; i < viewCaches.size(); i++) {
                InnerPage page = viewCaches.get(i);
                if (page != null) {
                    page.onDestroy();
                }
            }
            viewCaches.clear();
        }
    }


}
