package im.rightkinghts.ui.wallet;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ColorUtils;
import com.blankj.utilcode.util.SpanUtils;
import com.blankj.utilcode.util.TimeUtils;
import com.library.MyRecyclerViewList;
import com.library.PowerfulStickyDecoration;
import com.library.listener.OnGroupClickListener;
import com.library.listener.PowerGroupListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLApiModel;
import im.rightkinghts.tgnet.TLJsonResolve;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCWallet;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.EmptyCell;
import im.rightkinghts.ui.components.AppTextView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.dialogs.TimeWheelPickerDialog;
import im.rightkinghts.ui.hviews.MryLinearLayout;
import im.rightkinghts.ui.load.SpinKitView;
import im.rightkinghts.ui.load.SpriteFactory;
import im.rightkinghts.ui.load.Style;
import im.rightkinghts.ui.load.sprite.Sprite;
import im.rightkinghts.ui.utils.number.MoneyUtil;
import im.rightkinghts.ui.wallet.model.BillRecordResBillListBean;
import im.rightkinghts.ui.wallet.model.BillRecordsReqBean;
import im.rightkinghts.ui.wallet.model.BillRecordsResBean;
import im.rightkinghts.ui.wallet.model.Constants;
import im.rightkinghts.ui.wallet.utils.AnimationUtils;

public class WalletRecordsActivity extends BaseFragment {


    private SmartRefreshLayout refreshLayout;
    private SpinKitView loadView;
    private LinearLayout tipLayout;
    private AppTextView btn;

    private View emptyDivider;
    private TextView tvEmptyIn;
    private TextView tvEmptyOut;

    private TextView tvTips;
    private TextView tvSelectDate2;

    private LinearLayout selectLayout;
    private MryLinearLayout emptyLayout;
    private LinearLayout container;
    private MyRecyclerViewList listView;

    private ListAdapter adapter;

    private int currentPage = 1;
    private int pageSize = 20;

    private Date selectDate;
    private String selectDateStr = "";

    private boolean end = false;
    private PowerfulStickyDecoration decoration;

    private ArrayList<String> dateKeyLis = new ArrayList<>();
    private HashMap<String, BillRecordsResBean> beanMap = new HashMap<>();


    @Override
    public boolean onFragmentCreate() {
        return super.onFragmentCreate();
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_wallet_records_layout, null);

        initActionBar();

        initViews();

        showLoading();

