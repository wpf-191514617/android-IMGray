package im.rightkinghts.ui.hui.adapter.pageAdapter;

import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import java.util.WeakHashMap;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.ui.actionbar.Theme;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/12/3 10:22
 * last-modify-date:  2019/12/3 10:22
 * description: RecyclerView 的一般方法holder
 * 如果没有方法，可以自行添加
 */
public class PageHolder<H extends PageHolder> extends RecyclerView.ViewHolder {

    private WeakHashMap<Object, View> mViewMap;

    public PageHolder(@NonNull View itemView) {
        this(itemView, Theme.key_windowBackgroundWhite);
    }

    public PageHolder(@NonNull View itemView, String backgroundThemeKey) {
        this(itemView, backgroundThemeKey == null ? 0 : Theme.getColor(backgroundThemeKey));
    }

    public PageHolder(@NonNull View itemView, int backgroundColor) {
        super(itemView);
        if (backgroundColor != 0) {
            itemView.setBackgroundColor(backgroundColor);
        }
    }

    private WeakHashMap<Object, View> getViewMap() {
        if (mViewMap == null) {
            mViewMap = new WeakHashMap<>();
        }
        return mViewMap;
    }

    public <V extends View> V getView(int viewId) {
        View v = getViewMap().get(viewId);
        if (v == null) {
            v = itemView.findViewById(viewId);
            getViewMap().put(viewId, v);
        }
        return v != null ? (V) v : null;
    }

    public H setText(int viewId, @StringRes int textResId) {
        return setText(viewId, LocaleController.getString(textResId + "", textResId));
    }

    public H setText(View textView, @StringRes int textResId) {
        return setText(textView, LocaleController.getString(textResId + "", textResId));
    }

    public H setText(int viewId, CharSequence text) {
        return setText(getView(viewId), text);
    }

    public H setText(View textView, CharSequence text) {
        if (text != null && !"null".equals(text + "")) {
            if (textView instanceof TextView) {
                ((TextView) textView).setText(text);
            }
        }
        return (H) this;
    }

    public H setHint(int viewId, @StringRes int textResId) {
        return setHint(viewId, LocaleController.getString(textResId + "", textResId));
    }

    public H setHint(View textView, @StringRes int textResId) {
        return setHint(textView, LocaleController.getString(textResId + "", textResId));
    }

    public H setHint(int viewId, CharSequence text) {
        return setHint(getView(viewId), text);
    }

    public H setHint(View textView, CharSequence text) {
        if (text != null && !"null".equals(text + "")) {
            if (textView instanceof TextView) {
                ((TextView) textView).setHint(text);
            }
        }
        return (H) this;
    }

    public H setTextColorThemeGray(int viewId) {
        return setTextColorThemeGray(getView(viewId));
    }

