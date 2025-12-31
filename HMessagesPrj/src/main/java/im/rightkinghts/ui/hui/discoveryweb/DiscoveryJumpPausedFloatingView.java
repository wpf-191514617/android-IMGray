package im.rightkinghts.ui.hui.discoveryweb;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroupOverlay;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.blankj.utilcode.util.SizeUtils;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.utils.BlurKit;
import im.rightkinghts.ui.actionbar.ActionBarLayout;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hviews.CircleImageView;
import im.rightkinghts.ui.hviews.MryAlphaImageView;
import im.rightkinghts.ui.hviews.MryFrameLayout;
import im.rightkinghts.ui.hviews.MryLinearLayout;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.dragView.DragCallBack;
import im.rightkinghts.ui.hviews.dragView.DragHelperFrameLayout;
import im.rightkinghts.ui.hviews.helper.MryLayout;

public class DiscoveryJumpPausedFloatingView {

    private static final int INTERVAL_AUTO_HIDE_TO_SIDE = 2000;

    @SuppressLint("StaticFieldLeak")
    private static volatile DiscoveryJumpPausedFloatingView Instance;


    public static DiscoveryJumpPausedFloatingView getInstance() {
        if (Instance == null) {
            synchronized (DiscoveryJumpPausedFloatingView.class) {
                if (Instance == null) {
                    Instance = new DiscoveryJumpPausedFloatingView();
                }
            }
        }
        return Instance;
    }

    private Context context;
    private ViewGroup rootViewContainer;
    private ActionBarLayout actionBarLayout;
    //整个屏幕的rootView
    private DragHelperFrameLayout gamePlayingRootView;
    //具体游戏container
    private MryLinearLayout gamePlayingTagContainer;
    //具体游戏图标
    private CircleImageView gamePlayingTagIcon;

    private LinearLayout gamePalyingNameAndCloseBtnParent;
    //具体游戏名称
    private MryTextView gamePlayingTagName;
    //关闭游戏的图标
    private MryAlphaImageView gamePlayingCloseBtn;

    //正在隐藏悬浮框过程中
    private boolean isHiding;
    //是否正在显示悬浮框过程中
    private boolean isShowing;
    //是否是第一次显示悬浮框
    private boolean isFirstShow = true;
    //当前是否是展开的状态，默认进来是收起的状态，只有主动点击才会展开
    private boolean menuExpandStatus = true;
    //靠边隐藏的动画
    private ValueAnimator menuExpandAnimator;
    //靠边隐藏动画执行的长度
    private int menuExpandWidth;

    private boolean canDestroy;

    private boolean mShowBlur = true;
    //是否需要重新设置parent
    private boolean needResetParent;

    private int mGamePlayingTagContainerBgHasChangedStatus = DragCallBack.SIDE_RIGHT;


    private DiscoveryJumpPausedFloatingView() {
    }

    public DiscoveryJumpPausedFloatingView setContext(Context context) {
        this.context = context;
        return this;
    }

    public DiscoveryJumpPausedFloatingView setRootViewContainer(ViewGroup rootViewContainer) {
        final ViewGroup oldRootViewContainer = this.rootViewContainer;
        this.rootViewContainer = rootViewContainer;
        if (oldRootViewContainer != null && rootViewContainer != oldRootViewContainer) {
            needResetParent = true;
        }
        return this;
    }

    public DiscoveryJumpPausedFloatingView setActionBarLayout(ActionBarLayout actionBarLayout) {
        this.actionBarLayout = actionBarLayout;
        return this;
    }

    public void create() {
        if (gamePlayingRootView == null) {
            gamePlayingRootView = new DragHelperFrameLayout(context) {
                @Override
                protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                    super.onSizeChanged(w, h, oldw, oldh);
                    if (gamePalyingNameAndCloseBtnParent != null) {
                        menuExpandWidth = gamePalyingNameAndCloseBtnParent.getMeasuredWidth();
                    }
                    DiscoveryJumpPausedFloatingView.this.log("onMeasure", " , menuExpandWidth = " + menuExpandWidth);
                }

                @Override
                public boolean dispatchTouchEvent(MotionEvent ev) {
                    if (menuExpandStatus) {
                        if (isTouchCaptureView(ev)) {
                            return super.dispatchTouchEvent(ev);
                        } else {
                            expandMenu(false);
                            return true;
                        }
                    }
                    return super.dispatchTouchEvent(ev);
                }
            };
        }
        gamePlayingRootView.setBackgroundColor(0);

