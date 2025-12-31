package im.rightkinghts.ui.hui.adapter.pageAdapter;

import android.content.Context;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.hviews.MryEmptyView;

/**
 * Copyright (C), 2019,
 * <p>
 * author: supre
 * last-modifier: supre
 * version: 1.0
 * create-date:  2019/12/2 14:30
 * last-modify-date:  2019/12/2 14:30
 * description: 一般的adapter，通过实现abstract方法来进行操作
 * 另外，不能直接调用{@link #getItemCount()}方法，需要{@link #getData()}来判断数据
 * 另外，通过{@link #emptyAttachView(ViewGroup)}来显示第一次进入时的中间显示加载progressBar
 * {@link #showLoading()}{@link #showContent()}{@link #showEmpty()}{@link #showError(CharSequence)}
 * 通过重写{@link #loadData(int)} 来加载下一页
 */
public abstract class PageSelectionAdapter<T, VH extends PageHolder> extends RecyclerListView.SelectionAdapter implements PageLoadMoreListener, OnRefreshLoadMoreListener, MryEmptyView.OnEmptyOrErrorClickListener {

    public static final String TAG = "PageSelectionAdapter";

    protected PageAdapterHelper<T, VH> mHelper;

    public PageSelectionAdapter(Context context) {
        mHelper = new PageAdapterHelper<>(context, this);
        mHelper.addPageLoadMoreListener(this);
        mHelper.setOnEmptyClickListener(this);
    }

