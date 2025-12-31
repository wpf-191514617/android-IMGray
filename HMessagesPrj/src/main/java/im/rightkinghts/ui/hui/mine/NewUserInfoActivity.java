package im.rightkinghts.ui.hui.mine;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.TimeUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.ImageLoader;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.phoneformat.PhoneFormat;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.ParamsUtil;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.tgnet.TLRPCLogin;
import im.rightkinghts.translate.MD5;
import im.rightkinghts.ui.AddAccountActivity;
import im.rightkinghts.ui.ChangeNameActivity;
import im.rightkinghts.ui.ChangeSignActivity;
import im.rightkinghts.ui.ChangeUsernameActivity;
import im.rightkinghts.ui.SelectBirthdayActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ImageUpdater;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.dialogs.BottomDialog;
import im.rightkinghts.ui.dialogs.OptionsWheelPickerDialog;
import im.rightkinghts.ui.hcells.MryDividerCell;
import im.rightkinghts.ui.hcells.TextSettingCell;
import im.rightkinghts.ui.hui.discovery.ActionIntroActivity;
import im.rightkinghts.ui.hui.login.LoginPasswordContronllerActivity;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.DeviceIdUtil;

/**
 * Copyright (C), 2020,
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020/5/22 17:04
 * @description: 用户信息界面
 */
public class NewUserInfoActivity extends BaseFragment implements ImageUpdater.ImageUpdaterDelegate, NotificationCenter.NotificationCenterDelegate {

    private Context context;
    private RecyclerListView listView;

    private int rowCount;
    private int avatarRow;
    private int nicknameRow;
    private int usernameRow;
    private int qrcodeRow;
    private int qrcodeEmptyRow;
    //登录密码item
    private int loginPwdRow;
    //手势密码item
    private int gestureCodeRow;
    private int phoneRow;
    private int birthRow;
    private int genderRow;
    private int signRow;
    private int signEmptyRow;
    private int addAccountRow;
    private int logoutEmptyRow;
    private int logoutRow;

    private ListAdapter listAdapter;
    private TLRPCContacts.CL_userFull_v1 userFull;
    private ImageUpdater imageUpdater;
    private TLRPC.FileLocation avatar;
    private TLRPC.FileLocation avatarBig;
    private AnimatorSet avatarAnimation;

