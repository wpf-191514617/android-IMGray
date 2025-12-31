package im.rightkinghts.ui.dialogs;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

import com.bigkoo.pickerview.configure.PickerOptions;
import com.bigkoo.pickerview.listener.CustomListener;
import com.bigkoo.pickerview.listener.OnTimeSelectChangeListener;
import com.bigkoo.pickerview.listener.OnTimeSelectListener;
import com.bigkoo.pickerview.view.TimePickerView;
import com.contrarywind.view.WheelView;

import java.util.Calendar;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2020/4/26 13:57
 * @last-modify-date: 2020/4/26 13:57
 * @description:
 */
public class TimeWheelPickerDialog extends BottomSheet {

    private PickerOptions mPickerOptions;

    public TimeWheelPickerDialog(@NonNull Context context, PickerOptions mPickerOptions, int backgroundType) {
        super(context, R.style.TransparentDialog);
        this.mPickerOptions = mPickerOptions;
        init(context, false, backgroundType);
    }

    @Override
    protected void init(Context context, boolean needFocus, int backgroundType) {
        super.init(context, needFocus, backgroundType);
        setApplyTopPadding(false);
        TimePickerView mTimePickerView = new TimePickerView(mPickerOptions) {
            @Override
            public void dismiss() {
                TimeWheelPickerDialog.this.dismiss();
            }
        };
        View customView = mTimePickerView.getDialogContainerLayout();
        customView.findViewById(R.id.rv_topbar).setLayoutParams(LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 60));
        customView.findViewById(R.id.timepicker).setLayoutParams(LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 230));
        setCustomView(mTimePickerView.getDialogContainerLayout());
    }

    @Override
    protected boolean canDismissWithSwipe() {
        return false;
    }

    public static Builder getDefaultBuilder(Activity context, OnTimeSelectListener listener) {
        Builder builder = new Builder(context, listener);
        Calendar startCal = Calendar.getInstance();
        startCal.set(1970, 0, 1);
        builder.setLabel("", "", "", "", "", "") //设置空字符串以隐藏单位提示   hide label
                .setBgColor(0)
                .setCancelText(LocaleController.getString(R.string.Cancel))
                .setCancelColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3))
                .setSubCalSize(16)
                .setTitleBgColor(0)
                .setSubmitText(LocaleController.getString(R.string.OK))
                .setSubmitColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText))
                .setDividerColor(Theme.getColor(Theme.key_divider))
                .setTextColorCenter(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                .setTextColorOut(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3))
                .setContentTextSize(16)
                .setOutSideColor(0)
                .setOutSideCancelable(false)
                .isDialog(false)
                .setRangDate(startCal, Calendar.getInstance())
                .setType(new boolean[]{true, true, true, false, false, false});
        builder.mPickerOptions.itemsVisibleCount = 5;
        builder.mPickerOptions.lineSpacingMultiplier = 3.5f;
        return builder;
    }

    public static class Builder {

        public PickerOptions mPickerOptions;

        //Required
        public Builder(Context context, OnTimeSelectListener listener) {
            mPickerOptions = new PickerOptions(PickerOptions.TYPE_PICKER_TIME);
            mPickerOptions.context = context;
            mPickerOptions.timeSelectListener = listener;
        }

        //Option
        public Builder setGravity(int gravity) {
            mPickerOptions.textGravity = gravity;
            return this;
        }

        public Builder addOnCancelClickListener(View.OnClickListener cancelListener) {
            mPickerOptions.cancelListener = cancelListener;
            return this;
        }

        /**
         * new boolean[]{true, true, true, false, false, false}
         * control the "year","month","day","hours","minutes","seconds " display or hide.
         * 分别控制“年”“月”“日”“时”“分”“秒”的显示或隐藏。
         *
         * @param type 布尔型数组，长度需要设置为6。
         * @return Builder
         */
        public Builder setType(boolean[] type) {
            mPickerOptions.type = type;
            return this;
        }

        public Builder setSubmitText(String textContentConfirm) {
            mPickerOptions.textContentConfirm = textContentConfirm;
            return this;
        }

        public Builder isDialog(boolean isDialog) {
            mPickerOptions.isDialog = isDialog;
            return this;
        }

        public Builder setCancelText(String textContentCancel) {
            mPickerOptions.textContentCancel = textContentCancel;
            return this;
        }

        public Builder setTitleText(String textContentTitle) {
            mPickerOptions.textContentTitle = textContentTitle;
            return this;
        }

        public Builder setSubmitColor(int textColorConfirm) {
            mPickerOptions.textColorConfirm = textColorConfirm;
            return this;
        }

        public Builder setCancelColor(int textColorCancel) {
            mPickerOptions.textColorCancel = textColorCancel;
            return this;
        }

        /**
         * ViewGroup 类型的容器
         *
         * @param decorView 选择器会被添加到此容器中
         * @return Builder
         */
        public Builder setDecorView(ViewGroup decorView) {
            mPickerOptions.decorView = decorView;
            return this;
        }

        public Builder setBgColor(int bgColorWheel) {
            mPickerOptions.bgColorWheel = bgColorWheel;
            return this;
        }

        public Builder setTitleBgColor(int bgColorTitle) {
            mPickerOptions.bgColorTitle = bgColorTitle;
            return this;
        }

        public Builder setTitleColor(int textColorTitle) {
            mPickerOptions.textColorTitle = textColorTitle;
            return this;
        }

        public Builder setSubCalSize(int textSizeSubmitCancel) {
            mPickerOptions.textSizeSubmitCancel = textSizeSubmitCancel;
            return this;
        }

        public Builder setTitleSize(int textSizeTitle) {
            mPickerOptions.textSizeTitle = textSizeTitle;
            return this;
        }

        public Builder setContentTextSize(int textSizeContent) {
            mPickerOptions.textSizeContent = textSizeContent;
            return this;
        }

        /**
         * 设置最大可见数目
         *
         * @param count suggest value: 3, 5, 7, 9
         */
        public Builder setItemVisibleCount(int count) {
            mPickerOptions.itemsVisibleCount = count;
            return this;
        }

        /**
         * 透明度是否渐变
         *
         * @param isAlphaGradient true of false
         */
        public Builder isAlphaGradient(boolean isAlphaGradient) {
            mPickerOptions.isAlphaGradient = isAlphaGradient;
            return this;
        }

        /**
         * 因为系统Calendar的月份是从0-11的,所以如果是调用Calendar的set方法来设置时间,月份的范围也要是从0-11
         *
         * @param date
         * @return Builder
         */
        public Builder setDate(Calendar date) {
            mPickerOptions.date = date;
            return this;
        }

        public Builder setLayoutRes(int res, CustomListener customListener) {
            mPickerOptions.layoutRes = res;
            mPickerOptions.customListener = customListener;
            return this;
        }


        /**
         * 设置起始时间
         * 因为系统Calendar的月份是从0-11的,所以如果是调用Calendar的set方法来设置时间,月份的范围也要是从0-11
         */

        public Builder setRangDate(Calendar startDate, Calendar endDate) {
            mPickerOptions.startDate = startDate;
            mPickerOptions.endDate = endDate;
            return this;
        }


        /**
         * 设置间距倍数,但是只能在1.0-4.0f之间
         *
         * @param lineSpacingMultiplier
         */
        public Builder setLineSpacingMultiplier(float lineSpacingMultiplier) {
            mPickerOptions.lineSpacingMultiplier = lineSpacingMultiplier;
            return this;
        }

        /**
         * 设置分割线的颜色
         *
         * @param dividerColor
         */

        public Builder setDividerColor(@ColorInt int dividerColor) {
            mPickerOptions.dividerColor = dividerColor;
            return this;
        }

        /**
         * 设置分割线的类型
         *
         * @param dividerType
         */
        public Builder setDividerType(WheelView.DividerType dividerType) {
            mPickerOptions.dividerType = dividerType;
            return this;
        }

        /**
         * {@link #setOutSideColor} instead.
         *
         * @param backgroundId color resId.
         */
        @Deprecated
        public Builder setBackgroundId(int backgroundId) {
            mPickerOptions.outSideColor = backgroundId;
            return this;
        }

        /**
         * 显示时的外部背景色颜色,默认是灰色
         *
         * @param outSideColor
         */
        public Builder setOutSideColor(@ColorInt int outSideColor) {
            mPickerOptions.outSideColor = outSideColor;
            return this;
        }

        /**
         * 设置分割线之间的文字的颜色
         *
         * @param textColorCenter
         */
        public Builder setTextColorCenter(@ColorInt int textColorCenter) {
            mPickerOptions.textColorCenter = textColorCenter;
            return this;
        }

        /**
         * 设置分割线以外文字的颜色
         *
         * @param textColorOut
         */
        public Builder setTextColorOut(@ColorInt int textColorOut) {
            mPickerOptions.textColorOut = textColorOut;
            return this;
        }

        public Builder isCyclic(boolean cyclic) {
            mPickerOptions.cyclic = cyclic;
            return this;
        }

        public Builder setOutSideCancelable(boolean cancelable) {
            mPickerOptions.cancelable = cancelable;
            return this;
        }

        public Builder setLunarCalendar(boolean lunarCalendar) {
            mPickerOptions.isLunarCalendar = lunarCalendar;
            return this;
        }


        public Builder setLabel(String label_year, String label_month, String label_day, String label_hours, String label_mins, String label_seconds) {
            mPickerOptions.label_year = label_year;
            mPickerOptions.label_month = label_month;
            mPickerOptions.label_day = label_day;
            mPickerOptions.label_hours = label_hours;
            mPickerOptions.label_minutes = label_mins;
            mPickerOptions.label_seconds = label_seconds;
            return this;
        }

        /**
         * 设置X轴倾斜角度[ -90 , 90°]
         *
         * @param x_offset_year    年
         * @param x_offset_month   月
         * @param x_offset_day     日
         * @param x_offset_hours   时
         * @param x_offset_minutes 分
         * @param x_offset_seconds 秒
         * @return
         */
        public Builder setTextXOffset(int x_offset_year, int x_offset_month, int x_offset_day,
                                      int x_offset_hours, int x_offset_minutes, int x_offset_seconds) {
            mPickerOptions.x_offset_year = x_offset_year;
            mPickerOptions.x_offset_month = x_offset_month;
            mPickerOptions.x_offset_day = x_offset_day;
            mPickerOptions.x_offset_hours = x_offset_hours;
            mPickerOptions.x_offset_minutes = x_offset_minutes;
            mPickerOptions.x_offset_seconds = x_offset_seconds;
            return this;
        }

        public Builder isCenterLabel(boolean isCenterLabel) {
            mPickerOptions.isCenterLabel = isCenterLabel;
            return this;
        }

        /**
         * @param listener 切换item项滚动停止时，实时回调监听。
         * @return
         */
        public Builder setTimeSelectChangeListener(OnTimeSelectChangeListener listener) {
            mPickerOptions.timeSelectChangeListener = listener;
            return this;
        }

        public TimeWheelPickerDialog build() {
            return build(1);
        }

        public TimeWheelPickerDialog build(int backgroundType) {
            mPickerOptions.isDialog = false;
            return new TimeWheelPickerDialog(mPickerOptions.context, mPickerOptions, backgroundType);
        }
    }


}
