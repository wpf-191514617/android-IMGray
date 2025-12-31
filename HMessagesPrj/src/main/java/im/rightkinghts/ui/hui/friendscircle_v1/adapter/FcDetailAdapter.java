package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.app.Activity;
import android.content.Context;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.AvatarPhotoBean;
import com.bjz.comm.net.bean.FCEntitysResponse;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcMediaBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.TopicBean;
import com.bjz.comm.net.expandViewModel.StatusType;
import com.bjz.comm.net.utils.HttpUtils;
import com.preview.IndicatorType;
import com.preview.PhotoPreview;
import com.preview.interfaces.ImageLoader;
import com.preview.interfaces.OnLongClickListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.decoration.GridSpaceItemDecoration;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCLinkSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcClickSpanListener;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.view.FcVideoPlayerView;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.StringUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanAtUserCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanCreateListener;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanTopicCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanUrlCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.LinkSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.expandTextView.ExpandableTextView;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.FlowLayout;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.TagAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.TagFlowLayout;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextBuilder;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextView;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.Util;


/**
 * 朋友圈详情页面的adapter
 */
public class FcDetailAdapter extends BaseFcAdapter<FcReplyBean> {
    private final int currentUserId;
    private String TAG = FcDetailAdapter.class.getSimpleName();
    private final int mGuid;
    private Activity mContext;
    private FcItemActionClickListener listener;
    private PhotoPreview photoPreview;//查看大图

    private static int index = 0;
    public static final int Index_click_avatar = index++;
    public static final int Index_download_photo = index++;
    public static final int Index_download_video = index++;
    public static final int Index_click_forum_like = index++;
    public static final int Index_click_comment_like = index++;
    public static final int Index_click_comment = index++;
    public static final int Index_click_more_reply = index++;
    public static final int Index_click_location = index++;
    public static final int Index_click_load_more_like = index++;

    public static final int Index_child_reply_click_avatar = index++;
    public static final int Index_child_reply_click_like = index++;

    private final int screenWidth;
    //详情的内容
    private RespFcListBean mFcContentBean;
    private RelativeLayout rlLikeUsers;
    private RecyclerView rvLikeUsers;
    private FcDetailLikedUserAdapter fcLikedUserAdapter;
    private boolean isShowAtUser = false;//是否高亮@用户
    private GridLayoutManager likeLayoutManager;


    public FcDetailAdapter(Collection<FcReplyBean> collection, Activity mContext, int guid, FcItemActionClickListener listener) {
        super(collection, R.layout.item_fc_detail_parent_reply);
        this.mContext = mContext;
        this.mGuid = guid;
        this.listener = listener;
        photoPreview = new PhotoPreview((FragmentActivity) mContext, false, new ImageLoader() {
            @Override
            public void onLoadImage(int position, Object object, ImageView imageView) {
                KLog.d("-------大图-" + HttpUtils.getInstance().getDownloadFileUrl() + object);
                GlideUtils.getInstance().loadNOCentercrop(HttpUtils.getInstance().getDownloadFileUrl() + object, mContext, imageView, 0);
            }
        });
        photoPreview.setIndicatorType(IndicatorType.DOT);
        photoPreview.setLongClickListener(new OnLongClickListener() {
            @Override
            public void onLongClick(FrameLayout rootView, Object path, int position) {
                setAction(rootView, Index_download_photo, position, path);
            }
        });
        screenWidth = Util.getScreenWidth(mContext);
        currentUserId = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id;
    }

    public void setFcContentData(RespFcListBean mFcContentBean) {
        this.mFcContentBean = mFcContentBean;
        if (mFcContentBean != null) {
            isShowAtUser = mFcContentBean.isRecommend();
        }
    }

    public RespFcListBean getFcContentBean() {
        return mFcContentBean;
    }

