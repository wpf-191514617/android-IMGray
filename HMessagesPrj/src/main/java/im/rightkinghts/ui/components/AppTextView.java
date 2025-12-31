package im.rightkinghts.ui.components;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.TextUtils;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;


public class AppTextView extends AppCompatTextView {


    public AppTextView(@NonNull Context context) {
        super(context);
    }

    public AppTextView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AppTextView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initAttrs(context, attrs, defStyleAttr);
    }

    private void initAttrs(Context context, AttributeSet attrs, int defStyleAttr) {
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.AppTextView, defStyleAttr, 0);

        int textColor = ta.getColor(R.styleable.AppTextView_textColorValue, -1);
        int textHintColor = ta.getColor(R.styleable.AppTextView_hintColorValue, -1);

        String autoTextKey = ta.getString(R.styleable.AppTextView_textKey);
        String autoHintKey = ta.getString(R.styleable.AppTextView_hintKey);
        ta.recycle();

        if (textColor != -1) {
            setTextColor(textColor);
        }
        if (textHintColor != -1) {
            setHintTextColor(textHintColor);
        }

        if (!TextUtils.isEmpty(autoTextKey)) {
            setText(LocaleController.getString(autoTextKey, getResources().getIdentifier(autoTextKey, "string", context.getPackageName())));
        }
        if (!TextUtils.isEmpty(autoHintKey)) {
            setHint(LocaleController.getString(autoHintKey, getResources().getIdentifier(autoHintKey, "string", context.getPackageName())));
        }
    }
}
