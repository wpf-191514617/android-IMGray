package im.rightkinghts.ui.utils;

import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import com.google.android.exoplayer2.util.Log;

import java.io.File;

import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.toast.ToastUtils;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/12/24 16:07
 * @description: apk下载
 */

public class DownloadUtils {

    private static volatile DownloadUtils instance;

    public static DownloadUtils getInstance(Context context) {
        if (instance == null) {
            instance = new DownloadUtils(context);
            instance.registerReceiver();
        }
        return instance;
    }


    //上下文
    private Context mContext;
    //下载器
    private DownloadManager mDownloadManager;
    //下载的ID
    private long mDownloadId;

    private String mDownloadUrl, mFileName;

    private boolean mIsDownloading;

    private DownloadListener mDownLoadListener;

    private final Handler mHandler = new Handler(Looper.getMainLooper());

    private final Runnable mQueryProgressRunnable = new Runnable() {

        @Override
        public void run() {
            queryProgress();
            if (mIsDownloading) {
                mHandler.postDelayed(mQueryProgressRunnable, 1000);
            }
        }
    };

    //广播监听下载的各个状态
    private BroadcastReceiver mDownloadReceiver;


    private DownloadUtils(Context context) {
        mContext = context;
    }

    /**
     * 注册广播
     */
    private void registerReceiver() {
        mDownloadReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (DownloadManager.ACTION_NOTIFICATION_CLICKED.equals(action)) {
                    showDownloadList();
                }
            }
        };
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        intentFilter.addAction(DownloadManager.ACTION_NOTIFICATION_CLICKED);
        mContext.registerReceiver(mDownloadReceiver, intentFilter);
    }

    public void startDownload(String downloadUrl, String version) {
        setDownloadUrl(downloadUrl);
        if (mFileName == null) {
            if (version != null) {
                mFileName = LocaleController.getString(R.string.AppName) + "_v" + version + ".apk";
            } else {
                mFileName = LocaleController.getString(R.string.AppName) + ".apk";
            }
        }
        startDownload();
    }

    /**
     * 开始下载
     */
    private void startDownload() {
        ToastUtils.show(R.string.StartDownload);
        if (mDownLoadListener != null) mDownLoadListener.onStart();

        mDownloadManager = (DownloadManager) mContext.getSystemService(Context.DOWNLOAD_SERVICE);
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(mDownloadUrl));
        request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_MOBILE | DownloadManager.Request.NETWORK_WIFI);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setTitle(LocaleController.getString(R.string.AppName)); // 通知标题信息
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, mFileName);
        request.setVisibleInDownloadsUi(true);  //显示下载界面
        request.allowScanningByMediaScanner();  //准许被系统扫描到
        try {
            mDownloadId = mDownloadManager.enqueue(request); // 加入下载队列
            if (mDownloadId != 0) {
                startQueryProgress();
            }
        } catch (IllegalArgumentException e) {
            if (mDownLoadListener != null) mDownLoadListener.onFailed();
            // "更新失败", "请在设置中开启下载管理"
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + "com.android.providers.downloads"));
            if (intent.resolveActivity(mContext.getPackageManager()) != null) {
                mContext.startActivity(intent);
            }
        }
    }

    /**
     * 显示下载列表
     */
    public void showDownloadList() {
        Intent downloadIntent = new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS);
        if (downloadIntent.resolveActivity(mContext.getPackageManager()) != null) {
            mContext.startActivity(downloadIntent);
        }
    }

    /**
     * 查询下载进度
     */
    private void queryProgress() {
        if (!mIsDownloading) return;
        // 通过ID向下载管理查询下载情况，返回一个cursor
        Cursor c = mDownloadManager.query(new DownloadManager.Query().setFilterById(mDownloadId));
        if (c != null && c.moveToFirst()) {
            int status = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS));
            logDebug("下载状态：" + status);
            switch (status) {
                case DownloadManager.STATUS_PAUSED: //下载暂停， 由系统触发
                case DownloadManager.STATUS_PENDING: //下载延迟， 由系统触发
                    break;
                case DownloadManager.STATUS_RUNNING: //正在下载， 由系统触发
                    long soFarSize = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                    long totalSize = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                    if (totalSize > 0) {
                        float percent = soFarSize * 1.0f / totalSize;
                        logDebug(String.format("total:%s kb soFar:%s kb", totalSize / 1024, soFarSize / 1024) + percent);
                        if (mDownLoadListener != null) {
                            mDownLoadListener.onProgress((int) (percent * 100), soFarSize / 1024, totalSize / 1024);
                        }
                    }
                    break;
                case DownloadManager.STATUS_SUCCESSFUL: //下载完成， 由系统触发
                    stopQueryProgress();
                    File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                    totalSize = c.getLong(c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                    if (mDownLoadListener != null) {
                        String fullName = downloadDir.getPath() + File.separator + mFileName;
                        logDebug(fullName);
                        mDownLoadListener.onFinish(fullName, totalSize);
                    }
                    Uri downloadUri = mDownloadManager.getUriForDownloadedFile(mDownloadId);
                    if (downloadUri != null) {
                        installApp(downloadUri);
                    }
                    onDestroy();
                    break;
                case DownloadManager.STATUS_FAILED: //下载失败， 由系统触发
                    if (mDownLoadListener != null) mDownLoadListener.onFailed();
                    break;
            }
        } else {
            stopQueryProgress();
            if (mDownLoadListener != null) mDownLoadListener.onFailed();
        }
        closeCursor(c);
    }

    private void closeCursor(Cursor cursor) {
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
    }

    private void logDebug(String msg) {
        if (BuildVars.DEBUG_VERSION) {
            Log.d(getClass().getName(), msg);
        }
    }

    /**
     * 移除下载并删除下载文件
     */
    public void removeDownload() {
        mDownloadManager.remove(mDownloadId);
        stopQueryProgress();
    }

    /**
     * 开始查询下载进度
     */
    private void startQueryProgress() {
        logDebug("startQueryProgress");
        mIsDownloading = true;
        mHandler.post(mQueryProgressRunnable);
    }

    /**
     * 停止查询下载进度
     */
    private void stopQueryProgress() {
        logDebug("stopQueryProgress");
        mIsDownloading = false;
        mHandler.removeCallbacks(mQueryProgressRunnable);
    }

    public boolean isDownloading() {
        return mIsDownloading;
    }

    public void onDestroy() {
        try {
            stopQueryProgress(); //停止查询下载进度
            mContext.unregisterReceiver(mDownloadReceiver);
            mContext = null;
            logDebug("onDestroy");
            instance = null;
        } catch (Exception e) {
            FileLog.e(getClass().getName() + " ---> " + e.getMessage());
        }
    }

    /**
     * 安装apk
     */
    private void installApp(Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        logDebug("installApp uri = " + uri.toString());
        mContext.startActivity(intent);
    }

    public DownloadUtils setDownloadUrl(String downloadUrl) {
        this.mDownloadUrl = downloadUrl;
        return this;
    }

    public DownloadUtils setFileName(String fileName) {
        this.mFileName = fileName;
        return this;
    }

    public DownloadUtils setDownloadListener(DownloadListener listener) {
        this.mDownLoadListener = listener;
        return this;
    }


    public interface DownloadListener {

        void onStart();

        void onProgress(int percent, long soFarSize, long totalSize);

        void onFinish(String fileFullPath, long totalSize);

        void onFailed();
    }
}
