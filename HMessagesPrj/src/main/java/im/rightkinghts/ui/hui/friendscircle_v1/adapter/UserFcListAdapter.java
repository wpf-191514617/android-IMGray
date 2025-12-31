package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.app.Activity;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.FcMediaBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.TopicBean;
import com.bjz.comm.net.utils.HttpUtils;
import com.preview.IndicatorType;
import com.preview.PhotoPreview;
import com.preview.interfaces.ImageLoader;
import com.preview.interfaces.OnLongClickListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.decoration.GridSpaceItemDecoration;
import im.rightkinghts.ui.hui.friendscircle_v1.glide.GlideUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcClickSpanListener;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.view.FcVideoPlayerView;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPageDetailActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcCommMenuDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.expandTextView.ExpandableTextView;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.FlowLayout;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.TagAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.view.flowLayout.TagFlowLayout;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextView;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.Util;


/**
 * 朋友圈首页----朋友页面的adapter
 */
public class UserFcListAdapter extends BaseFcAdapter<RespFcListBean> {
    private String TAG = UserFcListAdapter.class.getSimpleName();
    private final int mGuid;
    private Activity mContext;
    private int currentUserId;
    private final TLRPC.User currentUser;
    private FcItemActionClickListener listener;
    //header与footer的个数
    private int mHeaderCount = 0;
    private int mFooterCount = 0;
    private PhotoPreview photoPreview;//查看大图
    //更多操作的数据和item位置
    private RespFcListBean operateModel;
    private int operatePosition;

    private static int index = 0;
    public static final int Index_click_avatar = index++;
    public static final int Index_click_follow = index++;
    private static final int Index_click_more_operate = index++;
    public static final int Index_download_photo = index++;
    public static final int Index_download_video = index++;
    //    public static final int Index_open_video = index++;
    public static final int Index_click_like = index++;
    public static final int Index_click_reply = index++;
    public static final int Index_click_location = index++;

    //我的动态(公开,私密,删除)
    public static final int Index_click_pop_public = index++;
    public static final int Index_click_pop_private = index++;
    public static final int Index_click_pop_delete = index++;

    //其他人的动态(取消关注,隐藏动态,不看用户所有动态,举报)
    public static final int Index_click_pop_cancel_follow = index++;
    public static final int Index_click_pop_shield_item = index++;
    public static final int Index_click_pop_shield_user = index++;
    public static final int Index_click_pop_report = index++;

    private FcCommMenuDialog ownFcOperateDialog;
    private final int screenWidth;
    private boolean isShowReply = true;//是否显示回复

