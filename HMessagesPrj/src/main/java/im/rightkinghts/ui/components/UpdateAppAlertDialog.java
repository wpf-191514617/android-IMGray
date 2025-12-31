package im.rightkinghts.ui.components;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.blankj.utilcode.util.AppUtils;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.browser.Browser;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.utils.AppUpdater;
import im.rightkinghts.ui.utils.DownloadUtils;

public class UpdateAppAlertDialog extends Dialog implements NotificationCenter.NotificationCenterDelegate {

    private TLRPC.TL_help_appUpdate appUpdate;
    private int accountNum;
    private String fileName;
    private AnimatorSet progressAnimation;
    private Activity parentActivity;

    private View container, containerScrollView, containerDownloadApp, dividerHorzontial;
    private ImageView iv;
    private MryTextView tvTitle, btnLeft, btnRight, btnDownload, tvDownloadTips, tvPercent, tvSize;
    private TextView tvContent;
    private LinearLayout containerBottom;
    private ProgressBar progressBar;

    private boolean mIsShowProgress;


    public UpdateAppAlertDialog(final Activity activity, TLRPC.TL_help_appUpdate update, int account) {
        super(activity, 0);
        appUpdate = update;
        accountNum = account;
        if (update.document instanceof TLRPC.TL_document) {
            fileName = FileLoader.getAttachFileName(update.document);
        }
        parentActivity = activity;

        init(activity);
    }

