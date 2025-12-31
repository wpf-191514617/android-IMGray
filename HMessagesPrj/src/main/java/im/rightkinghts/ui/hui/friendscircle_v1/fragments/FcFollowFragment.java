package im.rightkinghts.ui.hui.friendscircle_v1.fragments;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.HttpConstant;
import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcPageFollowedPresenter;
import com.blankj.utilcode.util.SpanUtils;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.javaBean.fc.FcLocationInfoBean;
import im.rightkinghts.javaBean.fc.FollowedFcListBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hui.decoration.DefaultItemDecoration;
import im.rightkinghts.ui.hui.decoration.TopBottomDecoration;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcHomeAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcHomeItemReplyAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcListFragment;
import im.rightkinghts.ui.hui.friendscircle_v1.decoration.SpacesItemDecoration;
import im.rightkinghts.ui.hui.friendscircle_v1.helper.FcDBHelper;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.ScreenViewState;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcLocationInfoActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPageMineActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPageOthersActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcReportActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcTopicMainActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.AutoPlayTool;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.FcDialogUtil;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcDoReplyDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.MryRoundButtonDrawable;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * 首页关注页面
 */
public class FcFollowFragment extends CommFcListFragment implements NotificationCenter.NotificationCenterDelegate, FcItemActionClickListener, BaseFcContract.IFcPageFollowedView, FcDoReplyDialog.OnFcDoReplyListener {
    private String TAG = FcFollowFragment.class.getSimpleName();
    private MryEmptyView emptyView;
    private SmartRefreshLayout mSmartRefreshLayout;
    private RecyclerView rvFcList;

    private FcHomeAdapter mAdapter;
    private BaseFcContract.IFcPageFollowedPresenter mPresenter;

    //话题parent
    private FrameLayout rvTopicsParent;
    //话题
    private RecyclerView rvTopics;
    //全部话题
    private View llAllTopics;
    private MryTextView tvAllTopics;
    private PageSelectionAdapter<Object, PageHolder> adapterTopics;


    //视频播放相关
    private int[] coord = new int[2];//点击按钮的位置
    private int[] coordedt = new int[2];//输入框的位置

    private int pageNo = 0;

    //回复的时候点击的item id
    private RespFcListBean replyItemModel;
    private int replyParentPosition = -1;
    private int replyChildPosition = -1;
    private AutoPlayTool autoPlayTool;

    private RecyclerView.OnScrollListener scrollListenerRvFcList;


    @Override
    protected int getLayoutRes() {
        return R.layout.fragment_fc_page_follow;
    }

    @Override
    protected void initView() {
        mSmartRefreshLayout = fragmentView.findViewById(R.id.smartRefreshLayout);
        rvFcList = fragmentView.findViewById(R.id.rv_fc_list);
        rvTopicsParent = fragmentView.findViewById(R.id.rvTopicsParent);
        mSmartRefreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onRefresh(@NonNull final RefreshLayout refreshLayout) {
                pageNo = 0;
                getFcPageList();
            }

            @Override
            public void onLoadMore(@NonNull final RefreshLayout refreshLayout) {
                getFcPageList();
            }
        });

        layoutManager = new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false);
