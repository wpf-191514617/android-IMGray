package im.rightkinghts.ui.hui.mine;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.BuildConfig;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.SerializedData;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.IpChangeActivity;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.WebviewActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.components.voip.VoIPHelper;
import im.rightkinghts.ui.constants.Constants;
import im.rightkinghts.ui.hcells.IndexTextCell;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @create-date: 2019/11/29 10:12
 * @description: 关于软件的信息
 */
public class AboutAppActivity extends BaseFragment {

    private RecyclerListView rv;
    private PageSelectionAdapter<Integer, PageHolder> adapter;
    private int pressCount;


    @SuppressLint("SetTextI18n")
    @Override
    public View createView(Context context) {
        initActionBar(context);
        fragmentView = initContentView(context);

        return fragmentView;
    }

    private void initActionBar(Context context) {
        actionBar = createActionBar(context);
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                super.onItemClick(id);
                if (id == -1) {
                    finishFragment();
                }
            }
        });
        actionBar.setTitle(LocaleController.getString("AboutApp", R.string.AboutApp));
    }

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    public void onResume() {
        super.onResume();
        getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }

    @Override
    public void onFragmentDestroy() {
        getParentActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER);
        super.onFragmentDestroy();
    }

    private View initContentView(Context context) {
        NestedScrollView myScrollView = new NestedScrollView(context);
        myScrollView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        myScrollView.setFillViewport(true);

        LinearLayout par = new LinearLayout(context);
        par.setOrientation(LinearLayout.VERTICAL);
        par.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        ImageView ivLogo = new ImageView(context);
        ivLogo.setImageResource(R.mipmap.ic_logo);
        par.addView(ivLogo, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL,
                0, AndroidUtilities.dp(30), 0, AndroidUtilities.dp(5)));

        TextView tvAppName = new TextView(context);
        addTextView(par, tvAppName, 14, Theme.getColor(Theme.key_windowBackgroundWhiteBlackText),
                LocaleController.getString("AppName", R.string.AppName)
                , LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));

        TextView tvAppVersion = new TextView(context);
        addTextView(par, tvAppVersion, 13, Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2),
                LocaleController.getString("Version", R.string.Version) + " " + AndroidUtilities.getVersionName(context)
                , LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL,
                        0, AndroidUtilities.dp(2), 0, 0));

        tvAppVersion.setOnLongClickListener(v -> {
            if (!BuildVars.RELEASE_VERSION || true) {
                pressCount++;
                if (pressCount >= 2 /*|| BuildVars.DEBUG_PRIVATE_VERSION*/) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                    builder.setTitle(LocaleController.getString("DebugMenu", R.string.DebugMenu));
                    CharSequence[] items;
                    items = new CharSequence[]{
                            LocaleController.getString("DebugSendLogs", R.string.DebugSendLogs),
                            LocaleController.getString("DebugClearLogs", R.string.DebugClearLogs),
                            LocaleController.getString("DebugMenuResetDialogs", R.string.DebugMenuResetDialogs),
                            BuildVars.LOGS_ENABLED ? LocaleController.getString("DebugMenuDisableLogs", R.string.DebugMenuDisableLogs) : LocaleController.getString("DebugMenuEnableLogs", R.string.DebugMenuEnableLogs),
                            SharedConfig.inappCamera ? LocaleController.getString("DebugMenuDisableCamera", R.string.DebugMenuDisableCamera) : LocaleController.getString("DebugMenuEnableCamera", R.string.DebugMenuEnableCamera),
                            LocaleController.getString("DebugMenuClearMediaCache", R.string.DebugMenuClearMediaCache),
                            LocaleController.getString("DebugMenuCallSettings", R.string.DebugMenuCallSettings),
                            null,
                            BuildVars.RELEASE_VERSION ? LocaleController.getString("CheckAppUpdates", R.string.CheckAppUpdates) : null,
                            LocaleController.getString("DebugMenuReadAllDialogs", R.string.DebugMenuReadAllDialogs),
                            BuildVars.RELEASE_VERSION ? null : "切换IP",
                    };
                    builder.setItems(items, (dialog, which) -> {
                        if (which == 0) {
                            sendLogs();
                        } else if (which == 1) {
                            FileLog.cleanupLogs();
                        } else if (which == 2) {
                            MessagesController.getInstance(currentAccount).forceResetDialogs();
                        } else if (which == 3) {
                            BuildVars.LOGS_ENABLED = !BuildVars.LOGS_ENABLED;
                            SharedPreferences sharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("systemConfig", Context.MODE_PRIVATE);
                            sharedPreferences.edit().putBoolean("logsEnabled", BuildVars.LOGS_ENABLED).commit();
                        } else if (which == 4) {
                            SharedConfig.toggleInappCamera();
                        } else if (which == 5) {
                            MessagesStorage.getInstance(currentAccount).clearSentMedia();
                            SharedConfig.setNoSoundHintShowed(false);
                            SharedPreferences.Editor editor = MessagesController.getGlobalMainSettings().edit();
                            editor.remove("archivehint").remove("archivehint_l").remove("gifhint").remove("soundHint").commit();
                        } else if (which == 6) {
                            VoIPHelper.showCallDebugSettings(getParentActivity());
                        } else if (which == 7) {
                            SharedConfig.toggleRoundCamera16to9();
                        } else if (which == 8) {
                            ((LaunchActivity) getParentActivity()).checkAppUpdate(true);
                        } else if (which == 9) {
                            MessagesStorage.getInstance(currentAccount).readAllDialogs();
                        } else if (which == 10) {
                            presentFragment(new IpChangeActivity());
                        }
                    });
                    builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                    showDialog(builder.create());
                } else {
                    try {
                        ToastUtils.show("¯\\_(ツ)_/¯");
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                }
            }
            return true;
        });

        rv = new RecyclerListView(context);
        rv.setLayoutManager(new LinearLayoutManager(context));
        rv.setVerticalScrollBarEnabled(false);
        rv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        rv.setNestedScrollingEnabled(false);
        rv.setOnItemClickListener((view, position) -> {
            switch (position) {
                case 0:
                    performService(this);
                    break;
                case 1:
                    presentFragment(new WebviewActivity(Constants.URL_USER_AGREEMENT, null));
                    break;
                case 2:
                    presentFragment(new WebviewActivity(Constants.URL_PRIVACY_POLICY, null));
                    break;
                case 3:
                    ((LaunchActivity) getParentActivity()).checkAppUpdate(true);
                    break;
            }
        });
        adapter = new PageSelectionAdapter<Integer, PageHolder>(getParentActivity()) {
            @NonNull
            @Override
            public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
                View view = new IndexTextCell(getContext());
                return new PageHolder(view);
            }

            @Override
            public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull Integer item) {
                switch (position) {
                    case 0:
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("OnlineService", R.string.OnlineService),
                                0, R.mipmap.icon_arrow_right, true);
                        break;
                    case 1:
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("UserAgreementOnly", R.string.UserAgreementOnly),
                                0, R.mipmap.icon_arrow_right, true);
                        break;
                    case 2:
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("PrivacyPolicyWithoutBookTitleMark", R.string.PrivacyPolicyWithoutBookTitleMark),
                                0, R.mipmap.icon_arrow_right, true);
                        break;
                    case 3:
                        ((IndexTextCell) holder.itemView).setTextAndIcon(LocaleController.getString("CheckForUpdates", R.string.CheckForUpdates), 0, R.mipmap.icon_arrow_right, true);
                        break;
                }
                holder.itemView.invalidate();
            }
        };
        adapter.setData(Arrays.asList(0, 1, 2, 3));
        adapter.setShowLoadMoreViewEnable(false);
        rv.setAdapter(adapter);
        LinearLayout.LayoutParams lp = LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f);
        lp.topMargin = AndroidUtilities.dp(30);
        par.addView(rv, lp);

