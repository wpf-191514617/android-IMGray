// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.transfer;

import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class TransferStatusActivity_ViewBinding implements Unbinder {
  private TransferStatusActivity target;

  private View view7f0900a9;

  private View view7f0905ad;

  @UiThread
  public TransferStatusActivity_ViewBinding(final TransferStatusActivity target, View source) {
    this.target = target;

    View view;
    target.ivTransferStateImg = Utils.findRequiredViewAsType(source, R.id.ivTransferStateImg, "field 'ivTransferStateImg'", ImageView.class);
    target.tvTransferStateText = Utils.findRequiredViewAsType(source, R.id.tvTransferStateText, "field 'tvTransferStateText'", TextView.class);
    target.tvTransferAmount = Utils.findRequiredViewAsType(source, R.id.tvTransferAmount, "field 'tvTransferAmount'", MryTextView.class);
    target.tvHongbaoType = Utils.findRequiredViewAsType(source, R.id.tvHongbaoType, "field 'tvHongbaoType'", TextView.class);
    view = Utils.findRequiredView(source, R.id.btnTransferStateButton, "field 'btnTransferStateButton' and method 'onClick'");
    target.btnTransferStateButton = Utils.castView(view, R.id.btnTransferStateButton, "field 'btnTransferStateButton'", MryRoundButton.class);
    view7f0900a9 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.tvWallet, "field 'tvWallet' and method 'onClick'");
    target.tvWallet = Utils.castView(view, R.id.tvWallet, "field 'tvWallet'", TextView.class);
    view7f0905ad = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.tvRefuseTransfer = Utils.findRequiredViewAsType(source, R.id.tvRefuseTransfer, "field 'tvRefuseTransfer'", TextView.class);
    target.llTransferAboutLayout = Utils.findRequiredViewAsType(source, R.id.llTransferAboutLayout, "field 'llTransferAboutLayout'", LinearLayout.class);
    target.tvTransferTime = Utils.findRequiredViewAsType(source, R.id.tvTransferTime, "field 'tvTransferTime'", TextView.class);
    target.tvActionTime = Utils.findRequiredViewAsType(source, R.id.tvActionTime, "field 'tvActionTime'", TextView.class);
    target.tvRemarks = Utils.findRequiredViewAsType(source, R.id.tvRemarks, "field 'tvRemarks'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    TransferStatusActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.ivTransferStateImg = null;
    target.tvTransferStateText = null;
    target.tvTransferAmount = null;
    target.tvHongbaoType = null;
    target.btnTransferStateButton = null;
    target.tvWallet = null;
    target.tvRefuseTransfer = null;
    target.llTransferAboutLayout = null;
    target.tvTransferTime = null;
    target.tvActionTime = null;
    target.tvRemarks = null;

    view7f0900a9.setOnClickListener(null);
    view7f0900a9 = null;
    view7f0905ad.setOnClickListener(null);
    view7f0905ad = null;
  }
}
