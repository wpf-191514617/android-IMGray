package im.rightkinghts.ui.hui.friendscircle_v1.view;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;

import com.bjz.comm.net.bean.FCEntitysRequest;
import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import cn.dreamtobe.kpswitch.widget.KPSwitchPanelRelativeLayout;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.Emoji;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.utils.ShapeUtils;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.EditTextBoldCursor;
import im.rightkinghts.ui.components.EmojiView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.ChooseAtContactsActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.utils.KeyboardUtils;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.method.AtUserMethod;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.method.MethodContext;
import im.rightkinghts.ui.hui.friendscircle_v1.view.edittext.span.AtUserSpan;
import im.rightkinghts.ui.hui.friendscircle_v1.view.toast.FcToastUtils;
import im.rightkinghts.ui.hviews.MryAlphaImageView;

public class FcDoReplyDialog extends Dialog implements NotificationCenter.NotificationCenterDelegate, ChooseAtContactsActivity.ContactsActivityDelegate {
    //    private KPSwitchRootRelativeLayout rlRootView;
    private EditTextBoldCursor etReply;
    private EmojiView mEmojiView;
    private KPSwitchPanelRelativeLayout llEmoji;
    private Activity mActivity;
    private FrameLayout flEtContainer;
    private ImageView ivEmoji;
    private MryAlphaImageView ivSend;
    private final Window dialogWindow;
    private OnFcDoReplyListener listener;
    private int maxContentLen = 400;
    private MethodContext methodContext;
    private boolean isEnableAtUser = false;//是否可以弹窗@联系人
    private final RelativeLayout rlContentView;
    private ViewTreeObserver.OnGlobalLayoutListener attach;
    private boolean isAutoDismiss = false;//判断键盘是否通过表情图标切换取消显示，如果是通过键盘本身按钮取消键盘显示就dismiss dialog

    private HashMap<Long, Editable> lastUnPostContent = null;//保留上次未发布评论或回复的内容
    private boolean isNewReply = true;
    private long currentForumId = -1;

    public FcDoReplyDialog(@NonNull Context context) {
        super(context, R.style.FcDoReplyDialogStyle);
        this.mActivity = (Activity) context;
        RelativeLayout rlRootView = new RelativeLayout(mActivity);
        RelativeLayout.LayoutParams layoutParams = LayoutHelper.createRelative(ViewGroup.LayoutParams.MATCH_PARENT, LayoutHelper.MATCH_PARENT);
        rlRootView.setLayoutParams(layoutParams);
        rlRootView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUnPostContent();
                dismiss();
            }
        });

        rlContentView = new RelativeLayout(mActivity);
        RelativeLayout.LayoutParams pLayoutParams = LayoutHelper.createRelative(ViewGroup.LayoutParams.MATCH_PARENT, LayoutHelper.WRAP_CONTENT);
        pLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rlContentView.setLayoutParams(pLayoutParams);
//        rlContentView.setBackgroundColor(mActivity.getResources().getColor(R.color.white));
        rlContentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        flEtContainer = new FrameLayout(mActivity);
        flEtContainer.setId(flEtContainer.hashCode());

        ivSend = new MryAlphaImageView(context);
        ivSend.setId(ivSend.hashCode());
        ivSend.setImageResource(R.drawable.ic_send);
        ivSend.getDrawable().setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_chat_messagePanelSend), PorterDuff.Mode.MULTIPLY));
        ivSend.setOnClickListener(v -> {
            tryPublishComment();
            dismiss();
        });
        RelativeLayout.LayoutParams ivSendLp = LayoutHelper.createRelative(40, 40);
        ivSendLp.addRule(RelativeLayout.ALIGN_PARENT_END);
        ivSendLp.addRule(RelativeLayout.CENTER_VERTICAL);
        ivSendLp.addRule(RelativeLayout.ALIGN_TOP, flEtContainer.getId());
        ivSendLp.addRule(RelativeLayout.ALIGN_BOTTOM, flEtContainer.getId());
        ivSend.setLayoutParams(ivSendLp);
        ivSend.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        rlContentView.addView(ivSend);

        ivEmoji = new ImageView(mActivity);
        ivEmoji.setId(ivEmoji.hashCode());
        RelativeLayout.LayoutParams ivEmojiLp = LayoutHelper.createRelative(40, 40);
        ivEmojiLp.addRule(RelativeLayout.LEFT_OF, ivSend.getId());
        ivEmojiLp.addRule(RelativeLayout.CENTER_VERTICAL);
        ivEmojiLp.addRule(RelativeLayout.ALIGN_TOP, flEtContainer.getId());
        ivEmojiLp.addRule(RelativeLayout.ALIGN_BOTTOM, flEtContainer.getId());
        ivEmoji.setLayoutParams(ivEmojiLp);
        ivEmoji.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        ivEmoji.setImageResource(R.drawable.emoji_menu);
        rlContentView.addView(ivEmoji);

        RelativeLayout.LayoutParams etLp = LayoutHelper.createRelative(ViewGroup.LayoutParams.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, RelativeLayout.ALIGN_PARENT_TOP);
        etLp.setMarginStart(AndroidUtilities.dp(15));
        etLp.topMargin = AndroidUtilities.dp(18);
        etLp.bottomMargin = AndroidUtilities.dp(18);
        etLp.addRule(RelativeLayout.LEFT_OF, ivEmoji.getId());
        flEtContainer.setLayoutParams(etLp);
