package com.bjz.comm.net.mvp.contract;

import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.base.IBModel;
import com.bjz.comm.net.base.IBPresenter;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.FcBgBean;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.IPResponse;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.bean.RespFcAlbumListBean;
import com.bjz.comm.net.bean.RespFcLikesBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.RespFcReplyBean;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespOthersFcListBean;

import java.io.File;
import java.util.ArrayList;

import okhttp3.ResponseBody;

/**
 * 朋友圈协议
 */
public class BaseFcContract {

    //<-------------------------朋友圈公共--------------------------->
    //数据请求
    public interface IFcCommModel extends IBModel {
        @Deprecated
        void getIpLocation(DataListener<IPResponse> listener);

        void getUploadAddr(int location, DataListener<BResponse<ArrayList<String>>> listener);

        void uploadFile(String url, String formKey, String name, File file, DataListener<BResponse<FcMediaResponseBean>> listener);

        void downloadFile(String url, DataListener<ResponseBody> listener);
    }

    //数据逻辑处理
    public interface IFcCommPresenter extends IBPresenter {
        void getUploadAddr(int location, File file, DataListener<BResponse<FcMediaResponseBean>> listener);

        void uploadFile(File file, DataListener<BResponse<FcMediaResponseBean>> listener);

        void downloadFile(String url, String dirPath, String fileName);
    }

    //页面处理
    public interface IFcCommView {
        void getUploadUrlFailed(String msg);

        void onUploadFileSucc(FcMediaResponseBean data, String msg);

        void onUploadFileError(String msg);

        void onDownloadFileSucc(File file);

        void onDownloadFileError(String msg);

        void onError(String msg);
    }

    //<-------------------------朋友圈Item--------------------------->
    public interface IFcCommItemModel extends IBModel {
        void getFcBackgroundUrl(long userId, DataListener<BResponse<FcBgBean>> listener);

        void doFollow(long followUID, DataListener<BResponseNoData> listener);

        void doCancelFollowed(long followUID, DataListener<BResponseNoData> listener);

        void doLike(long forumID, long forumUID, long commentID, long commentUID, DataListener<BResponse<FcLikeBean>> listener);

        void doCancelLike(long forumID, long forumUID, long commentID, long commentUID, DataListener<BResponse<FcLikeBean>> listener);

        void doDeleteItem(long forumID, DataListener<BResponseNoData> listener);

        void doIgnoreItem(long forumID, DataListener<BResponseNoData> listener);

        void doSetItemPermission(long forumID, int permission, DataListener<BResponseNoData> listener);

        void doAddIgnoreUser(ArrayList<FcIgnoreUserBean> ignores, DataListener<BResponse<ArrayList<FcIgnoreUserBean>>> listener);

        void doDeleteIgnoreUser(ArrayList<FcIgnoreUserBean> ignores, DataListener<BResponse<ArrayList<FcIgnoreUserBean>>> listener);

        void doReply(RequestReplyFcBean bean, DataListener<BResponse<FcReplyBean>> listener);

        void doDeleteComment(long commentID, long forumID, long forumUser, DataListener<BResponseNoData> listener);

    }

    public interface IFcCommItemPresenter extends IBPresenter {
        void getFCBackground(long userId);

        void doFollow(long followUID, int position);

        void doCancelFollowed(long followUID, int position);

        void doLike(long forumID, long forumUID, long commentID, long commentUID, int position);

        void doCancelLike(long forumID, long forumUID, long commentID, long commentUID, int position);

        void doDeleteItem(long forumID, int position);

        void doIgnoreItem(long forumID, int position);

        void doSetItemPermission(long forumID, int permission, int position);

        void doAddIgnoreUser(ArrayList<FcIgnoreUserBean> ignores);

        void doDeleteIgnoreUser(ArrayList<FcIgnoreUserBean> ignores);

        void doReply(RequestReplyFcBean bean, int replyParentPosition);

        void doDeleteComment(long commentID, long forumID, long forumUser, int parentId, int childId);

    }

    public interface IFcCommItemView {
        void getFcBackgroundSucc(FcBgBean data);

        void doFollowSucc(long userId, int position, String msg);

        void doFollowFailed(String msg);

        void doCancelFollowedSucc(long userId, int position, String msg);

        void doCancelFollowedFailed(String msg);

        void doLikeSucc(FcLikeBean data, long forumID, int position, String msg);

        void doLikeFailed(int position, String msg);

        void doCancelLikeSucc(FcLikeBean data, long forumID, int position, String msg);

        void doCancelLikeFailed(int position, String msg);

        void doDeleteItemSucc(long forumID, int position, String msg);

        void doDeleteItemFailed(String msg);

        void doIgnoreItemSucc(long forumID, int position, String msg);

        void doIgnoreItemFailed(String msg);

        void doSetItemPermissionSucc(long forumId, int permission, int position, String msg);

        void doSetItemPermissionFailed(String msg);

        void doAddIgnoreUserSucc(ArrayList<FcIgnoreUserBean> ignores, String msg);

        void doAddIgnoreUserFailed(String msg);

        void doDeleteIgnoreUserSucc(ArrayList<FcIgnoreUserBean> ignores, String msg);

        void doDeleteIgnoreUserFiled(String msg);

        void doReplySucc(FcReplyBean data, int replyParentPosition);

        void doReplyFailed(int replyParentPosition, boolean isComment, String code, String msg);

        void doDeleteReplySucc(long forumId, long commentId, int parentPosition, int childPosition);

        void onError(String msg);
    }

