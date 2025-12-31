package im.rightkinghts.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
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
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.filter.MaxByteLengthFilter;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hviews.MryEditText;

/**
 * Copyright (C), 2019,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 编辑昵称，即{@link TLRPC.User#first_name}
 */
public class ChangeNameActivity extends BaseFragment {

    private View doneButton;

    private final static int done_button = 1;
    private MryEditText etNickname;
    private ImageView ivClear;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString("EditNickname", R.string.EditNickname));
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

        fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView.setOnTouchListener((v, event) -> true);

        FrameLayout nameContainer = new FrameLayout(context);
        nameContainer.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        nameContainer.setPadding(AndroidUtilities.dp(15), 0, AndroidUtilities.dp(15), 0);
        ((FrameLayout) fragmentView).addView(nameContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 55, AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10)));

        etNickname = new MryEditText(context);
        etNickname.setTextSize(16);
        etNickname.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        etNickname.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        etNickname.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        etNickname.setMaxLines(1);
        etNickname.setLines(1);
        etNickname.setSingleLine(true);
        etNickname.setGravity(Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT));
        etNickname.setInputType(InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        etNickname.setImeOptions(EditorInfo.IME_ACTION_DONE);
        etNickname.setHint(LocaleController.getString(R.string.EmptyNicknameTips));
        etNickname.setFilters(new InputFilter[]{new MaxByteLengthFilter()});
        etNickname.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s == null || s.toString().trim().length() == 0) {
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
        etNickname.setOnEditorActionListener((textView, i, keyEvent) -> {
            if (i == EditorInfo.IME_ACTION_DONE && doneButton != null) {
                doneButton.performClick();
                return true;
            }
            return false;
        });
        nameContainer.addView(etNickname, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 0, 0, AndroidUtilities.dp(20), 0));

        ivClear = new ImageView(context);
        ivClear.setImageResource(R.mipmap.ic_clear_remarks);
        nameContainer.addView(ivClear, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL | Gravity.RIGHT));
        ivClear.setOnClickListener(v -> {
            if (etNickname != null) {
                etNickname.setText(null);
            }
        });

        if (user != null) {
            etNickname.setText(user.first_name);
            if (etNickname.getText() != null) {
                etNickname.setSelection(etNickname.getText().length());
            }
        }
        return fragmentView;
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences preferences = MessagesController.getGlobalMainSettings();
        boolean animations = preferences.getBoolean("view_animations", true);
        if (!animations && etNickname != null) {
            etNickname.requestFocus();
            AndroidUtilities.showKeyboard(etNickname);
        }
    }

    private void saveName() {
        TLRPC.User currentUser = UserConfig.getInstance(currentAccount).getCurrentUser();
        if (currentUser == null) {
            return;
        }
        String newFirst = etNickname.getText().toString();
        if (TextUtils.isEmpty(newFirst)) {
            ToastUtils.show(R.string.EmptyNameTips);
            return;
        }
        if (currentUser.first_name != null && currentUser.first_name.equals(newFirst)) {
            finishFragment();
            return;
        }
        TLRPC.TL_account_updateProfile req = new TLRPC.TL_account_updateProfile();
        req.flags = 3;
        req.first_name = newFirst;
        req.last_name = "";
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error != null) {
                ToastUtils.show(R.string.ModifyFail);
            } else {
                TLRPC.User newUser = (TLRPC.User) response;
                if (newUser != null) {
                    TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(UserConfig.getInstance(currentAccount).getClientUserId());
                    if (user != null) {
                        user.first_name = newUser.first_name;
                        user.last_name = newUser.last_name;
                    }
                }
                UserConfig.getInstance(currentAccount).saveConfig(true);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_NAME);
                ToastUtils.show(R.string.ModifySuccess);
                finishFragment();
            }
        }));
    }

    @Override
    public void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
        if (isOpen) {
            AndroidUtilities.runOnUIThread(() -> {
                if (etNickname != null) {
                    etNickname.requestFocus();
                    AndroidUtilities.showKeyboard(etNickname);
                }
            }, 100);
        }
    }

    @Override
    public ThemeDescription[] getThemeDescriptions() {
        return new ThemeDescription[]{
                new ThemeDescription(fragmentView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),

                new ThemeDescription(actionBar, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_ITEMSCOLOR, null, null, null, null, Theme.key_actionBarDefaultIcon),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_TITLECOLOR, null, null, null, null, Theme.key_actionBarDefaultTitle),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SELECTORCOLOR, null, null, null, null, Theme.key_actionBarDefaultSelector)
        };
    }
}
