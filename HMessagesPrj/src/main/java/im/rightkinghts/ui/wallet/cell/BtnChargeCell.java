package im.rightkinghts.ui.wallet.cell;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.blankj.utilcode.util.ColorUtils;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.hviews.MryFrameLayout;

public class BtnChargeCell extends FrameLayout {

    private TextView tvAmount;
    private ImageView ivCheck;
    private MryFrameLayout container;


    public BtnChargeCell(Context context) {
        this(context, null);
    }

    public BtnChargeCell(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BtnChargeCell(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {

        // setBorderColor(ColorUtils.getColor(R.color.cell_stroke_color));
        // setBorderWidth(AndroidUtilities.dp(0.5f));

        View view = inflate(context, R.layout.cell_btn_charge_layout, this);
        container = view.findViewById(R.id.container);
        tvAmount = view.findViewById(R.id.tvAmount);
        ivCheck = view.findViewById(R.id.ivCheck);

        container.setRadius(AndroidUtilities.dp(8));


        ivCheck.setVisibility(GONE);
    }

    public void setChecked(boolean checked) {
        if (checked) {
            ivCheck.setVisibility(VISIBLE);
            tvAmount.setTypeface(Typeface.DEFAULT_BOLD);
            tvAmount.setTextColor(ColorUtils.getColor(R.color.text_blue_color));

            // setBorderColor(ColorUtils.getColor(R.color.cell_stroke_blue_color));
            // setBorderWidth(AndroidUtilities.dp(1));
            container.setBackground(Theme.getRoundRectSelectorDrawable(0, ColorUtils.getColor(R.color.bg_btn_light_blue_color)));

        } else {
            ivCheck.setVisibility(GONE);
            tvAmount.setTypeface(Typeface.DEFAULT);
            tvAmount.setTextColor(ColorUtils.getColor(R.color.text_descriptive_color));

            // setBorderColor(ColorUtils.getColor(R.color.cell_stroke_color));
            // setBorderWidth(AndroidUtilities.dp(0.5f));
            container.setBackground(Theme.getRoundRectSelectorDrawable(0, ColorUtils.getColor(R.color.window_background_gray)));
        }
    }

    public void setText(String text) {
        tvAmount.setText(text);
    }


}