//        rvFcList.addOnScrollListener(scrollListenerRvFcList = new RecyclerView.OnScrollListener() {
//            @Override
//            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
//                super.onScrolled(recyclerView, dx, dy);
//                if (rvTopicsParent.getVisibility() == View.VISIBLE) {
//                    final LinearLayoutManager layoutManager = (LinearLayoutManager) FcFollowFragment.this.layoutManager;
//                    int firstVisibleItem = layoutManager.findFirstVisibleItemPosition();
//                    final int off = recyclerView.computeVerticalScrollOffset();
//                    if (off >= 0) {
//                        if (firstVisibleItem != 1) {
//                            int m = off - AndroidUtilities.dp(55);
//                            if (m >= 0) {
//                                rvTopicsParent.setScrollY(Math.min(m, AndroidUtilities.dp(55f)));
//                            } else {
//                                rvTopicsParent.setScrollY(0);
//                            }
//                        } else {
//                            rvTopicsParent.setScrollY(Math.min(off, AndroidUtilities.dp(55f)));
//                        }
//                    }
//                }
//            }
//        });
        rvFcList.setLayoutManager(layoutManager);
        SpacesItemDecoration decoration = new SpacesItemDecoration(AndroidUtilities.dp(7));
        rvFcList.addItemDecoration(decoration);
        mAdapter = new FcHomeAdapter(new ArrayList<>(), getParentActivity(), getClassGuid(), 3, this);
        mAdapter.setFooterCount(1);
        mAdapter.isShowFollowBtn(false);
        rvFcList.setAdapter(mAdapter);
        rvFcList.addOnScrollListener(rvScrollListener);

        //初始化顶部已关注话题横向列表
        boolean isLight = Theme.getCurrentTheme().isLight();
        rvTopics = fragmentView.findViewById(R.id.rvTopics);
        llAllTopics = fragmentView.findViewById(R.id.llAllTopics);
        tvAllTopics = fragmentView.findViewById(R.id.tvAllTopics);
        rvTopicsParent.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        rvTopicsParent.setVisibility(View.GONE);
        GradientDrawable allTopicsBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{AndroidUtilities.alphaColor(0.9f,
                        Theme.getColor(Theme.key_windowBackgroundWhite)),
                        Theme.getColor(Theme.key_windowBackgroundWhite)});
                allTopicsBg.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        llAllTopics.setBackground(allTopicsBg);
        llAllTopics.setOnClickListener(v -> presentFragment(new FcTopicMainActivity()));
        final float tvAllTopicsWidth = AndroidUtilities.dp(52) + tvAllTopics.getPaint().measureText(tvAllTopics.getText().toString(), 0, tvAllTopics.getText().toString().length());
        rvTopics.setLayoutManager(new LinearLayoutManager(getParentActivity(), RecyclerView.HORIZONTAL, false) {
            @Override
            public boolean supportsPredictiveItemAnimations() {
                return false;
            }
        });
        rvTopics.addItemDecoration(new TopBottomDecoration(AndroidUtilities.dp(15), (int) tvAllTopicsWidth, false));
        rvTopics.addItemDecoration(
                new DefaultItemDecoration()
                        .setDividerColor(0x00000000)
                        .setDividerWidth(AndroidUtilities.dp(7))
        );
        rvTopics.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        adapterTopics = new PageSelectionAdapter<Object, PageHolder>(getParentActivity()) {
            @Override
            protected boolean isEnableForChild(@NonNull PageHolder holder) {
                return false;
            }

            @NonNull
            @Override
            public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
                FrameLayout container = new FrameLayout(getParentActivity());
                MryTextView tv = new MryTextView(getParentActivity());
                tv.setPadding(AndroidUtilities.dp(7), AndroidUtilities.dp(4), AndroidUtilities.dp(7), AndroidUtilities.dp(7));
                tv.setGravity(Gravity.CENTER);
                tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                tv.setSingleLine();
                tv.setTextSize(13);
                container.addView(tv, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));
                RecyclerListView.LayoutParams lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
                container.setLayoutParams(lp);
                return new PageHolder(container, 0);
            }

            @Override
            public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull Object item) {
                final MryTextView tv = (MryTextView) ((ViewGroup) holder.itemView).getChildAt(0);
                MryRoundButtonDrawable topicsBg = new MryRoundButtonDrawable();
                topicsBg.setBgData(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundGray)));
                topicsBg.setIsRadiusAdjustBounds(true);
                topicsBg.setStrokeWidth(0);
                tv.setBackground(topicsBg);
                SpanUtils.with(tv)
                        .append("# ")
                        .setForegroundColor(0xff2ECEFD)
                        .append(item.toString())
                        .setForegroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                        .create();
            }
        };
        adapterTopics.setShowLoadMoreViewEnable(false);
