package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener;

import android.content.Context;

import com.bjz.comm.net.bean.FCEntitysResponse;
import com.bjz.comm.net.bean.TopicBean;

import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickAtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickTopicSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.LinkSpan;


public interface SpanCreateListener {
    ClickAtUserSpan getCustomClickAtUserSpan(Context context, FCEntitysResponse userBean, int color, SpanAtUserCallBack spanClickCallBack);

    ClickTopicSpan getCustomClickTopicSpan(Context context, TopicBean topicModel, int color, SpanTopicCallBack spanTopicCallBack);

    LinkSpan getCustomLinkSpan(Context context, String url, int color, SpanUrlCallBack spanUrlCallBack);
}