    public UserFcListAdapter(Collection<RespFcListBean> collection, Activity mContext, int guid, FcItemActionClickListener listener) {
        super(collection, R.layout.item_fc_text);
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

        currentUser = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.id;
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

    public long getEndListId() {
        if (mList.size() == 0) {
            return 0;
        } else {
            return mList.get(mList.size() - 1 - getFooterSize()).getForumID();
        }
    }

    public int getFooterSize() {
        int size = 0;
        if (mFooterCount > 0 && getDataList().size() > 1) {
            RespFcListBean respFcListBean = getDataList().get(getItemCount() - 1);
            if (respFcListBean != null && respFcListBean.getForumID() == 0) {
                return 1;
            }
        }
        return size;
    }

    //item类型
    private static int itemType = 0;
    private static final int ITEM_TYPE_HEADER = itemType++;
    private static final int ITEM_TYPE_BOTTOM = itemType++;
    private static final int ITEM_TYPE_TEXT = itemType++;
    private static final int ITEM_TYPE_TEXT_PHOTOS = itemType++;
    private static final int ITEM_TYPE_TEXT_VIDEO = itemType++;

    @Override
    public int getItemViewType(int position) {
        //头部view
        if (mHeaderCount != 0 && position < mHeaderCount) {
            return ITEM_TYPE_HEADER;
        } else if (mFooterCount != 0 && position == getItemCount() - 1 && mList.get(position).getForumID() == 0) {
            return ITEM_TYPE_BOTTOM;
        } else {
            if (getDataList() != null && position < getDataList().size()) {
                RespFcListBean respFcListBean = getDataList().get(position);
                if (respFcListBean != null) {
                    ArrayList<FcMediaBean> medias = respFcListBean.getMedias();
                    if (medias != null && medias.size() > 0) {
                        FcMediaBean media = medias.get(0);
                        if (media.getExt() == 1 || media.getExt() == 3) {
                            return ITEM_TYPE_TEXT_PHOTOS;
                        } else if (media.getExt() == 2) {
                            return ITEM_TYPE_TEXT_VIDEO;
                        } else {
                            return ITEM_TYPE_TEXT;
                        }
                    } else {
                        return ITEM_TYPE_TEXT;
                    }
                } else {
                    return ITEM_TYPE_TEXT;
                }

            } else {
                return ITEM_TYPE_TEXT;
            }
        }
    }

    @Override
    public SmartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == ITEM_TYPE_HEADER) {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_fc_home_header, null), mListener);
        } else if (viewType == ITEM_TYPE_BOTTOM) {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_fc_footer, parent, false), mListener);
        } else if (viewType == ITEM_TYPE_TEXT_PHOTOS) {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_text_photos, parent, false), mListener);
        } else if (viewType == ITEM_TYPE_TEXT_VIDEO) {
            return new FcVideoViewHold(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_text_video, parent, false), mListener);
        } else {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_text, parent, false), mListener);
        }
    }

    @Override
    protected void onBindViewHolder(SmartViewHolder viewHolder, RespFcListBean model, int position) {
        if (getItemViewType(position) == ITEM_TYPE_HEADER) {
            viewHolder.itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        } else if (getItemViewType(position) == ITEM_TYPE_BOTTOM) {
            viewHolder.itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        } else {
            viewHolder.itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            View itemView = viewHolder.itemView;
            BackupImageView ivUserAvatar = itemView.findViewById(R.id.iv_user_avatar);
            MryTextView tvUserName = itemView.findViewById(R.id.tv_user_name);
            MryTextView tvPublishTime = itemView.findViewById(R.id.tv_publish_time);
            MryTextView btnFollow = itemView.findViewById(R.id.btn_follow);
            ImageView ivMoreOperate = itemView.findViewById(R.id.iv_more_operate);
            MryTextView tvGender = itemView.findViewById(R.id.tv_gender);
            TagFlowLayout viewTopics = itemView.findViewById(R.id.view_topics);
            MryTextView btnReply = itemView.findViewById(R.id.btn_reply);
            MryTextView btnLike = itemView.findViewById(R.id.btn_like);
            ViewStub viewStubLocation = itemView.findViewById(R.id.viewStub_location);
            ViewStub viewStubReply = itemView.findViewById(R.id.viewStub_reply);

            //头像 名字
            ivUserAvatar.setVisibility(View.GONE);
            tvUserName.setVisibility(View.GONE);

            //发布时间
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) tvPublishTime.getLayoutParams();
            layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
            tvPublishTime.setLayoutParams(layoutParams);
            tvPublishTime.setText(TimeUtils.fcFormat2Date(model.getCreateAt()));
            tvPublishTime.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText7));
            //更多操作
            if (model.getCreateBy() == UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId()) {
                ivMoreOperate.setVisibility(View.VISIBLE);
                ivMoreOperate.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        setAction(v, Index_click_more_operate, position, null);
                        if (model.getCreateBy() == UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId()) {
                            //我的发布时候的弹窗
                            popForOwnFc(model, position);
                        }
                    }
                });
            } else {
                ivMoreOperate.setVisibility(View.GONE);
            }
            //关注
            btnFollow.setVisibility(View.GONE);
            //文字
            setTextView(itemView, model);
            //图片，视频
            if (model.getMedias() != null && model.getMedias().size() > 0) {
                FcMediaBean fcMediaBean = model.getMedias().get(0);
                if (getItemViewType(position) == ITEM_TYPE_TEXT_PHOTOS) {//图片
                    setPhotosView(itemView, model.getMedias());
                } else if (getItemViewType(position) == ITEM_TYPE_TEXT_VIDEO) {//视频
                    setVideoView(itemView, fcMediaBean, position);
                }
            }
            //话题
            setTopicsInfo(viewTopics, model.getTopic());
            //点赞
            btnLike.setSelected(model.isHasThumb());
            btnLike.setText(model.getThumbUp() > 0 ? String.valueOf(model.getThumbUp()) : "0");
            btnLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    btnLike.setClickable(false);
                    setAction(v, Index_click_like, position, model);
                }
            });
            //评论
            btnReply.setText(model.getCommentCount() > 0 ? String.valueOf(model.getCommentCount()) : "0");
            btnReply.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    setAction(v, Index_click_reply, position, model);
                    onPresentDetailPage(model);
                }
            });
            //设置定位信息
            String name = model.getLocationName();
            String city = model.getLocationCity();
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
                        setAction(v, Index_click_location, position, model);
                    }
                });
            }
            //评论,回复
            if (isShowReply) {
                setReplyView(itemView, viewStubReply, model, position);
            }

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onPresentFragment(new FcPageDetailActivity(model, false));
                    }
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

            tvContent.setVisibility(View.VISIBLE);
        } else {
            tvContent.setVisibility(View.GONE);
        }
    }

    /**
     * 设置图片
     *
     * @param itemView
     * @param medias
     */
    private void setPhotosView(View itemView, ArrayList<FcMediaBean> medias) {
        RecyclerView rlFcDetailPhotos = itemView.findViewById(R.id.rv_photos);
        RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) rlFcDetailPhotos.getLayoutParams();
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
        rlFcDetailPhotos.setNestedScrollingEnabled(false);
        rlFcDetailPhotos.setAdapter(new FcPhotosAdapter(medias, mContext, R.layout.item_friends_circle_img, screenWidth,
                (view, dualist, position1) -> {
                    if (photoPreview != null) {
                        photoPreview.show(rlFcDetailPhotos, position1, dualist);
                    }
                }, true));
    }

    /**
     * 设置视频
     *
     * @param itemView
     * @param fcMediaBean
     * @param position
     */
    private void setVideoView(View itemView, FcMediaBean fcMediaBean, int position) {
        FcVideoPlayerView rlFcDetailVideo = itemView.findViewById(R.id.view_video);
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
        itemView.setTag(HttpUtils.getInstance().getDownloadFileUrl() + fcMediaBean.getName());
        rlFcDetailVideo.setListener(new FcVideoPlayerView.OnClickVideoContainerListener() {
            @Override
            public void onLongClick() {
                setAction(rlFcDetailVideo, Index_download_video, position, fcMediaBean.getName());
            }
        });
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

    /**
     * 设置回复
     *
     * @param itemView
     * @param viewStubReply
     * @param model
     * @param position
     */
    private void setReplyView(View itemView, ViewStub viewStubReply, RespFcListBean model, int position) {
        if (model.getComments() != null) {
            RecyclerView rvFcCommReply = null;
            RichTextView tvDoReply = null;
            if (viewStubReply != null && viewStubReply.getParent() != null) {
                viewStubReply.setLayoutResource(R.layout.layout_item_fc_detail_reply);
                View inflate = viewStubReply.inflate();
                rvFcCommReply = inflate.findViewById(R.id.rv_fc_comm_reply);
                tvDoReply = inflate.findViewById(R.id.txt_comment);
            } else {
                rvFcCommReply = itemView.findViewById(R.id.rv_fc_comm_reply);
                tvDoReply = itemView.findViewById(R.id.txt_comment);
            }
            if (rvFcCommReply != null && tvDoReply != null) {
                rvFcCommReply.setNestedScrollingEnabled(false);
                LinearLayoutManager layoutManager = new LinearLayoutManager(mContext) {//设置评论布局宽度填满
                    @Override
                    public RecyclerView.LayoutParams generateDefaultLayoutParams() {
                        return new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                    }
                };
                layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                rvFcCommReply.setLayoutManager(layoutManager);
                FcHomeItemReplyAdapter fcHomeItemReplyAdapter = new FcHomeItemReplyAdapter(mContext, model.getComments(), R.layout.item_fc_home_reply, true, position, model, 0, mGuid, listener);
                rvFcCommReply.setAdapter(fcHomeItemReplyAdapter);
                rvFcCommReply.setVisibility(model.getComments().size() == 0 ? View.GONE : View.VISIBLE);

                tvDoReply.setText("评论一下…");
                tvDoReply.setTextColor(mContext.getResources().getColor(R.color.color_FFADADAD));
                tvDoReply.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onPresentDetailPage(model);
                    }
                });
            }
        }
    }

    /**
     * 处理我的朋友圈
     *
     * @param model
     * @param position
     */
    protected void popForOwnFc(RespFcListBean model, int position) {
        operateModel = model;
        operatePosition = position;
        if (ownFcOperateDialog == null) {
            List<String> titles = new ArrayList<>();
            titles.add(LocaleController.getString(R.string.firendscircle_delete_dynamic));

            List<Integer> icons = new ArrayList<>();
            icons.add(R.drawable.my_fc_pop_delete);
            ownFcOperateDialog = new FcCommMenuDialog(mContext, titles, icons, Theme.getColor(Theme.key_windowBackgroundWhiteBlackText), new FcCommMenuDialog.RecyclerviewItemClickCallBack() {
                @Override
                public void onRecyclerviewItemClick(int index) {
                    if (0 == index) {
                        //删除
                        setAction(null, Index_click_pop_delete, operatePosition, operateModel);
                    }
                }
            }, FcCommMenuDialog.STYLE_TRANS);
        }

        if (ownFcOperateDialog.isShowing()) {
            ownFcOperateDialog.dismiss();
        } else {
            ownFcOperateDialog.show();
        }
    }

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

    /**
     * 点击评论按钮进入详情页评论
     *
     * @param model
     */
    private void onPresentDetailPage(RespFcListBean model) {
        if (model != null && listener != null) {
            listener.onPresentFragment(new FcPageDetailActivity(model, true));
        }
    }

    public void setHeaderCount(int mHeaderCount) {
        this.mHeaderCount = mHeaderCount;
    }

    public int getHeaderCount() {
        return mHeaderCount;
    }

    public int getHeaderFooterCount() {
        return mHeaderCount + mFooterCount;
    }

    public void setFooterCount(int mFooterCount) {
        this.mFooterCount = mFooterCount;
    }

    /**
     * 根据用户id遍历移除
     *
     * @param userId
     */
    public void removeItemByUserID(long userId) {
        if (mList != null && mList.size() > 0) {
            Iterator<RespFcListBean> iterator = mList.iterator();
            int i = 0;
            int startIndex = -1;
            int count = 0;
            while (iterator.hasNext()) {
                if (iterator.next().getCreateBy() == userId) {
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
