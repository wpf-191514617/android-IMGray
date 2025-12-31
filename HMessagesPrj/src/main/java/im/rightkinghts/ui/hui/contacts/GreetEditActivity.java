package im.rightkinghts.ui.hui.contacts;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.messenger.utils.DrawableUtils;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.dialogs.XDialog;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/11/30 18:29
 * @description: 发送添加好友请求时，编辑问候语
 * {@link AddContactsInfoActivity}
 */
public class GreetEditActivity extends BaseFragment {

    public static final int CONTACT_ADD_REQUEST = 0;
    public static final int CONTACT_ADD_REPLY = 1;


    public interface GreetEditDelegate {
        void onFinish(String greet);
    }

    private GreetEditDelegate delegate;

    public void setDelegate(GreetEditDelegate delegate) {
        this.delegate = delegate;
    }

    private int type;

    // 消息编辑框
    // TODO 是否限制字数
    private MryEditText etGreetEditView;
    private TextView tvGreetDescView;
    // 清空按钮
    private ImageView ivClearGreetView;

    // 确认/发送按钮
    private TextView tvOkView;

    //清楚图标
    private Drawable deleteDrawable;

    private final int DONE = 1;

    private TLRPC.User user;

    public GreetEditActivity(Bundle args) {
        super(args);
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        user = getUserConfig().getCurrentUser();
        if (arguments != null) {
            type = arguments.getInt("type", 0);
        }
        return true;
    }

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_greet_edit_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initView();
        setNote();
        return fragmentView;
    }

    private void initActionBar() {
        if (type == CONTACT_ADD_REQUEST) {
            actionBar.setTitle(LocaleController.getString("RequestValidation", R.string.RequestValidation));
        } else {
            actionBar.setTitle(LocaleController.getString("Reply", R.string.Reply));
        }
        actionBar.setAllowOverlayTitle(true);
        actionBar.setCastShadows(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == DONE) {

                    if (type == CONTACT_ADD_REQUEST) {
                        if(etGreetEditView.getText().toString().length() >= 100){
                            ToastUtils.show(LocaleController.getString(R.string.apply_info_too_long));
                            return;
                        }
                        XDialog.Builder builder = new XDialog.Builder(getParentActivity());
                        builder.setTitle(LocaleController.getString("AddFriends", R.string.AddFriends));
                        builder.setMessage(LocaleController.getString("SendContactApplyText", R.string.SendContactApplyText));
                        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (delegate != null) {
                                    String greet = etGreetEditView.getText().toString().trim();
                                    if (TextUtils.isEmpty(greet)) {
                                        greet = etGreetEditView.getHint().toString().trim();
                                    }
                                    delegate.onFinish(greet);
                                }
                                finishFragment();
                            }
                        });
                        builder.create().show();
                    } else {
                        XDialog.Builder builder = new XDialog.Builder(getParentActivity());
                        builder.setTitle("消息回复");
                        builder.setMessage("您确定要回复该条消息吗！");
                        builder.setNegativeButton("取消", null);
                        builder.setPositiveButton("确定", (dialog, which) -> {
                            sendReplyMessage();
                            finishFragment();
                        });
                        builder.create().show();
                    }
                }
            }
        });
        actionBar.setBackButtonImage(R.mipmap.ic_back);

        ActionBarMenu menu = actionBar.createMenu();
        tvOkView = new TextView(getParentActivity());
        menu.addItem(DONE, LocaleController.getString("Send", R.string.Send));
        tvOkView = (TextView) menu.getItem(DONE).getContentView();
        tvOkView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle));
    }

    private void sendReplyMessage() {

    }

    private void initView() {
        fragmentView.findViewById(R.id.content).setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        etGreetEditView = fragmentView.findViewById(R.id.etGreetEditView);
        ivClearGreetView = fragmentView.findViewById(R.id.ivClearGreetView);
        tvGreetDescView = fragmentView.findViewById(R.id.tvGreetDescView);
        if (type == CONTACT_ADD_REPLY) {
            tvGreetDescView.setVisibility(View.GONE);
        }
        tvGreetDescView.setText(LocaleController.getString("ReqeustText", R.string.ReqeustText));


        if (type == CONTACT_ADD_REPLY) {
            etGreetEditView.setHint(LocaleController.getString("InputReplyContent", R.string.InputReplyContent));
        } else {
//            etGreetEditView.setHint(LocaleController.getString("HelloText", R.string.HelloText) + user.first_name);
            /**
             * 修改添加好友请求的说明文字
             * @
             * @last-modify-date: 2020-03-11 16:20
             */
            etGreetEditView.setHint(LocaleController.getString("HelloText", R.string.HelloText) + UserObject.getName(user));
        }
        etGreetEditView.setHintColor(Theme.key_windowBackgroundWhiteHintText);

        deleteDrawable = getParentActivity().getResources().getDrawable(R.drawable.delete);
        deleteDrawable = DrawableUtils.tintDrawable(deleteDrawable, Theme.getColor(Theme.key_windowBackgroundValueText1));
        deleteDrawable.setBounds(0, 0, deleteDrawable.getIntrinsicWidth(), deleteDrawable.getIntrinsicHeight());
        ivClearGreetView.setImageDrawable(deleteDrawable);


        etGreetEditView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ivClearGreetView.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        ivClearGreetView.setOnClickListener(v -> etGreetEditView.setText(""));

    }


    /**
     *
     * @date 2019/12/2 14:34
     * <p>
     * @description 设置好友备注
     */
    private void setNote() {

    }

    private void sendMessage() {

    }

}
