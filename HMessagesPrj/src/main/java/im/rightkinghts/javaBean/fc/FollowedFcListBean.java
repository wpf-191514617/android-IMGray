package im.rightkinghts.javaBean.fc;

import com.bjz.comm.net.bean.RespFcListBean;
import com.litesuits.orm.db.annotation.Table;

/**
 * 本地关注朋友圈
 */
@Table("fc_list_followed")
public class FollowedFcListBean extends RespFcListBean {

    public FollowedFcListBean() {
    }

    public FollowedFcListBean(RespFcListBean response) {
        super(response);
    }

}
