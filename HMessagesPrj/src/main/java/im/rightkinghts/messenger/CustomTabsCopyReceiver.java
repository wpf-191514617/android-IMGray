package im.rightkinghts.messenger;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.toast.ToastUtils;

public class CustomTabsCopyReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String url = intent.getDataString();
        if (url != null) {
            AndroidUtilities.addToClipboard(url);
            ToastUtils.show(R.string.LinkCopied);
        }
    }
}
