package im.rightkinghts.ui.decoration.listener;

import android.view.View;

import im.rightkinghts.ui.decoration.ClickInfo;

/**
 * description 头部点击事件
 */
public interface OnGroupClickListener {
    /**
     * stickerView的点击事件监听接口
     *
     * @param viewId viewId {@link ClickInfo } ，有可能为{@link View#NO_ID}
     */
    void onClick(int position, int viewId);
}