    //<-------------------------朋友圈首页--------------------------->
    public interface IFcPageHomeModel extends IBModel {
        void getFcList(int limit, long forumID, DataListener<BResponse<ArrayList<RespFcListBean>>> listener);
    }

    public interface IFcPageHomePresenter extends IBPresenter {
        void getFcList(int limit, long forumID);
    }

    public interface IFcPageHomeView {
        void getFcListSucc(ArrayList<RespFcListBean> data);

        void getFcListFailed(String msg);

        void onError(String msg);
    }

    //<-------------------------朋友圈推荐页--------------------------->
    public interface IFcPageRecommendModel extends IBModel {
        void getFcList(int limit, long forumID, DataListener<BResponse<ArrayList<RespFcListBean>>> listener);
    }

    public interface IFcPageRecommendPresenter extends IBPresenter {
        void getFcList(int limit, long forumID);
    }

    public interface IFcPageRecommendView {
        void getFcListSucc(ArrayList<RespFcListBean> data);

        void getFcListFailed(String msg);

        void onError(String msg);
    }

    //<-------------------------朋友圈关注页--------------------------->
    public interface IFcPageFollowedModel extends IBModel {
        void getFcList(int limit, long forumID, DataListener<BResponse<ArrayList<RespFcListBean>>> listener);
    }

    public interface IFcPageFollowedPresenter extends IBPresenter {
        void getFcList(int limit, long forumID);
    }

    public interface IFcPageFollowedView {
        void getFcListSucc(ArrayList<RespFcListBean> data);

        void getFcListFailed(String msg);

        void onError(String msg);
    }

    //<-------------------------朋友圈详情页页--------------------------->
    public interface IFcPageDetailModel extends IBModel {
        void getDetail(long forumID, long forumUserId, DataListener<BResponse<RespFcListBean>> listener);

        void getComments(long forumID, long commentId, long forumUserId, int limit, DataListener<BResponse<RespFcReplyBean>> listener);

        void getReplyList(FcReplyBean parentFcReplyBean, long commentId, int limit, DataListener<BResponse<RespFcReplyBean>> listener);

        void getLikeUserList(long forumId, long thumbId, int limit, DataListener<BResponse<RespFcLikesBean>> listener);
    }

    public interface IFcPageDetailPresenter extends IBPresenter {
        void getDetail(long forumID, long forumUserId);

        void getComments(long forumID, long commentId, long forumUserId, int limit);

        void getReplyList(FcReplyBean parentFcReplyBean, int parentFcReplyPosition, long commentId, int limit);

        void getLikeUserList(long forumId, long thumbId, int limit);
    }

    public interface IFcPageDetailView {
        void getDetailSucc(RespFcListBean data);

        void getDetailFailed(String msg);

        void getCommentsSucc(ArrayList<FcReplyBean> data);

        void getCommentsFailed(String msg);

        void getReplyListSucc(FcReplyBean parentFcReplyBean, int parentFcReplyPosition, ArrayList<FcReplyBean> data);

        void getReplyListFailed(FcReplyBean parentFcReplyBean, int parentFcReplyPosition, String msg);

        void getLikeUserListSucc(RespFcLikesBean data);

        void getLikeUserListFiled(String msg);


        void onError(String msg);
    }

    //<-------------------------我的朋友圈--------------------------->
    public interface IFcPageMineModel extends IBModel {
        void getFCList(int limit, long forumID, DataListener<BResponse<ArrayList<RespFcListBean>>> listener);

        void getActionCount(long userId, DataListener<BResponse<RespFcUserStatisticsBean>> listener);

        void setFcBackground(String homeBackground, DataListener<BResponseNoData> listener);
    }

    public interface IFcPageMinePresenter extends IBPresenter {
        void getFCList(int limit, long forumID);

        void getActionCount(long userId);

        void setFcBackground(String homeBackground);
    }

    public interface IFcPageMineView {
        void getFCListSucc(ArrayList<RespFcListBean> data);

        void getFCListFailed(String msg);

        void getActionCountSucc(RespFcUserStatisticsBean data);

        void setFcBackgroundSucc(String servicePath, String msg);

        void setFcBackgroundFailed(String msg);

        void onError(String msg);
    }

    //<-------------------------好友朋友圈--------------------------->
    public interface IFcPageOthersModel extends IBModel {
        void getActionCount(long userId, DataListener<BResponse<RespFcUserStatisticsBean>> listener);

        void checkIsFollowed(long followUID, DataListener<BResponse<Boolean>> listener);

        void getFCList(int limit, long forumID, long userId, int roundNum, DataListener<BResponse<RespOthersFcListBean>> listener);
    }

    public interface IFcPageOthersPresenter extends IBPresenter {
        void getActionCount(long userId);

        void checkIsFollowed(long followUID);

        void getFCList(int limit, long forumID, long userId, int roundNum);
    }

    public interface IFcPageOthersView {
        void getActionCountSucc(RespFcUserStatisticsBean data);

        void checkIsFollowedSucc(Boolean isFollowed);

        void getFCListSucc(String code, RespOthersFcListBean response);

        void getFCListFailed(String msg);

        void onError(String msg);
    }

    //<-------------------------朋友圈相册--------------------------->
    public interface IFcPageAlbumListModel extends IBModel {
        void getAlbumList(int userId, long id, int limit, DataListener<BResponse<ArrayList<RespFcAlbumListBean>>> listener);
    }

    public interface IFcPageAlbumListPresenter extends IBPresenter {
        void getAlbumList(int userId, long id, int limit);
    }

    public interface IFcPageAlbumListView {
        void getAlbumListSucc(ArrayList<RespFcAlbumListBean> data);

        void getAlbumListFailed(String msg);
    }
}
