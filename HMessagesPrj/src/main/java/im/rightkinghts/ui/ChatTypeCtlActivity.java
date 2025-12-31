package im.rightkinghts.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;

/**
 * Copyright (C), 2020,
 *
 *
 * @version: 1.0
 * @create-date: 2020/08/18 10:48
 * @description: 编辑群或者频道 公开或者私密
 */
public class ChatTypeCtlActivity extends BaseFragment {


    public ChatTypeCtlActivity(int chatId) {
        super();

    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
    }


    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_chat_type_ctl_layout, null, false);
        useButterKnife();

        initActionBar();

        return fragmentView;
    }


    private void initActionBar() {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("群组类型");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
    }

    @Override
    public void onResume() {
        super.onResume();
    }


    /**
     * 切换群组公开和私有
     *
     * @param isPrivacy
     */
    public void changeChatPublicPrivate(boolean isPrivacy) {

    }

}
