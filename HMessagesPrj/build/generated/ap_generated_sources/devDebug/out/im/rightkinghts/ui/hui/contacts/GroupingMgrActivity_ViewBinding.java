// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.contacts;

import android.view.View;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class GroupingMgrActivity_ViewBinding implements Unbinder {
  private GroupingMgrActivity target;

  private View view7f0905b4;

  @UiThread
  public GroupingMgrActivity_ViewBinding(final GroupingMgrActivity target, View source) {
    this.target = target;

    View view;
    view = Utils.findRequiredView(source, R.id.tv_add_group, "field 'mTvAddGroup' and method 'onViewClicked'");
    target.mTvAddGroup = Utils.castView(view, R.id.tv_add_group, "field 'mTvAddGroup'", MryTextView.class);
    view7f0905b4 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked();
      }
    });
    target.mRcvList = Utils.findRequiredViewAsType(source, R.id.rcvList, "field 'mRcvList'", RecyclerListView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    GroupingMgrActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.mTvAddGroup = null;
    target.mRcvList = null;

    view7f0905b4.setOnClickListener(null);
    view7f0905b4 = null;
  }
}
