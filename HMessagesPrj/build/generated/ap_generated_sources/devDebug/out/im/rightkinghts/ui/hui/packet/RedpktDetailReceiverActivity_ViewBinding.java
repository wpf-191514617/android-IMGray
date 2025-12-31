// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.packet;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.BackupImageView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class RedpktDetailReceiverActivity_ViewBinding implements Unbinder {
  private RedpktDetailReceiverActivity target;

  @UiThread
  public RedpktDetailReceiverActivity_ViewBinding(RedpktDetailReceiverActivity target,
      View source) {
    this.target = target;

    target.bivRpkAvatar = Utils.findRequiredViewAsType(source, R.id.biv_rpk_avatar, "field 'bivRpkAvatar'", BackupImageView.class);
    target.tvRpkName = Utils.findRequiredViewAsType(source, R.id.tv_rpk_name, "field 'tvRpkName'", TextView.class);
    target.tvRpkGreet = Utils.findRequiredViewAsType(source, R.id.tv_rpk_greet, "field 'tvRpkGreet'", TextView.class);
    target.tvRpkAmount = Utils.findRequiredViewAsType(source, R.id.tv_rpk_amount, "field 'tvRpkAmount'", TextView.class);
    target.tvRpkDesc = Utils.findRequiredViewAsType(source, R.id.tv_rpk_desc, "field 'tvRpkDesc'", TextView.class);
    target.llUserLayout = Utils.findRequiredViewAsType(source, R.id.llUserLayout, "field 'llUserLayout'", LinearLayout.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    RedpktDetailReceiverActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.bivRpkAvatar = null;
    target.tvRpkName = null;
    target.tvRpkGreet = null;
    target.tvRpkAmount = null;
    target.tvRpkDesc = null;
    target.llUserLayout = null;
  }
}
