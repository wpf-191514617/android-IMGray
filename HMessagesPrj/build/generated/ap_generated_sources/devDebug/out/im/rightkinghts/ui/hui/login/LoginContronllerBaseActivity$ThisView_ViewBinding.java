// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.login;

import android.view.View;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryRoundButton;
import java.lang.IllegalStateException;
import java.lang.Override;

public class LoginContronllerBaseActivity$ThisView_ViewBinding implements Unbinder {
  private LoginContronllerBaseActivity.ThisView target;

  @UiThread
  public LoginContronllerBaseActivity$ThisView_ViewBinding(
      LoginContronllerBaseActivity.ThisView target) {
    this(target, target);
  }

  @UiThread
  public LoginContronllerBaseActivity$ThisView_ViewBinding(
      LoginContronllerBaseActivity.ThisView target, View source) {
    this.target = target;

    target.btn = Utils.findRequiredViewAsType(source, R.id.btn, "field 'btn'", MryRoundButton.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    LoginContronllerBaseActivity.ThisView target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.btn = null;
  }
}
