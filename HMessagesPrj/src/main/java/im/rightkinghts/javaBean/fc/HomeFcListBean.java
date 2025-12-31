package im.rightkinghts.javaBean.fc;

import com.bjz.comm.net.bean.RespFcListBean;
import com.litesuits.orm.db.annotation.Table;

/**
 * 朋友页朋友圈
 */
@Table("fc_list_home")
public class HomeFcListBean extends RespFcListBean {

    public HomeFcListBean() {
    }

    public HomeFcListBean(RespFcListBean response) {
        super(response);
    }
}
