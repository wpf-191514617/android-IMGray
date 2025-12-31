package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.app.Activity;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.recyclerview.widget.GridLayoutManager;

import com.bjz.comm.net.bean.RespFcAlbumListBean;
import com.bjz.comm.net.utils.HttpUtils;

import java.util.Collection;
import java.util.Iterator;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;
import im.rightkinghts.ui.hviews.dialogs.Util;

public class FriendsCircleAlbumListAdapter extends BaseFcAdapter<RespFcAlbumListBean> {
    private final Activity mActivity;
    private final int screenWidth;

    public FriendsCircleAlbumListAdapter(Collection<RespFcAlbumListBean> collection, int layoutId, AdapterView.OnItemClickListener listener, Activity mActivity) {
        super(collection, layoutId, listener);
        this.mActivity = mActivity;
        screenWidth = Util.getScreenWidth(mActivity);
    }

    @Override
    public SmartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(mLayoutId, parent, false);
        return new SmartViewHolder(itemView, mListener);
    }

    @Override
    protected void onBindViewHolder(SmartViewHolder holder, RespFcAlbumListBean model, int position) {
        RelativeLayout rl_item_fc_album_list = holder.itemView.findViewById(R.id.rl_item_fc_album_list);
        GridLayoutManager.LayoutParams lp = (GridLayoutManager.LayoutParams) rl_item_fc_album_list.getLayoutParams();
        lp.width = (int) (screenWidth - Util.dp2px(mActivity, 40)) / 3;
        lp.height = lp.width;
        lp.bottomMargin = AndroidUtilities.dp(2);
        rl_item_fc_album_list.setLayoutParams(lp);
        ImageView iv_fc_img_thumb = holder.itemView.findViewById(R.id.iv_fc_img_thumb);
        if (model != null && !TextUtils.isEmpty(model.getThum())) {
            GlideUtils.getInstance().load(HttpUtils.getInstance().getDownloadFileUrl() + model.getThum(), mActivity, iv_fc_img_thumb, R.drawable.fc_default_pic);
        }
        ImageView iv_play_button = holder.itemView.findViewById(R.id.iv_play_button);
        iv_play_button.setVisibility(model.getExt() == 2 ? View.VISIBLE : View.GONE);
    }

    /**
     * 根据帖子id遍历移除
     *
     * @param forumID
     */
    public void removeItemByForumID(long forumID) {
        if (mList != null && mList.size() > 0) {
            Iterator<RespFcAlbumListBean> iterator = mList.iterator();
            int i = 0;
            int startIndex = -1;
            int count = 0;
            while (iterator.hasNext()) {
                if (iterator.next().getMainID() == forumID) {
                    iterator.remove();
                    if (startIndex == -1) {
                        startIndex = i;
                    }
                    count++;
                }
                i++;
            }
            if (startIndex != -1 && count > 0) {
                notifyItemRangeRemoved(startIndex, count);
            }

        }
    }

}
