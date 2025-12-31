package im.rightkinghts.ui.hui.contacts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import butterknife.BindView;
import butterknife.OnClick;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.ThemeDescription;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcSettingActivity;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dialogs.XDialog;

/**
 * 联系人添加时的用户信息展示界面
 *
 * <p>
 *
 *
 * @date: 2019/12/2 18:43
 * </p>
 */
public class AddContactsInfoActivity extends BaseFragment implements View.OnClickListener, NotificationCenter.NotificationCenterDelegate {

    public static final int FROM_QR_CODE = 1;               //扫二维码添加
    public static final int FROM_GROUP = 2;                 //通过群添加
    public static final int FROM_PHONE_SEARCH = 3;          //搜索手机号添加
    public static final int FROM_APP_CODE_SEARCH = 4;   //搜索appCode号/用户名添加
    public static final int FROM_NEARBY = 5;                //代表附近的人添加
    public static final int FROM_BOOK = 6;                  //通讯录添加

    public static final int FROM_APPLY = 7;                 //从好友请求界面跳转过来


    @BindView(R.id.avatarImage)
    BackupImageView avatarImage;
    @BindView(R.id.mryNameView)
    MryTextView mryNameView;
    @BindView(R.id.tvReplyText)
    TextView tvReplyText;
    @BindView(R.id.rcvReplyList)
    RecyclerListView rcvReplyList;
    @BindView(R.id.tvReplyButton)
    TextView tvReplyButton;
    @BindView(R.id.flReplyLayout)
    FrameLayout flReplyLayout;
    @BindView(R.id.llInfoLayout)
    LinearLayout llInfoLayout;
    @BindView(R.id.tvNoteSettingView)
    TextView tvNoteSettingView;
    @BindView(R.id.tvBioText)
    TextView tvBioText;
    @BindView(R.id.rlBioSettingView)
    RelativeLayout llBioSettingView;
    @BindView(R.id.tvOriginalText)
    TextView tvOriginalText;
    @BindView(R.id.llOriginalView)
    LinearLayout llOriginalView;
    @BindView(R.id.tvAddContactStatus)
    TextView tvAddContactStatus;
    @BindView(R.id.tvBioDesc)
    TextView tvBioDesc;
    @BindView(R.id.tvOriginalDesc)
    TextView tvOriginalDesc;
    @BindView(R.id.ivGender)
    ImageView ivGender;
    @BindView(R.id.tv_update_time)
    MryTextView tvUpdateTime;


    //选择的分组id
    private int userGroupId = -1;
    private String userGroupName;
    //设置的备注名
    private String userNote = "";
    //选择的用户
    private TLRPC.User user;
    private TLRPCContacts.CL_userFull_v1 userFull;

    private int fromType;

    private int reqState = 0;
    private Context mContext;

    //
    private int applyId;
    //填写的问候语
    private String greet;
    //到期时间
    private int expire;


    public AddContactsInfoActivity(Bundle args, TLRPC.User user) {
        super(args);
        this.user = user;
    }

    @Override
    public boolean onFragmentCreate() {
        if (arguments != null) {
            fromType = arguments.getInt("from_type", fromType);
            reqState = arguments.getInt("req_state", 0);
            applyId = arguments.getInt("apply_id", 0);
            expire = arguments.getInt("expire", 0);
            greet = arguments.getString("greet", "");
        }
        if (user == null) {
            return false;
        }
        TLRPC.UserFull full = MessagesController.getInstance(currentAccount).getUserFull(user.id);
        if (full instanceof TLRPCContacts.CL_userFull_v1) {
            userFull = (TLRPCContacts.CL_userFull_v1) full;
        }
        getMessagesController().loadFullUser(user, classGuid, true);
        getNotificationCenter().addObserver(this, NotificationCenter.userFullInfoDidLoad);
        return true;
    }

