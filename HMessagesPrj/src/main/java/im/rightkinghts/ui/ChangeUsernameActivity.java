package im.rightkinghts.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Selection;
import android.text.Spannable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.ThemeDescription;
import im.rightkinghts.ui.actionbar.XAlertDialog;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.filter.MaxByteLengthFilter;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletDialogUtil;
import im.rightkinghts.ui.hviews.MryEditText;

/**
 * Copyright (C), 2019,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 修改app号，由之前的“用户名”变为了“app号”
 */
public class ChangeUsernameActivity extends BaseFragment {

    private View doneButton;
    private TextView checkTextView;
    private TextView helpTextView;

    private int checkReqId;
    private String lastCheckName;
    private Runnable checkRunnable;
    private boolean lastNameAvailable;
    private boolean ignoreCheck;

    private final static int done_button = 1;
    private MryEditText etAppCode;
    private ImageView ivClear;

    public class LinkSpan extends ClickableSpan {

        private String url;

        public LinkSpan(String value) {
            url = value;
        }

        @Override
        public void updateDrawState(TextPaint ds) {
            super.updateDrawState(ds);
            ds.setUnderlineText(false);
        }

        @Override
        public void onClick(View widget) {
            try {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("label", url);
                clipboard.setPrimaryClip(clip);
                ToastUtils.show(R.string.LinkCopied);
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
    }

    private static class LinkMovementMethodMy extends LinkMovementMethod {
        @Override
        public boolean onTouchEvent(TextView widget, Spannable buffer, MotionEvent event) {
            try {
                boolean result = super.onTouchEvent(widget, buffer, event);
                if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    Selection.removeSelection(buffer);
                }
                return result;
            } catch (Exception e) {
                FileLog.e(e);
            }
            return false;
        }
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString(R.string.ChangeAppNameCode));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == done_button) {
                    saveName();
                }
            }
        });

        ActionBarMenu menu = actionBar.createMenu();
        doneButton = menu.addItem(done_button, LocaleController.getString(R.string.Done));

        TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
        if (user == null) {
            user = UserConfig.getInstance(currentAccount).getCurrentUser();
        }

        fragmentView = new LinearLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        LinearLayout linearLayout = (LinearLayout) fragmentView;
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        fragmentView.setOnTouchListener((v, event) -> true);

        FrameLayout nameContainer = new FrameLayout(context);
        nameContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        nameContainer.setPadding(AndroidUtilities.dp(15), 0, AndroidUtilities.dp(15), 0);
        linearLayout.addView(nameContainer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 55, 10, 10, 10, 10));

        etAppCode = new MryEditText(context);
        etAppCode.setTextSize(16);
        etAppCode.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        etAppCode.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        etAppCode.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        etAppCode.setMaxLines(1);
        etAppCode.setLines(1);
        etAppCode.setSingleLine(true);
        etAppCode.setGravity(Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT));
        etAppCode.setInputType(InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        etAppCode.setImeOptions(EditorInfo.IME_ACTION_DONE);
        etAppCode.setHint(LocaleController.getString(R.string.EmptyAppNameCodeTips));
        etAppCode.setFilters(new InputFilter[]{new MaxByteLengthFilter()});
        etAppCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                if (ignoreCheck) {
                    return;
                }
                if (checkTextView != null) {
                    checkUserName(etAppCode.getText().toString(), false);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable == null || editable.toString().trim().length() == 0) {
                    if (doneButton != null) {
                        doneButton.setEnabled(false);
                        doneButton.setAlpha(0.5f);
                    }
                    if (ivClear != null) {
                        ivClear.setVisibility(View.GONE);
                    }
                } else {
                    if (doneButton != null) {
                        doneButton.setEnabled(true);
                        doneButton.setAlpha(1f);
                    }
                    if (ivClear != null) {
                        ivClear.setVisibility(View.VISIBLE);
                    }
                }
            }
        });
        etAppCode.setOnEditorActionListener((textView, i, keyEvent) -> {
            if (i == EditorInfo.IME_ACTION_DONE && doneButton != null) {
                doneButton.performClick();
                return true;
            }
            return false;
        });
        etAppCode.setFilters(new InputFilter[]{(source, start, end, dest, dstart, dend) -> {
            if (source != null) {
                if (" ".equals(source.toString())) {
                    return "";
                }
            }
            return null;
        }});
        nameContainer.addView(etAppCode, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 0, 0, AndroidUtilities.dp(20), 0));

        ivClear = new ImageView(context);
        ivClear.setImageResource(R.mipmap.ic_clear_remarks);
        nameContainer.addView(ivClear, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL | Gravity.RIGHT));
        ivClear.setOnClickListener(v -> {
            if (etAppCode != null) {
                etAppCode.setText(null);
            }
        });

        checkTextView = new TextView(context);
        checkTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        checkTextView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        linearLayout.addView(checkTextView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT, 24, 10, 24, 0));

        helpTextView = new TextView(context);
        helpTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        helpTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText8));
        helpTextView.setGravity(LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT);
        helpTextView.setText(TextUtils.concat(LocaleController.getString("AppCodeHelp1", R.string.AppCodeHelp1) + "\n\n" + LocaleController.getString("AppCodeHelp2", R.string.AppCodeHelp2)));
        helpTextView.setLinkTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteLinkText));
        helpTextView.setHighlightColor(Theme.getColor(Theme.key_windowBackgroundWhiteLinkSelection));
        helpTextView.setMovementMethod(new LinkMovementMethodMy());
        linearLayout.addView(helpTextView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT, 24, 10, 24, 0));

        checkTextView.setVisibility(View.GONE);

        if (user != null && user.username != null && user.username.length() > 0) {
            ignoreCheck = true;
            etAppCode.setText(user.username);
            etAppCode.setSelection(etAppCode.length());
            ignoreCheck = false;
        }

        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences preferences = MessagesController.getGlobalMainSettings();
        boolean animations = preferences.getBoolean("view_animations", true);
        if (!animations) {
            etAppCode.requestFocus();
            AndroidUtilities.showKeyboard(etAppCode);
        }
    }

    private boolean checkUserName(final String name, boolean alert) {
        if (name != null && name.length() > 0) {
            checkTextView.setVisibility(View.VISIBLE);
        } else {
            checkTextView.setVisibility(View.GONE);
        }
        if (alert && name.length() == 0) {
            return true;
        }
        if (checkRunnable != null) {
            AndroidUtilities.cancelRunOnUIThread(checkRunnable);
            checkRunnable = null;
            lastCheckName = null;
            if (checkReqId != 0) {
                ConnectionsManager.getInstance(currentAccount).cancelRequest(checkReqId, true);
            }
        }
        lastNameAvailable = false;
        if (name != null) {
            if (name.startsWith("_") || name.endsWith("_")) {
                checkTextView.setText(LocaleController.getString("UsernameInvalid", R.string.UsernameInvalid));
                checkTextView.setTag(Theme.key_windowBackgroundWhiteRedText4);
                checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText4));
                return false;
            }
            for (int a = 0; a < name.length(); a++) {
                char ch = name.charAt(a);
                if (a == 0 && ch >= '0' && ch <= '9') {
                    if (alert) {
//                        AlertsCreator.showSimpleAlert(this, LocaleController.getString("UsernameInvalidStartNumber", R.string.UsernameInvalidStartNumber));
                        WalletDialogUtil.showSingleBtnWalletDialog(this, null, LocaleController.getString("UsernameInvalidStartNumber", R.string.UsernameInvalidStartNumber), LocaleController.getString(R.string.OK), true, null, null);
                    } else {
                        checkTextView.setText(LocaleController.getString("UsernameInvalidStartNumber", R.string.UsernameInvalidStartNumber));
                        checkTextView.setTag(Theme.key_windowBackgroundWhiteRedText4);
                        checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText4));
                    }
                    return false;
                }
                if (!(ch >= '0' && ch <= '9' || ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' || ch == '_')) {
                    if (alert) {
//                        AlertsCreator.showSimpleAlert(this, LocaleController.getString("UsernameInvalid", R.string.UsernameInvalid));
                        WalletDialogUtil.showSingleBtnWalletDialog(this, null, LocaleController.getString("UsernameInvalid", R.string.UsernameInvalid), LocaleController.getString(R.string.OK), true, null, null);
                    } else {
                        checkTextView.setText(LocaleController.getString("UsernameInvalid", R.string.UsernameInvalid));
                        checkTextView.setTag(Theme.key_windowBackgroundWhiteRedText4);
                        checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText4));
                    }
                    return false;
                }
            }
        }
        if (name == null || name.length() == 0 || name.length() < 5) {
            if (name == null || name.length() == 0) {
                if (alert) {
//                    AlertsCreator.showSimpleAlert(this, LocaleController.getString("NoAppNameCodePleaseReEnter", R.string.NoAppNameCodePleaseReEnter));
                    WalletDialogUtil.showSingleBtnWalletDialog(this, null, LocaleController.getString("NoAppNameCodePleaseReEnter", R.string.NoAppNameCodePleaseReEnter), LocaleController.getString(R.string.OK), true, null, null);
                } else {
                    checkTextView.setText(LocaleController.getString("NoAppNameCodePleaseReEnter", R.string.NoAppNameCodePleaseReEnter));
                }
            } else {
                if (alert) {
//                    AlertsCreator.showSimpleAlert(this, LocaleController.getString("UsernameInvalidShort", R.string.UsernameInvalidShort));
                    WalletDialogUtil.showSingleBtnWalletDialog(this, null, LocaleController.getString("UsernameInvalidShort", R.string.UsernameInvalidShort), LocaleController.getString(R.string.OK), true, null, null);
                } else {
                    checkTextView.setText(LocaleController.getString("UsernameInvalidShort", R.string.UsernameInvalidShort));
                }
            }
            checkTextView.setTag(Theme.key_windowBackgroundWhiteRedText4);
            checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText4));
            return false;
        }
        if (name.length() > 24) {
            if (alert) {
//                AlertsCreator.showSimpleAlert(this, LocaleController.getString("UsernameInvalidLong", R.string.UsernameInvalidLong));
                WalletDialogUtil.showSingleBtnWalletDialog(this, null, LocaleController.getString("UsernameInvalidLong", R.string.UsernameInvalidLong), LocaleController.getString(R.string.OK), true, null, null);
            } else {
                checkTextView.setText(LocaleController.getString("UsernameInvalidLong", R.string.UsernameInvalidLong));
                checkTextView.setTag(Theme.key_windowBackgroundWhiteRedText4);
                checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText4));
            }
            return false;
        }

        if (!alert) {
            String currentName = UserConfig.getInstance(currentAccount).getCurrentUser().username;
            if (currentName == null) {
                currentName = "";
            }
            if (name.equals(currentName)) {
                checkTextView.setText(LocaleController.formatString("UsernameAvailable", R.string.UsernameAvailable, name));
                checkTextView.setTag(Theme.key_windowBackgroundWhiteGreenText);
                checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGreenText));
                return true;
            }

            checkTextView.setVisibility(View.GONE);
