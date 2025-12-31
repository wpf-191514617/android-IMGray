package im.rightkinghts.ui.hui.packet.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import im.rightkinghts.messenger.R;

public class LoadingDialog extends Dialog {

    public interface LoadingDialogDelegate{
        void onClick();
    }

    private Context mContext;
    private TextView tvLoadingView;
    private FrameLayout ffLoadingContainer;

    private LoadingDialogDelegate delegate;

    public void setDelegate(LoadingDialogDelegate delegate) {
        this.delegate = delegate;
    }


    public LoadingDialog(@NonNull Context context) {
        super(context);
        this.mContext = context;
        initLyouat(context);

        setCanceledOnTouchOutside(false);
        setCancelable(false);
    }

    private void initLyouat(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_loading_layout, null);
        setContentView(view);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable());
            WindowManager.LayoutParams params = window.getAttributes();
            params.gravity = Gravity.CENTER;
            window.setAttributes(params);

            tvLoadingView = window.findViewById(R.id.tv_loading_text);
            ffLoadingContainer = window.findViewById(R.id.ff_loading_dialog_container);
            ffLoadingContainer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (delegate != null) {
                        delegate.onClick();
                    }
                }
            });
        }
    }

    public void setLoadingText(CharSequence text){
        if (tvLoadingView != null) {
            tvLoadingView.setText(text);
        }
    }


}
