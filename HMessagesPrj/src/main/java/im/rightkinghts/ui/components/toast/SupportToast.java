package im.rightkinghts.ui.components.toast;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.ArrayMap;
import android.view.WindowManager;
import android.widget.Toast;

/**
 * desc   : Toast 无通知栏权限兼容
 */
public final class SupportToast extends BaseToast {

    /**
     * 吐司弹窗显示辅助类
     */
    private final ToastHelper mToastHelper;

    public SupportToast(Context context) {
        super(context);
        mToastHelper = new ToastHelper(this, context);
    }

    @Override
    public void show() {
        // 显示吐司
        mToastHelper.show();
    }

    @Override
    public void cancel() {
        // 取消显示
        mToastHelper.cancel();
    }


    /**
     * desc   : 自定义 Toast 辅助类
     */
    private static final class ToastHelper extends Handler {

        /**
         * 当前的吐司对象
         */
        private final Toast mToast;

        /**
         * WindowManager 辅助类
         */
        private final WindowHelper mWindowHelper;

        /**
         * 当前应用的包名
         */
        private final String mPackageName;

        /**
         * 当前是否已经显示
         */
        private boolean isShow;

        ToastHelper(Toast toast, Context context) {
            super(Looper.getMainLooper());
            mToast = toast;
            mPackageName = context.getPackageName();
            mWindowHelper = WindowHelper.register(this, context);
        }

        @Override
        public void handleMessage(Message msg) {
            // 收到取消显示的消息
            cancel();
        }

        /***
         * 显示吐司弹窗
         */
        void show() {
            if (!isShow) {
            /*
             这里解释一下，为什么不复用 WindowManager.LayoutParams 这个对象
             因为如果复用了，不同 Activity 之间不能共用一个，第一个 Activity 调用显示方法可以显示出来，但是会导致后面的 Activity 都显示不出来
             又或者说，非第一次调用显示方法的 Activity 都会把这个显示请求推送给之前第一个调用显示的 Activity 上面，如果第一个 Activity 已经销毁，还会报以下异常
             android.view.WindowManager$BadTokenException:
             Unable to add window -- token android.os.BinderProxy@ef1ccb6 is not valid; is your activity running?
             */
                final WindowManager.LayoutParams params = new WindowManager.LayoutParams();

            /*
            // 为什么不能加 TYPE_TOAST，因为通知权限在关闭后设置显示的类型为 Toast 会报错
            // android.view.WindowManager$BadTokenException: Unable to add window -- token null is not valid; is your activity running?
            params.type = WindowManager.LayoutParams.TYPE_TOAST;
            */

            /*
            // 这个是旧版本的写法，新版本已经废弃，因为 Activity onPause 方法被调用后这里把 Toast 取消显示了，这样做的原因：防止内存泄露
            // 判断是否为 Android 6.0 及以上系统并且有悬浮窗权限
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(mToast.getView().getContext())) {
                // 解决使用 WindowManager 创建的 Toast 只能显示在当前 Activity 的问题
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    params.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
                } else {
                    params.type = WindowManager.LayoutParams.TYPE_PHONE;
                }
            }
            */
                params.height = WindowManager.LayoutParams.WRAP_CONTENT;
                params.width = WindowManager.LayoutParams.WRAP_CONTENT;
                params.format = PixelFormat.TRANSLUCENT;
                params.windowAnimations = android.R.style.Animation_Toast;
                params.flags = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
                params.packageName = mPackageName;
                // 重新初始化位置
                params.gravity = mToast.getGravity();
                params.x = mToast.getXOffset();
                params.y = mToast.getYOffset();

                try {
                    // 如果这个 View 对象被重复添加到 WindowManager 则会抛出异常
                    // java.lang.IllegalStateException:
                    // View android.widget.TextView has already been added to the window manager.
                    mWindowHelper.getWindowManager().addView(mToast.getView(), params);
                    // 当前已经显示
                    isShow = true;
                    // 添加一个移除吐司的任务
                    sendEmptyMessageDelayed(0, mToast.getDuration() == LENGTH_LONG ?
                            ToastStrategy.LONG_DURATION_TIMEOUT : ToastStrategy.SHORT_DURATION_TIMEOUT);
                } catch (NullPointerException | IllegalStateException | WindowManager.BadTokenException ignored) {
                }
            }
        }

