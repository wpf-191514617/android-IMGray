package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener;

import android.content.Context;
import android.text.method.MovementMethod;

import com.bjz.comm.net.bean.FCEntitysResponse;
import com.bjz.comm.net.bean.TopicBean;

import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.LinkSpan;


public interface ITextViewShow {

    void setText(CharSequence charSequence);

    CharSequence getText();

    void setMovementMethod(MovementMethod movementMethod);

    void setAutoLinkMask(int flag);

    ClickAtUserSpan getCustomClickAtUserSpan(Context context, FCEntitysResponse userBean, int color, SpanAtUserCallBack spanClickCallBack);

    ClickTopicSpan getCustomClickTopicSpan(Context context, TopicBean topicModel, int color, SpanTopicCallBack spanTopicCallBack);

    LinkSpan getCustomLinkSpan(Context context, String url, int color, SpanUrlCallBack spanUrlCallBack);

    int emojiSize();

    int verticalAlignment();
}
