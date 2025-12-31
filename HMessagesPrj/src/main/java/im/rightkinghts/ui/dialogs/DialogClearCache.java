package im.rightkinghts.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.settings.CacheControlSettingActivity;

public class DialogClearCache extends Dialog {
    private RecyclerListView recyclerListView;
    private List<CacheControlSettingActivity.CacheInfo> mArrDataSet;
    private ListAdapter mAdapter = null;
    private TextView tvCancel, tvClear;
    private boolean[] mArrByte;
    private long miTotal = 0;

    public DialogClearCache(@NonNull Activity context, List<CacheControlSettingActivity.CacheInfo> arrList, CacheClearSelectCallback callback) {
        super(context, R.style.commondialog);
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_clear_cache, null);  //通过LayoutInflater获取布局
        setContentView(view);  //设置view

        WindowManager m = context.getWindowManager();    //
        Display d = m.getDefaultDisplay(); // 获取屏幕宽、高	//
        Window window = getWindow();
        WindowManager.LayoutParams lp = window.getAttributes();
        window.setGravity(Gravity.BOTTOM);

        lp.width = (int) (d.getWidth());
        window.setAttributes(lp);
        setCancelable(true);

        mArrDataSet = arrList;
        mArrByte = new boolean[arrList.size()];
        tvCancel = view.findViewById(R.id.tv_cancel);
        tvClear = view.findViewById(R.id.tv_clear);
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
                mArrByte[position] = !mArrByte[position];
                long lsize = 0;
                for (int i = 0; i < mArrDataSet.size(); i++) {
                    if (mArrByte[i]) {
                        lsize += mArrDataSet.get(i).getMlCacheSize();
                    }
                }
                tvClear.setText(LocaleController.formatString("ClearFewChatsTitle", R.string.ClearFewChatsTitle, AndroidUtilities.formatFileSize(lsize)));
                mAdapter.notifyDataSetChanged();
            }
        });

        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        tvClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                if (callback != null)
                    callback.onCacheClearSelect(mArrByte);
            }
        });

        tvClear.setText(LocaleController.formatString("ClearFewChatsTitle", R.string.ClearFewChatsTitle, AndroidUtilities.formatFileSize(0)));
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {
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
            ((TextView) (holder.itemView.findViewById(R.id.tv_name))).setText(getNameByIndex(mArrDataSet.get(position).getMiIndex()));
            ((TextView) (holder.itemView.findViewById(R.id.tv_size))).setText(AndroidUtilities.formatFileSize(mArrDataSet.get(position).getMlCacheSize()));
            if (mArrByte[position]) {
                ((ImageView) holder.itemView.findViewById(R.id.iv_choose)).setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_featuredStickers_addedIcon), PorterDuff.Mode.SRC_IN));
                ((ImageView) holder.itemView.findViewById(R.id.iv_choose)).setImageDrawable(mContext.getResources().getDrawable(R.mipmap.ic_selected));
            } else {
                ((ImageView) holder.itemView.findViewById(R.id.iv_choose)).setImageDrawable(null);
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(mContext).inflate(R.layout.item_dialog_clear_cache, null, false);
            return new RecyclerListView.Holder(view);
        }

        private String getNameByIndex(int a) {
            String name = "";
            if (a == 0) {
                name = LocaleController.getString("LocalPhotoCache", R.string.LocalPhotoCache);
            } else if (a == 1) {
                name = LocaleController.getString("LocalVideoCache", R.string.LocalVideoCache);
            } else if (a == 2) {
                name = LocaleController.getString("LocalDocumentCache", R.string.LocalDocumentCache);
            } else if (a == 3) {
                name = LocaleController.getString("LocalMusicCache", R.string.LocalMusicCache);
            } else if (a == 4) {
                name = LocaleController.getString("LocalAudioCache", R.string.LocalAudioCache);
            } else if (a == 5) {
                name = LocaleController.getString("LocalCache", R.string.LocalCache);
            }
            return name;
        }
    }

    public interface CacheClearSelectCallback {
        void onCacheClearSelect(boolean[] arrBln);
    }
}
