package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import androidx.recyclerview.widget.LinearLayoutManager;

import butterknife.BindView;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.friendscircle_v1.adapter.WhoCanWatchAdapter;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcActivity;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2021/1/7 20:19
 * @last-modify-date: 2021/1/7 20:19
 * @description: 发表朋友圈时的谁可以看页面
 */
public class WhoCanWatchActivity extends CommFcActivity {

    @BindView(R.id.rv)
    RecyclerListView rv;

    private WhoCanWatchAdapter adapter;


    @Override
    protected int getLayoutRes() {
        return R.layout.activity_fc_who_can_watch;
    }

    @Override
    protected void initView() {
        useButterKnife();
        rv.setLayoutManager(new LinearLayoutManager(getParentActivity()));
//        adapter = new WhoCanWatchAdapter(getParentActivity());
    }

    @Override
    protected void initData() {

    }
}
