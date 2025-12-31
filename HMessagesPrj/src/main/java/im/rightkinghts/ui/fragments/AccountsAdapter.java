

package im.rightkinghts.ui.fragments;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;

import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.cells.DrawerAddCell;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hcells.PopUserCell;

public class AccountsAdapter extends RecyclerListView.SelectionAdapter {

    private Context mContext;
    private ArrayList<Integer> accountNumbers = new ArrayList<>();

    public AccountsAdapter(Context context) {
        mContext = context;
        resetItems();
    }


    private void resetItems() {
        accountNumbers.clear();
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            if (UserConfig.getInstance(a).isClientActivated()) {
                accountNumbers.add(a);
            }
        }
        Collections.sort(accountNumbers, (o1, o2) -> {
            long l1 = UserConfig.getInstance(o1).loginTime;
            long l2 = UserConfig.getInstance(o2).loginTime;
            if (l1 > l2) {
                return 1;
            } else if (l1 < l2) {
                return -1;
            }
            return 0;
        });

    }



    @Override
    public int getItemCount() {
        int count = 1;
        count += accountNumbers.size();
        return count;
    }


    @Override
    public void notifyDataSetChanged() {
        super.notifyDataSetChanged();
    }

    @Override
    public boolean isEnabled(RecyclerView.ViewHolder holder) {
        return true;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case 0:
                view = new DrawerAddCell(mContext);
                break;
            case 1:
            default:
                view = new PopUserCell(mContext);
                break;

        }
        view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new RecyclerListView.Holder(view);
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        switch (holder.getItemViewType()) {
            case 0: {

                break;
            }
            case 1: {
                PopUserCell drawerUserCell = (PopUserCell) holder.itemView;
                drawerUserCell.setAccount(accountNumbers.get(position - 1));
                break;
            }
        }
    }

    @Override
    public int getItemViewType(int i) {
        if (i == 0) {
            return 0;
        }
        return 1;
    }


}
