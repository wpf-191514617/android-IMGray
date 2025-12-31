package im.rightkinghts.ui.hui.adapter.pageAdapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.scwang.smartrefresh.layout.api.RefreshLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.hviews.MryEmptyView;

/**
 * Copyright (C), 2019
 * <p>
 * <p>
 * last-modifier
 * version: 1.0
 * create-date:  2019/12/2 20:47
 * last-modify-date:  2019/12/2 20:47
 * description: adapter辅助类
 */
public class PageAdapterHelper<T, VH extends RecyclerView.ViewHolder> implements MryEmptyView.OnEmptyOrErrorClickListener, Constants {

    public static int VIEW_TYPE_LOADING_MORE = 0x6565222;

    public int PAGE_LIMIT = PAGE_SIZE;

    private WeakReference<Context> mContextWeak;
    private int mStartPage = Constants.PAGE_START_OFFSET;
    private int mPage = mStartPage;
    private boolean mShowLoadViewEnable;
    private boolean mNoMoreData;
    private RecyclerView mRv;
    private MryEmptyView mEmptyView;
    private AdapterStateView mAdapterStateView;
    private ArrayList<PageLoadMoreListener> pageLoadMoreListenerList;
    private int mLastVisibleItem;
    private List<T> mData;
    private RecyclerView.Adapter mAdapter;
    private MryEmptyView.OnEmptyOrErrorClickListener mOnEmptyOrErrorClickListener;
    private boolean ignorePageLimit;
    private boolean mIsRefreshing;
    private GridLayoutManager.SpanSizeLookup spanSizeLookup;
    private RefreshLayout refreshLayout;


    public void destroy() {
        if (mRv != null && mScrollListener != null) {
            mRv.removeOnScrollListener(mScrollListener);
        }
        mScrollListener = null;
        mRv = null;
        if (mAdapter != null && dataObserver != null) {
            mAdapter.unregisterAdapterDataObserver(dataObserver);
        }
        dataObserver = null;
        mAdapter = null;
        mEmptyView = null;
        mData = null;
        mAdapterStateView = null;
        pageLoadMoreListenerList = null;
        mOnEmptyOrErrorClickListener = null;
        mContextWeak = null;
    }

    // Handles the snap on scroll case.
    private RecyclerView.OnScrollListener mScrollListener =
            new RecyclerView.OnScrollListener() {

                @Override
                public void onScrollStateChanged(@NonNull RecyclerView rv, int newState) {
                    super.onScrollStateChanged(rv, newState);
                    if (mShowLoadViewEnable && !mIsRefreshing && mLastVisibleItem != RecyclerView.NO_POSITION) {
                        int totalCount = getItemCount() - 1;
                        if ((totalCount >= PAGE_LIMIT || ignorePageLimit) && newState == RecyclerView.SCROLL_STATE_IDLE && mLastVisibleItem == totalCount && !mNoMoreData) {
                            mPage += 1;
                            loadData();
                        }
                    }
                }

                @Override
                public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                    super.onScrolled(rv, dx, dy);
                    if (mShowLoadViewEnable && !mIsRefreshing) {
                        RecyclerView.LayoutManager layoutManager = rv.getLayoutManager();
                        if (layoutManager instanceof LinearLayoutManager) {
                            mLastVisibleItem = ((LinearLayoutManager) layoutManager).findLastCompletelyVisibleItemPosition();
                        }
                    }
                }
            };

    private RecyclerView.AdapterDataObserver dataObserver = new RecyclerView.AdapterDataObserver() {
        @Override
        public void onChanged() {
            super.onChanged();
            checkIfEmpty();
        }

        @Override
        public void onItemRangeRemoved(int positionStart, int itemCount) {
            super.onItemRangeRemoved(positionStart, itemCount);
            checkIfEmpty();
        }
    };

    public PageAdapterHelper(Context context, @NonNull RecyclerView.Adapter adapter) {
        mContextWeak = new WeakReference<>(context);
        this.mAdapter = adapter;
        mShowLoadViewEnable = true;
        pageLoadMoreListenerList = new ArrayList<>();
        setAdapterStateView(new AdapterLoadMoreView(context));
        mAdapter.registerAdapterDataObserver(dataObserver);
        if (mEmptyView == null) {
            mEmptyView = new MryEmptyView(context);
            mEmptyView.setOnEmptyClickListener(this);
        }
    }

    @Override
    public boolean onEmptyViewButtonClick(boolean isEmptyButton) {
        if (mOnEmptyOrErrorClickListener != null) {
            boolean tag = mOnEmptyOrErrorClickListener.onEmptyViewButtonClick(isEmptyButton);
            if (!tag) {
                loadData();
            }
        } else {
            loadData();
        }
        return false;
    }

    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (mShowLoadViewEnable && !mIsRefreshing && viewType == VIEW_TYPE_LOADING_MORE) {
            if (mAdapterStateView != null) {
                View view = mAdapterStateView.getView();
                return (VH) new PageHolder(view, 0);
            }
            return (VH) new PageHolder(parent);
        }
        return null;
    }

    public boolean isEnabled(RecyclerView.ViewHolder holder) {
        if (mShowLoadViewEnable && !mIsRefreshing && holder.getItemViewType() == VIEW_TYPE_LOADING_MORE) {
            return true;
        }
        return false;
    }

    public boolean onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (mShowLoadViewEnable && !mIsRefreshing && holder.getItemViewType() == VIEW_TYPE_LOADING_MORE) {
            if (mAdapterStateView != null) {
                mAdapterStateView.show();
            }
            return true;
        } else {
            return false;
        }
    }

    public int getItemViewType(int position) {
        if (mShowLoadViewEnable && !mIsRefreshing && ((getItemCount() >= PAGE_LIMIT || ignorePageLimit) && position == getItemCount() - 1)) {
            return VIEW_TYPE_LOADING_MORE;
        }
        return -1;
    }

    public int getItemCount() {
        int count = getData().size();
        if (hasLoadMoreCountInItemCount()) {
            count += 1;
        }
        return count;
    }

    /**
     * 在{@link #getItemCount()}是否包含加载更多的item项
     */
    public boolean hasLoadMoreCountInItemCount() {
        return mShowLoadViewEnable && !mIsRefreshing && (getData().size() >= PAGE_LIMIT || ignorePageLimit);
    }

    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        if (mRv != null) {
            mRv.removeOnScrollListener(mScrollListener);
        }
        mRv = recyclerView;
        mRv.addOnScrollListener(mScrollListener);
        RecyclerView.LayoutManager manager = mRv.getLayoutManager();
        if (manager instanceof GridLayoutManager) {
            GridLayoutManager gridLayoutManager = (GridLayoutManager) manager;
            int spanSize = gridLayoutManager.getSpanCount();
            gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
                @Override
                public int getSpanSize(int position) {
                    int dc = spanSizeLookup != null ? spanSizeLookup.getSpanSize(position) : 1;
                    if (isShowLoadMoreViewEnable()) {
                        int totalCount = getItemCount() - 1;
                        if (ignorePageLimit || totalCount >= PAGE_LIMIT) {
                            return position == totalCount ? spanSize : dc;
                        }
                    }
                    return dc;
                }
            });
        }
