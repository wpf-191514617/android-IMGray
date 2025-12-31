package im.rightkinghts.ui.hui.friendscircle_v1.view.expandTextView.model;

import com.bjz.comm.net.expandViewModel.ExpandableStatusFix;
import com.bjz.comm.net.expandViewModel.StatusType;


/**
 * @date: on 2018/9/20
 * @author: cretin
 * @email: mxnzp_life@163.com
 * @desc: 如果你需要在滑动的时候保持之前的展开或者收起的状态
 * 则
 * 一、实现 ExpandableStatusFix
 * 二、在你的model中定义一个
 * private StatusType status;
 * 三、实现对应的方法，将你刚刚定义的status返回，
 * 四、并在给ExpandableTextView设置内容之前，调用bind方法
 */
public class ViewModelWithFlag implements ExpandableStatusFix {
    private StatusType status;

    public ViewModelWithFlag(String content) {
        this.content = content;
    }

    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public void setStatusType(StatusType statusType) {
        this.status = statusType;
    }

    @Override
    public StatusType getStatusType() {
        return status;
    }
}
