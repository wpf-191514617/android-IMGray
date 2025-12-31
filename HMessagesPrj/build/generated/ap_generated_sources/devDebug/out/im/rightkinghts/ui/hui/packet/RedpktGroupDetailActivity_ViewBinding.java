// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.packet;

import android.view.View;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class RedpktGroupDetailActivity_ViewBinding implements Unbinder {
  private RedpktGroupDetailActivity target;

  @UiThread
  public RedpktGroupDetailActivity_ViewBinding(RedpktGroupDetailActivity target, View source) {
    this.target = target;

    target.rcyRpkHistory = Utils.findRequiredViewAsType(source, R.id.rcy_rpk_history, "field 'rcyRpkHistory'", RecyclerListView.class);
    target.tvRpkBackDesc = Utils.findRequiredViewAsType(source, R.id.tv_rpk_back_desc, "field 'tvRpkBackDesc'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    RedpktGroupDetailActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.rcyRpkHistory = null;
    target.tvRpkBackDesc = null;
  }
}