//        flEtContainer.setBackgroundResource(R.drawable.shape_bg_detail_page_bottom_reply);
        flEtContainer.setBackground(ShapeUtils.createStrokeAndFill(mActivity.getResources().getColor(R.color.color_FFD8D8D8), AndroidUtilities.dp(1), AndroidUtilities.dp(20), Theme.getColor(Theme.key_windowBackgroundWhite)));
        flEtContainer.setMinimumHeight(AndroidUtilities.dp(40));
        flEtContainer.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(2), AndroidUtilities.dp(16), AndroidUtilities.dp(2));
        rlContentView.addView(flEtContainer);

        rlRootView.addView(rlContentView);
        initReply();
        initEmoji();
        setContentView(rlRootView);

        dialogWindow = getWindow();
        dialogWindow.setBackgroundDrawable(null);
        WindowManager.LayoutParams lp = dialogWindow.getAttributes();
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        //设置窗口高度为包裹内容
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;
        dialogWindow.setAttributes(lp);
        dialogWindow.getDecorView().setPadding(0, 0, 0, 0);
        mActivity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialogWindow.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        dialogWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        setCanceledOnTouchOutside(true);
        setOnKeyListener(new OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    saveUnPostContent();
                    dismiss();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        KLog.d("---------通知" + id);
        if (id == NotificationCenter.emojiDidLoad) {
            if (mEmojiView != null) {
                mEmojiView.invalidateViews();
            }
        }
    }

    /**
     * 初始化回复view
     */
    private void initReply() {
        etReply = new EditTextBoldCursor(mActivity);
        etReply.setBackground(null);
        etReply.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        etReply.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        etReply.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxContentLen)});//设置最大输入长度
        etReply.setHint("");
        etReply.setImeOptions(EditorInfo.IME_ACTION_DONE);//设置键盘显示完成按钮
        etReply.setInputType(InputType.TYPE_TEXT_FLAG_MULTI_LINE);//设置文字显示多行
        etReply.setSingleLine(false);
        if (Theme.getCurrentTheme().isDark()) {
            etReply.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        }
        etReply.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        etReply.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                tryPublishComment();
                dismiss();
                return true;
            }
            return false;
        });
        etReply.addTextChangedListener(new TextWatcher() {
            private int beforeCount;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                beforeCount = s.toString().length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String setMsg = s.toString();
                if (setMsg.length() >= maxContentLen) {
                    FcToastUtils.show("不能输入更多啦～");
                }
                if (isEnableAtUser && setMsg.length() >= beforeCount && etReply.getSelectionEnd() > 0 && setMsg.charAt(etReply.getSelectionEnd() - 1) == '@' && listener != null) {
                    FcDoReplyDialog.this.dismiss();
                    // 输入@跳转联系人选择界面
                    Bundle args = new Bundle();
                    ChooseAtContactsActivity chooseAtContactsActivity = new ChooseAtContactsActivity(args);
                    chooseAtContactsActivity.setDelegate(FcDoReplyDialog.this);
                    listener.startFragment(chooseAtContactsActivity);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                changeSendBtn();
            }
        });
        methodContext = new MethodContext();
        methodContext.setMethod(AtUserMethod.INSTANCE);
        methodContext.init(etReply);

        flEtContainer.addView(etReply, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT,
                LayoutHelper.MATCH_PARENT, Gravity.START | Gravity.CENTER_VERTICAL));
    }

    /**
     * 初始化表情view
     */
    private void initEmoji() {
        llEmoji = new KPSwitchPanelRelativeLayout(mActivity);
        int validPanelHeight = KeyboardUtils.getValidPanelHeight(mActivity);
        llEmoji.setLayoutParams(LayoutHelper.createRelative(ViewGroup.LayoutParams.MATCH_PARENT, validPanelHeight, RelativeLayout.BELOW, flEtContainer.getId()));
        mEmojiView = new EmojiView(false, false, mActivity, false, null);
        llEmoji.addView(mEmojiView, LayoutHelper.createRelative(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.emojiDidLoad);
        mEmojiView.setDelegate(new EmojiView.EmojiViewDelegate() {
            @Override
            public boolean onBackspace() {
                if (etReply.length() == 0) {
                    return false;
                }
                etReply.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL));
                return true;
            }

            @Override
            public void onEmojiSelected(String symbol) {
                int i = etReply.getSelectionEnd();
                if (i < 0) {
                    i = 0;
                }
                try {
                    CharSequence localCharSequence = Emoji.replaceEmoji(symbol, etReply.getPaint().getFontMetricsInt(), AndroidUtilities.dp(20), false);
                    etReply.setText(etReply.getText().insert(i, localCharSequence));
                    int j = i + localCharSequence.length();
                    etReply.setSelection(j, j);
                } catch (Exception e) {
                    FileLog.e(e);
                }
            }

            @Override
            public void onClearEmojiRecent() {
                AlertDialog.Builder builder = new AlertDialog.Builder(mActivity);
                builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                builder.setMessage(LocaleController.getString("ClearRecentEmoji", R.string.ClearRecentEmoji));
                builder.setPositiveButton(LocaleController.getString("ClearButton", R.string.ClearButton).toUpperCase(), (dialogInterface, i) -> mEmojiView.clearRecentEmoji());
                builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
            }
        });
        ivEmoji.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isAutoDismiss = true;
                if (llEmoji.getVisibility() == View.VISIBLE) {
//                    etReply.requestFocus();
                    llEmoji.setVisibility(View.INVISIBLE);
                    AndroidUtilities.showKeyboard(etReply);
                } else {
//                    etReply.clearFocus();
                    AndroidUtilities.hideKeyboard(etReply);
                }
            }
        });
        attach = KeyboardUtils.attach(mActivity, llEmoji, new KeyboardUtils.OnKeyboardShowingListener() {
            @Override
            public void onKeyboardShowing(boolean isShowing) {
                if (isShowing) {
                    llEmoji.setVisibility(View.GONE);
                    if (isNewReply) {
                        if (currentForumId != -1 && lastUnPostContent != null && lastUnPostContent.size() > 0 && lastUnPostContent.containsKey(currentForumId) && lastUnPostContent.get(currentForumId) != null) {
                            etReply.setText(lastUnPostContent.get(currentForumId));
                        } else {
                            etReply.setText("");
                        }
                        isNewReply = false;
                    }
                } else {
                    if (isAutoDismiss) {
                        llEmoji.setVisibility(View.VISIBLE);
                    } else {
                        saveUnPostContent();
                        dismiss();
                    }
                }
                isAutoDismiss = false;
            }
        });
        rlContentView.addView(llEmoji);
    }

    /**
     * 尝试发布评论
     */
    private void tryPublishComment() {
        //评论发布
        Editable text = etReply.getText();
        if (!TextUtils.isEmpty(text.toString().trim())) {
            String mStrContent = text.toString().trim();
            if (listener != null) {
                String replaceStr = mStrContent;
                ArrayList<FCEntitysRequest> atUserBeanList = null;
                if (isEnableAtUser) {//如果有@联系人
                    atUserBeanList = new ArrayList<>();
                    AtUserSpan[] spans = text.getSpans(0, text.length(), AtUserSpan.class);
                    if (spans.length > 1) {//当插入多个@好友，需要重新排序
                        Arrays.sort(spans, (o1, o2) -> text.getSpanStart(o1) - text.getSpanStart(o2));
                    }
                    for (AtUserSpan atUserSpan : spans) {
                        FCEntitysRequest fcEntitysRequest = new FCEntitysRequest("@" + atUserSpan.getNickName(), atUserSpan.getUserID(), atUserSpan.getAccessHash());
                        atUserBeanList.add(fcEntitysRequest);
                        if (!TextUtils.isEmpty(atUserSpan.getUserName())) {//替换字符串
                            String s = "@" + atUserSpan.getNickName() + "(" + atUserSpan.getUserName() + ")";
                            if (replaceStr.contains(s)) {
                                replaceStr = replaceStr.replace(s, "@" + atUserSpan.getNickName());
                            }
                        }
                    }
                }
                listener.onInputReplyContent(replaceStr, atUserBeanList);
                //删除保留草稿
                if (currentForumId != -1 && lastUnPostContent != null && lastUnPostContent.size() > 0 && lastUnPostContent.containsKey(currentForumId)) {
                    lastUnPostContent.remove(currentForumId);
                }
                currentForumId = -1;
                etReply.setText("");
            }
        }
    }

    /**
     * 保存未发布内容
     */
    public void saveUnPostContent() {
        Editable text = etReply.getText();
        if (currentForumId != -1 && text != null && text.length() > 0) {
            if (lastUnPostContent == null) {
                lastUnPostContent = new HashMap<>();
            }
            lastUnPostContent.put(currentForumId, text);
        }
    }

    @Override
    public void dismiss() {
//        etReply.setText("");
        etReply.clearFocus();
        AndroidUtilities.hideKeyboard(etReply);
        super.dismiss();
    }

    /**
     * @param receiver       hint
     * @param forumId        帖子id
     * @param isEnableAtUser 是否可以@
     * @param isComment      评论true 回复false
     */
    public void show(String receiver, long forumId, boolean isEnableAtUser, boolean isComment) {
        if (etReply != null) {
            String hint = "";
            if (!TextUtils.isEmpty(receiver)) {//如果是回复
                if (isComment) {
                    hint = String.format("%s%s", mActivity.getString(R.string.friends_circle_hint_edittext_comment), receiver);
                } else {
                    hint = String.format("%s%s", mActivity.getString(R.string.friends_circle_hint_edittext_reply), receiver);
                }
                if (!hint.endsWith("...")) {
                    hint = hint + "...";
                }
            }
            etReply.setHint(hint);
            if (!isComment) {//统一回复不可以@好友
                this.isEnableAtUser = false;
            } else {
                this.isEnableAtUser = isEnableAtUser;
            }

            currentForumId = forumId;
            isNewReply = true;
            this.show();
            etReply.setFocusable(true);
            etReply.setFocusableInTouchMode(true);
            etReply.requestFocus();
            AndroidUtilities.showKeyboard(etReply);
        }
    }

    /**
     * 改变发布评论按钮的状态
     */
    private void changeSendBtn() {
        if (ivSend == null) return;
        if (etReply == null || etReply.getText() == null) {
            ivSend.setEnabled(false);
        }
        String comment = etReply.getText().toString().trim();
        ivSend.setEnabled(!TextUtils.isEmpty(comment));
    }

    public void onDestroy() {
        NotificationCenter.getInstance(UserConfig.selectedAccount).removeObserver(this, NotificationCenter.emojiDidLoad);
        if (dialogWindow != null) {
            dialogWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        if (attach != null) {
            KeyboardUtils.detach(mActivity, attach);
        }
        if (mActivity != null) {
            mActivity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        if (mEmojiView != null) {
            mEmojiView.onDestroy();
        }
        if (lastUnPostContent != null) {
            lastUnPostContent.clear();
            lastUnPostContent = null;
        }
    }

    @Override
    public void didSelectContact(TLRPC.User user) {
        this.show();
        if (user != null && !TextUtils.isEmpty(user.first_name)) {
            String nickName = user.first_name.trim();
            Editable text = etReply.getText();
            if (text instanceof SpannableStringBuilder) {
                int index = text.toString().indexOf("@", etReply.getSelectionEnd() - 1);
                if (index != -1) {
                    text.delete(index, index + 1);
                }
                AtUserSpan insertAtUserSpan = new AtUserSpan(user.id, nickName, user.username, "@" + nickName, user.access_hash);
                AtUserSpan[] spans = text.getSpans(0, text.length(), AtUserSpan.class);
                Arrays.sort(spans, (o1, o2) -> text.getSpanStart(o1) - text.getSpanStart(o2));
                for (AtUserSpan result : spans) {
                    if (TextUtils.equals(result.getShowName(), insertAtUserSpan.getShowName())) {
                        if (result.getUserID() == insertAtUserSpan.getUserID()) {
                            insertAtUserSpan.setShowName(result.getShowName());
                        } else {
                            insertAtUserSpan.setShowName(insertAtUserSpan.getShowName() + (TextUtils.isEmpty(insertAtUserSpan.getUserName()) ? "" : "(" + insertAtUserSpan.getUserName() + ")"));
                        }
                    } else if (result.getUserID() == insertAtUserSpan.getUserID()) {
                        insertAtUserSpan.setShowName(result.getShowName());
                    }

                }
                etReply.getText().insert(etReply.getSelectionStart(), methodContext.newSpannable(insertAtUserSpan)).insert(etReply.getSelectionStart(), " ");
            }
        }
    }

    public interface OnFcDoReplyListener {
        void onInputReplyContent(String content, ArrayList<FCEntitysRequest> atUserBeanList);

        void startFragment(BaseFragment baseFragment);
    }

    public void setListener(OnFcDoReplyListener listener) {
        this.listener = listener;
    }
}
