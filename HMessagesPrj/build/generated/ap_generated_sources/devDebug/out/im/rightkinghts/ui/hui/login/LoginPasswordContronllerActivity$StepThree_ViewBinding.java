// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.login;

import android.view.View;
import androidx.annotation.UiThread;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryAlphaImageView;
import im.rightkinghts.ui.hviews.MryEditText;
import java.lang.IllegalStateException;
import java.lang.Override;

public class LoginPasswordContronllerActivity$StepThree_ViewBinding extends LoginContronllerBaseActivity$ThisView_ViewBinding {
  private LoginPasswordContronllerActivity.StepThree target;

  private View view7f0901d2;

  private View view7f0901f6;

  private View view7f0901d3;

  private View view7f0901f7;

  private View view7f0901d4;

  private View view7f0901f8;

  @UiThread
  public LoginPasswordContronllerActivity$StepThree_ViewBinding(
      LoginPasswordContronllerActivity.StepThree target) {
    this(target, target);
  }

  @UiThread
  public LoginPasswordContronllerActivity$StepThree_ViewBinding(
      final LoginPasswordContronllerActivity.StepThree target, View source) {
    super(target, source);

    this.target = target;

    View view;
    target.etPwd1Parent = Utils.findRequiredView(source, R.id.etPwd1Parent, "field 'etPwd1Parent'");
    target.etPwd1 = Utils.findRequiredViewAsType(source, R.id.etPwd1, "field 'etPwd1'", MryEditText.class);
    view = Utils.findRequiredView(source, R.id.ivClear1, "field 'ivClear1' and method 'onClick'");
    target.ivClear1 = Utils.castView(view, R.id.ivClear1, "field 'ivClear1'", MryAlphaImageView.class);
    view7f0901d2 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.ivPwdShow1, "field 'ivPwdShow1' and method 'onClick'");
    target.ivPwdShow1 = Utils.castView(view, R.id.ivPwdShow1, "field 'ivPwdShow1'", MryAlphaImageView.class);
    view7f0901f6 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.etPwd2Parent = Utils.findRequiredView(source, R.id.etPwd2Parent, "field 'etPwd2Parent'");
    target.etPwd2 = Utils.findRequiredViewAsType(source, R.id.etPwd2, "field 'etPwd2'", MryEditText.class);
    view = Utils.findRequiredView(source, R.id.ivClear2, "field 'ivClear2' and method 'onClick'");
    target.ivClear2 = Utils.castView(view, R.id.ivClear2, "field 'ivClear2'", MryAlphaImageView.class);
    view7f0901d3 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.ivPwdShow2, "field 'ivPwdShow2' and method 'onClick'");
    target.ivPwdShow2 = Utils.castView(view, R.id.ivPwdShow2, "field 'ivPwdShow2'", MryAlphaImageView.class);
    view7f0901f7 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.etPwd3Parent = Utils.findRequiredView(source, R.id.etPwd3Parent, "field 'etPwd3Parent'");
    target.etPwd3 = Utils.findRequiredViewAsType(source, R.id.etPwd3, "field 'etPwd3'", MryEditText.class);
    view = Utils.findRequiredView(source, R.id.ivClear3, "field 'ivClear3' and method 'onClick'");
    target.ivClear3 = Utils.castView(view, R.id.ivClear3, "field 'ivClear3'", MryAlphaImageView.class);
    view7f0901d4 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.ivPwdShow3, "field 'ivPwdShow3' and method 'onClick'");
    target.ivPwdShow3 = Utils.castView(view, R.id.ivPwdShow3, "field 'ivPwdShow3'", MryAlphaImageView.class);
    view7f0901f8 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
  }

  @Override
  public void unbind() {
    LoginPasswordContronllerActivity.StepThree target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.etPwd1Parent = null;
    target.etPwd1 = null;
    target.ivClear1 = null;
    target.ivPwdShow1 = null;
    target.etPwd2Parent = null;
    target.etPwd2 = null;
    target.ivClear2 = null;
    target.ivPwdShow2 = null;
    target.etPwd3Parent = null;
    target.etPwd3 = null;
    target.ivClear3 = null;
    target.ivPwdShow3 = null;

    view7f0901d2.setOnClickListener(null);
    view7f0901d2 = null;
    view7f0901f6.setOnClickListener(null);
    view7f0901f6 = null;
    view7f0901d3.setOnClickListener(null);
    view7f0901d3 = null;
    view7f0901f7.setOnClickListener(null);
    view7f0901f7 = null;
    view7f0901d4.setOnClickListener(null);
    view7f0901d4 = null;
    view7f0901f8.setOnClickListener(null);
    view7f0901f8 = null;

    super.unbind();
  }
}
