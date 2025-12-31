package im.rightkinghts.ui.hui.discoveryweb;

import android.app.Activity;
import android.app.Dialog;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.DividerCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.MryAlphaLinearLayout;
import im.rightkinghts.ui.hviews.MryLinearLayout;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.helper.MryLayout;

public class DiscoveryJumpMenuDialog extends Dialog {

    private RecyclerListView rv;


    public DiscoveryJumpMenuDialog(@NonNull Activity context) {
        super(context, R.style.DialogStyleBottomInAndOut);
        init(context);
    }

    private void init(Activity context) {
        MryLinearLayout rootView = new MryLinearLayout(context);
        rootView.setBackgroundColor(Theme.getColor(Theme.key_dialogBackgroundGray));
        rootView.setRadius(AndroidUtilities.dp(10), MryLayout.HIDE_RADIUS_SIDE_BOTTOM);
        setContentView(rootView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        WindowManager m = context.getWindowManager();
        Display d = m.getDefaultDisplay();
        Window window = getWindow();
        int width = 0;
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            window.setGravity(Gravity.BOTTOM);
            lp.width = (int) (d.getWidth());
            width = lp.width;
            lp.dimAmount = 0.5f;
            window.setAttributes(lp);
        }
        setCancelable(true);

        rootView.setOrientation(LinearLayout.VERTICAL);

        LinearLayout llGameInfo = new LinearLayout(context);
        llGameInfo.setOrientation(LinearLayout.HORIZONTAL);
        rootView.addView(llGameInfo, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 55));

        DividerCell divider = new DividerCell(context);
        rootView.addView(divider, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0.5f));

        rv = new RecyclerListView(context);
        rv.setMinimumHeight(AndroidUtilities.dp(143));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        rootView.addView(rv, lp);
        rv.setLayoutManager(new GridLayoutManager(context, 4));
        //                iv.setMinimumWidth(AndroidUtilities.dp(72));
        RecyclerListView.SelectionAdapter adapter = new RecyclerListView.SelectionAdapter() {
            @Override
            public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
                return true;
            }

            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                MryAlphaLinearLayout ll = new MryAlphaLinearLayout(context);
                ll.setPadding(0, 0, 0, AndroidUtilities.dp(10));
                ll.setOrientation(LinearLayout.VERTICAL);
                ImageView iv = new ImageView(context);
//                iv.setMinimumWidth(AndroidUtilities.dp(72));
                iv.setTag(Holder.TAG_IV);
                ll.addView(iv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
                MryTextView tv = new MryTextView(context);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, AndroidUtilities.sp2px(12));
                tv.setTag(Holder.TAG_TV);
                tv.setTextColor(Theme.key_windowBackgroundWhiteGrayText3);
                ll.addView(tv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
                return new Holder(ll);
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder1, int position) {
                final Holder holder = (Holder) holder1;
                String text;
                int resId;
                if (position == 0) {
                    text = LocaleController.getString(R.string.Fold);
                    resId = R.mipmap.ic_folder;
                } else {
                    text = LocaleController.getString(R.string.Refresh);
                    resId = R.mipmap.ic_refresh;
                }
                holder.iv.setImageResource(resId);
                holder.tv.setText(text);
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        };
        rv.setAdapter(adapter);

        MryTextView btnCancel = new MryTextView(context);
        btnCancel.setGravity(Gravity.CENTER);
        btnCancel.setTextSize(TypedValue.COMPLEX_UNIT_PX, AndroidUtilities.sp2px(15));
        btnCancel.setText(LocaleController.getString(R.string.Cancel));
        btnCancel.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        btnCancel.setOnClickListener(v -> dismiss());
        rootView.addView(btnCancel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 50));
    }

    public void setOnItemClickListener(RecyclerListView.OnItemClickListener listener) {
        if (rv != null) {
            rv.setOnItemClickListener((view, position) -> {
                dismiss();
                if (listener != null) {
                    listener.onItemClick(view, position);
                }
            });
        }
    }


    private static class Holder extends RecyclerListView.Holder {
        static int TAG_IV = 1;
        static int TAG_TV = 2;
        ImageView iv;
        MryTextView tv;

        public Holder(View itemView) {
            super(itemView);
            iv = itemView.findViewWithTag(TAG_IV);
            tv = itemView.findViewWithTag(TAG_TV);
        }
    }
}
