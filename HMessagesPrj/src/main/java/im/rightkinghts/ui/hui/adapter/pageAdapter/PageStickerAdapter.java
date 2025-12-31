package im.rightkinghts.ui.hui.adapter.pageAdapter;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.decoration.StickyXDecoration;
import im.rightkinghts.ui.decoration.ClickInfo;
import im.rightkinghts.ui.decoration.cache.CacheUtil;
import im.rightkinghts.ui.decoration.listener.GroupXListener;
import im.rightkinghts.ui.decoration.listener.OnGroupClickListener;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/3 14:30
 * last-modify-date:  2019/12/3 14:30
 * description: 带有顶部悬浮功能的adapter，通过实现abstract方法来进行操作
 */
public abstract class PageStickerAdapter<T, VH extends PageHolder> extends PageSelectionAdapter<T, VH> implements GroupXListener,
        OnGroupClickListener {

    //sticker 分组名的缓存
    private CacheUtil<String> mStickerCache;
    //attatch的RecyclerView
    private RecyclerView mRv;
    //悬浮stickerView的高度
    private int mStickerHeight;
    //是否已经添加了悬浮的sticker
    private boolean mHasAddStickerDeration;
    //自动添加悬浮的sticker
    private boolean mAutoAddSticker = true;

    private CacheUtil<PageHolder> mStickerHeaderCache;

    public PageStickerAdapter(Context context) {
        super(context);
        mStickerCache = new CacheUtil<>();
        mStickerHeaderCache = new CacheUtil<>();
    }

    /**
     * 获取需要悬浮的sticker的分组名
     *
     * @param position position
     * @param item     当前position的数据
     * @return 分组名 可以返回null
     */
    protected abstract String getStickerName(int position, @NonNull T item);

    /**
     * 获取需要显示stickerView
     *
     * @param position position
     * @param item     当前position的数据
     * @return View 可以返回null
     */
    protected abstract View getStickerHeader(int position, @NonNull T item);

    /**
     * 绑定stickerHeaderView的数据
     *
     * @param holder   {@link PageHolder}
     * @param position position
     * @param item     当前position的数据
     */
    protected abstract void onBindStickerHeaderHolder(@NonNull PageHolder holder, int position, @NonNull T item);

    /**
     * 清除缓存的sticker 分组名信息
     */
    private void cleanCache() {
        if (mStickerCache == null) {
            mStickerCache = new CacheUtil<>();
        } else {
            mStickerCache.clean();
        }
        if (mStickerHeaderCache == null) {
            mStickerHeaderCache = new CacheUtil<>();
        } else {
            mStickerHeaderCache.clean();
        }
    }

    /**
     * 内部开始设置
     */
    private void setStickerDeration() {
        if (mAutoAddSticker && mRv != null && !mHasAddStickerDeration) {
            mHasAddStickerDeration = true;
            mRv.addItemDecoration(getDefaultStickerDecoration(mStickerHeight));
        }
    }

    @Override
    public void notifyDataSetChanged() {
        super.notifyDataSetChanged();
        cleanCache();
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        mRv = recyclerView;
        setStickerDeration();
    }

    @Override
    public void reLoadData() {
        super.reLoadData();
        cleanCache();
    }

    /**
     * 获取stickerView分组的View，可以返回null
     *
     * @param position 位置
     */
    @Override
    public final View getGroupView(int position) {
        View view = null;
        if (position >= 0 && position < getData().size()) {
            final T item = getData().get(position);
            final PageHolder holder;
            if (mStickerHeaderCache.get(position) == null) {
                view = getStickerHeader(position, item);
                holder = new PageHolder(view);
                mStickerHeaderCache.put(position, holder);
            } else {
                holder = mStickerHeaderCache.get(position);
                view = holder.itemView;
            }
            onBindStickerHeaderHolder(holder, position, item);
        }
        return view;
    }

    /**
     * 获取stickerView的分组名称，依照这个来进行分组，不能返回null，不会崩溃，但达不到预期的效果
     *
     * @param position 位置
     * @return 分组名
     */
    @Override
    public final String getGroupName(int position) {
        String name = null;
        int count = getItemCount();
        if (position >= 0 && position < count) {
            name = mStickerCache.get(position);
            if (name == null) {
                if (position < getData().size()) {
                    name = getStickerName(position, getItem(position));
                }
                if (name == null) {
                    name = getGroupName(position - 1);
                }
                try {
                    mStickerCache.put(position, name == null ? "" : name);
                } catch (Exception e) {
                    FileLog.e(TAG + " =====> " + e.getMessage());
                }
            }
        }
        return name;
    }

    /**
     * stickerView的点击事件，如果想要点击事件，需要重写该方法
     *
     * @param position 位置
     * @param viewId   viewId {@link ClickInfo } ，有可能为{@link View#NO_ID}
     */
    @Override
    public void onClick(int position, int viewId) {
    }

    /**
     * 获取stickerView的高度
     */
    public int getStickerHeight() {
        return mStickerHeight;
    }

    /**
     * 悬浮stickerView的高度
     *
     * @param stickerHeight 高度
     */
    public PageStickerAdapter<T, VH> setStickerHeight(int stickerHeight) {
        this.mStickerHeight = stickerHeight;
        return this;
    }

    /**
     * 设置是否自动添加悬浮的sticker
     *
     * @param autoAddSticker true：自动添加   false：手动添加
     */
    public PageStickerAdapter<T, VH> setAutoAddSticker(boolean autoAddSticker) {
        this.mAutoAddSticker = autoAddSticker;
        return this;
    }

    /**
     * 设置是否自动添加悬浮的sticker
     *
     * @param stickerHeight {@link #mStickerHeight} 悬浮stickerView的高度
     */
    public StickyXDecoration getDefaultStickerDecoration(int stickerHeight) {
        return getDefaultStickerDecoration(stickerHeight, true);
    }

    /**
     * 设置是否自动添加悬浮的sticker
     *
     * @param stickerHeight {@link #mStickerHeight} 悬浮stickerView的高度
     * @param isDpValue     是否为dp值    true：是   false：否
     */
    public StickyXDecoration getDefaultStickerDecoration(int stickerHeight, boolean isDpValue) {
        this.mStickerHeight = stickerHeight;
        StickyXDecoration.Builder decorationBuilder = StickyXDecoration.Builder
                .init(this)
                .setOnClickListener(this)
                .setGroupBackground(Theme.getColor(Theme.key_list_decorationBackground));
        if (stickerHeight > 0) {
            decorationBuilder.setGroupHeight(isDpValue ? AndroidUtilities.dp(stickerHeight) : stickerHeight);
        }
        return decorationBuilder.build();
    }

    @Override
    public void destroy() {
        super.destroy();
        cleanCache();
        mRv = null;
    }
}
