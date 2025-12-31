// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.packet;

import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class RedpktSendActivity_ViewBinding implements Unbinder {
  private RedpktSendActivity target;

  @UiThread
  public RedpktSendActivity_ViewBinding(RedpktSendActivity target, View source) {
    this.target = target;

    target.tvRpkPromet = Utils.findRequiredViewAsType(source, R.id.tv_rpk_promet, "field 'tvRpkPromet'", MryTextView.class);
    target.etRedPacketAmount = Utils.findRequiredViewAsType(source, R.id.et_red_packet_amount, "field 'etRedPacketAmount'", EditText.class);
    target.tvRedPacketAmountHint = Utils.findRequiredViewAsType(source, R.id.tv_red_packet_amount_hint, "field 'tvRedPacketAmountHint'", TextView.class);
    target.tvRedPacketUnit = Utils.findRequiredViewAsType(source, R.id.tv_red_packet_unit, "field 'tvRedPacketUnit'", MryTextView.class);
    target.llAmountLayout = Utils.findRequiredViewAsType(source, R.id.ll_amount_layout, "field 'llAmountLayout'", LinearLayout.class);
    target.etRedPacketGreet = Utils.findRequiredViewAsType(source, R.id.et_red_packet_greet, "field 'etRedPacketGreet'", EditText.class);
    target.tvRedPacketGreetHint = Utils.findRequiredViewAsType(source, R.id.tv_red_packet_greet_hint, "field 'tvRedPacketGreetHint'", TextView.class);
    target.llRemarkLayout = Utils.findRequiredViewAsType(source, R.id.ll_remark_layout, "field 'llRemarkLayout'", LinearLayout.class);
    target.tvAmountShowView = Utils.findRequiredViewAsType(source, R.id.tv_amount_show_view, "field 'tvAmountShowView'", TextView.class);
    target.tvAmountShowUnit = Utils.findRequiredViewAsType(source, R.id.tv_amount_show_unit, "field 'tvAmountShowUnit'", MryTextView.class);
    target.flAmountShowLayout = Utils.findRequiredViewAsType(source, R.id.fl_amount_show_layout, "field 'flAmountShowLayout'", FrameLayout.class);
    target.btnRedPacketSend = Utils.findRequiredViewAsType(source, R.id.btn_red_packet_send, "field 'btnRedPacketSend'", Button.class);
    target.tvTimeOutDesc = Utils.findRequiredViewAsType(source, R.id.tv_time_out_desc, "field 'tvTimeOutDesc'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    RedpktSendActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.tvRpkPromet = null;
    target.etRedPacketAmount = null;
    target.tvRedPacketAmountHint = null;
    target.tvRedPacketUnit = null;
    target.llAmountLayout = null;
    target.etRedPacketGreet = null;
    target.tvRedPacketGreetHint = null;
    target.llRemarkLayout = null;
    target.tvAmountShowView = null;
    target.tvAmountShowUnit = null;
    target.flAmountShowLayout = null;
    target.btnRedPacketSend = null;
    target.tvTimeOutDesc = null;
  }
}