    @Override
    public View createView(Context context) {
        this.mContext = context;
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_add_contact_info_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        initActionBar();
        initViews();
        setViewData();
        return fragmentView;
    }

    /**
     * 初始化标题栏：新的朋友  TODO 正确标题不知道
     */
    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("PersonalInfo", R.string.PersonalInfo));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 1) {
                    if (userFull != null && userFull.getExtendBean() != null) {
                        presentFragment(new FcSettingActivity(user.id, userFull.getExtendBean().sex));
                    } else {
                        presentFragment(new FcSettingActivity(user.id, 0));
                    }
                }
            }
        });
        /*if (fromType == FROM_APPLY) {
            ActionBarMenu menu = actionBar.createMenu();
            menu.addItem(1, R.drawable.bar_right_menu);
        }*/
    }

    /**
     * 初始化视图内容
     */
    private void initViews() {
        // 个人信息
        avatarImage.setRoundRadius(AndroidUtilities.dp(7.5f));
        llInfoLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));

        Drawable drawable = flReplyLayout.getBackground();
        drawable.setColorFilter(Theme.getColor(Theme.key_windowBackgroundGray), PorterDuff.Mode.SRC_IN);

        tvReplyText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        //回复按钮
        tvReplyButton.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));

        // 备注
//        tvNoteSettingView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        tvNoteSettingView.setBackground(Theme.getSelectorDrawable(true));
        tvNoteSettingView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));

        // 个性签名
        llBioSettingView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        tvBioDesc.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvBioDesc.setText(LocaleController.getString("UserBio", R.string.UserBio));
        tvBioText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));

        // 来源
        llOriginalView.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvOriginalDesc.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvOriginalDesc.setText(LocaleController.getString("OriginalText", R.string.OriginalText));
        tvOriginalText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));

        // 按钮
