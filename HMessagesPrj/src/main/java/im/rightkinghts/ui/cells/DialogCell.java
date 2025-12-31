package im.rightkinghts.ui.cells;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.Interpolator;

import com.google.android.exoplayer2.util.Log;

import java.math.BigDecimal;
import java.util.ArrayList;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.DialogObject;
import im.rightkinghts.messenger.Emoji;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.ImageReceiver;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MediaDataController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.DialogsActivity;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.CheckBoxBase;
import im.rightkinghts.ui.components.CubicBezierInterpolator;
import im.rightkinghts.ui.components.MessageBackgroundDrawable;
import im.rightkinghts.ui.components.RLottieDrawable;
import im.rightkinghts.ui.components.StaticLayoutEx;
import im.rightkinghts.ui.components.TypefaceSpan;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version 1.0
 * @create-date 2019/10/17 11:38
 * @description Dialogs UI  列表每个item的模板
 * <em> 界面复杂，修改做好备注</em>
 */
public class DialogCell extends BaseCell {

    /**
     * <p>使用在自定义UI的样式中，与DialogsActivity 和 DialogsFragment 显示无关</p>
     */
    public static class CustomDialog {
        public String name;
        public String message;
        public int id;
        public int unread_count;
        public boolean pinned;
        public boolean muted;
        public int type;
        public int date;
        public boolean verified;
        public boolean isMedia;
        public boolean sent;
    }

    private CustomDialog customDialog;

    // 当前活跃的账户
    private int currentAccount = UserConfig.selectedAccount;
    // 当前dialog的id
    private long currentDialogId;

    // TODO: 2019/10/17 不知道是干啥的
    private int currentDialogFolderId;
    // TODO: 2019/10/17
    private int currentDialogFolderDialogsCount;

    // 当前编辑日期，不知到干啥的
    private int currentEditDate;
    // 判断当前item显示 是否是单纯的dialog
    private boolean isDialogCell;
    // 上一条消息的日期
    private int lastMessageDate;
    // 当前对话的未读消息数
    private int unreadCount;
    // 是否标记为未读， [标记为未读后右下角有一个远点]
    private boolean markUnread;

    // TODO: 2019/10/17
    private int mentionCount;
    //
    private boolean lastUnreadState;
    // 上一条发送消息的状态[发送失败|发送中|已发送|已读]
    private int lastSendState;
    // 该条对话框是否被设置成静音
    private boolean dialogMuted;
    // 消息封装[应该是最后一条]
    private MessageObject message;
    // 是否清楚聊天记录
    private boolean clearingDialog;
    // FIXME: 2019/10/17 上一条消息的内容
    private CharSequence lastMessageString;
    // TODO: 2019/10/17
    private int index;
    // d对话框的类型
    private int dialogsType;

    // TODO: 2019/10/17
    private int folderId;
    private int messageId;

    // 归档的item是否隐藏
    private boolean archiveHidden;

    // TODO 进度条？
    private float cornerProgress;
    // 上次更新时间
    private long lastUpdateTime;
    // TODO 在线进度条？
    private float onlineProgress;

    private float clipProgress;
    // 顶部pannel
    private int topClip;
    // 底部pannel
    private int bottomClip;
    // X方向移动
    private float translationX;
    // 是否在滑动中
    private boolean isSliding;

    // lottie动画  归档动画
    private RLottieDrawable translationDrawable;
    // 平移动画的状态
    private boolean translationAnimationStarted;
    private boolean drawRevealBackground;
    private float currentRevealProgress;
    private float currentRevealBounceProgress;
    private float archiveBackgroundProgress;

    // Dialog的头像显示控件
    private ImageReceiver avatarImage = new ImageReceiver(this);
    // 头像
    private AvatarDrawable avatarDrawable = new AvatarDrawable();
    //头像上边距，左边距
    private int avatarLeft;

    private boolean animatingArchiveAvatar;
    private float animatingArchiveAvatarProgress;

    // 反弹的动画消息，插值器
    private BounceInterpolator interpolator = new BounceInterpolator();

    private TLRPC.User user;
    private TLRPC.Chat chat;
    private TLRPC.EncryptedChat encryptedChat;

    // 上次打印的字符串
    private CharSequence lastPrintString;
    // 草稿消息
    private TLRPC.DraftMessage draftMessage;
    // 选择框
    private CheckBoxBase checkBox;
    //是否显示选择框
    private boolean checkBoxVisible;
    //是否动画显示选择框时
    private boolean checkBoxAnimationInProgress;
    private float checkBoxAnimationProgress;
    private long lastCheckBoxAnimationTime;
    private int checkBoxTranslation;

    // 使用三行文字显示
    public boolean useForceThreeLines;
    // 使用分割线
    public boolean useSeparator;
    // 全屏分割线
    public boolean fullSeparator;
    // TODO: 2019/10/17
    public boolean fullSeparator2;

    // 名字向左偏移量
    private int nameLeft;
    // 名字内容容器
    private StaticLayout nameLayout;

    //私聊锁图标
    private boolean drawSecretLockIcon;
    //群聊group图标
    private boolean drawGroupIcon;
    //频道channel图标
    private boolean drawBroadcastIcon;
    //机器人bot图标
    private boolean drawBotIcon;

    //关闭通知图标的偏移
    private int nameMuteLeft;

    //时间边距
    private int timeTop;
    //时间左边距
    private int timeLeft;
    //时间Layout
    private StaticLayout timeLayout;

    //对方已读的图标
    private boolean drawCheck1;
    //已发送的图标
    private boolean drawCheck2;

    //等待发送的时钟图标
    private boolean drawClockIcon;
    //选择checkBox的上边距
    private int clockDrawTop;
    //选择checkBox的左边距
    private int clockDrawLeft;

    // 消息位置
    //消息内容上边距
    private int messageTop;
    //消息内容左边距
    private int messageLeft;
    //消息内容Layout
    private StaticLayout messageLayout;

    // 消息发送者位置，只有在显示3行的情况下才有
    //发送者上边距
    private int messageNameTop;
    //发送者左边距
    private int messageNameLeft;
    //发送者Layout
    private StaticLayout messageNameLayout;

    //消息发送失败错误图标
    private boolean drawErrorIcon;
    //消息发送失败上边距
    private int errorTop;
    //消息发送失败左边距
    private int errorLeft;

    private boolean attachedToWindow;

    private float reorderIconProgress;
    private boolean drawReorder;
    private int recorderTop;
    private int recorderLeft;

    //置顶相关
    //是否绘制置顶的背景
    private boolean drawPinBackground;
    //是否绘制置顶图标
    private boolean drawPinIcon;
    //置顶图标上边距
    private int pinTop;
    //置顶图标左边距
    private int pinLeft;

    //是否绘制未读消息数量
    private boolean drawCount;
    //未读消息数量上边距
    private int countTop;
    //未读消息数量左边距
    private int countLeft;
    //未读消息数量宽度
    private int countWidth;
    //未读消息数量大于10条
    private boolean countIsBiggerThanTen;
    //未读消息数量Layout
    private StaticLayout countLayout;

    //是否绘制@符号  比  drawCount 重要级别高，优先显示@符号
    private boolean drawMentionIcon;
    //@符号左边距
    private int mentionLeft;
    //@符号宽度
    private int mentionWidth;
    //@符号Layout
    private StaticLayout mentionLayout;

    //是否绘制已认证图标，如官方的号，需要绘制该图标
    private boolean drawVerifiedIcon;

    // TODO 绘制骗局？？？
    private boolean drawScam;

    // 是否选中
    private boolean isSelected;

    private RectF rect = new RectF();

    //顶部默认偏移
    private float topOffset;

    /**
     * 动画插值器：
     * 效果是啥：
     */
    public class BounceInterpolator implements Interpolator {

        public float getInterpolation(float t) {
            if (t < 0.33f) {
                return 0.1f * (t / 0.33f);
            } else {
                t -= 0.33f;
                if (t < 0.33f) {
                    return 0.1f - 0.15f * (t / 0.34f);
                } else {
                    t -= 0.34f;
                    return -0.05f + 0.05f * (t / 0.33f);
                }
            }
        }
    }

    /**
     * Dialogs item 模板
     *
     * @param context         上下文
     * @param forceThreeLines 是否强制显示3行
     */
    public DialogCell(Context context, boolean forceThreeLines) {
        this(context, false, forceThreeLines);
    }

    /**
     * Dialogs item 模板
     *
     * @param context
     * @param needCheck
     * @param forceThreeLines
     */
    public DialogCell(Context context, boolean needCheck, boolean forceThreeLines) {
        super(context);
        this.checkBoxVisible = needCheck;
        // 加载dialog需要的资源文件
        Theme.createDialogsResources(context);
        // 设置头像圆角
        avatarImage.setRoundRadius(AndroidUtilities.dp(7.5f));
        // 是否使用三行文字显示
        useForceThreeLines = forceThreeLines;

        setClipChildren(false);
    }

    /**
     * @param dialog
     *
     * @create-date 2019/10/17 13:52
     * <p>
     * @description 设置Dialog信息[设置编辑模式下的dialog显示]
     */
    public void setDialog(CustomDialog dialog) {
        customDialog = dialog;
        messageId = 0;
        update(0);
        checkOnline();
    }

    /**
     * 设置Dialog数据
     *
     * @param dialog
     * @param type   普通dialog的type均为0
     * @param folder dialog均为0
     */
    public void setDialog(TLRPC.Dialog dialog, int type, int folder) {
        currentDialogId = dialog.id;
        isDialogCell = true;
        if (dialog instanceof TLRPC.TL_dialogFolder) {
            // 归档属于 TL_dialogFolder
            TLRPC.TL_dialogFolder dialogFolder = (TLRPC.TL_dialogFolder) dialog;
            currentDialogFolderId = dialogFolder.folder.id;
        } else {
            currentDialogFolderId = 0;
        }
        dialogsType = type;
        folderId = folder;
        messageId = 0;
        update(0);
        checkOnline();
    }

    /**
     * 设置Dialog数据
     *
     * @param dialog_id     对话id
     * @param messageObject 数据
     * @param date
     */
    public void setDialog(long dialog_id, MessageObject messageObject, int date) {
        currentDialogId = dialog_id;
        message = messageObject;
        isDialogCell = false;
        lastMessageDate = date;
        currentEditDate = messageObject != null ? messageObject.messageOwner.edit_date : 0;
        unreadCount = 0;
        markUnread = false;
        messageId = messageObject != null ? messageObject.getId() : 0;
        mentionCount = 0;
        lastUnreadState = messageObject != null && messageObject.isUnread();
        if (message != null) {
            lastSendState = message.messageOwner.send_state;
        }
        update(0);
    }

    /**
     * 设置是否处于编辑状态（{@link #checkBox}是否显示出来）
     *
     * @param visible  true：显示checkBox    false：隐藏checkBox
     * @param animated true：有动画    false：无动画
     */
    public void setCheckBoxVisible(boolean visible, boolean animated, int position) {
        this.position = position;
        if (visible && checkBox == null) {
            checkBox = new CheckBoxBase(this, 21);
            if (attachedToWindow) {
                checkBox.onAttachedToWindow();
            }
        }
        checkBoxVisible = visible;
        checkBoxAnimationInProgress = animated;
        if (animated) {
            lastCheckBoxAnimationTime = SystemClock.uptimeMillis();
        } else {
            checkBoxAnimationProgress = visible ? 1.0f : 0.0f;
        }
        invalidate();
    }

    /**
     * 设置dialog是否被选择
     *
     * @param checked  true：选中    false：未选中
     * @param animated true：动画效果    false：无动画效果
     */
    public void setChecked(boolean checked, boolean animated) {
        if (checkBox == null) {
            return;
        }
        checkBox.setChecked(checked, animated);
    }

    @Override
    public void setScrollX(int value) {
        super.setScrollX(value);
    }

    /**
     * 检测是否在线： 设置 onlienProgerss 的值
     */
    private void checkOnline() {
        boolean isOnline = user != null && !user.self && (user.status != null && user.status.expires > ConnectionsManager.getInstance(currentAccount).getCurrentTime() || MessagesController.getInstance(currentAccount).onlinePrivacy.containsKey(user.id));
        onlineProgress = isOnline ? 1.0f : 0.0f;
    }

