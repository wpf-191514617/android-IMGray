package im.rightkinghts.javaBean.fc;

import com.bjz.comm.net.bean.RespFcListBean;
import com.litesuits.orm.db.annotation.Table;

/**
 *推荐页朋友圈
 */
@Table("fc_list_recommend")
public class RecommendFcListBean extends RespFcListBean {

    public RecommendFcListBean() {
    }

    public RecommendFcListBean(RespFcListBean response) {
        super(response);
    }
}
