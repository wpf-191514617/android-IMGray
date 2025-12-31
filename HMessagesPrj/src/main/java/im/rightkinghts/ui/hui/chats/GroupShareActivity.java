package im.rightkinghts.ui.hui.chats;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Base64;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import com.king.zxing.util.CodeUtils;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryImageView;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hui.mine.QrCodeActivity;

/**
 * Copyright (C), 2019
 * <p>
 * Author : J
 * CreateDate: 2019/10/25 16:26
 * Description:
 * 显示群二维码，个人二维码请使用{@link QrCodeActivity}
 */
public class GroupShareActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    private Context mContext;
    private TLRPC.User user;

    private LinearLayout llContainer;
    private RelativeLayout rlContainer;
    private BackupImageView bivGroupAvatar;
    private View tvGroupNameParent;
    private MryTextView tvGroupName;
    private MryTextView tvGroupMembers;
    private MryTextView tvGroupNumber;
    //    private TextView tvGroupLink;
    private MryTextView tvSave;
    private MryTextView tvShareQrCode;
    private ProgressBar progressBar;

//    private FrameLayout flLinkLayout;
//    private LinearLayout llUserQrcodeLayout;

    private MryImageView ivQrCode;
    private ImageView ivGroupQrCode;
    private TLRPC.Chat chat;

    private TLRPC.ChatFull chatInfo;
    private String ret;

    private ViewTreeObserver.OnGlobalLayoutListener changeNameWidthListener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            int allw = tvGroupNameParent.getMeasuredWidth();
            if (allw > 0) {
                final CharSequence nt = tvGroupNumber.getText();
                if (nt != null) {
                    float nw = tvGroupNumber.getPaint().measureText(nt.toString(), 0, nt.toString().length());
                    if (nw > 0) {
                        int plusw = tvGroupName.getMeasuredWidth() + (int) nw;
                        if (plusw > allw) {
                            tvGroupNameParent.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                            ViewGroup.LayoutParams lpName = tvGroupName.getLayoutParams();
                            lpName.width = allw - (int) nw - AndroidUtilities.dp(5);
                            tvGroupName.setLayoutParams(lpName);
                        }
                    }
                }
            }
        }
    };

    private static boolean onTouch(View v, MotionEvent event) {
        return true;
    }


    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.chatInfoDidLoad);
        return true;
    }

    @Override
    public void onFragmentDestroy() {
        if (fragmentView != null) {
            fragmentView.getViewTreeObserver().removeOnGlobalLayoutListener(changeNameWidthListener);
        }
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.chatInfoDidLoad);
    }

    @Override
    public View createView(Context context) {
        this.mContext = context;
        actionBar.setAddToContainer(false);
        fragmentView = View.inflate(context, R.layout.activity_group_share_layout, null);
        fragmentView.setOnTouchListener(GroupShareActivity::onTouch);
        fragmentView.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.parseColor("#449FFD"), Color.parseColor("#45CAFA")}));
        initActionbar();
        initCodeContainer();
        createQRCode();
        return fragmentView;
    }

    private void initActionbar() {
        /*actionBar.setTitle("分享群");
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });*/
        FrameLayout flTitleBarContainer = fragmentView.findViewById(R.id.fl_title_bar_container);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) flTitleBarContainer.getLayoutParams();
        layoutParams.height = ActionBar.getCurrentActionBarHeight() + AndroidUtilities.statusBarHeight;
        flTitleBarContainer.setLayoutParams(layoutParams);
        flTitleBarContainer.setPadding(0, AndroidUtilities.statusBarHeight, 0, 0);

        MryTextView tvTitle = fragmentView.findViewById(R.id.tv_title);
        tvTitle.setTextSize(!AndroidUtilities.isTablet() && getParentActivity().getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 14 : 16);

        ImageView ivBack = fragmentView.findViewById(R.id.iv_back);
        ivBack.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_windowBackgroundWhite)));
        fragmentView.findViewById(R.id.rl_back).setOnClickListener(v -> finishFragment());
    }

    private void initCodeContainer() {
        llContainer = fragmentView.findViewById(R.id.ll_container);
        rlContainer = fragmentView.findViewById(R.id.rlContainer);
        bivGroupAvatar = fragmentView.findViewById(R.id.bivGroupAvatar);
        tvGroupName = fragmentView.findViewById(R.id.tvGroupName);
        tvGroupNumber = fragmentView.findViewById(R.id.tvGroupNumber);
        ivQrCode = fragmentView.findViewById(R.id.ivQrCode);
        tvGroupMembers = fragmentView.findViewById(R.id.tvGroupMembers);
//        tvGroupLink = fragmentView.findViewById(R.id.tvGroupLink);
        ivGroupQrCode = fragmentView.findViewById(R.id.ivGroupQrCode);
        tvSave = fragmentView.findViewById(R.id.tvSave);
        tvShareQrCode = fragmentView.findViewById(R.id.tvShareQrCode);
        progressBar = fragmentView.findViewById(R.id.progress_bar);
        tvGroupNameParent = fragmentView.findViewById(R.id.tvGroupNameParent);

//        flLinkLayout = fragmentView.findViewById(R.id.flLinkLayout);
//        llUserQrcodeLayout = fragmentView.findViewById(R.id.llUserQrcodeLayout);
//        llContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(7.5f), Theme.getColor(Theme.key_windowBackgroundWhite)));

        Bitmap defaultBitmap = Bitmap.createBitmap(AndroidUtilities.dp(500), AndroidUtilities.dp(500), Bitmap.Config.ARGB_4444);
        ivGroupQrCode.setImageBitmap(defaultBitmap);

        bivGroupAvatar.getImageReceiver().setRoundRadius(AndroidUtilities.dp(30));
//        tvGroupName.setTextSize(14);
//        tvGroupMembers.setTextSize(14);
        setViewData();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void setViewData() {
        tvGroupNameParent.getViewTreeObserver().addOnGlobalLayoutListener(changeNameWidthListener);
        AvatarDrawable avatarDrawable;
        /**
         * 修改群二维码无端显示成登录用户二维码的问题
         * 2021/01/08 20:58
         */
        /*if (user != null) {
            avatarDrawable = new AvatarDrawable(user);
            avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
            bivGroupAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
            tvGroupName.setText(ContactsController.formatName(user.first_name, user.last_name));
            tvGroupMembers.setText(user.phone);
//            tvGroupLink.setText(LocaleController.getString("QrCodeUserText", R.string.QrCodeUserText));
        } else */
        if (chat != null) {
            avatarDrawable = new AvatarDrawable(chat);
            avatarDrawable.setColor(Theme.getColor(Theme.key_avatar_backgroundInProfileBlue));
            bivGroupAvatar.setImage(ImageLocation.getForChat(chat, false), "50_50", avatarDrawable, chat);
            tvGroupName.setText(chat.title);
            if (!TextUtils.isEmpty(chatInfo.about)) {
                tvGroupMembers.setText(chatInfo.about);
            } else {
                tvGroupMembers.setText(LocaleController.getString("OwnerLazyToNothing", R.string.OwnerLazyToNothing));
            }
            tvGroupMembers.setText(LocaleController.getString("GroupNumber", R.string.GroupNumber) + chat.username);
            tvGroupNumber.setText("(" + chat.participants_count + LocaleController.getString("GroupPeople", R.string.GroupPeople) + ")");

//            flLinkLayout.setOnLongClickListener(v -> {
//                try {
//                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
//                    android.content.ClipData clip = android.content.ClipData.newPlainText("label", "@" + chat.username);
//                    clipboard.setPrimaryClip(clip);
//                    ToastUtils.show(R.string.TextCopied);
//                } catch (Exception e) {
//                    FileLog.e(e);
//                }
//                return true;
//            });

            tvSave.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean isSave = saveImageToGallery(mContext, getCacheBitmapFromView(rlContainer), "GroupShare.png");
                    if (isSave) {
                        ToastUtils.show(LocaleController.getString("MeSavedSuccessfully", R.string.MeSavedSuccessfully));
                    } else {
                        ToastUtils.show(LocaleController.getString("MeSaveFailed", R.string.MeSaveFailed));
                    }
                }
            });

            tvShareQrCode.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_TEXT, ret);
                    getParentActivity().startActivityForResult(Intent.createChooser(intent, LocaleController.getString("BotShare", R.string.BotShare)), 500);
                } catch (Exception e) {
                    FileLog.e(e);
                }
            });
        }
    }

    private void createQRCode() {
        //生成二维码最好放子线程生成防止阻塞UI，这里只是演示
        new Thread(() -> {
            //String preStr = "http://www.shareinstall.com.cn/js-test.html?appkey=aa717156fa6e34325d3d4a7004a6647a&Key=";
            String preStr = getMessagesController().sharePrefix + "&Key=";
            Bitmap groupLogo = bivGroupAvatar.getImageReceiver().getBitmap();
            Bitmap logo = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.ic_logo);
            Bitmap groupBitmap = null;
            Bitmap bitmap = null;
            StringBuilder builder = new StringBuilder();
            /**
             * 修改群二维码无端显示成登录用户二维码的问题
             * 2021/01/08 20:58
             */
            /*if (user != null) {
                builder.append("PUid=");
                builder.append(user.id);
                builder.append("#Hash=");
                builder.append(user.access_hash);
                ret = Base64.encodeToString(builder.toString().getBytes(), Base64.NO_WRAP);
                ret = ret.replace("=", "%3D");

                ret = preStr + ret;
                //bitmap = barcodeWriter.write(ret, AndroidUtilities.dp(500), Color.BLACK, toRoundCorner(logo, AndroidUtilities.dp(5)));
                bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), toRoundCorner(logo, AndroidUtilities.dp(5)));
                groupBitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), null);
            } else*/
            if (chat != null) {
                TLRPC.User user = UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser();
                builder.append("PUid=");
                builder.append(user.id);
                builder.append("#Hash=");
                builder.append(user.access_hash);
                builder.append("#Uname=");
                builder.append(chat.username);
                ret = Base64.encodeToString(builder.toString().getBytes(), Base64.NO_WRAP);
                ret = ret.replace("=", "%3D");

                ret = preStr + ret;
                //bitmap = barcodeWriter.write(ret, AndroidUtilities.dp(500), Color.BLACK, toRoundCorner(logo, AndroidUtilities.dp(5)));
                bitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), toRoundCorner(logo, AndroidUtilities.dp(5)));
                groupBitmap = CodeUtils.createQRCode(ret, AndroidUtilities.dp(500), null);
            }

            Bitmap finalLogoBitmap = bitmap;
            Bitmap finalGroupBitmap = groupBitmap;
            AndroidUtilities.runOnUIThread(() -> {
                //显示二维码
                progressBar.setVisibility(View.GONE);
                ivQrCode.setImageBitmap(finalLogoBitmap);
                ivGroupQrCode.setImageBitmap(finalGroupBitmap);
            });
        }).start();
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
     * @param bitmap 原图片
     * @return pixels 像素
     *
     * @create-date 2019/11/11 15:28
     * <p>
     * @description 对bitmap进行圆角处理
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

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.chatInfoDidLoad) {
            if (args[1] instanceof TLRPC.ChatFull) {
                TLRPC.ChatFull ci = (TLRPC.ChatFull) args[1];
                if (chatInfo != null && ci.id == chatInfo.id) {
                    setViewData();
                }
            }
        }
    }

    //诺,主要观察这两个方法

    /**
     * 压缩图片
     *
     * @param bgimage
     * @param newWidth
     * @param newHeight
     * @return
     */
    public Bitmap zoomImage(Bitmap bgimage, double newWidth, double newHeight) {
        // 获取这个图片的宽和高
        float width = bgimage.getWidth();
        float height = bgimage.getHeight();
        // 创建操作图片用的matrix对象
        Matrix matrix = new Matrix();
        // 计算宽高缩放率
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // 缩放图片动作
        //matrix.postScale(scaleWidth, scaleHeight);        //缩放
        Bitmap bitmap = Bitmap.createBitmap(bgimage, 0, 0, (int) width, (int) height, matrix, true);
        return bitmap;
    }

    /**
     * 截取指定View为图片
     *
     * @param view
     * @return
     * @throws Throwable
     */
    public Bitmap captureView(View view) throws Throwable {
        Bitmap bm = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(bm));
        return bm;
    }

    public void setChat(TLRPC.Chat chat) {
        this.chat = chat;
    }

    public void setChatInfo(TLRPC.ChatFull chatInfo) {
        this.chatInfo = chatInfo;
    }
}
