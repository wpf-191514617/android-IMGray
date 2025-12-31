// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.view.View;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class WhoCanWatchActivity_ViewBinding implements Unbinder {
  private WhoCanWatchActivity target;

  @UiThread
  public WhoCanWatchActivity_ViewBinding(WhoCanWatchActivity target, View source) {
    this.target = target;

    target.rv = Utils.findRequiredViewAsType(source, R.id.rv, "field 'rv'", RecyclerListView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    WhoCanWatchActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.rv = null;
  }
}
