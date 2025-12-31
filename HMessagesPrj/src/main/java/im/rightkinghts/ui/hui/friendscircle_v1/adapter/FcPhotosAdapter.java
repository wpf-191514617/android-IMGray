package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.bjz.comm.net.bean.FcMediaBean;
import com.bjz.comm.net.utils.HttpUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;


/**
 * 朋友圈item图片
 */
public class FcPhotosAdapter extends BaseFcAdapter<FcMediaBean> {

    private Activity mContext;
    private OnPicClickListener mOnPicClickListener;
    private ArrayList<String> bigPicList = new ArrayList<>();
    private final int screenWidth;


    public FcPhotosAdapter(Collection<FcMediaBean> collection, Activity mContext, int layoutId, int screenWidth, OnPicClickListener listener, boolean flag) {
        super(collection, layoutId);
        this.mContext = mContext;
        this.mOnPicClickListener = listener;
        this.flag = flag;
        this.screenWidth = screenWidth;
    }

    @Override
    protected void onBindViewHolder(SmartViewHolder abrItem, FcMediaBean model, int position) {
        ImageView item_icon = abrItem.itemView.findViewById(R.id.item_icon);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) item_icon.getLayoutParams();
        String picName;
        if (getItemCount() == 1) {
            lp.width = (screenWidth - AndroidUtilities.dp(40)) / 3 * 2;
            lp.height = lp.width / 3 * 4;
            picName = model.getName();
        } else {
//            lp.width = (int) (Util.getScreenWidth(mContext) - AndroidUtilities.dp(56)) / 3;
            lp.width = (int) (screenWidth - AndroidUtilities.dp(40)) / 3 - AndroidUtilities.dp(2);
            lp.height = lp.width;
//            lp.bottomMargin = AndroidUtilities.dp(4);
            picName = model.getExt() == 3 ? model.getName() : model.getThum();
        }
//        item_icon.setPadding(0,AndroidUtilities.dp(2),0,AndroidUtilities.dp(2));
        item_icon.setLayoutParams(lp);
        GlideUtils.getInstance().load(HttpUtils.getInstance().getDownloadFileUrl() + picName,
                mContext,
                item_icon,
                R.drawable.shape_fc_default_pic_bg
        );
        FcMediaBean fcMediaBean = mList.get(position);
        if (fcMediaBean != null) {
            bigPicList.add(fcMediaBean.getName());
        }
        item_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mOnPicClickListener != null) {
                    mOnPicClickListener.onPicClick(v, bigPicList, position);
                }
            }
        });
    }


    public interface OnPicClickListener {
        void onPicClick(View view, List<String> datalist, int position);
    }
}
