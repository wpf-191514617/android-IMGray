package im.rightkinghts.ui.wallet.cell;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;

public class BankCardSelectCell extends FrameLayout {


    public BankCardSelectCell(Context context) {
        this(context, null);
    }

    public BankCardSelectCell(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BankCardSelectCell(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    ImageView ivSelect;
    TextView tvName;

    private void init(Context context) {
        View view = inflate(context, R.layout.item_bank_card_select_layout, this);

        ConstraintLayout clickView = view.findViewById(R.id.clickView);
        ivSelect = view.findViewById(R.id.ivSelect);
        tvName = view.findViewById(R.id.tvName);

        clickView.setBackground(Theme.getSelectorDrawable(false));

    }

    public void setText(String name, boolean checked) {
        tvName.setText(name);
        ivSelect.setVisibility(checked ? VISIBLE : GONE);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(70), MeasureSpec.EXACTLY));
    }
}
