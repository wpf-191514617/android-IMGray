package im.rightkinghts.ui.hui.friendscircle_v1.view;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.HttpConstant;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.blankj.utilcode.util.ScreenUtils;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcDialogChildReplyAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.StringUtils;
import im.rightkinghts.ui.hviews.MryTextView;


/**
 * 朋友圈详情子评论弹窗列表
 */
public class FcChildReplyListDialog extends BottomSheet {
    private int currentUserId;
    private FcDialogChildReplyAdapter mChildReplyListAdapter;
    private RecyclerView rvReplyList;
    private ChildReplyListListener listener;
    private SmartRefreshLayout mChildRefreshLayout;
    private LinearLayoutManager layoutManager;

    public FcChildReplyListDialog(Activity context) {
        this(context, false, 1);
        currentUserId = AccountInstance.getInstance(UserConfig.selectedAccount).getUserConfig().getCurrentUser().id;
    }

    public FcChildReplyListDialog(Context context, boolean needFocus, int backgroundType) {
        super(context, needFocus, backgroundType);
    }

    @Override
    protected void init(Context context, boolean needFocus, int backgroundType) {
        super.init(context, needFocus, backgroundType);
        setApplyBottomPadding(false);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_fc_reply_list, null);
        setApplyBottomPadding(false);
        setApplyTopPadding(false);
        initView(view);
    }

    private int scrollOffsetY;

    private void initView(View view) {
        final int calHeight = ScreenUtils.getScreenHeight() - AndroidUtilities.dp(25);
        containerView = new FrameLayout(getContext()) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int height = MeasureSpec.getSize(heightMeasureSpec);
//                if (data != null) {
//                    height = data.size() * AndroidUtilities.dp(61f) + AndroidUtilities.dp(100);
//                }
                if (height >= calHeight) {
                    height = calHeight;
                }
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            }

            @Override
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                if (ev.getAction() == MotionEvent.ACTION_DOWN && scrollOffsetY != 0 && ev.getY() < scrollOffsetY - AndroidUtilities.dp(30)) {
                    dismiss();
                    return true;
                }
                return super.onInterceptTouchEvent(ev);
            }

            @Override
            public boolean onTouchEvent(MotionEvent e) {
                return !isDismissed() && super.onTouchEvent(e);
            }
        };
        containerView.setBackground(shadowDrawable);
        view.findViewById(R.id.fl_content).setBackground(ShapeUtils.createTop(Theme.getColor(Theme.key_windowBackgroundWhite), AndroidUtilities.dp(15), AndroidUtilities.dp(15)));
        view.findViewById(R.id.view_divider).setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        view.findViewById(R.id.btn_reply).setBackground(ShapeUtils.createStrokeAndFill(view.getResources().getColor(R.color.color_FFD8D8D8), AndroidUtilities.dp(1), AndroidUtilities.dp(20), Theme.getColor(Theme.key_windowBackgroundWhite)));
        view.findViewById(R.id.btn_reply).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null && mChildReplyListAdapter != null) {
                    FcReplyBean parentFcReplyBean = mChildReplyListAdapter.getParentFcReplyBean();
                    if (parentFcReplyBean != null && currentUserId != parentFcReplyBean.getCreateBy() && parentFcReplyBean.getCreator() != null) {
                        FcUserInfoBean fcUserInfoBean = parentFcReplyBean.getCreator();
                        String receiver = StringUtils.handleTextName(ContactsController.formatName(fcUserInfoBean.getFirstName(), fcUserInfoBean.getLastName()), 12);
                        listener.onChildReplyClick(v, receiver, mChildReplyListAdapter.getParentFcReplyBean(), mChildReplyListAdapter.getParentFcReplyPosition(), -1, false);
                    }
                }
            }
        });
        mChildRefreshLayout = view.findViewById(R.id.smartRefreshLayout);
        mChildRefreshLayout.setEnableRefresh(false);
        mChildRefreshLayout.setEnableLoadMore(false);
        mChildRefreshLayout.setOnLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                if (listener != null) {
                    listener.onReplyLoadMoreData(mChildReplyListAdapter.getParentFcReplyBean(), mChildReplyListAdapter.getParentFcReplyPosition());
                }
            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {

            }
        });
        rvReplyList = view.findViewById(R.id.rv_reply_list);
        layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        rvReplyList.setLayoutManager(layoutManager);
        mChildReplyListAdapter = new FcDialogChildReplyAdapter(new ArrayList<>(), getContext(), 0, listener);
        rvReplyList.setAdapter(mChildReplyListAdapter);
        containerView.addView(view, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    @Override
    protected boolean canDismissWithTouchOutside() {
        return false;
    }

    @Override
    protected boolean canDismissWithSwipe() {
        return false;
    }

    public FcDialogChildReplyAdapter getChildReplyListAdapter() {
        return mChildReplyListAdapter;
    }

    public void setParentFcReplyData(FcReplyBean parentFcReplyBean, int parentFcReplyPosition) {
        if (mChildReplyListAdapter != null) {
            mChildReplyListAdapter.setFcReplyBean(parentFcReplyBean, parentFcReplyPosition);
        }
    }

    public void loadData(ArrayList<FcReplyBean> list, int pageNo) {
        if (mChildReplyListAdapter != null) {
            if (pageNo == 0) { //首页
                if (list == null || list.size() == 0) {//没有数据 显示空白页
                    mChildRefreshLayout.setEnableLoadMore(false);
                } else {
                    if (list.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                        mChildRefreshLayout.setEnableLoadMore(false);
                    } else {
                        mChildRefreshLayout.setEnableLoadMore(true);
                    }
                    ArrayList<FcReplyBean> temp = new ArrayList<>();
                    temp.add(new FcReplyBean());//头部
                    temp.addAll(list);//回复
                    if (list.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {//尾部
                        temp.add(new FcReplyBean());
                    }
                    mChildReplyListAdapter.refresh(temp);
                }
            } else {
                if (list == null) {
                    list = new ArrayList<>();
                }
                if (list.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {//尾部
                    list.add(new FcReplyBean());
                    mChildRefreshLayout.finishLoadMore(0);
                    mChildRefreshLayout.setEnableLoadMore(false);
                }
                mChildReplyListAdapter.loadMore(list);
            }
        }
    }

    /**
     * 更新点赞
     *
     * @param position
     * @param isLike
     * @param data
     */
    public void doLike(int position, boolean isLike, FcLikeBean data) {
        View viewByPosition = layoutManager.findViewByPosition(position);
        MryTextView btnLike = null;
        if (viewByPosition != null) {
            btnLike = (MryTextView) viewByPosition.findViewById(R.id.btn_like);
            if (btnLike != null) {
                btnLike.setClickable(true);
            }
        }
        if (data != null) {
            KLog.d("------position" + position + "  " + isLike);
            FcReplyBean fcReplyBean = mChildReplyListAdapter.get(position);
            fcReplyBean.setHasThumb(isLike);
            if (isLike) {
                fcReplyBean.setThumbUp(mChildReplyListAdapter.get(position).getThumbUp() + 1);
            } else {
                //数量减一
                fcReplyBean.setThumbUp(mChildReplyListAdapter.get(position).getThumbUp() - 1);
            }
            //更新界面
            if (btnLike != null) {
                btnLike.setText(fcReplyBean.getThumbUp() > 0 ? String.valueOf(fcReplyBean.getThumbUp()) : "0");
                btnLike.setSelected(isLike);
            }
        }
    }

    /**
     * 新增回复
     *
     * @param data
     */
    public void doReply(FcReplyBean data) {
        //更新界面
        if (mChildReplyListAdapter != null) {//有评论，但没有更多
            if (mChildReplyListAdapter.getFooterSize() != 0) {//没有更多加载
                mChildReplyListAdapter.getDataList().add(mChildReplyListAdapter.getItemCount() - 1, data);
                mChildReplyListAdapter.notifyItemInserted(mChildReplyListAdapter.getItemCount() - 1);
                mChildReplyListAdapter.notifyItemRangeChanged(mChildReplyListAdapter.getItemCount() - 1, mChildReplyListAdapter.getFooterSize());
            } else {
                ArrayList<FcReplyBean> moreList = new ArrayList<>();
                moreList.add(data);
                mChildReplyListAdapter.loadMore(moreList);
            }
        }
    }

    /**
     * 删除回复
     *
     * @param position
     */
    public void doDeleteReply(int position) {
        //更新界面
        FcReplyBean fcReplyBean = mChildReplyListAdapter.getParentFcReplyBean();
        if (fcReplyBean != null) {//设置头部数据
            fcReplyBean.setSubComments(fcReplyBean.getSubComments() - 1);
            mChildReplyListAdapter.setParentFcReplyBean(fcReplyBean);
        }
        if (position < mChildReplyListAdapter.getItemCount()) {
            mChildReplyListAdapter.getDataList().remove(position);
            mChildReplyListAdapter.notifyItemRemoved(position);
            mChildReplyListAdapter.notifyItemRangeChanged(position, mChildReplyListAdapter.getItemCount() - position);
        }
    }

    /**
     * 获取实际回复内容
     *
     * @return
     */
    public ArrayList<FcReplyBean> getRealDataList() {
        ArrayList<FcReplyBean> temp = null;
        if (mChildReplyListAdapter != null && mChildReplyListAdapter.getDataList() != null) {
            List<FcReplyBean> dataList = mChildReplyListAdapter.getDataList();
            temp = new ArrayList<>(dataList);
            if (mChildReplyListAdapter.getFooterSize() != 0) {
                temp.remove(temp.size() - 1);
            }
            temp.remove(0);
        }
        return temp;
    }

    public interface ChildReplyListListener {
        void onChildReplyListAction(View view, int index, int position, Object object);

        //点击评论内容
        void onChildReplyClick(View v, String receiver, FcReplyBean model, int parentPosition, int itemPosition, boolean isLongClick);

        void onPresentFragment(BaseFragment baseFragment);

        void onReplyRefreshData();

        void onReplyLoadMoreData(FcReplyBean parentFcReplyBean, int position);
    }

    public void setListener(ChildReplyListListener listener) {
        this.listener = listener;
        if (listener != null && mChildReplyListAdapter != null) {
            mChildReplyListAdapter.setListener(listener);
        }
    }
}
