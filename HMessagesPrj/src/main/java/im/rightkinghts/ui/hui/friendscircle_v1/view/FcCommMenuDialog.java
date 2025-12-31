package im.rightkinghts.ui.hui.friendscircle_v1.view;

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
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.DividerCell;
import im.rightkinghts.ui.components.RecyclerListView;


/**
 * 朋友圈操作菜单
 */
public class FcCommMenuDialog extends Dialog {

    public static final int STYLE_COMMON = 0;
    public static final int STYLE_TRANS = 1;

    private final DividerCell divider;
    private final ListAdapter mAdapter;
    private int[] iTextColorArr;

    private RecyclerListView recyclerListView;
    private List<String> mArrDataSet;
    private List<Integer> mArrIcon;
    private TextView tvCancel;
    private TextView tvTitle;
    private int miTextColor;


    public FcCommMenuDialog setTitle(CharSequence text, int color, int size) {
        tvTitle.setTextColor(color);
        tvTitle.setTextSize(size);
        tvTitle.setText(text);
        tvTitle.setVisibility(View.VISIBLE);
        divider.setVisibility(View.VISIBLE);
        return this;
    }

    public FcCommMenuDialog setCancle(int color, int size) {
        if (color != 0) {
            tvCancel.setTextColor(color);
        }
        if (size != 0) {
            tvCancel.setTextSize(size);
        }
        return this;
    }


    public FcCommMenuDialog(@NonNull Activity context, List<String> arrList, int iTextColor, RecyclerviewItemClickCallBack callback) {
        this(context, arrList, null, iTextColor, callback, 0);
    }

    public FcCommMenuDialog(@NonNull Activity context, List<String> arrList, List<Integer> arrIcon, int[] iTextColorArr, RecyclerviewItemClickCallBack callback, int animStyle) {
        this(context, arrList, arrIcon, iTextColorArr.length > 0 ? iTextColorArr[0] : 0, callback, animStyle);
        this.iTextColorArr = iTextColorArr;
    }

    public FcCommMenuDialog(@NonNull Activity context, List<String> arrList, List<Integer> arrIcon, int iTextColor, RecyclerviewItemClickCallBack callback, int animStyle) {
        super(context, R.style.commondialog);
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_fc_comm_menu, null);  //通过LayoutInflater获取布局
        setContentView(view);  //设置view

        WindowManager m = context.getWindowManager();    //
        Display d = m.getDefaultDisplay(); // 获取屏幕宽、高	//
        Window window = getWindow();
        WindowManager.LayoutParams lp = window.getAttributes();
        window.setGravity(Gravity.BOTTOM);
        if (animStyle == STYLE_TRANS) {
            window.setWindowAnimations(R.style.dialog_trans_animation);
        }
        lp.dimAmount = 0.3f;

        lp.width = (int) (d.getWidth());
        window.setAttributes(lp);
        setCancelable(true);

        mArrDataSet = arrList;
        mArrIcon = arrIcon;
        miTextColor = iTextColor;
        tvCancel = view.findViewById(R.id.tv_cancel);
        tvTitle = view.findViewById(R.id.tv_title);

        divider = view.findViewById(R.id.divider);
        divider.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        view.findViewById(R.id.containerContent).setBackground(ShapeUtils.create(Theme.getColor(Theme.key_windowBackgroundWhite), AndroidUtilities.dp(10)));
        tvCancel.setBackground(ShapeUtils.create(Theme.getColor(Theme.key_windowBackgroundWhite), AndroidUtilities.dp(10)));
        recyclerListView = view.findViewById(R.id.rlv_list);
        recyclerListView.setVerticalScrollBarEnabled(false);
        recyclerListView.setAdapter(mAdapter = new ListAdapter(context));
        recyclerListView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false) {
            @Override
            public boolean supportsPredictiveItemAnimations() {
                return false;
            }
        });
        recyclerListView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                dismiss();
                if (callback != null)
                    callback.onRecyclerviewItemClick(position);
            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
//        if (miTextColor != 0 && Theme.getCurrentTheme().isLight()) {
//            tvCancel.setTextColor(miTextColor);
//        } else {
        tvCancel.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
//        }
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
            LinearLayout linearLayout = (LinearLayout) (holder.itemView.findViewById(R.id.ll_item_menu_container));
            if (mArrIcon != null) {
                linearLayout.setGravity(Gravity.START);
                ((ImageView) (holder.itemView.findViewById(R.id.iv_image))).setImageResource(mArrIcon.get(position));
            } else {
                linearLayout.setGravity(Gravity.CENTER);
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
            holder.itemView.findViewById(R.id.tv_bottom).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            if (position == mArrDataSet.size() - 1) {
                holder.itemView.findViewById(R.id.tv_bottom).setVisibility(View.INVISIBLE);
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(mContext).inflate(R.layout.item_dialog_fc_comm_menu, null, false);
            return new RecyclerListView.Holder(view);
        }
    }

    public interface RecyclerviewItemClickCallBack {
        void onRecyclerviewItemClick(int position);
    }
}
