package im.rightkinghts.ui.cells;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.text.Layout;
import android.text.Spannable;
import android.text.StaticLayout;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.accessibility.AccessibilityNodeInfo;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.ImageReceiver;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessageObject;
import im.rightkinghts.messenger.FileLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.browser.Browser;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLRPCRedpacket;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.PhotoViewer;
import im.rightkinghts.ui.components.AvatarDrawable;

/**
 * @description 显示 service 消息
 */
public class ChatActionCell extends BaseCell {

    public interface ChatActionCellDelegate {
        default void didClickImage(ChatActionCell cell) {
        }

        default void didLongPress(ChatActionCell cell, float x, float y) {
        }

        default void needOpenUserProfile(int uid) {
        }

        default void didPressBotButton(MessageObject messageObject, TLRPC.KeyboardButton button) {
        }

        default void didPressReplyMessage(ChatActionCell cell, int id) {
        }

        default void didRedUrl(MessageObject messageObject) {
        }
    }

    private int currentAccount = UserConfig.selectedAccount;

    private URLSpan pressedLink;                // 可点击样式
    private ClickableSpan pressedRedLink;       // 红包相关的点击提示

    private ImageReceiver imageReceiver;
    private AvatarDrawable avatarDrawable;

    private StaticLayout textLayout;            // 文本容器
    private int textWidth;
    private int textHeight;
    private int textX;
    private int textY;
    private int textXLeft;
    private int previousWidth;                  // 之前的宽度
    private boolean imagePressed;

    private float lastTouchX;
    private float lastTouchY;

    private boolean wasLayout;
    private boolean hasReplyMessage;


    private MessageObject currentMessageObject;         // 当前消息
    private int customDate;
    private CharSequence customText;

    private ChatActionCellDelegate delegate;

    public ChatActionCell(Context context) {
        super(context);
        imageReceiver = new ImageReceiver(this);
        imageReceiver.setRoundRadius(AndroidUtilities.dp(32));
        avatarDrawable = new AvatarDrawable();
    }

    public void setDelegate(ChatActionCellDelegate delegate) {
        this.delegate = delegate;
    }

    public void setCustomDate(int date, boolean scheduled) {
        if (customDate == date) {
            return;
        }
        CharSequence newText;
        if (scheduled) {
            newText = LocaleController.formatString("MessageScheduledOn", R.string.MessageScheduledOn, LocaleController.formatDateChat(date));
        } else {
            newText = LocaleController.formatDateChat(date);
        }
        if (customText != null && TextUtils.equals(newText, customText)) {
            return;
        }
        customDate = date;
        customText = newText;
        if (getMeasuredWidth() != 0) {
            createLayout(customText, getMeasuredWidth());
            invalidate();
        }
        if (!wasLayout) {
            AndroidUtilities.runOnUIThread(this::requestLayout);
        } else {
            buildLayout();
        }
    }

    public void setMessageObject(MessageObject messageObject) {
        if (currentMessageObject == messageObject && (hasReplyMessage || messageObject.replyMessageObject == null)) {
            return;
        }
        currentMessageObject = messageObject;
        currentMessageObject.setDelegate(new MessageObject.Delegate() {
            @Override
            public void onClickRed() {
                if (delegate != null) {
                    delegate.didRedUrl(currentMessageObject);
                }
            }
        });
        hasReplyMessage = messageObject.replyMessageObject != null;
        previousWidth = 0;
        if (currentMessageObject.type == 11) {
            int id = 0;
            if (messageObject.messageOwner.to_id != null) {
                if (messageObject.messageOwner.to_id.chat_id != 0) {
                    id = messageObject.messageOwner.to_id.chat_id;
                } else if (messageObject.messageOwner.to_id.channel_id != 0) {
                    id = messageObject.messageOwner.to_id.channel_id;
                } else {
                    id = messageObject.messageOwner.to_id.user_id;
                    if (id == UserConfig.getInstance(currentAccount).getClientUserId()) {
                        id = messageObject.messageOwner.from_id;
                    }
                }
            }
            avatarDrawable.setInfo(id, null, null);
            if (currentMessageObject.messageOwner.action instanceof TLRPC.TL_messageActionUserUpdatedPhoto) {
                imageReceiver.setImage(null, null, avatarDrawable, null, currentMessageObject, 0);
            } else {
                TLRPC.PhotoSize photo = FileLoader.getClosestPhotoSizeWithSize(currentMessageObject.photoThumbs, AndroidUtilities.dp(64));
                if (photo != null) {
                    imageReceiver.setImage(ImageLocation.getForObject(photo, currentMessageObject.photoThumbsObject), "50_50", avatarDrawable, null, currentMessageObject, 0);
                } else {
                    imageReceiver.setImageBitmap(avatarDrawable);
                }
            }
            imageReceiver.setVisible(!PhotoViewer.isShowingImage(currentMessageObject), false);
        } else {
            imageReceiver.setImageBitmap((Bitmap) null);
        }
        requestLayout();
    }

