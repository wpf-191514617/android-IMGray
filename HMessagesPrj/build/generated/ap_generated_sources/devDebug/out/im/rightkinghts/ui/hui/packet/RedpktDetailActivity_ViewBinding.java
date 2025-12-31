// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.packet;

import android.view.View;
import android.widget.FrameLayout;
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

public class RedpktDetailActivity_ViewBinding implements Unbinder {
  private RedpktDetailActivity target;

  @UiThread
  public RedpktDetailActivity_ViewBinding(RedpktDetailActivity target, View source) {
    this.target = target;

    target.ivRptAvatar = Utils.findRequiredViewAsType(source, R.id.ivRptAvatar, "field 'ivRptAvatar'", BackupImageView.class);
    target.tvRptName = Utils.findRequiredViewAsType(source, R.id.tvRptName, "field 'tvRptName'", TextView.class);
    target.tvRptGreet = Utils.findRequiredViewAsType(source, R.id.tvRptGreet, "field 'tvRptGreet'", TextView.class);
    target.tvRptState = Utils.findRequiredViewAsType(source, R.id.tvRptState, "field 'tvRptState'", TextView.class);
    target.llUserLayout = Utils.findRequiredViewAsType(source, R.id.llUserLayout, "field 'llUserLayout'", LinearLayout.class);
    target.bivReceiverAvatar = Utils.findRequiredViewAsType(source, R.id.biv_receiver_avatar, "field 'bivReceiverAvatar'", BackupImageView.class);
    target.tvRpkName = Utils.findRequiredViewAsType(source, R.id.tv_rpk_name, "field 'tvRpkName'", TextView.class);
    target.tvRpkAmount = Utils.findRequiredViewAsType(source, R.id.tv_rpk_amount, "field 'tvRpkAmount'", TextView.class);
    target.tvRpkReceiveTime = Utils.findRequiredViewAsType(source, R.id.tv_rpk_receive_time, "field 'tvRpkReceiveTime'", TextView.class);
    target.flRpkRecordLayout = Utils.findRequiredViewAsType(source, R.id.fl_rpk_record_layout, "field 'flRpkRecordLayout'", FrameLayout.class);
    target.tvRpkBackDesc = Utils.findRequiredViewAsType(source, R.id.tv_rpk_back_desc, "field 'tvRpkBackDesc'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    RedpktDetailActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.ivRptAvatar = null;
    target.tvRptName = null;
    target.tvRptGreet = null;
    target.tvRptState = null;
    target.llUserLayout = null;
    target.bivReceiverAvatar = null;
    target.tvRpkName = null;
    target.tvRpkAmount = null;
    target.tvRpkReceiveTime = null;
    target.flRpkRecordLayout = null;
    target.tvRpkBackDesc = null;
  }
}
