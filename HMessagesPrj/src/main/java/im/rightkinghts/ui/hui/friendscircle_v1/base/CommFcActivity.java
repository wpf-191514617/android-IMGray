package im.rightkinghts.ui.hui.friendscircle_v1.base;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.ui.actionbar.ActionBar;


/**
 * 继承BaseFriendsCricleActivity的朋友圈列表基类
 */

public abstract class CommFcActivity extends BaseFcActivity {
    protected RecyclerView.LayoutManager layoutManager;

    @Override
    public View createView(Context context) {
        super.createView(context);
        return fragmentView;
    }

    /**
     * 搜索时候隐藏动画效果
     * @param rootView
     */
    public void hideTitle(View rootView) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(rootView, "translationY", 0, -ActionBar.getCurrentActionBarHeight());
        animator.setDuration(300);
        animator.start();
        actionBar.setVisibility(View.INVISIBLE);
    }

    /**
     * 搜索时候展开动画效果
     * @param rootView
     */
    public void showTitle(View rootView) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(rootView, "translationY", -ActionBar.getCurrentActionBarHeight(), 0);
        animator.start();
        actionBar.setVisibility(View.VISIBLE);
    }
}
