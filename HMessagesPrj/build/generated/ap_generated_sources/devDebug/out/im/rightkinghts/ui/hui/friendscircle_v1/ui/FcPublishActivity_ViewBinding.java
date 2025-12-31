// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.friendscircle_v1.ui;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class FcPublishActivity_ViewBinding implements Unbinder {
  private FcPublishActivity target;

  private View view7f09008a;

  private View view7f09008b;

  private View view7f09021a;

  @UiThread
  public FcPublishActivity_ViewBinding(final FcPublishActivity target, View source) {
    this.target = target;

    View view;
    target.etContent = Utils.findRequiredViewAsType(source, R.id.et_content, "field 'etContent'", EditText.class);
    view = Utils.findRequiredView(source, R.id.biv_video, "field 'bivVideo' and method 'onViewClicked'");
    target.bivVideo = Utils.castView(view, R.id.biv_video, "field 'bivVideo'", ImageView.class);
    view7f09008a = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.rlContainer = Utils.findRequiredViewAsType(source, R.id.rl_container, "field 'rlContainer'", RelativeLayout.class);
    view = Utils.findRequiredView(source, R.id.biv_video_h, "field 'bivVideoH' and method 'onViewClicked'");
    target.bivVideoH = Utils.castView(view, R.id.biv_video_h, "field 'bivVideoH'", ImageView.class);
    view7f09008b = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.rvMenu = Utils.findRequiredViewAsType(source, R.id.rvMenu, "field 'rvMenu'", RecyclerListView.class);
    view = Utils.findRequiredView(source, R.id.iv_close, "method 'onViewClicked'");
    view7f09021a = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
  }

  @Override
  @CallSuper
  public void unbind() {
    FcPublishActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.etContent = null;
    target.bivVideo = null;
    target.rlContainer = null;
    target.bivVideoH = null;
    target.rvMenu = null;

    view7f09008a.setOnClickListener(null);
    view7f09008a = null;
    view7f09008b.setOnClickListener(null);
    view7f09008b = null;
    view7f09021a.setOnClickListener(null);
    view7f09021a = null;
  }
}
