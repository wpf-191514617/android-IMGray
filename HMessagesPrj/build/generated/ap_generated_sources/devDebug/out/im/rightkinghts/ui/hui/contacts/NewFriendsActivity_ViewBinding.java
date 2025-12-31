// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.contacts;

import android.view.View;
import android.widget.LinearLayout;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class NewFriendsActivity_ViewBinding implements Unbinder {
  private NewFriendsActivity target;

  @UiThread
  public NewFriendsActivity_ViewBinding(NewFriendsActivity target, View source) {
    this.target = target;

    target.listview = Utils.findRequiredViewAsType(source, R.id.listview, "field 'listview'", RecyclerListView.class);
    target.progressBar = Utils.findRequiredViewAsType(source, R.id.progressBar, "field 'progressBar'", RadialProgressView.class);
    target.emptyLayout = Utils.findRequiredViewAsType(source, R.id.emptyLayout, "field 'emptyLayout'", LinearLayout.class);
    target.tvEmptyText = Utils.findRequiredViewAsType(source, R.id.tvEmptyText, "field 'tvEmptyText'", MryTextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    NewFriendsActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.listview = null;
    target.progressBar = null;
    target.emptyLayout = null;
    target.tvEmptyText = null;
  }
}