    /**
     * 为子类提供的创建ViewHolder的抽象方法
     *
     * @param parent   parent
     * @param viewType {@link #getItemViewType(int)}
     */
    @NonNull
    public abstract VH onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType);

    /**
     * 为子类提供的bingViewHolder抽象方法
     *
     * @param holder   {@link PageHolder}
     * @param position 位置
     * @param item     该position的item
     */
    public abstract void onBindViewHolderForChild(@NonNull VH holder, int position, @NonNull T item);

    /**
     * 子类的获取itemViewType
     *
     * @param position 位置
     */
    protected int getItemViewTypeForChild(int position) {
        return super.getItemViewType(position);
    }

    /**
     * item是否可点击
     *
     * @param holder holder
     */
    protected boolean isEnableForChild(@NonNull VH holder) {
        return true;
    }

    @NonNull
    @Override
    public final VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        VH vh = null;
        if (mHelper != null) {
            vh = mHelper.onCreateViewHolder(parent, viewType);
        }
        if (vh == null) {
            vh = onCreateViewHolderForChild(parent, viewType);
        }
        return vh;
    }

    @Override
    public final boolean isEnabled(RecyclerView.ViewHolder holder) {
        boolean enable = true;
        if (mHelper != null) {
            enable = mHelper.isEnabled(holder);
        }
        if (!enable) {
            enable = isEnableForChild((VH) holder);
        }
        return enable;
    }

    @Override
    public final void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        boolean tag = false;
        if (mHelper != null) {
            tag = mHelper.onBindViewHolder(holder, position);
        }
        if (!tag && position >= 0 && position < getData().size()) {
            try {
                onBindViewHolderForChild((VH) holder, position, getData().get(position));
            } catch (Exception e) {
                FileLog.e(TAG + " =======> e = " + e.getMessage());
            }
        }
    }

    @Override
    public final int getItemViewType(int position) {
        int itemViewType = -1;
        if (mHelper != null) {
            itemViewType = mHelper.getItemViewType(position);
        }
        if (itemViewType != -1) {
            return itemViewType;
        }
        return getItemViewTypeForChild(position);
    }

    /**
     * 判断数据数量用{@link #getDataCount()}
     */
    @Override
    public final int getItemCount() {
        if (mHelper != null) {
            return mHelper.getItemCount();
        }
        return 0;
    }

    public int getDataCount() {
        return getData().size();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        if (mHelper != null) {
            mHelper.onAttachedToRecyclerView(recyclerView);
        }
    }

    /**
     * 在{@link #getItemCount()}是否包含加载更多的item项
     */
    public boolean hasLoadMoreCountInItemCount() {
        if (mHelper != null) {
            return mHelper.hasLoadMoreCountInItemCount();
        }
        return false;
    }

    /**
     * 获取当前位置上的item数据
     *
     * @param position position
     * @return 可能为空
     */
    @Nullable
    public T getItem(int position) {
        if (position >= 0 && position < getData().size()) {
            return getData().get(position);
        }
        return null;
    }

    /**
     * 设置自定义加载更多视图
     *
     * @param adapterStateView {@link AdapterStateView}需要实现该接口
     */
    public void setAdapterStateView(@NonNull AdapterStateView adapterStateView) {
        if (mHelper != null) {
            mHelper.setAdapterStateView(adapterStateView);
        }
    }

    /**
     * 获取自定义加载更多视图
     */
    @Nullable
    public AdapterStateView getAdapterStateView() {
        if (mHelper != null) {
            return mHelper.getAdapterStateView();
        }
        return null;
    }

    /**
     * 添加加载更多的监听事件
     *
     * @param pageLoadMoreListener {@link PageLoadMoreListener}
     */
    public void setPageLoadMoreListener(PageLoadMoreListener pageLoadMoreListener) {
        if (mHelper != null) {
            mHelper.addPageLoadMoreListener(pageLoadMoreListener);
        }
    }

    public void setSpanSizeLookup(GridLayoutManager.SpanSizeLookup spanSizeLookup) {
        if (mHelper != null) {
            mHelper.setSpanSizeLookup(spanSizeLookup);
        }
    }

    /**
     * 直接替换已有的data
     *
     * @param data
     */
    public void setData(@Nullable List<T> data) {
        if (mHelper != null) {
            mHelper.setData(data);
        }
    }

    /**
     * 新增一个数组数据，一般分页的时候用这个
     *
     * @param data 可以为null，已判断
     */
    public void addData(@Nullable List<T> data) {
        if (mHelper != null) {
            mHelper.addData(data);
        }
    }

    /**
     * 新增一个item数据
     *
     * @param itemData 可以为null，已判断
     */
    public void addData(@Nullable T itemData) {
        if (mHelper != null) {
            mHelper.addData(itemData);
        }
    }

    public boolean removeData(@Nullable T itemData) {
        if (mHelper != null) {
            return mHelper.removeData(itemData);
        }
        return false;
    }

    @Nullable
    public T removeData(int position) {
        if (mHelper != null) {
            return mHelper.removeData(position);
        }
        return null;
    }

    /**
     * 获取上下文，有可能为null
     */
    @NonNull
    public Context getContext() {
        Context context = null;
        if (mHelper != null) {
            context = mHelper.getContext();
        }
        if (context == null) {
            //不能拿来用于显示Dialog
            context = ApplicationLoader.applicationContext;
        }
        return context;
    }

    /**
     * 获取数据源
     */
    @NonNull
    public List<T> getData() {
        return mHelper == null ? new ArrayList<>() : mHelper.getData();
    }

    /**
     * 重新读取数据,相当于刷新
     */
    public void reLoadData() {
        if (mHelper != null) {
            mHelper.reLoadData(true);
        }
    }

    /**
     * 设置是否忽略分页加载时的每页条数限制
     *
     * @param ignore
     */
    public void setIgnorePageLimit(boolean ignore) {
        if (mHelper != null) {
            mHelper.setIgnorePageLimit(ignore);
        }
    }

    /**
     * 设置每页条数限制
     *
     * @param limit
     */
    public void setPageLimit(int limit) {
        if (mHelper != null) {
            mHelper.setPageLimit(limit);
        }
    }

    /**
     * 获取当前页码
     *
     * @return 页码
     */
    public int getPage() {
        return mHelper == null ? Constants.PAGE_START_OFFSET : mHelper.getPage();
    }

    public int getStartPage() {
        return mHelper == null ? Constants.PAGE_START_OFFSET : mHelper.getStartPage();
    }

    /**
     * 重置页面为开始状态 0 开始
     */
    public void pageReset() {
        if (mHelper != null) {
            mHelper.pageReset();
        }
    }

    public void setStartPage(int startPage) {
        if (mHelper != null) {
            mHelper.setStartPage(startPage);
        }
    }

    /**
     * 清除数据源
     */
    public void clearData() {
        if (mHelper != null) {
            mHelper.clearData();
        }
    }

    /**
     * 加载下一页 加载完毕
     */
    public void loadMoreFinish() {
        if (mHelper != null) {
            mHelper.loadMoreFinish();
        }
    }

    /**
     * 加载下一页 没有更多数据，全部加载完毕
     */
    public void loadMoreNoMoreData() {
        if (mHelper != null) {
            mHelper.loadMoreNoMoreData();
        }
    }

    /**
     * 显示Loading ProgressBar，具体查看{@link MryEmptyView}
     */
    public void showLoading() {
        if (mHelper != null) {
            mHelper.showLoading();
        }
    }

    /**
     * 显示Loading ProgressBar，具体查看{@link MryEmptyView}
     */
    public void showContent() {
        if (mHelper != null) {
            mHelper.showContent();
        }
    }

    /**
     * 显示空视图，具体查看{@link MryEmptyView}
     */
    public void showEmpty() {
        if (mHelper != null) {
            mHelper.showEmpty();
        }
    }

    /**
     * 显示错误视图，具体查看{@link MryEmptyView}
     */
    public void showError(CharSequence errorMsg) {
        if (mHelper != null) {
            mHelper.showError(errorMsg);
        }
    }

    public void setEmptyViewEmptyResId(int emptyResId) {
        if (mHelper != null) {
            mHelper.setEmptyViewEmptyResId(emptyResId);
        }
    }

    /**
     * 显示空视图时，设置空视图显示提示文字
     * 具体查看{@link MryEmptyView}
     */
    public void setEmptyViewEmptyText(CharSequence emptyBtnText) {
        if (mHelper != null) {
            mHelper.setEmptyText(emptyBtnText);
        }
    }

    public void setEmptyViewErrorResId(int errorResId) {
        if (mHelper != null) {
            mHelper.setEmptyViewErrorResId(errorResId);
        }
    }

    /**
     * 显示空视图时，设置空视图的是否显示button，不为null和空串的情况不显示，需要显示的，需要设置具体的值
     * 具体查看{@link MryEmptyView}
     */
    public void setEmptyViewEmptyButtonText(CharSequence emptyBtnText) {
        if (mHelper != null) {
            mHelper.setEmptyViewEmptyButtonText(emptyBtnText);
        }
    }

    /**
     * 显示错误视图时，设置错误视图显示button的文字
     * 具体查看{@link MryEmptyView}
     */
    public void setEmptyViewErrorButtonText(CharSequence emptyBtnText) {
        if (mHelper != null) {
            mHelper.setEmptyViewErrorButtonText(emptyBtnText);
        }
    }

    /**
     * 显示Loading ProgressBar，具体查看{@link MryEmptyView}，最好是FrameLayout
     */
    public void emptyAttachView(ViewGroup rootView) {
        emptyAttachView(rootView, true);
    }

    /**
     * 显示Loading ProgressBar，具体查看{@link MryEmptyView}，最好是FrameLayout
     */
    public void emptyAttachView(ViewGroup rootView, boolean showLoading) {
        if (mHelper != null) {
            mHelper.emptyAttachView(rootView, showLoading);
        }
    }

    /**
     * 参考
     * {@link PageAdapterHelper#onEmptyViewButtonClick(boolean)}
     * {@link MryEmptyView.OnEmptyOrErrorClickListener#onEmptyViewButtonClick(boolean)}
     *
     * @param isEmptyButton 是否为显示空视图时的button的点击  true：是   false：不是，为错误视图时button的点击事件
     *                      <p>
     *                      <p>
     *                      修复点击会造成重复2次调用{@link #loadData(int)}进而导致重复请求发生的问题
     * @last-modify-date: 2020/09/08 15:19
     * @last-modifier: supre
     */
    @Override
    public boolean onEmptyViewButtonClick(boolean isEmptyButton) {
//        pageReset();
//        loadData(getStartPage());
        return false;
    }

    /**
     * 获取空视图容器
     */
    @Nullable
    public MryEmptyView getEmptyView() {
        return mHelper != null ? mHelper.getEmptyView() : null;
    }

    /**
     * 设置是否分页加载
     *
     * @param showLoadMoreView true：进行分页加载   false：不进行分页加载
     */
    public void setShowLoadMoreViewEnable(boolean showLoadMoreView) {
        if (mHelper != null) {
            mHelper.setShowLoadMoreViewEnable(showLoadMoreView);
        }
    }

    /**
     * 是否分页加载
     *
     * @return true：进行分页加载   false：不进行分页加载
     */
    public boolean isShowLoadMoreViewEnable() {
        if (mHelper != null) {
            return mHelper.isShowLoadMoreViewEnable();
        }
        return true;
    }


    @Override
    public final void onRefresh(@NonNull RefreshLayout refreshLayout) {
        if (mHelper != null) {
            mHelper.onRefresh(refreshLayout);
        }
    }

    @Override
    public final void onLoadMore(@NonNull RefreshLayout refreshLayout) {
        if (mHelper != null) {
            mHelper.onLoadMore(refreshLayout);
        }
    }

    /**
     * 加载下一页数据，需要分页加载的，需要override
     *
     * @param page 当前页码
     */
    @Override
    public void loadData(int page) {
    }

    public void destroy() {
        if (mHelper != null) {
            mHelper.destroy();
            mHelper = null;
        }
    }
}
