// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.mine;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class FeedbackStatusActivity_ViewBinding implements Unbinder {
  private FeedbackStatusActivity target;

  private View view7f09009f;

  @UiThread
  public FeedbackStatusActivity_ViewBinding(final FeedbackStatusActivity target, View source) {
    this.target = target;

    View view;
    target.ivFeedStatusImg = Utils.findRequiredViewAsType(source, R.id.ivFeedStatusImg, "field 'ivFeedStatusImg'", ImageView.class);
    target.mryFeedStatusText = Utils.findRequiredViewAsType(source, R.id.mryFeedStatusText, "field 'mryFeedStatusText'", MryTextView.class);
    target.mryFeedDescText = Utils.findRequiredViewAsType(source, R.id.mryFeedDescText, "field 'mryFeedDescText'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.btnFinish, "field 'btnFinish' and method 'onViewClicked'");
    target.btnFinish = Utils.castView(view, R.id.btnFinish, "field 'btnFinish'", Button.class);
    view7f09009f = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked();
      }
    });
  }

  @Override
  @CallSuper
  public void unbind() {
    FeedbackStatusActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.ivFeedStatusImg = null;
    target.mryFeedStatusText = null;
    target.mryFeedDescText = null;
    target.btnFinish = null;

    view7f09009f.setOnClickListener(null);
    view7f09009f = null;
  }
}
