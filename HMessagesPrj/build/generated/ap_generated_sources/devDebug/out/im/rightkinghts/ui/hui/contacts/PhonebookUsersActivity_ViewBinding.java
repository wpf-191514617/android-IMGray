// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.contacts;

import android.view.View;
import android.widget.FrameLayout;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.MryEmptyTextProgressView;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;
import java.lang.IllegalStateException;
import java.lang.Override;

public class PhonebookUsersActivity_ViewBinding implements Unbinder {
  private PhonebookUsersActivity target;

  @UiThread
  public PhonebookUsersActivity_ViewBinding(PhonebookUsersActivity target, View source) {
    this.target = target;

    target.listView = Utils.findRequiredViewAsType(source, R.id.listview, "field 'listView'", RecyclerListView.class);
    target.searchView = Utils.findRequiredViewAsType(source, R.id.searchView, "field 'searchView'", MrySearchView.class);
    target.searchLayout = Utils.findRequiredViewAsType(source, R.id.searchLayout, "field 'searchLayout'", FrameLayout.class);
    target.mEmptyView = Utils.findRequiredViewAsType(source, R.id.emptyView, "field 'mEmptyView'", MryEmptyTextProgressView.class);
    target.mSideBar = Utils.findRequiredViewAsType(source, R.id.sideBar, "field 'mSideBar'", SideBar.class);
    target.mTvChar = Utils.findRequiredViewAsType(source, R.id.tv_char, "field 'mTvChar'", MryTextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    PhonebookUsersActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.listView = null;
    target.searchView = null;
    target.searchLayout = null;
    target.mEmptyView = null;
    target.mSideBar = null;
    target.mTvChar = null;
  }
}
