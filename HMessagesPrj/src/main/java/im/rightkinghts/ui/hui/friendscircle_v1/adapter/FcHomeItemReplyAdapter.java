package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.bjz.comm.net.bean.FCEntitysResponse;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.TopicBean;

import java.util.Collection;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FCLinkSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.StringUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanAtUserCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanCreateListener;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanTopicCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanUrlCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.LinkSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextBuilder;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextView;


/**
 * 朋友圈主页的回复列表
 */
public class FcHomeItemReplyAdapter extends BaseFcAdapter<FcReplyBean> {
    private Context mContext;
    //评论点击  返回至activity
    private final FcItemActionClickListener listener;
    private int itemPosition;
    private RespFcListBean model;
    private final int currentUserId;
    private int page = 0;
    private final int mGuid;
    private final boolean isThemeLight;

    public FcHomeItemReplyAdapter(Context context, Collection<FcReplyBean> collection, int layoutId, boolean flag, int itemPosition, RespFcListBean model, int page, int mGuid, FcItemActionClickListener listener) {
        super(collection, layoutId);
        this.mContext = context;
        this.flag = flag;
        this.itemPosition = itemPosition;
        this.model = model;
        this.page = page;
        this.listener = listener;
        this.mGuid = mGuid;
        currentUserId = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id;
        isThemeLight = Theme.getCurrentTheme().isLight();
    }

    @Override
    protected void onBindViewHolder(SmartViewHolder abrItem, FcReplyBean model, int position) {
        abrItem.itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        RichTextView txt_comment = abrItem.itemView.findViewById(R.id.txt_comment);
        if (isThemeLight) {
            txt_comment.setTextColor(mContext.getResources().getColor(R.color.color_FF838383));
        } else {
            txt_comment.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        }

        int commenterColor = isThemeLight ? mContext.getResources().getColor(R.color.color_FF313131) : Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        int replyUserColor = isThemeLight ? mContext.getResources().getColor(R.color.color_FF838383) : Theme.getColor(Theme.key_windowBackgroundWhiteGrayText);

        RichTextBuilder richTextBuilder = new RichTextBuilder(mContext);
        richTextBuilder.setContent(model.getContent() == null ? "" : model.getContent())
                .setLinkColor(ContextCompat.getColor(mContext, R.color.color_FF09A4C9))
                .setAtColor(ContextCompat.getColor(mContext, R.color.color_FF09A4C9))
                .setTextView(txt_comment)
                .setListUser(page == 3 ? model.getEntitys() : null)//只有关注页可以显示@好友并且可以点击
                .setNeedUrl(true)
                //自定义span，如果不需要可不设置
                .setSpanCreateListener(spanCreateListener)
                .build();

        FcUserInfoBean creator = model.getCreator();
        if (creator != null) {
            String commentUserName = StringUtils.handleTextName(ContactsController.formatName(creator.getFirstName(), creator.getLastName()), 12);
            SpannableStringBuilder headerStr = new SpannableStringBuilder();
            if (model.getReplayID() == model.getForumID()) {  // 没有评论接受者
                headerStr.append(commentUserName);
                headerStr.append(" : ");
                headerStr.setSpan(new ForegroundColorSpan(commenterColor), 0, headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

            } else {
                int StartIndex = 0;
                headerStr.append(commentUserName);
                headerStr.setSpan(new ForegroundColorSpan(commenterColor), 0, commentUserName.length(), Spannable.SPAN_EXCLUSIVE_INCLUSIVE);

                headerStr.append(" ");
                String reply = LocaleController.getString("Reply", R.string.Reply);
                headerStr.append(reply);
                headerStr.append(" ");
                headerStr.setSpan(new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_FF2ECEFD)), commentUserName.length(), headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                StartIndex = headerStr.length();
                FcUserInfoBean replayUser = model.getReplayUser();
                String replyUserName = StringUtils.handleTextName(ContactsController.formatName(replayUser.getFirstName(), replayUser.getLastName()), 12);
                headerStr.append(replyUserName);
                headerStr.setSpan(new ForegroundColorSpan(replyUserColor), StartIndex, headerStr.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                headerStr.append(" : ");
            }
            CharSequence content = txt_comment.getText();
            if (!TextUtils.isEmpty(headerStr) && !TextUtils.isEmpty(content)) {
                SpannableStringBuilder stringBuilder = new SpannableStringBuilder(content);
                stringBuilder.insert(0, headerStr, 0, headerStr.length());
                txt_comment.setText(stringBuilder);
            }
//            txt_comment.setMovementMethod(LinkMovementClickMethod.getInstance());

            txt_comment.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    listener.onReplyClick(v, commentUserName, FcHomeItemReplyAdapter.this.model, itemPosition, position, true);
                    return true;
                }
            });

            if (currentUserId != 0 && currentUserId != model.getCreateBy()) {//屏蔽自己回复自己
                txt_comment.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (listener != null) {
                            listener.onReplyClick(v, commentUserName, FcHomeItemReplyAdapter.this.model, itemPosition, position, false);
                        }
                    }
                });
            }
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