    public void setFcLikeBeans(int pageNo, ArrayList<FcLikeBean> fcLikeBeans) {
        if (rlLikeUsers != null && rvLikeUsers != null) {
            if (fcLikeBeans != null && fcLikeBeans.size() > 0) {
                rlLikeUsers.setVisibility(View.VISIBLE);
                if (fcLikedUserAdapter == null) {
                    setLikedUserView();
                }
                if (pageNo == 0) {
                    fcLikedUserAdapter.refresh(fcLikeBeans);
                } else {
                    fcLikedUserAdapter.loadMore(fcLikeBeans);
                }
            } else {
                rlLikeUsers.setVisibility(View.GONE);
            }
        }
    }

    public FcDetailLikedUserAdapter getFcLikedUserAdapter() {
        return fcLikedUserAdapter;
    }

    public void doLikeUserChanged(FcLikeBean data, boolean isLike) {
        if (rlLikeUsers != null && rvLikeUsers != null) {
            if (isLike) {
                rlLikeUsers.setVisibility(View.VISIBLE);
                if (fcLikedUserAdapter == null) {
                    setLikedUserView();
                } else {
                    fcLikedUserAdapter.setThumbUp(true);
                }
                List<FcLikeBean> fcLikeBeans = fcLikedUserAdapter.getDataList();
                if (fcLikeBeans == null) {
                    fcLikeBeans = new ArrayList<>();
                    fcLikeBeans.add(data);
                    fcLikedUserAdapter.refresh(fcLikeBeans);
                } else {
//                  fcLikedUserAdapter.setThumbUp(true);
                    fcLikedUserAdapter.getDataList().add(0, data);
                    int size = fcLikedUserAdapter.getDataList().size();
                    int thumbUp = fcLikedUserAdapter.getThumbUp();
                    if (size < thumbUp && (size % 8 == 0 || size % 8 == 1)) {
                        fcLikedUserAdapter.notifyDataSetChanged();
                    } else {
                        fcLikedUserAdapter.notifyItemInserted(0);
                    }
                }
            } else {
                if (fcLikedUserAdapter != null && rlLikeUsers.getVisibility() == View.VISIBLE) {
                    List<FcLikeBean> fcLikeBeans = fcLikedUserAdapter.getDataList();
                    if (fcLikeBeans != null && fcLikeBeans.size() > 0 && likeLayoutManager != null) {
                        int itemCount = fcLikeBeans.size();
                        for (int i1 = 0; i1 < itemCount; i1++) {
                            View view = likeLayoutManager.findViewByPosition(i1);
                            if (view.getTag() != null && ((int) view.getTag()) == data.getCreateBy()) {
                                fcLikedUserAdapter.getDataList().remove(i1);
                                fcLikedUserAdapter.setThumbUp(false);
                                int size = fcLikedUserAdapter.getDataList().size();
                                int thumbUp = fcLikedUserAdapter.getThumbUp();
                                if (size < thumbUp && (size % 8 == 0 || size % 8 == 7)) {
                                    fcLikedUserAdapter.notifyDataSetChanged();
                                } else {
                                    fcLikedUserAdapter.notifyItemRemoved(i1);
                                    fcLikedUserAdapter.notifyItemRangeChanged(i1, fcLikedUserAdapter.getItemCount());
                                }
                                break;
                            }
                        }
                    }
                    if (fcLikedUserAdapter.getDataList().size() == 0) {
                        rlLikeUsers.setVisibility(View.GONE);
                    }
                }
            }

        }
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public FcReplyBean getEndListId() {
        if (mList.size() == 0) {
            return null;
        } else {
            return mList.get(mList.size() - 1 - getFooterSize());
        }
    }

    public int getFooterSize() {
        int size = 0;
        if (getDataList().size() > 1) {
            FcReplyBean fcReplyBean = getDataList().get(getItemCount() - 1);
            if (fcReplyBean != null && fcReplyBean.getCommentID() == 0) {
                return 1;
            }
        }
        return size;
    }

    //item类型
    private static int itemType = 0;
    private static final int ITEM_TYPE_HEADER = itemType++;
    private static final int ITEM_TYPE_BOTTOM = itemType++;
    private static final int ITEM_TYPE_REPLY = itemType++;

    @Override
    public int getItemViewType(int position) {
        //头部view
        if (position == 0 && mFcContentBean != null) {
            return ITEM_TYPE_HEADER;
        } else if (position == getItemCount() - 1 && mList.get(position).getCommentID() == 0) {
            return ITEM_TYPE_BOTTOM;
        } else {
            return ITEM_TYPE_REPLY;
        }
    }

    @Override
    public SmartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == ITEM_TYPE_HEADER) {
            return new FcVideoViewHold(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_detail_header_content, parent, false), mListener);
        } else if (viewType == ITEM_TYPE_BOTTOM) {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_fc_footer, parent, false), mListener);
        } else {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_detail_parent_reply, parent, false), mListener);
        }
    }

    @Override
    protected void onBindViewHolder(SmartViewHolder viewHolder, FcReplyBean model, int position) {
        viewHolder.itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        if (getItemViewType(position) == ITEM_TYPE_HEADER) {
            View itemView = viewHolder.itemView;
            BackupImageView ivUserAvatar = itemView.findViewById(R.id.iv_user_avatar);
            ivUserAvatar.setRoundRadius(AndroidUtilities.dp(5));
            MryTextView tvUserName = itemView.findViewById(R.id.tv_user_name);
            MryTextView tvPublishTime = itemView.findViewById(R.id.tv_publish_time);
            MryTextView tvGender = itemView.findViewById(R.id.tv_gender);
            TagFlowLayout viewTopics = itemView.findViewById(R.id.view_topics);
            MryTextView btnReply = itemView.findViewById(R.id.btn_reply);
            MryTextView btnLike = itemView.findViewById(R.id.btn_like);
            ViewStub viewStubLocation = itemView.findViewById(R.id.viewStub_location);
            rlLikeUsers = itemView.findViewById(R.id.rl_like_users);
            itemView.findViewById(R.id.view_divider).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            itemView.findViewById(R.id.view_divider1).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            // FcBorderLayout view_divider = itemView.findViewById(R.id.view_divider);
            // Drawable[] compoundDrawables = btnLike.getCompoundDrawables();
            // int offsetX = btnLike.getLeft() + AndroidUtilities.dp(10);
            // if (compoundDrawables.length > 0 && compoundDrawables[0] != null) {
            //     Drawable compoundDrawable = compoundDrawables[0];
            //     Rect bounds = compoundDrawable.getBounds();
            //     offsetX = btnLike.getLeft() + bounds.centerX();
            // }
            // view_divider.setTriangleOffsetX(offsetX, AndroidUtilities.dp(10));
            rvLikeUsers = itemView.findViewById(R.id.rv_like_users);
            //头像 名字
            bindUserInfo(mFcContentBean.getCreatorUser(), mFcContentBean.getCreateAt(), ivUserAvatar, tvUserName, tvGender, tvPublishTime, position);
            //文字内容
            setTextView(itemView, mFcContentBean);
            //图片，视频
            CardView flMediaContainer = itemView.findViewById(R.id.fl_media_container);
            RecyclerView rlFcDetailPhotos = itemView.findViewById(R.id.rv_photos);
            FcVideoPlayerView rlFcDetailVideo = itemView.findViewById(R.id.view_video);
            if (mFcContentBean.getMedias() != null && mFcContentBean.getMedias().size() > 0) {
                flMediaContainer.setVisibility(View.VISIBLE);
                FcMediaBean fcMediaBean = mFcContentBean.getMedias().get(0);
                if (fcMediaBean.getExt() == 1 || fcMediaBean.getExt() == 3) {
                    flMediaContainer.setBackground(ShapeUtils.create(Theme.getColor(Theme.key_windowBackgroundWhite), 8));
                    setPhotosView(rlFcDetailPhotos, mFcContentBean.getMedias());
                    rlFcDetailPhotos.setVisibility(View.VISIBLE);
                } else if (fcMediaBean.getExt() == 2) {
                    itemView.setTag(HttpUtils.getInstance().getDownloadFileUrl() + fcMediaBean.getName());
                    setVideoView(rlFcDetailVideo, fcMediaBean, position);
                    rlFcDetailVideo.setVisibility(View.VISIBLE);
                }
            } else {
                flMediaContainer.setVisibility(View.GONE);
            }
            //话题
            setTopicsInfo(viewTopics, mFcContentBean.getTopic());
            //点赞
            btnLike.setSelected(mFcContentBean.isHasThumb());
            btnLike.setText(mFcContentBean.getThumbUp() > 0 ? String.valueOf(mFcContentBean.getThumbUp()) : "0");
            btnLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    btnLike.setClickable(false);
                    setAction(v, Index_click_forum_like, position, mFcContentBean);
                }
            });
            //评论
            btnReply.setText(mFcContentBean.getCommentCount() > 0 ? String.valueOf(mFcContentBean.getCommentCount()) : "0");
            btnReply.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setAction(v, Index_click_comment, position, model);
                }
            });
            //设置定位信息
            String name = mFcContentBean.getLocationName();
            String city = mFcContentBean.getLocationCity();
            MryTextView tvFcDetailLocation = null;
            if (!TextUtils.isEmpty(name)) {
                if (!TextUtils.isEmpty(city) && !TextUtils.equals(name, city)) {
                    name = city.replace("市", "") + "·" + name;
                }
                if (null != viewStubLocation && viewStubLocation.getParent() != null) {
                    View inflate = viewStubLocation.inflate();
                    tvFcDetailLocation = inflate.findViewById(R.id.tv_fc_detail_location);
                } else {
                    tvFcDetailLocation = itemView.findViewById(R.id.tv_fc_detail_location);
                }
            }
            if (tvFcDetailLocation != null) {
                tvFcDetailLocation.setVisibility(TextUtils.isEmpty(name) ? View.GONE : View.VISIBLE);
                tvFcDetailLocation.setText(TextUtils.isEmpty(name) ? "" : name);
                tvFcDetailLocation.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        setAction(v, Index_click_location, position, mFcContentBean);
                    }
                });
            }

            //设置点赞用户信息
