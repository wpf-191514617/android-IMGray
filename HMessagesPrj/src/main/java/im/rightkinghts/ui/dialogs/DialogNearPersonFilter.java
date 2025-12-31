package im.rightkinghts.ui.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import im.rightkinghts.messenger.R;

public class DialogNearPersonFilter extends Dialog {
    public DialogNearPersonFilter(@NonNull Activity context) {
        super(context, R.style.commondialog);
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_near_person_filter, null);  //通过LayoutInflater获取布局
        setContentView(view);  //设置view

        WindowManager m = context.getWindowManager();    //
        Display d = m.getDefaultDisplay(); // 获取屏幕宽、高	//
        Window window = getWindow();
        WindowManager.LayoutParams lp = window.getAttributes();
        window.setGravity(Gravity.BOTTOM);

        lp.width = (int) (d.getWidth());
        window.setAttributes(lp);
        setCancelable(true);
    }

    public DialogNearPersonFilter(@NonNull Context context, int themeResId) {
        super(context, themeResId);
    }

    protected DialogNearPersonFilter(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }
}
