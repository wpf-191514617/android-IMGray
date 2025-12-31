package im.rightkinghts.ui.wallet.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ColorUtils;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;

public class PasswordKeyboardAdapter extends RecyclerListView.SelectionAdapter {

    private Context mContext;
    private List<Integer> mNumbers = new ArrayList<>();

    public PasswordKeyboardAdapter(Context context, List<Integer> list) {
        mContext = context;
        mNumbers = list;
    }

    @Override
    public boolean isEnabled(RecyclerView.ViewHolder holder) {
        return false;
    }

    @Override
    public int getItemCount() {
        return mNumbers.size();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case 0: {
                view = LayoutInflater.from(mContext).inflate(R.layout.item_payment_password_number, parent, false);
                break;
            }
            case 1:
                view = new View(mContext);
                break;
            case 2:
                view = new View(mContext);
                break;
            default: {
                view = new View(mContext);
                break;
            }
        }
        return new RecyclerListView.Holder(view);
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        switch (holder.getItemViewType()) {
            case 0: {
                TextView tvNumber = holder.itemView.findViewById(R.id.btn_number);
                ImageView ivDelete = holder.itemView.findViewById(R.id.iv_delete);
                tvNumber.setText(String.valueOf(mNumbers.get(position)));
                tvNumber.setBackground(Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(10), ColorUtils.getColor(R.color.dialog_password_bg)));
                ivDelete.setBackground(Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(10), ColorUtils.getColor(R.color.dialog_password_bg)));

                if (position == 11) {
                    tvNumber.setVisibility(View.GONE);
                    ivDelete.setVisibility(View.VISIBLE);
                } else {
                    ivDelete.setVisibility(View.GONE);
                    tvNumber.setVisibility(View.VISIBLE);
                }
                break;
            }
            case 1: {

                break;
            }
        }
    }

    @Override
    public int getItemViewType(int i) {
        if (i == 9) {
            return 1;
        }
        return 0;
    }
}