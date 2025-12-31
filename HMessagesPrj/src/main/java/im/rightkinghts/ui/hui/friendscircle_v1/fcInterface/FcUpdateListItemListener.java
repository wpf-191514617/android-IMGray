package im.rightkinghts.ui.hui.friendscircle_v1.fcInterface;


import im.rightkinghts.javaBean.fc.FcContentBean;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-23 17:31
 * @description: 列表进入详情等，操作点赞回复后，更新的接口
 */
public interface FcUpdateListItemListener {

      void updateItemListener(FcContentBean mFcContentBean, boolean isChangeFocus, boolean isfocus) ;
}
