// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.contacts;

import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import java.lang.IllegalStateException;
import java.lang.Override;

public class NoteAndGroupingEditActivity_ViewBinding implements Unbinder {
  private NoteAndGroupingEditActivity target;

  private View view7f0904fc;

  private View view7f0901d8;

  @UiThread
  public NoteAndGroupingEditActivity_ViewBinding(final NoteAndGroupingEditActivity target,
      View source) {
    this.target = target;

    View view;
    target.tvGroupDescView = Utils.findRequiredViewAsType(source, R.id.tvGroupDescView, "field 'tvGroupDescView'", TextView.class);
    view = Utils.findRequiredView(source, R.id.tvGroupingSettingView, "field 'tvGroupingSettingView' and method 'onViewClicked'");
    target.tvGroupingSettingView = Utils.castView(view, R.id.tvGroupingSettingView, "field 'tvGroupingSettingView'", TextView.class);
    view7f0904fc = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.tvNoteDescView = Utils.findRequiredViewAsType(source, R.id.tvNoteDescView, "field 'tvNoteDescView'", TextView.class);
    target.etNoteEditView = Utils.findRequiredViewAsType(source, R.id.etNoteEditView, "field 'etNoteEditView'", EditText.class);
    view = Utils.findRequiredView(source, R.id.ivClearNoteView, "field 'ivClearNoteView' and method 'onViewClicked'");
    target.ivClearNoteView = Utils.castView(view, R.id.ivClearNoteView, "field 'ivClearNoteView'", ImageView.class);
    view7f0901d8 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.flNoteSettingLayout = Utils.findRequiredViewAsType(source, R.id.flNoteSettingLayout, "field 'flNoteSettingLayout'", FrameLayout.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    NoteAndGroupingEditActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.tvGroupDescView = null;
    target.tvGroupingSettingView = null;
    target.tvNoteDescView = null;
    target.etNoteEditView = null;
    target.ivClearNoteView = null;
    target.flNoteSettingLayout = null;

    view7f0904fc.setOnClickListener(null);
    view7f0904fc = null;
    view7f0901d8.setOnClickListener(null);
    view7f0901d8 = null;
  }
}
