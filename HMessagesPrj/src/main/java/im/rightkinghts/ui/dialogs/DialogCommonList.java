package im.rightkinghts.ui.dialogs;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;

public class DialogCommonList extends Dialog {

    public static final int STYLE_COMMON = 0;
    public static final int STYLE_TRANS = 1;
    public static final int STYLE_BOTTOM_IN_AND_OUT = 2;
    private View divider;
    private ListAdapter mAdapter;
    private int[] iTextColorArr;


    private RecyclerListView recyclerListView;
    private List<String> mArrDataSet;
    private List<Integer> mArrIcon;
    private TextView tvCancel;
    private TextView tvTitle;
    private int miTextColor;
    private RecyclerviewItemClickCallBack itemClickCallBack;

    public DialogCommonList(@NonNull Activity context, int animStyle) {
        this(context, null, null, 0, null, animStyle);
    }

    public DialogCommonList(@NonNull Activity context, List<String> arrList, int iTextColor, RecyclerviewItemClickCallBack callback) {
        this(context, arrList, null, iTextColor, callback, 0);
    }

    public DialogCommonList(@NonNull Activity context, List<String> arrList, List<Integer> arrIcon, int[] iTextColorArr, RecyclerviewItemClickCallBack callback, int animStyle) {
        this(context, arrList, arrIcon, iTextColorArr.length > 0 ? iTextColorArr[0] : 0, callback, animStyle);
        this.iTextColorArr = iTextColorArr;
    }

    public DialogCommonList(@NonNull Activity context, List<String> arrList, List<Integer> arrIcon, int iTextColor, RecyclerviewItemClickCallBack callback, int animStyle) {
        super(context, animStyle == 0 || animStyle == 1 ? R.style.commondialog : R.style.DialogStyleBottomInAndOut);
        setItemTextList(arrList);
        setItemIconList(arrIcon);
        setItemTextColor(iTextColor);
        setRecyclerViewItemClickCallBack(callback);
        init(context, animStyle);
    }

    private void init(Activity context, int animStyle) {
        @SuppressLint("InflateParams") final View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_common_list, null, false);
        setContentView(view);
        WindowManager m = context.getWindowManager();
        Display d = m.getDefaultDisplay();
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            window.setGravity(Gravity.BOTTOM);
            if (animStyle == STYLE_TRANS) {
                window.setWindowAnimations(R.style.dialog_trans_animation);
            }
            lp.dimAmount = 0.3f;
            lp.width = (int) (d.getWidth());
            window.setAttributes(lp);
        }
        setCancelable(true);

        View containerContent = view.findViewById(R.id.containerContent);
        tvTitle = view.findViewById(R.id.tv_title);
        divider = view.findViewById(R.id.divider);
        recyclerListView = view.findViewById(R.id.rlv_list);
        tvCancel = view.findViewById(R.id.tv_cancel);

//        containerContent.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
//        tvCancel.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(14), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvCancel.setText(LocaleController.getString(R.string.Cancel));
        if (miTextColor != 0) {
            tvCancel.setTextColor(miTextColor);
        }

        recyclerListView.setVerticalScrollBarEnabled(false);
        recyclerListView.setAdapter(mAdapter = new ListAdapter(context));
        recyclerListView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false) {
            @Override
            public boolean supportsPredictiveItemAnimations() {
                return false;
            }
        });
        recyclerListView.setOnItemClickListener((view12, position) -> {
            dismiss();
            if (itemClickCallBack != null) {
                itemClickCallBack.onRecyclerviewItemClick(position);
            }
        });

        tvCancel.setOnClickListener(view1 -> dismiss());
    }

    public DialogCommonList setTitle(CharSequence text, int color, int size) {
        tvTitle.setTextColor(color);
        tvTitle.setTextSize(size);
        tvTitle.setText(text);
        tvTitle.setVisibility(View.VISIBLE);
        divider.setVisibility(View.VISIBLE);
        return this;
    }

    public DialogCommonList setCancle(int color, int size) {
        if (color != 0) {
            tvCancel.setTextColor(color);
        }
        if (size != 0) {
            tvCancel.setTextSize(size);
        }
        return this;
    }

    public DialogCommonList setRvLayoutManager(RecyclerView.LayoutManager manager) {
        if (manager != null) {
            recyclerListView.setLayoutManager(manager);
        }
        return this;
    }

    public DialogCommonList setAdapter(RecyclerView.Adapter adapter) {
        if (adapter != null) {
            recyclerListView.setAdapter(adapter);
        }
        return this;
    }

    public DialogCommonList setItemTextList(List<String> textList) {
        mArrDataSet = textList;
        return this;
    }

    public DialogCommonList setItemIconList(List<Integer> iconList) {
        mArrIcon = iconList;
        return this;
    }

    public DialogCommonList setItemTextColor(int textColor) {
        miTextColor = textColor;
        return this;
    }

    public DialogCommonList setRecyclerViewItemClickCallBack(RecyclerviewItemClickCallBack callBack) {
        itemClickCallBack = callBack;
        return this;
    }

    public DialogCommonList setTitleDividerVisible(int visible) {
        divider.setVisibility(visible);
        return this;
    }

    public TextView getTitleView() {
        return tvTitle;
    }

    public TextView getCancelView() {
        return tvCancel;
    }

    public View getDivider() {
        return divider;
    }


    public class ListAdapter extends RecyclerListView.SelectionAdapter {
        private Context mContext;

        public ListAdapter(Context context) {
            mContext = context;
        }

        @Override
        public int getItemCount() {
            return mArrDataSet.size();
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (mArrIcon != null) {
                ((ImageView) (holder.itemView.findViewById(R.id.iv_image))).setImageResource(mArrIcon.get(position));
            } else {
                ((ImageView) (holder.itemView.findViewById(R.id.iv_image))).setVisibility(View.GONE);
            }
            TextView tvView = holder.itemView.findViewById(R.id.tv_view);
            tvView.setText(mArrDataSet.get(position));
            if (miTextColor != 0) {
                if (iTextColorArr != null && position < iTextColorArr.length) {
                    tvView.setTextColor(iTextColorArr[position]);
                } else {
                    tvView.setTextColor(miTextColor);
                }
            }
            if (position == mArrDataSet.size() - 1)
                holder.itemView.findViewById(R.id.tv_bottom).setVisibility(View.INVISIBLE);
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(mContext).inflate(R.layout.item_dialog_common_list, null, false);
            return new RecyclerListView.Holder(view);
        }
    }

    public interface RecyclerviewItemClickCallBack {
        void onRecyclerviewItemClick(int position);
    }
}
