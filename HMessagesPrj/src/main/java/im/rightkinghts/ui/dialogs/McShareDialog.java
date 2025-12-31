package im.rightkinghts.ui.dialogs;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RelativeLayout;

import androidx.core.content.FileProvider;

import com.blankj.utilcode.util.ImageUtils;
import com.king.zxing.util.CodeUtils;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildConfig;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.fragments.BaseFmts;
import im.rightkinghts.ui.hviews.MryImageView;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 * @version: 1.0
 * @create-date: 2020/9/11
 * @description: 任务中心-推广任务弹出框、邀请好友弹出框
 */
public class McShareDialog {
    private Dialog dialog;
    private Dialog shareDialog;
    private MryImageView ivQrCode, ivShareQrCode, ivCopy, ivCancel;
    private MryTextView tvTitle, tvInfo, tvSave, tvShare;
    private RelativeLayout rlContainer;
    private MryTextView tvUrl;
    private String ret;
    private MCDailyTaskShareBean shareData;
    private Context mContext;
    private BaseFmts mBaseFmts;
    private TLRPC.Chat chat;
    private TLRPC.User user;

    private AlertDialog progressDialog;

    public McShareDialog(Context context, BaseFmts baseFmts) {
        this.mContext = context;
        this.mBaseFmts = baseFmts;
    }

    public void initData() {
//        progressDialog = new AlertDialog(mContext, 3);
//        progressDialog.setOnCancelListener(dialog -> mBaseFmts.getConnectionsManager().cancelRequestsForGuid(mBaseFmts.getClassGuid()));
//        progressDialog.show();
        showShareView();
//        progressDialog.dismiss();
    }