        if (gamePlayingTagContainer == null) {
            gamePlayingTagContainer = new MryLinearLayout(context);
            gamePlayingTagContainer.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            gamePlayingTagContainer.setOrientation(LinearLayout.HORIZONTAL);
            gamePlayingTagContainer.setPadding(AndroidUtilities.dp(3), AndroidUtilities.dp(3), AndroidUtilities.dp(3), AndroidUtilities.dp(3));
            gamePlayingTagContainer.setGravity(Gravity.CENTER_VERTICAL);
            gamePlayingTagContainer.setShadowColor(0xff000000);
            gamePlayingTagContainer.setRadiusAndShadow(AndroidUtilities.dp(26.5f), MryLayout.HIDE_RADIUS_SIDE_RIGHT, AndroidUtilities.dp(15), 1f);
            gamePlayingRootView.addView(gamePlayingTagContainer, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, 53, Gravity.BOTTOM | Gravity.END,
                    0, SizeUtils.px2dp(AndroidUtilities.statusBarHeight), 0, 150));
        }

        if (gamePlayingTagIcon == null) {
            MryFrameLayout iconContainer = new MryFrameLayout(context);
            iconContainer.setRadius(AndroidUtilities.dp(23.5f));
//            gamePlayingTagIcon = new AppCompatImageView(context);
            gamePlayingTagIcon = new CircleImageView(context);
//            gamePlayingTagIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            gamePlayingTagIcon.setImageResource(R.mipmap.bl);
            gamePlayingTagContainer.addView(iconContainer, LayoutHelper.createLinear(47, 47, Gravity.CENTER_VERTICAL));
            iconContainer.addView(gamePlayingTagIcon, LayoutHelper.createFrame(23, 23, Gravity.CENTER));
        }

        if (gamePalyingNameAndCloseBtnParent == null) {
            gamePalyingNameAndCloseBtnParent = new LinearLayout(context);
            gamePalyingNameAndCloseBtnParent.setOrientation(LinearLayout.HORIZONTAL);
            gamePalyingNameAndCloseBtnParent.setPadding(0, 0, AndroidUtilities.dp(12), 0);
            gamePlayingTagContainer.addView(gamePalyingNameAndCloseBtnParent, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        }

        if (gamePlayingTagName == null) {
            gamePlayingTagName = new MryTextView(context);
            gamePlayingTagName.setTextSize(13);
            gamePlayingTagName.setSingleLine();
            gamePlayingTagName.setGravity(Gravity.CENTER_VERTICAL);
            gamePlayingTagName.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            gamePlayingTagName.setPadding(AndroidUtilities.dp(15), 0, AndroidUtilities.dp(20), 0);
            gamePalyingNameAndCloseBtnParent.addView(gamePlayingTagName, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        }
        gamePlayingTagName.setText(DiscoveryJumpToPage.getTitle());

        if (gamePlayingCloseBtn == null) {
            gamePlayingCloseBtn = new MryAlphaImageView(context);
            gamePlayingCloseBtn.setOnClickListener(v -> {
                if (BuildVars.LOGS_ENABLED) {
                    FileLog.d("3531 ===> DiscoveryJumpPausedFloatingView click close button");
                }
                DiscoveryJumpToPage.destroyGameWebView();
                hide(true);
            });
//            gamePlayingCloseBtn.setPadding(AndroidUtilities.dp(5), AndroidUtilities.dp(5), AndroidUtilities.dp(5), AndroidUtilities.dp(5));
            gamePlayingCloseBtn.setImageResource(R.mipmap.ic_turn_off);
            if (!BuildVars.ENABLE_SHOW_MINI_PROGRAM_FLOATING_BOX) {
                gamePalyingNameAndCloseBtnParent.addView(gamePlayingCloseBtn, LayoutHelper.createLinear(34, 34, Gravity.CENTER_VERTICAL));
            }
        }

        gamePlayingTagContainer.setOnClickListener(v -> {
            //如果没有展开，就展开
            if (!menuExpandStatus) {
                expandMenu(true);
                return;
            }
            if (DiscoveryJumpToPage.checkCanToPausedPlayGamePage()) {
                if (actionBarLayout != null) {
                    actionBarLayout.presentFragment(DiscoveryJumpToPage.toPausedPlayGamePage());
                    gamePlayingRootView.setVisibility(View.GONE);
                }
            } else {
                if (gamePlayingRootView != null) {
                    gamePlayingRootView.setVisibility(View.GONE);
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setMessage("游戏已失效，请重新进入！");
                builder.setPositiveButton(LocaleController.getString(R.string.OK), (dialog, which) -> {
                    DiscoveryJumpToPage.destroyGameWebView();
                    hide(true);
                });
                AlertDialog dialog = builder.create();
                dialog.setCancelable(false);
                dialog.setCanceledOnTouchOutside(false);
                dialog.show();
            }
        });

        if (gamePlayingRootView.getViewDragCallBack() == null) {
            gamePlayingRootView.setViewDragCallBack(new DragCallBack(gamePlayingRootView, gamePlayingTagContainer) {
                @Override
                public boolean tryCaptureView(@NonNull View child, int pointerId) {
                    if (menuExpandStatus) {
                        return false;
                    }
                    boolean result = super.tryCaptureView(child, pointerId);
                    if (result) {
                        if (isFirstShow) {
                            isFirstShow = false;
                            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) gamePlayingTagContainer.getLayoutParams();
                            lp.bottomMargin = 0;
                        }
                        expandMenu(false);
                    }
                    return result;
                }

                @Override
                public void onViewPositionChanged(@NonNull View changedView, int left, int top, int dx, int dy) {
                    super.onViewPositionChanged(changedView, left, top, dx, dy);
                    DiscoveryJumpPausedFloatingView.this.log("onViewPositionChanged", " , left = " + left
                            + " , top = " + top
                            + " , right = " + changedView.getRight()
                            + " , bottom = " + changedView.getBottom()
                            + " , getMeasuredWidth = " + changedView.getMeasuredWidth()
                            + " , width = " + changedView.getWidth()
                            + " , rootWidth = " + gamePlayingRootView.getMeasuredWidth()
                            + " , isDrag = " + isDraging()
                            + " , mCloseToSideWhenViewRealeased = " + mCloseToSideWhenViewRealeased
                    );
                    if (!isDraging()) {
                        if (mCloseToSideWhenViewRealeased == SIDE_LEFT && left == 0) {
                            changeGamePlayingTagContainerBg(false, SIDE_LEFT);
                            return;
                        } else if (mCloseToSideWhenViewRealeased == SIDE_RIGHT && left == mParent.getWidth() - changedView.getWidth()) {
                            changeGamePlayingTagContainerBg(false, SIDE_RIGHT);
                            return;
                        }
                    }
                    changeGamePlayingTagContainerBg(true, SIDE_NONE);
                }

                @Override
                public void onViewReleased(@NonNull View releasedChild, float xvel, float yvel) {
                    mIsDraging = false;
//                    super.onViewReleased(releasedChild, xvel, yvel);
                    if (mAutoBackBorderAfterRelease && releasedChild == mCapturedView && mParent != null) {
                        int dXY = Math.min(releasedChild.getLeft(), mParent.getRight() - releasedChild.getRight());
                        int dTB = Math.min(releasedChild.getTop(), mParent.getBottom() - releasedChild.getBottom());
                        boolean toTB = dTB <= dXY;
                        final int top = releasedChild.getTop();
                        int left;
                        if (releasedChild.getLeft() < (mParent.getWidth() - releasedChild.getWidth()) / 2) {
                            left = 0;
                            mCloseToSideWhenViewRealeased = SIDE_LEFT;
                        } else {
                            left = mParent.getRight() - releasedChild.getMeasuredWidth();
                            mCloseToSideWhenViewRealeased = SIDE_RIGHT;
                        }
                        if (mHelper != null) {
                            if (mNotchRects != null && mNotchRects.size() > 0) {
                                calculateForNotchRects(toTB, left, top);
                            } else if (mNotchRects == null) {
                                mNotchRects = getNotchRectList();
                            }
                            mHelper.settleCapturedViewAt(left, top);
                            if (left == 0 || left == mParent.getWidth() - releasedChild.getWidth()) {
                                changeGamePlayingTagContainerBg(false, mCloseToSideWhenViewRealeased);
                            }
                            mParent.invalidate();
                        }
                    }
                    DiscoveryJumpPausedFloatingView.this.log("onViewReleased ", "releasedChild  = " + releasedChild
                            + " , left = " + releasedChild.getLeft()
                            + " , top = " + releasedChild.getTop()
                            + " , right = " + releasedChild.getRight()
                            + " , bottom = " + releasedChild.getBottom()
                            + " , isDrag = " + isDraging()
                            + " , mCloseToSideWhenViewRealeased = " + mCloseToSideWhenViewRealeased
                    );
                }
            });
        }

        canDestroy = true;
    }

    /**
     * 隐藏整个悬浮窗
     */
    public void hide(boolean animated) {
        if (isHiding) return;
        if (gamePlayingTagContainer != null && gamePlayingRootView != null) {
            isHiding = true;
            if (animated) {
                expandMenu(false);
                Animator a3 = ObjectAnimator.ofFloat(gamePlayingTagContainer, View.ALPHA, 1f, 0f);
                a3.setDuration(300);
                a3.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        isHiding = false;
                        if (gamePlayingRootView != null) {
                            gamePlayingRootView.setVisibility(View.GONE);
                        }
                    }
                });
                a3.start();
            } else {
                gamePlayingRootView.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 显示整个悬浮窗
     */
    public void show(boolean animated) {
        create();
        if (gamePlayingTagContainer != null && gamePlayingRootView != null && rootViewContainer != null) {
            if (gamePlayingRootView.getParent() != null && needResetParent) {
                ViewGroup parent = (ViewGroup) gamePlayingRootView.getParent();
                parent.removeView(gamePlayingRootView);
            }
            if (gamePlayingRootView.getParent() == null) {
                rootViewContainer.addView(gamePlayingRootView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
            }
            gamePlayingRootView.bringToFront();
            gamePlayingRootView.setVisibility(View.VISIBLE);
            gamePlayingTagContainer.setVisibility(View.VISIBLE);
            log("show", " , gamePlayingRootView = " + gamePlayingRootView
                    + " , gamePlayingRootView.getVisibility = " + (gamePlayingRootView.getVisibility() == View.VISIBLE)
                    + " , gamePlayingTagContainer.getVisibility = " + (gamePlayingTagContainer.getVisibility() == View.VISIBLE)
            );
            if (isShowing) return;
            isShowing = true;
            if (animated) {
                AnimatorListenerAdapter listenerAdapter = new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        isShowing = false;
                        expandMenu(false);
                    }
                };
                Animator a = ObjectAnimator.ofFloat(gamePlayingTagContainer, View.ALPHA, 0f, 1f);
                a.setDuration(300);
                a.addListener(listenerAdapter);
                a.start();
            }
        }
    }

    public void expandMenu(boolean expand) {
        expandMenu(expand, true);
    }

    /**
     * 靠边隐藏
     */
    public void expandMenu(boolean expand, boolean animated) {
        if (isHiding || isShowing || gamePlayingTagContainer == null) return;
        if (expand == menuExpandStatus) {
            return;
        }
        if (menuExpandAnimator != null) {
            menuExpandAnimator.cancel();
        }
        if (animated) {
            int v1, v2;
            if (expand) {
                changeGameNameAndCloseView(true);
                v1 = 0;
                v2 = menuExpandWidth;
            } else {
                menuExpandWidth = gamePalyingNameAndCloseBtnParent.getWidth();
                v1 = menuExpandWidth;
                v2 = 0;
            }
            menuExpandAnimator = ValueAnimator.ofInt(v1, v2);
            log("expandMenu", " , menuExpandStatus = " + menuExpandStatus
                    + " , v1 = " + v1
                    + " , v2 = " + v2
                    + " , width = " + gamePlayingTagContainer.getMeasuredWidth()
                    + " , rootWidth = " + gamePlayingRootView.getMeasuredWidth()
                    + " , menuExpandWidth = " + menuExpandWidth
            );
            menuExpandAnimator.setTarget(gamePalyingNameAndCloseBtnParent);
            menuExpandAnimator.setDuration(300);
            final int finalTemWidth = menuExpandWidth;
            menuExpandAnimator.addUpdateListener(animation -> {
                if (gamePlayingTagContainer == null) return;
                int value = (int) animation.getAnimatedValue();
                final ViewGroup.LayoutParams lp = gamePalyingNameAndCloseBtnParent.getLayoutParams();
                lp.width = value;
                gamePalyingNameAndCloseBtnParent.setLayoutParams(lp);
                if (expand) {
                    if (value == finalTemWidth) {
                        lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                        gamePalyingNameAndCloseBtnParent.setLayoutParams(lp);
                    }
                }
                log("expandMenu onAnimationUpdate", " , value = " + value
                        + " , getWidth = " + gamePlayingTagContainer.getWidth()
                        + " , getMeasuredWidth = " + gamePlayingTagContainer.getMeasuredWidth()
                        + " , lp.width = " + lp.width
                        + " , menuExpandWidth = " + menuExpandWidth
                );
            });
            menuExpandAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    log("expandMenu", " , onAnimationEnd ");
                    if (menuExpandAnimator != null && menuExpandAnimator.equals(animation)) {
                        menuExpandAnimator = null;
                        if (!expand) {
                            changeGameNameAndCloseView(false);
                        }
                    }
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    super.onAnimationCancel(animation);
                    log("expandMenu", " , onAnimationCancel ");
                    if (menuExpandAnimator != null && menuExpandAnimator.equals(animation)) {
                        menuExpandAnimator = null;
                    }
                }
            });
            menuExpandAnimator.start();
        } else {
            changeGameNameAndCloseView(expand);
        }
        menuExpandStatus = expand;
        handleBlurBackground();
    }

    /**
     * 改变container的背景
     *
     * @param isDraging 是否正在拖拽中，背景不同
     */
    private void changeGamePlayingTagContainerBg(boolean isDraging, int side) {
        if (isDraging) {
            if (mGamePlayingTagContainerBgHasChangedStatus != DragCallBack.SIDE_NONE) {
                mGamePlayingTagContainerBgHasChangedStatus = DragCallBack.SIDE_NONE;
                gamePlayingTagContainer.setRadiusAndShadow(AndroidUtilities.dp(26.5f), MryLayout.HIDE_RADIUS_SIDE_NONE, AndroidUtilities.dp(15), 1f);
            }
        } else {
            if (side == DragCallBack.SIDE_LEFT) {
                if (mGamePlayingTagContainerBgHasChangedStatus != DragCallBack.SIDE_LEFT) {
                    mGamePlayingTagContainerBgHasChangedStatus = DragCallBack.SIDE_LEFT;
                    gamePlayingTagContainer.setRadiusAndShadow(AndroidUtilities.dp(26.5f), MryLayout.HIDE_RADIUS_SIDE_LEFT, AndroidUtilities.dp(15), 1f);
                }
            } else {
                if (mGamePlayingTagContainerBgHasChangedStatus != DragCallBack.SIDE_RIGHT) {
                    mGamePlayingTagContainerBgHasChangedStatus = DragCallBack.SIDE_RIGHT;
                    gamePlayingTagContainer.setRadiusAndShadow(AndroidUtilities.dp(26.5f), MryLayout.HIDE_RADIUS_SIDE_RIGHT, AndroidUtilities.dp(15), 1f);
                }
            }
        }
    }

    private void changeGameNameAndCloseView(boolean show) {
        if (gamePalyingNameAndCloseBtnParent == null) {
            return;
        }
        if (show && gamePalyingNameAndCloseBtnParent.getVisibility() != View.VISIBLE) {
            gamePalyingNameAndCloseBtnParent.setVisibility(View.VISIBLE);
        } else if (!show && gamePalyingNameAndCloseBtnParent.getVisibility() != View.GONE) {
            gamePalyingNameAndCloseBtnParent.setVisibility(View.GONE);
        }
    }

    @SuppressLint("ObsoleteSdkInt")
    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
    private void handleBlurBackground() {
        if (!mShowBlur) {
            return;
        }
        if (rootViewContainer == null || gamePlayingRootView == null) return;
        BlurKit.init(rootViewContainer.getContext());
        if (menuExpandStatus) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                if (rootViewContainer != null) {
                    applyBlurDim(rootViewContainer);
                } else {
                    if (rootViewContainer != null && rootViewContainer.getContext() != null && rootViewContainer.getContext() instanceof Activity) {
                        Activity activity = (Activity) rootViewContainer.getContext();
                        applyBlurDim(activity);
                    }
                }
            }
        } else {
            gamePlayingRootView.setBackground(null);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
    private void applyBlurDim(ViewGroup dimView) {

        final Bitmap bitmap = BlurKit.getInstance().fastBlur(dimView, 10, 0.12f);
        final Drawable dimDrawable = new BitmapDrawable(null, bitmap);
        if (gamePlayingRootView != null) {
//            ViewGroupOverlay overlay = gamePlayingRootView.getOverlay();
//            overlay.add(dimDrawable);
            gamePlayingRootView.setBackground(dimDrawable);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR2)
    private void applyBlurDim(Activity activity) {
        ViewGroup parent = (ViewGroup) activity.getWindow().getDecorView().getRootView();

        Bitmap bitmap = BlurKit.getInstance().fastBlur(parent, 10, 0.25f);
        Drawable dimDrawable = new BitmapDrawable(null, bitmap);
        dimDrawable.setBounds(0, 0, parent.getWidth(), parent.getHeight());

        ViewGroupOverlay overlay = parent.getOverlay();
        overlay.add(dimDrawable);
    }

    public void log(String desc, String msg) {
        if (BuildVars.DEBUG_VERSION) {
            Log.i("GamePlayingPaused", "DragCallBack ===> " + desc + msg);
        }
    }

    public boolean canDestroy() {
        return canDestroy;
    }

    public static void destroy() {
        if (Instance == null) return;
        Instance.context = null;
        if (Instance.rootViewContainer != null && Instance.gamePlayingRootView != null) {
            Instance.gamePlayingRootView.removeAllViews();
            if (Instance.gamePlayingRootView.getParent() == Instance.rootViewContainer) {
                final int count = Instance.rootViewContainer.getChildCount();
                for (int i = 0; i < count; i++) {
                    final View child = Instance.rootViewContainer.getChildAt(i);
                    if (child instanceof DragHelperFrameLayout) {
                        Instance.rootViewContainer.removeView(child);
                        break;
                    }
                }
            }
        }
//        Instance.rootViewContainer = null;
//        Instance.actionBarLayout = null;
        Instance.gamePlayingRootView = null;
        Instance.gamePlayingTagContainer = null;
        Instance.gamePlayingTagIcon = null;
        Instance.gamePlayingTagName = null;
        Instance.gamePlayingCloseBtn = null;
        Instance.isHiding = false;
        Instance.isShowing = false;
        Instance.isFirstShow = true;
        Instance.menuExpandStatus = false;
        Instance.canDestroy = false;
        if (Instance.menuExpandAnimator != null) {
            Instance.menuExpandAnimator.cancel();
        }
        Instance.menuExpandAnimator = null;
        Instance.menuExpandWidth = 0;
        Instance.mGamePlayingTagContainerBgHasChangedStatus = DragCallBack.SIDE_RIGHT;
        Instance = null;
    }

}