//        TextView tvSoftwareLicenseAgreement = new TextView(context);
//        tvSoftwareLicenseAgreement.setOnClickListener(v -> ToastUtils.show("developing");
//        addTextView(par, tvSoftwareLicenseAgreement, 12,
//                Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader),
//                LocaleController.getString("SoftwareLicenseAgreementBookTitleMark", R.string.SoftwareLicenseAgreementBookTitleMark),
//                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL,
//                        0, 0, 0, AndroidUtilities.dp(1))
//        );
//
//        TextView tvAnd = new TextView(context);
//        addTextView(par, tvAnd, 12,
//                Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2),
//                LocaleController.getString("and", R.string.and),
//                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL,
//                        0, 0, 0, AndroidUtilities.dp(1))
//        );
//
//        TextView tvPrivacyPolicy = new TextView(context);
//        tvPrivacyPolicy.setOnClickListener(v -> TToastUtils.show("developing");
//        addTextView(par, tvPrivacyPolicy, 12,
//                Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader),
//                LocaleController.getString("PrivacyPolicyBookTitleMark", R.string.PrivacyPolicyBookTitleMark),
//                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL,
//                        0, 0, 0, AndroidUtilities.dp(5))
//        );

        myScrollView.addView(par, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        return myScrollView;
    }


    public void performService(BaseFragment fragment) {
        int currentAccount = fragment.getCurrentAccount();
        final SharedPreferences preferences = MessagesController.getMainSettings(currentAccount);
        int uid = preferences.getInt("support_id", 0);
        TLRPC.User supportUser = null;
        if (uid != 0) {
            supportUser = MessagesController.getInstance(currentAccount).getUser(uid);
            if (supportUser == null) {
                String userString = preferences.getString("support_user", null);
                if (userString != null) {
                    try {
                        byte[] datacentersBytes = Base64.decode(userString, Base64.DEFAULT);
                        if (datacentersBytes != null) {
                            SerializedData data = new SerializedData(datacentersBytes);
                            supportUser = TLRPC.User.TLdeserialize(data, data.readInt32(false), false);
                            if (supportUser != null && supportUser.id == 333000) {
                                supportUser = null;
                            }
                            data.cleanup();
                        }
                    } catch (Exception e) {
                        FileLog.e(e);
                        supportUser = null;
                    }
                }
            }
        }
        if (supportUser == null) {
            final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
            progressDialog.show();
            TLRPC.TL_help_getSupport req = new TLRPC.TL_help_getSupport();
            ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
                if (error == null) {
                    final TLRPC.TL_help_support res = (TLRPC.TL_help_support) response;
                    AndroidUtilities.runOnUIThread(() -> {
                        SharedPreferences.Editor editor = preferences.edit();
                        editor.putInt("support_id", res.user.id);
                        SerializedData data = new SerializedData();
                        res.user.serializeToStream(data);
                        editor.putString("support_user", Base64.encodeToString(data.toByteArray(), Base64.DEFAULT));
                        editor.commit();
                        data.cleanup();
                        try {
                            progressDialog.dismiss();
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                        ArrayList<TLRPC.User> users = new ArrayList<>();
                        users.add(res.user);
                        MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, true, true);
                        MessagesController.getInstance(currentAccount).putUser(res.user, false);
                        Bundle args = new Bundle();
                        args.putInt("user_id", res.user.id);
                        fragment.presentFragment(new ChatActivity(args));
                    });
                } else {
                    AndroidUtilities.runOnUIThread(() -> {
                        try {
                            progressDialog.dismiss();
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                    });
                }
            });
        } else {
            MessagesController.getInstance(currentAccount).putUser(supportUser, true);
            Bundle args = new Bundle();
            args.putInt("user_id", supportUser.id);
            fragment.presentFragment(new ChatActivity(args));
        }
    }

    private void sendLogs() {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog progressDialog = new AlertDialog(getParentActivity(), 3);
        progressDialog.setCanCancel(false);
        progressDialog.show();
        Utilities.globalQueue.postRunnable(() -> {
            try {
                File sdCard = ApplicationLoader.applicationContext.getExternalFilesDir(null);
                File dir = new File(sdCard.getAbsolutePath() + "/logs");

                File zipFile = new File(dir, "logs.zip");
                if (zipFile.exists()) {
                    zipFile.delete();
                }

                File[] files = dir.listFiles();

                boolean[] finished = new boolean[1];

                BufferedInputStream origin = null;
                ZipOutputStream out = null;
                try {
                    FileOutputStream dest = new FileOutputStream(zipFile);
                    out = new ZipOutputStream(new BufferedOutputStream(dest));
                    byte[] data = new byte[1024 * 64];

                    for (int i = 0; i < files.length; i++) {
                        FileInputStream fi = new FileInputStream(files[i]);
                        origin = new BufferedInputStream(fi, data.length);

                        ZipEntry entry = new ZipEntry(files[i].getName());
                        out.putNextEntry(entry);
                        int count;
                        while ((count = origin.read(data, 0, data.length)) != -1) {
                            out.write(data, 0, count);
                        }
                        if (origin != null) {
                            origin.close();
                            origin = null;
                        }
                    }
                    finished[0] = true;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (origin != null) {
                        origin.close();
                    }
                    if (out != null) {
                        out.close();
                    }
                }

                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        progressDialog.dismiss();
                    } catch (Exception ignore) {

                    }
                    if (finished[0]) {
                        Uri uri;
                        if (Build.VERSION.SDK_INT >= 24) {
                            uri = FileProvider.getUriForFile(getParentActivity(), BuildConfig.APPLICATION_ID + ".provider", zipFile);
                        } else {
                            uri = Uri.fromFile(zipFile);
                        }

                        Intent i = new Intent(Intent.ACTION_SEND);
                        if (Build.VERSION.SDK_INT >= 24) {
                            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        }
                        i.setType("message/rfc822");
                        i.putExtra(Intent.EXTRA_EMAIL, "");
                        i.putExtra(Intent.EXTRA_SUBJECT, "Logs from " + LocaleController.getInstance().formatterStats.format(System.currentTimeMillis()));
                        i.putExtra(Intent.EXTRA_STREAM, uri);
                        getParentActivity().startActivityForResult(Intent.createChooser(i, "Select email application."), 500);
                    } else {
                        ToastUtils.show(R.string.ErrorOccurred);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void addTextView(LinearLayout parent, TextView tv, int textSize, int textColor, CharSequence text, ViewGroup.LayoutParams lp) {
        if (tv == null) return;
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSize);
        tv.setTextColor(textColor);
        tv.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        tv.setText(text);
        parent.addView(tv, lp);
    }
}
