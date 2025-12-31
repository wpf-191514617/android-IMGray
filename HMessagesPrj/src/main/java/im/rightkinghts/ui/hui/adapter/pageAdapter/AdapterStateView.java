package im.rightkinghts.ui.hui.adapter.pageAdapter;

import android.content.Context;
import android.view.View;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/11/30 16:41
 * last-modify-date:  2019/11/30 16:41
 * description: adapter加载更多的接口类
 */
public interface AdapterStateView {

    int STATUS_DEFAULT = 0;
    int STATUS_REFRESHING = 1;
    int STATUS_REFRESH_FAILED = 2;
    int STATUS_LOADING_MORE = 3;
    int STATUS_LOAD_MORE_FAILED = 4;
    int STATUS_LOAD_MORE_COMMPLETED = 5;

    Context getContexts();

    View getView();

    void show();

    void updateState(int state);

    int getState();

    void reset();

    void loadMoreStart();

    void loadMoreFinish();

    void loadMoreFailed(CharSequence failedReason);

    void loadMoreNoMoreData();
}
