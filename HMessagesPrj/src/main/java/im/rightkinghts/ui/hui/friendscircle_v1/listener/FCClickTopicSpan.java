package im.rightkinghts.ui.hui.friendscircle_v1.listener;

import android.text.TextPaint;

import com.bjz.comm.net.bean.TopicBean;

import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanTopicCallBack;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.ClickTopicSpan;


/**
 * 朋友圈话题点击
 */
public class FCClickTopicSpan extends ClickTopicSpan {

    public FCClickTopicSpan(TopicBean topicBean, int color, SpanTopicCallBack spanTopicCallBack) {
        super(topicBean, color, spanTopicCallBack);
    }

    @Override
    public void updateDrawState(TextPaint ds) {
        super.updateDrawState(ds);
    }
}