//            ArrayList<FcLikeBean> fcLikeBeans = mFcContentBean.getLikeds();
//            if (fcLikeBeans != null && fcLikeBeans.size() > 0) {
//                rlLikeUsers.setVisibility(View.VISIBLE);
//                setLikedUserInfo(rvLikeUsers, fcLikeBeans);
//            } else {
//                rlLikeUsers.setVisibility(View.GONE);
//            }
        } else if (getItemViewType(position) == ITEM_TYPE_BOTTOM) {

        } else {
            View itemView = viewHolder.itemView;
            RichTextView txt_parent_comment = itemView.findViewById(R.id.txt_parent_comment);
            LinearLayout rlChildReply = itemView.findViewById(R.id.rl_child_reply);
            if (!Theme.getCurrentTheme().isLight()) {
                rlChildReply.setBackground(ShapeUtils.create(Theme.getColor(Theme.key_windowBackgroundGray), AndroidUtilities.dp(4)));
            }
            BackupImageView ivUserAvatar = itemView.findViewById(R.id.iv_user_avatar);
            ivUserAvatar.setRoundRadius(AndroidUtilities.dp(5));
            MryTextView tvUserName = itemView.findViewById(R.id.tv_user_name);
            MryTextView tvPublishTime = itemView.findViewById(R.id.tv_publish_time);
            MryTextView btnLike = itemView.findViewById(R.id.btn_like);
            itemView.findViewById(R.id.view_divider).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            //头像 名字
            bindUserInfo(model.getCreator(), model.getCreateAt(), ivUserAvatar, tvUserName, null, tvPublishTime, position);
            //点赞
            btnLike.setSelected(model.isHasThumb());
            btnLike.setText(model.getThumbUp() > 0 ? String.valueOf(model.getThumbUp()) : "0");
            btnLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    btnLike.setClickable(false);
                    setAction(v, Index_click_comment_like, position, model);
                }
            });
            //设置评论回复
            bindReplyView(model, txt_parent_comment, false, position, -1, itemView);
            ArrayList<FcReplyBean> childFcReplyBean = model.getSubComment();
            if (childFcReplyBean != null && childFcReplyBean.size() > 0) {
                rlChildReply.removeAllViews();
                for (int i = 0; i < childFcReplyBean.size(); i++) {
                    if (i == 2) {//最多显示两条
                        break;
                    }
                    RichTextView txt_comment = new RichTextView(mContext);
                    txt_comment.setGravity(Gravity.CENTER_VERTICAL);
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (i != 0) {
                        layoutParams.topMargin = AndroidUtilities.dp(4);
                    }
                    txt_comment.setLayoutParams(layoutParams);
                    txt_comment.setTextColor(mContext.getResources().getColor(R.color.black));
                    txt_comment.setTextSize(14);
                    RichTextView richTextView = bindReplyView(childFcReplyBean.get(i), txt_comment, true, position, i, null);
                    rlChildReply.addView(richTextView);
                }
                if (model.getSubComments() > 2) {
                    RichTextView txt_comment = new RichTextView(mContext);
                    txt_comment.setGravity(Gravity.CENTER_VERTICAL);
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    layoutParams.topMargin = AndroidUtilities.dp(4);
                    txt_comment.setLayoutParams(layoutParams);
                    txt_comment.setTextColor(mContext.getResources().getColor(R.color.color_FF7A8391));
                    txt_comment.setTextSize(14);
                    txt_comment.setText(String.format("查看%d条回复>", model.getSubComments()));
                    rlChildReply.addView(txt_comment);
                    rlChildReply.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            setAction(v, Index_click_more_reply, position, model);
                        }
                    });
                }
                rlChildReply.setVisibility(View.VISIBLE);
            } else if (rlChildReply.getChildCount() > 0 && rlChildReply.getVisibility() == View.VISIBLE) {
                rlChildReply.removeAllViews();
                rlChildReply.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 绑定用户基本信息
     *
     * @param fcUserInfoBean
     * @param createAt
     * @param ivUserAvatar
     * @param tvUserName
     * @param tvGender
     * @param tvPublishTime
     * @param position
     */
    private void bindUserInfo(FcUserInfoBean fcUserInfoBean, long createAt, BackupImageView ivUserAvatar, MryTextView tvUserName, MryTextView tvGender, MryTextView tvPublishTime, int position) {
        if (fcUserInfoBean != null) {
            if (tvGender != null) {
                if (fcUserInfoBean.getSex() != 0) {
                    tvGender.setSelected(fcUserInfoBean.getSex() == 1);//1男 2女
                    if (fcUserInfoBean.getBirthday() > 0) {
                        Date date = new Date(fcUserInfoBean.getBirthday() * 1000L);
                        int ageByBirthday = TimeUtils.getAgeByBirthday(date);
                        tvGender.setText(ageByBirthday > 0 ? String.valueOf(ageByBirthday) : "");
                        tvGender.setCompoundDrawablePadding(ageByBirthday > 0 ? AndroidUtilities.dp(2) : 0);
                    } else {
                        tvGender.setText("");
                        tvGender.setCompoundDrawablePadding(0);
                    }
                    tvGender.setVisibility(View.VISIBLE);
                } else {
                    tvGender.setVisibility(View.GONE);
                }
            }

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
                    ivUserAvatar.setImage(imageLocation, "40_40", drawable, inputPeer);
                }
            }
            tvUserName.setText(StringUtils.handleTextName(ContactsController.formatName(fcUserInfoBean.getFirstName(), fcUserInfoBean.getLastName()), 12));
            //发布时间
            tvPublishTime.setText(TimeUtils.fcFormat2Date(createAt));
            tvPublishTime.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
            ivUserAvatar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setAction(v, Index_click_avatar, position, fcUserInfoBean);
                }
            });
            tvUserName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setAction(v, Index_click_avatar, position, fcUserInfoBean);
                }
            });
        }
    }

    /**
     * 设置文本内容
     *
     * @param itemView
     * @param model
     */
    private void setTextView(View itemView, RespFcListBean model) {
        ExpandableTextView tvContent = itemView.findViewById(R.id.view_fc_text);
        tvContent.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        if (!TextUtils.isEmpty(model.getContent())) {
            tvContent.bind(model);
            tvContent.setEntitys(model.getEntitys());
            tvContent.setContent(model.getContent());
            tvContent.setLinkClickListener(new FcClickSpanListener(mContext, mGuid, listener));
            model.setStatusType(StatusType.STATUS_CONTRACT);
            tvContent.setVisibility(View.VISIBLE);
        } else {
            tvContent.setVisibility(View.GONE);
        }
    }

    /**
     * 设置图片
     *
     * @param medias
     */
    private void setPhotosView(RecyclerView rlFcDetailPhotos, ArrayList<FcMediaBean> medias) {
        if (rlFcDetailPhotos != null) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rlFcDetailPhotos.getLayoutParams();
            if (medias.size() == 1) {
                lp.width = (int) (screenWidth - Util.dp2px(mContext, 40)) / 3 * 2;
                rlFcDetailPhotos.setLayoutManager(new LinearLayoutManager(mContext));
            } else if (medias.size() == 2 || medias.size() == 4) {
                rlFcDetailPhotos.setLayoutManager(new GridLayoutManager(mContext, 2));
                lp.width = (int) (screenWidth - Util.dp2px(mContext, 40)) / 3 * 2;
                if (rlFcDetailPhotos.getItemDecorationCount() == 0) {
                    rlFcDetailPhotos.addItemDecoration(new GridSpaceItemDecoration(AndroidUtilities.dp(4), AndroidUtilities.dp(4), false));
                }
            } else {
                rlFcDetailPhotos.setLayoutManager(new GridLayoutManager(mContext, 3));
                lp.width = (int) (screenWidth - Util.dp2px(mContext, 40));
                if (rlFcDetailPhotos.getItemDecorationCount() == 0) {
                    rlFcDetailPhotos.addItemDecoration(new GridSpaceItemDecoration(AndroidUtilities.dp(4), AndroidUtilities.dp(4), false));
                }
            }
            lp.height = RelativeLayout.LayoutParams.WRAP_CONTENT;
            rlFcDetailPhotos.setLayoutParams(lp);
            rlFcDetailPhotos.setAdapter(new FcPhotosAdapter(medias, mContext, R.layout.item_friends_circle_img, screenWidth,
                    (view, dualist, position1) -> {
                        if (photoPreview != null) {
                            photoPreview.show(rlFcDetailPhotos, position1, dualist);
                        }
                    }, true));
        }
    }

    /**
     * 设置视频
     *
     * @param rlFcDetailVideo
     * @param fcMediaBean
     * @param position
     */
    private void setVideoView(FcVideoPlayerView rlFcDetailVideo, FcMediaBean fcMediaBean, int position) {
        if (rlFcDetailVideo != null) {
            String strThumb = HttpUtils.getInstance().getDownloadFileUrl() + fcMediaBean.getThum(); //目前缩略图是base64编码的需要先转成图片
            rlFcDetailVideo.bind(HttpUtils.getInstance().getDownloadVideoFileUrl() + fcMediaBean.getName(), "");
            rlFcDetailVideo.getThumbImageView().setScaleType(ImageView.ScaleType.CENTER_CROP);
            //需要根据后台传过来的视频的宽高比动态设置fl_video的宽高
            float Ratio = (float) (fcMediaBean.getWidth() / fcMediaBean.getHeight());
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) rlFcDetailVideo.getLayoutParams();
            if (Ratio > 1) {  //横屏视频
                params.width = AndroidUtilities.dp(240);
                params.height = AndroidUtilities.dp(140);
            } else {
                params.width = AndroidUtilities.dp(240);
                params.height = AndroidUtilities.dp(320);
            }
            rlFcDetailVideo.setLayoutParams(params);
            rlFcDetailVideo.setRatio(Ratio);
            GlideUtils.getInstance().load(strThumb, mContext, rlFcDetailVideo.getThumbImageView(), R.drawable.shape_fc_default_pic_bg);
            rlFcDetailVideo.setListener(new FcVideoPlayerView.OnClickVideoContainerListener() {
                @Override
                public void onLongClick() {
                    setAction(rlFcDetailVideo, Index_download_video, position, fcMediaBean.getName());
                }
            });
        }
    }

    /**
     * 设置话题
     *
     * @param viewTopics
     * @param topic
     */
    private void setTopicsInfo(TagFlowLayout viewTopics, ArrayList<TopicBean> topic) {
        viewTopics.removeAllViews();
        if (topic != null && topic.size() > 0) {
            viewTopics.setVisibility(View.VISIBLE);
            viewTopics.setAdapter(new TagAdapter<TopicBean>(topic) {
                @Override
                public View getView(FlowLayout parent, int position, TopicBean topicBean) {
                    MryTextView tv = (MryTextView) LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_child_view_topics, null);
                    if (!TextUtils.isEmpty(topicBean.getTopicName())) {
                        SpannableStringBuilder stringBuilder = new SpannableStringBuilder(topicBean.getTopicName());
                        stringBuilder.insert(0, "# ");
                        stringBuilder.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF2ECEFD)), 0, 1, Spanned.SPAN_INCLUSIVE_INCLUSIVE);
                        tv.setText(stringBuilder);
                    }
                    return tv;
                }
            });
        } else {
            viewTopics.setVisibility(View.GONE);
        }

    }

    private void setLikedUserView() {
        if (rvLikeUsers != null) {
            likeLayoutManager = new GridLayoutManager(mContext, 8);
            rvLikeUsers.setLayoutManager(likeLayoutManager);
            fcLikedUserAdapter = new FcDetailLikedUserAdapter(mContext, new ArrayList<>(), R.layout.item_fc_detail_liked_user, true, mFcContentBean.getThumbUp(), listener);
            rvLikeUsers.setAdapter(fcLikedUserAdapter);
        }
    }

    /**
     * 绑定回复
     *
     * @param model
     * @param txt_comment
     * @param isChild
     * @param parentPosition
     * @param childPosition
     * @return
     */
    private RichTextView bindReplyView(FcReplyBean model, RichTextView txt_comment, boolean isChild, int parentPosition, int childPosition, View itemView) {
        if (txt_comment == null) {
            txt_comment = new RichTextView(mContext);
            txt_comment.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        txt_comment.setClickable(false);
        txt_comment.setLongClickable(false);
        txt_comment.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        RichTextBuilder richTextBuilder = new RichTextBuilder(mContext);
        richTextBuilder.setContent(model.getContent() == null ? "" : model.getContent())
                .setLinkColor(ContextCompat.getColor(mContext, R.color.color_FF09A4C9))
                .setAtColor(ContextCompat.getColor(mContext, R.color.color_FF09A4C9))
                .setTextView(txt_comment)
                .setListUser(model.getEntitys())
                .setNeedUrl(true)
                //自定义span，如果不需要可不设置
                .setSpanCreateListener(spanCreateListener)
                .build();
        FcUserInfoBean creator = model.getCreator();
        String commentUserName = "";
        if (creator != null) {
            commentUserName = StringUtils.handleTextName(ContactsController.formatName(creator.getFirstName(), creator.getLastName()), 12);
            if (isChild) {
                SpannableStringBuilder headerStr = new SpannableStringBuilder();
                if (model.getReplayID() == mFcContentBean.getForumID()) {  // 没有评论接受者
                    headerStr.append(commentUserName);
                    headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF7A8391)), 0, commentUserName.length(), Spannable.SPAN_EXCLUSIVE_INCLUSIVE);
                    headerStr.append(": ");
                } else {
                    int StartIndex = 0;
                    headerStr.append(commentUserName);
                    headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF7A8391)), 0, commentUserName.length(), Spannable.SPAN_EXCLUSIVE_INCLUSIVE);
                    headerStr.append(" ");
                    String reply = LocaleController.getString("Reply", R.string.Reply);
                    headerStr.append(reply);
                    headerStr.append(" ");

                    headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF2ECEFD)), commentUserName.length(), headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    StartIndex = headerStr.length();
                    FcUserInfoBean replayUser = model.getReplayUser();
                    String replyUserName = StringUtils.handleTextName(ContactsController.formatName(replayUser.getFirstName(), replayUser.getLastName()), 12);
                    headerStr.append(replyUserName);
                    headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_999999)), StartIndex, headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    headerStr.append(" : ");
                }
                CharSequence content = txt_comment.getText();
                if (!TextUtils.isEmpty(headerStr) && !TextUtils.isEmpty(content)) {
                    SpannableStringBuilder stringBuilder = new SpannableStringBuilder(content);
                    stringBuilder.insert(0, headerStr, 0, headerStr.length());
                    txt_comment.setText(stringBuilder);
                }
            }
        }
        String finalCommentUserName = commentUserName;
        if (itemView != null) {
            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    listener.onReplyClick(v, TextUtils.equals(finalCommentUserName, "") ? "" : finalCommentUserName, mFcContentBean, parentPosition, childPosition, true);
                    return true;
                }
            });
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentUserId != 0 && currentUserId != model.getCreateBy()) {//屏蔽自己回复自己
                        if (listener != null) {
                            listener.onReplyClick(v, TextUtils.equals(finalCommentUserName, "") ? "" : finalCommentUserName, mFcContentBean, parentPosition, childPosition, false);
                        }
                    }
                }
            });
        }
        txt_comment.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                listener.onReplyClick(v, TextUtils.equals(finalCommentUserName, "") ? "" : finalCommentUserName, mFcContentBean, parentPosition, childPosition, true);
                return true;
            }
        });

        txt_comment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentUserId != 0 && currentUserId != model.getCreateBy()) {//屏蔽自己回复自己
                    if (listener != null) {
                        listener.onReplyClick(v, TextUtils.equals(finalCommentUserName, "") ? "" : finalCommentUserName, mFcContentBean, parentPosition, childPosition, false);
                    }
                }
            }
        });