        /**
         * 取消吐司弹窗
         */
        void cancel() {
            // 移除之前移除吐司的任务
            removeMessages(0);
            if (isShow) {
                try {
                    // 如果当前 WindowManager 没有附加这个 View 则会抛出异常
                    // java.lang.IllegalArgumentException:
                    // View=android.widget.TextView not attached to window manager
                    mWindowHelper.getWindowManager().removeViewImmediate(mToast.getView());
                } catch (NullPointerException | IllegalArgumentException ignored) {
                }
                // 当前没有显示
                isShow = false;
            }
        }
    }


    /**
     * desc   : WindowManager 辅助类（用于获取当前 Activity 的 WindowManager 对象）
     */
    @TargetApi(Build.VERSION_CODES.KITKAT)
    private static final class WindowHelper implements Application.ActivityLifecycleCallbacks {

        /**
         * Activity 存放集合
         */
        private final ArrayMap<String, Activity> mActivitySet = new ArrayMap<>();

        /**
         * 用于 Activity 暂停时移除 WindowManager
         */
        private final ToastHelper mToastHelper;

        /**
         * 当前 Activity 对象标记
         */
        private String mCurrentTag;

        private WindowHelper(ToastHelper toast) {
            mToastHelper = toast;
        }

        static WindowHelper register(ToastHelper toast, Context context) {
            WindowHelper window = new WindowHelper(toast);
            if (context instanceof Application) {
                ((Application) context).registerActivityLifecycleCallbacks(window);
            }
            return window;
        }

        /**
         * 获取一个WindowManager对象
         *
         * @return 如果获取不到则抛出空指针异常
         */
        WindowManager getWindowManager() throws NullPointerException {
            if (mCurrentTag != null) {
                // 如果使用的 WindowManager 对象不是当前 Activity 创建的，则会抛出异常
                // android.view.WindowManager$BadTokenException: Unable to add window -- token null is not for an application
                Activity activity = mActivitySet.get(mCurrentTag);
                if (activity != null) {
                    return getWindowManagerObject(activity);
                }
            }
            throw new NullPointerException();
        }

        /**
         * {@link Application.ActivityLifecycleCallbacks}
         */

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            mCurrentTag = getObjectTag(activity);
            mActivitySet.put(mCurrentTag, activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {
            mCurrentTag = getObjectTag(activity);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            mCurrentTag = getObjectTag(activity);
        }

        // A 跳转 B 页面的生命周期方法执行顺序：
        // onPause(A) ---> onCreate(B) ---> onStart(B) ---> onResume(B) ---> onStop(A) ---> onDestroyed(A)

        @Override
        public void onActivityPaused(Activity activity) {
            // 取消这个吐司的显示
            mToastHelper.cancel();
            // 不能放在 onStop 或者 onDestroyed 方法中，因为此时新的 Activity 已经创建完成，必须在这个新的 Activity 未创建之前关闭这个 WindowManager
            // 调用取消显示会直接导致新的 Activity 的 onCreate 调用显示吐司可能显示不出来的问题（又或者有时候会立马显示然后立马消失的那种效果）
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            // 移除对这个 Activity 的引用
            mActivitySet.remove(getObjectTag(activity));
            // 如果当前的 Activity 是最后一个的话
            if (getObjectTag(activity).equals(mCurrentTag)) {
                // 清除当前标记
                mCurrentTag = null;
            }
        }

        /**
         * 获取一个对象的独一无二的标记
         */
        private static String getObjectTag(Object object) {
            // 对象所在的包名 + 对象的内存地址
            return object.getClass().getName() + Integer.toHexString(object.hashCode());
        }

        /**
         * 获取一个 WindowManager 对象
         */
        private static WindowManager getWindowManagerObject(Activity activity) {
            return ((WindowManager) activity.getSystemService(Context.WINDOW_SERVICE));
        }
    }
}
