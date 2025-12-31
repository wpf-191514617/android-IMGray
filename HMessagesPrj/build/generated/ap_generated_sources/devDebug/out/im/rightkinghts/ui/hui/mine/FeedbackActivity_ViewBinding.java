// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.mine;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class FeedbackActivity_ViewBinding implements Unbinder {
  private FeedbackActivity target;

  private View view7f09009e;

  @UiThread
  public FeedbackActivity_ViewBinding(final FeedbackActivity target, View source) {
    this.target = target;

    View view;
    target.mryFeedTitle = Utils.findRequiredViewAsType(source, R.id.mryFeedTitle, "field 'mryFeedTitle'", MryTextView.class);
    target.etFeedDescText = Utils.findRequiredViewAsType(source, R.id.etFeedDescText, "field 'etFeedDescText'", EditText.class);
    view = Utils.findRequiredView(source, R.id.btnFeedSubmit, "field 'btnFeedSubmit' and method 'onViewClicked'");
    target.btnFeedSubmit = Utils.castView(view, R.id.btnFeedSubmit, "field 'btnFeedSubmit'", Button.class);
    view7f09009e = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked();
      }
    });
    target.tvFeedPromt = Utils.findRequiredViewAsType(source, R.id.tvFeedPromt, "field 'tvFeedPromt'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    FeedbackActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.mryFeedTitle = null;
    target.etFeedDescText = null;
    target.btnFeedSubmit = null;
    target.tvFeedPromt = null;

    view7f09009e.setOnClickListener(null);
    view7f09009e = null;
  }
}
