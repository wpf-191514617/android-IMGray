package im.rightkinghts.ui.hui.adapter.pageAdapter;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/2 13:39
 * last-modify-date:  2019/12/2 13:39
 * description: {@link PageSelectionAdapter}分页加载监听
 */
public interface PageLoadMoreListener {

    /**
     * 根据页码加载数据
     *
     * @param page 页码
     */
    void loadData(int page);
}
