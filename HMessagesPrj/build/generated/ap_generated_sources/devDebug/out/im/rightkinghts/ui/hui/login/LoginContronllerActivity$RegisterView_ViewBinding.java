// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.login;

import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.annotation.UiThread;
import androidx.constraintlayout.utils.widget.ImageFilterView;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryCheckBox;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class LoginContronllerActivity$RegisterView_ViewBinding extends LoginContronllerActivity$TView_ViewBinding {
  private LoginContronllerActivity.RegisterView target;

  private View view7f0901d7;

  private View view7f090294;

  private View view7f090096;

  @UiThread
  public LoginContronllerActivity$RegisterView_ViewBinding(
      LoginContronllerActivity.RegisterView target) {
    this(target, target);
  }

  @UiThread
  public LoginContronllerActivity$RegisterView_ViewBinding(
      final LoginContronllerActivity.RegisterView target, View source) {
    super(target, source);

    this.target = target;

    View view;
    target.etInviteCodedParent = Utils.findRequiredView(source, R.id.etInviteCodedParent, "field 'etInviteCodedParent'");
    target.etInviteCode = Utils.findRequiredViewAsType(source, R.id.etInviteCode, "field 'etInviteCode'", EditText.class);
    view = Utils.findRequiredView(source, R.id.ivClearInviteCode, "field 'ivClearInviteCode' and method 'onClick'");
    target.ivClearInviteCode = Utils.castView(view, R.id.ivClearInviteCode, "field 'ivClearInviteCode'", ImageView.class);
    view7f0901d7 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.llPrivacyAgreement, "field 'llPrivacyAgreement' and method 'onClick'");
    target.llPrivacyAgreement = view;
    view7f090294 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.cbPrivacyAgreement = Utils.findRequiredViewAsType(source, R.id.cbPrivacyAgreement, "field 'cbPrivacyAgreement'", MryCheckBox.class);
    target.tvPrivacyAgreement = Utils.findRequiredViewAsType(source, R.id.tvPrivacyAgreement, "field 'tvPrivacyAgreement'", MryTextView.class);
    target.ivCode = Utils.findRequiredViewAsType(source, R.id.ivCode, "field 'ivCode'", ImageFilterView.class);
    target.etCode = Utils.findRequiredViewAsType(source, R.id.etCode, "field 'etCode'", EditText.class);
    target.llImageCode = Utils.findRequiredViewAsType(source, R.id.ll_image_code, "field 'llImageCode'", LinearLayout.class);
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
    LoginContronllerActivity.RegisterView target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.etInviteCodedParent = null;
    target.etInviteCode = null;
    target.ivClearInviteCode = null;
    target.llPrivacyAgreement = null;
    target.cbPrivacyAgreement = null;
    target.tvPrivacyAgreement = null;
    target.ivCode = null;
    target.etCode = null;
    target.llImageCode = null;

    view7f0901d7.setOnClickListener(null);
    view7f0901d7 = null;
    view7f090294.setOnClickListener(null);
    view7f090294 = null;
    view7f090096.setOnClickListener(null);
    view7f090096 = null;

    super.unbind();
  }
}