        fragmentView.postDelayed(() -> {
            loadRecords(selectDateStr, currentPage, pageSize, false, true);
        }, 1000);

        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString(R.string.TransactionDetails2));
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
        refreshLayout = fragmentView.findViewById(R.id.refreshLayout);
        loadView = fragmentView.findViewById(R.id.loadView);

        emptyLayout = fragmentView.findViewById(R.id.emptyLayout);
        tipLayout = fragmentView.findViewById(R.id.tipLayout);
        tvEmptyIn = fragmentView.findViewById(R.id.tvEmptyIn);
        tvEmptyOut = fragmentView.findViewById(R.id.tvEmptyOut);
        emptyDivider = fragmentView.findViewById(R.id.emptyDivider);
        tvTips = fragmentView.findViewById(R.id.tvTips);
        btn = fragmentView.findViewById(R.id.btn);

        selectLayout = fragmentView.findViewById(R.id.selectLayout);
        tvSelectDate2 = fragmentView.findViewById(R.id.tvSelectDate2);
        container = fragmentView.findViewById(R.id.container);
        listView = fragmentView.findViewById(R.id.listView);

        loadView.setColor(0xff0080FF);
        Sprite drawable = SpriteFactory.create(Style.CIRCLE);
        loadView.setIndeterminateDrawable(drawable);

        SpanUtils.with(tvEmptyIn)
                .append(LocaleController.getString(R.string.IncomeFormat))
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append("0.00")
                .create();
        SpanUtils.with(tvEmptyOut)
                .append(LocaleController.getString(R.string.ExpenditureFormat))
                .append("￥").setTypeface(Typeface.MONOSPACE)
                .append("0.00")
                .create();

        selectLayout.setBackground(Theme.getSelectorDrawable(false));

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showLoading();
                loadRecords(selectDateStr, currentPage, pageSize, false, true);
            }
        });


        rebuildSticky();


        LinearLayoutManager layoutManager = new LinearLayoutManager(getParentActivity());
        adapter = new ListAdapter(getParentActivity());
        listView.setEmptyView(tipLayout);
        listView.setLayoutManager(layoutManager);

        listView.addItemDecoration(decoration);
        listView.setAdapter(adapter);

        if (selectDate == null) {
            Calendar calendar = Calendar.getInstance();
            selectDate = calendar.getTime();
        }
        selectDateStr = TimeUtils.millis2String(selectDate.getTime(), "yyyy-MM");
        // tvSelectDate.setText(TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM"));
        tempKey = TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM");

        listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                int section = adapter.getSectionForPosition(position);
                int row = adapter.getPositionInSectionForPosition(position);
                if (row < 0 || section < 0) {
                    return;
                }
                String s = dateKeyLis.get(section);
                BillRecordsResBean billRecordsResBean = beanMap.get(s);

                BillRecordResBillListBean billRecordResBillListBean = billRecordsResBean.getBillList().get(row);
                if (billRecordResBillListBean.getOrderType() == 1) {
                    WalletRecordWithdrawDetailActivity fragment = new WalletRecordWithdrawDetailActivity();
                    fragment.setBean(billRecordResBillListBean);
                    presentFragment(fragment);
                } else if (billRecordResBillListBean.getOrderType() == 3) {
                    WalletRecordWithdrawReturnDetailActivity fragment = new WalletRecordWithdrawReturnDetailActivity();
                    fragment.setBean(billRecordResBillListBean);
                    presentFragment(fragment);
                } else {
                    WalletRecordDetailActivity fragment = new WalletRecordDetailActivity();
                    fragment.setBean(billRecordResBillListBean);
                    presentFragment(fragment);
                }
            }
        });

        tvSelectDate2.setText(TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM"));
        selectLayout.setEnabled(true);
        selectLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TimeWheelPickerDialog.Builder builder = TimeWheelPickerDialog.getDefaultBuilder(getParentActivity(), (date, v) -> {
                    selectDate = date;
                    String selectStr = TimeUtils.millis2String(selectDate.getTime(), "yyyy-MM");
                    if (!selectDateStr.equals(selectStr)) {
                        selectDateStr = selectStr;
                        currentPage = 1;
                        tvSelectDate2.setText(TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM"));
                        tempKey = TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM");
                        if (decoration != null) {
                            decoration.clearCache();
                        }
                        loadRecordsBySelected(selectDateStr, currentPage, pageSize);
                    }
                });

                if (selectDate != null) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(selectDate);
                    builder.setDate(calendar);
                } else {
                    builder.setDate(Calendar.getInstance());
                }
                builder.setType(new boolean[]{true, true, false, false, false, false});
                showDialog(builder.build());
            }
        });

        refreshLayout.setEnableAutoLoadMore(true);
        refreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                if (decoration != null) {
                    decoration.clearCache();
                }
                loadRecords(selectDateStr, currentPage, pageSize, false, true);
            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                if (selectDate != null) {
                    if (decoration != null) {
                        decoration.clearCache();
                    }

                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(selectDate);
                    calendar.add(Calendar.MONTH, 1);
                    if (calendar.compareTo(Calendar.getInstance()) > 0) {
                        refreshLayout.finishRefresh();
                        return;
                    }
                    selectDate = calendar.getTime();
                    currentPage = 1;
                    selectDateStr = TimeUtils.millis2String(selectDate.getTime(), "yyyy-MM");
                    tvSelectDate2.setText(TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM"));
                    tempKey = TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM");
                    loadRecords(selectDateStr, currentPage, pageSize, true, false);
                }

            }
        });


    }


    private void rebuildSticky() {
        PowerGroupListener listener = new PowerGroupListener() {
            @Override
            public String getGroupName(int position) {
                return adapter.getLetter(position);
            }

            @Override
            public View getGroupView(int position) {
                //获取自定定义的组View
                View view = LayoutInflater.from(getParentActivity()).inflate(R.layout.item_wallet_record_header_layout, null, false);
                view.setVisibility(View.VISIBLE);
                int section = adapter.getSectionForPosition(position);
                if (section != -1) {
                    String s = dateKeyLis.get(section);
                    BillRecordsResBean billRecordsResBean = beanMap.get(s);

                    TextView tvSelectDate = view.findViewById(R.id.tvSelectDate);
                    TextView tvIn = view.findViewById(R.id.tvIn);
                    TextView tvOut = view.findViewById(R.id.tvOut);

                    // String monstr = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy/MM", s, "MM/yy");
                    // tvSelectDate.setText(monstr);
                    tvSelectDate.setText(s);

                    if (billRecordsResBean == null) {
                        SpanUtils.with(tvIn)
                                .append(LocaleController.getString(R.string.IncomeFormat))
                                .append("￥").setTypeface(Typeface.MONOSPACE)
                                .append("0.00")
                                .create();
                        SpanUtils.with(tvOut)
                                .append(LocaleController.getString(R.string.ExpenditureFormat))
                                .append("￥").setTypeface(Typeface.MONOSPACE)
                                .append("0.00")
                                .create();
                    } else {

                        String in = billRecordsResBean.getStatistics().getIncomeAmount() + "";
                        if (TextUtils.isEmpty(in)) {
                            in = "0.00";
                        } else {
                            in = MoneyUtil.formatToString(new BigDecimal(in).divide(new BigDecimal("100")).toString(), 2);
                        }
                        SpanUtils.with(tvIn)
                                .append(LocaleController.getString(R.string.IncomeFormat))
                                .append("￥").setTypeface(Typeface.MONOSPACE)
                                .append(in)
                                .create();

                        String out = billRecordsResBean.getStatistics().getExpenditureAmount() + "";
                        if (TextUtils.isEmpty(out)) {
                            out = "0.00";
                        } else {
                            out = MoneyUtil.formatToString(new BigDecimal(out).divide(new BigDecimal("100")).toString(), 2);
                        }
                        SpanUtils.with(tvOut)
                                .append(LocaleController.getString(R.string.ExpenditureFormat))
                                .append("￥").setTypeface(Typeface.MONOSPACE)
                                .append(out)
                                .create();
                    }

                }
                return view;
            }
        };
        decoration = PowerfulStickyDecoration.Builder
                .init(listener)
                .setCacheEnable(false)
                .setGroupHeight(AndroidUtilities.dp(62))
                .setGroupBackground(ColorUtils.getColor(R.color.window_background_gray))
                .setOnClickListener(new OnGroupClickListener() {
                    @Override
                    public void onClick(int position, int id) {
                        if (id != View.NO_ID) {
                            TimeWheelPickerDialog.Builder builder = TimeWheelPickerDialog.getDefaultBuilder(getParentActivity(), (date, v) -> {
                                selectDate = date;
                                String selectStr = TimeUtils.millis2String(selectDate.getTime(), "yyyy-MM");
                                if (!selectDateStr.equals(selectStr)) {
                                    selectDateStr = selectStr;
                                    currentPage = 1;
                                    tvSelectDate2.setText(TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM"));
                                    tempKey = TimeUtils.millis2String(selectDate.getTime(), "yyyy/MM");
                                    if (decoration != null) {
                                        decoration.clearCache();
                                    }
                                    loadRecordsBySelected(selectDateStr, currentPage, pageSize);
                                }
                            });

                            if (selectDate != null) {
                                Calendar calendar = Calendar.getInstance();
                                calendar.setTime(selectDate);
                                builder.setDate(calendar);
                            } else {
                                builder.setDate(Calendar.getInstance());
                            }
                            builder.setType(new boolean[]{true, true, false, false, false, false});
                            showDialog(builder.build());
                        }
                    }
                })
                .build();
    }


    private void showError() {
        tipLayout.setVisibility(View.VISIBLE);
        selectLayout.setVisibility(View.INVISIBLE);
        emptyDivider.setVisibility(View.INVISIBLE);
        emptyLayout.setBackgroundResource(R.color.window_background_white);
        emptyLayout.setBorderWidth(AndroidUtilities.dp(0.5f));

        AnimationUtils.executeAlphaScaleDisplayAnimation(tipLayout);
        btn.setVisibility(View.VISIBLE);
        tvTips.setText(LocaleController.getString(R.string.SystemIsBusyAndTryAgainLater));
        tvTips.setTextColor(ColorUtils.getColor(R.color.text_primary_color));

        btn.setText(LocaleController.getString(R.string.Refresh));
        // container.setVisibility(View.VISIBLE);
        loadView.setVisibility(View.GONE);
    }

    private void showLoading() {
        tipLayout.setVisibility(View.VISIBLE);
        selectLayout.setVisibility(View.INVISIBLE);
        emptyLayout.setBackgroundResource(R.color.transparent);
        emptyLayout.setBorderWidth(0);


        emptyDivider.setVisibility(View.GONE);
        tvTips.setText(LocaleController.getString(R.string.NowLoading));
        loadView.setVisibility(View.VISIBLE);
        // container.setVisibility(View.GONE);
        btn.setVisibility(View.GONE);
    }

    private void showEmpty() {
        tipLayout.setVisibility(View.VISIBLE);
        selectLayout.setVisibility(View.VISIBLE);
        emptyDivider.setVisibility(View.VISIBLE);
        emptyLayout.setBackgroundResource(R.color.window_background_white);
        emptyLayout.setBorderWidth(AndroidUtilities.dp(0.5f));


        tvTips.setText(LocaleController.getString(R.string.NoNewBill));
        loadView.setVisibility(View.GONE);
        // container.setVisibility(View.VISIBLE);
        btn.setVisibility(View.GONE);
    }

    private void loadRecords(String date, int page, int pageSize, boolean refresh, boolean loadMore) {
        BillRecordsReqBean bean = new BillRecordsReqBean();
        bean.setBusinessKey(Constants.KEY_BALANCE_LIST);
        bean.setUserId(getUserConfig().clientUserId);
        bean.setPageNum(page);
        bean.setPageSize(pageSize);
        bean.setDate(date);
        TLRPCWallet.TL_paymentTrans<BillRecordsReqBean> req = new TLRPCWallet.TL_paymentTrans();
        req.requestModel = bean;
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> {

            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    if (error != null) {
                        showError();
                        if (adapter != null) {
                            adapter.notifyDataSetChanged();
                        }
                        return;
                    }

                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<BillRecordsResBean> parse = TLJsonResolve.parse3(result.data, BillRecordsResBean.class);
                        if (parse.isSuccess()) {
                            if (refresh) {
                                refreshLayout.finishRefresh();
                                //tempKey = "";
                                dateKeyLis.clear();
                                beanMap.clear();
                                listView.removeItemDecoration(decoration);
                                rebuildSticky();
                                listView.addItemDecoration(decoration);
                            } else {
                                refreshLayout.finishLoadMore();
                            }
                            currentPage++;
                            if (parse.modelList != null && !parse.modelList.isEmpty()) {
                                handleData(parse.modelList);
                            }
                            showEmpty();
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        } else {
                            showError();
                            if (adapter != null) {
                                adapter.notifyDataSetChanged();
                            }
                        }
                    }
                }
            });
        }), classGuid);
    }


    private void loadRecordsBySelected(String date, int page, int pageSize) {
        BillRecordsReqBean bean = new BillRecordsReqBean();
        bean.setBusinessKey(Constants.KEY_BALANCE_LIST);
        bean.setUserId(getUserConfig().clientUserId);
        bean.setPageNum(page);
        bean.setPageSize(pageSize);
        bean.setDate(date);
        TLRPCWallet.TL_paymentTrans<BillRecordsReqBean> req = new TLRPCWallet.TL_paymentTrans();
        req.requestModel = bean;
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);

        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {

            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    progressDialog.dismiss();
                    if (error != null) {
                        showError();
                        if (adapter != null) {
                            adapter.notifyDataSetChanged();
                        }
                        return;
                    }
                    if (response instanceof TLRPCWallet.TL_paymentTransResult) {
                        TLRPCWallet.TL_paymentTransResult result = (TLRPCWallet.TL_paymentTransResult) response;
                        TLApiModel<BillRecordsResBean> parse = TLJsonResolve.parse3(result.data, BillRecordsResBean.class);
                        if (parse.isSuccess()) {
                            refreshLayout.finishRefresh();
                            dateKeyLis.clear();
                            beanMap.clear();
                            listView.removeItemDecoration(decoration);
                            rebuildSticky();
                            listView.addItemDecoration(decoration);
                            currentPage++;
                            if (parse.modelList != null && !parse.modelList.isEmpty()) {
                                handleData(parse.modelList);
                            }
                            showEmpty();
                        } else {
                            showError();
                        }
                        if (adapter != null) {
                            adapter.notifyDataSetChanged();
                        }
                    }
                }
            });
        });

        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        showDialog(progressDialog);
    }


    private void handleData(List<BillRecordsResBean> modelList) {
        int count = 0;
        for (int i = 0; i < modelList.size(); i++) {
            BillRecordsResBean bean = modelList.get(i);
            BillRecordsResBean billRecordsResBean = beanMap.get(bean.getDateTime());
            if (billRecordsResBean == null) {
                fillKeys(bean.getDateTime());

                dateKeyLis.add(bean.getDateTime());
                beanMap.put(bean.getDateTime(), bean);
            } else {
                billRecordsResBean.getBillList().addAll(bean.getBillList());
            }
            count += bean.getBillList().size();
        }

        if (count < pageSize) {
            refreshLayout.setEnableLoadMore(false);
        }
    }

    private String tempKey = "";

    private void fillKeys(String dateKey) {
        BillRecordsResBean billRecordsResBean = beanMap.get(tempKey);
        if (billRecordsResBean == null && !tempKey.equals(dateKey)) {
            dateKeyLis.add(tempKey);
        }


        Long mon = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLong("yyyy/MM", dateKey);
        Long tempMon = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLong("yyyy/MM", tempKey);

        Calendar current = Calendar.getInstance();
        current.setTimeInMillis(mon);

        Calendar temp = Calendar.getInstance();
        temp.setTimeInMillis(tempMon);

        int tempYear = temp.get(Calendar.YEAR);
        int currentYear = current.get(Calendar.YEAR);

        int tempMonth = temp.get(Calendar.MONTH) + 1;
        int currentMonth = current.get(Calendar.MONTH) + 1;

        for (int i = 1; i < (tempYear - currentYear) * 12 + tempMonth - currentMonth; i++) {
            current.add(Calendar.MONTH, 1);
            dateKeyLis.add(TimeUtils.millis2String(current.getTime().getTime(), "yyyy/MM"));
        }
        tempKey = dateKey;
    }


    private class ListAdapter extends RecyclerListView.SectionsAdapter {

        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 1:
                    view = new EmptyCell(mContext, AndroidUtilities.dp(12));
                    break;
                case 2:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_wallet_balance_record_empty_layout, parent, false);
                    break;
                default:
                    view = LayoutInflater.from(mContext).inflate(R.layout.item_wallet_balance_record_layout, parent, false);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public String getLetter(int position) {
            int section = getSectionForPosition(position);
            /*if (section == -1) {
                section = modelList.size() - 1;
            }
            if (section >= 0 && section < modelList.size()) {
                return modelList.get(section).getDateTime();
            }*/

            if (section == -1) {
                section = dateKeyLis.size() - 1;
            }
            if (section >= 0 && section < dateKeyLis.size()) {
                return dateKeyLis.get(section);
            }

            return "";
        }

        @Override
        public int getPositionForScrollProgress(float progress) {
            return 0;
        }

        @Override
        public int getSectionCount() {
            int count = 0;
            /*if (modelList != null) {
                count += modelList.size();
            }*/

            if (dateKeyLis != null) {
                count += dateKeyLis.size();
            }
            return count;
        }

        @Override
        public int getCountForSection(int section) {
            String s = dateKeyLis.get(section);
            BillRecordsResBean billRecordsResBean = beanMap.get(s);
            if (billRecordsResBean == null) {
                return 1;
            }

            if (billRecordsResBean.getBillList().size() == 0) {
                return 1;
            }

            return billRecordsResBean.getBillList().size() + 1;


            // return modelList.get(section).getBillList().size() + 1;
        }

        @Override
        public boolean isEnabled(int section, int row) {
            return false;
        }

        @Override
        public int getItemViewType(int section, int position) {
            String s = dateKeyLis.get(section);
            BillRecordsResBean billRecordsResBean = beanMap.get(s);
            if (billRecordsResBean == null) {
                return 2;
            }
            if (billRecordsResBean.getBillList() == null) {
                return 2;
            }
            if (billRecordsResBean.getBillList().size() == 0) {
                return 2;
            }
            if (position == billRecordsResBean.getBillList().size()) {
                return 1;
            }

            // if (position == modelList.get(section).getBillList().size()) {
            //     return 1;
            // }
            return 0;
        }

        @Override
        public Object getItem(int section, int position) {
            String s = dateKeyLis.get(section);
            BillRecordsResBean billRecordsResBean = beanMap.get(s);
            if (billRecordsResBean.getBillList() == null) {
                return null;
            }
            if (billRecordsResBean.getBillList().size() == 0) {
                return null;
            }

            return billRecordsResBean.getBillList().get(position);

            // return modelList.get(section).getBillList().get(position);
        }

        @Override
        public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            if (type == 0) {


                ConstraintLayout container = holder.itemView.findViewById(R.id.container);
                ImageView ivIcon = holder.itemView.findViewById(R.id.ivIcon);
                TextView tvTitle = holder.itemView.findViewById(R.id.tvTitle);
                TextView tvTime = holder.itemView.findViewById(R.id.tvTime);
                TextView tvAmount = holder.itemView.findViewById(R.id.tvAmount);
                TextView tvBalance = holder.itemView.findViewById(R.id.tvBalance);
                View divider = holder.itemView.findViewById(R.id.divider);

                if (position == getCountForSection(section) - 2) {
                    divider.setVisibility(View.GONE);
                    container.setBackgroundResource(R.drawable.cell_bottom_selector);
                } else {
                    divider.setVisibility(View.VISIBLE);
                    container.setBackgroundResource(R.drawable.cell_middle_selector);
                }

                // BillRecordsResBean bean = modelList.get(section);
                // BillRecordResBillListBean billRecordResBillListBean = bean.getBillList().get(position);

                String s = dateKeyLis.get(section);
                BillRecordsResBean billRecordsResBean = beanMap.get(s);
                BillRecordResBillListBean billRecordResBillListBean = billRecordsResBean.getBillList().get(position);


                ivIcon.setImageResource(billRecordResBillListBean.getTypeIcon());
                // tvTitle.setText(billRecordResBillListBean.getTypeStr());
                tvTitle.setText(getTitle(billRecordResBillListBean));

                String createTime = billRecordResBillListBean.getCreateTime();
                if (!TextUtils.isEmpty(createTime)) {
                    createTime = im.rightkinghts.ui.utils.number.TimeUtils.getTimeLocalString("yyyy-MM-dd HH:mm:ss", createTime, "HH:mm:ss " +
                            "dd/MM/yy");
                }
                tvTime.setText(createTime);

                String withdrawAmount = "";
                if (billRecordResBillListBean.getServiceCharge() != 0) {
                    withdrawAmount = new BigDecimal(billRecordResBillListBean.getAmount() + "")
                            .add(new BigDecimal(billRecordResBillListBean.getServiceCharge() + ""))
                            .divide(new BigDecimal("100"))
                            .toString();
                } else {
                    withdrawAmount = new BigDecimal(billRecordResBillListBean.getAmount() + "")
                            .divide(new BigDecimal("100"))
                            .toString();
                }

                int orderType = billRecordResBillListBean.getOrderType();

                if (getAddRender(orderType)) {
                    tvAmount.setTextColor(ColorUtils.getColor(R.color.text_amount_add_color));
                } else {
                    tvAmount.setTextColor(ColorUtils.getColor(R.color.text_secondary_color));
                }

                SpanUtils.with(tvAmount)
                        .append(billRecordResBillListBean.getDp())
                        .append("￥").setTypeface(Typeface.MONOSPACE)
                        .append(MoneyUtil.formatToString(withdrawAmount, 2))
                        .create();

                SpanUtils span = SpanUtils.with(tvBalance);
                if (billRecordResBillListBean.getOrderType() == 7) {
                    tvBalance.setVisibility(View.GONE);
                    span.append(LocaleController.getString(R.string.Refunded));
                    span.create();
                } else if (billRecordResBillListBean.getOrderType() == 3) {
                    tvBalance.setVisibility(View.GONE);
                    span.append(LocaleController.getString(R.string.WithdrawalFailure));
                    span.create();
                } else if (billRecordResBillListBean.getOrderType() == 12) {
                    tvBalance.setVisibility(View.GONE);
                    span.append(LocaleController.getString(R.string.Refunded));
                    if (!TextUtils.isEmpty(billRecordResBillListBean.getGroupsNumber())) {
                        String rAmount = billRecordResBillListBean.getRefundAmount();
                        if (!TextUtils.isEmpty(rAmount)) {
                            span.append("(")
                                    .append("￥").setTypeface(Typeface.MONOSPACE)
                                    .append(MoneyUtil.formatToString(new BigDecimal(rAmount).divide(new BigDecimal("100")).toString(), 2))
                                    .append(")");
                        }
                    }
                    span.create();
                } else {
                    tvBalance.setVisibility(View.GONE);
                }

            }

        }

        @Override
        public View getSectionHeaderView(int section, View view) {
            return null;
        }
    }

    private boolean getAddRender(int type) {
        if (type == 0 || type == 5 || type == 8 || type == 13 || type == 21 || type == 19 || type == 27) {
            return true;
        }
        return false;
    }


    private String getTitle(BillRecordResBillListBean bean) {
        int orderType = bean.getOrderType();
        switch (orderType) {
            case 0: {
                String channel = getChannel(bean);
                return String.format(LocaleController.getString(R.string.TopUpFrom), channel);
            }
            case 1: {
                String channel = getChannel(bean);
                return String.format(LocaleController.getString(R.string.WithdrawalTo), channel);
            }
            case 3: {
                String channel = getChannel(bean);
                return String.format(LocaleController.getString(R.string.WithdrawalFailureRefund), channel);
            }
            case 5: {
                String targetUserStr = getTargetUserStr(bean);
                return String.format(LocaleController.getString(R.string.TransferFromSomebody), targetUserStr);
            }
            case 6: {
                String targetUserStr = getTargetUserStr(bean);
                return String.format(LocaleController.getString(R.string.TransferToSombody2), targetUserStr);
            }
            case 7: {
                String targetUserStr = getTargetUserStr(bean);
                return String.format(LocaleController.getString(R.string.TransferRefundFromSomebody), targetUserStr);
            }
            case 8: {
                String targetStr = getRedPacketTargetStr(bean);
                return String.format(LocaleController.getString(R.string.RedPacketFromSomebody), targetStr);
            }
            case 9: {
                String targetUserStr = getTargetUserStr(bean);
                return String.format(LocaleController.getString(R.string.RedPacketToSomebody), targetUserStr);
            }
            case 10: {
                String targetStr = getGroupTargetStr(bean);
                return String.format(LocaleController.getString(R.string.RedPacketToSomebody), targetStr);
            }
            case 11: {
                String targetStr = getGroupTargetStr(bean);
                return String.format(LocaleController.getString(R.string.RedPacketToSomebody), targetStr);
            }
            case 12: {
                String targetStr = getRedPacketTargetStr(bean);
                return String.format(LocaleController.getString(R.string.RedPacketRefundFromSomebody), targetStr);
            }

            case 13:
            case 21:
                return LocaleController.getString(R.string.BackstageAccount);
            case 25:
                return LocaleController.getString(R.string.BackOfficeAccount);
            case 26: {
                String targetUserStr = getTargetUserStr(bean);
                return String.format(LocaleController.getString(R.string.LiveRewardToFormat), targetUserStr);
            }
            case 27: {
                String targetUserStr = getTargetUserStr(bean);
                return String.format(LocaleController.getString(R.string.LiveRewardFromFormat), targetUserStr);
            }
            default:
                return LocaleController.getString(R.string.UnKnown);
        }
    }


    private String getChannel(BillRecordResBillListBean bean) {
        if (TextUtils.isEmpty(bean.getSubInstitutionName())) {
            return "";
        }

        StringBuilder builder = new StringBuilder(bean.getSubInstitutionName());
        // if (!TextUtils.isEmpty(bean.getShortCardNumber())) {
        //     builder.append("(").append(bean.getShortCardNumber()).append(")");
        // }
        return builder.toString();
    }


    private String getTargetUserStr(BillRecordResBillListBean bean) {
        String target = "";
        if (!TextUtils.isEmpty(bean.getEffectUserId())) {
            int targetId = Integer.parseInt(bean.getEffectUserId());
            TLRPC.User user = getMessagesController().getUser(targetId);
            if (user != null) {
                target = user.first_name;
            } else {
                if (bean.getEffectUserName() != null) {
                    target = bean.getEffectUserName();
                }
            }
        }
        return target;
    }

    private String getGroupTargetStr(BillRecordResBillListBean bean) {
        String targetStr = "";
        if (!TextUtils.isEmpty(bean.getGroupsNumber())) {
            int targetId = Integer.parseInt(bean.getGroupsNumber());
            TLRPC.Chat chat = getMessagesController().getChat(targetId);
            if (chat != null) {
                targetStr = chat.title;
            } else {
                if (bean.getGroupsName() != null) {
                    targetStr = bean.getGroupsName();
                }
            }
        }
        return targetStr;
    }


    private String getRedPacketTargetStr(BillRecordResBillListBean bean) {
        String targetStr = getGroupTargetStr(bean);
        if (TextUtils.isEmpty(targetStr)) {
            targetStr = getTargetUserStr(bean);
        }
        return targetStr;
    }


}
