package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.HttpConstant;
import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcLikeBean;
import com.bjz.comm.net.bean.FcReplyBean;
import com.bjz.comm.net.bean.FcUserInfoBean;
import com.bjz.comm.net.bean.RequestReplyFcBean;
import com.bjz.comm.net.bean.RespFcLikesBean;
import com.bjz.comm.net.bean.RespFcListBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FcPageDetailPresenter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import im.rightkinghts.javaBean.fc.FcLocationInfoBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcDetailAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcDetailLikedUserAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FcDialogChildReplyAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcListActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.listener.FcItemActionClickListener;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.VideoPlayerManager;
import im.rightkinghts.ui.hui.friendscircle_v1.player.state.ScreenViewState;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.AutoPlayTool;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.StringUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.FcChildReplyListDialog;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryTextView;


/**
 * 朋友圈详情页
 */
public class FcPageDetailActivity extends CommFcListActivity implements FcItemActionClickListener, BaseFcContract.IFcPageDetailView, FcChildReplyListDialog.ChildReplyListListener {
    private SmartRefreshLayout mSmartRefreshLayout;
    private RecyclerView rvFcList;

    private FcDetailAdapter mAdapter;
    private BaseFcContract.IFcPageDetailPresenter mPresenter;

    //视频播放相关
    private int[] coord = new int[2];//点击按钮的位置
    private int[] coordedt = new int[2];//输入框的位置

    private int commentPageNo = 0;

    //评论的时候点击的item id
    private FcReplyBean commentItemModel;
    private int commentParentPosition = -1;
    private int commentChildPosition = -1;

    private RespFcListBean mRespFcDetailBean;
    private long forumId;
    private long userId;
    private MryTextView btnReply;

    private boolean isShowReplyDialog = false;
    private int pageIndex = 2;// 1推荐  2朋友  3关注(默认评论不可@高亮)
    private boolean isShowAtUser = false;//是否高亮@用户
    private AutoPlayTool autoPlayTool;


    public FcPageDetailActivity(long forumId) {
        this.forumId = forumId;
    }

    public FcPageDetailActivity(RespFcListBean mRespFcDetailBean, boolean isShowReplyDialog) {
        this.mRespFcDetailBean = mRespFcDetailBean;
        if (mRespFcDetailBean != null) {
            forumId = mRespFcDetailBean.getForumID();
            userId = mRespFcDetailBean.getCreateBy();
        }
        this.isShowReplyDialog = isShowReplyDialog;
        KLog.d("-----mResFcDetailBean" + mRespFcDetailBean.toString());
    }

    public FcPageDetailActivity(RespFcListBean mRespFcDetailBean, int pageIndex, boolean isShowReplyDialog) {
        this.mRespFcDetailBean = mRespFcDetailBean;
        this.pageIndex = pageIndex;
        this.isShowAtUser = pageIndex == 1;
        if (mRespFcDetailBean != null) {
            forumId = mRespFcDetailBean.getForumID();
            userId = mRespFcDetailBean.getCreateBy();
        }
        this.isShowReplyDialog = isShowReplyDialog;
        KLog.d("-----mResFcDetailBean" + mRespFcDetailBean.toString());
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_fc_page_detail;
    }

