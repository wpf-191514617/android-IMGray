// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.packet;

import android.view.View;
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
import im.rightkinghts.ui.hviews.MryImageView;
import im.rightkinghts.ui.hviews.MryTextView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class BillDetailsActivity_ViewBinding implements Unbinder {
  private BillDetailsActivity target;

  private View view7f0901fe;

  private View view7f0901ff;

  private View view7f090200;

  private View view7f0901fd;

  private View view7f0901e5;

  @UiThread
  public BillDetailsActivity_ViewBinding(final BillDetailsActivity target, View source) {
    this.target = target;

    View view;
    target.ivIcon = Utils.findRequiredViewAsType(source, R.id.ivIcon, "field 'ivIcon'", ImageView.class);
    target.tvAmount = Utils.findRequiredViewAsType(source, R.id.tvAmount, "field 'tvAmount'", TextView.class);
    target.llIconView = Utils.findRequiredViewAsType(source, R.id.llIconView, "field 'llIconView'", LinearLayout.class);
    target.ivIcon2 = Utils.findRequiredViewAsType(source, R.id.ivIcon2, "field 'ivIcon2'", ImageView.class);
    target.tvAmount2 = Utils.findRequiredViewAsType(source, R.id.tvAmount2, "field 'tvAmount2'", TextView.class);
    target.llContainer = Utils.findRequiredViewAsType(source, R.id.llContainer, "field 'llContainer'", LinearLayout.class);
    target.tvRowName1 = Utils.findRequiredViewAsType(source, R.id.tvRowName1, "field 'tvRowName1'", MryTextView.class);
    target.tvRowAddress1 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress1, "field 'tvRowAddress1'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.ivRowCopy1, "field 'ivRowCopy1' and method 'onViewClicked'");
    target.ivRowCopy1 = Utils.castView(view, R.id.ivRowCopy1, "field 'ivRowCopy1'", MryImageView.class);
    view7f0901fe = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.tvRowName2 = Utils.findRequiredViewAsType(source, R.id.tvRowName2, "field 'tvRowName2'", MryTextView.class);
    target.tvRowAddress2 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress2, "field 'tvRowAddress2'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.ivRowCopy2, "field 'ivRowCopy2' and method 'onViewClicked'");
    target.ivRowCopy2 = Utils.castView(view, R.id.ivRowCopy2, "field 'ivRowCopy2'", MryImageView.class);
    view7f0901ff = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.tvRowName3 = Utils.findRequiredViewAsType(source, R.id.tvRowName3, "field 'tvRowName3'", MryTextView.class);
    target.tvRowAddress3 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress3, "field 'tvRowAddress3'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.ivRowCopy3, "field 'ivRowCopy3' and method 'onViewClicked'");
    target.ivRowCopy3 = Utils.castView(view, R.id.ivRowCopy3, "field 'ivRowCopy3'", MryImageView.class);
    view7f090200 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.tvRowName4 = Utils.findRequiredViewAsType(source, R.id.tvRowName4, "field 'tvRowName4'", MryTextView.class);
    target.tvRowAddress4 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress4, "field 'tvRowAddress4'", MryTextView.class);
    target.tvRowName5 = Utils.findRequiredViewAsType(source, R.id.tvRowName5, "field 'tvRowName5'", MryTextView.class);
    target.tvRowAddress5 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress5, "field 'tvRowAddress5'", MryTextView.class);
    target.rlRow6 = Utils.findRequiredViewAsType(source, R.id.rlRow6, "field 'rlRow6'", RelativeLayout.class);
    target.tvRowName6 = Utils.findRequiredViewAsType(source, R.id.tvRowName6, "field 'tvRowName6'", MryTextView.class);
    target.tvRowAddress6 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress6, "field 'tvRowAddress6'", MryTextView.class);
    target.tvRowName7 = Utils.findRequiredViewAsType(source, R.id.tvRowName7, "field 'tvRowName7'", MryTextView.class);
    target.tvRowAddress7 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress7, "field 'tvRowAddress7'", MryTextView.class);
    target.rlRow8 = Utils.findRequiredViewAsType(source, R.id.rlRow8, "field 'rlRow8'", RelativeLayout.class);
    target.tvRowName8 = Utils.findRequiredViewAsType(source, R.id.tvRowName8, "field 'tvRowName8'", MryTextView.class);
    target.tvRowAddress8 = Utils.findRequiredViewAsType(source, R.id.tvRowAddress8, "field 'tvRowAddress8'", MryTextView.class);
    target.llCurrencyContainer = Utils.findRequiredViewAsType(source, R.id.llCurrencyContainer, "field 'llCurrencyContainer'", LinearLayout.class);
    target.llCurrencyInfo1 = Utils.findRequiredViewAsType(source, R.id.llCurrencyInfo1, "field 'llCurrencyInfo1'", LinearLayout.class);
    target.rlCurrencyRow1 = Utils.findRequiredViewAsType(source, R.id.rlCurrencyRow1, "field 'rlCurrencyRow1'", RelativeLayout.class);
    target.rlCurrencyRow2 = Utils.findRequiredViewAsType(source, R.id.rlCurrencyRow2, "field 'rlCurrencyRow2'", RelativeLayout.class);
    target.rlCurrencyRow4 = Utils.findRequiredViewAsType(source, R.id.rlCurrencyRow4, "field 'rlCurrencyRow4'", RelativeLayout.class);
    target.rlCurrencyRow5 = Utils.findRequiredViewAsType(source, R.id.rlCurrencyRow5, "field 'rlCurrencyRow5'", RelativeLayout.class);
    target.tvRow1Name = Utils.findRequiredViewAsType(source, R.id.tvRow1Name, "field 'tvRow1Name'", TextView.class);
    target.tvRow1Info = Utils.findRequiredViewAsType(source, R.id.tvRow1Info, "field 'tvRow1Info'", MryTextView.class);
    target.tvRow2Name = Utils.findRequiredViewAsType(source, R.id.tvRow2Name, "field 'tvRow2Name'", TextView.class);
    target.tvRow2Info = Utils.findRequiredViewAsType(source, R.id.tvRow2Info, "field 'tvRow2Info'", MryTextView.class);
    target.tvRow3Name = Utils.findRequiredViewAsType(source, R.id.tvRow3Name, "field 'tvRow3Name'", TextView.class);
    target.tvRow3Info = Utils.findRequiredViewAsType(source, R.id.tvRow3Info, "field 'tvRow3Info'", MryTextView.class);
    target.tvRow4Name = Utils.findRequiredViewAsType(source, R.id.tvRow4Name, "field 'tvRow4Name'", TextView.class);
    target.tvRow4Info = Utils.findRequiredViewAsType(source, R.id.tvRow4Info, "field 'tvRow4Info'", MryTextView.class);
    target.tvRow5Name = Utils.findRequiredViewAsType(source, R.id.tvRow5Name, "field 'tvRow5Name'", TextView.class);
    target.tvRow5Info = Utils.findRequiredViewAsType(source, R.id.tvRow5Info, "field 'tvRow5Info'", MryTextView.class);
    target.tvRow6Name = Utils.findRequiredViewAsType(source, R.id.tvRow6Name, "field 'tvRow6Name'", TextView.class);
    target.tvRow6Info = Utils.findRequiredViewAsType(source, R.id.tvRow6Info, "field 'tvRow6Info'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.ivRow6Copy, "field 'ivRow6Copy' and method 'onViewClicked'");
    target.ivRow6Copy = Utils.castView(view, R.id.ivRow6Copy, "field 'ivRow6Copy'", MryImageView.class);
    view7f0901fd = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.tvRow7Name = Utils.findRequiredViewAsType(source, R.id.tvRow7Name, "field 'tvRow7Name'", TextView.class);
    target.tvRow7Info = Utils.findRequiredViewAsType(source, R.id.tvRow7Info, "field 'tvRow7Info'", MryTextView.class);
    target.tvRow8Name = Utils.findRequiredViewAsType(source, R.id.tvRow8Name, "field 'tvRow8Name'", TextView.class);
    target.tvRow8Info = Utils.findRequiredViewAsType(source, R.id.tvRow8Info, "field 'tvRow8Info'", MryTextView.class);
    target.tvRow9Name = Utils.findRequiredViewAsType(source, R.id.tvRow9Name, "field 'tvRow9Name'", TextView.class);
    target.tvRow9Info = Utils.findRequiredViewAsType(source, R.id.tvRow9Info, "field 'tvRow9Info'", MryTextView.class);
    target.tvRow10Name = Utils.findRequiredViewAsType(source, R.id.tvRow10Name, "field 'tvRow10Name'", TextView.class);
    target.tvRow10Info = Utils.findRequiredViewAsType(source, R.id.tvRow10Info, "field 'tvRow10Info'", MryTextView.class);
    target.tvRow11Name = Utils.findRequiredViewAsType(source, R.id.tvRow11Name, "field 'tvRow11Name'", TextView.class);
    target.tvRow11Info = Utils.findRequiredViewAsType(source, R.id.tvRow11Info, "field 'tvRow11Info'", MryTextView.class);
    target.llFiatContainer = Utils.findRequiredViewAsType(source, R.id.llFiatContainer, "field 'llFiatContainer'", LinearLayout.class);
    target.llFiatInfo1 = Utils.findRequiredViewAsType(source, R.id.llFiatInfo1, "field 'llFiatInfo1'", LinearLayout.class);
    target.tvFiatRow1Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow1Name, "field 'tvFiatRow1Name'", TextView.class);
    target.tvFiatRow1Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow1Info, "field 'tvFiatRow1Info'", MryTextView.class);
    target.tvFiatRow2Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow2Name, "field 'tvFiatRow2Name'", TextView.class);
    target.tvFiatRow2Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow2Info, "field 'tvFiatRow2Info'", MryTextView.class);
    target.tvFiatRow3Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow3Name, "field 'tvFiatRow3Name'", TextView.class);
    target.tvFiatRow3Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow3Info, "field 'tvFiatRow3Info'", MryTextView.class);
    target.tvFiatRow4Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow4Name, "field 'tvFiatRow4Name'", TextView.class);
    target.tvFiatRow4Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow4Info, "field 'tvFiatRow4Info'", MryTextView.class);
    target.tvFiatRow5Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow5Name, "field 'tvFiatRow5Name'", TextView.class);
    target.tvFiatRow5Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow5Info, "field 'tvFiatRow5Info'", MryTextView.class);
    target.tvFiatRow6Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow6Name, "field 'tvFiatRow6Name'", TextView.class);
    target.tvFiatRow6Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow6Info, "field 'tvFiatRow6Info'", MryTextView.class);
    target.tvFiatRow7Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow7Name, "field 'tvFiatRow7Name'", TextView.class);
    target.tvFiatRow7Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow7Info, "field 'tvFiatRow7Info'", MryTextView.class);
    target.tvFiatRow8Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow8Name, "field 'tvFiatRow8Name'", TextView.class);
    target.tvFiatRow8Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow8Info, "field 'tvFiatRow8Info'", MryTextView.class);
    target.tvFiatRow9Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow9Name, "field 'tvFiatRow9Name'", TextView.class);
    target.tvFiatRow9Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow9Info, "field 'tvFiatRow9Info'", MryTextView.class);
    target.tvFiatRow10Name = Utils.findRequiredViewAsType(source, R.id.tvFiatRow10Name, "field 'tvFiatRow10Name'", TextView.class);
    target.tvFiatRow10Info = Utils.findRequiredViewAsType(source, R.id.tvFiatRow10Info, "field 'tvFiatRow10Info'", MryTextView.class);
    view = Utils.findRequiredView(source, R.id.ivFiat5Copy, "method 'onViewClicked'");
    view7f0901e5 = view;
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
    BillDetailsActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.ivIcon = null;
    target.tvAmount = null;
    target.llIconView = null;
    target.ivIcon2 = null;
    target.tvAmount2 = null;
    target.llContainer = null;
    target.tvRowName1 = null;
    target.tvRowAddress1 = null;
    target.ivRowCopy1 = null;
    target.tvRowName2 = null;
    target.tvRowAddress2 = null;
    target.ivRowCopy2 = null;
    target.tvRowName3 = null;
    target.tvRowAddress3 = null;
    target.ivRowCopy3 = null;
    target.tvRowName4 = null;
    target.tvRowAddress4 = null;
    target.tvRowName5 = null;
    target.tvRowAddress5 = null;
    target.rlRow6 = null;
    target.tvRowName6 = null;
    target.tvRowAddress6 = null;
    target.tvRowName7 = null;
    target.tvRowAddress7 = null;
    target.rlRow8 = null;
    target.tvRowName8 = null;
    target.tvRowAddress8 = null;
    target.llCurrencyContainer = null;
    target.llCurrencyInfo1 = null;
    target.rlCurrencyRow1 = null;
    target.rlCurrencyRow2 = null;
    target.rlCurrencyRow4 = null;
    target.rlCurrencyRow5 = null;
    target.tvRow1Name = null;
    target.tvRow1Info = null;
    target.tvRow2Name = null;
    target.tvRow2Info = null;
    target.tvRow3Name = null;
    target.tvRow3Info = null;
    target.tvRow4Name = null;
    target.tvRow4Info = null;
    target.tvRow5Name = null;
    target.tvRow5Info = null;
    target.tvRow6Name = null;
    target.tvRow6Info = null;
    target.ivRow6Copy = null;
    target.tvRow7Name = null;
    target.tvRow7Info = null;
    target.tvRow8Name = null;
    target.tvRow8Info = null;
    target.tvRow9Name = null;
    target.tvRow9Info = null;
    target.tvRow10Name = null;
    target.tvRow10Info = null;
    target.tvRow11Name = null;
    target.tvRow11Info = null;
    target.llFiatContainer = null;
    target.llFiatInfo1 = null;
    target.tvFiatRow1Name = null;
    target.tvFiatRow1Info = null;
    target.tvFiatRow2Name = null;
    target.tvFiatRow2Info = null;
    target.tvFiatRow3Name = null;
    target.tvFiatRow3Info = null;
    target.tvFiatRow4Name = null;
    target.tvFiatRow4Info = null;
    target.tvFiatRow5Name = null;
    target.tvFiatRow5Info = null;
    target.tvFiatRow6Name = null;
    target.tvFiatRow6Info = null;
    target.tvFiatRow7Name = null;
    target.tvFiatRow7Info = null;
    target.tvFiatRow8Name = null;
    target.tvFiatRow8Info = null;
    target.tvFiatRow9Name = null;
    target.tvFiatRow9Info = null;
    target.tvFiatRow10Name = null;
    target.tvFiatRow10Info = null;

    view7f0901fe.setOnClickListener(null);
    view7f0901fe = null;
    view7f0901ff.setOnClickListener(null);
    view7f0901ff = null;
    view7f090200.setOnClickListener(null);
    view7f090200 = null;
    view7f0901fd.setOnClickListener(null);
    view7f0901fd = null;
    view7f0901e5.setOnClickListener(null);
    view7f0901e5 = null;
  }
}
