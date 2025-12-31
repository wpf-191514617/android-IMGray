package im.rightkinghts.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RelativeLayout;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.AlertsCreator;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/5/27 14:15
 * @description: 个性签名
 */

public class ChangeSignActivity extends BaseFragment {

    @BindView(R.id.et_signature)
    MryEditText mEtSignature;
    @BindView(R.id.tv_count)
    MryTextView mTvCount;
    @BindView(R.id.rl_signature_container)
    RelativeLayout mRlSignatureContainer;
    @BindView(R.id.btn_submit)
    MryRoundButton mBtnSubmit;

    private final TLRPCContacts.CL_userFull_v1 userFull;
    private TextWatcher mWatcher;

    public ChangeSignActivity(TLRPCContacts.CL_userFull_v1 userFull) {
        this.userFull = userFull;
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_change_sign, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        useButterKnife();
        initView();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString(R.string.SetSignature));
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

    private void initView() {
        mRlSignatureContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        mEtSignature.addTextChangedListener(mWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                mTvCount.setText(s.length() + "/30");
                mBtnSubmit.setEnabled(!TextUtils.isEmpty(s));
            }
        });

        mBtnSubmit.setPrimaryRadiusAdjustBoundsFillStyle();
        mBtnSubmit.setText(LocaleController.getString("Submit", R.string.Submit));
        mBtnSubmit.setBackgroundColor(0xff3bbcff);

        if (userFull != null) {
            mBtnSubmit.setEnabled(!TextUtils.isEmpty(userFull.about));
            mEtSignature.setText(userFull.about != null ? userFull.about : "");
        }
    }

    @OnClick(R.id.btn_submit)
    public void onViewClicked() {
        String signature = mEtSignature.getText().toString();
        if (!TextUtils.isEmpty(signature)) {
            submit(signature);
        } else {
            ToastUtils.show("Sign not empty...");
        }
    }

    private void submit(String signature) {
        final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);

        final TLRPC.TL_account_updateProfile req = new TLRPC.TL_account_updateProfile();
        req.about = signature;
        req.flags |= 4;

        final int reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
            if (error == null) {
                final TLRPC.User user = (TLRPC.User) response;
                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        progressDialog.dismiss();
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                    userFull.about = signature;
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.userFullInfoDidLoad, user.id, userFull, null);
                    finishFragment();
                });
            } else {
                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        progressDialog.dismiss();
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                    AlertsCreator.processError(currentAccount, error, this, req);
                });
            }
        }, ConnectionsManager.RequestFlagFailOnServerErrors);
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId, classGuid);

        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        progressDialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences preferences = MessagesController.getGlobalMainSettings();
        boolean animations = preferences.getBoolean("view_animations", true);
        if (!animations) {
            mEtSignature.requestFocus();
            AndroidUtilities.showKeyboard(mEtSignature);
        }
    }

    @Override
    public void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        if (isOpen) {
            mEtSignature.requestFocus();
            AndroidUtilities.showKeyboard(mEtSignature);
        }
    }

    @Override
    public void onFragmentDestroy() {
        if (mEtSignature != null && mWatcher != null) {
            mEtSignature.removeTextChangedListener(mWatcher);
        }
        super.onFragmentDestroy();
    }
}
