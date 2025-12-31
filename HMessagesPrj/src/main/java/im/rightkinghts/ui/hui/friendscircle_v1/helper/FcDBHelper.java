package im.rightkinghts.ui.hui.friendscircle_v1.helper;

import com.bjz.comm.net.bean.FcReplyBean;
import com.litesuits.orm.LiteOrm;
import com.litesuits.orm.db.assit.QueryBuilder;
import com.litesuits.orm.db.assit.WhereBuilder;
import com.litesuits.orm.db.model.ColumnsValue;
import com.litesuits.orm.db.model.ConflictAlgorithm;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import im.rightkinghts.javaBean.fc.FollowedFcListBean;
import im.rightkinghts.javaBean.fc.HomeFcListBean;
import im.rightkinghts.javaBean.fc.RecommendFcListBean;
import im.rightkinghts.messenger.ApplicationLoader;


/**
 * 朋友圈数据库的操作类
 */
public class FcDBHelper {
    private LiteOrm fcLiteOrm;
    private static final String TAG = FcDBHelper.class.getSimpleName();
    private static FcDBHelper Instance = new FcDBHelper();

    private FcDBHelper() {
        if (fcLiteOrm == null) {
            synchronized (FcDBHelper.class) {
                if (fcLiteOrm == null) {
                    fcLiteOrm = LiteOrm.newCascadeInstance(ApplicationLoader.applicationContext, "User_Fc.db");
                }
            }
            fcLiteOrm.setDebugged(true);
        }
    }

    public static FcDBHelper getInstance() {
        return Instance;
    }

    public void init(ApplicationLoader applicationLoader) {
        if (fcLiteOrm == null) {
            synchronized (FcDBHelper.class) {
                if (fcLiteOrm == null) {
                    fcLiteOrm = LiteOrm.newCascadeInstance(applicationLoader, "User_Fc.db");
                }
            }
            fcLiteOrm.setDebugged(true);
        }
    }

    /**
     * * ** ** ** ** ** ** ** ** ** *   朋友圈首页表  * ** ** ** ** ** ** *
     */

    /**
     * 插入一条记录
     *
     * @param t
     */
    public <T> long insert(T t) {
        return fcLiteOrm.save(t);
    }

    /**
     * 插入所有记录
     *
     * @param list
     */
    public <T> void insertAll(List<T> list) {
        if (list != null && list.size() > 0) {
            fcLiteOrm.save(list);
        }
    }

    /**
     * 查询所有
     *
     * @param cla
     * @return
     */
    public <T> List<T> getQueryAll(Class<T> cla) {
        return fcLiteOrm.query(cla);
    }

    /**
     * 查询所有
     *
     * @param cla
     * @return
     */
    public <T> ArrayList getQueryByOrder(Class<T> cla) {
        QueryBuilder<T> mQueryBuilder = new QueryBuilder<T>(cla).appendOrderDescBy("ForumID");
        return fcLiteOrm.query(mQueryBuilder);
    }

    /**
     * 查询  某字段 等于 Value的值
     *
     * @param cla
     * @param field
     * @param value
     * @return
     */
    public <T> List<T> getQueryByWhere(Class<T> cla, String field, String[] value) {
        return fcLiteOrm.query(new QueryBuilder<T>(cla).where(field + QueryBuilder.EQUAL_HOLDER, (Object) value));
    }

    public <T> ArrayList<T> queryFcListByUserId(Class<T> cla, long userId) {
        QueryBuilder<T> mQueryBuilder = new QueryBuilder<T>(cla)
                .where("CreateBy = " + userId)
                .appendOrderDescBy("ForumID");
        return fcLiteOrm.query(mQueryBuilder);
    }

    public <T> T queryItemById(Class<T> cla, long forumId) {
        return fcLiteOrm.queryById(forumId, cla);
    }

    /**
     * 查询  某字段 等于 Value的值  可以指定从1-20，就是分页
     *
     * @param cla
     * @param field
     * @param value
     * @param start
     * @param length
     * @return
     */
    public <T> List<T> getQueryByWhereLength(Class<T> cla, String field, String[] value, int start, int length) {
        return fcLiteOrm.query(new QueryBuilder<T>(cla).where(field + "=?", (Object) value).limit(start, length));
    }


    /**
     * 更新用户单条私密或者公开的状态
     *
     * @param
     */
    public <T> void updateItemPermissionStatus(Class<T> cla, long forumId, int permission) {
        WhereBuilder mQueryBuilder = new WhereBuilder(cla).
                where("ForumID" + WhereBuilder.EQUAL_HOLDER, forumId);
        HashMap<String, Object> replaceValue = new HashMap<String, Object>();
        replaceValue.put("Permission", permission);
        int i = fcLiteOrm.update(mQueryBuilder, new ColumnsValue(replaceValue), ConflictAlgorithm.Fail);
    }

    public <T> void updateItemFollowStatus(Class<T> cla, long userId, boolean isFollow) {
        WhereBuilder mQueryBuilder = new WhereBuilder(cla).
                where("CreateBy" + WhereBuilder.EQUAL_HOLDER, userId);
        HashMap<String, Object> replaceValue = new HashMap<String, Object>();
        replaceValue.put("HasFollow", isFollow);
        int i = fcLiteOrm.update(mQueryBuilder, new ColumnsValue(replaceValue), ConflictAlgorithm.Fail);
    }