    private void showShareView() {
        View toastRoot = LayoutInflater.from(mContext).inflate(R.layout.dialog_mc_share_show, null);
        tvTitle = toastRoot.findViewById(R.id.tvTitle);
        tvInfo = toastRoot.findViewById(R.id.tvInfo);
        ivQrCode = toastRoot.findViewById(R.id.ivQrCode);
        tvSave = toastRoot.findViewById(R.id.tvSave);
        tvShare = toastRoot.findViewById(R.id.tvShare);
        ivCopy = toastRoot.findViewById(R.id.ivCopy);
        tvUrl = toastRoot.findViewById(R.id.tvUrl);
        ivCancel = toastRoot.findViewById(R.id.ivCancel);
        tvTitle.setText(LocaleController.getString("MeInviteFriends", R.string.MeInviteFriends));
        tvInfo.setText(LocaleController.getString("ScanQRcodeAddFriend", R.string.ScanQRcodeAddFriend));
        tvSave.setText(LocaleController.getString("SavePicture", R.string.SavePicture));
        tvShare.setText(LocaleController.getString("InviteNow", R.string.InviteNow));
        View shareView = LayoutInflater.from(mContext).inflate(R.layout.mc_share_view, null);
        rlContainer = shareView.findViewById(R.id.rlContainer);
        ivShareQrCode = shareView.findViewById(R.id.ivQrCode);
        shareDialog = new Dialog(mContext);
        shareDialog.getWindow().setBackgroundDrawable(new ColorDrawable());
        shareDialog.setContentView(shareView);
        shareDialog.show();
        setFullScreen(shareDialog);

        createQRCode();
        this.dialog = new Dialog(mContext);
        this.dialog.setContentView(toastRoot);
        this.dialog.show();
        setFullScreen(dialog);
        this.dialog.getWindow().setBackgroundDrawable(new ColorDrawable());
        this.dialog.setCancelable(false);

        tvSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean isSave = saveImageToGallery(mContext, getCacheBitmapFromView(rlContainer), "InviteFriendsShare.png");
                if (isSave) {
                    ToastUtils.show(LocaleController.getString("MeSavedSuccessfully", R.string.MeSavedSuccessfully));
                } else {
                    ToastUtils.show(LocaleController.getString("MeSaveFailed", R.string.MeSaveFailed));
                }
            }
        });

        ivCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copy();
                shareDialog.dismiss();
            }
        });

        ivCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                shareDialog.dismiss();
            }
        });

        tvShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                share();
                shareText();
                shareDialog.dismiss();
            }
        });
    }

    /**
     * 设置全屏
     *
     * @param dialog
     */
    public void setFullScreen(Dialog dialog) {
        Window dialogWindow = dialog.getWindow();
        if (dialogWindow != null) {
            dialogWindow.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
            dialogWindow.getDecorView().setPadding(0, 0, 0, 0);
//            window.getDecorView().setBackgroundColor(Color.WHITE);
            WindowManager.LayoutParams layoutParams = dialogWindow.getAttributes();
            layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
            layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // 延伸显示区域到刘海
                WindowManager.LayoutParams lp = dialogWindow.getAttributes();
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                dialogWindow.setAttributes(lp);
                // 设置页面全屏显示
                final View decorView = dialogWindow.getDecorView();
                decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            }
            dialogWindow.setAttributes(layoutParams);
        }
    }

    /**
     * @param view
     * @return Description: 获取一个View的缓存视图
     * (前提是这个View已经渲染完成显示在页面上)
     */
    public static Bitmap getCacheBitmapFromView(@NotNull View view) {
        view.setDrawingCacheEnabled(true);
        view.buildDrawingCache(true);
        Bitmap drawingCache = view.getDrawingCache();
        Bitmap bitmap;
        if (drawingCache != null) {
            bitmap = Bitmap.createBitmap(drawingCache);
            view.setDrawingCacheEnabled(false);
        } else {
            bitmap = null;
        }
        return bitmap;
    }

    /**
     * 保存图片到指定路径
     *
     * @param context
     * @param bitmap   要保存的图片
     * @param fileName 自定义图片名称
     * @return
     */
    public static boolean saveImageToGallery(Context context, Bitmap bitmap, String fileName) {
        // 保存图片至指定路径
        String storePath = Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "qrcode";
        File appDir = new File(storePath);
        if (!appDir.exists()) {
            appDir.mkdir();
        }
        File file = new File(appDir, fileName);
        try {
            FileOutputStream fos = new FileOutputStream(file);
            //通过io流的方式来压缩保存图片(80代表压缩20%)
            boolean isSuccess = bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.flush();
            fos.close();

            //发送广播通知系统图库刷新数据
            Uri uri = Uri.fromFile(file);
            context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri));
            if (isSuccess) {
                return true;
            } else {
                return false;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 分享文本
     */
    private void shareText() {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, ret);
            mBaseFmts.getParentActivity().startActivityForResult(Intent.createChooser(intent, LocaleController.getString("BotShare", R.string.BotShare)), 500);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    /**
     * 分享图片操作
     */
    private void share() {
        if (ivShareQrCode.getDrawable() == null || mContext == null) return;
        if (Build.VERSION.SDK_INT >= 23 && mContext.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            mBaseFmts.getActivity().requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 0x324);
            return;
        }
        File f = new File(FileLoader.getDirectory(FileLoader.MEDIA_DIR_IMAGE), System.currentTimeMillis() + ".jpg");
        boolean tag = ImageUtils.save(getCacheBitmapFromView(rlContainer), f, Bitmap.CompressFormat.JPEG, false);
        if (!tag) {
            ToastUtils.show(R.string.SaveFailed);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/jpeg");
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                intent.putExtra(Intent.EXTRA_STREAM, FileProvider.getUriForFile(mContext, BuildConfig.APPLICATION_ID + ".provider", f));
                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignore) {
                intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
            }
        } else {
            intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
        }
        mBaseFmts.getActivity().startActivityForResult(Intent.createChooser(intent, LocaleController.getString("ShareQrCode", R.string.ShareQrCode)), 500);
    }

    private void copy() {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("label", ret);
        clipboard.setPrimaryClip(clip);
        ToastUtils.show(R.string.CopySuccess);
    }

    private void createQRCode() {
        //生成二维码最好放子线程生成防止阻塞UI，这里只是演示
        new Thread(() -> {
            //String preStr = "http://www.shareinstall.com.cn/js-test.html?appkey=aa717156fa6e34325d3d4a7004a6647a&Key=";
            String preStr = mBaseFmts.getMessagesController().sharePrefix + "&Key=";
            Bitmap logo = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.ic_logo);
            Bitmap bitmap = null;
            StringBuilder builder = new StringBuilder();
            if (user != null) {
                builder.append("PUid=");
                builder.append(user.id);
                builder.append("#Hash=");
                builder.append(user.access_hash);
                ret = Base64.encodeToString(builder.toString().getBytes(), Base64.NO_WRAP);

                ret = ret.replace("=", "%3D");

                ret = preStr + ret;
                bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), logo);
                //bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), toRoundCorner(logo, AndroidUtilities.dp(5)));
                //bitmap = barcodeWriter.write(ret, AndroidUtilities.dp(500), Color.BLACK, toRoundCorner(logo, AndroidUtilities.dp(5)));
            } else if (chat != null) {
                builder.append("PUid=");
                builder.append(chat.id);
                builder.append("#Hash=");
                builder.append(chat.access_hash);
                builder.append("#Uname=");
                builder.append(chat.username);
                ret = Base64.encodeToString(builder.toString().getBytes(), Base64.NO_WRAP);
                ret = ret.replace("=", "%3D");

                ret = preStr + ret;
                bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), null);
                //bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), toRoundCorner(logo, AndroidUtilities.dp(5)));
                //bitmap = barcodeWriter.write(ret, AndroidUtilities.dp(500), Color.BLACK, toRoundCorner(logo, AndroidUtilities.dp(5)));
            }

            Bitmap finalBitmap = bitmap;
            AndroidUtilities.runOnUIThread(() -> {
//                progressBar.setVisibility(View.GONE);
//                QRCodeImage.setImageBitmap(finalBitmap);
                ivQrCode.setImageBitmap(finalBitmap);
                ivShareQrCode.setImageBitmap(finalBitmap);
                tvUrl.setText(ret);
            });
        }).start();
    }

    public void setUser(@NotNull TLRPC.User user) {
        this.user = user;
    }

    public void setChat(TLRPC.Chat chat) {
        this.chat = chat;
    }

    public class MCDailyTaskShareBean {

        /**
         * url : http://xxx
         */

        public String url;
    }
}
