package im.rightkinghts.ui.hui.friendscircle_v1.helper;

import android.content.Context;

import com.litesuits.orm.LiteOrm;
import com.litesuits.orm.db.assit.QueryBuilder;
import com.litesuits.orm.db.assit.WhereBuilder;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.ui.hui.visualcall.VisualCallRequestBean;
import im.rightkinghts.ui.hui.visualcall.VisualCallRequestParaBean;

import static com.litesuits.orm.db.assit.WhereBuilder.LESS_THAN_HOLDER;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-16 17:15
 * @description: 数据库的操作类
 */
public class DatabaseInstance {
    private static LiteOrm liteOrm;
    private static LiteOrm fcLiteOrm;
    private static final String TAG = DatabaseInstance.class.getSimpleName();

    public static LiteOrm getInstance(Context mContext) {
        if (liteOrm == null) {
            synchronized (DatabaseInstance.class) {
                if (liteOrm == null) {
                    liteOrm = LiteOrm.newCascadeInstance(mContext, "user1.db");
                }
            }
        }
        liteOrm.setDebugged(true);
        return liteOrm;
    }

    public static LiteOrm getLiteOrm() {
        if (liteOrm == null) {
        }
        return liteOrm;
    }

    //---------------------------音视频通话类缓存---------------------------start

    /**
     * 查询通话请求id缓存
     *
     * @param strId 通话id
     * @return 通话id的bean
     */
    public static VisualCallRequestBean queryVisualCallById(String strId) {
        return liteOrm.queryById(strId, VisualCallRequestBean.class);
    }

    /**
     * 查询未处理的通话请求
     *
     * @return
     */
    public static ArrayList<VisualCallRequestParaBean> queryVisualCallRequest() {
        return liteOrm.query(VisualCallRequestParaBean.class);
    }

    /**
     * 保存已处理的通话请求id
     *
     * @param bean 通话id
     */
    public static void saveVisualCallRequest(VisualCallRequestBean bean) {
        liteOrm.save(bean);
        List<VisualCallRequestBean> list = liteOrm.query(new QueryBuilder<VisualCallRequestBean>(VisualCallRequestBean.class)
                .appendOrderDescBy("timestamp"));//降序

        if (list.size() > 100) {   //如果数据库记录大于100条， 只保留最新的30条其余的都删掉
            long limitId = list.get(30).getTimestamp();  //取第30条的时间戳
            //删除比第30条时间戳小的记录
            WhereBuilder mQueryBuilder = new WhereBuilder(VisualCallRequestBean.class).
                    where("timestamp" + LESS_THAN_HOLDER, new Object[]{limitId});
            liteOrm.delete(mQueryBuilder);
        }
    }

    /**
     * 保存未处理的通话请求参数
     *
     * @param bean 通话请求参数
     */
    public static void saveVisualCallPara(VisualCallRequestParaBean bean) {
        liteOrm.save(bean);
    }

    /**
     *
     */
    public static long getVisualCallCount() {
        return liteOrm.queryCount(VisualCallRequestParaBean.class);
    }

    /**
     * 删除所有请求参数
     */
    public static void deleteVisualCallRequest() {
        liteOrm.deleteAll(VisualCallRequestParaBean.class);
    }

    /**
     * 删除所有请求id
     */
    public static void deleteVisualCallId() {
        liteOrm.deleteAll(VisualCallRequestBean.class);
    }
    //---------------------------音视频通话类缓存---------------------------end
}
