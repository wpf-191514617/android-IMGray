// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.contacts;

import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class AddContactsActivity_ViewBinding implements Unbinder {
  private AddContactsActivity target;

  @UiThread
  public AddContactsActivity_ViewBinding(AddContactsActivity target, View source) {
    this.target = target;

    target.searchView = Utils.findRequiredViewAsType(source, R.id.searchView, "field 'searchView'", MrySearchView.class);
    target.rcvList = Utils.findRequiredViewAsType(source, R.id.rcvList, "field 'rcvList'", RecyclerListView.class);
    target.tvSearchHeader = Utils.findRequiredViewAsType(source, R.id.tvSearchHeader, "field 'tvSearchHeader'", TextView.class);
    target.tvSearchNumber = Utils.findRequiredViewAsType(source, R.id.tvSearchNumber, "field 'tvSearchNumber'", TextView.class);
    target.llSearchLayout = Utils.findRequiredViewAsType(source, R.id.llSearchLayout, "field 'llSearchLayout'", LinearLayout.class);
    target.searchLayout = Utils.findRequiredViewAsType(source, R.id.searchLayout, "field 'searchLayout'", FrameLayout.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    AddContactsActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.searchView = null;
    target.rcvList = null;
    target.tvSearchHeader = null;
    target.tvSearchNumber = null;
    target.llSearchLayout = null;
    target.searchLayout = null;
  }
}
