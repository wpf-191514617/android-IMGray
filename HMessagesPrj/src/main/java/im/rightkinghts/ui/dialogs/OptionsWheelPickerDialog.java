package im.rightkinghts.ui.dialogs;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

import com.bigkoo.pickerview.configure.PickerOptions;
import com.bigkoo.pickerview.listener.CustomListener;
import com.bigkoo.pickerview.listener.OnOptionsSelectListener;
import com.bigkoo.pickerview.view.OptionsPickerView;
import com.contrarywind.view.WheelView;

import java.util.Calendar;
import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;

public class OptionsWheelPickerDialog<T> extends BottomSheet {

    private Builder<T> mBuilder;


    public OptionsWheelPickerDialog(@NonNull Context context, Builder<T> builder, int backgroundType) {
        super(context, R.style.TransparentDialog);
        this.mBuilder = builder;
        init(context, false, backgroundType);
    }


    @Override
    protected void init(Context context, boolean needFocus, int backgroundType) {
        super.init(context, needFocus, backgroundType);
        setApplyTopPadding(false);
        setApplyBottomPadding(false);
        setBackgroundColor(Theme.getColor(Theme.key_dialogBackgroundGray));
        OptionsPickerView<T> mTimePickerView = new OptionsPickerView<T>(mBuilder.mPickerOptions) {
            @Override
            public void dismiss() {
                OptionsWheelPickerDialog.this.dismiss();
            }
        };
        mTimePickerView.setPicker(mBuilder.options1Items, mBuilder.options2Items, mBuilder.options3Items);
        mTimePickerView.setSelectOptions(mBuilder.option1, mBuilder.option2, mBuilder.option3);
        View customView = mTimePickerView.getDialogContainerLayout();
        customView.findViewById(R.id.rv_topbar).setLayoutParams(LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 60));
        customView.findViewById(R.id.optionspicker).setLayoutParams(LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 200));
