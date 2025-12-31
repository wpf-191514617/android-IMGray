package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.core.content.ContextCompat;

import com.bjz.comm.net.bean.AvatarPhotoBean;
import com.bjz.comm.net.bean.FCEntitysResponse;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.TopicBean;

import java.util.Collection;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCLinkSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.StringUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcChildReplyListDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanAtUserCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanCreateListener;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanTopicCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanUrlCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.LinkSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextBuilder;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextView;
import im.rightkinghts.ui.hviews.MryTextView;


/**
 * 朋友圈详情页面子评论的adapter
 */
public class FcDialogChildReplyAdapter extends BaseFcAdapter<FcReplyBean> {
    private final int currentUserId;
    private final int mGuid;
    private Context mContext;
    private FcChildReplyListDialog.ChildReplyListListener listener;
    //详情的内容
    private FcReplyBean mParentFcReplyBean;
    private int mParentFcReplyPosition;


    public FcDialogChildReplyAdapter(Collection<FcReplyBean> collection, Context mContext, int guid, FcChildReplyListDialog.ChildReplyListListener listener) {
        super(collection, R.layout.item_fc_detail_child_reply);
        this.mContext = mContext;
        this.mGuid = guid;
        this.listener = listener;
        currentUserId = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id;
    }

    public void setListener(FcChildReplyListDialog.ChildReplyListListener listener) {
        this.listener = listener;
    }

    public void setFcReplyBean(FcReplyBean ParentFcReplyBean, int ParentFcReplyPosition) {
        this.mParentFcReplyBean = ParentFcReplyBean;
        this.mParentFcReplyPosition = ParentFcReplyPosition;
    }

    public void setParentFcReplyBean(FcReplyBean mParentFcReplyBean) {
        this.mParentFcReplyBean = mParentFcReplyBean;
    }

    public void setParentFcReplyPosition(int mParentFcReplyPosition) {
        this.mParentFcReplyPosition = mParentFcReplyPosition;
    }

    public FcReplyBean getParentFcReplyBean() {
        return mParentFcReplyBean;
    }

