package im.rightkinghts.ui.hui.friendscircle_v1.view.edittext;

import android.content.Context;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import android.widget.EditText;

/**
 * 出处：https://blog.csdn.net/weixin_30591551/article/details/97419057
 * 解决部分机型监听删除按钮监听不到的问题
 */
public class KeyDelEditText extends EditText {

    private OnKeyListener mKeyListener;

    public KeyDelEditText(Context context) {
        super(context);
    }

    public KeyDelEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public KeyDelEditText(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    public void setOnKeyListener(OnKeyListener l) {
        mKeyListener = l;
        super.setOnKeyListener(l);
    }

    @Override
    public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
        InputConnection inputConnection = super.onCreateInputConnection(outAttrs);
        if (inputConnection == null)
        {
            return null;
        }
        return new InnerInputConnection(inputConnection, true);
    }

    private class InnerInputConnection extends InputConnectionWrapper {

        public InnerInputConnection(InputConnection target, boolean mutable) {
            super(target, mutable);
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            boolean ret = false;
            if (beforeLength == 1 && afterLength == 0 && mKeyListener != null) {
                ret = mKeyListener.onKey(KeyDelEditText.this, KeyEvent.KEYCODE_DEL, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL));
            }
            return ret || super.deleteSurroundingText(beforeLength, afterLength);
        }
    }

}