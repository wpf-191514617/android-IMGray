package im.rightkinghts.ui.components;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;


public class TextCell extends FrameLayout {

    private LinearLayout container;
    private TextView titleText;
    private TextView valueText;

    private ImageView imageView;
    private ImageView imageValue;

    private View divider;


    public TextCell(Context context) {
        this(context, null);
    }

    public TextCell(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TextCell(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = inflate(context, R.layout.cell_text_layout, this);
        container = view.findViewById(R.id.container);
        titleText = view.findViewById(R.id.titleText);
        valueText = view.findViewById(R.id.valueText);
        imageView = view.findViewById(R.id.ivIcon);
        imageValue = view.findViewById(R.id.ivArrow);
        divider = view.findViewById(R.id.divider);

        titleText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        titleText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);

        titleText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        valueText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        imageView.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText), PorterDuff.Mode.MULTIPLY));
        imageValue.setColorFilter(new PorterDuffColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2), PorterDuff.Mode.MULTIPLY));
    }

    public void clearColorFilter() {
        imageView.setColorFilter(null);
    }

    public void setImageColorFilter(int color) {
        imageView.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.MULTIPLY));
    }


    public void setTitleSize(int size) {
        titleText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);

    }

    public void setTitleColor(int color) {
        titleText.setTextColor(color);
    }


    public void setText(String text, boolean div) {
        if (valueText != null) {
            valueText.setVisibility(GONE);
        }
        setData(0, text, 0, div);
    }

    public void setTypeface(Typeface tf) {
        titleText.setTypeface(tf);
    }


    public void setText(String text,  String value,boolean div) {
        setData(0, text, value, 0, div);
    }

    public void setText(String text,  boolean arrow, boolean div) {
        setData(0, text, "", arrow ? R.mipmap.icon_arrow_right : 0, div);
    }

    public void setText(int icon, String text,  boolean arrow, boolean div) {
        setData(icon, text, "", arrow ? R.mipmap.icon_arrow_right : 0, div);
    }

    public void setText(String text,  String value, boolean arrow, boolean div) {
        setData(0, text, value, arrow ? R.mipmap.icon_arrow_right : 0, div);
    }

    public void setData(int lId, String title, int rId, boolean divider) {
        setData(lId, title, "", rId, divider);
    }


    public void setBold(boolean bold) {
        titleText.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }


    public void setData(int lId, String title, String value, int rId, boolean divider) {
        if (lId > 0) {
            imageView.setVisibility(VISIBLE);
            imageView.setImageResource(lId);
        } else {
            imageView.setVisibility(GONE);
        }

        if (rId > 0) {
            imageValue.setVisibility(VISIBLE);
            imageValue.setImageResource(rId);
        } else {
            imageValue.setVisibility(GONE);
        }

        if (title != null) {
            titleText.setText(title);
        }
        if (value != null) {
            valueText.setText(value);
        }
        this.divider.setVisibility(divider ? VISIBLE : GONE);
    }


    public void setData(String title,  Drawable rd, boolean divider) {
        imageView.setVisibility(GONE);
        valueText.setVisibility(GONE);

        if (rd != null) {
            imageValue.setVisibility(VISIBLE);
            imageValue.setImageDrawable(rd);
        } else {
            imageValue.setVisibility(GONE);
        }

        if (title != null) {
            titleText.setText(title);
        }
        this.divider.setVisibility(divider ? VISIBLE : GONE);
    }

    public void setContainerBackground(Drawable drawable) {
        container.setBackground(drawable);
    }

    public void setContainerBackground(int res) {
        container.setBackgroundResource(res);
    }

    public boolean isContainerEnabled(){
        return container.isEnabled();
    }



    public void setEnabled(boolean value, ArrayList<Animator> animators) {
        setContainerEnabled(value);
        if (animators != null) {
            animators.add(ObjectAnimator.ofFloat(titleText, "alpha", value ? 1.0f : 0.5f));
            if (valueText.getVisibility() == VISIBLE) {
                animators.add(ObjectAnimator.ofFloat(valueText, "alpha", value ? 1.0f : 0.5f));
            }
            if (imageValue.getVisibility() == VISIBLE) {
                animators.add(ObjectAnimator.ofFloat(imageValue, "alpha", value ? 1.0f : 0.5f));
            }
        } else {
            titleText.setAlpha(value ? 1.0f : 0.5f);
            if (valueText.getVisibility() == VISIBLE) {
                valueText.setAlpha(value ? 1.0f : 0.5f);
            }
            if (imageValue.getVisibility() == VISIBLE) {
                imageValue.setAlpha(value ? 1.0f : 0.5f);
            }
        }
    }


    public void setContainerEnabled(boolean value) {
        container.setEnabled(value);
        titleText.setAlpha(value ? 1.0f : 0.5f);
        if (valueText.getVisibility() == VISIBLE) {
            valueText.setAlpha(value  ? 1.0f : 0.5f);
        }
        if (imageValue.getVisibility() == VISIBLE) {
            imageValue.setAlpha(value ? 1.0f : 0.5f);
        }
    }

}
