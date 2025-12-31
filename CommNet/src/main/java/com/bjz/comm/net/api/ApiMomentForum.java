package com.bjz.comm.net.api;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.BResponseNoData;
import com.bjz.comm.net.bean.FcBgBean;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcVersionBean;
import com.bjz.comm.net.bean.RespFcAlbumListBean;
import com.bjz.comm.net.bean.RespFcIgnoreBean;
import com.bjz.comm.net.bean.RespFcLikesBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.bean.RespFcReplyBean;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespOthersFcListBean;
import com.bjz.comm.net.bean.RespTopicBean;
import com.bjz.comm.net.bean.RespTopicTypeBean;
import com.bjz.comm.net.bean.ResponseFcAttentionUsertBeanV1;
import com.bjz.comm.net.bean.TokenRequest;

import java.util.ArrayList;

import io.reactivex.Observable;
import okhttp3.RequestBody;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * 朋友圈相关操作
 */
public interface ApiMomentForum {

    /**
     * 获取朋友圈token
     *
     * @return
     */
    @GET("tokensvc/get")
    Observable<BResponse<TokenRequest>> getToken(
            @Header("user-id") int userId
    );


    //-----------------------------------------------basesvc----------------------------------------------------------

    /**
     * 用户版本
     *
     * @return
     */
    @GET("basesvc/user/version")
    Observable<BResponse<FcVersionBean>> checkVersion(
    );

    /**
     * 获取朋友圈相册列表
     *
     * @param id
     * @param limit
     * @return
     */
    @GET("basesvc/user/album")
    Observable<BResponse<ArrayList<RespFcAlbumListBean>>> getFcAlbumList(
            @Query("CreateBy") int userId,
            @Query("ForumID") long id,
            @Query("Limit") int limit
    );

    /**
     * 获取朋友圈封面
     *
     * @param userId
     * @return
     */
    @GET("basesvc/user/homebg")
    Observable<BResponse<FcBgBean>> getFCBackground(
            @Query("UserID") long userId);

    /**
     * 修改封面
     *
     * @param body
     * @return
     */
    @POST("basesvc/user/homebg")
    Observable<BResponseNoData> setFcBackground(
            @Body RequestBody body
    );

    /**
     * 屏蔽用户
     *
     * @param body
     * @return
     */
    @POST("basesvc/ignore/add")
    Observable<BResponse<ArrayList<FcIgnoreUserBean>>> doAddIgnoreUser(
            @Body RequestBody body
    );

    /**
     * 取消屏蔽
     *
     * @param body
     * @return
     */
    @POST("basesvc/ignore/delete")
    Observable<BResponse<ArrayList<FcIgnoreUserBean>>> doDeleteIgnoreUser(
            @Body RequestBody body
    );

    /**
     * 获取用户对好友设置的朋友圈屏蔽信息
     *
     * @param userId
     * @return
     */
    @GET("basesvc/ignore/check")
    Observable<BResponse<RespFcIgnoreBean>> getUserIgnoreSetting(
            @Query("UserID") long userId
    );

    /**
     * 获取数据的统计
     *
     * @return
     */
    @GET("basesvc/user/statistics")
    Observable<BResponse<RespFcUserStatisticsBean>> getActionCount(
            @Query("UserID") long userId
    );

    //-----------------------------------------------forumsvc----------------------------------------------------------

    /**
     * 获取首页朋友页列表
     *
     * @param limit
     * @param forumID
     * @return
     */
    @GET("forumsvc/friend")
    Observable<BResponse<ArrayList<RespFcListBean>>> getHomePageFriendsList(
            @Query("Limit") int limit,
            @Query("ForumID") long forumID);

    /**
     * 获取首页推荐页列表
     *
     * @param limit
     * @param forumID
     * @return
     */
    @GET("forumsvc/recommend")
    Observable<BResponse<ArrayList<RespFcListBean>>> getHomePageRecommendList(
            @Query("Limit") int limit,
            @Query("ForumID") long forumID);


    /**
     * 获取首页关注页列表
     *
     * @param limit
     * @param forumID
     * @return
     */
    @GET("forumsvc/follow")
    Observable<BResponse<ArrayList<RespFcListBean>>> getHomePageFollowList(
            @Query("Limit") int limit,
            @Query("ForumID") long forumID);


    /**
     * 获取我的圈列表
     *
     * @param limit
     * @param forumID
     * @return
     */
    @GET("forumsvc/selfmain")
    Observable<BResponse<ArrayList<RespFcListBean>>> getMyFCList(
            @Query("Limit") int limit,
            @Query("ForumID") long forumID);

    /**
     * 获取其他人朋友圈列表
     *
     * @param limit
     * @param forumID
     * @return
     */
    @GET("forumsvc/othermain")
    Observable<BResponse<RespOthersFcListBean>> getOthersFCList(
            @Query("Limit") int limit,
            @Query("ForumID") long forumID,
            @Query("FriendID") long CreateBy,
            @Query("RoundNum") int RoundNum
    );