    public H setTextColorThemeGray(View textView) {
        return setTextColor(textView, Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
    }

    public H setTextColorThemeBlack(int viewId) {
        return setTextColorThemeBlack(getView(viewId));
    }

    public H setTextColorThemeBlack(View textView) {
        return setTextColor(textView, Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
    }

    public H setTextColorThemeHint(int viewId) {
        return setTextColorThemeHint(getView(viewId));
    }

    public H setTextColorThemeHint(View textView) {
        return setTextColor(textView, Theme.getColor(Theme.key_dialogTextHint));
    }

    public H setTextColorThemePrimary(int viewId) {
        return setTextColorThemePrimary(getView(viewId));
    }

    public H setTextColorThemePrimary(View textView) {
        return setTextColor(textView, Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
    }

    public H setTextColorThemeLink(int viewId) {
        return setTextColorThemeLink(getView(viewId));
    }

    public H setTextColorThemeLink(View textView) {
        return setTextColor(textView, Theme.getColor(Theme.key_windowBackgroundWhiteLinkText));
    }

    public H setTextColor(int viewId, String themeColorKey) {
        return setTextColor(viewId, Theme.getColor(themeColorKey));
    }

    public H setTextColor(View textView, String themeColorKey) {
        return setTextColor(textView, Theme.getColor(themeColorKey));
    }

    public H setTextColor(int viewId, @ColorInt int color) {
        return setTextColor(getView(viewId), color);
    }

    public H setTextColor(View textView, @ColorInt int color) {
        if (textView instanceof TextView) {
            ((TextView) textView).setTextColor(color);
        }
        return (H) this;
    }

    public H setTextSize(int viewId, int textSize) {
        return setTextSize(viewId, TypedValue.COMPLEX_UNIT_SP, textSize);
    }

    public H setTextSize(View textView, int textSize) {
        return setTextSize(textView, TypedValue.COMPLEX_UNIT_SP, textSize);
    }

    public H setTextSize(int viewId, int unit, int textSize) {
        return setTextSize(getView(viewId), unit, textSize);
    }

    public H setTextSize(View textView, int unit, int textSize) {
        if (textView instanceof TextView) {
            ((TextView) textView).setTextSize(unit, textSize);
        }
        return (H) this;
    }

    public H setTextBold(int viewId) {
        return setTextBold(getView(viewId));
    }

    public H setTextBold(View textView) {
        return setTextTypeface(textView, AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
    }

    public H setTextItalic(int viewId) {
        return setTextItalic(getView(viewId));
    }

    public H setTextItalic(View textView) {
        return setTextTypeface(textView, AndroidUtilities.getTypeface("fonts/ritalic.ttf"));
    }

    public H setTextTypeface(int viewId, Typeface typeface) {
        return setTextTypeface(getView(viewId), typeface, -1);
    }

    public H setTextTypeface(View textView, Typeface typeface) {
        return setTextTypeface(textView, typeface, -1);
    }

    public H setTextTypeface(int viewId, Typeface typeface, int typefaceStyle) {
        return setTextTypeface(getView(viewId), typeface, typefaceStyle);
    }

    public H setTextTypeface(View textView, Typeface typeface, int typefaceStyle) {
        if (textView instanceof TextView) {
            if (typefaceStyle != -1) {
                ((TextView) textView).setTypeface(typeface, typefaceStyle);
            } else {
                ((TextView) textView).setTypeface(typeface);
            }
        }
        return (H) this;
    }

    public H setImageColorFilter(int viewId, String colorKey) {
        return setImageColorFilter(getView(viewId), colorKey);
    }

    public H setImageColorFilter(View view, String colorKey) {
        return setImageColorFilter(view, colorKey, PorterDuff.Mode.MULTIPLY);
    }

    public H setImageColorFilter(int viewId, int color) {
        return setImageColorFilter(getView(viewId), color);
    }

    public H setImageColorFilter(View view, int color) {
        return setImageColorFilter(view, color, PorterDuff.Mode.MULTIPLY);
    }

    public H setImageColorFilter(int viewId, int color, PorterDuff.Mode mode) {
        return setImageColorFilter(getView(viewId), color, mode);
    }

    public H setImageColorFilter(int viewId, String colorKey, PorterDuff.Mode mode) {
        return setImageColorFilter(getView(viewId), colorKey, mode);
    }

    public H setImageColorFilter(View view, String colorKey, PorterDuff.Mode mode) {
        return setImageColorFilter(view, Theme.getColor(colorKey), mode);
    }

    public H setImageColorFilter(View imageView, int color, PorterDuff.Mode mode) {
        if (imageView instanceof ImageView) {
            ((ImageView) imageView).setColorFilter(color, mode);
        }
        return (H) this;
    }

    public H setImageResId(int viewId, @DrawableRes int imageResId) {
        return setImageResId(getView(viewId), imageResId);
    }

    public H setImageResId(View imageView, @DrawableRes int imageResId) {
        if (imageView instanceof ImageView) {
            ((ImageView) imageView).setImageResource(imageResId);
        }
        return (H) this;
    }

    public H setImageDrawable(int viewId, Drawable iamgeDrawable) {
        return setImageDrawable(getView(viewId), iamgeDrawable);
    }

    public H setImageDrawable(View imageView, Drawable iamgeDrawable) {
        if (iamgeDrawable != null) {
            if (imageView instanceof ImageView) {
                ((ImageView) imageView).setImageDrawable(iamgeDrawable);
            }
        }
        return (H) this;
    }

    public H setGone(int viewId, boolean gone) {
        return setGone(getView(viewId), gone);
    }

    public H setGone(View view, boolean gone) {
        if (view != null) {
            if (gone && view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
            } else if (!gone && view.getVisibility() != View.VISIBLE) {
                view.setVisibility(View.VISIBLE);
            }
        }
        return (H) this;
    }

    public H setInVisible(int viewId, boolean inVisible) {
        return setInVisible(getView(viewId), inVisible);
    }

    public H setInVisible(View view, boolean inVisible) {
        if (view != null) {
            if (inVisible && view.getVisibility() != View.INVISIBLE) {
                view.setVisibility(View.INVISIBLE);
            } else if (!inVisible && (view.getVisibility() != View.VISIBLE || view.getVisibility() != View.GONE)) {
                view.setVisibility(View.VISIBLE);
            }
        }
        return (H) this;
    }

    public H setBackgroundPrimaryColor(int viewId) {
        return setBackgroundPrimaryColor(getView(viewId));
    }

    public H setBackgroundPrimaryColor(View view) {
        return setBackgroundColor(view, Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
    }

    public H setBackgroundWindowColor(int viewId) {
        return setBackgroundWindowColor(getView(viewId));
    }

    public H setBackgroundWindowColor(View view) {
        return setBackgroundColor(view, Theme.getColor(Theme.key_windowBackgroundWhite));
    }

    public H setBackgroundWindowGrayColor(int viewId) {
        return setBackgroundWindowGrayColor(getView(viewId));
    }

    public H setBackgroundWindowGrayColor(View view) {
        return setBackgroundColor(view, Theme.getColor(Theme.key_windowBackgroundGray));
    }

    public H setBackgroundColor(int viewId, String themeColorKey) {
        return setBackgroundColor(viewId, Theme.getColor(themeColorKey));
    }

    public H setBackgroundColor(int viewId, @ColorInt int colorResId) {
        return setBackgroundColor(getView(viewId), colorResId);
    }

    public H setBackgroundColor(View view, String themeColorKey) {
        return setBackgroundColor(view, Theme.getColor(themeColorKey));
    }

    public H setBackgroundColor(View view, @ColorInt int colorResId) {
        if (view != null) {
            view.setBackgroundColor(colorResId);
        }
        return (H) this;
    }

    public H setBackgroundDrawable(int viewId, Drawable background) {
        return setBackgroundDrawable(getView(viewId), background);
    }

    public H setBackgroundDrawable(View view, Drawable background) {
        if (view != null) {
            view.setBackground(background);
        }
        return (H) this;
    }

    public H setOnClickListener(int viewId, View.OnClickListener onClickListener) {
        return setOnClickListener(getView(viewId), onClickListener);
    }

    public H setOnClickListener(View view, View.OnClickListener onClickListener) {
        if (view != null) {
            view.setOnClickListener(onClickListener);
        }
        return (H) this;
    }
}
