package im.rightkinghts.ui.hui.mine;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.FileProvider;

import com.blankj.utilcode.util.ImageUtils;
import com.king.zxing.util.CodeUtils;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildConfig;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryImageView;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hui.chats.GroupShareActivity;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/25 16:26
 * Description:
 * 显示个人二维码，群or频道二维码请使用{@link GroupShareActivity}
 */
public class QrCodeActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    private Context mContext;
    private TLRPC.User user;

    private View tvNameParent;

    private View iconClose;
    private BackupImageView avatarImage;
    private MryTextView nameView;
    private MryTextView otherView;
    private ImageView ivGender;
    private MryTextView tvQRCodeText;
    private LinearLayout llContainer;
    private ConstraintLayout rlContainer;
    private ImageView ivQrCode;

    private ImageView QRCodeImage;
    private ProgressBar progressBar;

    private TLRPC.Chat chat;

    private TLRPC.UserFull userInfo;
    private MryTextView btnShare, btnSave;
    private TLRPCContacts.CL_userFull_v1 userFull;

    private String ret;

    private int userId;

    private ViewTreeObserver.OnGlobalLayoutListener changeNameWidthListener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            int allw = tvNameParent.getMeasuredWidth();
            if (allw > 0) {
                int plusw = nameView.getMeasuredWidth() + ivGender.getMeasuredWidth();
                if (plusw > allw) {
                    fragmentView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    ViewGroup.LayoutParams lpName = nameView.getLayoutParams();
                    lpName.width = allw - ivGender.getMeasuredWidth() - AndroidUtilities.dp(10);
                    nameView.setLayoutParams(lpName);
                }
            }
        }
    };


    public QrCodeActivity(int userId) {
        this.userId = userId;
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        user = getMessagesController().getUser(userId);
        if (user == null) {
            return false;
        }
        TLRPC.UserFull full = getMessagesController().getUserFull(userId);
        if (full instanceof TLRPCContacts.CL_userFull_v1) {
            userFull = (TLRPCContacts.CL_userFull_v1) full;
        }
        getMessagesController().loadFullUser(userId, classGuid, true);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.userFullInfoDidLoad);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        if (fragmentView != null) {
            fragmentView.getViewTreeObserver().removeOnGlobalLayoutListener(changeNameWidthListener);
        }
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.userFullInfoDidLoad);
    }

    @Override
    public View createView(Context context) {
        this.mContext = context;
        actionBar.setAddToContainer(false);
        fragmentView = View.inflate(context, R.layout.activity_qr_code_layout, null);
//        if (!Theme.isCurrentThemeNight() && !Theme.getCurrentThemeName().equals(LocaleController.getString("ThemeGraphite", R.string.ThemeGraphite)) && !Theme.getCurrentThemeName().equals(LocaleController.getString("ThemeArcticBlue", R.string.ThemeArcticBlue))) {
//        fragmentView.setBackground(new GradientDrawable(
//                GradientDrawable.Orientation.TOP_BOTTOM,
//                new int[]{Color.parseColor("#FF449FFD"), Color.parseColor("#FF45CAFA")}));
////        }
        initActionbar();
        initCodeContainer();
        createQRCode();
        return fragmentView;
    }

    private void initActionbar() {
        /*actionBar.setTitle(LocaleController.getString("QrCodeCord", R.string.QrCodeCard));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setBackgroundColor(Color.TRANSPARENT);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });*/
        iconClose=fragmentView.findViewById(R.id.img_close);
        iconClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishFragment();
            }
        });
        
        // 新的布局中不再需要处理标题栏容器，因为已经使用新的头部布局
    }

    @SuppressLint("SetTextI18n")
    private void initCodeContainer() {
        tvNameParent = fragmentView.findViewById(R.id.tvNameParent);
        // rlContainer 在新布局中不存在，移除
        // rlContainer = fragmentView.findViewById(R.id.rlContainer);
        ivQrCode = fragmentView.findViewById(R.id.iv_qr_code);
        avatarImage = fragmentView.findViewById(R.id.biv_avatar);
        nameView = fragmentView.findViewById(R.id.tv_name);
        otherView = fragmentView.findViewById(R.id.tv_other);
        ivGender = fragmentView.findViewById(R.id.iv_gender);
        tvQRCodeText = fragmentView.findViewById(R.id.tv_qr_code_text);
        QRCodeImage = fragmentView.findViewById(R.id.iv_qr_code);
        progressBar = fragmentView.findViewById(R.id.progress_bar);
        // llContainer 在新布局中不存在，移除
        // llContainer = fragmentView.findViewById(R.id.ll_container);
        btnShare = fragmentView.findViewById(R.id.tvShareQrCode);
        btnSave = fragmentView.findViewById(R.id.tvSave);

//        llContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(7.5f), Theme.getColor(Theme.key_windowBackgroundWhite)));
//        btnShare.setBackgroundColor(Color.rgb(59, 188, 255));
//        btnShare.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhite));
//        btnShare.setText(LocaleController.getString("ShareQrCode", R.string.ShareQrCode));

        Bitmap defaultBitmap = Bitmap.createBitmap(AndroidUtilities.dp(500), AndroidUtilities.dp(500), Bitmap.Config.ARGB_4444);
        QRCodeImage.setImageBitmap(defaultBitmap);

        avatarImage.getImageReceiver().setRoundRadius(AndroidUtilities.dp(7.5f));
        nameView.setTextSize(14);
        otherView.setTextSize(14);

        AvatarDrawable avatarDrawable;
        if (user != null) {
            avatarDrawable = new AvatarDrawable(user);
            avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
            avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
            nameView.setText(UserObject.getName(user));
            otherView.setText(userInfo != null && !TextUtils.isEmpty(userInfo.user.username) ? LocaleController.getString("AppIdWithColon", R.string.AppIdWithColon) + userInfo.user.username : "Account Exception");
            tvQRCodeText.setText(LocaleController.getString("QrCodeUserText", R.string.QrCodeUserText));
        } else if (chat != null) {
            avatarDrawable = new AvatarDrawable(chat);
            avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
            avatarImage.setImage(ImageLocation.getForChat(chat, false), "50_50", avatarDrawable, chat);
            nameView.setText(chat.title);
            otherView.setText(chat.username);
            tvQRCodeText.setText(LocaleController.getString("QrCodeChatText", R.string.QrCodeChatText));
        }

        btnSave.setOnClickListener(v -> save());

        btnShare.setOnClickListener(v -> shareText());
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void setViewData() {
        if (userFull.getExtendBean() != null) {
            if (fragmentView != null) {
                fragmentView.getViewTreeObserver().addOnGlobalLayoutListener(changeNameWidthListener);
                int sex = userFull.getExtendBean().sex;
                ivGender.setImageResource(sex == 1 ? R.mipmap.ic_male : sex == 2 ? R.mipmap.ic_female : 0);
                ivGender.setVisibility(sex != 1 && sex != 2 ? View.GONE : View.VISIBLE);
                //otherView.setText(userInfo != null && !TextUtils.isEmpty(userInfo.about) ? userInfo.about : LocaleController.getString(R.string.BioNothing));
                otherView.setText(userInfo != null && !TextUtils.isEmpty(userInfo.user.username) ?
                        LocaleController.getString("AppIdWithColon", R.string.AppIdWithColon) + userInfo.user.username :
                        "Account Exception");
            }
        }
    }

    /**
     * @create-date 2019/11/15 20:29
     * <p>
     * @description 二维码生成
     */
    private void createQRCode() {
        //生成二维码最好放子线程生成防止阻塞UI，这里只是演示
        new Thread(() -> {
            //String preStr = "http://www.shareinstall.com.cn/js-test.html?appkey=aa717156fa6e34325d3d4a7004a6647a&appkey=aa717156fa6e34325d3d4a7004a6647a&Key=";
            String preStr = getMessagesController().sharePrefix + "&Key=";
            Bitmap userLogo = avatarImage.getImageReceiver().getBitmap();
            Bitmap logo = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.ic_logo);
            Bitmap userBitmap = null;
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
                userBitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), null);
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
                bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), logo);
                userBitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), null);
                //bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), toRoundCorner(logo, AndroidUtilities.dp(5)));
                //bitmap = barcodeWriter.write(ret, AndroidUtilities.dp(500), Color.BLACK, toRoundCorner(logo, AndroidUtilities.dp(5)));
            }

            Bitmap finalLogoBitmap = bitmap;
            Bitmap finalUserBitmap = userBitmap;
            AndroidUtilities.runOnUIThread(() -> {
                progressBar.setVisibility(View.GONE);
                QRCodeImage.setImageBitmap(finalUserBitmap);
                ivQrCode.setImageBitmap(finalLogoBitmap);
            });
        }).start();
    }

    /**
     * @param bitmap 源
     * @param pixels 切圆角大小 单位像素
     * @return Bitmap
     * @create-date 2019/11/15 20:27
     * <p>
     * @description 对Bitmap进行切圆角操作
     */
    public static Bitmap toRoundCorner(Bitmap bitmap, int pixels) {
        if (bitmap == null) {
            return null;
        }

        Bitmap output = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        final int color = 0xff424242;
        final Paint paint = new Paint();
        final Rect rect = new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight());
        final RectF rectF = new RectF(rect);
        final float roundPx = pixels;

        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(color);
        canvas.drawRoundRect(rectF, roundPx, roundPx, paint);

        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect, paint);

        return output;
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.userFullInfoDidLoad) {
            Integer uid = (Integer) args[0];
            if (userId != 0 && userId == uid && args[1] instanceof TLRPCContacts.CL_userFull_v1) {
                userInfo = (TLRPC.UserFull) args[1];
                userFull = (TLRPCContacts.CL_userFull_v1) userInfo;
                user = userInfo.user;
                setViewData();
            }
        }
    }

    @Override
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResultFragment(requestCode, permissions, grantResults);
        if (requestCode != 0x324) return;
        if (grantResults != null && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            share();
        }
    }

    /**
     * 分享文本
     */
    private void shareText() {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, ret);
            getParentActivity().startActivityForResult(Intent.createChooser(intent, LocaleController.getString("BotShare", R.string.BotShare)), 500);
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    /**
     * 保存图片
     */
    private void save() {
        boolean isSave = saveImageToGallery(mContext, getCacheBitmapFromView(fragmentView), "UserShare.png");
        if (isSave) {
            ToastUtils.show(LocaleController.getString("MeSavedSuccessfully", R.string.MeSavedSuccessfully));
        } else {
            ToastUtils.show(LocaleController.getString("MeSaveFailed", R.string.MeSaveFailed));
        }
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
        String storePath = Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "GroupQrcode";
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
     * 分享操作
     */
    private void share() {
        if (QRCodeImage.getDrawable() == null || getParentActivity() == null) return;
        if (Build.VERSION.SDK_INT >= 23 && getParentActivity().checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            getParentActivity().requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 0x324);
            return;
        }
        File f = new File(FileLoader.getDirectory(FileLoader.MEDIA_DIR_IMAGE), System.currentTimeMillis() + ".jpg");
        boolean tag = ImageUtils.save(getCacheBitmapFromView(fragmentView), f, Bitmap.CompressFormat.JPEG, false);
        if (!tag) {
            ToastUtils.show(R.string.SaveFailed);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                intent.putExtra(Intent.EXTRA_STREAM, FileProvider.getUriForFile(getParentActivity(), BuildConfig.APPLICATION_ID + ".provider", f));
                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignore) {
                intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
            }
        } else {
            intent.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
        }
        getParentActivity().startActivityForResult(Intent.createChooser(intent, LocaleController.getString("ShareQrCode", R.string.ShareQrCode)), 500);
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/3/25 10:14
     *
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
}