//        txt_comment.setMovementMethod(LinkMovementClickMethod.getInstance());
        return txt_comment;
    }

    /**
     * 处理朋友圈@，url,电话的点击和显示
     */
    private SpanCreateListener spanCreateListener = new SpanCreateListener() {
        @Override
        public ClickAtUserSpan getCustomClickAtUserSpan(Context context, FCEntitysResponse FCEntitysResponse, int color, SpanAtUserCallBack spanClickCallBack) {
            return new FCClickAtUserSpan(mGuid, FCEntitysResponse, color, new SpanAtUserCallBack() {
                @Override
                public void onPresentFragment(BaseFragment baseFragment) {
                    if (listener != null && baseFragment != null) {
                        listener.onPresentFragment(baseFragment);
                    }
                }
            });
        }

        @Override
        public ClickTopicSpan getCustomClickTopicSpan(Context context, TopicBean topicBean, int color, SpanTopicCallBack spanTopicCallBack) {
            return new FCClickTopicSpan(topicBean, color, spanTopicCallBack);
        }

        @Override
        public LinkSpan getCustomLinkSpan(Context context, String url, int color, SpanUrlCallBack spanUrlCallBack) {
            return new FCLinkSpan(context, url, color, spanUrlCallBack);
        }
    };

    /**
     * 设置点击
     *
     * @param v
     * @param index
     * @param position
     * @param o
     */
    private void setAction(View v, int index, int position, Object o) {
        if (listener != null) {
            listener.onAction(v, index, position, o);
        }
    }

    public void setShowAtUser(boolean showAtUser) {
        isShowAtUser = showAtUser;
    }
}
