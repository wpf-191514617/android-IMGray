package im.rightkinghts.ui.settings;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.bjz.comm.net.utils.AppPreferenceUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.javaBean.fc.FollowedFcListBean;
import im.rightkinghts.javaBean.fc.HomeFcListBean;
import im.rightkinghts.javaBean.fc.RecommendFcListBean;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLoader;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.dialogs.DialogClearCache;
import im.rightkinghts.ui.dialogs.DialogCommonList;
import im.rightkinghts.ui.hui.friendscircle_v1.helper.FcDBHelper;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 存储使用情况
 */
public class CacheControlSettingActivity extends BaseFragment {
    private long databaseSize = -1;
    private long cacheSize = -1;
    private volatile boolean canceled = false;
    private boolean calculating = true;
    private long documentsSize = -1;
    private long audioSize = -1;
    private long musicSize = -1;
    private long photoSize = -1;
    private long videoSize = -1;
    private long totalSize = -1;
    private boolean[] clear = new boolean[6];

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        databaseSize = MessagesStorage.getInstance(currentAccount).getDatabaseSize();
        Utilities.globalQueue.postRunnable(() -> {
            cacheSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_CACHE), 0);
            if (canceled) {
                return;
            }
            photoSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_IMAGE), 0);
            if (canceled) {
                return;
            }
            videoSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_VIDEO), 0);
            if (canceled) {
                return;
            }
            documentsSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_DOCUMENT), 1);
            if (canceled) {
                return;
            }
            musicSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_DOCUMENT), 2);
            if (canceled) {
                return;
            }
            audioSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_AUDIO), 0);
            totalSize = cacheSize + videoSize + audioSize + photoSize + documentsSize + musicSize;
            AndroidUtilities.runOnUIThread(() -> {
                calculating = false;
                initState();
            });
        });

        return true;
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        canceled = true;
    }

    private long getDirectorySize(File dir, int documentsMusicType) {
        if (dir == null || canceled) {
            return 0;
        }
        long size = 0;
        if (dir.isDirectory()) {
            size = Utilities.getDirSize(dir.getAbsolutePath(), documentsMusicType);
        } else if (dir.isFile()) {
            size += dir.length();
        }
        return size;
    }

    private void cleanupFolders() {
        final AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setCanCancel(false);
        progressDialog.show();
        Utilities.globalQueue.postRunnable(() -> {
            boolean imagesCleared = false;
            for (int a = 0; a < 6; a++) {
                if (!clear[a]) {
                    continue;
                }
                int type = -1;
                int documentsMusicType = 0;
                if (a == 0) {
                    type = FileLoader.MEDIA_DIR_IMAGE;
                } else if (a == 1) {
                    type = FileLoader.MEDIA_DIR_VIDEO;
                } else if (a == 2) {
                    type = FileLoader.MEDIA_DIR_DOCUMENT;
                    documentsMusicType = 1;
                } else if (a == 3) {
                    type = FileLoader.MEDIA_DIR_DOCUMENT;
                    documentsMusicType = 2;
                } else if (a == 4) {
                    type = FileLoader.MEDIA_DIR_AUDIO;
                } else if (a == 5) {
                    type = FileLoader.MEDIA_DIR_CACHE;
                }
                if (type == -1) {
                    continue;
                }
                File file = FileLoader.checkDirectory(type);
                if (file != null) {
                    Utilities.clearDir(file.getAbsolutePath(), documentsMusicType, Long.MAX_VALUE);
                }
                if (type == FileLoader.MEDIA_DIR_CACHE) {
                    //重录账号清除去缓存
                    AppPreferenceUtil.putString("PublishFcBean", "");
                    FcDBHelper.getInstance().deleteAll(HomeFcListBean.class);
                    FcDBHelper.getInstance().deleteAll(RecommendFcListBean.class);
                    FcDBHelper.getInstance().deleteAll(FollowedFcListBean.class);

                    cacheSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_CACHE), documentsMusicType);
                    imagesCleared = true;
                } else if (type == FileLoader.MEDIA_DIR_AUDIO) {
                    audioSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_AUDIO), documentsMusicType);
                } else if (type == FileLoader.MEDIA_DIR_DOCUMENT) {
                    if (documentsMusicType == 1) {
                        documentsSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_DOCUMENT), documentsMusicType);
                    } else {
                        musicSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_DOCUMENT), documentsMusicType);
                    }
                } else if (type == FileLoader.MEDIA_DIR_IMAGE) {
                    imagesCleared = true;
                    photoSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_IMAGE), documentsMusicType);
                } else if (type == FileLoader.MEDIA_DIR_VIDEO) {
                    videoSize = getDirectorySize(FileLoader.checkDirectory(FileLoader.MEDIA_DIR_VIDEO), documentsMusicType);
                }
            }
            final boolean imagesClearedFinal = imagesCleared;
            totalSize = cacheSize + videoSize + audioSize + photoSize + documentsSize + musicSize;
            AndroidUtilities.runOnUIThread(() -> {
                if (imagesClearedFinal) {
                    ImageLoader.getInstance().clearMemory();
                }
                initState();
                try {
                    progressDialog.dismiss();
                } catch (Exception e) {
                    FileLog.e(e);
                }
            });
        });
    }

    private void initListener() {
        fragmentView.findViewById(R.id.rl_cache_period).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getParentActivity() == null) {
                    return;
                }
                List<String> arrList = new ArrayList<>();
                arrList.add(LocaleController.formatPluralString("Days", 3));
                arrList.add(LocaleController.formatPluralString("Weeks", 1));
                arrList.add(LocaleController.formatPluralString("Months", 1));
                arrList.add(LocaleController.getString("KeepMediaForever", R.string.KeepMediaForever));
                DialogCommonList dialogCommonList = new DialogCommonList(getParentActivity(), arrList, 0, new DialogCommonList.RecyclerviewItemClickCallBack() {
                    @Override
                    public void onRecyclerviewItemClick(int which) {
                        if (which == 0) {
                            SharedConfig.setKeepMedia(3);
                        } else if (which == 1) {
                            SharedConfig.setKeepMedia(0);
                        } else if (which == 2) {
                            SharedConfig.setKeepMedia(1);
                        } else if (which == 3) {
                            SharedConfig.setKeepMedia(2);
                        }
                        initState();
                        SharedConfig.checkKeepMedia();
                    }
                });
                dialogCommonList.show();
            }
        });

        fragmentView.findViewById(R.id.rl_clear_cache).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (totalSize <= 0 || getParentActivity() == null) {
                    return;
                }
                List<CacheInfo> arrList = new ArrayList<>();
                for (int a = 0; a < 6; a++) {
                    long size = 0;
                    CacheInfo cacheInfo = new CacheInfo();
                    if (a == 0) {
                        size = photoSize;
                    } else if (a == 1) {
                        size = videoSize;
                    } else if (a == 2) {
                        size = documentsSize;
                    } else if (a == 3) {
                        size = musicSize;
                    } else if (a == 4) {
                        size = audioSize;
                    } else if (a == 5) {
                        size = cacheSize;
                    }
                    if (size > 0) {
                        clear[a] = true;
                        cacheInfo.setMiIndex(a);
                        cacheInfo.setMlCacheSize(size);
                        arrList.add(cacheInfo);
                    } else {
                        clear[a] = false;
                    }
                }

                DialogClearCache dialogClearCache = new DialogClearCache(getParentActivity(), arrList, new DialogClearCache.CacheClearSelectCallback() {
                    @Override
                    public void onCacheClearSelect(boolean[] arrBln) {
                        for (int i = 0; i < arrList.size(); i++) {
                            clear[arrList.get(i).getMiIndex()] = arrBln[i];
                        }
                        cleanupFolders();
                    }
                });
                dialogClearCache.show();
            }
        });
    }

    private void initState() {
        int keepMedia = SharedConfig.keepMedia;
        String value;
        if (keepMedia == 0) {
            value = LocaleController.formatPluralString("Weeks", 1);
        } else if (keepMedia == 1) {
            value = LocaleController.formatPluralString("Months", 1);
        } else if (keepMedia == 3) {
            value = LocaleController.formatPluralString("Days", 3);
        } else {
            value = LocaleController.getString("KeepMediaForever", R.string.KeepMediaForever);
        }
        ((TextView) fragmentView.findViewById(R.id.tv_cache_period)).setText(value);
        //textCell.setTextAndValue(LocaleController.getString("KeepMedia", R.string.KeepMedia), value, false);

        ((TextView) fragmentView.findViewById(R.id.tv_clear_cache)).setText(totalSize == 0 ? LocaleController.getString("CacheEmpty", R.string.CacheEmpty) : AndroidUtilities.formatFileSize(totalSize));
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString("StorageUsage", R.string.StorageUsage));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_cache_control, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        initView(context);
        initListener();
        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        initState();
    }

    private void initView(Context context) {
//        fragmentView.findViewById(R.id.dividerTop).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvSaveCacheTimeGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.dividerServerFiles).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.dividerBottom).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));

        fragmentView.findViewById(R.id.rl_cache_period).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_server_file).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5),  Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_clear_cache).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );

    }

    public class CacheInfo {
        private long mlCacheSize;
        private int miIndex;

        public long getMlCacheSize() {
            return mlCacheSize;
        }

        public void setMlCacheSize(long mlCacheSize) {
            this.mlCacheSize = mlCacheSize;
        }

        public int getMiIndex() {
            return miIndex;
        }

        public void setMiIndex(int miIndex) {
            this.miIndex = miIndex;
        }
    }
}
