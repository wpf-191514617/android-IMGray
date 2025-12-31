package im.rightkinghts.ui.hui.friendscircle_v1.listener;

import android.view.View;

import com.bjz.comm.net.bean.RespFcListBean;

import im.rightkinghts.ui.actionbar.BaseFragment;


public interface FcItemActionClickListener {
    void onAction(View view, int index, int position, Object object);

    //点击评论内容
    void onReplyClick(View v, String receiver, RespFcListBean model, int itemPosition, int replyPosition, boolean isLongClick);

    /**
     * 跳转页面
     * @param baseFragment
     */
    void onPresentFragment(BaseFragment baseFragment);
}
