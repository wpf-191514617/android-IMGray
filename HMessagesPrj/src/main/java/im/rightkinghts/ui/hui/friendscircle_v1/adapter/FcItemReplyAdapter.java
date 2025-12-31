package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.content.Context;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.RespFcListBean;

import java.util.Collection;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.DataFormatUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.LinkMovementClickMethod;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanCreateListener;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextBuilder;
import im.rightkinghts.ui.hui.friendscircle_v1.view.richtext.RichTextView;

/**
 * 朋友圈主页的回复列表
 */
public class FcItemReplyAdapter extends BaseFcAdapter<FcReplyBean> {
    private Context mContext;
    //评论点击  返回至activity
    private final FcItemActionClickListener listener;
    private final SpanCreateListener spanCreateListener;
    private long currentForumID;
    private int itemPosition;
    private RespFcListBean model;
    private final int currentUserId;

    public FcItemReplyAdapter(Context context, Collection<FcReplyBean> collection, int layoutId, boolean flag, long currentForumID, int itemPosition, RespFcListBean model, FcItemActionClickListener listener, SpanCreateListener spanCreateListener) {
        super(collection, layoutId);
        this.mContext = context;
        this.flag = flag;
        this.currentForumID = currentForumID;
        this.itemPosition = itemPosition;
        this.model = model;
        this.listener = listener;
        this.spanCreateListener = spanCreateListener;
        currentUserId = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id;
    }

    @Override
    protected void onBindViewHolder(SmartViewHolder abrItem, FcReplyBean model, int position) {
        abrItem.itemView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        RichTextView txt_comment = abrItem.itemView.findViewById(R.id.txt_comment);
        Spanned userName;
        if (model != null) {
            String userNameByid = DataFormatUtils.getUserNameByid(model.getCreateBy());
            if (model.getReplayID() == currentForumID) {  // 没有评论接受者
                userName = Html.fromHtml(mContext.getResources().getString(R.string.fc_detail_child_comment2, userNameByid));
            } else {
                userName = Html.fromHtml(mContext.getResources().getString(R.string.fc_detail_child_comment3, userNameByid, DataFormatUtils.getUserNameByid(model.getReplayUID())));
            }

            RichTextBuilder richTextBuilder = new RichTextBuilder(mContext);
            richTextBuilder.setContent(model.getContent() == null ? "" : model.getContent())
                    .setLinkColor(ContextCompat.getColor(mContext, R.color.color_5080B5))
                    .setTextView(txt_comment)
                    .setListUser(model.getEntitys())
                    .setNeedUrl(true)
                    //自定义span，如果不需要可不设置
                    .setSpanCreateListener(spanCreateListener)
                    .build();

            CharSequence content = txt_comment.getText();
            if (!TextUtils.isEmpty(userName) && !TextUtils.isEmpty(content)) {
                SpannableStringBuilder stringBuilder = new SpannableStringBuilder(content);
                stringBuilder.insert(0, userName, 0, userName.length());
                txt_comment.setText(stringBuilder);
            }
            txt_comment.setMovementMethod(LinkMovementClickMethod.getInstance());

            txt_comment.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    listener.onReplyClick(v, TextUtils.equals(userNameByid, "") ? "" : userNameByid, FcItemReplyAdapter.this.model, itemPosition, position, true);
                    return true;
                }
            });

            if (currentUserId != 0 && currentUserId != model.getForumUser()) {//屏蔽自己回复自己
                txt_comment.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (listener != null) {
                            listener.onReplyClick(v, TextUtils.equals(userNameByid, "") ? "" : userNameByid, FcItemReplyAdapter.this.model, itemPosition, position, false);
                        }
                    }
                });
            }
        }

    }

}