//        tvAddContactStatus.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        tvAddContactStatus.setBackground(Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        tvAddContactStatus.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));

        if (fromType == FROM_QR_CODE) {
            tvOriginalText.setText(LocaleController.getString("SharedbyQRCode", R.string.SharedbyQRCode));
        } else if (fromType == FROM_GROUP) {
            tvOriginalText.setText(LocaleController.getString("ByGroup", R.string.ByGroup));
        } else if (fromType == FROM_PHONE_SEARCH) {
            tvOriginalText.setText(LocaleController.getString("SearchedByPhone", R.string.SearchedByPhone));
        } else if (fromType == FROM_APP_CODE_SEARCH) {
            tvOriginalText.setText(LocaleController.getString("SearchedByUsername", R.string.SearchedByUsername));
        } else if (fromType == FROM_NEARBY) {
            tvOriginalText.setText(LocaleController.getString("ByNearby", R.string.ByNearby));
        } else if (fromType == FROM_BOOK) {
            tvOriginalText.setText(LocaleController.getString("ByPhoneBook", R.string.ByPhoneBook));
        }
    }

    @OnClick({R.id.tvReplyButton, R.id.tvNoteSettingView, R.id.tvAddContactStatus})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tvReplyButton:
                jumpToReplyGreetActivity();
                break;
            case R.id.tvNoteSettingView:
                if (fromType != FROM_APPLY || (reqState == 0 && getConnectionsManager().getCurrentTime() <= expire)) {
                    jumpToEditUserNoteActivity();
                }
                break;
            case R.id.tvAddContactStatus:
                if (fromType == FROM_APPLY) {
                    if (reqState == 0 && getConnectionsManager().getCurrentTime() <= expire) {
                        acceptApplyRequest(applyId, userGroupId, userNote);
                    }
                } else {
                    jumpToEditGreetActivity();
                }
                break;
        }
    }

    /**
     * 设置用户相关信息和操作信息
     */
    @SuppressLint("SetTextI18n")
    private void setViewData() {
        if (fromType == FROM_APPLY) {
            if (reqState == 0) {
                if (getConnectionsManager().getCurrentTime() <= expire) {
                    tvAddContactStatus.setText(LocaleController.getString("AssentRequest", R.string.AssentRequest));
                } else {
                    tvAddContactStatus.setText(LocaleController.getString("RequestExpired", R.string.RequestExpired));
                }
            } else if (reqState == 1 || user.contact) {
                tvAddContactStatus.setText(LocaleController.getString("AddedContacts", R.string.AddedContacts));
            } else if (reqState == 2) {
                tvAddContactStatus.setText(LocaleController.getString("RequestExpired", R.string.RequestExpired));
            }
            tvAddContactStatus.setTextColor(reqState == 0 && getConnectionsManager().getCurrentTime() <= expire ? 0xFF268CFF : 0xFFB7B7B7);
        } else {
            tvAddContactStatus.setText(LocaleController.getString("AddFriends", R.string.AddFriends));
        }

        if (userFull != null) {
            if (userFull.user != null) {
                user = userFull.user;
                getMessagesController().putUser(user, false);
            }
            //设置个性签名
            tvBioText.setText(TextUtils.isEmpty(userFull.about) ? LocaleController.getString("BioNothing", R.string.BioNothing) : userFull.about);
            //设置性别
            if (!TextUtils.isEmpty(userFull.extend.data)) {
                try {
                    JSONObject json = new JSONObject(userFull.extend.data);
                    if (json != null) {
                        int sex = json.getInt("sex");
                        ivGender.setImageResource(sex == 1 ? R.mipmap.ic_male : R.mipmap.ic_female);

                        if (fromType == FROM_APPLY) {
                            int source = json.getInt("source");
                            if (source == FROM_QR_CODE) {
                                tvOriginalText.setText(LocaleController.getString("SharedbyQRCode", R.string.SharedbyQRCode));
                            } else if (source == FROM_GROUP) {
                                tvOriginalText.setText(LocaleController.getString("ByGroup", R.string.ByGroup));
                            } else if (source == FROM_PHONE_SEARCH) {
                                tvOriginalText.setText(LocaleController.getString("SearchedByPhone", R.string.SearchedByPhone));
                            } else if (source == FROM_APP_CODE_SEARCH) {
                                tvOriginalText.setText(LocaleController.getString("SearchedByUsername", R.string.SearchedByUsername));
                            } else if (source == FROM_NEARBY) {
                                tvOriginalText.setText(LocaleController.getString("ByNearby", R.string.ByNearby));
                            } else if (source == FROM_BOOK) {
                                tvOriginalText.setText(LocaleController.getString("ByPhoneBook", R.string.ByPhoneBook));
                            }
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }//设置性别
            if (userFull.getExtendBean() != null) {
                int sex = userFull.getExtendBean().sex;
                ivGender.setImageResource(sex == 1 ? R.mipmap.ic_male : sex == 2 ? R.mipmap.ic_female : 0);
                if (sex != 1 && sex != 2) {
                    ivGender.setVisibility(View.GONE);
                } else {
                    ivGender.setVisibility(View.VISIBLE);
                }
            }
        }

        if (user != null) {
            AvatarDrawable avatarDrawable = new AvatarDrawable();
            avatarDrawable.setTextSize(AndroidUtilities.dp(16));
            avatarDrawable.setInfo(user);
            mryNameView.setText(UserObject.getName(user));

            avatarImage.getImageReceiver().setCurrentAccount(currentAccount);
            avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);

            //最后上线时间
            tvUpdateTime.setText(LocaleController.formatUserStatus(currentAccount, user));

            // 回复
            flReplyLayout.setVisibility(fromType == FROM_APPLY ? View.VISIBLE : View.GONE);
            tvReplyText.setText(user.first_name + ": " + greet);
        }
    }

    /**
     * 接受好友請求
     *
     * @param applyId
     * @param groupId
     * @param firstName
     */
    private void acceptApplyRequest(int applyId, int groupId, String firstName) {
        XDialog.Builder builder = new XDialog.Builder(getParentActivity());
        builder.setMessage(LocaleController.getString("AcceptContactTip", R.string.AcceptContactTip));
        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
        builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialog, which) -> {
            final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
            progressDialog.setLoadingText(LocaleController.getString(R.string.ApplyAdding));
            TLRPCContacts.AcceptContactApply req = new TLRPCContacts.AcceptContactApply();
            req.apply_id = applyId;
            req.group_id = Math.max(groupId, 0);
            req.first_name = firstName;
            req.last_name = "";
            int reqId;
            getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
                if (error != null) {
                    progressDialog.dismiss();
                    ToastUtils.show(ContactsUtils.getAboutContactsErrText(error));
                } else {
//                    progressDialog.dismiss();
                    final TLRPC.Updates res = (TLRPC.Updates) response;
                    getMessagesController().processUpdates(res, false);
                    TLRPCContacts.ContactApplyInfo info = new TLRPCContacts.ContactApplyInfo();
                    info.id = applyId;
                    info.state = 1;
                    // 更新好友请求数据
                    //getMessagesStorage().updateContactsApply(info);
                    AndroidUtilities.runOnUIThread(() -> {
                        reqState = 1;
                        setViewData();
                        getNotificationCenter().postNotificationName(NotificationCenter.contactApplyUpdateState, applyId, reqState);
                        finishFragment();
                        progressDialog.setLoadingImage(mContext.getResources().getDrawable(R.mipmap.ic_apply_send_done), AndroidUtilities.dp(30), AndroidUtilities.dp(20));
                        progressDialog.setLoadingText(LocaleController.getString(R.string.AddedContacts));
                        fragmentView.postDelayed(() -> progressDialog.dismiss(), 2000);
                    });
                }
            }), classGuid);
            progressDialog.setOnCancelListener(hintDialog -> getConnectionsManager().cancelRequest(reqId, true));
            progressDialog.show();
        });
        XDialog xDialog = builder.create();
        showDialog(xDialog);
    }

    /**
     * 跳转到打招呼的编辑界面
     * 回调编辑打招呼内容
     */
    private void jumpToEditGreetActivity() {
        Bundle bundle = new Bundle();
        bundle.putInt("type", GreetEditActivity.CONTACT_ADD_REQUEST);
        GreetEditActivity greetEditActivity = new GreetEditActivity(bundle);
        greetEditActivity.setDelegate(this::startContactApply);
        presentFragment(greetEditActivity);
    }


    /**
     * 跳转到用户备注信息编辑界面 编辑完成会回调编辑的内容
     */
    private void jumpToEditUserNoteActivity() {
        Bundle bundle = new Bundle();
        bundle.putInt("user_id", user.id);
        bundle.putInt("groupId", userGroupId);
        bundle.putString("groupName", userGroupName);
        bundle.putString("userNote", userNote);
        bundle.putInt("type", NoteAndGroupingEditActivity.ADD_CONTACTS);
        NoteAndGroupingEditActivity contactAddInfoEditActivity = new NoteAndGroupingEditActivity(bundle);
        contactAddInfoEditActivity.setDelegate((groupId, groupName, note) -> {
            userGroupId = groupId;
            userGroupName = groupName;
            userNote = note;
            if (!TextUtils.isEmpty(userNote)) {
                mryNameView.setText(userNote);
            } else {
                mryNameView.setText(UserObject.getName(user));
            }
        });
        presentFragment(contactAddInfoEditActivity);
    }

    /**
     * 跳转到消息回复界面
     */
    private void jumpToReplyGreetActivity() {
        Bundle bundle = new Bundle();
        bundle.putInt("type", GreetEditActivity.CONTACT_ADD_REPLY);
        GreetEditActivity greetEditActivity = new GreetEditActivity(bundle);
        tvReplyButton.setOnClickListener(v -> presentFragment(greetEditActivity));
    }

    /**
     * 执行添加联系人操作
     *
     * @param greet 打招呼内容
     *
     * @date 2019/12/6 14:22
     */
    private void startContactApply(String greet) {
        final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        progressDialog.setLoadingText(LocaleController.getString(R.string.ApplySending));
        TLRPCContacts.ContactsRequestApply req = new TLRPCContacts.ContactsRequestApply();
        req.flag = 0;
        //req.phone = user.phone;
        req.from_type = fromType;
        req.inputUser = getMessagesController().getInputUser(user);
        req.first_name = userNote;
        req.last_name = "";
        req.greet = greet;
        req.group_id = Math.max(userGroupId, 0);
        int reqId;
        getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                if (fromType == 5 && TextUtils.isEmpty(error.text) && "USER_ADDCONTACT_TOMANY_BYDAY".equals(error.text)) {
                    WalletDialogUtil.showConfirmBtnWalletDialog(AddContactsInfoActivity.this, LocaleController.getString(R.string.ContactsAddLimitByDay));
                    return;
                }

                progressDialog.dismiss();
                ToastUtils.show(ContactsUtils.getAboutContactsErrText(error));
            } else {
//                progressDialog.dismiss();
                if (response instanceof TLRPC.TL_updates) {
                    TLRPC.TL_updates updates = (TLRPC.TL_updates) response;
                    if (updates != null && updates.updates != null) {
                        getMessagesController().processUpdates(updates, false);
                        for (int i = 0; i < updates.updates.size(); i++) {
                            if (updates.updates.get(i) instanceof TLRPCContacts.ContactApplyResp) {
                                TLRPCContacts.ContactApplyResp res = (TLRPCContacts.ContactApplyResp) updates.updates.get(i);
                                // 保存ApplyId
                                getMessagesController().saveContactsAppliesId(res.applyInfo.id);
                            }
                        }
                    }
                }
                progressDialog.setLoadingImage(mContext.getResources().getDrawable(R.mipmap.ic_apply_send_done), AndroidUtilities.dp(30), AndroidUtilities.dp(20));
                progressDialog.setLoadingText(LocaleController.getString(R.string.ApplySent));
                fragmentView.postDelayed(() -> progressDialog.dismiss(), 2000);
            }
        })), classGuid);
        progressDialog.setOnCancelListener(dialog -> getConnectionsManager().cancelRequest(reqId, true));
        progressDialog.show();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFullInfoDidLoad) {
            int userId = (int) args[0];
            if (user != null && userId == user.id && args[1] instanceof TLRPCContacts.CL_userFull_v1) {
                userFull = (TLRPCContacts.CL_userFull_v1) args[1];
                setViewData();
            }
        }
    }

    @Override
    public void onFragmentDestroy() {
        getNotificationCenter().removeObserver(this, NotificationCenter.userFullInfoDidLoad);
        super.onFragmentDestroy();
    }

    @Override
    public ThemeDescription[] getThemeDescriptions() {
        return new ThemeDescription[]{
                new ThemeDescription(llInfoLayout, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),

                new ThemeDescription(tvReplyText, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteGrayText4),
                new ThemeDescription(tvReplyButton, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_chat_attachUnactiveTab),

                new ThemeDescription(tvNoteSettingView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),
                new ThemeDescription(tvNoteSettingView, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteBlackText),

                new ThemeDescription(llBioSettingView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),
                new ThemeDescription(tvBioDesc, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteBlackText),
                new ThemeDescription(tvBioText, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteGrayText4),

                new ThemeDescription(llOriginalView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),
                new ThemeDescription(tvOriginalDesc, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteBlackText),
                new ThemeDescription(tvOriginalText, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteGrayText4),

                new ThemeDescription(tvAddContactStatus, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),
                new ThemeDescription(tvAddContactStatus, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteBlueText),
        };
    }
}
