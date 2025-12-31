// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.contacts;

import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class AddContactsInfoActivity_ViewBinding implements Unbinder {
  private AddContactsInfoActivity target;

  private View view7f090532;

  private View view7f090514;

  private View view7f0904a1;

  @UiThread
  public AddContactsInfoActivity_ViewBinding(final AddContactsInfoActivity target, View source) {
    this.target = target;

    View view;
    target.avatarImage = Utils.findRequiredViewAsType(source, R.id.avatarImage, "field 'avatarImage'", BackupImageView.class);
    target.mryNameView = Utils.findRequiredViewAsType(source, R.id.mryNameView, "field 'mryNameView'", MryTextView.class);
    target.tvReplyText = Utils.findRequiredViewAsType(source, R.id.tvReplyText, "field 'tvReplyText'", TextView.class);
    target.rcvReplyList = Utils.findRequiredViewAsType(source, R.id.rcvReplyList, "field 'rcvReplyList'", RecyclerListView.class);
    view = Utils.findRequiredView(source, R.id.tvReplyButton, "field 'tvReplyButton' and method 'onClick'");
    target.tvReplyButton = Utils.castView(view, R.id.tvReplyButton, "field 'tvReplyButton'", TextView.class);
    view7f090532 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.flReplyLayout = Utils.findRequiredViewAsType(source, R.id.flReplyLayout, "field 'flReplyLayout'", FrameLayout.class);
    target.llInfoLayout = Utils.findRequiredViewAsType(source, R.id.llInfoLayout, "field 'llInfoLayout'", LinearLayout.class);
    view = Utils.findRequiredView(source, R.id.tvNoteSettingView, "field 'tvNoteSettingView' and method 'onClick'");
    target.tvNoteSettingView = Utils.castView(view, R.id.tvNoteSettingView, "field 'tvNoteSettingView'", TextView.class);
    view7f090514 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.tvBioText = Utils.findRequiredViewAsType(source, R.id.tvBioText, "field 'tvBioText'", TextView.class);
    target.llBioSettingView = Utils.findRequiredViewAsType(source, R.id.rlBioSettingView, "field 'llBioSettingView'", RelativeLayout.class);
    target.tvOriginalText = Utils.findRequiredViewAsType(source, R.id.tvOriginalText, "field 'tvOriginalText'", TextView.class);
    target.llOriginalView = Utils.findRequiredViewAsType(source, R.id.llOriginalView, "field 'llOriginalView'", LinearLayout.class);
    view = Utils.findRequiredView(source, R.id.tvAddContactStatus, "field 'tvAddContactStatus' and method 'onClick'");
    target.tvAddContactStatus = Utils.castView(view, R.id.tvAddContactStatus, "field 'tvAddContactStatus'", TextView.class);
    view7f0904a1 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.tvBioDesc = Utils.findRequiredViewAsType(source, R.id.tvBioDesc, "field 'tvBioDesc'", TextView.class);
    target.tvOriginalDesc = Utils.findRequiredViewAsType(source, R.id.tvOriginalDesc, "field 'tvOriginalDesc'", TextView.class);
    target.ivGender = Utils.findRequiredViewAsType(source, R.id.ivGender, "field 'ivGender'", ImageView.class);
    target.tvUpdateTime = Utils.findRequiredViewAsType(source, R.id.tv_update_time, "field 'tvUpdateTime'", MryTextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    AddContactsInfoActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.avatarImage = null;
    target.mryNameView = null;
    target.tvReplyText = null;
    target.rcvReplyList = null;
    target.tvReplyButton = null;
    target.flReplyLayout = null;
    target.llInfoLayout = null;
    target.tvNoteSettingView = null;
    target.tvBioText = null;
    target.llBioSettingView = null;
    target.tvOriginalText = null;
    target.llOriginalView = null;
    target.tvAddContactStatus = null;
    target.tvBioDesc = null;
    target.tvOriginalDesc = null;
    target.ivGender = null;
    target.tvUpdateTime = null;

    view7f090532.setOnClickListener(null);
    view7f090532 = null;
    view7f090514.setOnClickListener(null);
    view7f090514 = null;
    view7f0904a1.setOnClickListener(null);
    view7f0904a1 = null;
  }
}