    /**
     * 删除该朋友圈
     *
     * @param body
     * @return
     */
    @POST("forumsvc/delete")
    Observable<BResponseNoData> doDeleteItem(
            @Body RequestBody body
    );

    /**
     * 隐藏该朋友圈
     *
     * @param body
     * @return
     */
    @POST("forumsvc/ignore")
    Observable<BResponseNoData> doIgnoreItem(
            @Body RequestBody body
    );

    /**
     * 设置帖子为私密
     *
     * @param body
     * @return
     */
    @POST("forumsvc/permission")
    Observable<BResponseNoData> doSetItemPermission(
            @Body RequestBody body
    );


    /**
     * 发布朋友圈
     *
     * @param body
     * @return
     */
    @POST("forumsvc/add")
    Observable<BResponse<RespFcListBean>> publish(
            @Body RequestBody body
    );

    /**
     * 朋友圈获取评论
     *
     * @param forumID
     * @return
     */
    @GET("forumsvc/get")
    Observable<BResponse<RespFcListBean>> getDetail(
            @Query("ForumID") long forumID,
            @Query("ForumUser") long ForumUser
    );

    /**
     * 朋友圈举报
     *
     * @param body
     * @return
     */
    @POST("forumsvc/report/add")
    Observable<BResponseNoData> doReport(
            @Body RequestBody body
    );

//-----------------------------------------------followsvc----------------------------------------------------------

    /**
     * 关注用户
     *
     * @param body
     * @return
     */
    @POST("followsvc/add")
    Observable<BResponseNoData> doFollow(
            @Body RequestBody body
    );

    /**
     * 取消关注用户
     *
     * @param body
     * @return
     */
    @POST("followsvc/delete")
    Observable<BResponseNoData> doCancelFollowed(
            @Body RequestBody body
    );

    /**
     * 查看某用户是否关注
     *
     * @param userId
     * @return
     */
    @GET("followsvc/check")
    Observable<BResponse<Boolean>> checkUserIsFollowed(
            @Query("FollowUID") long userId
    );


    /**
     * 获取关注用户列表
     *
     * @return
     */
    @GET("followsvc/me")
    Observable<BResponse<ResponseFcAttentionUsertBeanV1>> getFollowedUserList(
            @Query("FollowID") int FollowID,
            @Query("Limit") int Limit,
            @Query("UserName") String UserName
    );

//-----------------------------------------------thumbsvc----------------------------------------------------------

    /**
     * 点赞
     *
     * @param body
     * @return
     */
    @POST("thumbsvc/add")
    Observable<BResponse<FcLikeBean>> doLike(
            @Body RequestBody body
    );

    /**
     * 取消点赞
     *
     * @param body
     * @return
     */
    @POST("thumbsvc/delete")
    Observable<BResponse<FcLikeBean>> doCancelLike(
            @Body RequestBody body
    );

    /**
     * 获取详情页点赞信息
     *
     * @param forumId
     * @param thumbId
     * @param upDown  1点赞2踩,目前只有点赞
     * @param Limit
     * @return
     */
    @GET("thumbsvc/page")
    Observable<BResponse<RespFcLikesBean>> getLikeUserList(
            @Query("ForumID") long forumId,
            @Query("ThumbID") long thumbId,
            @Query("UpDown") long upDown,
            @Query("Limit") int Limit
    );

    //-----------------------------------------------commentsvc----------------------------------------------------------

    /**
     * 朋友圈回复
     *
     * @param body
     * @return
     */
    @POST("commentsvc/add")
    Observable<BResponse<FcReplyBean>> replyForum(
            @Body RequestBody body);

    /**
     * 删除评论
     *
     * @param body
     * @return
     */
    @POST("commentsvc/delete")
    Observable<BResponseNoData> deleteReplyForum(
            @Body RequestBody body
    );

    /**
     * 朋友圈详情评论列表
     *
     * @param forumID
     * @return
     */
    @GET("commentsvc/page")
    Observable<BResponse<RespFcReplyBean>> getComments(
            @Query("ForumID") long forumID,
            @Query("CommentID") long commentID,
            @Query("ForumUser") long forumUserId,
            @Query("Limit") int limit,
            @Query("ReplayLimit") int replayLimit
    );

    /**
     * 回复列表
     *
     * @param forumID
     * @return
     */
    @GET("commentsvc/replaypage")
    Observable<BResponse<RespFcReplyBean>> getReplyList(
            @Query("ForumID") long forumID,
            @Query("CommentID") long commentID,
            @Query("SupID") long supID,
            @Query("SupUID") long supUID,
            @Query("Limit") int limit
    );

    //-----------------------------------------------topicsvc----------------------------------------------------------

    /**
     * 获取话题类型
     */
    @GET("topicsvc/type/all")
    Observable<BResponse<ArrayList<RespTopicTypeBean>>> getFcTopicList();


    /**
     * 获取话题
     */
    @GET("topicsvc/page")
    Observable<BResponse<RespTopicBean>> getFcTopic(
            @Query("TopicTypeID") long TopicTypeID,
            @Query(value = "TopicName") String TopicName,
            @Query("TopicID") int TopicID,
            @Query("Limit") int Limit
    );

}
