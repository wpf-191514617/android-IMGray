package im.rightkinghts.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.TimeUtils;

import java.util.Calendar;
import java.util.Date;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.TimeWheelPickerDialog;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/5/27 12:01
 * @description: 选择生日界面
 */

public class SelectBirthdayActivity extends BaseFragment {

    private int item_done = 1;
    private TLRPCContacts.CL_userFull_v1 userFull;
    private TimeWheelPickerDialog.Builder mTimePickerBuilder;
    private Date selectedDate;
    private MryTextView tvBirthday;

    public SelectBirthdayActivity(TLRPCContacts.CL_userFull_v1 userFull) {
        this.userFull = userFull;
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_select_birthday, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initView();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString(R.string.SelectBirthday));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == item_done) {
                    if (userFull == null || userFull.getExtendBean() == null) {
                        return;
                    }
                    Date birthday = new Date((long) userFull.getExtendBean().birthday * 1000);
                    if (!isTheSameDay(birthday, selectedDate)) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                        builder.setTitle(LocaleController.getString(R.string.AppName));
                        builder.setMessage(LocaleController.getString(R.string.UserBirthOnlyCanModifyOnceContuine));
                        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
                        builder.setPositiveButton(LocaleController.getString(R.string.Confirm), (dialog, which) -> updateUserExtraInformation());
                        showDialog(builder.create());
                    } else {
                        finishFragment();
                    }
                }
            }
        });
        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(item_done, LocaleController.getString(R.string.Done));
    }

    private void initView() {
        RelativeLayout rlBirthdayContainer = fragmentView.findViewById(R.id.rl_birthday_container);
        rlBirthdayContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        rlBirthdayContainer.setOnClickListener(v -> showSelectBirthDialog());
        tvBirthday = fragmentView.findViewById(R.id.tv_birthday);
        TextView tv_birthday_prefix = fragmentView.findViewById(R.id.tv_birthday_prefix);
        tv_birthday_prefix.setText(LocaleController.getString("Birthday", R.string.Birthday));
        TextView tvBirthdayTips = fragmentView.findViewById(R.id.tv_birthday_tips);
        tvBirthdayTips.setText(LocaleController.getString("BirthdayTips", R.string.BirthdayTips));

        if (userFull != null && userFull.getExtendBean() != null) {
            selectedDate = new Date((long) userFull.getExtendBean().birthday * 1000);
            tvBirthday.setText(TimeUtils.millis2String(selectedDate.getTime(), LocaleController.getString("yyyy.mm.dd", R.string.formatterYear2)));
        }
    }

    /**
     * 显示选择出生日期的对话框
     */
    private void showSelectBirthDialog() {
        if (mTimePickerBuilder == null) {
            mTimePickerBuilder = TimeWheelPickerDialog.getDefaultBuilder(getParentActivity(), (date, v) -> {
                selectedDate = date;
                tvBirthday.setText(TimeUtils.millis2String(selectedDate.getTime(), LocaleController.getString("yyyy.mm.dd", R.string.formatterYear2)));
            });
        }
        if (selectedDate != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(selectedDate);
            mTimePickerBuilder.setDate(calendar);
        } else {
            mTimePickerBuilder.setDate(Calendar.getInstance());
        }
        showDialog(mTimePickerBuilder.build());
    }

    /**
     * 更新用户的出生，性别等信息
     */
    private void updateUserExtraInformation() {
        TLRPCLogin.TL_account_updateUserDetail req = new TLRPCLogin.TL_account_updateUserDetail();
        req.birthday = (int) (selectedDate.getTime() / 1000);
        if (req.birthday == 0) return;
        getConnectionsManager().bindRequestToGuid(getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                if (error.text != null) {
                    if (error.text.contains("ALREDY_CHANGE")) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                        builder.setTitle(LocaleController.getString(R.string.AppName));
                        builder.setMessage(LocaleController.getString(R.string.YouHadModifiedOnceCannotModifyAgain));
                        builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
                        showDialog(builder.create());
                    } else if (error.code == 400 || error.text.contains("rpcerror")) {
                        ToastUtils.show(R.string.SetupFail);
                    } else {
                        ToastUtils.show(LocaleController.getString(R.string.OperationFailedPleaseTryAgain));
                    }
                }
            } else if (response instanceof TLRPC.UserFull) {
                if (selectedDate != null && userFull != null && userFull.getExtendBean() != null) {
                    userFull.getExtendBean().birthday = (int) (selectedDate.getTime() / 1000);
                }
            }
        })), classGuid);
    }

    public static boolean isTheSameDay(Date d1,Date d2) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(d1);
        c2.setTime(d2);
        return (c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR))
                && (c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH))
                && (c1.get(Calendar.DAY_OF_MONTH) == c2.get(Calendar.DAY_OF_MONTH));
    }
}