//        ImageView ivCenterBg = customView.findViewById(R.id.ivCenterBg);
//        ivCenterBg.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12), Theme.getColor(Theme.key_dialogBackground)));
        setCustomView(customView);
    }

    @Override
    protected boolean canDismissWithSwipe() {
        return false;
    }

    public static <T> Builder<T> getDefaultBuilder(Activity context, OnOptionsSelectListener listener) {
        Builder<T> builder = new Builder<>(context, listener);
        builder
                .setBgColor(0)
                .setSubCalSize(16)
                .setCancelColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3))
                .setCancelText(LocaleController.getString(R.string.Cancel))
                .setTitleBgColor(0)
                .setSubmitColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText))
                .setSubmitText(LocaleController.getString(R.string.Confirm))
                .setDividerColor(Theme.getColor(Theme.key_divider))
                .setTextColorCenter(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                .setTextColorOut(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3))
                .setContentTextSize(16)
                .setOutSideColor(0)
                .setOutSideCancelable(false)
                .isDialog(false);
        builder.mPickerOptions.itemsVisibleCount = 3;
        builder.mPickerOptions.lineSpacingMultiplier = 3.5f;
        return builder;
    }

    public static class Builder<T> {

        public PickerOptions mPickerOptions;
        private int option1;
        private int option2;
        private int option3;
        public List<T> options1Items;
        public List<List<T>> options2Items;
        public List<List<List<T>>> options3Items;

        //Required
        public Builder(Context context, OnOptionsSelectListener listener) {
            mPickerOptions = new PickerOptions(PickerOptions.TYPE_PICKER_OPTIONS);
            mPickerOptions.context = context;
            mPickerOptions.optionsSelectListener = listener;
        }

        //Option
        public OptionsWheelPickerDialog.Builder<T> setGravity(int gravity) {
            mPickerOptions.textGravity = gravity;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> addOnCancelClickListener(View.OnClickListener cancelListener) {
            mPickerOptions.cancelListener = cancelListener;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setSubmitText(String textContentConfirm) {
            mPickerOptions.textContentConfirm = textContentConfirm;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> isDialog(boolean isDialog) {
            mPickerOptions.isDialog = isDialog;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setCancelText(String textContentCancel) {
            mPickerOptions.textContentCancel = textContentCancel;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setTitleText(String textContentTitle) {
            mPickerOptions.textContentTitle = textContentTitle;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setSubmitColor(int textColorConfirm) {
            mPickerOptions.textColorConfirm = textColorConfirm;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setCancelColor(int textColorCancel) {
            mPickerOptions.textColorCancel = textColorCancel;
            return this;
        }

        /**
         * ViewGroup 类型的容器
         *
         * @param decorView 选择器会被添加到此容器中
         * @return Builder
         */
        public OptionsWheelPickerDialog.Builder<T> setDecorView(ViewGroup decorView) {
            mPickerOptions.decorView = decorView;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setBgColor(int bgColorWheel) {
            mPickerOptions.bgColorWheel = bgColorWheel;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setTitleBgColor(int bgColorTitle) {
            mPickerOptions.bgColorTitle = bgColorTitle;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setTitleColor(int textColorTitle) {
            mPickerOptions.textColorTitle = textColorTitle;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setSubCalSize(int textSizeSubmitCancel) {
            mPickerOptions.textSizeSubmitCancel = textSizeSubmitCancel;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setTitleSize(int textSizeTitle) {
            mPickerOptions.textSizeTitle = textSizeTitle;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setContentTextSize(int textSizeContent) {
            mPickerOptions.textSizeContent = textSizeContent;
            return this;
        }

        /**
         * 设置最大可见数目
         *
         * @param count suggest value: 3, 5, 7, 9
         */
        public OptionsWheelPickerDialog.Builder<T> setItemVisibleCount(int count) {
            mPickerOptions.itemsVisibleCount = count;
            return this;
        }

        /**
         * 透明度是否渐变
         *
         * @param isAlphaGradient true of false
         */
        public OptionsWheelPickerDialog.Builder<T> isAlphaGradient(boolean isAlphaGradient) {
            mPickerOptions.isAlphaGradient = isAlphaGradient;
            return this;
        }

        /**
         * 因为系统Calendar的月份是从0-11的,所以如果是调用Calendar的set方法来设置时间,月份的范围也要是从0-11
         *
         * @param date
         * @return Builder
         */
        public OptionsWheelPickerDialog.Builder<T> setDate(Calendar date) {
            mPickerOptions.date = date;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setLayoutRes(int res, CustomListener customListener) {
            mPickerOptions.layoutRes = res;
            mPickerOptions.customListener = customListener;
            return this;
        }

        /**
         * 设置间距倍数,但是只能在1.0-4.0f之间
         *
         * @param lineSpacingMultiplier
         */
        public OptionsWheelPickerDialog.Builder<T> setLineSpacingMultiplier(float lineSpacingMultiplier) {
            mPickerOptions.lineSpacingMultiplier = lineSpacingMultiplier;
            return this;
        }

        /**
         * 设置分割线的颜色
         *
         * @param dividerColor
         */

        public OptionsWheelPickerDialog.Builder<T> setDividerColor(@ColorInt int dividerColor) {
            mPickerOptions.dividerColor = dividerColor;
            return this;
        }

        /**
         * 设置分割线的类型
         *
         * @param dividerType
         */
        public OptionsWheelPickerDialog.Builder<T> setDividerType(WheelView.DividerType dividerType) {
            mPickerOptions.dividerType = dividerType;
            return this;
        }

        /**
         * {@link #setOutSideColor} instead.
         *
         * @param backgroundId color resId.
         */
        @Deprecated
        public OptionsWheelPickerDialog.Builder<T> setBackgroundId(int backgroundId) {
            mPickerOptions.outSideColor = backgroundId;
            return this;
        }

        /**
         * 显示时的外部背景色颜色,默认是灰色
         *
         * @param outSideColor
         */
        public OptionsWheelPickerDialog.Builder<T> setOutSideColor(@ColorInt int outSideColor) {
            mPickerOptions.outSideColor = outSideColor;
            return this;
        }

        /**
         * 设置分割线之间的文字的颜色
         *
         * @param textColorCenter
         */
        public OptionsWheelPickerDialog.Builder<T> setTextColorCenter(@ColorInt int textColorCenter) {
            mPickerOptions.textColorCenter = textColorCenter;
            return this;
        }

        /**
         * 设置分割线以外文字的颜色
         *
         * @param textColorOut
         */
        public OptionsWheelPickerDialog.Builder<T> setTextColorOut(@ColorInt int textColorOut) {
            mPickerOptions.textColorOut = textColorOut;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> isCyclic(boolean cyclic) {
            mPickerOptions.cyclic = cyclic;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setOutSideCancelable(boolean cancelable) {
            mPickerOptions.cancelable = cancelable;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setLunarCalendar(boolean lunarCalendar) {
            mPickerOptions.isLunarCalendar = lunarCalendar;
            return this;
        }


        public OptionsWheelPickerDialog.Builder<T> isCenterLabel(boolean isCenterLabel) {
            mPickerOptions.isCenterLabel = isCenterLabel;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setSelectOptions(int option1) {
            this.option1 = option1;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setSelectOptions(int option1, int option2) {
            this.option1 = option1;
            this.option2 = option2;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setSelectOptions(int option1, int option2, int option3) {
            this.option1 = option1;
            this.option2 = option2;
            this.option3 = option3;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setPicker(List<T> options1Items) {
            this.options1Items = options1Items;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setPicker(List<T> options1Items, List<List<T>> options2Items) {
            this.options1Items = options1Items;
            this.options2Items = options2Items;
            return this;
        }

        public OptionsWheelPickerDialog.Builder<T> setPicker(List<T> options1Items, List<List<T>> options2Items, List<List<List<T>>> options3Items) {
            this.options1Items = options1Items;
            this.options2Items = options2Items;
            this.options3Items = options3Items;
            return this;
        }

        public OptionsWheelPickerDialog<T> build() {
            return build(1);
        }

        public OptionsWheelPickerDialog<T> build(int backgroundType) {
            mPickerOptions.isDialog = false;
            return new OptionsWheelPickerDialog<>(mPickerOptions.context, this, backgroundType);
        }
    }
}
