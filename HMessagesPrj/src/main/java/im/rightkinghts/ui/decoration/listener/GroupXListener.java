package im.rightkinghts.ui.decoration.listener;

import android.view.View;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/3 14:30
 * last-modify-date:  2019/12/3 14:30
 * description: 显示自定义View的Group监听
 */
public interface GroupXListener extends GroupListener {

    /**
     * 获取stickerView分组的View，可以返回null
     *
     * @param position 位置
     */
    View getGroupView(int position);
}
