package im.rightkinghts.javaBean.fc;

import com.bjz.comm.net.bean.RespFcListBean;
import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.annotation.Table;
import com.litesuits.orm.db.enums.AssignType;

import java.io.Serializable;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019-12-10 11:11
 * @description: 朋友圈
 */
@Table("fclist_user")
public class ResponseFclistBeanUser implements  Serializable {
    private boolean isUser;//是否是主页朋友圈

    @PrimaryKey(AssignType.BY_MYSELF)
    private long ForumID;

    private RespFcListBean data;

    public RespFcListBean getData() {
        return data;
    }

    public long getForumID() {
        return ForumID;
    }

    public void setForumID(long forumID) {
        ForumID = forumID;
    }

    public void setData(RespFcListBean data) {
        this.data = data;
    }

    public boolean isUser() {
        return isUser;
    }

    public void setUser(boolean user) {
        isUser = user;
    }
}
