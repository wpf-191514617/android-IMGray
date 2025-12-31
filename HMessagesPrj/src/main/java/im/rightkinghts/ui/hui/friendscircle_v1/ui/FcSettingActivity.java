package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.view.View;

import com.bjz.comm.net.bean.BResponse;
import com.bjz.comm.net.bean.FCEntitysRequest;
import com.bjz.comm.net.bean.FcIgnoreUserBean;
import com.bjz.comm.net.bean.RespFcIgnoreBean;
import com.bjz.comm.net.factory.ApiFactory;
import com.bjz.comm.net.utils.RxHelper;

import java.util.ArrayList;

import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.hui.friendscircle_v1.base.CommFcListActivity;
import im.rightkinghts.ui.hviews.MrySwitch;
import io.reactivex.Observable;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;

/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/9/21 16:36
 * @last-modify-date: 2020/9/21 16:36
 * @description:朋友圈隐私设置
 */
public class FcSettingActivity extends CommFcListActivity {
    private long userId;
    private static final String TAG = FcSettingActivity.class.getSimpleName();
    private MrySwitch mSwitchLookOtherFc;//是否看他的朋友圈
    private MrySwitch mSwitchLookMyFc;//是否看我的朋友圈
    private int sex;//1男 2女

    public FcSettingActivity(long userId, int sex) {
        this.userId = userId;
        this.sex = sex;
    }

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_friends_cricle_setting;
    }

    protected void initActionBar() {
        actionBar.setTitle(LocaleController.getString("friends_circle_setting", R.string.friends_circle_setting));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    @Override
    protected void initView() {
        initActionBar();
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        ColorTextView txt_report1 = (ColorTextView) fragmentView.findViewById(R.id.txt_report1);
        ColorTextView txt_report2 = (ColorTextView) fragmentView.findViewById(R.id.txt_report2);
        if (sex != 0) {
            if (sex == 1) {
                txt_report1.setText(LocaleController.getString(R.string.friendscircle_dont_let_him_look));
                txt_report2.setText(LocaleController.getString(R.string.friendscircle_dont_look_him));
            } else if (sex == 2) {
                txt_report1.setText(LocaleController.getString(R.string.friendscircle_dont_let_her_look));
                txt_report2.setText(LocaleController.getString(R.string.friendscircle_dont_look_her));
            }

        }

        mSwitchLookMyFc = ((MrySwitch) fragmentView.findViewById(R.id.switch_look_me));
        mSwitchLookOtherFc = ((MrySwitch) fragmentView.findViewById(R.id.switch_look_other));

        mSwitchLookMyFc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mSwitchLookMyFc.isChecked()) {
                    ArrayList<FcIgnoreUserBean> ignores = new ArrayList<>();
                    ignores.add(new FcIgnoreUserBean(userId, 1));
                    doDeleteIgnoreUser(ignores);
                } else {
                    ArrayList<FcIgnoreUserBean> ignores = new ArrayList<>();
                    ignores.add(new FcIgnoreUserBean(userId, 1));
                    doAddIgnoreUser(ignores);
                }
            }
        });

        mSwitchLookOtherFc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mSwitchLookOtherFc.isChecked()) {
                    ArrayList<FcIgnoreUserBean> ignores = new ArrayList<>();
                    ignores.add(new FcIgnoreUserBean(userId, 2));
                    doDeleteIgnoreUser(ignores);
                } else {
                    ArrayList<FcIgnoreUserBean> ignores = new ArrayList<>();
                    ignores.add(new FcIgnoreUserBean(userId, 2));
                    doAddIgnoreUser(ignores);
                }
            }
        });
    }

    @Override
    public void doAddIgnoreUserSucc(ArrayList<FcIgnoreUserBean> ignores, String msg) {
        doSetIgnoreUserAfterViewChange(true, ignores);
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.fcIgnoreUser, TAG, ignores);
    }

    @Override
    public void doAddIgnoreUserFailed(String msg) {
    }

    @Override
    public void doDeleteIgnoreUserSucc(ArrayList<FcIgnoreUserBean> ignores, String msg) {
        doSetIgnoreUserAfterViewChange(false, ignores);
    }

    @Override
    public void doDeleteIgnoreUserFiled(String msg) {
    }

    protected void doSetIgnoreUserAfterViewChange(boolean isIgnore, ArrayList<FcIgnoreUserBean> ignores) {
        if (ignores != null && ignores.size() > 0) {
            FcIgnoreUserBean ignoreUserBean = ignores.get(0);
            if (ignoreUserBean != null) {
                int look = ignoreUserBean.getLook();
                if (look == 1) {
                    mSwitchLookMyFc.setChecked(isIgnore, true);
                } else if (look == 2) {
                    mSwitchLookOtherFc.setChecked(isIgnore, true);
                }
            }
        }
    }

    @Override
    protected void initData() {
        getFcIgnoreSetting();
    }

    private void getFcIgnoreSetting() {
        Observable<BResponse<RespFcIgnoreBean>> observable = ApiFactory.getInstance().getApiMomentForum().getUserIgnoreSetting(userId);
        RxHelper.getInstance().sendRequest(TAG, observable, response -> {
            if (response.isState()) {//请求成功
                RespFcIgnoreBean data = response.Data;
                if (data != null) {
                    mSwitchLookMyFc.setChecked(data.isLookMe(), true);
                    mSwitchLookOtherFc.setChecked(data.isLookOther(), true);
                }
            } else {//请求失败

            }
        }, throwable -> {

        });
    }

    @Override
    public void onInputReplyContent(String content, ArrayList<FCEntitysRequest> atUserBeanList) {

    }
}
