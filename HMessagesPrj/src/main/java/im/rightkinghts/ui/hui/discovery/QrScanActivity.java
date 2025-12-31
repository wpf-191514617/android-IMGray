package im.rightkinghts.ui.hui.discovery;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.SurfaceView;
import android.view.View;
import android.webkit.URLUtil;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.king.zxing.CaptureHelper;
import com.king.zxing.OnCaptureCallback;
import com.king.zxing.ViewfinderView;
import com.king.zxing.util.CodeUtils;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.browser.Browser;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ProfileActivity;
import im.rightkinghts.ui.WebviewActivity;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.contacts.AddContactsInfoActivity;
import im.rightkinghts.ui.hui.mine.QrCodeActivity;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019,
 * <p>
 *
 * @date : 2019/10/25 20:32
 * @description :
 * 二维码扫描界面
 */
public class QrScanActivity extends BaseFragment implements OnCaptureCallback {

    private static final int GALLERY_REQUEST_CODE = 2;

    private Context mContext;

    private ImageView ivFlash;
    private ImageView ivGallery;
    private TextView tvGallery;
    private TextView tvFlash;
    private ImageView ivBackView;

    private SurfaceView surfaceView;
    private CaptureHelper mCaptureHelper;
    private ViewfinderView viewfinderView;
    private LinearLayout llMyQrCode;

    @Override
    public boolean onFragmentCreate() {
        return super.onFragmentCreate();
    }

    @Override
    public void onResume() {
        super.onResume();
        mCaptureHelper.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mCaptureHelper.onPause();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        mCaptureHelper.onDestroy();
    }