    public int getParentFcReplyPosition() {
        return mParentFcReplyPosition;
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
            return mList.get(mList.size() - 1 - getFooterSize()).getCommentID();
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
        if (position == 0 && mParentFcReplyBean != null) {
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
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_reply_list_header, parent, false), mListener);
        } else if (viewType == ITEM_TYPE_BOTTOM) {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.view_fc_footer, parent, false), mListener);
        } else {
            return new SmartViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fc_detail_child_reply, parent, false), mListener);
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
            MryTextView btnLike = itemView.findViewById(R.id.btn_like);
            RichTextView txt_parent_comment = itemView.findViewById(R.id.txt_parent_comment);
            itemView.findViewById(R.id.view_divider).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            //头像 名字
            bindUserInfo(mParentFcReplyBean.getCreator(), mParentFcReplyBean.getCreateAt(), ivUserAvatar, tvUserName, tvPublishTime, position);
            //点赞
            btnLike.setSelected(mParentFcReplyBean.isHasThumb());
            btnLike.setText(mParentFcReplyBean.getThumbUp() > 0 ? String.valueOf(mParentFcReplyBean.getThumbUp()) : "0");
            btnLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    btnLike.setClickable(false);
                    setAction(v, FcDetailAdapter.Index_child_reply_click_like, position, mParentFcReplyBean);
                }
            });
            //文字
            bindReplyView(mParentFcReplyBean, txt_parent_comment, false, position, itemView);
        } else if (getItemViewType(position) == ITEM_TYPE_BOTTOM) {

        } else {
            View itemView = viewHolder.itemView;
            RichTextView txt_parent_comment = itemView.findViewById(R.id.txt_parent_comment);
            BackupImageView ivUserAvatar = itemView.findViewById(R.id.iv_user_avatar);
            ivUserAvatar.setRoundRadius(AndroidUtilities.dp(5));
            MryTextView tvUserName = itemView.findViewById(R.id.tv_user_name);
            MryTextView tvPublishTime = itemView.findViewById(R.id.tv_publish_time);
            MryTextView btnLike = itemView.findViewById(R.id.btn_like);
            itemView.findViewById(R.id.view_divider).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            //头像 名字
            bindUserInfo(model.getCreator(), model.getCreateAt(), ivUserAvatar, tvUserName, tvPublishTime, position);
            //点赞
            btnLike.setSelected(model.isHasThumb());
            btnLike.setText(model.getThumbUp() > 0 ? String.valueOf(model.getThumbUp()) : "0");
            btnLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    btnLike.setClickable(false);
                    setAction(v, FcDetailAdapter.Index_child_reply_click_like, position, model);
                }
            });
            //设置评论回复
            bindReplyView(model, txt_parent_comment, true, position, itemView);
        }
    }

    private RichTextView bindReplyView(FcReplyBean model, RichTextView txt_comment, boolean isReply, int position, View itemView) {
        if (txt_comment == null) {
            txt_comment = new RichTextView(mContext);
            txt_comment.setLayoutParams(new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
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
        FcUserInfoBean replayUserInfo = model.getReplayUser();
        if (isReply && replayUserInfo != null) {
            SpannableStringBuilder headerStr = new SpannableStringBuilder();
            if (model.getReplayID() != mParentFcReplyBean.getForumID()) {  // 没有评论接受者
                int StartIndex = 0;
                String reply = LocaleController.getString("Reply", R.string.Reply);
                headerStr.append(reply);
//                headerStr.append(" ");
                headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF2ECEFD)), StartIndex, headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                StartIndex = headerStr.length();
                String replyUserName = StringUtils.handleTextName(ContactsController.formatName(replayUserInfo.getFirstName(), replayUserInfo.getLastName()), 12);
                headerStr.append(replyUserName);
                headerStr.append(" : ");
//                headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_999999)), StartIndex, headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF2ECEFD)), StartIndex, headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

            }
            CharSequence content = txt_comment.getText();
            if (!TextUtils.isEmpty(headerStr) && !TextUtils.isEmpty(content)) {
                SpannableStringBuilder stringBuilder = new SpannableStringBuilder(content);
                stringBuilder.insert(0, headerStr, 0, headerStr.length());
                txt_comment.setText(stringBuilder);
            }
            FcUserInfoBean creatorUserInfo = model.getCreator();
            String receiver = "";
            if (creatorUserInfo != null) {
                receiver = StringUtils.handleTextName(ContactsController.formatName(creatorUserInfo.getFirstName(), creatorUserInfo.getLastName()), 12);
            }
            String finalCommentUserName = receiver;
            if (itemView != null) {
                itemView.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        if (listener != null) {
                            listener.onChildReplyClick(v, finalCommentUserName, model, mParentFcReplyPosition, position, true);
                        }
                        return true;
                    }
                });
                if (currentUserId != 0 && currentUserId != model.getCreateBy()) {//屏蔽自己回复自己
                    itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (listener != null) {
                                listener.onChildReplyClick(v, finalCommentUserName, model, mParentFcReplyPosition, position, false);
                            }
                        }
                    });
                }
            }
            txt_comment.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (listener != null) {
                        listener.onChildReplyClick(v, finalCommentUserName, model, mParentFcReplyPosition, position, true);
                    }
                    return true;
                }
            });
            if (currentUserId != 0 && currentUserId != model.getCreateBy()) {//屏蔽自己回复自己
                txt_comment.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (listener != null) {
                            listener.onChildReplyClick(v, finalCommentUserName, model, mParentFcReplyPosition, position, false);
                        }
                    }
                });
            }
        }
//        txt_comment.setMovementMethod(LinkMovementClickMethod.getInstance());
        return txt_comment;
    }

    private void bindUserInfo(FcUserInfoBean fcUserInfoBean, long createAt, BackupImageView ivUserAvatar, MryTextView tvUserName, MryTextView tvPublishTime, int position) {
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
                    ivUserAvatar.setImage(imageLocation, "40_40", drawable, inputPeer);
                }
            }
            tvUserName.setText(StringUtils.handleTextName(ContactsController.formatName(fcUserInfoBean.getFirstName(), fcUserInfoBean.getLastName()), 12));
            //发布时间
            tvPublishTime.setText(TimeUtils.fcFormat2Date(createAt));
            ivUserAvatar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setAction(v, FcDetailAdapter.Index_child_reply_click_avatar, position, mParentFcReplyBean);
                }
            });
            tvUserName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setAction(v, FcDetailAdapter.Index_child_reply_click_avatar, position, mParentFcReplyBean);
                }
            });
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
            listener.onChildReplyListAction(v, index, position, o);
        }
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

}
