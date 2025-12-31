package im.rightkinghts.ui.components;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.widget.TextView;

import androidx.annotation.Nullable;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

public class ColorTextView extends TextView {
    public ColorTextView(Context context) {
        super(context);
    }

    public ColorTextView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setCustomTextColor(context, attrs);
    }

    public ColorTextView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setCustomTextColor(context, attrs);
    }

    private void setCustomTextColor(Context context, AttributeSet attrs){
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ColorTextView);
        int indexCount = a.getIndexCount();
        String strType = "";
        String strKey = "";
        for (int i = 0; i < indexCount; i++) {
            int attr = a.getIndex(i);
            switch (attr) {
                case R.styleable.ColorTextView_textviewType:
                    strType = a.getString(attr);
                    break;
                case R.styleable.ColorTextView_stringkey:
                    strKey = a.getString(attr);
                    break;
            }
        }
        if(strType.equals("title"))
            setTextColor(Theme.getColor(Theme.key_graySectionText));
        else if(strType.equals("label"))
            setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        else if(strType.equals("value"))
            setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));

        if(!"".equals(strKey)){
            setText(LocaleController.getString(strKey, getResources().getIdentifier(strKey, "string", context.getPackageName())));
        }
        a.recycle();
    }

}
