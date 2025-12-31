package im.rightkinghts.ui.hui.friendscircle_v1.utils;

import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.RespFcListBean;

import java.util.ArrayList;

import im.rightkinghts.javaBean.fc.AllMsgBean;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.fragments.BaseFmts;


/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-10 14:20
 * @description: 返回的数据进行再次处理，
 */
public class DataFormatUtils {
    /**
     * 评论格式化
     *
     * @param commentList
     */
    public static ArrayList<FcReplyBean> formatFcReplylListBean(ArrayList<FcReplyBean> commentList) {

        ArrayList<FcReplyBean> parentListTemp = new ArrayList<>();
        ArrayList<FcReplyBean> childListTemp = new ArrayList<>();

        for (int i = 0; i < commentList.size(); i++) {
            if (commentList.get(i).getSupID() == 0) {
                parentListTemp.add(commentList.get(i));
            } else {
                childListTemp.add(commentList.get(i));
            }
        }

        for (int i = 0; i < parentListTemp.size(); i++) {
            long parentReplyId = parentListTemp.get(i).getCommentID();
            ArrayList<FcReplyBean> Temp = new ArrayList<>();
            for (int j = 0; j < childListTemp.size(); j++) {
                if (parentReplyId == childListTemp.get(j).getSupID()) {
                    Temp.add(childListTemp.get(j));
                }
            }
            parentListTemp.get(i).setSubComment(Temp);
        }
        commentList.clear();
        commentList.addAll(parentListTemp);
        return parentListTemp;
    }


    /**
     * 把朋友圈跟点赞组合
     *
     * @param replyList
     */
    public static ArrayList<AllMsgBean> formatFcUnredReplyLike(ArrayList<FcReplyBean> replyList) {
        ArrayList<AllMsgBean> alllist = new ArrayList<>();
        for (FcReplyBean replyTemp : replyList) {
//            alllist.add(new AllMsgBean(replyTemp.getSourceForumID(), replyTemp.getForumID(), replyTemp.getContent(), replyTemp.getPostTime(), replyTemp.getContentType(),
//                    replyTemp.getSourceForumID(), replyTemp.getReplyToForumID(), replyTemp.getForumUser(), replyTemp.getForumUser(), replyTemp.getReplayID(),
//                    0));
        }


        return alllist;
    }


    /**
     * RespFcListBean 构造成数据库可用的，含有ForumID主键
     */
    public static void formatResponseFclistBean4DB(ArrayList<RespFcListBean> mRespFcListBeanList) {
        for (RespFcListBean temp : mRespFcListBeanList) {
            temp.setForumID(temp.getForumID());
        }
    }

    /**
     * 根据id查找用户的名字
     *
     * @param mBaseFragment
     * @param userId
     */
    public static String getUserNameByid(BaseFragment mBaseFragment, long userId) {
        TLRPC.User itemUser = mBaseFragment.getAccountInstance().getMessagesController().getUser((int) userId);
        if (itemUser != null) {
            return StringUtils.handleTextName(ContactsController.formatName(itemUser.first_name, itemUser.last_name), 12);
        } else {
            return userId + "";
        }
    }

    /**
     * 根据id查找用户的名字
     *
     * @param mBaseFragment
     * @param userId
     */
    public static String getUserNameByid(BaseFmts mBaseFragment, long userId) {
        TLRPC.User itemUser = mBaseFragment.getAccountInstance().getMessagesController().getUser((int) userId);
        if (itemUser != null) {
            return StringUtils.handleTextName(ContactsController.formatName(itemUser.first_name, itemUser.last_name), 12);
        } else {
            return userId + "";
        }
    }

    /**
     * 根据id查找用户的名字
     *
     * @param userId
     */
    public static String getUserNameByid(long userId) {
        TLRPC.User itemUser = MessagesController.getInstance(UserConfig.selectedAccount).getUser((int) userId);
        if (itemUser != null) {
            return StringUtils.handleTextName(ContactsController.formatName(itemUser.first_name, itemUser.last_name), 12);
        } else {
            return userId + "";
        }
    }

}
