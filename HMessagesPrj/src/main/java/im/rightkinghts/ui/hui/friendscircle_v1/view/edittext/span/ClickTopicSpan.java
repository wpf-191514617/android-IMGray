package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span;

import android.view.View;

import com.bjz.comm.net.bean.TopicBean;

import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.listener.SpanTopicCallBack;


/**
 * 话题#点击回调
 */
public class ClickTopicSpan extends ClickAtUserSpan {
    private TopicBean topicModel;
    private SpanTopicCallBack spanTopicCallBack;

    public ClickTopicSpan(TopicBean topicModel, int color, SpanTopicCallBack spanTopicCallBack) {
        super(null, color, null);
        this.topicModel = topicModel;
        this.spanTopicCallBack = spanTopicCallBack;
    }

    @Override
    public void onClick(View view) {
        super.onClick(view);
        if (spanTopicCallBack != null) {
            spanTopicCallBack.onClick(view, topicModel);
        }
    }
}

