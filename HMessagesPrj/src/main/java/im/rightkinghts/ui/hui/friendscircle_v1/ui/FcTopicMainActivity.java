package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.annotation.SuppressLint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.HttpConstant;
import com.bjz.comm.net.base.DataListener;
import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcMediaResponseBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.bean.RespFcUserStatisticsBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcPageMinePresenter;
import com.bjz.comm.net.utils.AppPreferenceUtil;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.gson.Gson;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.javaBean.fc.FcLocationInfoBean;
import im.rightkinghts.javaBean.fc.PublishFcBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcHomeItemReplyAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.UserFcListAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcListActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.decoration.SpacesItemDecoration;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.ScreenViewState;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.AutoPlayTool;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.FcDialogUtil;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryEmptyView;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2021/1/5 14:46
 * @last-modify-date: 2021/1/5 14:46
 * @description: 话题主页
 */
public class FcTopicMainActivity extends CommFcListActivity implements NotificationCenter.NotificationCenterDelegate, FcItemActionClickListener, BaseFcContract.IFcPageMineView {
    private String TAG = FcTopicMainActivity.class.getSimpleName();
    private SmartRefreshLayout refreshLayout;
    private AppBarLayout appBarLayout;
    private ImageView ivBack, ivCamera, ivActionBarBg;
    private MryTextView tvTopicName, tvScanCount, tvTopicDes;
    private MryRoundButton btnFollow;
    private FrameLayout rvContainer;
    private RecyclerListView rv;
    private MryEmptyView emptyView;

    private FcPageMinePresenter mPresenter;
    private UserFcListAdapter mAdapter;
    private int pageNo = 0;

    //回复的时候点击的item id
    private RespFcListBean replyItemModel;
    private int replyParentPosition = -1;
    private int replyChildPosition = -1;
    private AutoPlayTool autoPlayTool;


    @Override
    protected int getLayoutRes() {
        return R.layout.activity_fc_topic_main;
    }

