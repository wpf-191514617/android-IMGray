// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.login;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.UiThread;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import java.lang.IllegalStateException;
import java.lang.Override;

public class LoginContronllerActivity$TView_ViewBinding extends LoginContronllerBaseActivity$ThisView_ViewBinding {
  private LoginContronllerActivity.TView target;

  private View view7f0901db;

  private View view7f0901d9;

  private View view7f0901f6;

  private View view7f090507;

  private View view7f090096;

  @UiThread
  public LoginContronllerActivity$TView_ViewBinding(LoginContronllerActivity.TView target) {
    this(target, target);
  }

  @UiThread
  public LoginContronllerActivity$TView_ViewBinding(final LoginContronllerActivity.TView target,
      View source) {
    super(target, source);

    this.target = target;

    View view;
    target.etPhoneNumber = Utils.findRequiredViewAsType(source, R.id.etPhoneNumber, "field 'etPhoneNumber'", EditText.class);
    view = Utils.findRequiredView(source, R.id.ivClearPhoneNumber, "field 'ivClearPhoneNumber' and method 'onClick'");
    target.ivClearPhoneNumber = Utils.castView(view, R.id.ivClearPhoneNumber, "field 'ivClearPhoneNumber'", ImageView.class);
    view7f0901db = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.tvPhoneNumberInvalidTips = Utils.findRequiredViewAsType(source, R.id.tvPhoneNumberInvalidTips, "field 'tvPhoneNumberInvalidTips'", TextView.class);
    target.etPassword = Utils.findRequiredViewAsType(source, R.id.etPassword1, "field 'etPassword'", EditText.class);
    view = Utils.findRequiredView(source, R.id.ivClearPassword1, "field 'ivClearPassword1' and method 'onClick'");
    target.ivClearPassword1 = Utils.castView(view, R.id.ivClearPassword1, "field 'ivClearPassword1'", ImageView.class);
    view7f0901d9 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.ivPwdShow1, "field 'ivPwdShow1' and method 'onClick'");
    target.ivPwdShow1 = Utils.castView(view, R.id.ivPwdShow1, "field 'ivPwdShow1'", ImageView.class);
    view7f0901f6 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.tvPasswordInvalidTips1 = Utils.findRequiredViewAsType(source, R.id.tvPasswordInvalidTips1, "field 'tvPasswordInvalidTips1'", TextView.class);
    view = Utils.findRequiredView(source, R.id.tvLogin, "field 'tvLogin' and method 'onClick'");
    target.tvLogin = Utils.castView(view, R.id.tvLogin, "field 'tvLogin'", TextView.class);
    view7f090507 = view;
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
    LoginContronllerActivity.TView target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.etPhoneNumber = null;
    target.ivClearPhoneNumber = null;
    target.tvPhoneNumberInvalidTips = null;
    target.etPassword = null;
    target.ivClearPassword1 = null;
    target.ivPwdShow1 = null;
    target.tvPasswordInvalidTips1 = null;
    target.tvLogin = null;

    view7f0901db.setOnClickListener(null);
    view7f0901db = null;
    view7f0901d9.setOnClickListener(null);
    view7f0901d9 = null;
    view7f0901f6.setOnClickListener(null);
    view7f0901f6 = null;
    view7f090507.setOnClickListener(null);
    view7f090507 = null;
    view7f090096.setOnClickListener(null);
    view7f090096 = null;

    super.unbind();
  }
}
