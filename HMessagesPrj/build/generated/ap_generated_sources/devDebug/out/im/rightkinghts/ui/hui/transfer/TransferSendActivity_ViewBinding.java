// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.transfer;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.BackupImageView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class TransferSendActivity_ViewBinding implements Unbinder {
  private TransferSendActivity target;

  @UiThread
  public TransferSendActivity_ViewBinding(TransferSendActivity target, View source) {
    this.target = target;

    target.bivTransferAvatar = Utils.findRequiredViewAsType(source, R.id.bivTransferAvatar, "field 'bivTransferAvatar'", BackupImageView.class);
    target.tvTransferName = Utils.findRequiredViewAsType(source, R.id.tvTransferName, "field 'tvTransferName'", TextView.class);
    target.tvPromtText = Utils.findRequiredViewAsType(source, R.id.tvPromtText, "field 'tvPromtText'", TextView.class);
    target.etTransferAmountView = Utils.findRequiredViewAsType(source, R.id.etTransferAmountView, "field 'etTransferAmountView'", EditText.class);
    target.tvTransferHintView = Utils.findRequiredViewAsType(source, R.id.tvTransferHintView, "field 'tvTransferHintView'", TextView.class);
    target.tvHongbaoUnit = Utils.findRequiredViewAsType(source, R.id.tvHongbaoUnit, "field 'tvHongbaoUnit'", TextView.class);
    target.etTransferText = Utils.findRequiredViewAsType(source, R.id.etTransferText, "field 'etTransferText'", EditText.class);
    target.btnSendTransferView = Utils.findRequiredViewAsType(source, R.id.btnSendTransferView, "field 'btnSendTransferView'", Button.class);
    target.tvTransferHintText = Utils.findRequiredViewAsType(source, R.id.tvTransferHintText, "field 'tvTransferHintText'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    TransferSendActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.bivTransferAvatar = null;
    target.tvTransferName = null;
    target.tvPromtText = null;
    target.etTransferAmountView = null;
    target.tvTransferHintView = null;
    target.tvHongbaoUnit = null;
    target.etTransferText = null;
    target.btnSendTransferView = null;
    target.tvTransferHintText = null;
  }
}