    ServiceConnection mServerServiceConnection;
    private OptionsWheelPickerDialog.Builder<String> mGenderPickerBulder;


    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.loginPasswordSetSuccess);
        TLRPC.UserFull full = MessagesController.getInstance(currentAccount).getUserFull(getUserConfig().getClientUserId());
        if (full instanceof TLRPCContacts.CL_userFull_v1) {
            userFull = (TLRPCContacts.CL_userFull_v1) full;
        }
        MessagesController.getInstance(currentAccount).loadFullUser(getUserConfig().getCurrentUser(), classGuid, true);
        imageUpdater = new ImageUpdater();
        imageUpdater.parentFragment = this;
        imageUpdater.delegate = this;
        return super.onFragmentCreate();
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        imageUpdater.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void saveSelfArgs(Bundle args) {
        if (imageUpdater != null && imageUpdater.currentPicturePath != null) {
            args.putString("path", imageUpdater.currentPicturePath);
        }
    }

    @Override
    public void restoreSelfArgs(Bundle args) {
        if (imageUpdater != null) {
            imageUpdater.currentPicturePath = args.getString("path");
        }
    }

    @Override
    public View createView(Context context) {
        this.context = context;
        fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initList(context);
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("InfoEdit", R.string.InfoEdit));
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

    private void initList(Context context) {
        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context));
        listView.setAdapter(listAdapter = new ListAdapter());
        listView.setLayoutParams(new ViewGroup.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT));
        ((FrameLayout) fragmentView).setBackgroundColor(Theme.getColor(Theme.key_dialogBackground));
        ((FrameLayout) fragmentView).addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(10), AndroidUtilities.dp(0), AndroidUtilities.dp(10), AndroidUtilities.dp(0)));
        listView.setOnItemClickListener((view, position) -> {
            TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
            if (position == avatarRow) {
                BottomDialog dialog = new BottomDialog(context);
                dialog.addDialogItem(new BottomDialog.NormalTextItem(0, LocaleController.getString("FromCamera", R.string.FromCamera), true));
                dialog.addDialogItem(new BottomDialog.NormalTextItem(1, LocaleController.getString("FromGallery", R.string.FromGallery), false));
                dialog.setOnItemClickListener((id, v) -> {
                    if (id == 0) {
                        imageUpdater.openCamera();
                    } else if (id == 1) {
                        imageUpdater.openGallery();
                    }
                });
                showDialog(dialog);
            } else if (position == nicknameRow) {
                presentFragment(new ChangeNameActivity());
            } else if (position == usernameRow) {
                // 判断当前账号是否是快速登录
                if (BuildVars.APP_OPEN_MM){
                    AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                    builder.setTitle(LocaleController.getString(R.string.AppName));
                    builder.setPositiveButton(LocaleController.getString(R.string.OK), null);
                    showDialog(builder.create());
                }else {
                    AlertDialog.Builder ub = new AlertDialog.Builder(context);
                    ub.setTitle(LocaleController.getString(R.string.AppName));
                    ub.setMessage(LocaleController.getString(R.string.ChangeAppNameCodeTips));
                    ub.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
                    ub.setPositiveButton(LocaleController.getString(R.string.Modify), (dialog, which) -> presentFragment(new ChangeUsernameActivity()));
                    showDialog(ub.create());
                }
            } else if (position == qrcodeRow) {
                QrCodeActivity fragment = new QrCodeActivity(user.id);
                presentFragment(fragment);
            } else if (position == loginPwdRow) {
                /*if (user instanceof TLRPC.TL_user && ((TLRPC.TL_user) user).hasSetLoginPwd) {
                    Bundle args = new Bundle();
                    args.putString("completedPhoneNumber", user.phone);
                    presentFragment(new LoginPasswordContronllerActivity(LoginPasswordContronllerActivity.PASSWORD_MODOIFY, args));
                } else {
                    presentFragment(new LoginPasswordContronllerActivity(LoginPasswordContronllerActivity.PASSWORD_SET, null));
                }*/
                presentFragment(new LoginPasswordContronllerActivity(LoginPasswordContronllerActivity.PASSWORD_RESET, null));
            } else if (position == phoneRow) {
                presentFragment(new ActionIntroActivity(ActionIntroActivity.ACTION_TYPE_CHANGE_PHONE_NUMBER));
            } else if (position == birthRow) {
                if (userFull != null) {
                    presentFragment(new SelectBirthdayActivity(userFull));
                }
            } else if (position == genderRow) {
                if (userFull != null && BuildVars.ENABLE_SUPPORT_MODIFY_USER_GENDER_IN_USER_PAGE) {
                    showSelectGenderDialog();
                }
            } else if (position == signRow) {
                if (userFull != null) {
                    presentFragment(new ChangeSignActivity(userFull));
                }
            } else if (position == addAccountRow) {
                presentFragment(new AddAccountActivity());
            } else if (position == logoutRow) {
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setMessage(LocaleController.getString("AreYouSureLogout", R.string.AreYouSureLogout));
                    builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                    builder.setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialogInterface, i) -> MessagesController.getInstance(currentAccount).performLogout(1));
                    builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                    showDialog(builder.create());
                } else {
                    ToastUtils.show(LocaleController.getString(R.string.visual_call_stop_login_out));
                }
            }
        });
        updateRows();
    }

    private void updateRows() {
        rowCount = 0;

        avatarRow = rowCount++;
        nicknameRow = rowCount++;
        usernameRow = -1;
        if (BuildVars.ENABLE_EDIT_ACCOUNT){
            usernameRow = rowCount++;
        }
        if (BuildVars.ENABLE_QR_CODE) {
            qrcodeRow = rowCount++;
        }

        qrcodeEmptyRow = rowCount++;
        loginPwdRow = rowCount++;
        if (!BuildVars.RELEASE_VERSION) {
            gestureCodeRow = rowCount++;
        }
        /*phoneRow = rowCount++;*/
        birthRow = rowCount++;
        genderRow = rowCount++;
        /*signRow = rowCount++;*/
        signEmptyRow = rowCount++;
        if(BuildVars.ALLOW_ADD_OUT_ACCOUNT){
            addAccountRow = rowCount++;
            logoutEmptyRow = rowCount++;
            logoutRow = rowCount++;
        }

        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    private void saveImage(BackupImageView avatarImage) {
        new Thread(() -> {
            try {
                while (avatarImage.getImageReceiver().getBitmap() == null) {
                    Thread.sleep(10);
                }
                Bitmap bitmap = avatarImage.getImageReceiver().getBitmap();
                File file = new File(AndroidUtilities.getCacheDir().getPath() + File.separator + "user_avatar.jpg");
                if (file.exists()) file.delete();
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                out.flush();
                out.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void showAvatarProgress(boolean show, boolean animated) {
        RecyclerView.ViewHolder holder = listView.findViewHolderForAdapterPosition(avatarRow);
        if (holder == null) {
            return;
        }
        RadialProgressView avatarProgressView = holder.itemView.findViewById(R.id.rpvAvatar);
        if (avatarAnimation != null) {
            avatarAnimation.cancel();
            avatarAnimation = null;
        }
        if (animated) {
            avatarAnimation = new AnimatorSet();
            if (show) {
                avatarProgressView.setVisibility(View.VISIBLE);
            }
            avatarAnimation.setDuration(180);
            avatarAnimation.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (avatarAnimation == null) {
                        return;
                    }
                    if (!show) {
                        avatarProgressView.setVisibility(View.INVISIBLE);
                    }
                    avatarAnimation = null;
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    avatarAnimation = null;
                }
            });
            avatarAnimation.start();
        } else {
            if (show) {
                avatarProgressView.setAlpha(1.0f);
                avatarProgressView.setVisibility(View.VISIBLE);
            } else {
                avatarProgressView.setAlpha(0.0f);
                avatarProgressView.setVisibility(View.INVISIBLE);
            }
        }
    }

    private void showSelectGenderDialog() {
        if (userFull == null || userFull.getExtendBean() == null) return;
        if (mGenderPickerBulder == null) {
            final List<String> data = new ArrayList<>(Arrays.asList(LocaleController.getString(R.string.PassportFemale), LocaleController.getString(R.string.PassportMale)));
            mGenderPickerBulder = OptionsWheelPickerDialog.getDefaultBuilder(getParentActivity(), (options1, options2, options3, v) -> {
                int sex = options1 == 0 ? 2 : 1;
                updateUserSex(sex);
            });
            mGenderPickerBulder.setPicker(data);
        }
        if (userFull.getExtendBean().sex == 1) {
            mGenderPickerBulder.setSelectOptions(1);
        } else {
            mGenderPickerBulder.setSelectOptions(0);
        }
        showDialog(mGenderPickerBulder.build());
    }

    private void updateUserSex(int sex) {
        if (userFull == null || userFull.getExtendBean() == null) return;
        TLRPCLogin.TL_account_updateUserDetail req = new TLRPCLogin.TL_account_updateUserDetail();
        req.birthday = 0;
        req.extend = new TLRPC.TL_dataJSON();
        req.extend.data = ParamsUtil.toJsonObj(new String[]{"Sex"}, sex).toJSONString();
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
                if (userFull != null && userFull.getExtendBean() != null) {
                    userFull.getExtendBean().sex = sex;
                    getMessagesController().loadFullUser(userFull.user, classGuid, true);
                }
                if (listAdapter != null) {
                    listAdapter.notifyItemChanged(genderRow);
                }
            }
        })), classGuid);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.updateInterfaces) {
            updateRows();
        } else if (id == NotificationCenter.userFullInfoDidLoad) {
            int userId = (int) args[0];
            if (userId == getUserConfig().getClientUserId()) {
                userFull = (TLRPCContacts.CL_userFull_v1) args[1];
                updateRows();
            }
        } else if (id == NotificationCenter.loginPasswordSetSuccess) {
            MessagesController.getInstance(currentAccount).loadFullUser(userFull.user, classGuid, true);
        }
    }

    @Override
    public void didUploadPhoto(TLRPC.InputFile file, TLRPC.PhotoSize bigSize, TLRPC.PhotoSize smallSize) {
        AndroidUtilities.runOnUIThread(() -> {
            if (file != null) {
                TLRPC.TL_photos_uploadProfilePhoto req = new TLRPC.TL_photos_uploadProfilePhoto();
                req.file = file;
                ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
                    if (error == null) {
                        TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
                        if (user == null) {
                            user = UserConfig.getInstance(currentAccount).getCurrentUser();
                            if (user == null) {
                                return;
                            }
                            MessagesController.getInstance(currentAccount).putUser(user, false);
                        } else {
                            UserConfig.getInstance(currentAccount).setCurrentUser(user);
                        }
                        TLRPC.TL_photos_photo photo = (TLRPC.TL_photos_photo) response;
                        ArrayList<TLRPC.PhotoSize> sizes = photo.photo.sizes;
                        TLRPC.PhotoSize small = FileLoader.getClosestPhotoSizeWithSize(sizes, 150);
                        TLRPC.PhotoSize big = FileLoader.getClosestPhotoSizeWithSize(sizes, 800);
                        user.photo = new TLRPC.TL_userProfilePhoto();
                        user.photo.photo_id = photo.photo.id;
                        if (small != null) {
                            user.photo.photo_small = small.location;
                        }
                        if (big != null) {
                            user.photo.photo_big = big.location;
                        } else if (small != null) {
                            user.photo.photo_small = small.location;
                        }

                        if (photo != null) {
                            if (small != null && avatar != null) {
                                File destFile = FileLoader.getPathToAttach(small, true);
                                File src = FileLoader.getPathToAttach(avatar, true);
                                src.renameTo(destFile);
                                String oldKey = avatar.volume_id + "_" + avatar.local_id + "@50_50";
                                String newKey = small.location.volume_id + "_" + small.location.local_id + "@50_50";
                                ImageLoader.getInstance().replaceImageInCache(oldKey, newKey, ImageLocation.getForUser(user, false), true);
                            }
                            if (big != null && avatarBig != null) {
                                File destFile = FileLoader.getPathToAttach(big, true);
                                File src = FileLoader.getPathToAttach(avatarBig, true);
                                src.renameTo(destFile);
                            }
                        }

                        MessagesStorage.getInstance(currentAccount).clearUserPhotos(user.id);
                        ArrayList<TLRPC.User> users = new ArrayList<>();
                        users.add(user);
                        MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, false, true);
                    }
                    AndroidUtilities.runOnUIThread(() -> {
                        avatar = null;
                        avatarBig = null;
                        showAvatarProgress(false, true);
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                        UserConfig.getInstance(currentAccount).saveConfig(true);
                        updateRows();
                    });
                });
            } else {
                avatar = smallSize.location;
                avatarBig = bigSize.location;
                showAvatarProgress(true, false);
                updateRows();
            }
        });
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        RecyclerView.ViewHolder holder = listView.findViewHolderForAdapterPosition(avatarRow);
        if (holder != null) {
            BackupImageView avatarImage = holder.itemView.findViewById(R.id.iv_avatar);
            if (avatarImage != null) {
                avatarImage.setImageDrawable(null);
            }
        }
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.loginPasswordSetSuccess);
        mGenderPickerBulder = null;
        imageUpdater.clear();
        userFull = null;
    }


    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private boolean mblnUpdateFromInit;

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() != 3;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0:
                    view = new TextSettingCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case 1:
                    view = LayoutInflater.from(context).inflate(R.layout.item_user_info_avatar, parent, false);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case 2:
                    view = LayoutInflater.from(context).inflate(R.layout.item_login_add, parent, false);