    public <T> void updateItemLikeStatus(Class<T> cla, long forumId, boolean isLike, int ThumbUp) {
        WhereBuilder mQueryBuilder = new WhereBuilder(cla).
                where("ForumID" + WhereBuilder.EQUAL_HOLDER, forumId);
        HashMap<String, Object> replaceValue = new HashMap<String, Object>();
        replaceValue.put("HasThumb", isLike);
        replaceValue.put("ThumbUp", ThumbUp);
        int i = fcLiteOrm.update(mQueryBuilder, new ColumnsValue(replaceValue), ConflictAlgorithm.Fail);
    }

    public <T> void updateItemReply(Class<T> cla, long forumId, FcReplyBean mFcReplyBean) {
        T queryData = queryItemById(cla, forumId);
        if (queryData == null) {
            return;
        }
        if (queryData instanceof HomeFcListBean) {
            HomeFcListBean updateData = (HomeFcListBean) queryData;
            ArrayList<FcReplyBean> comments = updateData.getComments();
            if (comments != null) {
                comments.add(mFcReplyBean);
            }
            updateData.setCommentCount(updateData.getCommentCount() + 1);
            fcLiteOrm.save(updateData);
        } else if (queryData instanceof RecommendFcListBean) {
            RecommendFcListBean updateData = (RecommendFcListBean) queryData;
            ArrayList<FcReplyBean> comments = updateData.getComments();
            if (comments != null) {
                comments.add(mFcReplyBean);
            }
            updateData.setCommentCount(updateData.getCommentCount() + 1);
            fcLiteOrm.save(updateData);
        } else if (queryData instanceof FollowedFcListBean) {
            FollowedFcListBean updateData = (FollowedFcListBean) queryData;
            ArrayList<FcReplyBean> comments = updateData.getComments();
            if (comments != null) {
                comments.add(mFcReplyBean);
            }
            updateData.setCommentCount(updateData.getCommentCount() + 1);
            fcLiteOrm.save(updateData);
        }
    }


    /**
     * 删除一个数据
     *
     * @param t
     * @param <T>
     */
    public <T> void delete(T t) {
        fcLiteOrm.delete(t);
    }

    /**
     * 根据帖子id删除
     *
     * @param cla
     * @param id
     * @param <T>
     */
    public <T> void deleteItemById(Class<T> cla, long id) {
        WhereBuilder mQueryBuilder = new WhereBuilder(cla).
                where("ForumID" + WhereBuilder.EQUAL_HOLDER, id);
        int back = fcLiteOrm.delete(mQueryBuilder);
        KLog.d(TAG, "deleteItemById()-------删除结果" + back);
    }

    /**
     * 根据userId删除
     *
     * @param cla
     * @param userId
     * @param <T>
     */
    public <T> void deleteItemByUserId(Class<T> cla, long userId) {
        WhereBuilder mQueryBuilder = new WhereBuilder(cla).
                where("CreateBy" + WhereBuilder.EQUAL_HOLDER, userId);
        int back = fcLiteOrm.delete(mQueryBuilder);
        KLog.d(TAG, "deleteItemById()-------删除结果" + back);
    }

    /**
     * 删除用户评论
     * 主页表跟用户主页表都删除更新
     *
     * @param forumId
     * @param commentID
     */
    public <T> void deleteReply(Class<T> cla, long forumId, long commentID, int commentCount) {
        WhereBuilder mQueryBuilder = new WhereBuilder(cla).
                where("ForumID" + WhereBuilder.EQUAL_HOLDER, forumId);
        HashMap<String, Object> replaceValue = new HashMap<String, Object>();
        replaceValue.put("CommentCount", commentCount);
        int i = fcLiteOrm.update(mQueryBuilder, new ColumnsValue(replaceValue), ConflictAlgorithm.Fail);

        int back1 = fcLiteOrm.delete(new WhereBuilder(FcReplyBean.class)
                .where("CommentID = " + commentID));
        KLog.d(TAG, "deleteReply()------------删除用户评论" + back1);
        int back2 = fcLiteOrm.delete(new WhereBuilder(FcReplyBean.class)
                .where("SupID = " + commentID));
        KLog.d(TAG, "deleteReply()------------删除用户评论" + back2);
    }

    /**
     * 删除一个表
     *
     * @param cla
     * @param <T>
     */
    public <T> void delete(Class<T> cla) {
        fcLiteOrm.delete(cla);
    }

    /**
     * 删除集合中的数据
     *
     * @param list
     * @param <T>
     */
    public <T> void deleteList(List<T> list) {
        fcLiteOrm.delete(list);
    }

    /**
     * 删除所有
     *
     * @param var1
     * @param <T>
     */
    public <T> void deleteAll(Class<T> var1) {
        fcLiteOrm.deleteAll(var1);
    }


    /**
     * 删除数据库
     */
    public void deleteDatabase() {
        fcLiteOrm.deleteDatabase();
    }
}
