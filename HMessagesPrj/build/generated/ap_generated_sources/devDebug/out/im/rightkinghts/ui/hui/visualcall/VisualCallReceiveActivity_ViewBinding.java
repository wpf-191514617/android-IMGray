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

public class VisualCallReceiveActivity_ViewBinding implements Unbinder {
  private VisualCallReceiveActivity target;

  private View view7f0901ab;

  private View view7f0901ad;

  private View view7f0901b7;

  private View view7f090676;

  private View view7f0901ac;

  private View view7f0901af;

  private View view7f0900ca;

  private View view7f0902a2;

  private View view7f090241;

  @UiThread
  public VisualCallReceiveActivity_ViewBinding(VisualCallReceiveActivity target) {
    this(target, target.getWindow().getDecorView());
  }

  @UiThread
  public VisualCallReceiveActivity_ViewBinding(final VisualCallReceiveActivity target,
      View source) {
    this.target = target;

    View view;
    view = Utils.findRequiredView(source, R.id.img_operate_a, "field 'imgOperateA' and method 'onViewClicked'");
    target.imgOperateA = Utils.castView(view, R.id.img_operate_a, "field 'imgOperateA'", ImageView.class);
    view7f0901ab = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.linOperateA = Utils.findRequiredViewAsType(source, R.id.lin_operate_a, "field 'linOperateA'", LinearLayout.class);
    target.linOperateB = Utils.findRequiredViewAsType(source, R.id.lin_operate_b, "field 'linOperateB'", LinearLayout.class);
    view = Utils.findRequiredView(source, R.id.img_operate_c, "field 'imgOperateC' and method 'onViewClicked'");
    target.imgOperateC = Utils.castView(view, R.id.img_operate_c, "field 'imgOperateC'", ImageView.class);
    view7f0901ad = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.linOperateC = Utils.findRequiredViewAsType(source, R.id.lin_operate_c, "field 'linOperateC'", LinearLayout.class);
    target.relVideoUser = Utils.findRequiredViewAsType(source, R.id.rel_video_user, "field 'relVideoUser'", RelativeLayout.class);
    target.imgVideoUserHead = Utils.findRequiredViewAsType(source, R.id.img_video_user_head, "field 'imgVideoUserHead'", BackupImageView.class);
    target.txtVideoName = Utils.findRequiredViewAsType(source, R.id.txt_video_name, "field 'txtVideoName'", TextView.class);
    target.txtVideoStatus = Utils.findRequiredViewAsType(source, R.id.txt_video_status, "field 'txtVideoStatus'", ColorTextView.class);
    view = Utils.findRequiredView(source, R.id.img_visualcall, "field 'imgVisualcall' and method 'onViewClicked'");
    target.imgVisualcall = Utils.castView(view, R.id.img_visualcall, "field 'imgVisualcall'", ImageView.class);
    view7f0901b7 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.imgUserHead = Utils.findRequiredViewAsType(source, R.id.img_user_head, "field 'imgUserHead'", BackupImageView.class);
    target.txtCallName = Utils.findRequiredViewAsType(source, R.id.txt_call_name, "field 'txtCallName'", TextView.class);
    target.txtCallStatus = Utils.findRequiredViewAsType(source, R.id.txt_call_status, "field 'txtCallStatus'", ColorTextView.class);
    target.relVoiceUser = Utils.findRequiredViewAsType(source, R.id.rel_voice_user, "field 'relVoiceUser'", RelativeLayout.class);
    target.chartContentUserlist = Utils.findRequiredViewAsType(source, R.id.chart_content_userlist, "field 'chartContentUserlist'", RecyclerView.class);
    view = Utils.findRequiredView(source, R.id.txt_pre_change_to_voice, "field 'txtPreChangeToVoice' and method 'onViewClicked'");
    target.txtPreChangeToVoice = Utils.castView(view, R.id.txt_pre_change_to_voice, "field 'txtPreChangeToVoice'", ColorTextView.class);
    view7f090676 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.txtVisualcallStatus = Utils.findRequiredViewAsType(source, R.id.txt_visualcall_status, "field 'txtVisualcallStatus'", ColorTextView.class);
    target.txtOperateA = Utils.findRequiredViewAsType(source, R.id.txt_operate_a, "field 'txtOperateA'", ColorTextView.class);
    view = Utils.findRequiredView(source, R.id.img_operate_b, "field 'imgOperateB' and method 'onViewClicked'");
    target.imgOperateB = Utils.castView(view, R.id.img_operate_b, "field 'imgOperateB'", ImageView.class);
    view7f0901ac = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.txtOperateB = Utils.findRequiredViewAsType(source, R.id.txt_operate_b, "field 'txtOperateB'", ColorTextView.class);
    target.txtOperateC = Utils.findRequiredViewAsType(source, R.id.txt_operate_c, "field 'txtOperateC'", ColorTextView.class);
    target.relVisualCallA = Utils.findRequiredViewAsType(source, R.id.rel_visual_call_a, "field 'relVisualCallA'", LinearLayout.class);
    target.linPreRefuse = Utils.findRequiredViewAsType(source, R.id.lin_pre_refuse, "field 'linPreRefuse'", LinearLayout.class);
    view = Utils.findRequiredView(source, R.id.img_pre_receive, "field 'imgPreReceive' and method 'onViewClicked'");
    target.imgPreReceive = Utils.castView(view, R.id.img_pre_receive, "field 'imgPreReceive'", ImageView.class);
    view7f0901af = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.linPreReceive = Utils.findRequiredViewAsType(source, R.id.lin_pre_receive, "field 'linPreReceive'", LinearLayout.class);
    target.relVisualCallB = Utils.findRequiredViewAsType(source, R.id.rel_visual_call_b, "field 'relVisualCallB'", RelativeLayout.class);
    target.rootView = Utils.findRequiredViewAsType(source, R.id.root_view, "field 'rootView'", RelativeLayout.class);
    view = Utils.findRequiredView(source, R.id.chart_video_container, "field 'chartVideoContainer' and method 'onViewClicked'");
    target.chartVideoContainer = Utils.castView(view, R.id.chart_video_container, "field 'chartVideoContainer'", DragFrameLayout.class);
    view7f0900ca = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.ll_big_window, "field 'llBigWindow' and method 'onViewClicked'");
    target.llBigWindow = Utils.castView(view, R.id.ll_big_window, "field 'llBigWindow'", LinearLayout.class);
    view7f0902a2 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.chrVisualcallTime = Utils.findRequiredViewAsType(source, R.id.chr_visualcall_time, "field 'chrVisualcallTime'", Chronometer.class);
    target.txtTip = Utils.findRequiredViewAsType(source, R.id.txt_tip, "field 'txtTip'", TextView.class);
    view = Utils.findRequiredView(source, R.id.iv_pre_refuse, "field 'ivPreRefuse' and method 'onViewClicked'");
    target.ivPreRefuse = Utils.castView(view, R.id.iv_pre_refuse, "field 'ivPreRefuse'", ImageView.class);
    view7f090241 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.txtMask = Utils.findRequiredViewAsType(source, R.id.txt_mask, "field 'txtMask'", TextView.class);
    target.llBigRemoteView = Utils.findRequiredViewAsType(source, R.id.ll_big_remote_view, "field 'llBigRemoteView'", LinearLayout.class);
    target.llSmallRemoteView = Utils.findRequiredViewAsType(source, R.id.ll_small_remote_view, "field 'llSmallRemoteView'", LinearLayout.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    VisualCallReceiveActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.imgOperateA = null;
    target.linOperateA = null;
    target.linOperateB = null;
    target.imgOperateC = null;
    target.linOperateC = null;
    target.relVideoUser = null;
    target.imgVideoUserHead = null;
    target.txtVideoName = null;
    target.txtVideoStatus = null;
    target.imgVisualcall = null;
    target.imgUserHead = null;
    target.txtCallName = null;
    target.txtCallStatus = null;
    target.relVoiceUser = null;
    target.chartContentUserlist = null;
    target.txtPreChangeToVoice = null;
    target.txtVisualcallStatus = null;
    target.txtOperateA = null;
    target.imgOperateB = null;
    target.txtOperateB = null;
    target.txtOperateC = null;
    target.relVisualCallA = null;
    target.linPreRefuse = null;
    target.imgPreReceive = null;
    target.linPreReceive = null;
    target.relVisualCallB = null;
    target.rootView = null;
    target.chartVideoContainer = null;
    target.llBigWindow = null;
    target.chrVisualcallTime = null;
    target.txtTip = null;
    target.ivPreRefuse = null;
    target.txtMask = null;
    target.llBigRemoteView = null;
    target.llSmallRemoteView = null;

    view7f0901ab.setOnClickListener(null);
    view7f0901ab = null;
    view7f0901ad.setOnClickListener(null);
    view7f0901ad = null;
    view7f0901b7.setOnClickListener(null);
    view7f0901b7 = null;
    view7f090676.setOnClickListener(null);
    view7f090676 = null;
    view7f0901ac.setOnClickListener(null);
    view7f0901ac = null;
    view7f0901af.setOnClickListener(null);
    view7f0901af = null;
    view7f0900ca.setOnClickListener(null);
    view7f0900ca = null;
    view7f0902a2.setOnClickListener(null);
    view7f0902a2 = null;
    view7f090241.setOnClickListener(null);
    view7f090241 = null;
  }
}