    @Override
    protected void initView() {
        actionBar.setAddToContainer(false);
        refreshLayout = fragmentView.findViewById(R.id.refreshLayout);
        appBarLayout = fragmentView.findViewById(R.id.appBarLayout);
        CollapsingToolbarLayout collapsingToolbarLayout = fragmentView.findViewById(R.id.collapsingToolbarLayout);
        ivBack = fragmentView.findViewById(R.id.ivBack);
        ivCamera = fragmentView.findViewById(R.id.ivCamera);
        FrameLayout actionBarContainer = fragmentView.findViewById(R.id.actionBarContainer);
        ivActionBarBg = fragmentView.findViewById(R.id.ivActionBarBg);
        tvTopicName = fragmentView.findViewById(R.id.tvTopicName);
        tvScanCount = fragmentView.findViewById(R.id.tvScanCount);
        tvTopicDes = fragmentView.findViewById(R.id.tvTopicDes);
        btnFollow = fragmentView.findViewById(R.id.btnFollow);
        rvContainer = fragmentView.findViewById(R.id.rvContainer);
        rv = fragmentView.findViewById(R.id.rv);
        appBarLayout.addOnOffsetChangedListener((appBarLayout, i) -> {
            final float offset = (float) Math.abs(i) / (float) appBarLayout.getTotalScrollRange();
            if (offset <= 0) {
                actionBarContainer.setBackgroundColor(0);
                ivBack.clearColorFilter();
                ivCamera.clearColorFilter();
            }
            //折叠状态
            else if (offset >= 1f) {
                actionBarContainer.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
                ivBack.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.MULTIPLY));
                ivCamera.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_actionBarDefaultIcon), PorterDuff.Mode.MULTIPLY));
            } else {
                actionBarContainer.setBackgroundColor(AndroidUtilities.alphaColor(offset, Theme.getColor(Theme.key_actionBarDefault)));
                ivBack.setColorFilter(new PorterDuffColorFilter(AndroidUtilities.alphaColor(offset, Theme.getColor(Theme.key_actionBarDefaultIcon)), PorterDuff.Mode.MULTIPLY));
                ivCamera.setColorFilter(new PorterDuffColorFilter(AndroidUtilities.alphaColor(offset, Theme.getColor(Theme.key_actionBarDefaultIcon)), PorterDuff.Mode.MULTIPLY));
            }
        });
        collapsingToolbarLayout.setMinimumHeight(AndroidUtilities.statusBarHeight + ActionBar.getCurrentActionBarHeight());
        actionBarContainer.setPadding(0, AndroidUtilities.statusBarHeight, 0, 0);
        ivBack.setBackground(Theme.createSimpleSelectorCircleDrawable(AndroidUtilities.dp(42), 0, Theme.getColor(Theme.key_actionBarDefaultSelector)));
        ivBack.setOnClickListener(v -> {
            finishFragment();
        });
        ivCamera.setBackground(Theme.createSimpleSelectorCircleDrawable(AndroidUtilities.dp(42), 0, Theme.getColor(Theme.key_actionBarDefaultSelector)));
        ivCamera.setOnClickListener(v -> {
            // TODO: 2021/1/5
        });
        btnFollow.setPrimaryRadiusAdjustBoundsFillStyle();
        btnFollow.setBackgroundColor(0xff2ECEFD);

        refreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onRefresh(@NonNull final RefreshLayout refreshLayout) {
                loadFcBaseInfo();
                pageNo = 0;
                getFcPageList();
            }

            @Override
            public void onLoadMore(@NonNull final RefreshLayout refreshLayout) {
                getFcPageList();
            }
        });
        rv.addItemDecoration(new SpacesItemDecoration(AndroidUtilities.dp(7)));
        rv.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        mAdapter = new UserFcListAdapter(new ArrayList<>(), getParentActivity(), getClassGuid(), this);
        mAdapter.setFooterCount(1);
        rv.setAdapter(mAdapter);
        emptyView = new MryEmptyView(getParentActivity());
        emptyView.attach(rvContainer);
        emptyView.showLoading();
    }

    @Override
    public void onResume() {
        super.onResume();
        getParentActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        VideoPlayerManager.getInstance().resume();
        AndroidUtilities.runOnUIThread(() -> {
            if (rvScrollListener != null) {
                rvScrollListener.onScrollStateChanged(rv, RecyclerView.SCROLL_STATE_IDLE);
            }
        }, 1000);
    }

    @Override
    public void onPause() {
        if (ScreenViewState.isFullScreen(VideoPlayerManager.getInstance().getmScreenState())) {
            VideoPlayerManager.getInstance().onBackPressed();
        }
        setStopPlayState();
        super.onPause();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcFollowStatusUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcPermissionStatusUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcIgnoreOrDeleteItem);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcIgnoreUser);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcDeleteReplyItem);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.fcPublishSuccess);
        VideoPlayerManager.getInstance().release();
        if (mPresenter != null) {
            mPresenter.unSubscribeTask();
        }
    }

    @Override
    protected void initData() {
        //用户信息
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcFollowStatusUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcPermissionStatusUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcIgnoreOrDeleteItem);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcLikeStatusUpdate);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcIgnoreUser);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcReplyItem);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcDeleteReplyItem);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.fcPublishSuccess);

        mPresenter = new FcPageMinePresenter(this);
        //加载背景图
        loadFcBackground(getUserConfig().getClientUserId());
        //加载用户信息
        loadUserInfo();
        //获取朋友圈基本信息（关注,点赞,粉丝...）
        loadFcBaseInfo();
        //获取列表
        getFcPageList();
    }

    /**
     * 加载用户信息
     */
    private void loadUserInfo() {
        if (getUserConfig() != null && getUserConfig().getClientUserId() != -1) {
        }
    }

    @Override
    protected void setFcBackground(String path) {
        super.setFcBackground(path);
//        if (!TextUtils.isEmpty(path) && ivFcBg != null) {
//            GlideUtils.getInstance().load(path, mContext, ivFcBg, R.drawable.shape_fc_default_pic_bg);
//        }
    }

    /**
     * 获取朋友圈基本信息（关注）
     */
    private void loadFcBaseInfo() {
        mPresenter.getActionCount(getUserConfig().getClientUserId());
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void getActionCountSucc(RespFcUserStatisticsBean data) {
        if (data != null) {
        }
    }

    /**
     * 加载列表
     */
    private void getFcPageList() {
        long forumId = pageNo == 0 ? 0 : mAdapter.getEndListId();
        mPresenter.getFCList(HttpConstant.HTTP_REQUEST_PAGE_SIZE, forumId);
    }

    @Override
    public void getFCListSucc(ArrayList<RespFcListBean> data) {
        refreshLayout.finishRefresh();
        refreshLayout.finishLoadMore();
        setData(data);
    }

    @Override
    public void getFCListFailed(String msg) {
        refreshLayout.finishRefresh();
        refreshLayout.finishLoadMore();
        FcToastUtils.show(LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail));
    }

    /**
     * 组装数据
     *
     * @param mFclistBeanList
     */
    private void setData(ArrayList<RespFcListBean> mFclistBeanList) {
        if (pageNo == 0) { //首页
            if (mFclistBeanList == null || mFclistBeanList.size() == 0) {//没有数据 显示空白页
                refreshLayout.setEnableLoadMore(false);
                mAdapter.refresh(new ArrayList<>());
            } else {
                if (mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                    refreshLayout.setEnableLoadMore(false);
                    mFclistBeanList.add(new RespFcListBean());//没有更多数据就尾部添加一个footer
                } else {
                    refreshLayout.setEnableLoadMore(true);
                }
//                ArrayList<RespFcListBean> temp = new ArrayList<>(mFclistBeanList);
//                mFclistBeanList.clear();
//                mFclistBeanList.add(new RespFcListBean());//头部添加一个header
//                mFclistBeanList.addAll(temp);
                mAdapter.refresh(mFclistBeanList);
                pageNo++;
            }
            if (autoPlayTool != null) {
                autoPlayTool.onRefreshDeactivate();
            }
            refreshPageState();
        } else {
            if (mFclistBeanList == null || mFclistBeanList.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                mFclistBeanList.add(new RespFcListBean());
                refreshLayout.setEnableLoadMore(false);
            }
            mAdapter.loadMore(mFclistBeanList);
            refreshPageState();
            if (mFclistBeanList.size() > 0) {
                pageNo++;
            }
        }
    }

    /**
     * 刷新界面状态  显示loading
     */
    private void refreshPageState() {
//        if (isRefreshing) {
//            emptyView.showLoading();
//        } else if (pageNo == 0 && !TextUtils.isEmpty(errorMsg) && mAdapter.getDataList().size() <= mAdapter.getHeaderFooterCount()) {
//            emptyView.showError(errorMsg);
//        } else
        if (mAdapter != null && mAdapter.getDataList().size() <= mAdapter.getHeaderFooterCount()) {
            emptyView.showEmpty();
        } else {
            emptyView.showContent();
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFullInfoDidLoad) {//获取完整用户信息
            if (args != null && args.length >= 2 && args[1] instanceof TLRPC.UserFull) {
                Integer uid = (Integer) args[0];
                if (uid == UserConfig.getInstance(currentAccount).getClientUserId()) {
                    TLRPC.UserFull userInfo = (TLRPC.UserFull) args[1];
                    if (userInfo instanceof TLRPCContacts.CL_userFull_v1) {
                    }
                }
            }
        } else if (id == NotificationCenter.fcFollowStatusUpdate) {//更新关注状态
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                long createBy = (long) args[1];
                boolean isFollow = (Boolean) args[2];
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
                            //todo 删除回复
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
        } else if (id == NotificationCenter.fcPublishSuccess) {//发布一条朋友圈
            String tag = (String) args[0];
            if (!TextUtils.equals(TAG, tag)) {
                RespFcListBean respFcListBean = (RespFcListBean) args[1];
                if (respFcListBean != null) {
                    doAfterPublishSuccess(respFcListBean);
                }
            }
        }

    }

    /**
     * 重新设置朋友圈背景图
     *
     * @param photosPath
     */
    @Override
    protected void didSelectOnePhoto(String photosPath) {
        super.didSelectOnePhoto(photosPath);
        if (!TextUtils.isEmpty(photosPath)) {
            uploadFile(photosPath, new DataListener<BResponse<FcMediaResponseBean>>() {
                @Override
                public void onResponse(BResponse<FcMediaResponseBean> result) {
                    if (result != null && result.Data != null) {
                        String name = result.Data.getName();
                        if (!TextUtils.isEmpty(name)) {
                            mPresenter.setFcBackground(name);
                        }
                    }
                }

                @Override
                public void onError(Throwable throwable) {
                    FcToastUtils.show("设置失败");
                }
            });
        }
    }

    @Override
    public void setFcBackgroundSucc(String servicePath, String msg) {
//        if (!TextUtils.isEmpty(servicePath) && ivFcBg != null) {
//            saveFcBackground(HttpUtils.getInstance().getDownloadFileUrl() + servicePath);
//            GlideUtils.getInstance().load(HttpUtils.getInstance().getDownloadFileUrl() + servicePath, mContext, ivFcBg, R.drawable.shape_fc_default_pic_bg);
//        } else {
//            FcToastUtils.show("设置失败");
//        }
    }

    @Override
    public void setFcBackgroundFailed(String msg) {
        FcToastUtils.show(msg);
    }

    @Override
    public void onAction(View view, int index, int position, Object object) {
        if (index == UserFcListAdapter.Index_click_avatar) {//点击头像或名字
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (model.getCreateBy() == getUserConfig().getCurrentUser().id) {
                    onPresentFragment(new FcPageMineActivity());
                } else {
                    onPresentFragment(new FcPageOthersActivity(model.getCreatorUser()));
                }
            }
        } else if (index == UserFcListAdapter.Index_click_follow) {//点击关注
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                doFollow(position, model);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_cancel_follow) {//取消关注
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                doCancelFollowed(position, model);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_public) {//设为公开
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                setFcItemPermission(model, 1, position);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_private) {//设为私密
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                setFcItemPermission(model, 2, position);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_delete) {//删除动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.chooseIsDeleteMineItemDialog(this, dialog -> {
                    doDeleteItem(position, model);
                }, null);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_shield_item) {//隐藏此条动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.chooseIsSetOtherFcItemPrivacyDialog(this, dialog -> {
                    doIgnoreItem(position, model);
                }, null);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_shield_user) {//隐藏用户所有动态
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                FcDialogUtil.choosePrivacyAllFcDialog(this, dialog -> {
                    ArrayList<FcIgnoreUserBean> list = new ArrayList<>();
                    list.add(new FcIgnoreUserBean(model.getCreateBy(), 2));
                    doAddIgnoreUser(list);
                }, null);
            }
        } else if (index == UserFcListAdapter.Index_click_pop_report) {//举报
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                presentFragment(new FcReportActivity(model.getForumID()));
            }
        } else if (index == UserFcListAdapter.Index_download_photo || index == UserFcListAdapter.Index_download_video) {//下载图片或视频
            if (object instanceof String) {
                String path = (String) object;
                downloadFileToLocal(path);
            }
        } else if (index == UserFcListAdapter.Index_click_like) {//点赞
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (model.isHasThumb()) {
                    doCancelLikeFc(model.getForumID(), model.getCreateBy(), -1, -1, position);
                } else {
                    doLike(model.getForumID(), model.getCreateBy(), -1, -1, position);
                }
            }
        } else if (index == UserFcListAdapter.Index_click_reply) {//跳转详情页回复
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
//                presentFragment(new FriendsCircleDetailActivity(model.getForumID(), model.getCreateBy()));
            }
        } else if (index == UserFcListAdapter.Index_click_location) {//跳转定位信息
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
    public void onReplyClick(View v, String receiver, RespFcListBean model, int itemPosition, int replyPosition, boolean isLongClick) {
        if (isLongClick) {//删除评论
            showDeleteBottomSheet(model, itemPosition, replyPosition);
        } else {//回复
            if (itemPosition < mAdapter.getItemCount()) {
                replyItemModel = mAdapter.get(itemPosition);
            }
            replyParentPosition = itemPosition;
            replyChildPosition = replyPosition;
            showReplyFcDialog(receiver, replyItemModel.getForumID(), model.getCreateBy(), false, replyChildPosition == -1, model.isRecommend(), model.getRequiredVipLevel());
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

    public void doAfterPublishSuccess(RespFcListBean mResponseFcPublishBackBean) {
        KLog.d("----------mResponseFcPublishBackBean" + mResponseFcPublishBackBean);
        //更新界面
        if (mAdapter != null && mAdapter.getDataList().size() > 0) {
            mAdapter.getDataList().add(0, mResponseFcPublishBackBean);
            mAdapter.notifyItemInserted(0);
            mAdapter.notifyItemRangeChanged(0, mAdapter.getCount());
        } else {//第一条朋友圈
            ArrayList<RespFcListBean> dataList = new ArrayList<>();
            dataList.add(mResponseFcPublishBackBean);
            dataList.add(new RespFcListBean());//添加footer
            mAdapter.refresh(dataList);
        }
        refreshPageState();
        rv.scrollToPosition(0);
    }

    @Override
    protected void doFollowAfterViewChange(int position, boolean isFollow) {
        long createBy = mAdapter.get(position).getCreateBy();
        if (mAdapter.getItemCount() > 0) {
            int startIndex = mAdapter.getHeaderCount();
            for (int j = startIndex; j < mAdapter.getCount(); j++) {
                if (mAdapter.get(j).getCreateBy() == createBy) {
                    mAdapter.getDataList().get(j).setHasFollow(isFollow);
                    View viewByPosition = layoutManager.findViewByPosition(j);
                    if (viewByPosition != null) {
                        MryTextView btnFollow = (MryTextView) viewByPosition.findViewById(R.id.btn_follow);
                        if (btnFollow != null && btnFollow.getVisibility() == View.VISIBLE) {
                            btnFollow.setText(isFollow ? "已关注" : "关注");
                            btnFollow.setSelected(isFollow);
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void doSetItemPermissionAfterViewChange(long forumId, int permission, int position) {
        mAdapter.get(position).setPermission(permission);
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
        }
    }

    @Override
    protected void doDeleteItemAfterViewChange(long forumId, int position) {
        mAdapter.getDataList().remove(position);
        mAdapter.notifyItemRemoved(position);
        mAdapter.notifyItemRangeChanged(position, mAdapter.getItemCount());
        refreshPageState();
    }

    @Override
    protected void doIgnoreItemAfterViewChange(long forumId, int position) {
        mAdapter.getDataList().remove(position);
        mAdapter.notifyItemRemoved(position);
        mAdapter.notifyItemRangeChanged(position, mAdapter.getItemCount());
        refreshPageState();
    }

    @Override
    protected void doSetIgnoreUserAfterViewChange(boolean isIgnore, ArrayList<FcIgnoreUserBean> ignores) {
        if (isIgnore && ignores != null && ignores.size() > 0) {
            FcIgnoreUserBean ignoreUserBean = ignores.get(0);
            if (ignoreUserBean != null) {
                mAdapter.removeItemByUserID(ignoreUserBean.getUserID());
            }
        }
        refreshPageState();
    }

    @Override
    protected void doReplySuccAfterViewChange(FcReplyBean data, int replyParentPosition) {
        //更新界面
        RespFcListBean respFcListBean = mAdapter.get(replyParentPosition);
        if (respFcListBean != null && data != null) {
            ArrayList<FcReplyBean> comments = respFcListBean.getComments();
            ArrayList<FcReplyBean> morelist = new ArrayList<>();
            morelist.add(data);
            if (comments == null || comments.size() == 0) {
                respFcListBean.setComments(morelist);
            } else {
                comments.addAll(morelist);
            }
            respFcListBean.setCommentCount(respFcListBean.getCommentCount() + 1);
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
    }

    @Override
    public void doDeleteReplySuccAfterViewChange(long forumId, long commentId, int parentPosition, int childPosition) {
        //更新界面
        RespFcListBean respFcListBean = mAdapter.get(parentPosition);
        if (respFcListBean != null) {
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
        }
    }

    @Override
    public void onError(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail) : msg);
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
            if (newState == RecyclerView.SCROLL_STATE_IDLE && (refreshLayout.getState() == RefreshState.None || refreshLayout.getState() == RefreshState.RefreshFinish)) {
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


    private ImagePreSelectorActivity imageSelectorAlert;

    public void startPublishActivity() {
        String publishJson = AppPreferenceUtil.getString("PublishFcBean", "");
        if (!TextUtils.isEmpty(publishJson)) {
            PublishFcBean publishFcBean = new Gson().fromJson(publishJson, PublishFcBean.class);
            if (publishFcBean != null) {
                presentFragment(new FcPublishActivity(publishFcBean));
                AppPreferenceUtil.putString("PublishFcBean", "");
            } else {
                openAttachMenu();
            }
        } else {
            openAttachMenu();
        }
//        List<PublishFcBean> queryAll = FcDBHelper.getInstance().getQueryAll(PublishFcBean.class);
//        if (queryAll != null && queryAll.size() > 0) {//查询上次是否有未发布朋友圈
//            PublishFcBean publishFcBean = queryAll.get(0);
//            if (publishFcBean != null) {
//                presentFragment(new FcPublishActivity(publishFcBean));
//                FcDBHelper.getInstance().deleteAll(PublishFcBean.class);
//            } else {
//                openAttachMenu();
//            }
//        } else {
//            openAttachMenu();
//        }
    }

    private void openAttachMenu() {
        createChatAttachView();
        imageSelectorAlert.setCurrentSelectMediaType(ImagePreSelectorActivity.SELECT_TYPE_NONE);
        imageSelectorAlert.loadGalleryPhotos();
        imageSelectorAlert.setMaxSelectedPhotos(9, true);
        imageSelectorAlert.init();
        imageSelectorAlert.setCancelable(false);
        showDialog(imageSelectorAlert);
    }

    private ArrayList<MediaController.PhotoEntry> photoEntries = new ArrayList<>();

    private void createChatAttachView() {
        if (imageSelectorAlert == null) {
            imageSelectorAlert = new ImagePreSelectorActivity(getParentActivity()) {
                @Override
                public void dismissInternal() {
                    if (imageSelectorAlert.isShowing()) {
                        AndroidUtilities.requestAdjustResize(getParentActivity(), classGuid);
                        for (int i = 0; i < photoEntries.size(); i++) {
                            if (photoEntries.get(i).isVideo) {
                                super.dismissInternal();
                                return;
                            }
                        }

                    }
                    super.dismissInternal();
                }
            };
            imageSelectorAlert.setDelegate(new ImagePreSelectorActivity.ChatAttachViewDelegate() {
                @Override
                public void didPressedButton(int button, boolean arg, boolean notify, int scheduleDate) {
                    if (button == 8 || button == 7 || button == 4 && !imageSelectorAlert.getSelectedPhotos().isEmpty()) {
                        if (button != 8) {
                            imageSelectorAlert.dismiss();
                        }
                        HashMap<Object, Object> selectedPhotos = imageSelectorAlert.getSelectedPhotos();
                        ArrayList<Object> selectedPhotosOrder = imageSelectorAlert.getSelectedPhotosOrder();
                        int currentSelectMediaType = imageSelectorAlert.getCurrentSelectMediaType();
                        if (!selectedPhotos.isEmpty() && !selectedPhotosOrder.isEmpty()) {
                            presentFragment(new FcPublishActivity(imageSelectorAlert, selectedPhotos, selectedPhotosOrder, currentSelectMediaType));
                        } else {
                            presentFragment(new FcPublishActivity());
                        }
                    } else if (imageSelectorAlert != null) {
                        imageSelectorAlert.dismissWithButtonClick(button);
                        presentFragment(new FcPublishActivity());
                    }
                }

                @Override
                public void didSelectBot(TLRPC.User user) {

                }

                @Override
                public void onCameraOpened() {

                }

                @Override
                public View getRevealView() {
                    return null;
                }

                @Override
                public void needEnterComment() {
                    AndroidUtilities.setAdjustResizeToNothing(getParentActivity(), classGuid);
                }
            });
        }
    }
}
