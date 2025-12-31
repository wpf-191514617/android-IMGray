package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.bjz.comm.net.bean.AvatarPhotoBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcUserInfoBean;

import java.util.Collection;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.Util;


/**
 * 朋友圈详情页的回复列表
 */
public class FcDetailLikedUserAdapter extends BaseFcAdapter<FcLikeBean> {
    private final FcItemActionClickListener listener;
    private int thumbUp;
    private final Activity mContext;
    private SmartViewHolder smartViewHolder;
    private final int screenWidth;
    private int spanCount = 8;

    public FcDetailLikedUserAdapter(Activity context, Collection<FcLikeBean> collection, int layoutId, boolean flag, int thumbUp, FcItemActionClickListener listener) {
        super(collection, layoutId);
        this.flag = flag;
        this.mContext = context;
        this.thumbUp = thumbUp;
        this.listener = listener;
        screenWidth = Util.getScreenWidth(context);
    }

    //item类型
    private static int itemType = 0;
    private static final int ITEM_TYPE_ITEM = itemType++;
    private static final int ITEM_TYPE_LOAD_MORE = itemType++;


    public void setThumbUp(boolean isLike) {
        if (isLike) {
            this.thumbUp += 1;
        } else {
            this.thumbUp -= 1;
        }
    }

    public int getThumbUp() {
        return thumbUp;
    }

    @Override
    public int getItemViewType(int position) {
        int itemCount = getItemCount();
        if (itemCount < thumbUp &&  position == itemCount - 1 && getItemCount() % spanCount == 0) {
            return ITEM_TYPE_LOAD_MORE;
        } else {
            return ITEM_TYPE_ITEM;
        }
    }

    @Override
    public int getItemCount() {
        int itemCount = super.getItemCount();
        return itemCount >= thumbUp ? itemCount : (itemCount % spanCount == 1 ? itemCount - 1 : (itemCount % spanCount == 7 ? itemCount + 1 : itemCount));
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public SmartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == ITEM_TYPE_LOAD_MORE) {
            MryTextView mryTextView = new MryTextView(mContext);
            mryTextView.setId(mryTextView.hashCode());
            mryTextView.setBackground(ShapeUtils.create(mContext.getResources().getColor(R.color.color_FFF5F5F5), AndroidUtilities.dp(5)));
            mryTextView.setText("更多");
            FrameLayout.LayoutParams layoutParams = LayoutHelper.createFrame(40, 40);
            layoutParams.topMargin = AndroidUtilities.dp(4);
            layoutParams.bottomMargin = AndroidUtilities.dp(4);
            mryTextView.setLayoutParams(layoutParams);
            mryTextView.setGravity(Gravity.CENTER);
            mryTextView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            mryTextView.setTextColor(mContext.getResources().getColor(R.color.color_FFBCBCBC));
            mryTextView.setTextSize(12);
            mryTextView.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8));
            Drawable drawable = mContext.getResources().getDrawable(R.drawable.ic_fc_arrow_down);
            drawable.setBounds(0, 0, 0, 0);
            mryTextView.setCompoundDrawablesWithIntrinsicBounds(null, null, null, drawable);
            smartViewHolder = new SmartViewHolder(mryTextView, mListener);
            return smartViewHolder;
        } else {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_detail_liked_user, null), mListener);
        }
    }

    @Override
    protected void onBindViewHolder(SmartViewHolder viewHolder, FcLikeBean model, int position) {
        if (getItemViewType(position) == ITEM_TYPE_LOAD_MORE) {
            viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onAction(v, FcDetailAdapter.Index_click_load_more_like, position, model);
                    }
                }
            });
        } else {
            View itemView = viewHolder.itemView;
            itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            BackupImageView ivUserAvatar = itemView.findViewById(R.id.iv_user_avatar);
            ivUserAvatar.setRoundRadius(AndroidUtilities.dp(5));

            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) ivUserAvatar.getLayoutParams();
            lp.width = (int) (screenWidth - AndroidUtilities.dp(40) - AndroidUtilities.dp(8) * 7) / 8;
            lp.height = lp.width;
            ivUserAvatar.setLayoutParams(lp);
            //头像 名字
            String imgTag = lp.width + "_" + lp.width;//"40_40"
            bindUserInfo(model.getCreator(), ivUserAvatar, itemView, imgTag, position);
        }
    }


    private void bindUserInfo(FcUserInfoBean fcUserInfoBean, BackupImageView ivUserAvatar, View itemView, String imgTag, int position) {
        ivUserAvatar.setImageResource(R.drawable.shape_bg_item_fc_detail_user_avatar);
        if (fcUserInfoBean != null) {//组装本地数据库或者返回数据
            AvatarPhotoBean avatarPhotoBean = fcUserInfoBean.getPhoto();
            if (avatarPhotoBean != null) {
                int photoSize = avatarPhotoBean.getSmallPhotoSize();
                int localId = avatarPhotoBean.getSmallLocalId();
                long volumeId = avatarPhotoBean.getSmallVolumeId();
                if (photoSize != 0 && volumeId != 0 && avatarPhotoBean.getAccess_hash() != 0) {
                    TLRPC.TL_inputPeerUser inputPeer = new TLRPC.TL_inputPeerUser();
                    inputPeer.user_id = fcUserInfoBean.getUserId();
                    inputPeer.access_hash = fcUserInfoBean.getAccessHash();
                    ImageLocation imageLocation = new ImageLocation();
                    imageLocation.dc_id = 2;
                    imageLocation.photoPeer = inputPeer;
                    imageLocation.location = new TLRPC.TL_fileLocationToBeDeprecated();
                    imageLocation.location.local_id = localId;
                    imageLocation.location.volume_id = volumeId;
                    AvatarDrawable drawable = new AvatarDrawable();
                    drawable.setInfo(fcUserInfoBean.getUserId(), fcUserInfoBean.getFirstName(), fcUserInfoBean.getLastName());
//                    ivUserAvatar.setImage(imageLocation, "40_40", drawable, imageLocation.photoPeer);
                    ivUserAvatar.setImage(imageLocation, imgTag, drawable, imageLocation.photoPeer);
                    itemView.setTag(fcUserInfoBean.getUserId());
                }
            }
            ivUserAvatar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onAction(v, FcDetailAdapter.Index_click_avatar, position, fcUserInfoBean);
                    }
                }
            });
        }
    }

}