//            checkTextView.setText(LocaleController.getString("AppCodeChecking", R.string.AppCodeChecking));
//            checkTextView.setTag(Theme.key_windowBackgroundWhiteGrayText8);
//            checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText8));
            lastCheckName = name;
            checkRunnable = () -> {
                TLRPC.TL_account_checkUsername req = new TLRPC.TL_account_checkUsername();
                req.username = name;
                checkReqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                    checkReqId = 0;
                    if (lastCheckName != null && lastCheckName.equals(name)) {
                        if (error == null && response instanceof TLRPC.TL_boolTrue) {
//                            checkTextView.setText(LocaleController.formatString("UsernameAvailable", R.string.UsernameAvailable, name));
//                            checkTextView.setTag(Theme.key_windowBackgroundWhiteGreenText);
//                            checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGreenText));
                            lastNameAvailable = true;
                        } else {
                            checkTextView.setText(LocaleController.getString("UsernameInUse", R.string.UsernameInUse));
                            checkTextView.setTag(Theme.key_windowBackgroundWhiteRedText4);
                            checkTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText4));
                            checkTextView.setVisibility(View.VISIBLE);
                            lastNameAvailable = false;
                        }
                    }
                }), ConnectionsManager.RequestFlagFailOnServerErrors);
            };
            AndroidUtilities.runOnUIThread(checkRunnable, 300);
        }
        return true;
    }

    private void saveName() {
        String ret = etAppCode.getText().toString();
        if (TextUtils.isEmpty(ret)) {
//            AlertsCreator.showSimpleAlert(ChangeUsernameActivity.this, LocaleController.getString("NoAppNameCodePleaseReEnter", R.string.NoAppNameCodePleaseReEnter));
            WalletDialogUtil.showSingleBtnWalletDialog(this, null, LocaleController.getString("NoAppNameCodePleaseReEnter", R.string.NoAppNameCodePleaseReEnter), LocaleController.getString(R.string.OK), true, null, null);
            return;
        }

        if (!checkUserName(ret, true)) {
            return;
        }
        checkTextView.setVisibility(View.GONE);
        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        if (getParentActivity() == null || user == null) {
            return;
        }
        String currentName = user.username;
        if (currentName == null) {
            currentName = "";
        }
        String newName = etAppCode.getText().toString();
        if (currentName.equals(newName)) {
            finishFragment();
            return;
        }

        final XAlertDialog progressDialog = new XAlertDialog(getParentActivity(), 4);
        progressDialog.setLoadingText(LocaleController.getString(R.string.SettingUp));

        final TLRPC.TL_account_updateUsername req = new TLRPC.TL_account_updateUsername();
        req.username = newName;

        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_NAME);
        final int reqId = ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> {
            if (error == null) {
                final TLRPC.User user1 = (TLRPC.User) response;
                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        progressDialog.setLoadingImage(getParentActivity().getResources().getDrawable(R.mipmap.ic_apply_send_done), AndroidUtilities.dp(30), AndroidUtilities.dp(20));
                        progressDialog.setLoadingText(LocaleController.getString(R.string.SetupSuccess));
                        fragmentView.postDelayed(() -> progressDialog.dismiss(), 2000);
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                    ArrayList<TLRPC.User> users = new ArrayList<>();
                    users.add(user1);
                    MessagesController.getInstance(currentAccount).putUsers(users, false);
                    MessagesStorage.getInstance(currentAccount).putUsersAndChats(users, null, false, true);
                    UserConfig.getInstance(currentAccount).saveConfig(true);
                    finishFragment();
                });
            } else {
                AndroidUtilities.runOnUIThread(() -> {
                    try {
                        progressDialog.dismiss();
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
//                    AlertsCreator.processError(currentAccount, error, ChangeUsernameActivity.this, req);
                    String msg;
                    if ("ALREDY_CHANGE".equals(error.text)) {
                        msg = LocaleController.getString("AlreadyChangeAppNameCodeTips", R.string.AlreadyChangeAppNameCodeTips);
                    } else {
                        msg = LocaleController.getString(R.string.OperationFailedPleaseTryAgain);
                    }
                    WalletDialogUtil.showSingleBtnWalletDialog(this, LocaleController.getString(R.string.SetupAppNameCodeFail), msg, LocaleController.getString(R.string.OK), true, null, null);
                });
            }
        }, ConnectionsManager.RequestFlagFailOnServerErrors);
        ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId, classGuid);

        progressDialog.setOnCancelListener(dialog -> ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true));
        progressDialog.show();
    }

    @Override
    public void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        if (isOpen) {
            etAppCode.requestFocus();
            AndroidUtilities.showKeyboard(etAppCode);
        }
    }

    @Override
    public ThemeDescription[] getThemeDescriptions() {
        return new ThemeDescription[]{
                new ThemeDescription(fragmentView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),

                new ThemeDescription(actionBar, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_ITEMSCOLOR, null, null, null, null, Theme.key_actionBarDefaultIcon),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_TITLECOLOR, null, null, null, null, Theme.key_actionBarDefaultTitle),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SELECTORCOLOR, null, null, null, null, Theme.key_actionBarDefaultSelector),

                new ThemeDescription(helpTextView, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_windowBackgroundWhiteGrayText8),

                new ThemeDescription(checkTextView, ThemeDescription.FLAG_TEXTCOLOR | ThemeDescription.FLAG_CHECKTAG, null, null, null, null, Theme.key_windowBackgroundWhiteRedText4),
                new ThemeDescription(checkTextView, ThemeDescription.FLAG_TEXTCOLOR | ThemeDescription.FLAG_CHECKTAG, null, null, null, null, Theme.key_windowBackgroundWhiteGreenText),
                new ThemeDescription(checkTextView, ThemeDescription.FLAG_TEXTCOLOR | ThemeDescription.FLAG_CHECKTAG, null, null, null, null, Theme.key_windowBackgroundWhiteGrayText8),
        };
    }
}
