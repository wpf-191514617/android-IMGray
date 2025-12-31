package im.rightkinghts.ui.hui.contacts;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.blankj.utilcode.util.KeyboardUtils;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.WalletDialog;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @version 1.0
 * @date: 2019/11/30 18:29
 * @description: 分组和备注设置界面 [1.0 没有分组功能]
 */
public class NoteAndGroupingEditActivity extends BaseFragment {

    @BindView(R.id.tvGroupDescView)
    TextView tvGroupDescView;
    @BindView(R.id.tvGroupingSettingView)
    TextView tvGroupingSettingView;
    @BindView(R.id.tvNoteDescView)
    TextView tvNoteDescView;
    @BindView(R.id.etNoteEditView)
    EditText etNoteEditView;
    @BindView(R.id.ivClearNoteView)
    ImageView ivClearNoteView;
    @BindView(R.id.flNoteSettingLayout)
    FrameLayout flNoteSettingLayout;

    private int user_id;

    private TLRPCContacts.TL_contactsGroupInfo selectedGroup;
    private int defaultGroupId;
    private String defaultGroupName;
    private String userNote;
    private TLRPC.User user;

    public interface AddInfoDelegate {
        void onFinish(int groupId, String groupName, String note);
    }

    private AddInfoDelegate delegate;

    public void setDelegate(AddInfoDelegate delegate) {
        this.delegate = delegate;
    }

    public static final int ADD_CONTACTS = 1;
    public static final int CONTACTS_PROFILE = 2;

    private int type;

    private final int DONE = 1;

