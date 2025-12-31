// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.login;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class ChangePersonalInformationActivity_ViewBinding implements Unbinder {
  private ChangePersonalInformationActivity target;

  private View view7f0900df;

  private View view7f0903ff;

  private View view7f0900e8;

  private View view7f0900e4;

  private View view7f0904c8;

  private View view7f09009b;

  @UiThread
  public ChangePersonalInformationActivity_ViewBinding(
      final ChangePersonalInformationActivity target, View source) {
    this.target = target;

    View view;
    view = Utils.findRequiredView(source, R.id.containerAvatar, "field 'containerAvatar' and method 'onClick'");
    target.containerAvatar = view;
    view7f0900df = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.containerCamera = Utils.findRequiredView(source, R.id.containerCamera, "field 'containerCamera'");
    target.ivCamera = Utils.findRequiredViewAsType(source, R.id.ivCamera, "field 'ivCamera'", ImageView.class);
    target.tvCamera = Utils.findRequiredViewAsType(source, R.id.tvCamera, "field 'tvCamera'", MryTextView.class);
    target.ivAvatar = Utils.findRequiredViewAsType(source, R.id.ivAvatar, "field 'ivAvatar'", BackupImageView.class);
    target.ivAvatarProgress = Utils.findRequiredViewAsType(source, R.id.ivAvatarProgress, "field 'ivAvatarProgress'", RadialProgressView.class);
    target.etNickName = Utils.findRequiredViewAsType(source, R.id.etNickName, "field 'etNickName'", MryEditText.class);
    target.selectDataOfBirthParent = Utils.findRequiredView(source, R.id.selectDataOfBirthParent, "field 'selectDataOfBirthParent'");
    target.containerGenderSelect = Utils.findRequiredView(source, R.id.containerGenderSelect, "field 'containerGenderSelect'");
    view = Utils.findRequiredView(source, R.id.selectSexParent, "field 'selectSexParent' and method 'onClick'");
    target.selectSexParent = view;
    view7f0903ff = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.containerMale, "field 'containerMale' and method 'onClick'");
    target.containerMale = view;
    view7f0900e8 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.ivMale = Utils.findRequiredViewAsType(source, R.id.ivMale, "field 'ivMale'", ImageView.class);
    target.tvMale = Utils.findRequiredViewAsType(source, R.id.tvMale, "field 'tvMale'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.containerFemale, "field 'containerFemale' and method 'onClick'");
    target.containerFemale = view;
    view7f0900e4 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.ivFemale = Utils.findRequiredViewAsType(source, R.id.ivFemale, "field 'ivFemale'", ImageView.class);
    target.tvSelectSex = Utils.findRequiredViewAsType(source, R.id.tvSelectSex, "field 'tvSelectSex'", MryTextView.class);
    target.tvFemale = Utils.findRequiredViewAsType(source, R.id.tvFemale, "field 'tvFemale'", MryTextView.class);
    target.tvSelectDateOfBirth = Utils.findRequiredViewAsType(source, R.id.tvSelectDateOfBirth, "field 'tvSelectDateOfBirth'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.tvDate, "field 'tvDate' and method 'onClick'");
    target.tvDate = Utils.castView(view, R.id.tvDate, "field 'tvDate'", TextView.class);
    view7f0904c8 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.ivMore = Utils.findRequiredViewAsType(source, R.id.ivMore, "field 'ivMore'", ImageView.class);
    view = Utils.findRequiredView(source, R.id.btnDone, "field 'btnDone' and method 'onClick'");
    target.btnDone = Utils.castView(view, R.id.btnDone, "field 'btnDone'", MryRoundButton.class);
    view7f09009b = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
  }

  @Override
  @CallSuper
  public void unbind() {
    ChangePersonalInformationActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.containerAvatar = null;
    target.containerCamera = null;
    target.ivCamera = null;
    target.tvCamera = null;
    target.ivAvatar = null;
    target.ivAvatarProgress = null;
    target.etNickName = null;
    target.selectDataOfBirthParent = null;
    target.containerGenderSelect = null;
    target.selectSexParent = null;
    target.containerMale = null;
    target.ivMale = null;
    target.tvMale = null;
    target.containerFemale = null;
    target.ivFemale = null;
    target.tvSelectSex = null;
    target.tvFemale = null;
    target.tvSelectDateOfBirth = null;
    target.tvDate = null;
    target.ivMore = null;
    target.btnDone = null;

    view7f0900df.setOnClickListener(null);
    view7f0900df = null;
    view7f0903ff.setOnClickListener(null);
    view7f0903ff = null;
    view7f0900e8.setOnClickListener(null);
    view7f0900e8 = null;
    view7f0900e4.setOnClickListener(null);
    view7f0900e4 = null;
    view7f0904c8.setOnClickListener(null);
    view7f0904c8 = null;
    view7f09009b.setOnClickListener(null);
    view7f09009b = null;
  }
}
