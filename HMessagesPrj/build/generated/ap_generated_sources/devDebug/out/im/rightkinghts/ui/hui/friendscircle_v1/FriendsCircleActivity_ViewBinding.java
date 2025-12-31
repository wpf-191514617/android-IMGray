// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.friendscircle_v1;

import android.view.View;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import com.tablayout.SlidingTabLayout;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.NoScrollViewPager;
import java.lang.IllegalStateException;
import java.lang.Override;

public class FriendsCircleActivity_ViewBinding implements Unbinder {
  private FriendsCircleActivity target;

  @UiThread
  public FriendsCircleActivity_ViewBinding(FriendsCircleActivity target, View source) {
    this.target = target;

    target.containerTab = Utils.findRequiredView(source, R.id.containerTab, "field 'containerTab'");
    target.tabLayout = Utils.findRequiredViewAsType(source, R.id.tabLayout, "field 'tabLayout'", SlidingTabLayout.class);
    target.viewpager = Utils.findRequiredViewAsType(source, R.id.viewpager, "field 'viewpager'", NoScrollViewPager.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    FriendsCircleActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.containerTab = null;
    target.tabLayout = null;
    target.viewpager = null;
  }
}
