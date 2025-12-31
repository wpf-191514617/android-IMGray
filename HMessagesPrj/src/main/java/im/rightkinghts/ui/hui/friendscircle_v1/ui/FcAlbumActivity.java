package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bjz.comm.net.HttpConstant;
import com.bjz.comm.net.bean.RespFcAlbumListBean;
import com.bjz.comm.net.bean.UrlInfoBean;
import com.bjz.comm.net.mvp.contract.BaseFcContract;
import com.bjz.comm.net.mvp.presenter.FCAlbumListPresenter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.javaBean.fc.FollowedFcListBean;
import im.rightkinghts.javaBean.fc.HomeFcListBean;
import im.rightkinghts.javaBean.fc.RecommendFcListBean;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.decoration.StickyDecoration;
import im.rightkinghts.ui.decoration.listener.GroupListener;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.FriendsCircleAlbumListAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.helper.FcDBHelper;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.TimeUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.MyRecyclerView;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryEmptyView;

/**
 * 朋友圈相册列表
 */
public class FcAlbumActivity extends CommFcActivity implements BaseFcContract.IFcPageAlbumListView, AdapterView.OnItemClickListener {
    private String TAG = FcAlbumActivity.class.getSimpleName();
    private MryEmptyView emptyView;
    private MyRecyclerView mRecyclerView;
    GridLayoutManager layoutManager;
    private SmartRefreshLayout smartRefreshLayout;
    private BaseFcContract.IFcPageAlbumListPresenter mPresenter;
    private long requestId = 0;
    private FriendsCircleAlbumListAdapter mAdapter;

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_friends_circle_albums;
    }

    @Override
    protected void initView() {
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar(LocaleController.getString("Gallery", R.string.Gallery));
        mRecyclerView = fragmentView.findViewById(R.id.rv_albums);
        smartRefreshLayout = fragmentView.findViewById(R.id.smartRefreshLayout);
        mRecyclerView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initEmptyView();
        layoutManager = new GridLayoutManager(mContext, 3);
        mRecyclerView.setLayoutManager(layoutManager);
        mAdapter = new FriendsCircleAlbumListAdapter(new ArrayList<>(), R.layout.item_friends_circle_album_list, FcAlbumActivity.this, getParentActivity());
        mRecyclerView.setAdapter(mAdapter);
        StickyDecoration decoration = StickyDecoration.Builder
                .init(new GroupListener() {
                    @Override
                    public String getGroupName(int position) {
                        //组名回调
                        if (mAdapter != null && mAdapter.getDataList().size() > position && position > -1) {
                            //获取组名，用于判断是否是同一组
                            return TimeUtils.YearMon(mAdapter.getDataList().get(position).getCreateAt());
                        }
                        return null;
                    }
                })
                .setGroupBackground(Theme.getColor(Theme.key_windowBackgroundGray))
                .setGroupHeight(AndroidUtilities.dp(35))
                .setDivideColor(Theme.getColor(Theme.key_windowBackgroundGray))
                .setGroupTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                .setGroupTextSize((int) AndroidUtilities.sp2px(15))
                .build();

        decoration.resetSpan(mRecyclerView, (GridLayoutManager) layoutManager);
        mRecyclerView.addItemDecoration(decoration);
    }

    private void initEmptyView() {
        FrameLayout flContainer = fragmentView.findViewById(R.id.fl_container);
        emptyView = new MryEmptyView(mContext);
        emptyView.attach(flContainer);
        emptyView.setEmptyText(LocaleController.getString(R.string.friendscircle_album_list_no_data));
        emptyView.setEmptyResId(R.mipmap.img_empty_default);
        emptyView.setErrorResId(R.mipmap.img_empty_default);
        emptyView.setOnEmptyClickListener(isEmptyButton -> {
            requestId = 0;
            refreshPageState(true, null);
            getFcAlbumList();
            return false;
        });
        flContainer.addView(emptyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
    }

    @Override
    protected void initData() {
        mPresenter = new FCAlbumListPresenter(this);
        smartRefreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onRefresh(@NonNull final RefreshLayout refreshLayout) {
                requestId = 0;
                getFcAlbumList();
            }

            @Override
            public void onLoadMore(@NonNull final RefreshLayout refreshLayout) {
                List<RespFcAlbumListBean> dataList = mAdapter.getDataList();
                if (dataList != null && dataList.size() > 20) {
                    requestId = dataList.get(dataList.size() - 1).getID();
                    getFcAlbumList();
                }
            }
        });
        requestId = 0;
        refreshPageState(true, null);
        getFcAlbumList();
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
        } else if (requestId == 0 && !TextUtils.isEmpty(errorMsg) && mAdapter.getDataList().size() == 0) {
            emptyView.showError(errorMsg);
        } else if (mAdapter != null && mAdapter.getDataList().size() == 0) {
            emptyView.showEmpty();
        } else if (emptyView.getCurrentStatus() != MryEmptyView.STATUS_LOAD_SUCCESS) {
            emptyView.showContent();
        }
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        if (mPresenter != null) {
            mPresenter.unSubscribeTask();
        }
    }

    private void getFcAlbumList() {
        if (requestId == 0) {
            smartRefreshLayout.setEnableLoadMore(false);//下拉时候不可上拉
        } else {
            smartRefreshLayout.setEnableRefresh(false);//上拉时候不可下拉
        }
        mPresenter.getAlbumList(getUserConfig().getClientUserId(), requestId, HttpConstant.HTTP_REQUEST_PAGE_SIZE);
    }


    @Override
    public void getAlbumListSucc(ArrayList<RespFcAlbumListBean> data) {
        smartRefreshLayout.finishRefresh();
        smartRefreshLayout.finishLoadMore();
        setData(data);
    }

    @Override
    public void getAlbumListFailed(String msg) {
        smartRefreshLayout.finishRefresh();
        smartRefreshLayout.finishLoadMore();
        setData(null);
        FcToastUtils.show(TextUtils.isEmpty(msg) ? R.string.friendscircle_home_request_fail : msg);
        refreshPageState(false, msg);
    }

    private void setData(ArrayList<RespFcAlbumListBean> data) {
        if (requestId == 0) {
            if (data == null || data.size() == 0) {//没有数据 显示空白页
                smartRefreshLayout.setEnableLoadMore(false);
            } else {
                if (data.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                    smartRefreshLayout.setEnableLoadMore(false);
                } else {
                    smartRefreshLayout.setEnableLoadMore(true);
                }
                mAdapter.refresh(data);
            }
            refreshPageState(false, null);
        } else {
            if (data == null || data.size() < HttpConstant.HTTP_REQUEST_PAGE_SIZE) {
                smartRefreshLayout.setEnableLoadMore(false);
            }
            if (data != null && data.size() > 0) {
                mAdapter.loadMore(data);
            }
            refreshPageState(false, null);
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        List<UrlInfoBean> urlInfoBeanList = new ArrayList<>();
        List<RespFcAlbumListBean> dataList = mAdapter.getDataList();
        for (RespFcAlbumListBean bean : dataList) {
            if (bean != null && bean.getName() != null) {
                urlInfoBeanList.add(new UrlInfoBean(bean));
            }
        }
        AlbumPreviewActivity albumPreviewActivity = new AlbumPreviewActivity(urlInfoBeanList, position);
        albumPreviewActivity.setOnDeleteDelegate(new AlbumPreviewActivity.OnDeleteDelegate() {
            @Override
            public void onDelete(long forumID, int position) {
                FcDBHelper.getInstance().deleteItemById(RecommendFcListBean.class, forumID);
                FcDBHelper.getInstance().deleteItemById(HomeFcListBean.class, forumID);
                FcDBHelper.getInstance().deleteItemById(FollowedFcListBean.class, forumID);
                NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcIgnoreOrDeleteItem, TAG, forumID);
                mAdapter.removeItemByForumID(forumID);
                refreshPageState(false, null);
            }
        });
        presentFragment(albumPreviewActivity);
    }


}
