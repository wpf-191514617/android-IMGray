// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui;

import android.view.View;
import android.widget.RelativeLayout;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class ChangeSignActivity_ViewBinding implements Unbinder {
  private ChangeSignActivity target;

  private View view7f0900b3;

  @UiThread
  public ChangeSignActivity_ViewBinding(final ChangeSignActivity target, View source) {
    this.target = target;

    View view;
    target.mEtSignature = Utils.findRequiredViewAsType(source, R.id.et_signature, "field 'mEtSignature'", MryEditText.class);
    target.mTvCount = Utils.findRequiredViewAsType(source, R.id.tv_count, "field 'mTvCount'", MryTextView.class);
    target.mRlSignatureContainer = Utils.findRequiredViewAsType(source, R.id.rl_signature_container, "field 'mRlSignatureContainer'", RelativeLayout.class);
    view = Utils.findRequiredView(source, R.id.btn_submit, "field 'mBtnSubmit' and method 'onViewClicked'");
    target.mBtnSubmit = Utils.castView(view, R.id.btn_submit, "field 'mBtnSubmit'", MryRoundButton.class);
    view7f0900b3 = view;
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
    ChangeSignActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.mEtSignature = null;
    target.mTvCount = null;
    target.mRlSignatureContainer = null;
    target.mBtnSubmit = null;

    view7f0900b3.setOnClickListener(null);
    view7f0900b3 = null;
  }
}
