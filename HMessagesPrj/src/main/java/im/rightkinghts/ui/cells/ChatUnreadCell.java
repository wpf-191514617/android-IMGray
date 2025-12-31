package im.rightkinghts.ui.cells;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * 有多条未读消息时的提示
 */
public class ChatUnreadCell extends FrameLayout {

    private TextView textView;

    public ChatUnreadCell(Context context) {
        this(context, null);
    }

    public ChatUnreadCell(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ChatUnreadCell(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = View.inflate(context, R.layout.item_message_unread_layout, null);
        textView = view.findViewById(R.id.tv_msg_unread_text);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        textView.setTextColor(Theme.getColor(Theme.key_chat_unreadMessagesStartText));
        addView(view, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 20));
    }

    public void setText(String text) {
        textView.setText(text);
    }

    public TextView getTextView() {
        return textView;
    }
}