    @Override
    protected void initView() {
        initActionBar(LocaleController.getString("friends_circle_detail", R.string.friends_circle_detail));
        actionBar.setCastShadows(false);
        View view = new View(getParentActivity());
        view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        actionBar.addView(view, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 0.5f, Gravity.BOTTOM));
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        if (getParentActivity() != null) {
            getParentActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        VideoPlayerManager.getInstance().setVolume(0);
        mSmartRefreshLayout = fragmentView.findViewById(R.id.smartRefreshLayout);
        rvFcList = fragmentView.findViewById(R.id.rv_fc_list);
        btnReply = fragmentView.findViewById(R.id.btn_reply);
        btnReply.setBackground(ShapeUtils.createStrokeAndFill(mContext.getResources().getColor(R.color.color_FFD8D8D8), AndroidUtilities.dp(1), AndroidUtilities.dp(20), Theme.getColor(Theme.key_windowBackgroundWhite)));
//        mSmartRefreshLayout.setEnableRefresh(false);
        mSmartRefreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onRefresh(@NonNull final RefreshLayout refreshLayout) {
                getDetail();
            }

            @Override
            public void onLoadMore(@NonNull final RefreshLayout refreshLayout) {
                getMoreComments();
            }
        });
        btnReply.setOnClickListener(new View.OnClickListener() {//评论主贴
            @Override
            public void onClick(View v) {
                showReplyFcDialog();
            }
        });
        layoutManager = new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false);
        rvFcList.setLayoutManager(layoutManager);
        mAdapter = new FcDetailAdapter(new ArrayList<>(), getParentActivity(), getClassGuid(), this);
        rvFcList.setAdapter(mAdapter);
        rvFcList.addOnScrollListener(rvScrollListener);
    }

    /**
     * 显示默认评论dialog
     */
    private void showReplyFcDialog() {
        if (mRespFcDetailBean != null) {
            FcUserInfoBean creatorUser = mRespFcDetailBean.getCreatorUser();
            String forumUserName = "";
            if (creatorUser != null) {
                forumUserName = StringUtils.handleTextName(ContactsController.formatName(creatorUser.getFirstName(), creatorUser.getLastName()), 12);
            }
            super.showReplyFcDialog(forumUserName, mRespFcDetailBean.getForumID(), mRespFcDetailBean.getCreateBy(), isShowAtUser, true, mRespFcDetailBean.isRecommend(), mRespFcDetailBean.getRequiredVipLevel());
            commentParentPosition = 0;
            commentChildPosition = -1;
        }
    }

    @Override
    protected void initData() {
        mPresenter = new FcPageDetailPresenter(this);
        if (mRespFcDetailBean != null && mAdapter != null) {
            mAdapter.setFcContentData(mRespFcDetailBean);
            loadCommentData(mRespFcDetailBean.getComments());
        }
        getDetail();
        if (isShowReplyDialog && mRespFcDetailBean != null) {
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    showReplyFcDialog();
                }
            }, 500);

        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        mAdapter.setLastDetailPos(-1000);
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
        VideoPlayerManager.getInstance().release();
        if (mPresenter != null) {
            mPresenter.unSubscribeTask();
        }
        dismissFcDoReplyDialog();
    }

    /**
     * 获取列表数据
     */
    public void getDetail() {
        if (forumId == 0) {
            return;
        }
        mPresenter.getDetail(forumId, userId);
    }

    @Override
    public void getDetailSucc(RespFcListBean data) {
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        if (data != null) {
            this.isShowAtUser = pageIndex != 2 && data.isRecommend();
            if (mRespFcDetailBean != null && mRespFcDetailBean.getCreatorUser() != null && (!TextUtils.isEmpty(mRespFcDetailBean.getContent()) || mRespFcDetailBean.getMedias() != null)) {
                mRespFcDetailBean = data;
                KLog.d("---------commentList.size()" + mRespFcDetailBean.getComments().size());
                mAdapter.setFcContentData(mRespFcDetailBean);
                boolean hasThumb = mRespFcDetailBean.isHasThumb();
                int thumbUp = mRespFcDetailBean.getThumbUp();
                int commentCount = mRespFcDetailBean.getCommentCount();
                if (layoutManager != null && mAdapter.getItemCount() > 0) {
                    View viewByPosition = layoutManager.findViewByPosition(0);
                    if (viewByPosition != null) {
                        MryTextView btnLike = (MryTextView) viewByPosition.findViewById(R.id.btn_like);
                        if (btnLike != null) {
                            btnLike.setClickable(true);
                            btnLike.setText(thumbUp > 0 ? String.valueOf(thumbUp) : "0");
                            btnLike.setSelected(hasThumb);
                        }
                        MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                        if (btnReply != null) {
                            btnReply.setText(commentCount > 0 ? String.valueOf(commentCount) : "0");
                        }
                    }
                }
            } else {
                mRespFcDetailBean = data;
                KLog.d("---------commentList.size()" + mRespFcDetailBean.getComments().size());
                mAdapter.setFcContentData(mRespFcDetailBean);
                loadCommentData(mRespFcDetailBean.getComments());
            }
            //获取评论
            commentPageNo = 0;
            getMoreComments();
            likeUserPageNo = 0;
            //延迟加载点赞头像，否则可能数据加载混乱
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    getLikeUserList();
                }
            }, 800);
        } else {
            //帖子可能被删除
            FcToastUtils.show(LocaleController.getString("CFGF1", R.string.CFGF1));
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    finishFragment(true);
                }
            }, 1000);
        }
    }

    @Override
    public void getDetailFailed(String msg) {
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        //帖子可能被删除
        FcToastUtils.show(LocaleController.getString("CFGF1", R.string.CFGF1));
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                finishFragment(true);
            }
        }, 1000);
    }

    private void getMoreComments() {
        if (mRespFcDetailBean == null || mRespFcDetailBean.getForumID() == 0) {
            return;
        }
        long commentId = 0;
        long forumUserId = 0;
        FcReplyBean fcReplyBean = commentPageNo == 0 ? null : mAdapter.getEndListId();
        if (fcReplyBean != null) {
            commentId = fcReplyBean.getCommentID();
            forumUserId = fcReplyBean.getCreateBy();
        }
        mPresenter.getComments(mRespFcDetailBean.getForumID(), commentId, forumUserId, HttpConstant.HTTP_REQUEST_PAGE_SIZE);
    }

    @Override
    public void getCommentsSucc(ArrayList<FcReplyBean> data) {
        mSmartRefreshLayout.finishRefresh();
        mSmartRefreshLayout.finishLoadMore();
        if (data != null) {
            //todo 数据库插入及界面通知更新
//            if (commentPageNo == 0) {
//            }
            loadCommentData(data);
            commentPageNo++;
        }
    }

    private void loadCommentData(ArrayList<FcReplyBean> data) {
        if (commentPageNo == 0) { //首页
            if (data == null || data.size() == 0) {//没有数据 显示空白页
                mSmartRefreshLayout.setEnableLoadMore(false);
                ArrayList<FcReplyBean> temp = new ArrayList<>();
                temp.add(new FcReplyBean());//头部添加一个header
                if (data.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {//没有更多数据就尾部添加一个footer
                    temp.add(new FcReplyBean());
                }
                mAdapter.refresh(temp);
            } else {
                if (data.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                    mSmartRefreshLayout.setEnableLoadMore(false);
                } else {
                    mSmartRefreshLayout.setEnableLoadMore(true);
                }
                ArrayList<FcReplyBean> temp = new ArrayList<>();
                temp.add(new FcReplyBean());//头部添加一个header
                temp.addAll(data);
                if (data.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {//没有更多数据就尾部添加一个footer
                    temp.add(new FcReplyBean());
                }
                mAdapter.refresh(temp);
            }
        } else {
            if (data == null || data.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                data.add(new FcReplyBean());
                mSmartRefreshLayout.setEnableLoadMore(false);
            }
            mAdapter.loadMore(data);
        }
    }

    @Override
    public void getCommentsFailed(String msg) {
        mSmartRefreshLayout.finishLoadMore();
        mSmartRefreshLayout.setEnableLoadMore(false);
        FcToastUtils.show(R.string.friendscircle_home_request_fail);
    }

    int likeUserPageNo = 0;

    /**
     * 获取更多点赞用户信息
     */
    private void getLikeUserList() {
        if (mRespFcDetailBean != null && mRespFcDetailBean.getThumbUp() > 0) {
            long thumbId = 0;
            int limit = 8;//默认显示一排（一排8个，有更多最后显示更多按钮）
            if (likeUserPageNo != 0) {
                limit = 8 * 4;//一次最多加载8排
                FcDetailLikedUserAdapter fcLikedUserAdapter = mAdapter.getFcLikedUserAdapter();
                if (fcLikedUserAdapter != null) {
                    List<FcLikeBean> dataList = fcLikedUserAdapter.getDataList();
                    if (dataList != null && dataList.size() > 0) {
                        FcLikeBean fcLikeBean = dataList.get(dataList.size() - 1);
                        if (fcLikeBean != null) {
                            thumbId = fcLikeBean.getThumbID();
                        }
                    }
                }
            }
            mPresenter.getLikeUserList(mRespFcDetailBean.getForumID(), thumbId, limit);
        }
    }

    @Override
    public void getLikeUserListSucc(RespFcLikesBean data) {
        if (data != null && data.getThumbs() != null && data.getUserInfo() != null) {
            if (data.getThumbs().size() > 0 && data.getUserInfo().size() >= data.getThumbs().size()) {
                ArrayList<FcLikeBean> tempList = new ArrayList<>();
                Iterator<FcLikeBean> thumbsIterator = data.getThumbs().iterator();
                while (thumbsIterator.hasNext()) {
                    FcLikeBean thumbNext = thumbsIterator.next();
                    for (FcUserInfoBean userInfoNext : data.getUserInfo()) {
                        if (thumbNext.getCreateBy() == userInfoNext.getUserId()) {
                            thumbNext.setCreator(userInfoNext);
                            tempList.add(thumbNext);
                            thumbsIterator.remove();
                            break;
                        }
                    }
                }
                mAdapter.setFcLikeBeans(likeUserPageNo, tempList);
                likeUserPageNo++;
            }
        }
    }

    @Override
    public void getLikeUserListFiled(String msg) {

    }

    private FcChildReplyListDialog replyListDialog;
    private FcDialogChildReplyAdapter mChildReplyListAdapter;
    private int replyPageNo = 0;

    @Override
    public void onReplyRefreshData() {

    }

    @Override
    public void onReplyLoadMoreData(FcReplyBean parentFcReplyBean, int position) {
        if (parentFcReplyBean != null && position > 0) {
            getMoreReplyList(parentFcReplyBean, position);
        }
    }

    public void getMoreReplyList(FcReplyBean parentFcReplyBean, int position) {
        if (mRespFcDetailBean == null || mRespFcDetailBean.getForumID() == 0) {
            return;
        }
        long commentId = replyPageNo == 0 ? 0 : mChildReplyListAdapter.getEndListId();
        mPresenter.getReplyList(parentFcReplyBean, position, commentId, HttpConstant.HTTP_REQUEST_PAGE_SIZE);
    }

    @Override
    public void getReplyListSucc(FcReplyBean parentFcReplyBean, int parentFcReplyPosition, ArrayList<FcReplyBean> data) {
        loadReplyData(parentFcReplyBean, parentFcReplyPosition, data);
        replyPageNo++;
    }

    private void loadReplyData(FcReplyBean parentFcReplyBean, int parentFcReplyPosition, ArrayList<FcReplyBean> data) {
        if (replyListDialog == null) {
            replyListDialog = new FcChildReplyListDialog(getParentActivity());
            replyListDialog.setListener(this);
            mChildReplyListAdapter = replyListDialog.getChildReplyListAdapter();
        }
        if (replyPageNo == 0) {
            replyListDialog.setParentFcReplyData(parentFcReplyBean, parentFcReplyPosition);
        }
        replyListDialog.loadData(data, replyPageNo);

        if (replyListDialog != null && !replyListDialog.isShowing()) {
            replyListDialog.show();
        }
    }

    @Override
    public void getReplyListFailed(FcReplyBean parentFcReplyBean, int parentFcReplyPosition, String msg) {
        if (replyPageNo == 0 && parentFcReplyBean != null) {
            loadReplyData(parentFcReplyBean, parentFcReplyPosition, parentFcReplyBean.getSubComment());
        } else {
            loadReplyData(parentFcReplyBean, parentFcReplyPosition, null);
        }
    }

    @Override
    public void onAction(View view, int index, int position, Object object) {
        if (index == FcDetailAdapter.Index_click_avatar) {//点击头像或名字
            long userId = 0;
            FcUserInfoBean fcUserInfoBean = null;
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                userId = model.getCreateBy();
                fcUserInfoBean = model.getCreatorUser();
            } else if (object instanceof FcLikeBean) {
                FcLikeBean model = (FcLikeBean) object;
                userId = model.getCreateBy();
                fcUserInfoBean = model.getCreator();
            } else if (object instanceof FcUserInfoBean) {
                fcUserInfoBean = (FcUserInfoBean) object;
                userId = fcUserInfoBean.getUserId();
            }
            if (userId != 0) {
                if (userId == getUserConfig().getCurrentUser().id) {
                    presentFragment(new FcPageMineActivity());
                } else if (fcUserInfoBean != null) {
                    presentFragment(new FcPageOthersActivity(fcUserInfoBean));
                }
            }
        } else if (index == FcDetailAdapter.Index_download_photo || index == FcDetailAdapter.Index_download_video) {//下载图片或视频
            if (object instanceof String) {
                String path = (String) object;
                downloadFileToLocal(path);
            }
        } else if (index == FcDetailAdapter.Index_click_forum_like) {//点赞
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (model.isHasThumb()) {
                    doCancelLikeFc(model.getForumID(), model.getCreateBy(), -1, -1, position);
                } else {
                    doLike(model.getForumID(), model.getCreateBy(), -1, -1, position);
                }
            }
        } else if (index == FcDetailAdapter.Index_click_comment_like) {//点赞
            if (object instanceof FcReplyBean) {
                FcReplyBean model = (FcReplyBean) object;
                if (model.isHasThumb()) {
                    doCancelLikeFc(model.getForumID(), model.getForumUser(), model.getCommentID(), model.getCreateBy(), position);
                } else {
                    doLike(model.getForumID(), mRespFcDetailBean.getCreateBy(), model.getCommentID(), model.getForumID(), position);
                }
            }
        } else if (index == FcDetailAdapter.Index_click_comment) {//跳转详情页回复
            showReplyFcDialog();
        } else if (index == FcDetailAdapter.Index_click_more_reply) {//跳转详情页回复
            if (object instanceof FcReplyBean) {
                FcReplyBean model = (FcReplyBean) object;
                replyPageNo = 0;
                getMoreReplyList(model, position);
            }
        } else if (index == FcDetailAdapter.Index_click_location) {//跳转定位信息
            if (object instanceof RespFcListBean) {
                RespFcListBean model = (RespFcListBean) object;
                if (!TextUtils.isEmpty(model.getLocationName()) && model.getLongitude() != 0.0d && model.getLatitude() != 0.0d) {
                    FcLocationInfoBean fcLocationInfoBean = new FcLocationInfoBean(model.getLongitude(), model.getLatitude(),
                            model.getLocationName(), model.getLocationAddress(), model.getLocationCity());
                    FcLocationInfoActivity locationInfoActivity = new FcLocationInfoActivity(fcLocationInfoBean);
                    presentFragment(locationInfoActivity);
                }
            }
        } else if (index == FcDetailAdapter.Index_click_load_more_like) {//加载更多点赞用户信息
            if (object instanceof FcLikeBean) {
                getLikeUserList();
            }
        }
    }

    @Override
    public void onPresentFragment(BaseFragment baseFragment) {
        setStopPlayState();
        if (baseFragment != null) {
//            dismissFcDoReplyDialog();
            presentFragment(baseFragment);
        }
    }

    @Override
    public void onReplyClick(View v, String receiver, RespFcListBean model, int itemPosition, int replyPosition, boolean isLongClick) {
        if (isLongClick) {//删除
            if (itemPosition < mAdapter.getItemCount() && mAdapter.get(itemPosition) != null) {
                //删除评论
                FcReplyBean deleteReplyBean = null;
                FcReplyBean fcReplyBean = mAdapter.get(itemPosition);
                if (fcReplyBean != null) {
                    if (replyPosition != -1 && fcReplyBean.getSubComment() != null && replyPosition < fcReplyBean.getSubComment().size()) {
                        deleteReplyBean = fcReplyBean.getSubComment().get(replyPosition);
                    } else {
                        deleteReplyBean = fcReplyBean;
                    }
                    showDeleteBottomSheet(deleteReplyBean, itemPosition, replyPosition);
                }
            }
        } else {//回复
            if (itemPosition < mAdapter.getItemCount()) {
                if (replyPosition != -1) {//三级回复
                    FcReplyBean fcReplyBean = mAdapter.get(itemPosition);
                    if (fcReplyBean != null && fcReplyBean.getSubComment() != null && replyPosition < fcReplyBean.getSubComment().size()) {
                        commentItemModel = fcReplyBean.getSubComment().get(replyPosition);
                    }
                } else {//二级回复
                    commentItemModel = mAdapter.get(itemPosition);
                }
            }
            commentParentPosition = itemPosition;
            commentChildPosition = replyPosition;
            if (mRespFcDetailBean != null) {
                showReplyFcDialog(receiver, mRespFcDetailBean.getForumID(), mRespFcDetailBean.getCreateBy(), isShowAtUser, false, mRespFcDetailBean.isRecommend(), mRespFcDetailBean.getRequiredVipLevel());
            }
        }
    }

    @Override
    public void onInputReplyContent(String content, ArrayList<FCEntitysRequest> atUserBeanList) {
        if (TextUtils.isEmpty(content)) {//回复内容
            FcToastUtils.show(LocaleController.getString("fc_tips_input_empty_comment", R.string.fc_tips_input_empty_comment));
            return;
        }
        if (replyListDialog != null && replyListDialog.isShowing()) {
            if (replyItemModel == null) {
                return;
            }
            long forumID = replyItemModel.getForumID();//帖子主键
            long forumUser = replyItemModel.getForumUser();//发帖人id
            long replayID = 0;//评论或回复对象(帖子，评论，回复)id
            long replayUID = 0;//评论或回复对象(帖子，评论，回复)用户id
            long supID = 0;//上级(回复)id
            long supUser = 0;//上级(回复)用户id
            //需判断
            if (replyItemModel.getReplayID() == forumID) {//二级回复
                replayID = replyItemModel.getCommentID();
                replayUID = replyItemModel.getCreateBy();
                supID = replyItemModel.getCommentID();
                supUser = replyItemModel.getCreateBy();
            } else {//三级回复
                replayID = replyItemModel.getCommentID();
                replayUID = replyItemModel.getCreateBy();
                supID = replyItemModel.getSupID();
                supUser = replyItemModel.getSupUser();
            }
            RequestReplyFcBean mRequestReplyFcBean = new RequestReplyFcBean(forumID, forumUser, replayID, replayUID, supID, supUser, content, mRespFcDetailBean.getRequiredVipLevel());
            doReplyFc(mRequestReplyFcBean, replyPosition);
        } else {
            if (mRespFcDetailBean == null) {
                return;
            }
            long forumID = mRespFcDetailBean.getForumID();//帖子主键
            long forumUser = mRespFcDetailBean.getCreateBy();//发帖人id
            long replayID = 0;//评论或回复对象(帖子，评论，回复)id
            long replayUID = 0;//评论或回复对象(帖子，评论，回复)用户id
            long supID = 0;//上级(回复)id
            long supUser = 0;//上级(回复)用户id
            //需判断
            if (commentItemModel != null && commentParentPosition > 0) {//不是评论
                if (commentItemModel.getReplayID() == forumID) {//二级回复
                    replayID = commentItemModel.getCommentID();
                    replayUID = commentItemModel.getCreateBy();
                    supID = commentItemModel.getCommentID();
                    supUser = commentItemModel.getCreateBy();
                } else {//三级回复
                    replayID = commentItemModel.getCommentID();
                    replayUID = commentItemModel.getCreateBy();
                    supID = commentItemModel.getSupID();
                    supUser = commentItemModel.getSupUser();
                }
            } else {//一级评论
                replayID = forumID;
                replayUID = forumUser;
            }
            RequestReplyFcBean mRequestReplyFcBean = new RequestReplyFcBean(forumID, forumUser, replayID, replayUID, supID, supUser, content, mRespFcDetailBean.getRequiredVipLevel());
            mRequestReplyFcBean.setEntitys(atUserBeanList);
            doReplyFc(mRequestReplyFcBean, commentParentPosition);
        }
    }

    @Override
    public void onChildReplyListAction(View view, int index, int position, Object object) {
        if (index == FcDetailAdapter.Index_child_reply_click_avatar) {//点击头像或名字
            if (object instanceof FcReplyBean) {
                FcReplyBean model = (FcReplyBean) object;
                if (replyListDialog != null && replyListDialog.isShowing()) {
                    replyListDialog.dismiss();
                }
                AndroidUtilities.runOnUIThread(new Runnable() {
                    @Override
                    public void run() {
                        if (model.getCreateBy() == getUserConfig().getCurrentUser().id) {
                            onPresentFragment(new FcPageMineActivity());
                        } else {
                            onPresentFragment(new FcPageOthersActivity(model.getCreator()));
                        }
                    }
                }, 500);
            }
        } else if (index == FcDetailAdapter.Index_child_reply_click_like) {//点赞
            if (object instanceof FcReplyBean) {
                FcReplyBean model = (FcReplyBean) object;
                if (model.isHasThumb()) {
                    doCancelLikeFc(model.getForumID(), model.getForumUser(), model.getCommentID(), model.getCreateBy(), position);
                } else {
                    doLike(model.getForumID(), model.getForumUser(), model.getCommentID(), model.getForumID(), position);
                }
            }
        }
    }


    //回复的时候点击的item id
    private FcReplyBean replyItemModel;
    private int replyCommentPosition = -1;
    private int replyPosition = -1;

    @Override
    public void onChildReplyClick(View v, String receiver, FcReplyBean model, int parentPosition, int itemPosition, boolean isLongClick) {
        if (mChildReplyListAdapter != null) {
            if (isLongClick) {//删除
                if (model != null) {
                    showDeleteBottomSheet(model, parentPosition, itemPosition);
                }
            } else {//回复
                replyItemModel = model;
                replyCommentPosition = parentPosition;
                replyPosition = itemPosition;
                if (mRespFcDetailBean != null) {
                    showReplyFcDialog(receiver, mRespFcDetailBean.getForumID(), mRespFcDetailBean.getCreateBy(), isShowAtUser, false, mRespFcDetailBean.isRecommend(), mRespFcDetailBean.getRequiredVipLevel());
                }
            }
        }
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
    protected void doLikeAfterViewChange(int position, boolean isLike, FcLikeBean data) {
        if (replyListDialog != null && replyListDialog.isShowing()) {
            int parentFcReplyPosition = mChildReplyListAdapter.getParentFcReplyPosition();
            if (position == 0) {
                if (parentFcReplyPosition < mAdapter.getItemCount()) {
                    View viewByPosition = layoutManager.findViewByPosition(parentFcReplyPosition);
                    MryTextView btnCommentLike = null;
                    if (viewByPosition != null) {
                        btnCommentLike = (MryTextView) viewByPosition.findViewById(R.id.btn_like);
                        FcReplyBean fcReplyBean = mAdapter.get(parentFcReplyPosition);
                        fcReplyBean.setHasThumb(isLike);
                        if (isLike) {
                            fcReplyBean.setThumbUp(mAdapter.get(parentFcReplyPosition).getThumbUp() + 1);
                        } else {
                            //数量减一
                            fcReplyBean.setThumbUp(mAdapter.get(parentFcReplyPosition).getThumbUp() - 1);
                        }
                        //更新界面
                        if (btnCommentLike != null) {
                            btnCommentLike.setText(fcReplyBean.getThumbUp() > 0 ? String.valueOf(fcReplyBean.getThumbUp()) : "0");
                            btnCommentLike.setSelected(isLike);
                        }
                    }
                }
            }
            replyListDialog.doLike(position, isLike, data);
        } else {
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
                if (position == 0) {
                    mAdapter.getFcContentBean().setHasThumb(isLike);
                    if (isLike) {
                        mAdapter.getFcContentBean().setThumbUp(mAdapter.getFcContentBean().getThumbUp() + 1);
                    } else {
                        //数量减一
                        mAdapter.getFcContentBean().setThumbUp(mAdapter.getFcContentBean().getThumbUp() - 1);
                    }
                    if (btnLike != null) {
                        btnLike.setText(mAdapter.getFcContentBean().getThumbUp() > 0 ? String.valueOf(mAdapter.getFcContentBean().getThumbUp()) : "0");
                        btnLike.setSelected(isLike);
                    }
                    mAdapter.doLikeUserChanged(data, isLike);
                } else {
                    FcReplyBean fcReplyBean = mAdapter.get(position);
                    fcReplyBean.setHasThumb(isLike);
                    if (isLike) {
                        fcReplyBean.setThumbUp(mAdapter.get(position).getThumbUp() + 1);
                    } else {
                        //数量减一
                        fcReplyBean.setThumbUp(mAdapter.get(position).getThumbUp() - 1);
                    }
                    //更新界面
                    if (btnLike != null) {
                        btnLike.setText(fcReplyBean.getThumbUp() > 0 ? String.valueOf(fcReplyBean.getThumbUp()) : "0");
                        btnLike.setSelected(isLike);
                    }

                }
            }
        }
    }

    @Override
    protected void doReplySuccAfterViewChange(FcReplyBean data, int replyParentPosition) {
        if (replyListDialog != null && replyListDialog.isShowing()) {
            //更新界面
            RespFcListBean fcContentBean = mAdapter.getFcContentBean();
            if (fcContentBean != null) {//设置头部数据
                fcContentBean.setCommentCount(fcContentBean.getCommentCount() + 1);
                mAdapter.setFcContentData(fcContentBean);
                View viewByPosition = layoutManager.findViewByPosition(0);
                if (viewByPosition != null) {
                    MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                    if (btnReply != null) {
                        btnReply.setText(fcContentBean.getCommentCount() > 0 ? String.valueOf(fcContentBean.getCommentCount()) : "0");
                    }
                }
            }

            replyListDialog.doReply(data);

            //更新一级评论
            if (replyListDialog != null) {
                List<FcReplyBean> dataList = replyListDialog.getRealDataList();
                int commentPosition = replyCommentPosition;
                FcReplyBean fcReplyBean = mAdapter.get(commentPosition);
                if (dataList != null && fcReplyBean != null && fcReplyBean.getSubComment() != null) {
                    mAdapter.get(commentPosition).getSubComment().clear();
                    mAdapter.get(commentPosition).getSubComment().addAll(dataList);
                    mAdapter.get(commentPosition).setSubComments(dataList.size());
                    mAdapter.notifyItemChanged(commentPosition);
                }
            }
        } else {
            //更新界面
            RespFcListBean fcContentBean = mAdapter.getFcContentBean();
            if (fcContentBean != null) {//设置头部数据
                fcContentBean.setCommentCount(fcContentBean.getCommentCount() + 1);
                mAdapter.setFcContentData(fcContentBean);
                View viewByPosition = layoutManager.findViewByPosition(0);
                if (viewByPosition != null) {
                    MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                    if (btnReply != null) {
                        btnReply.setText(fcContentBean.getCommentCount() > 0 ? String.valueOf(fcContentBean.getCommentCount()) : "0");
                    }
                }
            }
            if (replyParentPosition == 0 && mAdapter.getFcContentBean() != null) {//有评论，但没有更多
                if (mAdapter.getItemCount() >= 2 && mAdapter.getFooterSize() != 0) {//没有更多加载
                    mAdapter.getDataList().add(mAdapter.getItemCount() - 1, data);
                    mAdapter.notifyItemInserted(mAdapter.getItemCount() - 1);
                    mAdapter.notifyItemRangeChanged(mAdapter.getItemCount() - 1, mAdapter.getFooterSize());
                } else {
                    ArrayList<FcReplyBean> moreList = new ArrayList<>();
                    moreList.add(data);
                    mAdapter.loadMore(moreList);
                }
            } else {//二级回复(对评论进行回复)
                FcReplyBean fcReplyBean = mAdapter.get(replyParentPosition);
                if (fcReplyBean != null && data != null) {
                    fcReplyBean.setSubComments(fcReplyBean.getSubComments() + 1);
                    ArrayList<FcReplyBean> comments = fcReplyBean.getSubComment();
                    if (comments == null || comments.size() == 0) {
                        comments = new ArrayList<>();
                    }
                    comments.add(data);
                    fcReplyBean.setSubComment(comments);
                    mAdapter.notifyItemChanged(replyParentPosition);
                }
            }
        }
    }

    @Override
    public void doDeleteReplySuccAfterViewChange(long forumId, long commentId, int parentPosition, int childPosition) {
        if (replyListDialog != null && replyListDialog.isShowing()) {
            //更新头部
            RespFcListBean fcContentBean = mAdapter.getFcContentBean();
            if (fcContentBean != null) {//设置头部数据
                fcContentBean.setCommentCount(fcContentBean.getCommentCount() - 1);
                mAdapter.setFcContentData(fcContentBean);
                View viewByPosition = layoutManager.findViewByPosition(0);
                if (viewByPosition != null) {
                    MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                    if (btnReply != null) {
                        btnReply.setText(fcContentBean.getCommentCount() > 0 ? String.valueOf(fcContentBean.getCommentCount()) : "0");
                    }
                }
            }

            //更新列表
            replyListDialog.doDeleteReply(childPosition);

            //更新一级评论
            if (replyListDialog != null) {
                List<FcReplyBean> dataList = replyListDialog.getRealDataList();
                int commentPosition = parentPosition;
                FcReplyBean fcReplyBean = mAdapter.get(commentPosition);
                if (dataList != null && fcReplyBean != null && fcReplyBean.getSubComment() != null) {
                    mAdapter.get(commentPosition).getSubComment().clear();
                    mAdapter.get(commentPosition).getSubComment().addAll(dataList);
                    mAdapter.get(commentPosition).setSubComments(dataList.size());
                    mAdapter.notifyItemChanged(commentPosition);
                }
            }
        } else {
            RespFcListBean fcContentBean = mAdapter.getFcContentBean();

            //更新评论
            FcReplyBean fcReplyBean = mAdapter.get(parentPosition);
            if (fcReplyBean != null) {
                if (childPosition == -1) {//删一级评论
                    fcContentBean.setCommentCount(fcContentBean.getCommentCount() - mAdapter.get(parentPosition).getSubComments() - 1);
                    mAdapter.getDataList().remove(parentPosition);
                    mAdapter.notifyItemRemoved(parentPosition);
                    mAdapter.notifyItemRangeChanged(parentPosition, mAdapter.getItemCount() - parentPosition);
                } else {//删回复
                    fcContentBean.setCommentCount(fcContentBean.getCommentCount() - 1);
                    fcReplyBean.setSubComments(fcReplyBean.getSubComments() - 1);
                    fcReplyBean.getSubComment().remove(childPosition);
                    mAdapter.notifyItemChanged(parentPosition);
                }
            }

            //更新头部
            if (fcContentBean != null) {//设置头部数据
                mAdapter.setFcContentData(fcContentBean);
                View viewByPosition = layoutManager.findViewByPosition(0);
                if (viewByPosition != null) {
                    MryTextView btnReply = (MryTextView) viewByPosition.findViewById(R.id.btn_reply);
                    if (btnReply != null) {
                        btnReply.setText(fcContentBean.getCommentCount() > 0 ? String.valueOf(fcContentBean.getCommentCount()) : "0");
                    }
                }
            }
        }
    }

    @Override
    public void onError(String msg) {
        FcToastUtils.show(msg == null ? LocaleController.getString("friendscircle_home_request_fail", R.string.friendscircle_home_request_fail) : msg);
    }

}
