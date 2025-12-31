package im.rightkinghts.ui.hcells;

import android.content.Context;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;

@SuppressWarnings("FieldCanBeLocal")
public class MyDialogsEmptyCell extends LinearLayout {

    @IntDef(flag = true, value = {
            EMPTY_GROUPS,
            EMPTY_CHANNELS,
            EMPTY_CONTACTS,
            EMPTY_CONTACTS_APPLY,
            EMPTY_SEARCH,
            EMPTY_COLLECT,
            EMTPY_BANK_BIND,
            EMPTY_HUB,
            EMTPY_CALLS,
            EMPTY_PAY_PASSWORD,
            EMPTY_BALANCE_DETAIL,
            EMPTY_NETWORK
    })
    @Retention(RetentionPolicy.SOURCE)
    private @interface EmptyEntry {
    }

    /**
     * 互换 DIALOG_GROUPS 和 DIALOG_CHANNELS 的值
     *
     *
     * @last-modify-date: 2020-04-07 16:20
     */
    private static final int EMPTY_GROUPS = 6;
    private static final int EMPTY_CHANNELS = 5;
    private static final int EMPTY_CONTACTS = 11;

    private static final int EMPTY_CONTACTS_APPLY = 31;
    private static final int EMPTY_SEARCH = 33;
    private static final int EMPTY_COLLECT = 34;
    private static final int EMTPY_BANK_BIND = 35;
    private static final int EMPTY_HUB = 36;
    private static final int EMTPY_CALLS = 37;
    private static final int EMPTY_PAY_PASSWORD = 38;
    private static final int EMPTY_BALANCE_DETAIL = 39;
    private static final int EMPTY_NETWORK = 40;


    private ImageView emptyImage;
    private TextView emptyText;

    public MyDialogsEmptyCell(Context context) {
        super(context);

        setGravity(Gravity.CENTER);
        setOrientation(VERTICAL);
        setOnTouchListener((v, event) -> true);

        emptyImage = new ImageView(context);
        emptyImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        emptyImage.setImageResource(R.mipmap.img_empty_default);
        addView(emptyImage, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));

        emptyText = new TextView(context);
        String help = LocaleController.getString("NoDialogsInCurrent", R.string.NoDialogsInCurrent);
        if (AndroidUtilities.isTablet() && !AndroidUtilities.isSmallTablet()) {
            help = help.replace('\n', ' ');
        }
        emptyText.setText(help);
        emptyText.setTextColor(Theme.getColor(Theme.key_chats_message));
        emptyText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        emptyText.setGravity(Gravity.CENTER);
        emptyText.setLineSpacing(AndroidUtilities.dp(2), 1);
        addView(emptyText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT, 52, 10, 52, 0));
    }

    public void setType(@EmptyEntry int value) {
        String text = "";
        int resId = 0;
        switch (value) {
            case EMPTY_GROUPS:
                text = LocaleController.getString("NoJoinGroup", R.string.NoJoinGroup);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_CHANNELS:
                text = LocaleController.getString("NoFocusChannel", R.string.NoFocusChannel);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_CONTACTS:
                text = LocaleController.getString("NoChatsContactsHelp", R.string.NoChatsContactsHelp);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_CONTACTS_APPLY:
                text = LocaleController.getString("NoContactsApplies", R.string.NoContactsApplies);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_SEARCH:
                text = LocaleController.getString("NoResultsTryAgain", R.string.NoResultsTryAgain);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_COLLECT:
                text = LocaleController.getString("NoPrivateCollect", R.string.NoPrivateCollect);
                resId = R.mipmap.img_empty_default;
                break;
            case EMTPY_BANK_BIND:
                text = LocaleController.getString("GoToBindBankCard", R.string.GoToBindBankCard);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_HUB:
                text = LocaleController.getString("NoHubMessages", R.string.NoHubMessages);
                resId = R.mipmap.img_empty_default;
                break;
            case EMTPY_CALLS:
                text = LocaleController.getString("NoCallRecords", R.string.NoCallRecords);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_PAY_PASSWORD:
                text = LocaleController.getString("ThisFunNeedPayPassword", R.string.ThisFunNeedPayPassword);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_BALANCE_DETAIL:
                text = LocaleController.getString("NoDetailOfBalance", R.string.NoDetailOfBalance);
                resId = R.mipmap.img_empty_default;
                break;
            case EMPTY_NETWORK:
                text = LocaleController.getString("NetLinkError", R.string.NetLinkError);
                resId = R.mipmap.img_empty_default;
                break;
        }

        emptyImage.setImageResource(resId);
        emptyText.setText(text);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int totalHeight = MeasureSpec.getSize(heightMeasureSpec);
        if (totalHeight == 0) {
            totalHeight = AndroidUtilities.displaySize.y - ActionBar.getCurrentActionBarHeight() - (Build.VERSION.SDK_INT >= 21 ? AndroidUtilities.statusBarHeight : 0);
        }
        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(totalHeight, MeasureSpec.EXACTLY));
    }
}
