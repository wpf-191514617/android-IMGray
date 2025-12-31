package im.rightkinghts.ui.decoration.listener;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/3 14:30
 * last-modify-date:  2019/12/3 14:30
 * description: stickerView的分组名称接口
 */
public interface GroupListener {

    /**
     * 获取stickerView的分组名称，依照这个来进行分组，不能返回null，不会崩溃，但达不到预期的效果
     *
     * @param position 位置
     * @return 分组名
     */
    String getGroupName(int position);
}
