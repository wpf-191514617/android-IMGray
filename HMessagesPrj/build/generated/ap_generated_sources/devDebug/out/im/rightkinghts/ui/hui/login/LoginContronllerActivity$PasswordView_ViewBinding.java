// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.login;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.UiThread;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import java.lang.IllegalStateException;
import java.lang.Override;

public class LoginContronllerActivity$PasswordView_ViewBinding extends LoginContronllerActivity$TView_ViewBinding {
  private LoginContronllerActivity.PasswordView target;

  private View view7f0901d5;

  private View view7f090096;

  @UiThread
  public LoginContronllerActivity$PasswordView_ViewBinding(
      LoginContronllerActivity.PasswordView target) {
    this(target, target);
  }

  @UiThread
  public LoginContronllerActivity$PasswordView_ViewBinding(
      final LoginContronllerActivity.PasswordView target, View source) {
    super(target, source);

    this.target = target;

    View view;
    target.etGoogleCodedParent = Utils.findRequiredViewAsType(source, R.id.etGoogleCodedParent, "field 'etGoogleCodedParent'", LinearLayout.class);
    target.etGoogleCode = Utils.findRequiredViewAsType(source, R.id.etGoogleCode, "field 'etGoogleCode'", EditText.class);
    view = Utils.findRequiredView(source, R.id.ivClearGoogleCode, "field 'ivClearGoogleCode' and method 'onClick'");
    target.ivClearGoogleCode = Utils.castView(view, R.id.ivClearGoogleCode, "field 'ivClearGoogleCode'", ImageView.class);
    view7f0901d5 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.btn, "method 'onClick'");
    view7f090096 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
  }

  @Override
  public void unbind() {
    LoginContronllerActivity.PasswordView target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.etGoogleCodedParent = null;
    target.etGoogleCode = null;
    target.ivClearGoogleCode = null;

    view7f0901d5.setOnClickListener(null);
    view7f0901d5 = null;
    view7f090096.setOnClickListener(null);
    view7f090096 = null;

    super.unbind();
  }
}
