// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.visualcall;

import android.view.View;
import android.widget.Chronometer;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.hviews.DragFrameLayout;
import java.lang.IllegalStateException;
import java.lang.Override;

public class VisualCallActivity_ViewBinding implements Unbinder {
  private VisualCallActivity target;

  private View view7f0901ab;

  private View view7f0901ac;

  private View view7f0901ad;

  private View view7f090676;

  private View view7f0900ca;

  private View view7f0902a2;

  private View view7f0901b7;

  @UiThread
  public VisualCallActivity_ViewBinding(VisualCallActivity target) {
    this(target, target.getWindow().getDecorView());
  }

  @UiThread
  public VisualCallActivity_ViewBinding(final VisualCallActivity target, View source) {
    this.target = target;

    View view;
    view = Utils.findRequiredView(source, R.id.img_operate_a, "field 'img_operate_a' and method 'onclick'");
    target.img_operate_a = Utils.castView(view, R.id.img_operate_a, "field 'img_operate_a'", ImageView.class);
    view7f0901ab = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onclick(p0);
      }
    });
    target.lin_operate_a = Utils.findRequiredViewAsType(source, R.id.lin_operate_a, "field 'lin_operate_a'", LinearLayout.class);
    target.txt_operate_a = Utils.findRequiredViewAsType(source, R.id.txt_operate_a, "field 'txt_operate_a'", ColorTextView.class);
    view = Utils.findRequiredView(source, R.id.img_operate_b, "field 'img_operate_b' and method 'onclick'");
    target.img_operate_b = Utils.castView(view, R.id.img_operate_b, "field 'img_operate_b'", ImageView.class);
    view7f0901ac = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onclick(p0);
      }
    });
    target.lin_operate_b = Utils.findRequiredViewAsType(source, R.id.lin_operate_b, "field 'lin_operate_b'", LinearLayout.class);
    target.txt_operate_b = Utils.findRequiredViewAsType(source, R.id.txt_operate_b, "field 'txt_operate_b'", ColorTextView.class);
    view = Utils.findRequiredView(source, R.id.img_operate_c, "field 'img_operate_c' and method 'onclick'");
    target.img_operate_c = Utils.castView(view, R.id.img_operate_c, "field 'img_operate_c'", ImageView.class);
    view7f0901ad = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onclick(p0);
      }
    });
    target.lin_operate_c = Utils.findRequiredViewAsType(source, R.id.lin_operate_c, "field 'lin_operate_c'", LinearLayout.class);
    target.txt_operate_c = Utils.findRequiredViewAsType(source, R.id.txt_operate_c, "field 'txt_operate_c'", ColorTextView.class);
    target.rel_video_user = Utils.findRequiredViewAsType(source, R.id.rel_video_user, "field 'rel_video_user'", RelativeLayout.class);
    target.rel_voice_user = Utils.findRequiredViewAsType(source, R.id.rel_voice_user, "field 'rel_voice_user'", RelativeLayout.class);
    target.rel_visual_call_b = Utils.findRequiredViewAsType(source, R.id.rel_visual_call_b, "field 'rel_visual_call_b'", RelativeLayout.class);
    target.img_pre_receive = Utils.findRequiredViewAsType(source, R.id.img_pre_receive, "field 'img_pre_receive'", ImageView.class);
    target.rel_visual_call_a = Utils.findRequiredViewAsType(source, R.id.rel_visual_call_a, "field 'rel_visual_call_a'", LinearLayout.class);
    view = Utils.findRequiredView(source, R.id.txt_pre_change_to_voice, "field 'txt_pre_change_to_voice' and method 'onclick'");
    target.txt_pre_change_to_voice = Utils.castView(view, R.id.txt_pre_change_to_voice, "field 'txt_pre_change_to_voice'", TextView.class);
    view7f090676 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onclick(p0);
      }
    });
    target.chartUserListView = Utils.findRequiredViewAsType(source, R.id.chart_content_userlist, "field 'chartUserListView'", RecyclerView.class);
    view = Utils.findRequiredView(source, R.id.chart_video_container, "field 'chart_video_container' and method 'onclick'");
    target.chart_video_container = Utils.castView(view, R.id.chart_video_container, "field 'chart_video_container'", DragFrameLayout.class);
    view7f0900ca = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onclick(p0);
      }
    });
    target.txtTip = Utils.findRequiredViewAsType(source, R.id.txt_tip, "field 'txtTip'", TextView.class);
    target.chrVisualcallTime = Utils.findRequiredViewAsType(source, R.id.chr_visualcall_time, "field 'chrVisualcallTime'", Chronometer.class);
    target.txtVisualcallStatus = Utils.findRequiredViewAsType(source, R.id.txt_visualcall_status, "field 'txtVisualcallStatus'", ColorTextView.class);
    view = Utils.findRequiredView(source, R.id.ll_big_window, "field 'llBigWindow' and method 'onclick'");
    target.llBigWindow = Utils.castView(view, R.id.ll_big_window, "field 'llBigWindow'", LinearLayout.class);
    view7f0902a2 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onclick(p0);
      }
    });
    target.imgVideoUserHead = Utils.findRequiredViewAsType(source, R.id.img_video_user_head, "field 'imgVideoUserHead'", BackupImageView.class);
    target.imgUserHead = Utils.findRequiredViewAsType(source, R.id.img_user_head, "field 'imgUserHead'", BackupImageView.class);
    target.txtVideoName = Utils.findRequiredViewAsType(source, R.id.txt_video_name, "field 'txtVideoName'", TextView.class);
    target.txtCallName = Utils.findRequiredViewAsType(source, R.id.txt_call_name, "field 'txtCallName'", TextView.class);
    target.txtVideoStatus = Utils.findRequiredViewAsType(source, R.id.txt_video_status, "field 'txtVideoStatus'", ColorTextView.class);
    target.txtCallStatus = Utils.findRequiredViewAsType(source, R.id.txt_call_status, "field 'txtCallStatus'", ColorTextView.class);
    target.llBigRemoteView = Utils.findRequiredViewAsType(source, R.id.ll_big_remote_view, "field 'llBigRemoteView'", LinearLayout.class);
    target.llSmallRemoteView = Utils.findRequiredViewAsType(source, R.id.ll_small_remote_view, "field 'llSmallRemoteView'", LinearLayout.class);
    view = Utils.findRequiredView(source, R.id.img_visualcall, "field 'imgVisualcall' and method 'onclick'");
    target.imgVisualcall = Utils.castView(view, R.id.img_visualcall, "field 'imgVisualcall'", ImageView.class);
    view7f0901b7 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onclick(p0);
      }
    });
  }

  @Override
  @CallSuper
  public void unbind() {
    VisualCallActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.img_operate_a = null;
    target.lin_operate_a = null;
    target.txt_operate_a = null;
    target.img_operate_b = null;
    target.lin_operate_b = null;
    target.txt_operate_b = null;
    target.img_operate_c = null;
    target.lin_operate_c = null;
    target.txt_operate_c = null;
    target.rel_video_user = null;
    target.rel_voice_user = null;
    target.rel_visual_call_b = null;
    target.img_pre_receive = null;
    target.rel_visual_call_a = null;
    target.txt_pre_change_to_voice = null;
    target.chartUserListView = null;
    target.chart_video_container = null;
    target.txtTip = null;
    target.chrVisualcallTime = null;
    target.txtVisualcallStatus = null;
    target.llBigWindow = null;
    target.imgVideoUserHead = null;
    target.imgUserHead = null;
    target.txtVideoName = null;
    target.txtCallName = null;
    target.txtVideoStatus = null;
    target.txtCallStatus = null;
    target.llBigRemoteView = null;
    target.llSmallRemoteView = null;
    target.imgVisualcall = null;

    view7f0901ab.setOnClickListener(null);
    view7f0901ab = null;
    view7f0901ac.setOnClickListener(null);
    view7f0901ac = null;
    view7f0901ad.setOnClickListener(null);
    view7f0901ad = null;
    view7f090676.setOnClickListener(null);
    view7f090676 = null;
    view7f0900ca.setOnClickListener(null);
    view7f0900ca = null;
    view7f0902a2.setOnClickListener(null);
    view7f0902a2 = null;
    view7f0901b7.setOnClickListener(null);
    view7f0901b7 = null;
  }
}