    /**
     * @date 2019/11/4 11:20
     * <p>
     * @description 请求相机权限
     */
    private void requestCameraPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && getParentActivity().checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            try {
                getParentActivity().requestPermissions(new String[]{Manifest.permission.CAMERA}, 20);
            } catch (Throwable ignore) {

            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View createView(Context context) {
        this.mContext = context;
        requestCameraPermissions();
        actionBar.setAddToContainer(false);
        fragmentView = LayoutInflater.from(mContext).inflate(R.layout.activity_qr_code_scan_layout, null, false);
        fragmentView.setOnTouchListener((v, event) -> {
            mCaptureHelper.onTouchEvent(event);
            return true;
        });
        initView();

        return fragmentView;
    }


    /**
     * @date 2019/11/15 20:43
     * <p>
     * @description 初始化视图
     */
    private void initView() {
        surfaceView = fragmentView.findViewById(R.id.surfaceView);
        viewfinderView = fragmentView.findViewById(R.id.viewfinderView);
        viewfinderView.setLabelText(LocaleController.getString("PutQrCodeInbox", R.string.PutQrCodeInbox));

        ivFlash = fragmentView.findViewById(R.id.flash_switch);
        tvFlash = fragmentView.findViewById(R.id.tvFlash);
        ivGallery = fragmentView.findViewById(R.id.ivGallery);
        tvGallery = fragmentView.findViewById(R.id.tvGallery);
        llMyQrCode = fragmentView.findViewById(R.id.ll_my_qr_code);
        MryTextView tvMyQrCode = fragmentView.findViewById(R.id.tv_my_qrcode);
        tvMyQrCode.setText(LocaleController.getString("MyQrCode", R.string.MyQRCode));

        ivFlash.setImageDrawable(Theme.createSimpleSelectorDrawable(getParentActivity(), R.mipmap.icon_flash, Theme.getColor(Theme.key_windowBackgroundWhite), Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon)));
        tvFlash.setTextColor(Theme.createColorStateList(Theme.getColor(Theme.key_windowBackgroundWhite), Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon)));
        tvFlash.setText(LocaleController.getString("FlashOn", R.string.FlashOn));
        ivGallery.setImageDrawable(Theme.createSimpleSelectorDrawable(getParentActivity(), R.mipmap.icon_album, Theme.getColor(Theme.key_windowBackgroundWhite), Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon)));
        tvGallery.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        tvGallery.setText(LocaleController.getString("Gallery", R.string.Gallery));

        ivBackView = fragmentView.findViewById(R.id.ivBack);
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) ivBackView.getLayoutParams();
        layoutParams.setMargins(0, AndroidUtilities.statusBarHeight, 0, 0);
        ivBackView.setLayoutParams(layoutParams);
        ivBackView.setOnClickListener(v -> finishFragment());

        MryTextView tvTitle = fragmentView.findViewById(R.id.tv_title);
        RelativeLayout.LayoutParams layoutParams1 = (RelativeLayout.LayoutParams) tvTitle.getLayoutParams();
        layoutParams1.setMargins(0, AndroidUtilities.statusBarHeight, 0, 0);
        tvTitle.setLayoutParams(layoutParams1);

        mCaptureHelper = new CaptureHelper(getParentActivity(), surfaceView, viewfinderView, null);
        mCaptureHelper.setOnCaptureCallback(this);
        mCaptureHelper
                .vibrate(true)
                .playBeep(true)
                //全屏扫码
                .fullScreenScan(true)
                //支持扫垂直条码，建议有此需求时才使用
                .supportVerticalCode(false)
                //反色码
                .supportLuminanceInvert(true)
                .continuousScan(false);
        mCaptureHelper.onCreate();

        RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) llMyQrCode.getLayoutParams();
        int widthPixels = getParentActivity().getResources().getDisplayMetrics().widthPixels;
        int heightPixels = getParentActivity().getResources().getDisplayMetrics().heightPixels;
        layoutParams2.topMargin = (int) ((heightPixels + Math.min(widthPixels, heightPixels) * 0.625f) / 2 + AndroidUtilities.dp(55));
        llMyQrCode.setLayoutParams(layoutParams2);

        ivFlash.setOnClickListener(this::clickFlash);
        ivGallery.setOnClickListener(this::goGallery);
        llMyQrCode.setOnClickListener(this::goMyQrCode);
    }

    //关闭闪光灯（手电筒）
    private void offFlash() {
        Camera camera = mCaptureHelper.getCameraManager().getOpenCamera().getCamera();
        Camera.Parameters parameters = camera.getParameters();
        parameters.setFlashMode(Camera.Parameters.FLASH_MODE_OFF);
        camera.setParameters(parameters);
    }

    //开启闪光灯（手电筒）
    private void openFlash() {
        Camera camera = mCaptureHelper.getCameraManager().getOpenCamera().getCamera();
        Camera.Parameters parameters = camera.getParameters();
        parameters.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);
        camera.setParameters(parameters);
    }

    // 闪光开关
    private void clickFlash(View v) {
        if (v.isSelected()) {
            offFlash();
            v.setSelected(false);
            tvFlash.setSelected(false);
            tvFlash.setText(LocaleController.getString("FlashOn", R.string.FlashOn));

        } else {
            openFlash();
            v.setSelected(true);
            tvFlash.setSelected(true);
            tvFlash.setText(LocaleController.getString("FlashOff", R.string.FlashOff));

        }
    }

    //跳转到相册
    private void goGallery(View v) {
        if (Build.VERSION.SDK_INT >= 23 && getParentActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            getParentActivity().requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 4);
            return;
        }
        Intent intent = new Intent();
        intent.setAction(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, GALLERY_REQUEST_CODE);
    }

    //跳转到我的二维码
    private void goMyQrCode(View v) {
        QrCodeActivity qrCodeActivity = new QrCodeActivity(getUserConfig().getClientUserId());
        presentFragment(qrCodeActivity);
    }

    @Override
    public boolean onBackPressed() {
        finishFragment(false);
        return false;
    }

    /**
     * @date 2019/11/4 11:32
     * <p>
     * @description 获取用户信息
     */
    private void getUserInfo(TLRPC.User user) {
        TLRPC.TL_users_getFullUser req = new TLRPC.TL_users_getFullUser();
        req.id = getMessagesController().getInputUser(user);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error == null) {
                AndroidUtilities.runOnUIThread(() -> {
                    TLRPC.UserFull userFull = (TLRPC.UserFull) response;
                    getMessagesController().putUser(userFull.user, false);
                    if (userFull.user == null) {
                        return;
                    }
                    if (userFull.user.self || userFull.user.contact) {
                        Bundle bundle = new Bundle();
                        bundle.putInt("user_id", userFull.user.id);
                        presentFragment(new NewProfileActivity(bundle), true);
                    } else {
                        Bundle bundle = new Bundle();
//                        bundle.putInt("state", AddContactsInfoActivity.FROM_QR_CODE);
                        bundle.putInt("from_type", AddContactsInfoActivity.FROM_QR_CODE);
                        presentFragment(new AddContactsInfoActivity(bundle, userFull.user), true);
                    }
                });
            } else {
                ToastUtils.show(R.string.NoUsernameFound);
            }
        });
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
    }

    /**
     * @param chat 群对象
     * @date 2019/11/15 20:34
     * <p>
     * @description 获取Chat信息
     */
    private void getChatInfo(TLRPC.Chat chat) {
        TLRPC.TL_channels_getFullChannel req = new TLRPC.TL_channels_getFullChannel();
        req.channel = MessagesController.getInputChannel(chat);
        int reqId = getConnectionsManager().sendRequest(req, (response, error) -> {
            if (error == null) {

                AndroidUtilities.runOnUIThread(() -> {
                    final TLRPC.TL_messages_chatFull res = (TLRPC.TL_messages_chatFull) response;
                    getMessagesController().putChats(res.chats, false);
                    Bundle bundle = new Bundle();
                    bundle.putInt("chat_id", res.full_chat.id);
                    ProfileActivity profileActivity = new ProfileActivity(bundle);
                    profileActivity.setChatInfo(res.full_chat);
                    presentFragment(profileActivity, true);
                });
            } else {

            }
        });
        getConnectionsManager().bindRequestToGuid(reqId, classGuid);
    }

    /**
     * Copyright (C), 2019,
     * <p>
     *
     * @date : 2019/11/12 14:36
     * @description : 解析二维码识别结果
     */
    public void parseQRCodeResult(String result) {
        //String preStr = "http://www.shareinstall.com.cn/js-test.html?appkey=aa717156fa6e34325d3d4a7004a6647a&Key=";
        String preStr = getMessagesController().sharePrefix + "&Key=";
        String preStr2 = "https://m12345.com";
        String preStr3 = "http://m12345.com";
        if (result.startsWith(preStr) || result.startsWith(preStr2) || result.startsWith(preStr3)) {
            if (result.startsWith(preStr)) {
                result = result.substring(preStr.length());
                result = result.replace("%3D", "=");
                byte[] decode = Base64.decode(result, Base64.DEFAULT);
                String ret = new String(decode);
                String[] split = ret.split("#");
                String pUid = split[0].split("=")[1];
                String hash = split[1].split("=")[1];
                if (ret.contains("Uname")) {
                    //群组
                    String uName = split[2].split("=")[1];
                    getMessagesController().openByUserName(uName, this, 1, true);
                } else {
                    //个人
                    TLRPC.User user = new TLRPC.TL_user();
                    try {
                        user.id = Integer.parseInt(pUid);
                        user.access_hash = Long.parseLong(hash);
                        getUserInfo(user);
                    } catch (NumberFormatException e) {
                        FileLog.e("parse qr code err:" + e);
                    }
                }
            } else {
                if (result.startsWith(preStr3)) {
                    result = result.substring(preStr3.length());
                } else {
                    result = result.substring(preStr2.length());
                }
                boolean isGroup = result.startsWith("/g/");
                result = result.substring(result.lastIndexOf("/") + 1);
                byte[] decode = Base64.decode(result, Base64.DEFAULT);
                String ret = new String(decode);
                if (isGroup) {
                    //群组
                    ret = ret.substring(ret.lastIndexOf("/") + 1);
                    getMessagesController().openByUserName(ret, this, 1, true);
                } else {
                    ret = ret.substring(0, ret.length() - 4);
                    String[] split = ret.split("&", 2);
                    String uid = split[0];
                    String uhash = split[1];
                    //个人
                    TLRPC.User user = new TLRPC.TL_user();
                    try {
                        user.id = Integer.parseInt(uid);
                        user.access_hash = Long.parseLong(uhash);
                        getUserInfo(user);
                    } catch (NumberFormatException e) {
                        FileLog.e("parse qr code err:" + e);
                    }
                }
            }
        } else if (result.startsWith("https://m12345.com/authtoken/")) {
            //PC端扫码登录
            /*String strToken = result.substring(result.indexOf(" "));
            String strUntilDate = result.substring("https://m12345.com/authtoken/".length(), result.indexOf(" "));
            presentFragment(new PcScanCodeLoginActivity(strToken, strUntilDate), true);*/
        } else {
            if (URLUtil.isNetworkUrl(result)) {
                if (SharedConfig.customTabs) {
                    presentFragment(new WebviewActivity(result, null), true);
                } else {
                    Browser.openUrl(getParentActivity(), result);
                }
            } else {
                presentFragment(new QrScanResultActivity(result), true);
            }
        }
    }


    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == 20) {

            } else if (requestCode == GALLERY_REQUEST_CODE) {
                Uri uri = data.getData();
                if (uri != null) {
//                    String path = GalleryUtil.getRealPathFromUri(mContext, uri);
                    String path = AndroidUtilities.getPath(uri);
                    String result = CodeUtils.parseQRCode(path);
                    if (result != null) {
                        parseQRCodeResult(result);
                    } else {
                        ToastUtils.show(R.string.NoQRCode);
                    }
                }
            }
        }
    }

    @Override
    public boolean onResultCallback(String result) {
        parseQRCodeResult(result);
        return true;
    }
}