//        rvTopics.setOnItemClickListener((view, position) -> {
//            // TODO: 2021/1/5
//            ToastUtils.show("developing");
//        });
        rvTopics.setAdapter(adapterTopics);
        Object[] ra = new Object[]{
                "致敬最可爱的人",
                "外貌协会交流所",
                "cosplay爱好协会",
                "无聊综合症",
                "有趣的灵魂300斤",
                "跳舞达人聚焦地",
                "开久了才知道的事",
                "不听音乐我会死",
        };
        adapterTopics.setData(new ArrayList<>(Arrays.asList(ra)));

        initEmptyView();
    }

    private void initEmptyView() {
        ViewGroup flContainer = fragmentView.findViewById(R.id.fl_container);
        emptyView = new MryEmptyView(mContext);
        if (Theme.getCurrentTheme().isLight()) {
            emptyView.setBackgroundColor(mContext.getResources().getColor(R.color.color_FFF6F7F9));
        } else {
            emptyView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        }
        emptyView.attach(flContainer);
        emptyView.setEmptyText(LocaleController.getString(R.string.NoFollowedPageDataMessages));
        emptyView.setEmptyResId(R.mipmap.img_empty_default);
        emptyView.setErrorResId(R.mipmap.img_empty_default);
        emptyView.getTextView().setTextColor(mContext.getResources().getColor(R.color.color_FFDBC9B8));
        emptyView.getBtn().setPrimaryRadiusAdjustBoundsFillStyle();
        emptyView.getBtn().setRoundBgGradientColors(new int[]{0xFFB6EAFC, 0xFF36C4FD});
        emptyView.getBtn().setStrokeWidth(0);
        emptyView.getBtn().setPadding(AndroidUtilities.dp(15), AndroidUtilities.dp(5), AndroidUtilities.dp(15), AndroidUtilities.dp(5));
        emptyView.setOnEmptyClickListener(isEmptyButton -> {
            pageNo = 0;
            refreshPageState(true, null);
            getFcPageList();
            return false;
        });
        flContainer.addView(emptyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
    }

    @Override
    protected void initData() {
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.fcFollowStatusUpdate);
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.fcPermissionStatusUpdate);
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.fcIgnoreOrDeleteItem);
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.fcIgnoreUser);
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(UserConfig.selectedAccount).addObserver(this, NotificationCenter.fcDeleteReplyItem);

        mPresenter = new FcPageFollowedPresenter(this);
        getDBCache();
//        if ((fcVersionBean != null && fcVersionBean.isFollowState()) || pageNo == 0) {
        pageNo = 0;
        refreshPageState(true, null);
        getFcPageList();
