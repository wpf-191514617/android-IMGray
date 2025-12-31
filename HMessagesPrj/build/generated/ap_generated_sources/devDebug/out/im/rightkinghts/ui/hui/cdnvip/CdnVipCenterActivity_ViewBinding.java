// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.cdnvip;

import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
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

public class CdnVipCenterActivity_ViewBinding implements Unbinder {
  private CdnVipCenterActivity target;

  private View view7f090096;

  @UiThread
  public CdnVipCenterActivity_ViewBinding(final CdnVipCenterActivity target, View source) {
    this.target = target;

    View view;
    target.actionBarContainer = Utils.findRequiredViewAsType(source, R.id.actionBarContainer, "field 'actionBarContainer'", FrameLayout.class);
    target.ivAvatar = Utils.findRequiredViewAsType(source, R.id.ivAvatar, "field 'ivAvatar'", BackupImageView.class);
    target.tvUserName = Utils.findRequiredViewAsType(source, R.id.tvUserName, "field 'tvUserName'", MryTextView.class);
    target.llBottom = Utils.findRequiredView(source, R.id.llBottom, "field 'llBottom'");
    target.ivBgTop = Utils.findRequiredViewAsType(source, R.id.ivBgTop, "field 'ivBgTop'", ImageView.class);
    target.ivBgBottom = Utils.findRequiredViewAsType(source, R.id.ivBgBottom, "field 'ivBgBottom'", ImageView.class);
    target.tvVipTop = Utils.findRequiredViewAsType(source, R.id.tvVipTop, "field 'tvVipTop'", MryTextView.class);
    target.tvStatusOrTime = Utils.findRequiredViewAsType(source, R.id.tvStatusOrTime, "field 'tvStatusOrTime'", MryTextView.class);
    target.card = Utils.findRequiredView(source, R.id.card, "field 'card'");
    target.tvTime = Utils.findRequiredViewAsType(source, R.id.tvTime, "field 'tvTime'", MryTextView.class);
    target.tvUnitPrice = Utils.findRequiredViewAsType(source, R.id.tvUnitPrice, "field 'tvUnitPrice'", MryTextView.class);
    target.tvTips = Utils.findRequiredViewAsType(source, R.id.tvTips, "field 'tvTips'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.btn, "field 'btn' and method 'onClick'");
    target.btn = Utils.castView(view, R.id.btn, "field 'btn'", MryTextView.class);
    view7f090096 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.tvTeQuan = Utils.findRequiredViewAsType(source, R.id.tvTeQuan, "field 'tvTeQuan'", MryTextView.class);
    target.rv = Utils.findRequiredViewAsType(source, R.id.rv, "field 'rv'", RecyclerListView.class);
    target.tvBottomTips = Utils.findRequiredViewAsType(source, R.id.tvBottomTips, "field 'tvBottomTips'", TextView.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    CdnVipCenterActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.actionBarContainer = null;
    target.ivAvatar = null;
    target.tvUserName = null;
    target.llBottom = null;
    target.ivBgTop = null;
    target.ivBgBottom = null;
    target.tvVipTop = null;
    target.tvStatusOrTime = null;
    target.card = null;
    target.tvTime = null;
    target.tvUnitPrice = null;
    target.tvTips = null;
    target.btn = null;
    target.tvTeQuan = null;
    target.rv = null;
    target.tvBottomTips = null;

    view7f090096.setOnClickListener(null);
    view7f090096 = null;
  }
}
