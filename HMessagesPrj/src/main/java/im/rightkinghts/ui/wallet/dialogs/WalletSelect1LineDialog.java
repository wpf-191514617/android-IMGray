package im.rightkinghts.ui.wallet.dialogs;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.cells.DividerCell;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.dialogs.WalletSelectAbsDialog;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hviews.MryTextView;


public abstract class WalletSelect1LineDialog<T> extends WalletSelectAbsDialog<T, WalletSelect1LineDialog, WalletSelect1LineDialog.Holder1Line> {

    public WalletSelect1LineDialog(@NonNull Context context) {
        super(context);
    }

    public WalletSelect1LineDialog(@NonNull Context context, boolean useNestScrollViewAsParent) {
        super(context, useNestScrollViewAsParent);
    }

    public WalletSelect1LineDialog(@NonNull Context context, int backgroundType) {
        super(context, backgroundType);
    }

    public WalletSelect1LineDialog(@NonNull Context context, int backgroundType, boolean useNestScrollViewAsParent) {
        super(context, backgroundType, useNestScrollViewAsParent);
    }

    public WalletSelect1LineDialog(Context context, boolean needFocus, int backgroundType, boolean useNestScrollViewAsParent) {
        super(context, needFocus, backgroundType, useNestScrollViewAsParent);
    }

    @Override
    public WalletSelect1LineDialog setOnConfrimClickListener(OnConfirmClickListener<T, WalletSelect1LineDialog> onConfrimClickListener) {
        return super.setOnConfrimClickListener(onConfrimClickListener);
    }

    @Override
    public Holder1Line onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder1Line(LayoutInflater.from(getContext()).inflate(R.layout.wallet_dialog_item_select_1line, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerListView.SelectionAdapter adapter, @NonNull Holder1Line holder, int position, T item) {
        super.onBindViewHolder(adapter, holder, position, item);
    }


    public static class Holder1Line extends PageHolder {
        public ImageView ivIcon;
        public MryTextView tvTitle;
        public MryTextView tvValue;
        public ImageView ivSelect;
        public DividerCell divider;

        public Holder1Line(View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvValue = itemView.findViewById(R.id.tvValue);
            ivSelect = itemView.findViewById(R.id.ivSelect);
            divider = itemView.findViewById(R.id.divider);
        }
    }

}