    public MessageObject getMessageObject() {
        return currentMessageObject;
    }

    public ImageReceiver getPhotoImage() {
        return imageReceiver;
    }

    @Override
    protected void onLongPress() {
        if (delegate != null) {
            delegate.didLongPress(this, lastTouchX, lastTouchY);
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {

    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        wasLayout = false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (currentMessageObject == null) {
            return super.onTouchEvent(event);
        }
        float x = lastTouchX = event.getX();
        float y = lastTouchY = event.getY();

        boolean result = false;
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (delegate != null) {
                if (currentMessageObject.type == 11 && imageReceiver.isInsideImage(x, y)) {
                    imagePressed = true;
                    result = true;
                }
                if (result) {
                    startCheckLongPress();
                }
            }
        } else {
            if (event.getAction() != MotionEvent.ACTION_MOVE) {
                cancelCheckLongPress();
            }
            if (imagePressed) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    imagePressed = false;
                    if (delegate != null) {
                        delegate.didClickImage(this);
                        playSoundEffect(SoundEffectConstants.CLICK);
                    }
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                    imagePressed = false;
                } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    if (!imageReceiver.isInsideImage(x, y)) {
                        imagePressed = false;
                    }
                }
            }
        }
        if (!result) {
            if (event.getAction() == MotionEvent.ACTION_DOWN || (pressedLink != null || pressedRedLink != null) && event.getAction() == MotionEvent.ACTION_UP) {
                if (x >= textX && y >= textY && x <= textX + textWidth && y <= textY + textHeight) {
                    y -= textY;
                    x -= textXLeft;

                    final int line = textLayout.getLineForVertical((int) y);
                    final int off = textLayout.getOffsetForHorizontal(line, x);
                    final float left = textLayout.getLineLeft(line);
                    if (left <= x && left + textLayout.getLineWidth(line) >= x && currentMessageObject.messageText instanceof Spannable && !(currentMessageObject.messageOwner.action instanceof TLRPCRedpacket.CL_messagesActionReceivedRpkTransfer)) {
                        Spannable buffer = (Spannable) currentMessageObject.messageText;
                        URLSpan[] link = buffer.getSpans(off, off, URLSpan.class);

                        if (link.length != 0) {
                            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                                pressedLink = link[0];
                                result = true;
                            } else {
                                if (link[0] == pressedLink) {
                                    if (delegate != null) {
                                        String url = link[0].getURL();
                                        if (url.startsWith("game")) {
                                            delegate.didPressReplyMessage(this, currentMessageObject.messageOwner.reply_to_msg_id);
                                            /*TLRPC.KeyboardButton gameButton = null;
                                            MessageObject messageObject = currentMessageObject.replyMessageObject;
                                            if (messageObject != null && messageObject.messageOwner.reply_markup != null) {
                                                for (int a = 0; a < messageObject.messageOwner.reply_markup.rows.size(); a++) {
                                                    TLRPC.TL_keyboardButtonRow row = messageObject.messageOwner.reply_markup.rows.get(a);
                                                    for (int b = 0; b < row.buttons.size(); b++) {
                                                        TLRPC.KeyboardButton button = row.buttons.get(b);
                                                        if (button instanceof TLRPC.TL_keyboardButtonGame && button.game_id == currentMessageObject.messageOwner.action.game_id) {
                                                            gameButton = button;
                                                            break;
                                                        }
                                                    }
                                                    if (gameButton != null) {
                                                        break;
                                                    }
                                                }
                                            }
                                            if (gameButton != null) {
                                                delegate.didPressBotButton(messageObject, gameButton);
                                            }*/
                                        } else if (url.startsWith("http")) {
                                            Browser.openUrl(getContext(), url);
                                        } else {
                                            delegate.needOpenUserProfile(Integer.parseInt(url));
                                        }
                                    }
                                    result = true;
                                }
                            }
                        } else {
                            pressedLink = null;
                        }
                    } else if (currentMessageObject.messageOwner.action instanceof TLRPCRedpacket.CL_messagesActionReceivedRpkTransfer) {
                        Spannable buffer = (Spannable) currentMessageObject.messageText;
                        ClickableSpan[] link = buffer.getSpans(off, off, ClickableSpan.class);
                        if (link.length != 0) {
                            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                                pressedRedLink = link[0];
                                result = true;
                            } else {
                                if (link[0] == pressedRedLink) {
                                    if (delegate != null) {
                                        delegate.didRedUrl(currentMessageObject);
                                    }
                                    result = true;
                                }
                            }
                        } else {
                            pressedRedLink = null;
                        }
                    } else {
                        pressedRedLink = null;
                    }
                } else {
                    pressedLink = null;
                    pressedRedLink = null;
                }
            }
        }

        if (!result) {
            result = super.onTouchEvent(event);
        }

        return result;
    }

    private void createLayout(CharSequence text, int width) {
        if (TextUtils.isEmpty(text)) return;
        int maxWidth = width - AndroidUtilities.dp(30);
        if (currentMessageObject != null && currentMessageObject.messageOwner != null && currentMessageObject.messageOwner.action != null && currentMessageObject.messageOwner.action instanceof TLRPCRedpacket.CL_messagesActionReceivedRpkTransfer) {
            Theme.chat_actionTextPaint.setColor(Theme.getColor(Theme.key_chat_redpacketServiceText));
            Theme.chat_actionTextPaint.linkColor = Theme.getColor(Theme.key_chat_redpacketLinkServiceText);
        } else {
            Theme.chat_actionTextPaint.setColor(Theme.getColor(Theme.key_chat_serviceText));
            Theme.chat_actionTextPaint.linkColor = Theme.getColor(Theme.key_chat_serviceLink);
        }
        textLayout = new StaticLayout(text, Theme.chat_actionTextPaint, maxWidth, Layout.Alignment.ALIGN_CENTER, 1.0f, 0.0f, false);
        textHeight = 0;
        textWidth = 0;
        try {
            int linesCount = textLayout.getLineCount();
            for (int a = 0; a < linesCount; a++) {
                float lineWidth;
                try {
                    lineWidth = textLayout.getLineWidth(a);
                    if (lineWidth > maxWidth) {
                        lineWidth = maxWidth;
                    }
                    textHeight = (int) Math.max(textHeight, Math.ceil(textLayout.getLineBottom(a)));
                } catch (Exception e) {
                    FileLog.e(e);
                    return;
                }
                textWidth = (int) Math.max(textWidth, Math.ceil(lineWidth));
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        textX = (width - textWidth) / 2;
        textY = AndroidUtilities.dp(11);
        textXLeft = (width - textLayout.getWidth()) / 2;

    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (currentMessageObject == null && customText == null) {
            setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), textHeight + AndroidUtilities.dp(20));
            return;
        }
        int width = Math.max(AndroidUtilities.dp(30), MeasureSpec.getSize(widthMeasureSpec));
        if (previousWidth != width) {
            wasLayout = true;
            previousWidth = width;
            buildLayout();
        }
        if (currentMessageObject != null && currentMessageObject.messageOwner.media instanceof TLRPCRedpacket.CL_messagesPayBillOverMedia && TextUtils.isEmpty(currentMessageObject.messageText)) {
            setMeasuredDimension(width, 0);
        } else {
            setMeasuredDimension(width, textHeight + AndroidUtilities.dp(20 + (currentMessageObject != null && currentMessageObject.type == 11 ? 70 : 0)));
        }
    }

    private void buildLayout() {
        CharSequence text;
        if (currentMessageObject != null) {
            if (currentMessageObject.messageOwner != null && currentMessageObject.messageOwner.media != null && currentMessageObject.messageOwner.media.ttl_seconds != 0) {
                if (currentMessageObject.messageOwner.media.photo instanceof TLRPC.TL_photoEmpty) {
                    text = LocaleController.getString("AttachPhotoExpired", R.string.AttachPhotoExpired);
                } else if (currentMessageObject.messageOwner.media.document instanceof TLRPC.TL_documentEmpty) {
                    text = LocaleController.getString("AttachVideoExpired", R.string.AttachVideoExpired);
                } else {
                    text = currentMessageObject.messageText;
                }
            } else {
                text = currentMessageObject.messageText;
            }
        } else {
            text = customText;
        }
        createLayout(text, previousWidth);
        if (currentMessageObject != null && currentMessageObject.type == 11) {
            imageReceiver.setImageCoords((previousWidth - AndroidUtilities.dp(64)) / 2, textHeight + AndroidUtilities.dp(15), AndroidUtilities.dp(64), AndroidUtilities.dp(64));
        }

    }

    public int getCustomDate() {
        return customDate;
    }

    private int findMaxWidthAroundLine(int line) {
        int width = (int) Math.ceil(textLayout.getLineWidth(line));
        int count = textLayout.getLineCount();
        for (int a = line + 1; a < count; a++) {
            int w = (int) Math.ceil(textLayout.getLineWidth(a));
            if (Math.abs(w - width) < AndroidUtilities.dp(10)) {
                width = Math.max(w, width);
            } else {
                break;
            }
        }
        for (int a = line - 1; a >= 0; a--) {
            int w = (int) Math.ceil(textLayout.getLineWidth(a));
            if (Math.abs(w - width) < AndroidUtilities.dp(10)) {
                width = Math.max(w, width);
            } else {
                break;
            }
        }
        return width;
    }


    @Override
    protected void onDraw(Canvas canvas) {
        if (currentMessageObject != null) {
            if (currentMessageObject.type == 11) {
                imageReceiver.draw(canvas);
            }
        }

        if (textLayout != null) {
            final int count = textLayout.getLineCount();
            int previousLineBottom = 0;
            int finalWidth = AndroidUtilities.dp(50);
            int finalHeight = AndroidUtilities.dp(6);
            int finalX = 0;
            int finalY = AndroidUtilities.dp(8);
            for (int a = 0; a < count; a++) {
                int width = findMaxWidthAroundLine(a);
                if (width > finalWidth) {
                    finalWidth = width;
                }

                int lineBottom = textLayout.getLineBottom(a);
                int height = lineBottom - previousLineBottom;
                finalHeight += height;
                previousLineBottom = lineBottom;
            }

            finalWidth += AndroidUtilities.dp(11);
            finalX = (getMeasuredWidth() - finalWidth) / 2;
            RectF rectF = new RectF(finalX, finalY, finalX + finalWidth, finalHeight + finalY);
            canvas.drawRoundRect(rectF, AndroidUtilities.dp(5f), AndroidUtilities.dp(5f), Theme.chat_actionBackgroundPaint2);
            canvas.save();
            canvas.translate(textXLeft, textY);

            if (currentMessageObject != null && currentMessageObject.messageOwner != null && currentMessageObject.messageOwner.action != null && currentMessageObject.messageOwner.action instanceof TLRPCRedpacket.CL_messagesActionReceivedRpkTransfer) {
                Theme.chat_actionTextPaint.setColor(Theme.getColor(Theme.key_chat_redpacketServiceText));
                Theme.chat_actionTextPaint.linkColor = Theme.getColor(Theme.key_chat_redpacketServiceText);
            } else {
                Theme.chat_actionTextPaint.setColor(Theme.getColor(Theme.key_chat_serviceText));
                Theme.chat_actionTextPaint.linkColor = Theme.getColor(Theme.key_chat_serviceLink);
            }

            textLayout.draw(canvas);
            canvas.restore();
        }
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (TextUtils.isEmpty(customText) && currentMessageObject == null) {
            return;
        }
        info.setText(!TextUtils.isEmpty(customText) ? customText : currentMessageObject.messageText);
        info.setEnabled(true);
    }
}