    public NoteAndGroupingEditActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        swipeBackEnabled = false;
        if (arguments != null) {
            user_id = arguments.getInt("user_id");
            type = arguments.getInt("type", 0);
            defaultGroupId = arguments.getInt("groupId");
            defaultGroupName = arguments.getString("groupName", "");
            userNote = arguments.getString("userNote", "");
        }
        user = getMessagesController().getUser(user_id);
        if (user == null) {
            return false;
        }
        return true;
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_note_and_grouping_edit_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView.setOnTouchListener((v, event) -> true);
        useButterKnife();
        initActionBar();
        initView();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("SetGroupingAndRemarks", R.string.SetGroupingAndRemarks));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    if (!etNoteEditView.getText().toString().equals(userNote)) {
                        showSaveDialog();
                    } else {
                        finishFragment();
                    }
                } else if (id == DONE) {
                    if (!etNoteEditView.getText().toString().equals(userNote)) {
                        setGroupingAndNote();
                    } else {
                        finishFragment();
                    }
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(DONE, LocaleController.getString("Done", R.string.Done));
    }

    private void initView() {
        tvGroupingSettingView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvGroupingSettingView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));

        flNoteSettingLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvNoteDescView.setText(LocaleController.getString("NoteSetting", R.string.NoteSetting));
        etNoteEditView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        etNoteEditView.setHint(LocaleController.getString("InputNoteText", R.string.InputNoteText));
        etNoteEditView.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        etNoteEditView.setFilters(new InputFilter[]{getLengthFilter(32)});
        etNoteEditView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ivClearNoteView.setVisibility(!TextUtils.isEmpty(s) ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        tvGroupingSettingView.setText(defaultGroupName);
        if (type == ADD_CONTACTS) {
            etNoteEditView.setText(userNote);
        } else if (type == CONTACTS_PROFILE){
            etNoteEditView.setText(userNote = user.first_name);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        KeyboardUtils.showSoftInput(etNoteEditView);
    }

    private void showSaveDialog() {
        WalletDialog dialog = new WalletDialog(getParentActivity());
        dialog.setMessage(LocaleController.getString("SaveGroupingChangeTips", R.string.SaveGroupingChangeTips));
        dialog.setPositiveButton(LocaleController.getString("Save", R.string.Save), (dialogInterface, i) -> setGroupingAndNote());
        dialog.setNegativeButton(LocaleController.getString("NotSave", R.string.NotSave), (dialogInterface, i) -> finishFragment());
        showDialog(dialog);
    }

    /**
     *
     * @date 2019/12/2 14:34
     * <p>
     * @description 设置好友备注
     */
    private void setGroupingAndNote() {
        if (user != null) {
            AlertDialog alertDialog = new AlertDialog(getParentActivity(), 3);
            TLRPCContacts.TL_setUserGroup req = new TLRPCContacts.TL_setUserGroup();
            req.group_id = selectedGroup != null ? selectedGroup.group_id : Math.max(defaultGroupId, 0);
            TLRPCContacts.TL_inputPeerUserChange inputPeer = new TLRPCContacts.TL_inputPeerUserChange();
            inputPeer.access_hash = user.access_hash;
            inputPeer.user_id = user.id;
            inputPeer.fist_name = etNoteEditView.getText().toString();
            req.users.add(inputPeer);
            int reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                alertDialog.dismiss();
                if (error == null) {
                    if (response instanceof TLRPC.TL_boolTrue) {
                        if (delegate != null) {
                            delegate.onFinish(selectedGroup != null ? selectedGroup.group_id : Math.max(defaultGroupId, 0), selectedGroup != null ? selectedGroup.title : "", etNoteEditView.getText().toString());
                        }
//                        getNotificationCenter().postNotificationName(NotificationCenter.groupingChanged);
                        finishFragment();
                    } else {
                        ToastUtils.show("设置失败，请稍后重试");
                    }
                } else {
                    ToastUtils.show(error.text);
                }
            }));
            getConnectionsManager().bindRequestToGuid(reqId, classGuid);
            alertDialog.setOnDismissListener(dialog1 -> getConnectionsManager().cancelRequest(reqId, true));
            showDialog(alertDialog);
        }
    }

    @OnClick({R.id.tvGroupingSettingView, R.id.ivClearNoteView})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.tvGroupingSettingView:
                Bundle bundle = new Bundle();
                bundle.putInt("user_id", user_id);
                bundle.putInt("groupId", selectedGroup != null ? selectedGroup.group_id : defaultGroupId);
                SelectGroupingActivity selectGroupingActivity = new SelectGroupingActivity(bundle);
                selectGroupingActivity.setDelegate(group -> {
                    selectedGroup = group;
                    if (selectedGroup != null) {
                        tvGroupingSettingView.setText(selectedGroup.title);
                        if (delegate != null) {
                            delegate.onFinish(selectedGroup.group_id, selectedGroup.title, user.first_name);
                        }
                    }
                });
                presentFragment(selectGroupingActivity);
                break;
            case R.id.ivClearNoteView:
                etNoteEditView.setText("");
                break;
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        KeyboardUtils.hideSoftInput(etNoteEditView);
    }

    private InputFilter getLengthFilter(int maxLen) {

        InputFilter filter = (src, start, end, dest, dstart, dend) -> {
            int dindex = 0;
            int count = 0;

            while (count <= maxLen && dindex < dest.length()) {
                char c = dest.charAt(dindex++);
                if (c < 128) {
                    count = count + 1;
                } else {
                    count = count + 2;
                }
            }

            if (count > maxLen) {
                return dest.subSequence(0, dindex - 1);
            }

            int sindex = 0;
            while (count <= maxLen && sindex < src.length()) {
                char c = src.charAt(sindex++);
                if (c < 128) {
                    count = count + 1;
                } else {
                    count = count + 2;
                }
            }

            if (count > maxLen) {
                sindex--;
            }

            return src.subSequence(0, sindex);
        };
        return filter;
    }

    @Override
    public boolean onBackPressed() {
        if (!etNoteEditView.getText().toString().equals(userNote)) {
            showSaveDialog();
            return false;
        }
        return super.onBackPressed();
    }
}
