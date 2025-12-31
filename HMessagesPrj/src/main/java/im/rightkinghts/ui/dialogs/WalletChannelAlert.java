

package im.rightkinghts.ui.dialogs;

import android.content.Context;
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

import java.util.ArrayList;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.wallet.cell.BankCardSelectCell;
import im.rightkinghts.ui.wallet.model.PayChannelBean;

public class WalletChannelAlert extends BottomSheet implements NotificationCenter.NotificationCenterDelegate {

    public static final int TYPE_WITHDRAW = 0;
    public static final int TYPE_TOP_UP = 1;


    public interface ChannelAlertDelegate {
        void onSelected(PayChannelBean bean);
    }

    private RecyclerListView listView;
    private ListAdapter adapter;
    private LinearLayoutManager layoutManager;


    private ChannelAlertDelegate delegate;

    private ArrayList<PayChannelBean> modelList;
    PayChannelBean selectedCard;


    public WalletChannelAlert(Context context) {
        super(context, false, 1);
        init(context);
    }

    BaseFragment parentFragment;

    int type;

    public WalletChannelAlert(Context context, BaseFragment baseFragment, ArrayList<PayChannelBean> list, PayChannelBean selectedCard, int type, ChannelAlertDelegate bankCardAlertDelegate) {
        super(context, false, 1);
        parentFragment = baseFragment;
        delegate = bankCardAlertDelegate;
        modelList = list;
        this.selectedCard =selectedCard;
        this.type = type;
        init(context);
    }


    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.wallet_channels_alert_layout, null);
        setCustomView(view);
        setCancelable(false);
        initView(context, view);

    }


    private LinearLayout emptyLayout;
    private ImageView mIvBack;
    private TextView tvTitle;

    private void initView(Context context, View view) {

        setBackgroundColor(ColorUtils.getColor(R.color.window_background_gray));

        mIvBack = view.findViewById(R.id.iv_back);
        tvTitle = view.findViewById(R.id.tv_title);
        emptyLayout = view.findViewById(R.id.emptyLayout);
        listView = view.findViewById(R.id.listView);

        if (type == TYPE_WITHDRAW) {
            tvTitle.setText(LocaleController.getString(R.string.WithdrawalChannel));
        } else if (type == TYPE_TOP_UP) {
            tvTitle.setText(LocaleController.getString(R.string.TopUpChannel));
        } else {
            tvTitle.setText(LocaleController.getString(R.string.SelectPayWayTitle));
        }


        layoutManager = new LinearLayoutManager(getContext());
        adapter = new ListAdapter(context);
        listView.setVerticalScrollBarEnabled(false);
        listView.setTag(13);
        listView.setClipToPadding(false);
        listView.setGlowColor(Theme.getColor(Theme.key_dialogScrollGlow));
        listView.setEmptyView(emptyLayout);
        listView.setLayoutManager(layoutManager);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (modelList != null) {
                    if (delegate != null) {
                        dismiss();
                        delegate.onSelected(modelList.get(position));
                    }
                }
            }
        });

        mIvBack.setBackground(Theme.createSelectorDrawable(ColorUtils.getColor(R.color.click_selector)));
        mIvBack.setOnClickListener(v -> dismiss());

        adapter.notifyDataSetChanged();
    }








    @Override
    protected boolean canDismissWithSwipe() {
        return false;
    }




    @Override
    public void dismiss() {
        super.dismiss();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
    }


    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;
        private int totalItems;


        public ListAdapter(Context context) {
            mContext = context;
        }


        @Override
        public int getItemViewType(int position) {
            return 0;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = new BankCardSelectCell(mContext);
            view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(70)));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

            BankCardSelectCell cell = (BankCardSelectCell) holder.itemView;
            PayChannelBean bean = modelList.get(position);

            boolean checked = false;
            if (selectedCard != null) {
                String selectedPayType = selectedCard.getPayType().getPayType();
                String payType = bean.getPayType().getPayType();
                checked = payType.equals(selectedPayType);
            }
            // cell.setText(bean.getChannelCode(),checked);
            cell.setText(bean.getPayType().getName(),checked);

        }

        @Override
        public int getItemCount() {
            return totalItems;
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return false;
        }

        @Override
        public void notifyDataSetChanged() {
            totalItems = modelList != null ? modelList.size() : 0;
            super.notifyDataSetChanged();
        }
    }
}