//                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
//                    MryTextView textView = new MryTextView(context);
//                    textView.setGravity(Gravity.CENTER);
//                    textView.setTextSize(15);
//                    textView.setTextColor(Theme.getColor(Theme.key_contacts_userCellDeleteText));
//                    textView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton));
                    break;
                case 3:
                default:
                    view = new View(context);
//                    view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(10)));
//                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
            switch (holder.getItemViewType()) {
                case 0:
                    TextSettingCell settingCell = (TextSettingCell) holder.itemView;
                    if (position == nicknameRow) {
                        settingCell.setTextAndValue(LocaleController.getString(R.string.Nickname2), user != null ? user.first_name : "", false, true);
                    } else if (position == usernameRow) {
                        settingCell.setTextAndValue(LocaleController.getString(R.string.AppNameCode2), user != null ? (user.username.length() > 32 ? user.username.substring(0,10) : user.username ) : "", true, true);
                    } else if (position == phoneRow) {
                        settingCell.setTextAndValue(LocaleController.getString(R.string.PhoneNumber), user != null ? PhoneFormat.getInstance().format("+" + user.phone) : "", false, true);
                    } else if (position == birthRow) {
                        settingCell.setTextAndValue(LocaleController.getString(R.string.Birthday), userFull != null && userFull.getExtendBean() != null ? TimeUtils.millis2String((long) userFull.getExtendBean().birthday * 1000, LocaleController.getString("yyyy.mm.dd", R.string.formatterYear2)) : "", false, true);
                    } else if (position == genderRow) {
                        settingCell.setTextAndValue(LocaleController.getString(R.string.PassportGender), userFull != null && userFull.getExtendBean() != null ? userFull.getExtendBean().sex == 1 ? LocaleController.getString("Male", R.string.PassportMale) : userFull.getExtendBean().sex == 2 ? LocaleController.getString("Female", R.string.PassportFemale) : "" : "", false, false);
                    } else if (position == signRow) {
                        settingCell.setTextAndValue(LocaleController.getString(R.string.BioDesc), userFull != null ? userFull.about : "", false, true);
                        settingCell.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == loginPwdRow || position == gestureCodeRow) {
                        String loginPwdText;
                        if (position == loginPwdRow) {
                            loginPwdText = LocaleController.getString(R.string.ModifyLoginPwd);
                        } else {
                            loginPwdText = LocaleController.getString(R.string.GestureCodeSet);
                        }
                        if (user instanceof TLRPC.TL_user) {
                            if (position == loginPwdRow && ((TLRPC.TL_user) user).hasSetLoginPwd) {
                                loginPwdText = LocaleController.getString(R.string.ModifyLoginPwd);
                            } else if (position == gestureCodeRow && ((TLRPC.TL_user) user).hasSetGesturePwd) {
                                loginPwdText = LocaleController.getString(R.string.GestureCodeModify);
                            }
                        }
                        settingCell.setText(loginPwdText, false, true);
                    } else if (position == qrcodeRow) {
                        settingCell.setText(LocaleController.getString(R.string.MyQRCode), false, true);
                    }
                    break;
                case 1:
                    BackupImageView ivAvatar = holder.itemView.findViewById(R.id.iv_avatar);
                    MryTextView tvTitle = holder.itemView.findViewById(R.id.tv_title);
                    MryDividerCell divider = holder.itemView.findViewById(R.id.divider);
                    if (position == avatarRow) {
                        if (user != null) {
                            tvTitle.setText(LocaleController.getString(R.string.PrivacyProfilePhoto));
                            ivAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
                            Drawable drawableDef = getParentActivity().getResources().getDrawable(R.drawable.ic_head_def);

//                            AvatarDrawable drawable = new AvatarDrawable();
//                            drawable.setInfo(user);
//                            ivAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", drawable, user);
                            ivAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", drawableDef, user);

                            if ((user.photo instanceof TLRPC.TL_userProfilePhoto) && !mblnUpdateFromInit) {
                                saveImage(ivAvatar);
                            }
                            mblnUpdateFromInit = false;
                        }
                        holder.itemView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == qrcodeRow) {
                        tvTitle.setText(LocaleController.getString(R.string.MyQRCode));
                        RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) ivAvatar.getLayoutParams();
                        lp.height = AndroidUtilities.dp(16);
                        lp.width = AndroidUtilities.dp(16);
                        ivAvatar.setLayoutParams(lp);
                        ivAvatar.setImageResource(R.mipmap.ic_my_qrcode);
                        divider.setVisibility(View.GONE);
                    }
                    break;
                case 2:
                    LinearLayout parent = (LinearLayout) holder.itemView;
                    MryTextView textView = parent.findViewById(R.id.tv_title);
                    if (position == addAccountRow) {
                        textView.setText(LocaleController.getString(R.string.AddAccount2));
                    } else if (position == logoutRow) {
                        textView.setText(LocaleController.getString(R.string.Signout));
                    }
                    textView.setTextColor(Theme.getColor(Theme.key_contacts_userCellDeleteText));
                    textView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton)));
                    if(BuildVars.APP_OPEN_MM){
                        textView.setVisibility(View.GONE);
                    }
                    break;
            }
        }

        @Override
        public int getItemViewType(int position) {
//            if (position == avatarRow || position == qrcodeRow) {
            if (position == avatarRow) {
                return 1;
            } else if (position == addAccountRow || position == logoutRow) {
                return 2;
            } else if (position == qrcodeEmptyRow || position == signEmptyRow || position == logoutEmptyRow) {
                return 3;
            }
            return 0;
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }

    }
}