//        if (mEmptyView == null) {
//            mEmptyView = new RecyclerViewLoadingView(mRv.getContext());
//        }
//        if (mEmptyView.getParent() instanceof ViewGroup) {
//            ((ViewGroup) mEmptyView.getParent()).removeView(mEmptyView);
//        }
//        mEmptyView.attach(mRv);
    }

    /**
     * 设置自定义加载更多视图
     *
     * @param adapterStateView {@link AdapterStateView}需要实现该接口
     */
    public void setAdapterStateView(@NonNull AdapterStateView adapterStateView) {
        this.mAdapterStateView = adapterStateView;
        adapterStateView.getView().setOnClickListener(v -> {
            if (mShowLoadViewEnable && mAdapterStateView != null && mAdapterStateView.getState() != AdapterStateView.STATUS_REFRESHING
                    && mAdapterStateView.getState() != AdapterStateView.STATUS_LOADING_MORE && !mNoMoreData) {
                mPage += 1;
                loadData();
            }
        });
    }

    /**
     * 获取自定义加载更多视图
     */
    @Nullable
    public AdapterStateView getAdapterStateView() {
        return mAdapterStateView;
    }

    /**
     * 内部加载下一页操作，进行观察者模式
     */
    private void loadData() {
        if (getData().size() >= PAGE_LIMIT || ignorePageLimit) {
            loadMoreStart();
            if (pageLoadMoreListenerList != null) {
                for (PageLoadMoreListener l : pageLoadMoreListenerList) {
                    if (l != null) {
                        l.loadData(mPage);
                    }
                }
            }
        } else {
            if (getData().size() == 0) {
                pageReset();
                if (mEmptyView != null) {
                    mEmptyView.showLoading();
                }
            }
            if (pageLoadMoreListenerList != null) {
                for (PageLoadMoreListener l : pageLoadMoreListenerList) {
                    if (l != null) {
                        l.loadData(mPage);
                    }
                }
            }
        }
    }

    /**
     * 判断应该显示的视图类型
     *
     * @param data 新增的数据
     */
    private void checkShowLoadMoreState(List<T> data) {
        mIsRefreshing = false;
        if (data != null && data.size() > 0) {
            if (mPage == mStartPage) {
                checkIfEmpty();
            }
            if (mShowLoadViewEnable) {
                loadMoreFinish();
            }
        } else {
            if (mPage == mStartPage) {
                checkIfEmpty();
            } else if (mShowLoadViewEnable) {
                loadMoreNoMoreData();
                if (mPage - 1 >= mStartPage) {
                    mPage -= 1;
                }
            }
        }
        if (refreshLayout != null) {
            refreshLayout.finishRefresh(100);
            refreshLayout.finishLoadMore(100);
        }
    }

    /**
     * 判断是否应该显示的视图
     */
    private void checkIfEmpty() {
        if (mEmptyView != null) {
            if (getData().size() == 0) {
                mEmptyView.showEmpty();
            } else {
                mEmptyView.showContent();
            }
        }
    }

    /**
     * 获取上下文，有可能为null
     */
    @Nullable
    public Context getContext() {
        if (mContextWeak != null) {
            return mContextWeak.get();
        }
        return null;
    }

    public void setSpanSizeLookup(GridLayoutManager.SpanSizeLookup spanSizeLookup) {
        this.spanSizeLookup = spanSizeLookup;
    }

    /**
     * 新增一个加载下一页的监听事件
     *
     * @param pageLoadMoreListener {@link PageLoadMoreListener}
     */
    public void addPageLoadMoreListener(PageLoadMoreListener pageLoadMoreListener) {
        if (pageLoadMoreListener != null) {
            pageLoadMoreListenerList.add(pageLoadMoreListener);
        }
    }

    /**
     * 移除加载下一页的监听事件
     *
     * @param pageLoadMoreListener {@link PageLoadMoreListener}
     */
    public void removePageLoadMoreListener(PageLoadMoreListener pageLoadMoreListener) {
        if (pageLoadMoreListener != null) {
            pageLoadMoreListenerList.remove(pageLoadMoreListener);
        }
    }

    /**
     * 直接替换已有的data
     *
     * @param data 可以为null，已判断
     */
    public void setData(@Nullable List<T> data) {
        this.mData = data == null ? new ArrayList<>() : data;
        checkShowLoadMoreState(data);
        mAdapter.notifyDataSetChanged();
    }

    /**
     * 新增一个数组数据，一般分页的时候用这个
     *
     * @param data 可以为null，已判断
     */
    public void addData(@Nullable List<T> data) {
        if (mPage == mStartPage) {
            getData().clear();
        }
        if (data != null && data.size() > 0) {
            getData().addAll(data);
        }
        checkShowLoadMoreState(data);
        mAdapter.notifyDataSetChanged();
    }

    /**
     * 新增一个item数据
     *
     * @param itemData 可以为null，已判断
     */
    public void addData(@Nullable T itemData) {
        if (itemData != null) {
            getData().add(itemData);
            checkShowLoadMoreState(getData());
            mAdapter.notifyDataSetChanged();
        }
    }

    public boolean removeData(@Nullable T itemData) {
        return getData().remove(itemData);
    }

    @Nullable
    public T removeData(int position) {
        if (position >= 0 && position < getData().size()) {
            return getData().remove(position);
        }
        return null;
    }

    /**
     * 获取数据源
     */
    @NonNull
    public List<T> getData() {
        return mData == null ? mData = new ArrayList<>() : mData;
    }

    /**
     * 重新读取数据,相当于刷新
     */
    public void reLoadData(boolean clearData) {
        mNoMoreData = false;
        pageReset();
        if (clearData) {
            getData().clear();
        }
        loadData();
    }

    /**
     * 设置是否忽略分页加载时的每页条数限制
     *
     * @param ignore
     */
    public void setIgnorePageLimit(boolean ignore) {
        this.ignorePageLimit = ignore;
    }

    /**
     * 设置每页条数限制
     *
     * @param limit
     */
    public void setPageLimit(int limit) {
        this.PAGE_LIMIT = limit;
    }

    /**
     * 获取当前页码
     *
     * @return 页码
     */
    public int getPage() {
        return mPage;
    }

    public int getStartPage() {
        return mStartPage;
    }

    /**
     * 重置页面为开始状态 0 开始
     */
    public void pageReset() {
        mPage = mStartPage;
        if (mAdapterStateView != null) {
            mAdapterStateView.reset();
        }
        mNoMoreData = false;
    }

    /**
     * 设置起始页 需要从第几页开始，担心有的是以 0 开始，有的是 1 开始
     */
    public void setStartPage(int startPage) {
        this.mStartPage = startPage;
        pageReset();
    }

    /**
     * 清除数据源
     */
    public void clearData() {
        if (mData != null) {
            mData.clear();
        }
    }

    /**
     * 重置LoadingMoreView
     */
    public void loadMoreReset() {
        if (mAdapterStateView != null) {
            mAdapterStateView.reset();
        }
    }

    /**
     * LoadMoreView开始显示为加载更多中的状态
     */
    public void loadMoreStart() {
        if (mAdapterStateView != null) {
            mAdapterStateView.loadMoreStart();
        }
    }

    /**
     * 加载下一页 加载完毕
     */
    public void loadMoreFinish() {
        mNoMoreData = false;
        if (mAdapterStateView != null) {
            mAdapterStateView.loadMoreFinish();
        }
    }

    /**
     * 加载下一页 没有更多数据，全部加载完毕
     */
    public void loadMoreNoMoreData() {
        mNoMoreData = true;
        if (mAdapterStateView != null) {
            mAdapterStateView.loadMoreNoMoreData();
        }
    }

    public final void onRefresh(@NonNull RefreshLayout refreshLayout) {
        if (this.refreshLayout == null) {
            this.refreshLayout = refreshLayout;
        }
        mIsRefreshing = true;
        reLoadData(false);
    }

    public final void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        if (this.refreshLayout == null) {
            this.refreshLayout = refreshLayout;
        }
        if (mShowLoadViewEnable) {
            throw new IllegalArgumentException("如果你要使用RefreshLayout的loadMore，请先关闭这里的loadMore，通过设置setShowLoadMoreViewEnable(false)方法进行关闭");
        }
        mPage += 1;
        loadData();
    }

    /**
     * 显示Loading ProgressBar，具体查看{@link MryEmptyView}
     */
    public void showLoading() {
        if (mEmptyView != null) {
            mEmptyView.showLoading();
        }
    }

    /**
     * 显示Loading ProgressBar，具体查看{@link MryEmptyView}
     */
    public void showContent() {
        if (mEmptyView != null) {
            mEmptyView.showContent();
        }
    }

    /**
     * 显示空视图，具体查看{@link MryEmptyView}
     */
    public void showEmpty() {
        if (mEmptyView != null) {
            mEmptyView.showEmpty();
        }
    }

    /**
     * 显示错误视图，具体查看{@link MryEmptyView}
     */
    public void showError(CharSequence errorMsg) {
        if (mEmptyView != null) {
            mEmptyView.showError(errorMsg);
        }
    }

    public void setEmptyViewEmptyResId(int emptyResId) {
        if (mEmptyView != null) {
            mEmptyView.setEmptyResId(emptyResId);
        }
    }

    /**
     * 显示空视图时，设置空视图显示提示文字
     * 具体查看{@link MryEmptyView}
     */
    public void setEmptyText(CharSequence emptyBtnText) {
        if (mEmptyView != null) {
            mEmptyView.setEmptyText(emptyBtnText);
        }
    }

    public void setEmptyViewErrorResId(int errorResId) {
        if (mEmptyView != null) {
            mEmptyView.setErrorResId(errorResId);
        }
    }

    /**
     * 显示空视图时，设置空视图的是否显示button，不为null和空串的情况不显示，需要显示的，需要设置具体的值
     * 具体查看{@link MryEmptyView}
     */
    public void setEmptyViewEmptyButtonText(CharSequence emptyButtonText) {
        if (mEmptyView != null) {
            mEmptyView.setEmptyBtnText(emptyButtonText);
        }
    }

    /**
     * 显示错误视图时，设置错误视图显示button的文字
     * 具体查看{@link MryEmptyView}
     */
    public void setEmptyViewErrorButtonText(CharSequence errorButtonText) {
        if (mEmptyView != null) {
            mEmptyView.setErrorBtnText(errorButtonText);
        }
    }

    /**
     * 具体查看{@link MryEmptyView},attach一个ViewGroup，用于显示视图，最好是FrameLayout
     */
    public void emptyAttachView(ViewGroup rootView) {
        emptyAttachView(rootView, true);
    }

    /**
     * 显示Loading ProgressBar，具体查看{@link MryEmptyView}，最好是FrameLayout
     */
    public void emptyAttachView(ViewGroup rootView, boolean showLoading) {
        if (mEmptyView != null && rootView != null) {
            mEmptyView.attach(rootView);
            if (showLoading) {
                mEmptyView.showLoading();
            }
        }
    }

    public void setOnEmptyClickListener(MryEmptyView.OnEmptyOrErrorClickListener onEmptyClickListener) {
        this.mOnEmptyOrErrorClickListener = onEmptyClickListener;
    }

    /**
     * 获取空视图容器
     */
    @NonNull
    public MryEmptyView getEmptyView() {
        return mEmptyView;
    }

    /**
     * 设置是否分页加载
     *
     * @param showLoadMoreView true：进行分页加载   false：不进行分页加载
     */
    public void setShowLoadMoreViewEnable(boolean showLoadMoreView) {
        this.mShowLoadViewEnable = showLoadMoreView;
    }

    /**
     * 是否分页加载
     *
     * @return true：进行分页加载   false：不进行分页加载
     */
    public boolean isShowLoadMoreViewEnable() {
        return mShowLoadViewEnable;
    }
}