    @SuppressLint({"InflateParams", "SetTextI18n"})
    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_app_update, null, false);
        setContentView(view, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Window window = getWindow();
        window.setBackgroundDrawable(new ColorDrawable());
        window.setGravity(Gravity.CENTER);
        WindowManager wm = ((Activity) context).getWindowManager();
        Display display = wm.getDefaultDisplay();
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = display.getWidth() / 4 * 3;
        window.setAttributes(lp);
        container = view.findViewById(R.id.container);

        view.setFitsSystemWindows(Build.VERSION.SDK_INT >= 21);
        container.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(15), Theme.getColor(Theme.key_windowBackgroundWhite)));
        containerScrollView = view.findViewById(R.id.containerScrollView);
        containerDownloadApp = view.findViewById(R.id.containerDownloadApp);
        dividerHorzontial = view.findViewById(R.id.dividerHorzontial);
        iv = view.findViewById(R.id.iv);
        tvTitle = view.findViewById(R.id.tvTitle);
        tvContent = view.findViewById(R.id.tvContent);
        containerBottom = view.findViewById(R.id.containerBottom);
        btnLeft = view.findViewById(R.id.btnLeft);
        btnRight = view.findViewById(R.id.btnRight);
        tvPercent = view.findViewById(R.id.tvPercent);
        tvSize = view.findViewById(R.id.tvSize);
        progressBar = view.findViewById(R.id.progressBar);
        tvDownloadTips = view.findViewById(R.id.tvDownloadTips);
        btnDownload = view.findViewById(R.id.btnDownload);
        View divider = view.findViewById(R.id.divider);
        divider.setBackgroundColor(Theme.getColor(Theme.key_divider));

        tvTitle.setTextColor(Theme.key_windowBackgroundWhiteBlackText);
        tvContent.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        tvContent.setLinkTextColor(Theme.getColor(Theme.key_dialogTextLink));
        btnLeft.setTextColor(Theme.key_windowBackgroundWhiteGrayText5);
        btnRight.setTextColor(Theme.key_windowBackgroundWhiteBlueText);
        tvDownloadTips.setTextColor(Theme.key_windowBackgroundWhiteGrayText5);
        btnDownload.setTextColor(Theme.key_windowBackgroundWhiteGrayText5);
        tvPercent.setTextColor(Theme.key_windowBackgroundWhiteGrayText5);
        tvSize.setTextColor(Theme.key_windowBackgroundWhiteGrayText5);
        btnDownload.setMryText(R.string.BackgroundDownload);
        tvContent.setMovementMethod(new AndroidUtilities.LinkMovementMethodMy());
        GradientDrawable p = new GradientDrawable();
        p.setCornerRadius(AndroidUtilities.dp(5));
        p.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton));
        ClipDrawable progress = new ClipDrawable(p, Gravity.LEFT, ClipDrawable.HORIZONTAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayLine));
        background.setCornerRadius(AndroidUtilities.dp(5));
        LayerDrawable pd = new LayerDrawable(new Drawable[]{background, progress});
        progressBar.setProgressDrawable(pd);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundGray)));
        }

        if (appUpdate != null) {
            tvTitle.setText(LocaleController.getString(R.string.NewVersionFound) + " V" + appUpdate.version);

            String contextText;

            if (appUpdate.can_not_skip) {
                setCanceledOnTouchOutside(false);
                setCancelable(false);
                if (TextUtils.isEmpty(appUpdate.text)) {
                    contextText = LocaleController.getString(R.string.ForceUpdateTips);
                } else {
                    contextText = appUpdate.text;
                }
                iv.setVisibility(View.GONE);
                btnDownload.setVisibility(View.GONE);
                btnDownload.setEnabled(false);
            } else {
                setCanceledOnTouchOutside(true);
                setCancelable(true);
                setOnDismissListener(dialog -> AppUpdater.dismissCheckUpdateTime = System.currentTimeMillis());
                if (TextUtils.isEmpty(appUpdate.text)) {
                    contextText = LocaleController.getString(R.string.ForceNotUpdateDefaultTips);
                } else {
                    contextText = appUpdate.text;
                }
                iv.setVisibility(View.VISIBLE);
                btnDownload.setEnabled(true);
            }

            tvContent.setText(contextText);

            btnLeft.setMryText(appUpdate.can_not_skip ? R.string.Exit : R.string.UpdateNextTimeCaps);
            btnLeft.setOnClickListener(v -> {
                if (appUpdate.can_not_skip) {
                    if (parentActivity != null) {
                        parentActivity.finish();
                    }
                } else {
                    if (appUpdate.document instanceof TLRPC.TL_document) {
                        FileLoader.getInstance(accountNum).cancelLoadFile(appUpdate.document);
                    }
                }
                dismiss();
            });
            btnRight.setMryText(R.string.UpdateImmediatelyCaps);
            btnRight.setOnClickListener(v -> {
                if (TextUtils.isEmpty(BuildVars.PLAYSTORE_APP_URL) && !BlockingUpdateView.checkApkInstallPermissions(getContext())) {
                    return;
                }
                if (TextUtils.isEmpty(BuildVars.PLAYSTORE_APP_URL) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && parentActivity.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    parentActivity.requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 4);
                    return;
                }
                if (appUpdate.document instanceof TLRPC.TL_document) {
                    if (!BlockingUpdateView.openApkInstall(parentActivity, appUpdate.document)) {
                        FileLoader.getInstance(accountNum).loadFile(appUpdate.document, "update", 1, 1);
                        showProgress(true);
                    }
                } else if (appUpdate.url != null) {
                    if (!TextUtils.isEmpty(BuildVars.PLAYSTORE_APP_URL)) {
                        if (AppUtils.isAppInstalled("com.android.vending")) {
                            Browser.openUrl(parentActivity, BuildVars.PLAYSTORE_APP_URL);
                        } else {
                            ToastUtils.show(R.string.InstallGooglePlayTips);
                        }
                    } else {
                        DownloadUtils.getInstance(parentActivity).setDownloadListener(new DownloadUtils.DownloadListener() {
                            @Override
                            public void onStart() {
                                showProgress(true);
                            }

                            @Override
                            public void onProgress(int percent, long soFarSize, long totalSize) {
                                if (progressBar != null) {
                                    progressBar.setProgress(percent);
                                }
                                if (tvPercent != null) {
                                    tvPercent.setText(percent + "%");
                                }
                                if (tvSize != null) {
                                    tvSize.setText(soFarSize + "KB / " + totalSize + "KB");
                                }
                            }

                            @Override
                            public void onFinish(String fileFullPath, long totalSize) {
                                dismiss();
                            }

                            @Override
                            public void onFailed() {
                            }
                        }).startDownload(appUpdate.url, appUpdate.version);
                    }
                }
            });
            btnDownload.setOnClickListener(v -> {
                ToastUtils.show(R.string.AlreadyBackgroundDownloading);
                dismiss();
            });
        }
    }

    @Override
    public void show() {
        super.show();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.fileDidLoad) {
            String location = (String) args[0];
            if (fileName != null && fileName.equals(location)) {
                showProgress(false);
                BlockingUpdateView.openApkInstall(parentActivity, appUpdate.document);
            }
        } else if (id == NotificationCenter.fileDidFailToLoad) {
            String location = (String) args[0];
            if (fileName != null && fileName.equals(location)) {
                showProgress(false);
            }
        } else if (id == NotificationCenter.FileLoadProgressChanged) {
            String location = (String) args[0];
            if (fileName != null && fileName.equals(location)) {
                Float loadProgress = (Float) args[1];
                showProgress(true);
                if (progressBar != null) {
                    progressBar.setProgress(loadProgress.intValue());
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NotificationCenter.getInstance(accountNum).addObserver(this, NotificationCenter.fileDidLoad);
        NotificationCenter.getInstance(accountNum).addObserver(this, NotificationCenter.fileDidFailToLoad);
        NotificationCenter.getInstance(accountNum).addObserver(this, NotificationCenter.FileLoadProgressChanged);
    }

    @Override
    public void dismiss() {
        super.dismiss();
        NotificationCenter.getInstance(accountNum).removeObserver(this, NotificationCenter.fileDidLoad);
        NotificationCenter.getInstance(accountNum).removeObserver(this, NotificationCenter.fileDidFailToLoad);
        NotificationCenter.getInstance(accountNum).removeObserver(this, NotificationCenter.FileLoadProgressChanged);
    }

    private void showProgress(boolean show) {
        if (btnDownload == null || containerBottom == null || containerDownloadApp == null || containerScrollView == null || iv == null) {
            return;
        }
        if (mIsShowProgress == show) {
            return;
        }
        mIsShowProgress = show;
        if (progressAnimation != null) {
            progressAnimation.cancel();
        }
        progressAnimation = new AnimatorSet();
        if (!show) {
            if (progressBar != null) {
                progressBar.setProgress(0);
            }
            if (appUpdate != null) {
                if (!appUpdate.can_not_skip) {
                    iv.setVisibility(View.VISIBLE);
                }
            }
            containerScrollView.setVisibility(View.VISIBLE);
            containerBottom.setVisibility(View.VISIBLE);
            btnDownload.setEnabled(false);
            progressAnimation.playTogether(
                    ObjectAnimator.ofFloat(btnDownload, "scaleX", 0.1f),
                    ObjectAnimator.ofFloat(btnDownload, "scaleY", 0.1f),
                    ObjectAnimator.ofFloat(btnDownload, "alpha", 0f),
                    ObjectAnimator.ofFloat(containerDownloadApp, "scaleX", 0.1f),
                    ObjectAnimator.ofFloat(containerDownloadApp, "scaleY", 0.1f),
                    ObjectAnimator.ofFloat(containerDownloadApp, "alpha", 0f),
                    ObjectAnimator.ofFloat(iv, "scaleX", 1.0f),
                    ObjectAnimator.ofFloat(iv, "scaleY", 1.0f),
                    ObjectAnimator.ofFloat(iv, "alpha", 1f),
                    ObjectAnimator.ofFloat(containerBottom, "scaleX", 1.0f),
                    ObjectAnimator.ofFloat(containerBottom, "scaleY", 1.0f),
                    ObjectAnimator.ofFloat(containerBottom, "alpha", 1f),
                    ObjectAnimator.ofFloat(containerScrollView, "scaleX", 1.0f),
                    ObjectAnimator.ofFloat(containerScrollView, "scaleY", 1.0f),
                    ObjectAnimator.ofFloat(containerScrollView, "alpha", 1f));

        } else {
            containerDownloadApp.setVisibility(View.VISIBLE);
            if (appUpdate != null) {
                if (!appUpdate.can_not_skip) {
                    btnDownload.setVisibility(View.VISIBLE);
                    btnDownload.setEnabled(true);
                }
            }
            btnDownload.setEnabled(true);
            progressAnimation.playTogether(
                    ObjectAnimator.ofFloat(iv, "scaleX", 0.1f),
                    ObjectAnimator.ofFloat(iv, "scaleY", 0.1f),
                    ObjectAnimator.ofFloat(iv, "alpha", 0f),
                    ObjectAnimator.ofFloat(containerBottom, "scaleX", 0.1f),
                    ObjectAnimator.ofFloat(containerBottom, "scaleY", 0.1f),
                    ObjectAnimator.ofFloat(containerBottom, "alpha", 0f),
                    ObjectAnimator.ofFloat(containerScrollView, "scaleX", 0.1f),
                    ObjectAnimator.ofFloat(containerScrollView, "scaleY", 0.1f),
                    ObjectAnimator.ofFloat(containerScrollView, "alpha", 0f),
                    ObjectAnimator.ofFloat(btnDownload, "scaleX", 0.1f, 1f),
                    ObjectAnimator.ofFloat(btnDownload, "scaleY", 0.1f, 1f),
                    ObjectAnimator.ofFloat(btnDownload, "alpha", 0.1f, 1f),
                    ObjectAnimator.ofFloat(containerDownloadApp, "scaleX", 0.1f, 1f),
                    ObjectAnimator.ofFloat(containerDownloadApp, "scaleY", 0.1f, 1f),
                    ObjectAnimator.ofFloat(containerDownloadApp, "alpha", 0.1f, 1f));
        }
        progressAnimation.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                container.requestLayout();
                if (progressAnimation != null && progressAnimation.equals(animation)) {
                    if (!show) {
                        if (appUpdate != null) {
                            if (!appUpdate.can_not_skip) {
                                iv.setVisibility(View.VISIBLE);
                            }
                        }
                        containerScrollView.setVisibility(View.VISIBLE);
                        containerBottom.setVisibility(View.VISIBLE);
                        containerDownloadApp.setVisibility(View.GONE);
                        btnDownload.setVisibility(View.GONE);
                    } else {
                        iv.setVisibility(View.GONE);
                        containerScrollView.setVisibility(View.GONE);
                        containerBottom.setVisibility(View.GONE);
                        containerDownloadApp.setVisibility(View.VISIBLE);
                        if (appUpdate != null) {
                            if (!appUpdate.can_not_skip) {
                                btnDownload.setVisibility(View.VISIBLE);
                            } else {
                                dividerHorzontial.setVisibility(View.GONE);
                            }
                        }
                    }
                }
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                if (progressAnimation != null && progressAnimation.equals(animation)) {
                    progressAnimation = null;
                }
            }
        });
        progressAnimation.setDuration(150);
        progressAnimation.start();
    }
}