//        }
    }

    @Override
    public void onVisible() {
        super.onVisible();
        getParentActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        VideoPlayerManager.getInstance().resume();
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                if (rvScrollListener != null) {
                    rvScrollListener.onScrollStateChanged(rvFcList, RecyclerView.SCROLL_STATE_IDLE);
                }
            }
        }, 1000);
    }

    @Override
    public void onInvisible() {
        super.onInvisible();
        if (ScreenViewState.isFullScreen(VideoPlayerManager.getInstance().getmScreenState())) {
            VideoPlayerManager.getInstance().onBackPressed();
        }
        setStopPlayState();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.fcFollowStatusUpdate);
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.fcPermissionStatusUpdate);
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.fcIgnoreOrDeleteItem);
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.fcIgnoreUser);
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.fcDeleteReplyItem);
        VideoPlayerManager.getInstance().release();
        if (rvFcList != null) {
            rvFcList.removeOnScrollListener(scrollListenerRvFcList);
            scrollListenerRvFcList = null;
        }
        if (adapterTopics != null) {
            adapterTopics.destroy();
            adapterTopics = null;
        }
        if (mPresenter != null) {
            mPresenter.unSubscribeTask();
        }
    }

    /**
     * 刷新界面状态  显示loading
     *
     * @param isRefreshing
     * @param errorMsg
     */
    private void refreshPageState(boolean isRefreshing, String errorMsg) {
        if (isRefreshing) {
            emptyView.showLoading();
        } else if (pageNo == 0 && !TextUtils.isEmpty(errorMsg) && mAdapter.getDataList().size() <= mAdapter.getHeaderFooterCount()) {
            emptyView.showError(errorMsg);
        } else if (mAdapter != null && mAdapter.getDataList().size() <= mAdapter.getHeaderFooterCount()) {
            emptyView.showEmpty();
        } else if (emptyView.getCurrentStatus() != MryEmptyView.STATUS_LOAD_SUCCESS) {
            emptyView.showContent();
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        KLog.d("---------通知" + id);
        if (id == NotificationCenter.fcFollowStatusUpdate) {//更新关注状态
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long createBy = (long) args[1];
                boolean isFollow = (Boolean) args[2];
                if (isFollow) {
                    pageNo = 0;
                    getFcPageList();
                } else {
                    int position = -1;
                    if (mAdapter != null) {
                        List<RespFcListBean> dataList = mAdapter.getDataList();
                        for (int i = 0; i < dataList.size(); i++) {
                            RespFcListBean respFcListBean = dataList.get(i);
                            if (respFcListBean != null && respFcListBean.getCreateBy() == createBy) {
                                position = i;
                                break;
                            }
                        }
                    }
                    if (position != -1) {
                        doFollowAfterViewChange(position, isFollow);
                    }
                }
            }
        } else if (id == NotificationCenter.fcPermissionStatusUpdate) {//更新关注状态
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long forumId = (long) args[1];
                int permission = (int) args[2];
                int position = -1;
                if (mAdapter != null) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == forumId) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doSetItemPermissionAfterViewChange(forumId, permission, position);
                }
            }
        } else if (id == NotificationCenter.fcIgnoreOrDeleteItem) {//屏蔽或者删除一条朋友圈
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long forumId = (long) args[1];
                int position = -1;
                if (mAdapter != null && forumId > 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == forumId) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doDeleteItemAfterViewChange(forumId, position);
                }
            }
        } else if (id == NotificationCenter.fcLikeStatusUpdate) {//更新点赞状态
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                FcLikeBean fcLikeBean = (FcLikeBean) args[1];
                boolean isLike = (Boolean) args[2];
                int position = -1;
                if (mAdapter != null && fcLikeBean != null && fcLikeBean.getCommentID() == 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == fcLikeBean.getForumID()) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doLikeAfterViewChange(position, isLike, fcLikeBean);
                }
            }
        } else if (id == NotificationCenter.fcIgnoreUser) {//屏蔽一个人的所有
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                ArrayList<FcIgnoreUserBean> ignores = (ArrayList<FcIgnoreUserBean>) args[1];
                int position = -1;
                if (mAdapter != null && ignores != null && ignores.size() > 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getCreateBy() == ignores.get(0).getUserID()) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doSetIgnoreUserAfterViewChange(true, ignores);
                }
            }
        } else if (id == NotificationCenter.fcReplyItem) {//新增评论
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                FcReplyBean data = (FcReplyBean) args[1];
                int position = -1;
                if (mAdapter != null && data != null) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == data.getForumID()) {
                            position = i;
                            break;
                        }
                    }
                }
                if (position != -1) {
                    doReplySuccAfterViewChange(data, position);
                }
            }
        } else if (id == NotificationCenter.fcDeleteReplyItem) {//删除评论
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long forumId = (long) args[1];
                long commentId = (long) args[2];
                int parentPosition = -1;
                int childPosition = -1;
                if (mAdapter != null && forumId > 0 && commentId > 0) {
                    List<RespFcListBean> dataList = mAdapter.getDataList();
                    for (int i = 0; i < dataList.size(); i++) {
                        RespFcListBean respFcListBean = dataList.get(i);
                        if (respFcListBean != null && respFcListBean.getForumID() == forumId) {
                            parentPosition = i;
                            ArrayList<FcReplyBean> comments = respFcListBean.getComments();
                            for (int i1 = 0; i1 < comments.size(); i1++) {
                                FcReplyBean replyBean = comments.get(i1);
                                if (replyBean != null && replyBean.getCommentID() == commentId) {
                                    childPosition = i1;
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
                if (parentPosition != -1 && childPosition != -1) {
                    doDeleteReplySuccAfterViewChange(forumId, commentId, parentPosition, childPosition);
                }
            }
        }
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    /**
     * 获取列表数据
     */
    public void getFcPageList() {
        long paForumID = pageNo == 0 ? 0 : mAdapter.getEndListId();
        mPresenter.getFcList(HttpConstant.HTTP_REQUEST_PAGE_SIZE, paForumID);
    }

    /**
     * 缓存获取数据
     */
    private void getDBCache() {
        ArrayList<FollowedFcListBean> queryAll = FcDBHelper.getInstance().getQueryByOrder(FollowedFcListBean.class);
        ArrayList<RespFcListBean> tempList = new ArrayList<>();
        for (FollowedFcListBean followedFcListBean : queryAll) {
            if (followedFcListBean != null) {
                tempList.add(followedFcListBean);
            }
        }
        setData(tempList);
    }

    @Override
    public void getFcListSucc(ArrayList<RespFcListBean> data) {
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        if (pageNo == 0) {
            refreshDotStatus(2);
            FcDBHelper.getInstance().deleteAll(FollowedFcListBean.class);
        }

        if (data != null) {
            ArrayList<FollowedFcListBean> tempInsertList = new ArrayList<>();
            for (RespFcListBean respFcListBean : data) {
                tempInsertList.add(new FollowedFcListBean(respFcListBean));
            }
            FcDBHelper.getInstance().insertAll(tempInsertList);
        }
        setData(data);

    }

    @Override
    public void getFcListFailed(String msg) {
        if (pageNo == 0) {
            getDBCache();
        }
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        FcToastUtils.show(LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail));
        refreshPageState(false, msg);
    }

    private void setData(ArrayList<RespFcListBean> mFclistBeanList) {
        if (pageNo == 0) { //首页
            if (mFclistBeanList == null || mFclistBeanList.size() == 0) {//没有数据 显示空白页
                mSmartRefreshLayout.setEnableLoadMore(false);
                mAdapter.refresh(new ArrayList<>());
            } else {
                if (mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                    mSmartRefreshLayout.setEnableLoadMore(false);
                    mFclistBeanList.add(new RespFcListBean());//没有更多数据就尾部添加一个footer
                } else {
                    mSmartRefreshLayout.setEnableLoadMore(true);
                }
                mAdapter.refresh(mFclistBeanList);
                pageNo++;
            }
            if (autoPlayTool != null) {
                autoPlayTool.onRefreshDeactivate();
            }
            refreshPageState(false, null);
        } else {
            if (mFclistBeanList == null || mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                mFclistBeanList.add(new RespFcListBean());
                mSmartRefreshLayout.setEnableLoadMore(false);
            }
            mAdapter.loadMore(mFclistBeanList);
            refreshPageState(false, null);
            if (mFclistBeanList.size() > 0) {
                pageNo++;
            }
        }
    }

    @Override
    public void onAction(View view, int index, int position, Object object) {
        if (index == FcHomeAdapter.Index_click_avatar) {//点击头像或名字
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (model.getCreateBy() == getUserConfig().getCurrentUser().id) {
                    onPresentFragment(new FcPageMineActivity());
                } else {
                    onPresentFragment(new FcPageOthersActivity(model.getCreatorUser()));
                }
            }
        } else if (index == FcHomeAdapter.Index_click_follow) {//点击关注
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                doFollow(position, model);
            }
        } else if (index == FcHomeAdapter.Index_click_pop_cancel_follow) {//取消关注
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                boolean isFemale = false;
                if (model.getCreatorUser() != null) {
                    FcUserInfoBean creatorUser = model.getCreatorUser();
                    if (creatorUser.getSex() == 2) {
                        isFemale = true;
                    }
                }
                FcDialogUtil.chooseCancelFollowedDialog(this, isFemale, dialog -> {
                    doCancelFollowed(position, model);
                }, null);
            }
        } else if (index == FcHomeAdapter.Index_click_pop_public) {//设为公开
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                setFcItemPermission(model, 1, position);
            }
        } else if (index == FcHomeAdapter.Index_click_pop_private) {//设为私密
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                setFcItemPermission(model, 2, position);
            }
        } else if (index == FcHomeAdapter.Index_click_pop_delete) {//删除动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.chooseIsDeleteMineItemDialog(this, dialog -> {
                    doDeleteItem(position, model);
                }, null);
            }
        } else if (index == FcHomeAdapter.Index_click_pop_shield_item) {//隐藏此条动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.chooseIsSetOtherFcItemPrivacyDialog(this, dialog -> {
                    doIgnoreItem(position, model);
                }, null);
            }
        } else if (index == FcHomeAdapter.Index_click_pop_shield_user) {//隐藏用户所有动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.choosePrivacyAllFcDialog(this, dialog -> {
                    ArrayList<FcIgnoreUserBean> list = new ArrayList<>();
                    list.add(new FcIgnoreUserBean(model.getCreateBy(), 2));
                    doAddIgnoreUser(list);
                }, null);
            }
        } else if (index == FcHomeAdapter.Index_click_pop_report) {//举报
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                presentFragment(new FcReportActivity(model.getForumID()));
            }
        } else if (index == FcHomeAdapter.Index_download_photo || index == FcHomeAdapter.Index_download_video) {//下载图片或视频
            if (object instanceof String) {
                String path = (String) object;
                downloadFileToLocal(path);
            }
        } else if (index == FcHomeAdapter.Index_click_like) {//点赞
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (model.isHasThumb()) {
                    doCancelLikeFc(position, model);
                } else {
                    doLike(position, model);
                }
            }
        } else if (index == FcHomeAdapter.Index_click_reply) {//跳转详情页回复
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
//                presentFragment(new FriendsCircleDetailActivity(model.getForumID(), model.getCreateBy()));
            }
        } else if (index == FcHomeAdapter.Index_click_location) {//跳转定位信息
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (!TextUtils.isEmpty(model.getLocationName()) && model.getLongitude() != 0.0d && model.getLatitude() != 0.0d) {
                    FcLocationInfoBean fcLocationInfoBean = new FcLocationInfoBean(model.getLongitude(), model.getLatitude(),
                            model.getLocationName(), model.getLocationAddress(), model.getLocationCity());
                    FcLocationInfoActivity locationInfoActivity = new FcLocationInfoActivity(fcLocationInfoBean);
                    presentFragment(locationInfoActivity);
                }
            }
        }
    }

    @Override
    public void onPresentFragment(BaseFragment baseFragment) {
        setStopPlayState();
        if (baseFragment != null) {
            presentFragment(baseFragment);
        }
    }

    @Override
    public void onReplyClick(View v, String receiver, RespFcListBean model, int itemPosition, int replyPosition, boolean isLongClick) {
        if (isLongClick) {//删除评论
            showDeleteBottomSheet(model, itemPosition, replyPosition);
        } else {//回复
            if (itemPosition < mAdapter.getItemCount()) {
                replyItemModel = mAdapter.get(itemPosition);
            }
            replyParentPosition = itemPosition;
            replyChildPosition = replyPosition;
            showReplyFcDialog(receiver, model.getForumID(), model.getCreateBy(), model.isRecommend(), replyChildPosition == -1, model.isRecommend(), model.getRequiredVipLevel());
        }
    }

    @Override
    public void onInputReplyContent(String content, ArrayList<FCEntitysRequest> atUserBeanList) {
        if (TextUtils.isEmpty(content)) {
            FcToastUtils.show(LocaleController.getString("fc_tips_input_empty_comment", R.string.fc_tips_input_empty_comment));
            return;
        }
        if (replyItemModel == null) {
            return;
        }
        long forumID = replyItemModel.getForumID();//帖子主键
        long forumUser = replyItemModel.getCreateBy();//发帖人id
        long supID = 0;//上级(回复)id
        long supUser = 0;//上级(回复)用户id
        long replayID = 0;//评论或回复对象(帖子，评论，回复)id
        long replayUID = 0;//评论或回复对象(帖子，评论，回复)用户id

        //需判断
        if (replyChildPosition == -1) {//一级评论
            replayID = forumID;
            replayUID = forumUser;
        } else {//二级回复
            ArrayList<FcReplyBean> comments = replyItemModel.getComments();
            if (comments != null && replyChildPosition < comments.size()) {
                FcReplyBean fcReplyBean = comments.get(replyChildPosition);
                if (fcReplyBean.getReplayID() == forumID) {//二级回复
                    replayID = fcReplyBean.getCommentID();
                    replayUID = fcReplyBean.getCreateBy();
                    supID = fcReplyBean.getCommentID();
                    supUser = fcReplyBean.getCreateBy();
                } else {//三级回复
                    replayID = fcReplyBean.getCommentID();
                    replayUID = fcReplyBean.getCreateBy();
                    supID = fcReplyBean.getSupID();
                    supUser = fcReplyBean.getSupUser();
                }

            }
        }
        RequestReplyFcBean mRequestReplyFcBean = new RequestReplyFcBean(forumID, forumUser, replayID, replayUID, supID, supUser, content, replyItemModel.getRequiredVipLevel());
        doReplyFc(mRequestReplyFcBean, replyParentPosition);
    }

    RecyclerView.OnScrollListener rvScrollListener = new RecyclerView.OnScrollListener() {
        boolean isScroll = false;

        @Override
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            super.onScrolled(recyclerView, dx, dy);
            if (autoPlayTool != null && isScroll) {
                autoPlayTool.onScrolledAndDeactivate();
            }
        }

        @Override
        public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
            super.onScrollStateChanged(recyclerView, newState);
            isScroll = newState != RecyclerView.SCROLL_STATE_IDLE;
            if (newState == RecyclerView.SCROLL_STATE_IDLE && (mSmartRefreshLayout.getState() == RefreshState.None || mSmartRefreshLayout.getState() == RefreshState.RefreshFinish)) {
                // DES: 找出当前可视Item位置
//                whetherPlay();
                isActivePlayer(recyclerView);
            }
        }
    };

    /**
     * 是否播放视频
     *
     * @param recyclerView
     */
    private void isActivePlayer(RecyclerView recyclerView) {
        if (autoPlayTool == null) {
            autoPlayTool = new AutoPlayTool(80, 1);
        }
        if (recyclerView != null) {
            autoPlayTool.onActiveWhenNoScrolling(recyclerView);
        }
    }

    private void setStopPlayState() {
//        VideoPlayerManager.getInstance().stop();
        if (autoPlayTool != null) {
            autoPlayTool.onDeactivate();
        }
    }

    @Override
    protected void doFollowAfterViewChange(int position, boolean isFollow) {
        long createBy = mAdapter.get(position).getCreateBy();
        if (mAdapter.getItemCount() > 0) {
//            int startIndex = mAdapter.getHeaderCount();
//            for (int j = startIndex; j < mAdapter.getCount(); j++) {
//                if (mAdapter.get(j).getCreateBy() == createBy) {
//                    mAdapter.getDataList().get(j).setHasFollow(isFollow);
//                    View viewByPosition = layoutManager.findViewByPosition(j);
//                    if (viewByPosition != null) {
//                        MryTextView btnFollow = (MryTextView) viewByPosition.findViewById(R.id.btn_follow);
//                        if (btnFollow != null && btnFollow.getVisibility() == View.VISIBLE) {
//                            btnFollow.setText(isFollow ? "已关注" : "关注");
//                            btnFollow.setSelected(!isFollow);
//                        }
//                    }
//                }
//            }
            mAdapter.removeItemByUserID(createBy);
            refreshPageState(false, null);
        }
        //更新数据库
//        updateLocalFollowStatus(FollowedFcListBean.class, createBy, isFollow);
        deleteLocalItemByUserId(FollowedFcListBean.class, createBy);
    }

    @Override
    protected void doSetItemPermissionAfterViewChange(long forumId, int permission, int position) {
        mAdapter.get(position).setPermission(permission);
        //更新数据库
        updateLocalItemPermissionStatus(FollowedFcListBean.class, forumId, permission);
    }

    @Override
    protected void doLikeAfterViewChange(int position, boolean isLike, FcLikeBean data) {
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
            RespFcListBean model = mAdapter.get(position);
            mAdapter.get(position).setHasThumb(isLike);
            if (isLike) {
                mAdapter.get(position).setThumbUp(model.getThumbUp() + 1);
            } else {
                //数量减一
                mAdapter.get(position).setThumbUp(mAdapter.get(position).getThumbUp() - 1);
            }
            //更新界面
            if (btnLike != null) {
                btnLike.setText(model.getThumbUp() > 0 ? String.valueOf(model.getThumbUp()) : "0");
                btnLike.setSelected(isLike);
            }
            //更新数据库
            updateLocalItemLikeStatus(FollowedFcListBean.class, model.getForumID(), isLike, model.getThumbUp());
        }
    }

    @Override
    protected void doDeleteItemAfterViewChange(long forumId, int position) {
        mAdapter.getDataList().remove(position);
        mAdapter.notifyItemRemoved(position);
        mAdapter.notifyItemRangeChanged(position, mAdapter.getItemCount());
        refreshPageState(false, null);
        //更新数据库
        deleteLocalItemById(FollowedFcListBean.class, forumId);
    }

    @Override
    protected void doIgnoreItemAfterViewChange(long forumId, int position) {
        mAdapter.getDataList().remove(position);
        mAdapter.notifyItemRemoved(position);
        mAdapter.notifyItemRangeChanged(position, mAdapter.getItemCount());
        refreshPageState(false, null);
        //更新数据库
        deleteLocalItemById(FollowedFcListBean.class, forumId);
    }

    @Override
    protected void doSetIgnoreUserAfterViewChange(boolean isIgnore, ArrayList<FcIgnoreUserBean> ignores) {
        if (isIgnore && ignores != null && ignores.size() > 0) {
            FcIgnoreUserBean ignoreUserBean = ignores.get(0);
            if (ignoreUserBean != null) {
                mAdapter.removeItemByUserID(ignoreUserBean.getUserID());
            }
            refreshPageState(false, null);
            //更新数据库
            deleteLocalItemByUserId(FollowedFcListBean.class, ignores.get(0).getUserID());
        }
    }

    @Override
    protected void doReplySuccAfterViewChange(FcReplyBean data, int replyParentPosition) {
        ArrayList<FcReplyBean> morelist = new ArrayList<>();
        morelist.add(data);
        RespFcListBean respFcListBean = mAdapter.get(replyParentPosition);
        if (respFcListBean != null) {
            //更新缓存
            ArrayList<FcReplyBean> comments = respFcListBean.getComments();
            if (comments == null || comments.size() == 0) {
                respFcListBean.setComments(morelist);
            } else {
                comments.addAll(morelist);
            }
            respFcListBean.setCommentCount(respFcListBean.getCommentCount() + 1);
            //更新列表
            View viewByPosition = layoutManager.findViewByPosition(replyParentPosition);
            if (viewByPosition != null) {
                MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                if (btnReply != null) {
                    btnReply.setText(respFcListBean.getCommentCount() > 0 ? String.valueOf(respFcListBean.getCommentCount()) : "0");
                }

                RecyclerView rvReply = (RecyclerView) viewByPosition.findViewById(R.id.rv_fc_comm_reply);
                if (rvReply != null) {
                    FcHomeItemReplyAdapter adapter = (FcHomeItemReplyAdapter) rvReply.getAdapter();
                    if (adapter != null && adapter.getItemCount() > 0) {
                        adapter.loadMore(morelist);
                    } else {
                        mAdapter.notifyItemChanged(replyParentPosition);
                    }
                }
            }
        }
        //更新数据库
        updateLocalReplyStatus(FollowedFcListBean.class, data.getForumID(), data);
    }

    @Override
    public void doDeleteReplySuccAfterViewChange(long forumId, long commentId, int parentPosition, int childPosition) {
        RespFcListBean respFcListBean = mAdapter.get(parentPosition);
        if (respFcListBean != null) {
            //更新列表
            View viewByPosition = layoutManager.findViewByPosition(parentPosition);
            if (viewByPosition != null) {
                RecyclerView rvReply = (RecyclerView) viewByPosition.findViewById(R.id.rv_fc_comm_reply);
                if (rvReply != null && childPosition != -1) {
                    FcHomeItemReplyAdapter adapter = (FcHomeItemReplyAdapter) rvReply.getAdapter();
                    if (adapter != null && adapter.getDataList() != null && childPosition < adapter.getDataList().size()) {
                        FcReplyBean fcReplyBean = adapter.getDataList().get(childPosition);
                        ArrayList<FcReplyBean> temp = new ArrayList<>(adapter.getDataList());
                        Iterator<FcReplyBean> iterator = temp.iterator();
                        while (iterator.hasNext()) {
                            FcReplyBean next = iterator.next();
                            if (next != null && (next.getCommentID() == fcReplyBean.getCommentID() || next.getSupID() == fcReplyBean.getCommentID())) {
                                iterator.remove();
                            }
                        }
                        adapter.refresh(temp);
                        //更新缓存
                        respFcListBean.setCommentCount(temp.size());
                        respFcListBean.getComments().clear();
                        respFcListBean.getComments().addAll(temp);
                    }
                }

                MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                if (btnReply != null) {
                    btnReply.setText(respFcListBean.getCommentCount() > 0 ? String.valueOf(respFcListBean.getCommentCount()) : "0");
                }
            }

            //更新数据库
            if (respFcListBean != null) {
                int commentCount = respFcListBean.getCommentCount();
                deleteLocalReply(FollowedFcListBean.class, forumId, commentId, commentCount);
            }
        }
    }

    @Override
    public void onError(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail) : msg);
    }
}