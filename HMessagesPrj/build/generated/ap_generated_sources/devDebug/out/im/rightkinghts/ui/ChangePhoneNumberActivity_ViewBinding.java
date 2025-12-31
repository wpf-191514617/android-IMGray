// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

public class ChangePhoneNumberActivity_ViewBinding implements Unbinder {
  private ChangePhoneNumberActivity target;

  private View view7f0905d2;

  private View view7f090219;

  private View view7f090637;

  private View view7f0900b3;

  @UiThread
  public ChangePhoneNumberActivity_ViewBinding(final ChangePhoneNumberActivity target,
      View source) {
    this.target = target;

    View view;
    view = Utils.findRequiredView(source, R.id.tv_country_code, "field 'mTvCountryCode' and method 'onViewClicked'");
    target.mTvCountryCode = Utils.castView(view, R.id.tv_country_code, "field 'mTvCountryCode'", MryTextView.class);
    view7f0905d2 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.mEtPhoneNumber = Utils.findRequiredViewAsType(source, R.id.et_phone_number, "field 'mEtPhoneNumber'", MryEditText.class);
    view = Utils.findRequiredView(source, R.id.iv_clear, "field 'mIvClear' and method 'onViewClicked'");
    target.mIvClear = Utils.castView(view, R.id.iv_clear, "field 'mIvClear'", ImageView.class);
    view7f090219 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.mLlPhoneContainer = Utils.findRequiredViewAsType(source, R.id.ll_phone_container, "field 'mLlPhoneContainer'", LinearLayout.class);
    target.mEtCode = Utils.findRequiredViewAsType(source, R.id.et_code, "field 'mEtCode'", MryEditText.class);
    view = Utils.findRequiredView(source, R.id.tv_send_code, "field 'mTvSendCode' and method 'onViewClicked'");
    target.mTvSendCode = Utils.castView(view, R.id.tv_send_code, "field 'mTvSendCode'", MryTextView.class);
    view7f090637 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.mLlCodeContainer = Utils.findRequiredViewAsType(source, R.id.ll_code_container, "field 'mLlCodeContainer'", LinearLayout.class);
    view = Utils.findRequiredView(source, R.id.btn_submit, "field 'mBtnSubmit' and method 'onViewClicked'");
    target.mBtnSubmit = Utils.castView(view, R.id.btn_submit, "field 'mBtnSubmit'", MryRoundButton.class);
    view7f0900b3 = view;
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
    ChangePhoneNumberActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.mTvCountryCode = null;
    target.mEtPhoneNumber = null;
    target.mIvClear = null;
    target.mLlPhoneContainer = null;
    target.mEtCode = null;
    target.mTvSendCode = null;
    target.mLlCodeContainer = null;
    target.mBtnSubmit = null;

    view7f0905d2.setOnClickListener(null);
    view7f0905d2 = null;
    view7f090219.setOnClickListener(null);
    view7f090219 = null;
    view7f090637.setOnClickListener(null);
    view7f090637 = null;
    view7f0900b3.setOnClickListener(null);
    view7f0900b3 = null;
  }
}
