package im.rightkinghts.ui.wallet;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ColorUtils;
import com.blankj.utilcode.util.GsonUtils;
import com.blankj.utilcode.util.SpanUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AppTextView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.load.SpinKitView;
import im.rightkinghts.ui.load.SpriteFactory;
import im.rightkinghts.ui.load.Style;
import im.rightkinghts.ui.load.sprite.Sprite;
import im.rightkinghts.ui.wallet.model.BankCardInfo;
import im.rightkinghts.ui.wallet.model.BankCardListResBean;
import im.rightkinghts.ui.wallet.model.Constants;
import im.rightkinghts.ui.wallet.model.PayChannelBean;
import im.rightkinghts.ui.wallet.utils.ExceptionUtils;

public class WalletBankCardsActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    public interface BankCardDelegate {
        void onSelected(BankCardListResBean bean);
    }

    private BankCardDelegate delegate;

    public void setDelegate(BankCardDelegate delegate) {
        this.delegate = delegate;
    }

    private SpinKitView loadView;
    private LinearLayout tipLayout;
    private ImageView ivTip;

    private TextView tvTips;
    private TextView tvDesc;
    private AppTextView btn;

    private ArrayList<BankCardListResBean> modelList;
    private RecyclerListView listView;
    private ListAdapter adapter;


    private PayChannelBean channelBean;

    public void setBean(PayChannelBean bean) {
        this.channelBean = bean;
    }

    private BankCardListResBean bankBean;

    public void setBankBean(BankCardListResBean bean) {
        this.bankBean = bean;
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.bandCardNeedReload);
        return super.onFragmentCreate();
    }


    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.bandCardNeedReload);
        ConnectionsManager.getInstance(currentAccount).cancelRequestsForGuid(classGuid);
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_banks_layout, null);

        initActionBar();

        initViews();

        showLoading();

        fragmentView.postDelayed(new Runnable() {
            @Override
            public void run() {
                loadBankList();
            }
        }, 1000);

        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.BankCard));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    if (delegate != null) {
                        if (bankBean != null) {
                            delegate.onSelected(bankBean);
                        } else {
                            if (modelList != null && !modelList.isEmpty()) {
                                delegate.onSelected(modelList.get(0));
                            }
                        }
                    }
                    finishFragment();
                }
            }
        });


    }


    private void initViews() {
        loadView = fragmentView.findViewById(R.id.loadView);

        tipLayout = fragmentView.findViewById(R.id.tipLayout);
        ivTip = fragmentView.findViewById(R.id.ivTip);
        tvTips = fragmentView.findViewById(R.id.tvTips);
        tvDesc = fragmentView.findViewById(R.id.tvDesc);
        btn = fragmentView.findViewById(R.id.btn);

        listView = fragmentView.findViewById(R.id.listView);

        loadView.setColor(0xff0080FF);
        Sprite drawable = SpriteFactory.create(Style.CIRCLE);
        loadView.setIndeterminateDrawable(drawable);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getParentActivity());
        adapter = new ListAdapter(getParentActivity());
        listView.setEmptyView(tipLayout);
        listView.setLayoutManager(layoutManager);
        listView.setAdapter(adapter);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (status == 1) {
                    showLoading();
                    loadBankList();
                    return;
                }
                // presentFragment(new WalletBankCardBindActivity());

                Bundle args = new Bundle();
                args.putString("supportId", channelBean.getPayType().getSupportId() + "");
                args.putString("templateId", channelBean.getPayType().getTemplateId() + "");
                WalletWithdrawAddNewAccountActivity aa = new WalletWithdrawAddNewAccountActivity(args);
                presentFragment(aa);
            }
        });

        listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (position == modelList.size()) {
                    Bundle args = new Bundle();
                    args.putString("supportId", channelBean.getPayType().getSupportId() + "");
                    args.putString("templateId", channelBean.getPayType().getTemplateId() + "");
                    WalletWithdrawAddNewAccountActivity aa = new WalletWithdrawAddNewAccountActivity(args);
                    presentFragment(aa);
                    return;
                }

                if (delegate != null) {
                    delegate.onSelected(modelList.get(position));
                    finishFragment();
                }


            }
        });
    }

    private void showLoading() {
        tipLayout.setVisibility(View.VISIBLE);
        tvDesc.setVisibility(View.GONE);
        ivTip.setVisibility(View.GONE);
        btn.setVisibility(View.GONE);
        tvTips.setText(LocaleController.getString(R.string.NowLoading));
        tvTips.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));
        loadView.setVisibility(View.VISIBLE);
    }

    private void showEmpty() {
        tipLayout.setVisibility(View.VISIBLE);
        tvDesc.setVisibility(View.VISIBLE);
        ivTip.setVisibility(View.VISIBLE);
        ivTip.setImageResource(R.mipmap.ic_add_bank_card2);
        btn.setVisibility(View.VISIBLE);
        btn.setText(LocaleController.getString(R.string.ToBindBankCardCaps));
        tvTips.setText(LocaleController.getString(R.string.NoBankCard));
        tvTips.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
        tvDesc.setText(LocaleController.getString(R.string.NoBanCardBind));
        loadView.setVisibility(View.GONE);
    }

    private void showError() {
        tipLayout.setVisibility(View.VISIBLE);
        tvDesc.setVisibility(View.VISIBLE);
        ivTip.setVisibility(View.VISIBLE);
        ivTip.setImageResource(R.mipmap.ic_data_ex);
        btn.setVisibility(View.VISIBLE);
        tvTips.setText(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
        tvTips.setTextColor(ColorUtils.getColor(R.color.text_primary_color));
        tvDesc.setText(LocaleController.getString(R.string.ClickTheButtonToTryAgain));
        btn.setText(LocaleController.getString(R.string.Refresh));
        loadView.setVisibility(View.GONE);
    }

    private void showContainer() {
        tipLayout.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);

    }

    private int status = 0;


    private void sortList() {
        if (modelList == null) {
            return;
        }

        Collections.sort(modelList, new Comparator<BankCardListResBean>() {
            @Override
            public int compare(BankCardListResBean o1, BankCardListResBean o2) {
                if (o1.getId() > o2.getId()) {
                    return -1;
                } else if (o1.getId() < o2.getId()) {
                    return 1;
                }
                return 0;
            }
        });


    }

    private void loadBankList() {

        TLRPCWallet.Builder builder = new TLRPCWallet.Builder();
        builder.setBusinessKey(Constants.KEY_BANK_CARD_LIST);
        builder.addParam("userId", getUserConfig().clientUserId);
        builder.addParam("supportId", channelBean.getPayType().getSupportId());
        TLRPCWallet.TL_paymentTrans req = builder.build();

        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error != null) {
                ExceptionUtils.handlePayChannelException(error.text);
                return;
            }
            if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;

                TLApiModel<BankCardListResBean> parse = TLJsonResolve.parse3(result.data, BankCardListResBean.class);
                if (parse.isSuccess()) {
                    status = 0;
                    modelList = (ArrayList<BankCardListResBean>) parse.modelList;
                    sortList();
                    AndroidUtilities.runOnUIThread(() -> {
                        showEmpty();
                        if (adapter != null) {
                            adapter.notifyDataSetChanged();
                        }
                    });
                } else {
                    status = 1;
                    AndroidUtilities.runOnUIThread(new Runnable() {
                        @Override
                        public void run() {
                            showError();
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        }
                    });
                }
            }
        }), classGuid);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.bandCardNeedReload) {
            showLoading();
            loadBankList();
        }
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }


        @Override
        public int getItemViewType(int position) {
            if (position == modelList.size()) {
                return 1;
            }
            return 0;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 1:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_button_layout, parent, false);
                    break;
                default:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_bank_card_layout, parent, false);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

            int type = holder.getItemViewType();
            switch (type) {
                case 1: {
                    LinearLayout container = holder.itemView.findViewById(R.id.container);
                    TextView tvAction = holder.itemView.findViewById(R.id.tvAction);
                    tvAction.setText(LocaleController.getString(R.string.AddNewBankCard));
                    container.setBackgroundResource(R.drawable.cell_bottom_selector);


                    break;
                }
                default: {
                    View container = holder.itemView.findViewById(R.id.container);
                    TextView tvSelected = holder.itemView.findViewById(R.id.tvSelected);
                    TextView tvName = holder.itemView.findViewById(R.id.tvName);
                    TextView tvNumber = holder.itemView.findViewById(R.id.tvNumber);
                    ImageView ivEdit = holder.itemView.findViewById(R.id.ivEdit);
                    if (position == 0) {
                        container.setBackgroundResource(R.drawable.cell_top_selector);
                    } else {
                        container.setBackgroundResource(R.drawable.cell_middle_selector);
                    }
                    ivEdit.setTag(position);

                    tvSelected.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(4), ColorUtils.getColor(R.color.text_blue_color)));


                    BankCardListResBean bean = modelList.get(position);
                    if (bankBean == null) {
                        tvSelected.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
                    } else {
                        tvSelected.setVisibility(bankBean.getId() == bean.getId() ? View.VISIBLE : View.GONE);
                    }
                    if (bean != null && !TextUtils.isEmpty(bean.getInfo())) {
                        BankCardInfo info = GsonUtils.fromJson(bean.getInfo(), BankCardInfo.class);
                        // tvChannel.setText(channelBean.getChannelCode());
                        // SpanUtils.with(tvName).append(info.getAccountName()).create();
                        // tvNumber.setText(info.getAccountNo());

                        String cardNum = bean.getCardNumber() + "";
                        String shortNum = "";
                        if (cardNum.length() > 4) {
                            shortNum = cardNum.substring(cardNum.length() - 4);
                        } else {
                            shortNum = cardNum;
                        }

                        String name = "";
                        String reactType = bean.getReactType();
                        if (reactType != null) {
                            name = reactType;
                        }
                        if (TextUtils.isEmpty(name)) {
                            name = channelBean.getPayType().getName();
                        }


                        SpanUtils.with(tvName)
                                .append(name)
                                .append("(")
                                .append(shortNum)
                                .append(")")
                                .create();
                        tvNumber.setText(cardNum);
                    }

                    ivEdit.setBackground(Theme.createSelectorDrawable(ColorUtils.getColor(R.color.click_selector)));
                    ivEdit.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            int pos = (int) view.getTag();
                            BankCardListResBean card = modelList.get(pos);

                            // 进入修改
                            // Bundle args = new Bundle();
                            // args.putString("supportId", card.getSupportId() + "");
                            // args.putString("templateId", card.getTemplateId() + "");
                            // args.putInt("type", WalletWithdrawAddNewAccountActivity.TYPE_WITHDRAW_MODIFY);
                            // WalletWithdrawAddNewAccountActivity aa = new WalletWithdrawAddNewAccountActivity(args);
                            //
                            // WalletPaymentBankCardBean tempBean = new WalletPaymentBankCardBean();
                            // tempBean.id = card.getId();
                            // tempBean.templateId = card.getTemplateId();
                            // tempBean.supportId = card.getSupportId();
                            // tempBean.setCreateTime(card.getCreateTime());
                            // tempBean.setInfo(card.getInfo());
                            // aa.setPaymentBankCardBean(tempBean);
                            // presentFragment(aa);

                            WalletDialog dialog = new WalletDialog(getParentActivity());
                            dialog.setMessage(LocaleController.getString(R.string.AreYouSureDeleteBankCard), 16, true, true, false);
                            dialog.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                            dialog.setPositiveButton(LocaleController.getString("Confirm", R.string.Confirm), (dialogInterface, i) -> {
                                finishFragment();
                            });
                            dialog.getPositiveButton().setTextColor(ColorUtils.getColor(R.color.text_red_color));
                            dialog.getNegativeButton().setTextColor(ColorUtils.getColor(R.color.text_secondary_color));

                            showDialog(dialog);

                        }
                    });

                    break;
                }
            }
        }

        @Override
        public int getItemCount() {
            if (modelList == null) {
                return 0;
            }
            if (modelList.size() == 0) {
                return 0;
            }
            return modelList.size() + 1;
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }
    }


}