    public void setDialogIndex(int i) {
        index = i;
    }

    public int getDialogIndex() {
        return index;
    }

    /**
     * 获取Dialog的id
     */
    public long getDialogId() {
        return currentDialogId;
    }

    /**
     * 获取消息id
     */
    public int getMessageId() {
        return messageId;
    }

    /**
     * 是否未读
     */
    public boolean isUnread() {
        return (unreadCount != 0 || markUnread) && !dialogMuted;
    }

    /**
     * 是否是置顶的消息
     */
    public boolean isPinned() {
        return drawPinIcon;
    }

    @Override
    protected void onDetachedFromWindow() {
        // WindowManagerImpl.addView() --> WindowManagerGlobal.addView()
        super.onDetachedFromWindow();
        isSliding = false;
        drawRevealBackground = false;
        currentRevealProgress = 0.0f;
        attachedToWindow = false;
        reorderIconProgress = drawPinIcon && drawReorder ? 1.0f : 0.0f;
        avatarImage.onDetachedFromWindow();
        if (translationDrawable != null) {
            translationDrawable.stop();
            translationDrawable.setProgress(0.0f);
            translationDrawable.setCallback(null);
            translationDrawable = null;
            translationAnimationStarted = false;
        }
        if (checkBox != null) {
            checkBox.onDetachedFromWindow();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        avatarImage.onAttachedToWindow();
        if (checkBox != null) {
            checkBox.onAttachedToWindow();
        }
        archiveHidden = SharedConfig.archiveHidden;
        archiveBackgroundProgress = archiveHidden ? 0.0f : 1.0f;
        avatarDrawable.setArchivedAvatarHiddenProgress(archiveBackgroundProgress);
        clipProgress = 0.0f;
        isSliding = false;
        reorderIconProgress = drawPinIcon && drawReorder ? 1.0f : 0.0f;
        attachedToWindow = true;
        cornerProgress = 0.0f;
        setTranslationX(0);
        setTranslationY(0);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
//        /**
//         * 测量内容的
//         */
//        if (checkBox != null) {
//            // 测量设置checkBox的大小
//            checkBox.measure(MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(24), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(24), MeasureSpec.EXACTLY));
//        }
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), AndroidUtilities.dp(useForceThreeLines || SharedConfig.useThreeLinesLayout ? 77 : 71) + (useSeparator ? 1 : 0));
        topClip = 0;
        bottomClip = getMeasuredHeight();
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        if (currentDialogId == 0 && customDialog == null) {
            return;
        }
        if (changed) {
            try {
                buildLayout();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
//        if (checkBox != null) {
//            int x = LocaleController.isRTL ? (right - left) - AndroidUtilities.dp(46) : AndroidUtilities.dp(46);
//            int y = (int) (AndroidUtilities.dp(34) + topOffset);
//            checkBox.layout(x, y, x + checkBox.getMeasuredWidth(), y + checkBox.getMeasuredHeight());
//        }
    }


    /**
     * 格式化归档的对话框，目前发现的归档dialog message显示的内容
     */
    private CharSequence formatArchivedDialogNames() {
        ArrayList<TLRPC.Dialog> dialogs = MessagesController.getInstance(currentAccount).getDialogs(currentDialogFolderId);
        currentDialogFolderDialogsCount = dialogs.size();
        SpannableStringBuilder builder = new SpannableStringBuilder();
        for (int a = 0, N = dialogs.size(); a < N; a++) {
            TLRPC.Dialog dialog = dialogs.get(a);
            TLRPC.User currentUser = null;
            TLRPC.Chat currentChat = null;
            if (DialogObject.isSecretDialogId(dialog.id)) {
                TLRPC.EncryptedChat encryptedChat = MessagesController.getInstance(currentAccount).getEncryptedChat((int) (dialog.id >> 32));
                if (encryptedChat != null) {
                    currentUser = MessagesController.getInstance(currentAccount).getUser(encryptedChat.user_id);
                }
            } else {
                int lowerId = (int) dialog.id;
                if (lowerId > 0) {
                    currentUser = MessagesController.getInstance(currentAccount).getUser(lowerId);
                } else {
                    currentChat = MessagesController.getInstance(currentAccount).getChat(-lowerId);
                }
            }
            String title;
            if (currentChat != null) {
                title = currentChat.title.replace('\n', ' ');
            } else if (currentUser != null) {
                if (UserObject.isDeleted(currentUser)) {
                    title = LocaleController.getString("HiddenName", R.string.HiddenName);
                } else {
                    title = ContactsController.formatName(currentUser.first_name, currentUser.last_name).replace('\n', ' ');
                }
            } else {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(", ");
            }
            int boldStart = builder.length();
            int boldEnd = boldStart + title.length();
            builder.append(title);
            if (dialog.unread_count > 0) {
                builder.setSpan(new TypefaceSpan(AndroidUtilities.getTypeface("fonts/rmedium.ttf"), 0, Theme.getColor(Theme.key_chats_nameArchived)), boldStart, boldEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            if (builder.length() > 150) {
                break;
            }
        }
        return Emoji.replaceEmoji(builder, Theme.dialogs_messagePaint.getFontMetricsInt(), AndroidUtilities.dp(17), false);
    }

    /**
     * dialot item 布局的具体实现， onLayout 和 upate 触发
     */
    public void buildLayout() {
        if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
            // 设置三行显示时绘制 dialog 名字 和 消息的画笔大小
            Theme.dialogs_namePaint.setTextSize(AndroidUtilities.dp(14));
            Theme.dialogs_nameEncryptedPaint.setTextSize(AndroidUtilities.dp(14));
            Theme.dialogs_messagePaint.setTextSize(AndroidUtilities.dp(12));
            Theme.dialogs_messagePrintingPaint.setTextSize(AndroidUtilities.dp(12));

            Theme.dialogs_messagePaint.setColor(Theme.dialogs_messagePaint.linkColor = Theme.getColor(Theme.key_chats_message_threeLines));
        } else {
            // 设置两行显示时绘制 dialog 名字 和 消息的画笔大小
            Theme.dialogs_namePaint.setTextSize(AndroidUtilities.dp(14));
            Theme.dialogs_nameEncryptedPaint.setTextSize(AndroidUtilities.dp(14));
            Theme.dialogs_messagePaint.setTextSize(AndroidUtilities.dp(13));
            Theme.dialogs_messagePrintingPaint.setTextSize(AndroidUtilities.dp(13));

            Theme.dialogs_messagePaint.setColor(Theme.dialogs_messagePaint.linkColor = Theme.getColor(Theme.key_chats_message));
        }

        currentDialogFolderDialogsCount = 0;


        /**
         * nameString           dialog名字
         * timeString           dialog最后消息发送时间
         * countString          dialog未读或是选择数量 FIXME
         * mentionString        dialog提示内容
         * messageString        dialog显示的消息内容
         * messageNameString    dialog显示消息发送者的名字
         * printingString       TODO
         *
         */
        String nameString = "";
        String timeString = "";
        String countString = null;
        String mentionString = null;
        CharSequence messageString = "";
        CharSequence messageNameString = null;
        CharSequence printingString = null;

        if (isDialogCell) {
            // dialog 列表时为true
            printingString = MessagesController.getInstance(currentAccount).printingStrings.get(currentDialogId);
        }
        TextPaint currentMessagePaint = Theme.dialogs_messagePaint;
        boolean checkMessage = true;

        // 初始化标志位
        drawGroupIcon = false;
        drawBroadcastIcon = false;
        drawSecretLockIcon = false;
        drawBotIcon = false;
        drawVerifiedIcon = false;
        drawScam = false;
        drawPinBackground = false;

        boolean showChecks = !UserObject.isUserSelf(user);
        boolean drawTime = true;

        String messageFormat;
        boolean hasNameInMessage;

        // 格式化显示的消息
        if (Build.VERSION.SDK_INT >= 18) {
            if (!useForceThreeLines && !SharedConfig.useThreeLinesLayout || currentDialogFolderId != 0) {
                messageFormat = "%2$s: \u2068%1$s\u2069";
                hasNameInMessage = true;
            } else {
                messageFormat = "\u2068%s\u2069";
                hasNameInMessage = false;
            }
        } else {
            if (!useForceThreeLines && !SharedConfig.useThreeLinesLayout || currentDialogFolderId != 0) {
                messageFormat = "%2$s: %1$s";
                hasNameInMessage = true;
            } else {
                messageFormat = "%1$s";
                hasNameInMessage = false;
            }
        }

        lastMessageString = message != null ? message.messageText : null;

        if (customDialog != null) {
            // dialogs 列表不走
            if (customDialog.type == 2) {
                drawSecretLockIcon = true;
                if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                    if (!LocaleController.isRTL) {
//                        nameLeft = AndroidUtilities.dp(72 + 10) + Theme.dialogs_lockDrawable.getIntrinsicWidth();
                    } else {
                        nameLeft = AndroidUtilities.dp(22);
                    }
                } else {
                    if (!LocaleController.isRTL) {
//                        nameLeft = AndroidUtilities.dp(72 + 8) + Theme.dialogs_lockDrawable.getIntrinsicWidth();
                    } else {
                        nameLeft = AndroidUtilities.dp(18);
                    }
                }
            } else {
                drawVerifiedIcon = customDialog.verified;
                if (SharedConfig.drawDialogIcons && customDialog.type == 1) {
                    drawGroupIcon = true;
                    if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                        if (!LocaleController.isRTL) {
//                            nameLeft = AndroidUtilities.dp(72 + 10) + (drawGroupIcon ? Theme.dialogs_groupDrawable.getIntrinsicWidth() : Theme.dialogs_broadcastDrawable.getIntrinsicWidth());
                        } else {
                            nameLeft = AndroidUtilities.dp(22);
                        }
                    } else {
                        if (!LocaleController.isRTL) {
//                            nameLeft = AndroidUtilities.dp(72 + 8) + (drawGroupIcon ? Theme.dialogs_groupDrawable.getIntrinsicWidth() : Theme.dialogs_broadcastDrawable.getIntrinsicWidth());
                        } else {
                            nameLeft = AndroidUtilities.dp(18);
                        }
                    }
                } else {
                    if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                        if (!LocaleController.isRTL) {
                            nameLeft = AndroidUtilities.dp(72 + 6);
                        } else {
                            nameLeft = AndroidUtilities.dp(22);
                        }
                    } else {
                        if (!LocaleController.isRTL) {
                            nameLeft = AndroidUtilities.dp(72 + 4);
                        } else {
                            nameLeft = AndroidUtilities.dp(18);
                        }
                    }
                }
            }

            if (customDialog.type == 1) {
                messageNameString = LocaleController.getString("FromYou", R.string.FromYou);
                checkMessage = false;
                SpannableStringBuilder stringBuilder;
                if (customDialog.isMedia) {
                    currentMessagePaint = Theme.dialogs_messagePrintingPaint;
                    stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, message.messageText));
                    stringBuilder.setSpan(new ForegroundColorSpan(Theme.getColor(Theme.key_chats_attachMessage)), 0, stringBuilder.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                } else {
                    String mess = customDialog.message;
                    if (mess.length() > 150) {
                        mess = mess.substring(0, 150);
                    }
                    if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                        stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, mess, messageNameString));
                    } else {
                        stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, mess.replace('\n', ' '), messageNameString));
                    }
                }
                messageString = Emoji.replaceEmoji(stringBuilder, Theme.dialogs_messagePaint.getFontMetricsInt(), AndroidUtilities.dp(20), false);
            } else {
                messageString = customDialog.message;
                if (customDialog.isMedia) {
                    currentMessagePaint = Theme.dialogs_messagePrintingPaint;
                }
            }

            timeString = LocaleController.stringForMessageListDate(customDialog.date);

            if (customDialog.unread_count != 0) {
                drawCount = true;
                countString = String.format("%d", customDialog.unread_count);
            } else {
                drawCount = false;
            }

            if (customDialog.sent) {
                drawCheck1 = true;
                drawCheck2 = true;
                drawClockIcon = false;
                drawErrorIcon = false;
            } else {
                drawCheck1 = false;
                drawCheck2 = false;
                drawClockIcon = false;
                drawErrorIcon = false;
            }
            nameString = customDialog.name;
        } else {
            // 设置name 的水平偏移位置
            if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                if (!LocaleController.isRTL) {
                    nameLeft = AndroidUtilities.dp(72 + 6);
                } else {
                    nameLeft = AndroidUtilities.dp(22);
                }
            } else {
                if (!LocaleController.isRTL) {
                    nameLeft = AndroidUtilities.dp(72 + 4);
                } else {
                    nameLeft = AndroidUtilities.dp(18);
                }
            }


            if (encryptedChat != null) {
                // 设置加密聊天
                if (currentDialogFolderId == 0) {
                    // 需要绘制私聊图标
                    drawSecretLockIcon = true;
                    // 设置加密锁和对话框名字 X|Y 偏移
                    if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                        if (!LocaleController.isRTL) {
//                        nameLeft = AndroidUtilities.dp(72 + 10) + Theme.dialogs_lockDrawable.getIntrinsicWidth();
                        } else {
                            nameLeft = AndroidUtilities.dp(22);
                        }
                    } else {
                        if (!LocaleController.isRTL) {
//                        nameLeft = AndroidUtilities.dp(72 + 8) + Theme.dialogs_lockDrawable.getIntrinsicWidth();
                        } else {
                            nameLeft = AndroidUtilities.dp(18);
                        }
                    }
                }
            } else {
                if (currentDialogFolderId == 0) {
                    if (chat != null) {
                        // 群聊
                        if (chat.scam) {
                            drawScam = true;
                            Theme.dialogs_scamDrawable.checkText();
                        } else {
                            drawVerifiedIcon = chat.verified;
                        }
                        if (SharedConfig.drawDialogIcons) {
                            if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                                if (chat.id < 0 || ChatObject.isChannel(chat) && !chat.megagroup) {
                                    drawBroadcastIcon = true;
                                } else {
                                    drawGroupIcon = true;
                                }

                                if (!LocaleController.isRTL) {
//                                nameLeft = AndroidUtilities.dp(72 + 10) + (drawNameGroup ? Theme.dialogs_groupDrawable.getIntrinsicWidth() : Theme.dialogs_broadcastDrawable.getIntrinsicWidth());
                                } else {
                                    nameLeft = AndroidUtilities.dp(22);
                                }
                            } else {
                                if (chat.id < 0 || ChatObject.isChannel(chat) && !chat.megagroup) {
                                    drawBroadcastIcon = true;
                                } else {
                                    drawGroupIcon = true;
                                }

                                if (!LocaleController.isRTL) {
//                                nameLeft = AndroidUtilities.dp(72 + 8) + (drawNameGroup ? Theme.dialogs_groupDrawable.getIntrinsicWidth() : Theme.dialogs_broadcastDrawable.getIntrinsicWidth());
                                } else {
                                    nameLeft = AndroidUtilities.dp(18);
                                }
                            }
                        }
                    } else if (user != null) {
                        // 单聊
                        if (user.scam) {
                            drawScam = true;
                            Theme.dialogs_scamDrawable.checkText();
                        } else {
                            drawVerifiedIcon = user.verified;
                        }
                        if (SharedConfig.drawDialogIcons && user.bot) {
                            drawBotIcon = true;
                            if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                                if (!LocaleController.isRTL) {
//                                nameLeft = AndroidUtilities.dp(72 + 10) + Theme.dialogs_botDrawable.getIntrinsicWidth();
                                } else {
                                    nameLeft = AndroidUtilities.dp(22);
                                }
                            } else {
                                if (!LocaleController.isRTL) {
//                                nameLeft = AndroidUtilities.dp(72 + 8) + Theme.dialogs_botDrawable.getIntrinsicWidth();
                                } else {
                                    nameLeft = AndroidUtilities.dp(18);
                                }
                            }
                        }
                    }
                }
            }

            // 设置消息最后发送日期
            int lastDate = lastMessageDate;
            if (lastMessageDate == 0 && message != null) {
                lastDate = message.messageOwner.date;
            }

            if (isDialogCell) {
                draftMessage = MediaDataController.getInstance(currentAccount).getDraft(currentDialogId);
                if (draftMessage != null && (TextUtils.isEmpty(draftMessage.message) && draftMessage.reply_to_msg_id == 0 || lastDate > draftMessage.date && unreadCount != 0) ||
                        ChatObject.isChannel(chat) && !chat.megagroup && !chat.creator && (chat.admin_rights == null || !chat.admin_rights.post_messages) ||
                        chat != null && (chat.left || chat.kicked)) {
                    draftMessage = null;
                }
            } else {
                draftMessage = null;
            }

            if (printingString != null) {
                lastPrintString = messageString = printingString;
                currentMessagePaint = Theme.dialogs_messagePrintingPaint;
            } else {
                lastPrintString = null;
                if (draftMessage != null) {
                    // 这是草稿内容
                    checkMessage = false;
                    messageNameString = LocaleController.getString("Draft", R.string.Draft);
                    if (TextUtils.isEmpty(draftMessage.message)) {
                        if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                            messageString = "";
                        } else {
                            SpannableStringBuilder stringBuilder = SpannableStringBuilder.valueOf(messageNameString);
                            stringBuilder.setSpan(new ForegroundColorSpan(Theme.getColor(Theme.key_chats_draft)), 0, messageNameString.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            messageString = stringBuilder;
                        }
                    } else {
                        String mess = draftMessage.message;
                        if (mess.length() > 150) {
                            mess = mess.substring(0, 150);
                        }
                        SpannableStringBuilder stringBuilder;
                        if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                            stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, mess.replace('\n', ' '), messageNameString));
                        } else {
                            stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, mess.replace('\n', ' '), messageNameString));
                            stringBuilder.setSpan(new ForegroundColorSpan(Theme.getColor(Theme.key_chats_draft)), 0, messageNameString.length() + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }
                        messageString = Emoji.replaceEmoji(stringBuilder, Theme.dialogs_messagePaint.getFontMetricsInt(), AndroidUtilities.dp(20), false);
                    }
                } else {
                    if (clearingDialog) {
                        currentMessagePaint = Theme.dialogs_messagePrintingPaint;
                        messageString = LocaleController.getString("HistoryCleared", R.string.HistoryCleared);
                    } else if (message == null) {
                        if (encryptedChat != null) {
                            // 关于加密聊天对话框的显示
                            currentMessagePaint = Theme.dialogs_messagePrintingPaint;
                            if (encryptedChat instanceof TLRPC.TL_encryptedChatRequested) {
                                messageString = LocaleController.getString("EncryptionProcessing", R.string.EncryptionProcessing);
                            } else if (encryptedChat instanceof TLRPC.TL_encryptedChatWaiting) {
                                if (user != null && user.first_name != null) {
                                    messageString = LocaleController.formatString("AwaitingEncryption", R.string.AwaitingEncryption, user.first_name);
                                } else {
                                    messageString = LocaleController.formatString("AwaitingEncryption", R.string.AwaitingEncryption, "");
                                }
                            } else if (encryptedChat instanceof TLRPC.TL_encryptedChatDiscarded) {
                                messageString = LocaleController.getString("EncryptionRejected", R.string.EncryptionRejected);
                            } else if (encryptedChat instanceof TLRPC.TL_encryptedChat) {
                                if (encryptedChat.admin_id == UserConfig.getInstance(currentAccount).getClientUserId()) {
                                    if (user != null && user.first_name != null) {
                                        messageString = LocaleController.formatString("EncryptedChatStartedOutgoing", R.string.EncryptedChatStartedOutgoing, user.first_name);
                                    } else {
                                        messageString = LocaleController.formatString("EncryptedChatStartedOutgoing", R.string.EncryptedChatStartedOutgoing, "");
                                    }
                                } else {
                                    messageString = LocaleController.getString("EncryptedChatStartedIncoming", R.string.EncryptedChatStartedIncoming);
                                }
                            }
                        } else {
                            messageString = "";
                        }
                    } else {
                        TLRPC.User fromUser = null;
                        TLRPC.Chat fromChat = null;
                        if (message.isFromUser()) {
                            fromUser = MessagesController.getInstance(currentAccount).getUser(message.messageOwner.from_id);
                        } else {
                            fromChat = MessagesController.getInstance(currentAccount).getChat(message.messageOwner.to_id.channel_id);
                        }
                        if (dialogsType == 3 && UserObject.isUserSelf(user)) {
                            messageString = LocaleController.getString("SavedMessagesInfo", R.string.SavedMessagesInfo);
                            showChecks = false;
                            drawTime = false;
                        } else if (!useForceThreeLines && !SharedConfig.useThreeLinesLayout && currentDialogFolderId != 0) {
                            checkMessage = false;
                            messageString = formatArchivedDialogNames();
                        } else if (message.messageOwner instanceof TLRPC.TL_messageService) {
                            if (ChatObject.isChannel(chat) && (message.messageOwner.action instanceof TLRPC.TL_messageActionHistoryClear ||
                                    message.messageOwner.action instanceof TLRPC.TL_messageActionChannelMigrateFrom)) {
                                messageString = "";
                                showChecks = false;
                            } else {
                                messageString = message.messageText;
                            }
                            currentMessagePaint = Theme.dialogs_messagePrintingPaint;
                        } else {
                            if (chat != null && chat.id > 0 && fromChat == null) {
                                if (message.isOutOwner()) {
                                    messageNameString = LocaleController.getString("FromYou", R.string.FromYou);
                                } else if (fromUser != null) {
                                    if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                                        if (UserObject.isDeleted(fromUser)) {
                                            messageNameString = LocaleController.getString("HiddenName", R.string.HiddenName);
                                        } else {
                                            messageNameString = ContactsController.formatName(fromUser.first_name, fromUser.last_name).replace("\n", "");
                                        }
                                    } else {
                                        messageNameString = UserObject.getFirstName(fromUser).replace("\n", "");
                                    }
                                } else if (fromChat != null) {
                                    messageNameString = fromChat.title.replace("\n", "");
                                } else {
                                    messageNameString = "DELETED";
                                }
                                checkMessage = false;
                                SpannableStringBuilder stringBuilder;
                                if (message.caption != null) {
                                    String mess = message.caption.toString();
                                    if (mess.length() > 150) {
                                        mess = mess.substring(0, 150);
                                    }
                                    String emoji;
                                    if (message.isVideo()) {
                                        emoji = "\uD83D\uDCF9 ";
                                    } else if (message.isVoice()) {
                                        emoji = "\uD83C\uDFA4 ";
                                    } else if (message.isMusic()) {
                                        emoji = "\uD83C\uDFA7 ";
                                    } else if (message.isPhoto()) {
                                        emoji = "\uD83D\uDDBC ";
                                    } else {
                                        emoji = "\uD83D\uDCCE ";
                                    }
                                    stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, emoji + mess.replace('\n', ' '), messageNameString));
                                } else if (message.messageOwner.media != null && !message.isMediaEmpty()) {
                                    currentMessagePaint = Theme.dialogs_messagePrintingPaint;
                                    CharSequence innerMessage;
                                    if (message.messageOwner.media instanceof TLRPC.TL_messageMediaGame) {
                                        if (Build.VERSION.SDK_INT >= 18) {
                                            innerMessage = String.format("\uD83C\uDFAE \u2068%s\u2069", message.messageOwner.media.game.title);
                                        } else {
                                            innerMessage = String.format("\uD83C\uDFAE %s", message.messageOwner.media.game.title);
                                        }
                                    } else if (message.type == 14) {
                                        if (Build.VERSION.SDK_INT >= 18) {
                                            innerMessage = String.format("\uD83C\uDFA7 \u2068%s - %s\u2069", message.getMusicAuthor(), message.getMusicTitle());
                                        } else {
                                            innerMessage = String.format("\uD83C\uDFA7 %s - %s", message.getMusicAuthor(), message.getMusicTitle());
                                        }
                                    } else {
                                        innerMessage = message.messageText;
                                    }
                                    stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, innerMessage, messageNameString));
                                    try {
                                        stringBuilder.setSpan(new ForegroundColorSpan(Theme.getColor(Theme.key_chats_attachMessage)), hasNameInMessage ? messageNameString.length() + 2 : 0, stringBuilder.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    } catch (Exception e) {
                                        FileLog.e(e);
                                    }
                                } else if (message.messageOwner.message != null) {
                                    String mess = message.messageOwner.message;
                                    if (mess.length() > 150) {
                                        mess = mess.substring(0, 150);
                                    }
                                    stringBuilder = SpannableStringBuilder.valueOf(String.format(messageFormat, mess.replace('\n', ' '), messageNameString));
                                } else {
                                    stringBuilder = SpannableStringBuilder.valueOf("");
                                }
                                if (!useForceThreeLines && !SharedConfig.useThreeLinesLayout || currentDialogFolderId != 0 && stringBuilder.length() > 0) {
                                    try {
                                        stringBuilder.setSpan(new ForegroundColorSpan(Theme.getColor(Theme.key_chats_nameMessage)), 0, messageNameString.length() + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                                    } catch (Exception e) {
                                        FileLog.e(e);
                                    }
                                }
                                messageString = Emoji.replaceEmoji(stringBuilder, Theme.dialogs_messagePaint.getFontMetricsInt(), AndroidUtilities.dp(20), false);
                            } else {
                                if (message.messageOwner.media instanceof TLRPC.TL_messageMediaPhoto && message.messageOwner.media.photo instanceof TLRPC.TL_photoEmpty && message.messageOwner.media.ttl_seconds != 0) {
                                    messageString = LocaleController.getString("AttachPhotoExpired", R.string.AttachPhotoExpired);
                                } else if (message.messageOwner.media instanceof TLRPC.TL_messageMediaDocument && message.messageOwner.media.document instanceof TLRPC.TL_documentEmpty && message.messageOwner.media.ttl_seconds != 0) {
                                    messageString = LocaleController.getString("AttachVideoExpired", R.string.AttachVideoExpired);
                                } else if (message.caption != null) {
                                    String emoji;
                                    if (message.isVideo()) {
                                        emoji = "\uD83D\uDCF9 ";
                                    } else if (message.isVoice()) {
                                        emoji = "\uD83C\uDFA4 ";
                                    } else if (message.isMusic()) {
                                        emoji = "\uD83C\uDFA7 ";
                                    } else if (message.isPhoto()) {
                                        emoji = "\uD83D\uDDBC ";
                                    } else {
                                        emoji = "\uD83D\uDCCE ";
                                    }
                                    messageString = emoji + message.caption;
                                } else {
                                    if (message.messageOwner.media instanceof TLRPC.TL_messageMediaGame) {
                                        messageString = "\uD83C\uDFAE " + message.messageOwner.media.game.title;
                                    } else if (message.type == 14) {
                                        messageString = String.format("\uD83C\uDFA7 %s - %s", message.getMusicAuthor(), message.getMusicTitle());
                                    } else {
                                        messageString = message.messageText;
                                    }
                                    if (message.messageOwner.media != null && !message.isMediaEmpty()) {
                                        currentMessagePaint = Theme.dialogs_messagePrintingPaint;
                                    }
                                }
                            }
                        }
                        if (currentDialogFolderId != 0) {
                            messageNameString = formatArchivedDialogNames();
                        }
                    }
                }
            }

            //设置最后一次的时间
            if (draftMessage != null) {
                timeString = LocaleController.stringForMessageListDate(draftMessage.date);
            } else if (lastMessageDate != 0) {
                timeString = LocaleController.stringForMessageListDate(lastMessageDate);
            } else if (message != null) {
                timeString = LocaleController.stringForMessageListDate(message.messageOwner.date);
            }

            if (message == null) {
                drawCheck1 = false;
                drawCheck2 = false;
                drawClockIcon = false;
                drawCount = false;
                drawMentionIcon = false;
                drawErrorIcon = false;
            } else {
                if (currentDialogFolderId != 0) {
                    if (unreadCount + mentionCount > 0) {
                        if (unreadCount > mentionCount) {
                            drawCount = true;
                            drawMentionIcon = false;
                            countString = String.format("%d", unreadCount + mentionCount);
                        } else {
                            drawCount = false;
                            drawMentionIcon = true;
                            mentionString = String.format("%d", unreadCount + mentionCount);
                        }
                    } else {
                        drawCount = false;
                        drawMentionIcon = false;
                    }
                } else {
                    if (clearingDialog) {
                        drawCount = false;
                        showChecks = false;
                    } else if (unreadCount != 0 && (unreadCount != 1 || unreadCount != mentionCount || message == null || !message.messageOwner.mentioned)) {
                        drawCount = true;
                        countString = String.format("%d", unreadCount);
                    } else if (markUnread) {
                        drawCount = true;
                        countString = "";
                    } else {
                        drawCount = false;
                    }
                    if (mentionCount != 0) {
                        drawMentionIcon = true;
                        mentionString = "@";
                    } else {
                        drawMentionIcon = false;
                    }
                }

                if (message.isOut() && draftMessage == null && showChecks && !(message.messageOwner.action instanceof TLRPC.TL_messageActionHistoryClear)) {
                    if (message.isSending()) {
                        drawCheck1 = false;
                        drawCheck2 = false;
                        drawClockIcon = true;
                        drawErrorIcon = false;
                    } else if (message.isSendError()) {
                        drawCheck1 = false;
                        drawCheck2 = false;
                        drawClockIcon = false;
                        drawErrorIcon = true;
                        drawCount = false;
                        drawMentionIcon = false;
                    } else if (message.isSent()) {
                        drawCheck1 = !message.isUnread() || ChatObject.isChannel(chat) && !chat.megagroup;
                        drawCheck2 = true;
                        drawClockIcon = false;
                        drawErrorIcon = false;
                    }
                } else {
                    drawCheck1 = false;
                    drawCheck2 = false;
                    drawClockIcon = false;
                    drawErrorIcon = false;
                }
            }

            if (dialogsType == 0 && MessagesController.getInstance(currentAccount).isProxyDialog(currentDialogId, true)) {
                drawPinBackground = true;
                timeString = LocaleController.getString("UseProxySponsor", R.string.UseProxySponsor);
            }

            if (currentDialogFolderId != 0) {
                nameString = LocaleController.getString("ArchivedChats", R.string.ArchivedChats);
            } else {
                if (chat != null) {
                    nameString = chat.title;
                } else if (user != null) {
                    if (UserObject.isUserSelf(user)) {
                        if (dialogsType == 3) {
//                        drawPinBackground = true;
                        }
                        nameString = LocaleController.getString("SavedMessages", R.string.SavedMessages);
                    } else {
                        nameString = UserObject.getName(user);
                    }
                }
                if (nameString.length() == 0) {
                    nameString = LocaleController.getString("HiddenName", R.string.HiddenName);
                }
            }
        }

        int timeWidth;
        if (drawTime) {
            timeWidth = (int) Math.ceil(Theme.dialogs_timePaint.measureText(timeString));
            timeLayout = new StaticLayout(timeString, Theme.dialogs_timePaint, timeWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
            if (!LocaleController.isRTL) {
                timeLeft = getMeasuredWidth() - AndroidUtilities.dp(15) - timeWidth;
            } else {
                timeLeft = AndroidUtilities.dp(15);
            }
        } else {
            timeWidth = 0;
            timeLayout = null;
            timeLeft = 0;
        }

        int nameWidth;
        //确定对话名称宽度
        if (!LocaleController.isRTL) {
            nameWidth = getMeasuredWidth() - nameLeft - AndroidUtilities.dp(14) - timeWidth;
        } else {
            nameWidth = getMeasuredWidth() - nameLeft - AndroidUtilities.dp(77) - timeWidth;
            nameLeft += timeWidth;
        }

//        if (drawClockIcon) {
//            int w = Theme.dialogs_clockDrawable.getIntrinsicWidth() + AndroidUtilities.dp(5);
//            nameWidth -= w;
//            if (!LocaleController.isRTL) {
//                clockDrawLeft = timeLeft - w;
//            } else {
//                clockDrawLeft = timeLeft + timeWidth + AndroidUtilities.dp(5);
//                nameLeft += w;
//            }
//        } else if (drawCheck2) {
//            int w = Theme.dialogs_checkDrawable.getIntrinsicWidth() + AndroidUtilities.dp(5);
//            nameWidth -= w;
//            if (drawCheck1) {
//                nameWidth -= Theme.dialogs_halfCheckDrawable.getIntrinsicWidth() - AndroidUtilities.dp(8);
//                if (!LocaleController.isRTL) {
//                    clockDrawLeft = timeLeft - w - AndroidUtilities.dp(5.5f);
//                } else {
//                    clockDrawLeft = timeLeft + timeWidth + AndroidUtilities.dp(5);
//                    nameLeft += w + Theme.dialogs_halfCheckDrawable.getIntrinsicWidth() - AndroidUtilities.dp(8);
//                }
//            } else {
//                if (!LocaleController.isRTL) {
//                    clockDrawLeft = timeLeft - w;
//                } else {
//                    clockDrawLeft = timeLeft + timeWidth + AndroidUtilities.dp(5);
//                    nameLeft += w;
//                }
//            }
//        }

        if (dialogMuted && !drawVerifiedIcon && !drawScam) {
            int w = AndroidUtilities.dp(6) + Theme.dialogs_muteDrawable.getIntrinsicWidth();
            nameWidth -= w;
            if (LocaleController.isRTL) {
                nameLeft += w;
            }
        } else if (drawVerifiedIcon) {
            int w = AndroidUtilities.dp(6) + Theme.dialogs_verifiedDrawable.getIntrinsicWidth();
            nameWidth -= w;
            if (LocaleController.isRTL) {
                nameLeft += w;
            }
        } else if (drawScam) {
            int w = AndroidUtilities.dp(6) + Theme.dialogs_scamDrawable.getIntrinsicWidth();
            nameWidth -= w;
            if (LocaleController.isRTL) {
                nameLeft += w;
            }
        }

        nameWidth = Math.max(AndroidUtilities.dp(12), nameWidth);
        try {
            CharSequence nameStringFinal = TextUtils.ellipsize(nameString.replace('\n', ' '), Theme.dialogs_namePaint, nameWidth - AndroidUtilities.dp(12), TextUtils.TruncateAt.END);
            nameLayout = new StaticLayout(nameStringFinal, Theme.dialogs_namePaint, nameWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
        } catch (Exception e) {
            FileLog.e(e);
        }

        int messageWidth;
        if (topOffset == 0) {
            topOffset = (float) (getMeasuredHeight() - AndroidUtilities.dp(48)) / 2;
        }
        if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
//            messageNameTop = AndroidUtilities.dp(28 + topOffset);
//            timeTop = AndroidUtilities.dp(13 + topOffset);
//            errorTop = AndroidUtilities.dp(28 + topOffset);
//            recorderTop = AndroidUtilities.dp(28 + topOffset);
//            countTop = getMeasuredHeight() - AndroidUtilities.dp(31);
//            checkDrawTop = AndroidUtilities.dp(13 + topOffset);
            messageNameTop = (int) (AndroidUtilities.dp(20) + topOffset);
            timeTop = (int) topOffset;
            errorTop = getMeasuredHeight() - AndroidUtilities.dp(31);
            recorderTop = AndroidUtilities.dp(28 + topOffset);
            countTop = getMeasuredHeight() - AndroidUtilities.dp(31);
            clockDrawTop = getMeasuredHeight() - AndroidUtilities.dp(31);
            messageWidth = getMeasuredWidth() - AndroidUtilities.dp(72);

            if (!LocaleController.isRTL) {
                messageLeft = messageNameLeft = AndroidUtilities.dp(72);
                avatarLeft = AndroidUtilities.dp(16);
            } else {
                messageLeft = messageNameLeft = AndroidUtilities.dp(16);
                avatarLeft = getMeasuredWidth() - AndroidUtilities.dp(66);
            }
            avatarImage.setImageCoords(avatarLeft, (int) topOffset, AndroidUtilities.dp(49), AndroidUtilities.dp(49));
        } else {
//            messageNameTop = AndroidUtilities.dp(12 + topOffset);
//            timeTop = AndroidUtilities.dp(11 + topOffset);
//            errorTop = AndroidUtilities.dp(34 + topOffset);
//            recorderTop = AndroidUtilities.dp(34 + topOffset);
//            countTop = getMeasuredHeight() - AndroidUtilities.dp(31);
//            checkDrawTop = AndroidUtilities.dp(12 + topOffset);
            messageNameTop = (int) (AndroidUtilities.dp(10) + topOffset);
            timeTop = (int) topOffset;
            errorTop = getMeasuredHeight() - AndroidUtilities.dp(25);
            recorderTop = getMeasuredHeight() - AndroidUtilities.dp(28);
            countTop = getMeasuredHeight() - AndroidUtilities.dp(31);
            clockDrawTop = getMeasuredHeight() - AndroidUtilities.dp(25);
            messageWidth = getMeasuredWidth() - AndroidUtilities.dp(72);

            if (!LocaleController.isRTL) {
                messageLeft = messageNameLeft = AndroidUtilities.dp(72);
                avatarLeft = AndroidUtilities.dp(12);
            } else {
                messageLeft = messageNameLeft = AndroidUtilities.dp(22);
                avatarLeft = getMeasuredWidth() - AndroidUtilities.dp(64);
            }
            avatarImage.setImageCoords(avatarLeft, (int) topOffset, AndroidUtilities.dp(49), AndroidUtilities.dp(49));
        }

        //置顶图标位置确认
        if (drawPinIcon) {
            int w = Theme.dialogs_pinnedDrawable.getIntrinsicWidth() + AndroidUtilities.dp(6);
            messageWidth -= w;
            pinTop = getMeasuredHeight() - AndroidUtilities.dp(30);
            if (!LocaleController.isRTL) {
                recorderLeft = getMeasuredWidth() - Theme.dialogs_pinnedDrawable.getIntrinsicWidth() - AndroidUtilities.dp(14);
                pinLeft = getMeasuredWidth() - AndroidUtilities.dp(30);
            } else {
                recorderLeft = AndroidUtilities.dp(14);
                pinLeft = 0;
                messageLeft += w;
                messageNameLeft += w;
            }
        }

        //消息内容messageWidth确认，messageLeft确认，messageNameLeft确认
        //发送失败图标位置确认，由于发送失败和等待发送的位置是重合的，所以只能显示一个
        if (drawErrorIcon) {
            int w = AndroidUtilities.dp(18);
            messageWidth -= w;
            if (!LocaleController.isRTL) {
                errorLeft = AndroidUtilities.dp(72);
            } else {
                errorLeft = AndroidUtilities.dp(11);
            }
            messageLeft += w;
            messageNameLeft += w;
        }
        else if (drawClockIcon) {
            int w = AndroidUtilities.dp(18);
            messageWidth -= w;
            if (!LocaleController.isRTL) {
                clockDrawLeft = AndroidUtilities.dp(72);
            } else {
                clockDrawLeft = AndroidUtilities.dp(11);
            }
            messageLeft += w;
            messageNameLeft += w;
        }
        //未读消息图标位置确认
        if (countString != null || mentionString != null) {
            if (countString != null) {
                try {
                    countIsBiggerThanTen = new BigDecimal(countString).compareTo(new BigDecimal("10")) > 0;
                } catch (Exception e) {
                    FileLog.e("FmtDialogCell ----> buildLayout countIsBiggerThanTen e: " + e.toString());
                }
                countTop += countIsBiggerThanTen ? AndroidUtilities.dp(3) : 0;
                countWidth = Math.max(AndroidUtilities.dp(10), (int) Math.ceil(Theme.dialogs_countTextPaint.measureText(countString)));
                countLayout = new StaticLayout(countString, Theme.dialogs_countTextPaint, countWidth, Layout.Alignment.ALIGN_CENTER, 1.0f, 0.0f, false);
                int w = countWidth + AndroidUtilities.dp(20);
                messageWidth -= w;
                if (!LocaleController.isRTL) {
                    countLeft = getMeasuredWidth() - countWidth - AndroidUtilities.dp(20);
                } else {
                    countLeft = AndroidUtilities.dp(20);
                    messageLeft += w;
                    messageNameLeft += w;
                }
                drawCount = true;
            } else {
                countWidth = 0;
            }
            if (mentionString != null) {
                if (currentDialogFolderId != 0) {
                    mentionWidth = Math.max(AndroidUtilities.dp(9.5f), (int) Math.ceil(Theme.dialogs_countTextPaint.measureText(mentionString)));
                    mentionLayout = new StaticLayout(mentionString, Theme.dialogs_countTextPaint, mentionWidth, Layout.Alignment.ALIGN_CENTER, 1.0f, 0.0f, false);
                } else {
                    mentionWidth = AndroidUtilities.dp(9.5f);
                }
                int w = mentionWidth + (countString != null ? AndroidUtilities.dp(10) : AndroidUtilities.dp(20));
                messageWidth -= w;
                if (!LocaleController.isRTL) {
                    mentionLeft = getMeasuredWidth() - mentionWidth - AndroidUtilities.dp(10) - (countWidth != 0 ? countWidth + AndroidUtilities.dp(26) : 0);
                } else {
                    mentionLeft = AndroidUtilities.dp(10) + (countWidth != 0 ? countWidth + AndroidUtilities.dp(5) : 0);
                    messageLeft += w;
                    messageNameLeft += w;
                }
                drawMentionIcon = true;
            }
        }

        if (checkMessage) {
            if (messageString == null) {
                messageString = "";
            }
            String mess = messageString.toString();
            if (mess.length() > 150) {
                mess = mess.substring(0, 150);
            }
            if (!useForceThreeLines && !SharedConfig.useThreeLinesLayout || messageNameString != null) {
                mess = mess.replace('\n', ' ');
            }
            messageString = Emoji.replaceEmoji(mess, Theme.dialogs_messagePaint.getFontMetricsInt(), AndroidUtilities.dp(17), false);
        }
        messageWidth = Math.max(AndroidUtilities.dp(12), messageWidth);
        if ((useForceThreeLines || SharedConfig.useThreeLinesLayout) && messageNameString != null && (currentDialogFolderId == 0 || currentDialogFolderDialogsCount == 1)) {
            try {
                messageNameLayout = StaticLayoutEx.createStaticLayout(messageNameString, Theme.dialogs_messageNamePaint, messageWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0, false, TextUtils.TruncateAt.END, messageWidth, 1);
            } catch (Exception e) {
                FileLog.e(e);
            }
            messageTop = (int) (AndroidUtilities.dp(36) + topOffset);
        } else {
            messageNameLayout = null;
            if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                messageTop = (int) (AndroidUtilities.dp(32) + topOffset);
            } else {
                messageTop = (int) (AndroidUtilities.dp(34) + topOffset);
            }
        }

        try {
            CharSequence messageStringFinal;
            if ((useForceThreeLines || SharedConfig.useThreeLinesLayout) && currentDialogFolderId != 0 && currentDialogFolderDialogsCount > 1) {
                messageStringFinal = messageNameString;
                messageNameString = null;
                currentMessagePaint = Theme.dialogs_messagePaint;
            } else if (!useForceThreeLines && !SharedConfig.useThreeLinesLayout || messageNameString != null) {
                messageStringFinal = TextUtils.ellipsize(messageString, currentMessagePaint, messageWidth - AndroidUtilities.dp(12), TextUtils.TruncateAt.END);
            } else {
                messageStringFinal = messageString;
            }
            if (useForceThreeLines || SharedConfig.useThreeLinesLayout) {
                messageLayout = StaticLayoutEx.createStaticLayout(messageStringFinal, currentMessagePaint, messageWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, AndroidUtilities.dp(1), false, TextUtils.TruncateAt.END, messageWidth, messageNameString != null ? 1 : 2);
            } else {
                messageLayout = new StaticLayout(messageStringFinal, currentMessagePaint, messageWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
            }
        } catch (Exception e) {
            FileLog.e(e);
        }

        double widthpx;
        float left;
        if (LocaleController.isRTL) {
            if (nameLayout != null && nameLayout.getLineCount() > 0) {
                left = nameLayout.getLineLeft(0);
                widthpx = Math.ceil(nameLayout.getLineWidth(0));
                if (dialogMuted && !drawVerifiedIcon && !drawScam) {
                    nameMuteLeft = (int) (nameLeft + (nameWidth - widthpx) - AndroidUtilities.dp(6) - Theme.dialogs_muteDrawable.getIntrinsicWidth());
                } else if (drawVerifiedIcon) {
                    nameMuteLeft = (int) (nameLeft + (nameWidth - widthpx) - AndroidUtilities.dp(6) - Theme.dialogs_verifiedDrawable.getIntrinsicWidth());
                } else if (drawScam) {
                    nameMuteLeft = (int) (nameLeft + (nameWidth - widthpx) - AndroidUtilities.dp(6) - Theme.dialogs_scamDrawable.getIntrinsicWidth());
                }
                if (left == 0) {
                    if (widthpx < nameWidth) {
                        nameLeft += (nameWidth - widthpx);
                    }
                }
            }
            if (messageLayout != null) {
                int lineCount = messageLayout.getLineCount();
                if (lineCount > 0) {
                    int w = Integer.MAX_VALUE;
                    for (int a = 0; a < lineCount; a++) {
                        left = messageLayout.getLineLeft(a);
                        if (left == 0) {
                            widthpx = Math.ceil(messageLayout.getLineWidth(a));
                            w = Math.min(w, (int) (messageWidth - widthpx));
                        } else {
                            w = 0;
                            break;
                        }
                    }
                    if (w != Integer.MAX_VALUE) {
                        messageLeft += w;
                    }
                }
            }
            if (messageNameLayout != null && messageNameLayout.getLineCount() > 0) {
                left = messageNameLayout.getLineLeft(0);
                if (left == 0) {
                    widthpx = Math.ceil(messageNameLayout.getLineWidth(0));
                    if (widthpx < messageWidth) {
                        messageNameLeft += (messageWidth - widthpx);
                    }
                }
            }
        } else {
            if (nameLayout != null && nameLayout.getLineCount() > 0) {
                left = nameLayout.getLineRight(0);
                if (left == nameWidth) {
                    widthpx = Math.ceil(nameLayout.getLineWidth(0));
                    if (widthpx < nameWidth) {
                        nameLeft -= (nameWidth - widthpx);
                    }
                }
                if (dialogMuted || drawVerifiedIcon || drawScam) {
                    nameMuteLeft = (int) (nameLeft + left + AndroidUtilities.dp(6));
                }
            }
            if (messageLayout != null) {
                int lineCount = messageLayout.getLineCount();
                if (lineCount > 0) {
                    left = Integer.MAX_VALUE;
                    for (int a = 0; a < lineCount; a++) {
                        left = Math.min(left, messageLayout.getLineLeft(a));
                    }
                    messageLeft -= left;
                }
            }
            if (messageNameLayout != null && messageNameLayout.getLineCount() > 0) {
                messageNameLeft -= messageNameLayout.getLineLeft(0);
            }
        }
    }

    /**
     * 头像内是否有提示小点
     */
    public boolean isPointInsideAvatar(float x, float y) {
        if (!LocaleController.isRTL) {
            return x >= 0 && x < AndroidUtilities.dp(60);
        } else {
            return x >= getMeasuredWidth() - AndroidUtilities.dp(60) && x < getMeasuredWidth();
        }
    }

    /**
     * 设置dialog是否被选择
     */
    public void setDialogSelected(boolean value) {
        if (isSelected != value) {
            invalidate();
        }
        isSelected = value;
    }

    public void checkCurrentDialogIndex(boolean frozen) {
        ArrayList<TLRPC.Dialog> dialogsArray = DialogsActivity.getDialogsArray(currentAccount, dialogsType, folderId, frozen);
        if (index < dialogsArray.size()) {
            TLRPC.Dialog dialog = dialogsArray.get(index);
            TLRPC.Dialog nextDialog = index + 1 < dialogsArray.size() ? dialogsArray.get(index + 1) : null;
            TLRPC.DraftMessage newDraftMessage = MediaDataController.getInstance(currentAccount).getDraft(currentDialogId);
            MessageObject newMessageObject;
            if (currentDialogFolderId != 0) {
                newMessageObject = findFolderTopMessage();
            } else {
                newMessageObject = MessagesController.getInstance(currentAccount).dialogMessage.get(dialog.id);
            }
            if (currentDialogId != dialog.id ||
                    message != null && message.getId() != dialog.top_message ||
                    newMessageObject != null && newMessageObject.messageOwner.edit_date != currentEditDate ||
                    unreadCount != dialog.unread_count ||
                    mentionCount != dialog.unread_mentions_count ||
                    markUnread != dialog.unread_mark ||
                    message != newMessageObject ||
                    message == null && newMessageObject != null || newDraftMessage != draftMessage || drawPinIcon != dialog.pinned) {
                boolean dialogChanged = currentDialogId != dialog.id;
                currentDialogId = dialog.id;
                if (dialog instanceof TLRPC.TL_dialogFolder) {
                    TLRPC.TL_dialogFolder dialogFolder = (TLRPC.TL_dialogFolder) dialog;
                    currentDialogFolderId = dialogFolder.folder.id;
                } else {
                    currentDialogFolderId = 0;
                }
                fullSeparator = dialog instanceof TLRPC.TL_dialog && dialog.pinned && nextDialog != null && !nextDialog.pinned;
                fullSeparator2 = dialog instanceof TLRPC.TL_dialogFolder && nextDialog != null && !nextDialog.pinned;
                update(0);
                if (dialogChanged) {
                    reorderIconProgress = drawPinIcon && drawReorder ? 1.0f : 0.0f;
                }
                checkOnline();
            }
        }
    }

    public void animateArchiveAvatar() {
        if (avatarDrawable.getAvatarType() != AvatarDrawable.AVATAR_TYPE_ARCHIVED) {
            return;
        }
        animatingArchiveAvatar = true;
        animatingArchiveAvatarProgress = 0.0f;
        Theme.dialogs_archiveAvatarDrawable.setProgress(0.0f);
        Theme.dialogs_archiveAvatarDrawable.start();
        invalidate();
    }

    private MessageObject findFolderTopMessage() {
        ArrayList<TLRPC.Dialog> dialogs = DialogsActivity.getDialogsArray(currentAccount, dialogsType, currentDialogFolderId, false);
        MessageObject maxMessage = null;
        if (!dialogs.isEmpty()) {
            for (int a = 0, N = dialogs.size(); a < N; a++) {
                TLRPC.Dialog dialog = dialogs.get(a);
                MessageObject object = MessagesController.getInstance(currentAccount).dialogMessage.get(dialog.id);
                if (object != null && (maxMessage == null || object.messageOwner.date > maxMessage.messageOwner.date)) {
                    maxMessage = object;
                }
                if (dialog.pinnedNum == 0) {
                    break;
                }
            }
        }
        return maxMessage;
    }

    public void update(int mask) {
        if (customDialog != null) {
            lastMessageDate = customDialog.date;
            lastUnreadState = customDialog.unread_count != 0;
            unreadCount = customDialog.unread_count;
            drawPinIcon = customDialog.pinned;
            dialogMuted = customDialog.muted;
            avatarDrawable.setInfo(customDialog.id, customDialog.name, null);
            avatarImage.setImage(null, "50_50", avatarDrawable, null, 0);
        } else {
            if (isDialogCell) {
                TLRPC.Dialog dialog = MessagesController.getInstance(currentAccount).dialogs_dict.get(currentDialogId);
                if (dialog != null) {
                    if (mask == 0) {
                        clearingDialog = MessagesController.getInstance(currentAccount).isClearingDialog(dialog.id);
                        message = MessagesController.getInstance(currentAccount).dialogMessage.get(dialog.id);
                        lastUnreadState = message != null && message.isUnread();
                        unreadCount = dialog.unread_count;
                        markUnread = dialog.unread_mark;
                        mentionCount = dialog.unread_mentions_count;
                        currentEditDate = message != null ? message.messageOwner.edit_date : 0;
                        lastMessageDate = dialog.last_message_date;
                        drawPinIcon = currentDialogFolderId == 0 && dialog.pinned;
                        if (message != null) {
                            lastSendState = message.messageOwner.send_state;
                        }
                    }
                } else {
                    unreadCount = 0;
                    mentionCount = 0;
                    currentEditDate = 0;
                    lastMessageDate = 0;
                    clearingDialog = false;
                }
            } else {
                drawPinIcon = false;
            }

            if (mask != 0) {
                boolean continueUpdate = false;
                if (user != null && (mask & MessagesController.UPDATE_MASK_STATUS) != 0) {
                    user = MessagesController.getInstance(currentAccount).getUser(user.id);
                    invalidate();
                }
                if (isDialogCell) {
                    if ((mask & MessagesController.UPDATE_MASK_USER_PRINT) != 0) {
                        CharSequence printString = MessagesController.getInstance(currentAccount).printingStrings.get(currentDialogId);
                        if (lastPrintString != null && printString == null || lastPrintString == null && printString != null || lastPrintString != null && printString != null && !lastPrintString.equals(printString)) {
                            continueUpdate = true;
                        }
                    }
                }
                if (!continueUpdate && (mask & MessagesController.UPDATE_MASK_MESSAGE_TEXT) != 0) {
                    if (message != null && message.messageText != lastMessageString) {
                        continueUpdate = true;
                    }
                }
                if (!continueUpdate && (mask & MessagesController.UPDATE_MASK_AVATAR) != 0) {
                    if (chat == null) {
                        continueUpdate = true;
                    }
                }
                if (!continueUpdate && (mask & MessagesController.UPDATE_MASK_NAME) != 0) {
                    if (chat == null) {
                        continueUpdate = true;
                    }
                }
                if (!continueUpdate && (mask & MessagesController.UPDATE_MASK_CHAT_AVATAR) != 0) {
                    if (user == null) {
                        continueUpdate = true;
                    }
                }
                if (!continueUpdate && (mask & MessagesController.UPDATE_MASK_CHAT_NAME) != 0) {
                    if (user == null) {
                        continueUpdate = true;
                    }
                }
                if (!continueUpdate && (mask & MessagesController.UPDATE_MASK_READ_DIALOG_MESSAGE) != 0) {
                    if (message != null && lastUnreadState != message.isUnread()) {
                        lastUnreadState = message.isUnread();
                        continueUpdate = true;
                    } else if (isDialogCell) {
                        TLRPC.Dialog dialog = MessagesController.getInstance(currentAccount).dialogs_dict.get(currentDialogId);
                        if (dialog != null && (unreadCount != dialog.unread_count || markUnread != dialog.unread_mark || mentionCount != dialog.unread_mentions_count)) {
                            unreadCount = dialog.unread_count;
                            mentionCount = dialog.unread_mentions_count;
                            markUnread = dialog.unread_mark;
                            continueUpdate = true;
                        }
                    }
                }
                if (!continueUpdate && (mask & MessagesController.UPDATE_MASK_SEND_STATE) != 0) {
                    if (message != null && lastSendState != message.messageOwner.send_state) {
                        lastSendState = message.messageOwner.send_state;
                        continueUpdate = true;
                    }
                }

                if (!continueUpdate) {
                    invalidate();
                    return;
                }
            }

            user = null;
            chat = null;
            encryptedChat = null;

            long dialogId;
            if (currentDialogFolderId != 0) {
                dialogMuted = false;
                message = findFolderTopMessage();
                if (message != null) {
                    dialogId = message.getDialogId();
                } else {
                    dialogId = 0;
                }
            } else {
                dialogMuted = isDialogCell && MessagesController.getInstance(currentAccount).isDialogMuted(currentDialogId);
                dialogId = currentDialogId;
            }

            if (dialogId != 0) {
                int lower_id = (int) dialogId;
                int high_id = (int) (dialogId >> 32);
                if (lower_id != 0) {
                    if (lower_id < 0) {
                        chat = MessagesController.getInstance(currentAccount).getChat(-lower_id);
                        if (!isDialogCell && chat != null && chat.migrated_to != null) {
                            TLRPC.Chat chat2 = MessagesController.getInstance(currentAccount).getChat(chat.migrated_to.channel_id);
                            if (chat2 != null) {
                                chat = chat2;
                            }
                        }
                    } else {
                        user = MessagesController.getInstance(currentAccount).getUser(lower_id);
                    }
                } else {
                    encryptedChat = MessagesController.getInstance(currentAccount).getEncryptedChat(high_id);
                    if (encryptedChat != null) {
                        user = MessagesController.getInstance(currentAccount).getUser(encryptedChat.user_id);
                    }
                }
            }

            if (currentDialogFolderId != 0) {
                Theme.dialogs_archiveAvatarDrawable.setCallback(this);
                avatarDrawable.setAvatarType(AvatarDrawable.AVATAR_TYPE_ARCHIVED);
                avatarImage.setImage(null, null, avatarDrawable, null, user, 0);
            } else {
                if (user != null) {
                    avatarDrawable.setInfo(user);
                    if (UserObject.isUserSelf(user)) {
                        avatarDrawable.setAvatarType(AvatarDrawable.AVATAR_TYPE_SAVED);
                        avatarImage.setImage(null, null, avatarDrawable, null, user, 0);
                    } else {
                        avatarImage.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, null, user, 0);
                    }
                } else if (chat != null) {
                    avatarDrawable.setInfo(chat);
                    avatarImage.setImage(ImageLocation.getForChat(chat, false), "50_50", avatarDrawable, null, chat, 0);
                }
            }
        }

        if (getMeasuredWidth() != 0 || getMeasuredHeight() != 0) {
            buildLayout();
        } else {
            requestLayout();
        }

        invalidate();
    }

    public void drawCheckBox(Canvas canvas) {
        if (checkBox != null && (checkBoxVisible || checkBoxAnimationInProgress)) {
            canvas.save();
            canvas.translate(0, getTop());
            checkBox.draw(canvas);
            canvas.restore();
        }
    }

    private int position;

    @SuppressLint("DrawAllocation")
    @Override
    protected void onDraw(Canvas canvas) {
        if (currentDialogId == 0) {
            return;
        }

        boolean needInvalidate = false;

        long newTime = SystemClock.uptimeMillis();
        long dt = newTime - lastUpdateTime;
        if (dt > 17) {
            dt = 17;
        }
        lastUpdateTime = newTime;

        if (clipProgress != 0.0f && Build.VERSION.SDK_INT != 24) {
            canvas.save();
            canvas.clipRect(0, topClip * clipProgress, getMeasuredWidth(), getMeasuredHeight() - (int) (bottomClip * clipProgress));
        }

        if (translationDrawable != null) {
            translationDrawable.stop();
            translationDrawable.setProgress(0.0f);
            translationDrawable.setCallback(null);
            translationDrawable = null;
            translationAnimationStarted = false;
        }

        if (translationX != 0) {
            canvas.save();
            canvas.translate(translationX, 0);
        }

        if (checkBox != null && (checkBoxVisible || checkBoxAnimationInProgress)) {
            canvas.save();
            canvas.translate(0, getTop());
            checkBox.draw(canvas);
            canvas.restore();
            int size = AndroidUtilities.dp(20);

            if (checkBoxVisible && checkBoxAnimationProgress == 1.0f || !checkBoxVisible && checkBoxAnimationProgress == 0.0f) {
                checkBoxAnimationInProgress = false;
            }
            Interpolator interpolator = checkBoxVisible ? CubicBezierInterpolator.EASE_OUT : CubicBezierInterpolator.EASE_IN;
            checkBoxTranslation = (int) Math.ceil(interpolator.getInterpolation(checkBoxAnimationProgress) * AndroidUtilities.dp(25));
            setTranslationX(checkBoxTranslation);
            int x = AndroidUtilities.dp(-30) + checkBoxTranslation;
            if (position == 2) {
                Log.i("mmm", "checkBoxAnimationProgress = " + checkBoxAnimationProgress + " , checkBoxTranslation = " + checkBoxTranslation + " , x = " + x);
            }
            checkBox.setBounds(AndroidUtilities.dp(-40) + checkBoxTranslation, getMeasuredHeight() / 2 - size / 2, size, size);

            if (checkBoxAnimationInProgress) {
                long newTime1 = SystemClock.uptimeMillis();
                long dt1 = newTime1 - lastCheckBoxAnimationTime;
                lastCheckBoxAnimationTime = newTime1;

                if (checkBoxVisible) {
                    checkBoxAnimationProgress += dt1 / MessageBackgroundDrawable.ANIMATION_DURATION;
                    if (checkBoxAnimationProgress > 1.0f) {
                        checkBoxAnimationProgress = 1.0f;
                    }
                    needInvalidate = true;
                } else {
                    checkBoxAnimationProgress -= dt / MessageBackgroundDrawable.ANIMATION_DURATION;
                    if (checkBoxAnimationProgress <= 0.0f) {
                        checkBoxAnimationProgress = 0.0f;
                    }
                    needInvalidate = true;
                }
            }
        }

        if (isSelected) {
//            canvas.drawRect(0, 0, getMeasuredWidth(), getMeasuredHeight(), Theme.dialogs_tabletSeletedPaint);
        }

        if (currentDialogFolderId != 0 && (!SharedConfig.archiveHidden || archiveBackgroundProgress != 0)) {
            Theme.dialogs_pinnedPaint.setColor(AndroidUtilities.getOffsetColor(0, Theme.getColor(Theme.key_chats_pinnedOverlay), archiveBackgroundProgress, 1.0f));
            canvas.drawRect(0, 0, getMeasuredWidth(), getMeasuredHeight(), Theme.dialogs_pinnedPaint);
        } else if (drawPinIcon || drawPinBackground) {
//            Theme.dialogs_pinnedPaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
//            canvas.drawRect(0, 0, getMeasuredWidth(), getMeasuredHeight(), Theme.dialogs_pinnedPaint);
        }

        if (translationX != 0 || cornerProgress != 0.0f) {
            canvas.save();

            Theme.dialogs_pinnedPaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            rect.set(getMeasuredWidth() - AndroidUtilities.dp(64), 0, getMeasuredWidth(), getMeasuredHeight());
            canvas.drawRoundRect(rect, AndroidUtilities.dp(8) * cornerProgress, AndroidUtilities.dp(8) * cornerProgress, Theme.dialogs_pinnedPaint);

            if (currentDialogFolderId != 0 && (!SharedConfig.archiveHidden || archiveBackgroundProgress != 0)) {
                Theme.dialogs_pinnedPaint.setColor(AndroidUtilities.getOffsetColor(0, Theme.getColor(Theme.key_chats_pinnedOverlay), archiveBackgroundProgress, 1.0f));
                canvas.drawRoundRect(rect, AndroidUtilities.dp(8) * cornerProgress, AndroidUtilities.dp(8) * cornerProgress, Theme.dialogs_pinnedPaint);
            } else if (drawPinIcon || drawPinBackground) {
                Theme.dialogs_pinnedPaint.setColor(Theme.getColor(Theme.key_chats_pinnedOverlay));
                canvas.drawRoundRect(rect, AndroidUtilities.dp(8) * cornerProgress, AndroidUtilities.dp(8) * cornerProgress, Theme.dialogs_pinnedPaint);
            }
            canvas.restore();
        }

        if (translationX != 0) {
            if (cornerProgress < 1.0f) {
                cornerProgress += dt / 150.0f;
                if (cornerProgress > 1.0f) {
                    cornerProgress = 1.0f;
                }
                needInvalidate = true;
            }
        } else if (cornerProgress > 0.0f) {
            cornerProgress -= dt / 150.0f;
            if (cornerProgress < 0.0f) {
                cornerProgress = 0.0f;
            }
            needInvalidate = true;
        }

        if (nameLayout != null) {
            if (currentDialogFolderId != 0) {
                Theme.dialogs_namePaint.setColor(Theme.dialogs_namePaint.linkColor = Theme.getColor(Theme.key_chats_nameArchived));
            } else if (encryptedChat != null || customDialog != null && customDialog.type == 2) {
                Theme.dialogs_namePaint.setColor(Theme.dialogs_namePaint.linkColor = Theme.getColor(Theme.key_chats_secretName));
            } else {
                Theme.dialogs_namePaint.setColor(Theme.dialogs_namePaint.linkColor = Theme.getColor(Theme.key_chats_name));
            }
            canvas.save();
            canvas.translate(nameLeft, topOffset);
            nameLayout.draw(canvas);
            canvas.restore();
        }

        if (timeLayout != null && currentDialogFolderId == 0) {
            canvas.save();
            canvas.translate(timeLeft, timeTop);
            timeLayout.draw(canvas);
            canvas.restore();
        }

        if (messageNameLayout != null) {
            if (currentDialogFolderId != 0) {
                Theme.dialogs_messageNamePaint.setColor(Theme.dialogs_messageNamePaint.linkColor = Theme.getColor(Theme.key_chats_nameMessageArchived_threeLines));
            } else if (draftMessage != null) {
                Theme.dialogs_messageNamePaint.setColor(Theme.dialogs_messageNamePaint.linkColor = Theme.getColor(Theme.key_chats_draft));
            } else {
                Theme.dialogs_messageNamePaint.setColor(Theme.dialogs_messageNamePaint.linkColor = Theme.getColor(Theme.key_chats_nameMessage_threeLines));
            }
            canvas.save();
            canvas.translate(messageNameLeft, messageNameTop);
            try {
                messageNameLayout.draw(canvas);
            } catch (Exception e) {
                FileLog.e(e);
            }
            canvas.restore();
        }

        if (messageLayout != null) {
            if (currentDialogFolderId != 0) {
                if (chat != null) {
                    Theme.dialogs_messagePaint.setColor(Theme.dialogs_messagePaint.linkColor = Theme.getColor(Theme.key_chats_nameMessageArchived));
                } else {
                    Theme.dialogs_messagePaint.setColor(Theme.dialogs_messagePaint.linkColor = Theme.getColor(Theme.key_chats_messageArchived));
                }
            } else {
                Theme.dialogs_messagePaint.setColor(Theme.dialogs_messagePaint.linkColor = Theme.getColor(Theme.key_chats_message));
            }
            canvas.save();
            canvas.translate(messageLeft, messageTop);
            try {
                messageLayout.draw(canvas);
            } catch (Exception e) {
                FileLog.e(e);
            }
            canvas.restore();
        }

        if (currentDialogFolderId == 0) {
            //等待发送图标
            if (drawClockIcon) {
                int w = AndroidUtilities.dp(13);
                setDrawableBounds(Theme.dialogs_clockDrawable, clockDrawLeft, clockDrawTop, w, w);
                Theme.dialogs_clockDrawable.draw(canvas);
            }
            //已发送和已读的图标的优先级低于关闭了通知的图标
            if (drawCheck2 && !dialogMuted) {
                //已发送和已读
                if (drawCheck1) {
                    setDrawableBounds(Theme.dialogs_checkReadDrawable1, getMeasuredWidth() - AndroidUtilities.dp(14f), AndroidUtilities.dp(3.5f), AndroidUtilities.dp(10.5f), AndroidUtilities.dp(10.5f));
                    Theme.dialogs_checkReadDrawable1.draw(canvas);
                }
                //已发送未读
                else {
                    setDrawableBounds(Theme.dialogs_halfCheckDrawable1, getMeasuredWidth() - AndroidUtilities.dp(14f), AndroidUtilities.dp(3.5f), AndroidUtilities.dp(10.5f), AndroidUtilities.dp(10.5f));
                    Theme.dialogs_halfCheckDrawable1.draw(canvas);
                }
            }
        }

        //绘制关闭通知的图标
        if (dialogMuted && !drawVerifiedIcon && !drawScam) {
            setDrawableBounds(Theme.dialogs_muteDrawable, getMeasuredWidth() - AndroidUtilities.dp(13.5f), AndroidUtilities.dp(3.5f), AndroidUtilities.dp(10), AndroidUtilities.dp(10));
            Theme.dialogs_muteDrawable.draw(canvas);
        }
        //绘制认证的图标
        else if (drawVerifiedIcon) {
            setDrawableBounds(Theme.dialogs_verifiedDrawable, nameMuteLeft, topOffset + 2);
            setDrawableBounds(Theme.dialogs_verifiedCheckDrawable, nameMuteLeft, topOffset + 2);
            Theme.dialogs_verifiedDrawable.draw(canvas);
            Theme.dialogs_verifiedCheckDrawable.draw(canvas);
        }
        //绘制诈骗图标
        else if (drawScam) {
            setDrawableBounds(Theme.dialogs_scamDrawable, nameMuteLeft, topOffset + 2);
            Theme.dialogs_scamDrawable.draw(canvas);
        }

        if (drawReorder || reorderIconProgress != 0) {
            Theme.dialogs_reorderDrawable.setAlpha((int) (reorderIconProgress * 255));
            setDrawableBounds(Theme.dialogs_reorderDrawable, recorderLeft, recorderTop);
            Theme.dialogs_reorderDrawable.draw(canvas);
        }

        //绘制置顶图标
        if (drawPinIcon) {
            Theme.dialogs_pinnedDrawable.setAlpha((int) ((1.0f - reorderIconProgress) * 255));
            setDrawableBounds(Theme.dialogs_pinnedDrawable, pinLeft, pinTop, AndroidUtilities.dp(30), AndroidUtilities.dp(30));
            Theme.dialogs_pinnedDrawable.draw(canvas);
        }

        //绘制发送失败图标
        if (drawErrorIcon) {
            Theme.dialogs_errorDrawable.setAlpha((int) ((1.0f - reorderIconProgress) * 255));
            rect.set(errorLeft, errorTop, errorLeft + AndroidUtilities.dp(13f), errorTop + AndroidUtilities.dp(13f));
            canvas.drawRoundRect(rect, 6.5f * AndroidUtilities.density, 6.5f * AndroidUtilities.density, Theme.dialogs_errorPaint);
            setDrawableBounds(Theme.dialogs_errorDrawable, errorLeft + AndroidUtilities.dp(5.2f), errorTop + AndroidUtilities.dp(2f), AndroidUtilities.dp(2.6f), AndroidUtilities.dp(9f));
            Theme.dialogs_errorDrawable.draw(canvas);
        }
        //绘制未读消息数量或者别人@我的符号
        else if (drawCount || drawMentionIcon) {
            //绘制未读消息数量
            if (drawCount) {
                Paint paint = dialogMuted || currentDialogFolderId != 0 ? Theme.dialogs_countGrayPaint : Theme.dialogs_countPaint;
                paint.setAlpha((int) ((1.0f - reorderIconProgress) * 255));
                Theme.dialogs_countTextPaint.setAlpha((int) ((1.0f - reorderIconProgress) * 255));

                int x;
                if (countIsBiggerThanTen) {
                    x = countLeft - AndroidUtilities.dp(6f);
                    float radius = AndroidUtilities.dp(8f);
                    rect.set(x, countTop, x + countWidth + AndroidUtilities.dp(10), countTop + AndroidUtilities.dp(16f));
                    canvas.drawRoundRect(rect, radius, radius, paint);
                } else {
                    x = countLeft - AndroidUtilities.dp(4f);
                    float w = countWidth + AndroidUtilities.dp(8);
                    rect.set(x, countTop, x + w, countTop + w);
                    canvas.drawRoundRect(rect, w / 2, w / 2, paint);
                }
                if (countLayout != null) {
                    canvas.save();
                    canvas.translate(countLeft - AndroidUtilities.dp(countIsBiggerThanTen ? 1f : 0.5f), countTop + AndroidUtilities.dp(countIsBiggerThanTen ? 2 : 3));
                    countLayout.draw(canvas);
                    canvas.restore();
                }
            }
            //绘制别人@我的符号
            if (drawMentionIcon) {
                Theme.dialogs_countPaint.setAlpha((int) ((1.0f - reorderIconProgress) * 255));

                int x = mentionLeft - AndroidUtilities.dp(5.5f);
                float w = mentionWidth + AndroidUtilities.dp(8);
                rect.set(x, countTop, x + w, countTop + w);
                Paint paint = dialogMuted && folderId != 0 ? Theme.dialogs_countGrayPaint : Theme.dialogs_countPaint;
                canvas.drawRoundRect(rect, w / 2, w / 2, paint);
                if (mentionLayout != null) {
                    Theme.dialogs_countTextPaint.setAlpha((int) ((1.0f - reorderIconProgress) * 255));

                    canvas.save();
                    canvas.translate(mentionLeft, countTop + AndroidUtilities.dp(4));
                    mentionLayout.draw(canvas);
                    canvas.restore();
                } else {
                    Theme.dialogs_mentionDrawable.setAlpha((int) ((1.0f - reorderIconProgress) * 255));

                    setDrawableBounds(Theme.dialogs_mentionDrawable, mentionLeft - AndroidUtilities.dp(2), countTop + AndroidUtilities.dp(3.2f), AndroidUtilities.dp(11), AndroidUtilities.dp(11));
                    Theme.dialogs_mentionDrawable.draw(canvas);
                }
            }
        }

        if (animatingArchiveAvatar) {
            canvas.save();
            float scale = 1.0f + interpolator.getInterpolation(animatingArchiveAvatarProgress / 170.0f);
            canvas.scale(scale, scale, avatarImage.getCenterX(), avatarImage.getCenterY());
        }
        avatarImage.draw(canvas);
        if (animatingArchiveAvatar) {
            canvas.restore();
        }

        //绘制加密聊天标志图标
        if (drawSecretLockIcon) {
            int height = Theme.dialogs_lockDrawable.getIntrinsicHeight();
            setDrawableBounds(Theme.dialogs_lockDrawable, avatarLeft, (int) (topOffset + avatarImage.getImageHeight() - height), Theme.dialogs_lockDrawable.getIntrinsicWidth(), height);
            Theme.dialogs_lockDrawable.draw(canvas);
        }
        //绘制群聊标志图标
        else if (drawGroupIcon) {
            setDrawableBounds(Theme.dialogs_groupDrawable, avatarLeft, (int) (topOffset + avatarImage.getImageHeight() - AndroidUtilities.dp(7.5f)), AndroidUtilities.dp(19f), AndroidUtilities.dp(7.5f));
            Theme.dialogs_groupDrawable.draw(canvas);
        }
        //绘制频道标志图标
        else if (drawBroadcastIcon) {
            int height = Theme.dialogs_broadcastDrawable.getIntrinsicHeight();
            setDrawableBounds(Theme.dialogs_broadcastDrawable, avatarLeft, (int) (topOffset + avatarImage.getImageHeight() - height), Theme.dialogs_broadcastDrawable.getIntrinsicWidth(), height);
            Theme.dialogs_broadcastDrawable.draw(canvas);
        }
        //绘制机器人标志图标
        else if (drawBotIcon) {
            int height = Theme.dialogs_botDrawable.getIntrinsicHeight();
            setDrawableBounds(Theme.dialogs_botDrawable, avatarLeft, (int) (topOffset + avatarImage.getImageHeight() - height), Theme.dialogs_botDrawable.getIntrinsicWidth(), height);
            Theme.dialogs_botDrawable.draw(canvas);
        }

        if (user != null && isDialogCell && currentDialogFolderId == 0 && !MessagesController.isSupportUser(user) && !user.bot) {
            boolean isOnline = !user.self && (user.status != null && user.status.expires > ConnectionsManager.getInstance(currentAccount).getCurrentTime() || MessagesController.getInstance(currentAccount).onlinePrivacy.containsKey(user.id));
            if (isOnline || onlineProgress != 0) {
                int top = avatarImage.getImageY2() - AndroidUtilities.dp(useForceThreeLines || SharedConfig.useThreeLinesLayout ? 6 : 8);
                int left;
                if (LocaleController.isRTL) {
                    left = avatarImage.getImageX() + AndroidUtilities.dp(useForceThreeLines || SharedConfig.useThreeLinesLayout ? 10 : 6);
                } else {
                    left = avatarImage.getImageX2() - AndroidUtilities.dp(useForceThreeLines || SharedConfig.useThreeLinesLayout ? 10 : 6);
                }

                Theme.dialogs_onlineCirclePaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                canvas.drawCircle(left, top, AndroidUtilities.dp(7) * onlineProgress, Theme.dialogs_onlineCirclePaint);
                Theme.dialogs_onlineCirclePaint.setColor(Theme.getColor(Theme.key_chats_onlineCircle));
                canvas.drawCircle(left, top, AndroidUtilities.dp(5) * onlineProgress, Theme.dialogs_onlineCirclePaint);
                if (isOnline) {
                    if (onlineProgress < 1.0f) {
                        onlineProgress += dt / 150.0f;
                        if (onlineProgress > 1.0f) {
                            onlineProgress = 1.0f;
                        }
                        needInvalidate = true;
                    }
                } else {
                    if (onlineProgress > 0.0f) {
                        onlineProgress -= dt / 150.0f;
                        if (onlineProgress < 0.0f) {
                            onlineProgress = 0.0f;
                        }
                        needInvalidate = true;
                    }
                }
            }
        }

        if (translationX != 0) {
            canvas.restore();
        }

        //是否使用分割线
        if (useSeparator) {
            int left = AndroidUtilities.dp(72);
            if (LocaleController.isRTL) {
                canvas.drawLine(0, getMeasuredHeight() - 1, getMeasuredWidth() - left, getMeasuredHeight() - 1, Theme.dividerPaint);
            } else {
                canvas.drawLine(left, getMeasuredHeight() - 1, getMeasuredWidth(), getMeasuredHeight() - 1, Theme.dividerPaint);
            }
        }

        if (clipProgress != 0.0f) {
            if (Build.VERSION.SDK_INT != 24) {
                canvas.restore();
            } else {
                Theme.dialogs_pinnedPaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                canvas.drawRect(0, 0, getMeasuredWidth(), topClip * clipProgress, Theme.dialogs_pinnedPaint);
                canvas.drawRect(0, getMeasuredHeight() - (int) (bottomClip * clipProgress), getMeasuredWidth(), getMeasuredHeight(), Theme.dialogs_pinnedPaint);
            }
        }

        if (drawReorder || reorderIconProgress != 0.0f) {
            if (drawReorder) {
                if (reorderIconProgress < 1.0f) {
                    reorderIconProgress += dt / 170.0f;
                    if (reorderIconProgress > 1.0f) {
                        reorderIconProgress = 1.0f;
                    }
                    needInvalidate = true;
                }
            } else {
                if (reorderIconProgress > 0.0f) {
                    reorderIconProgress -= dt / 170.0f;
                    if (reorderIconProgress < 0.0f) {
                        reorderIconProgress = 0.0f;
                    }
                    needInvalidate = true;
                }
            }
        }

        if (archiveHidden) {
            if (archiveBackgroundProgress > 0.0f) {
                archiveBackgroundProgress -= dt / 170.0f;
                if (currentRevealBounceProgress < 0.0f) {
                    currentRevealBounceProgress = 0.0f;
                }
                if (avatarDrawable.getAvatarType() == AvatarDrawable.AVATAR_TYPE_ARCHIVED) {
                    avatarDrawable.setArchivedAvatarHiddenProgress(archiveBackgroundProgress);
                }
                needInvalidate = true;
            }
        } else {
            if (archiveBackgroundProgress < 1.0f) {
                archiveBackgroundProgress += dt / 170.0f;
                if (currentRevealBounceProgress > 1.0f) {
                    currentRevealBounceProgress = 1.0f;
                }
                if (avatarDrawable.getAvatarType() == AvatarDrawable.AVATAR_TYPE_ARCHIVED) {
                    avatarDrawable.setArchivedAvatarHiddenProgress(archiveBackgroundProgress);
                }
                needInvalidate = true;
            }
        }

        if (animatingArchiveAvatar) {
            animatingArchiveAvatarProgress += dt;
            if (animatingArchiveAvatarProgress >= 170.0f) {
                animatingArchiveAvatarProgress = 170.0f;
                animatingArchiveAvatar = false;
            }
            needInvalidate = true;
        }
        if (drawRevealBackground) {
            if (currentRevealBounceProgress < 1.0f) {
                currentRevealBounceProgress += dt / 170.0f;
                if (currentRevealBounceProgress > 1.0f) {
                    currentRevealBounceProgress = 1.0f;
                    needInvalidate = true;
                }
            }
            if (currentRevealProgress < 1.0f) {
                currentRevealProgress += dt / 300.0f;
                if (currentRevealProgress > 1.0f) {
                    currentRevealProgress = 1.0f;
                }
                needInvalidate = true;
            }
        } else {
            if (currentRevealBounceProgress == 1.0f) {
                currentRevealBounceProgress = 0.0f;
                needInvalidate = true;
            }
            if (currentRevealProgress > 0.0f) {
                currentRevealProgress -= dt / 300.0f;
                if (currentRevealProgress < 0.0f) {
                    currentRevealProgress = 0.0f;
                }
                needInvalidate = true;
            }
        }

        if (needInvalidate) {
            invalidate();
        }
    }

    public void onReorderStateChanged(boolean reordering, boolean animated) {
        if (!drawPinIcon && reordering || drawReorder == reordering) {
            if (!drawPinIcon) {
                drawReorder = false;
            }
            return;
        }
        drawReorder = reordering;
        if (animated) {
            reorderIconProgress = drawReorder ? 0.0f : 1.0f;
        } else {
            reorderIconProgress = drawReorder ? 1.0f : 0.0f;
        }
        invalidate();
    }

    public void setSliding(boolean value) {
        isSliding = value;
    }

    @Override
    public void invalidateDrawable(Drawable who) {
        if (who == translationDrawable || who == Theme.dialogs_archiveAvatarDrawable) {
            invalidate(who.getBounds());
        } else {
            super.invalidateDrawable(who);
        }
    }

    @Override
    public boolean hasOverlappingRendering() {
        return false;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.addAction(AccessibilityNodeInfo.ACTION_CLICK);
        info.addAction(AccessibilityNodeInfo.ACTION_LONG_CLICK);
    }

    @Override
    public void onPopulateAccessibilityEvent(AccessibilityEvent event) {
        super.onPopulateAccessibilityEvent(event);
        StringBuilder sb = new StringBuilder();
        if (currentDialogFolderId == 1) {
            sb.append(LocaleController.getString("ArchivedChats", R.string.ArchivedChats));
            sb.append(". ");
        } else {
            if (encryptedChat != null) {
                sb.append(LocaleController.getString("AccDescrSecretChat", R.string.AccDescrSecretChat));
                sb.append(". ");
            }
            if (user != null) {
                if (user.bot) {
                    sb.append(LocaleController.getString("Bot", R.string.Bot));
                    sb.append(". ");
                }
                if (user.self) {
                    sb.append(LocaleController.getString("SavedMessages", R.string.SavedMessages));
                } else {
                    sb.append(ContactsController.formatName(user.first_name, user.last_name));
                }
                sb.append(". ");
            } else if (chat != null) {
                if (chat.broadcast) {
                    sb.append(LocaleController.getString("AccDescrChannel", R.string.AccDescrChannel));
                } else {
                    sb.append(LocaleController.getString("AccDescrGroup", R.string.AccDescrGroup));
                }
                sb.append(". ");
                sb.append(chat.title);
                sb.append(". ");
            }
        }
        if (unreadCount > 0) {
            sb.append(LocaleController.formatPluralString("NewMessages", unreadCount));
            sb.append(". ");
        }
        if (message == null || currentDialogFolderId != 0) {
            event.setContentDescription(sb.toString());
            return;
        }
        int lastDate = lastMessageDate;
        if (lastMessageDate == 0 && message != null) {
            lastDate = message.messageOwner.date;
        }
        String date = LocaleController.formatDateAudio(lastDate);
        if (message.isOut()) {
            sb.append(LocaleController.formatString("AccDescrSentDate", R.string.AccDescrSentDate, date));
        } else {
            sb.append(LocaleController.formatString("AccDescrReceivedDate", R.string.AccDescrReceivedDate, date));
        }
        sb.append(". ");
        if (chat != null && !message.isOut() && message.isFromUser() && message.messageOwner.action == null) {
            TLRPC.User fromUser = MessagesController.getInstance(currentAccount).getUser(message.messageOwner.from_id);
            if (fromUser != null) {
                sb.append(ContactsController.formatName(fromUser.first_name, fromUser.last_name));
                sb.append(". ");
            }
        }
        if (encryptedChat == null) {
            sb.append(message.messageText);
            if (!message.isMediaEmpty()) {
                if (!TextUtils.isEmpty(message.caption)) {
                    sb.append(". ");
                    sb.append(message.caption);
                }
            }
        }
        event.setContentDescription(sb.toString());
    }

    public void setClipProgress(float value) {
        clipProgress = value;
        invalidate();
    }

    public float getClipProgress() {
        return clipProgress;
    }

    public void setTopClip(int value) {
        topClip = value;
    }

    public void setBottomClip(int value) {
        bottomClip = value;
    }
}
