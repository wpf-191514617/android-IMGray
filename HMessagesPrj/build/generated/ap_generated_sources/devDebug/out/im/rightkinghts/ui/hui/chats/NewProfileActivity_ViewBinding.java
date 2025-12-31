// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.chats;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import java.lang.IllegalStateException;
import java.lang.Override;

public class NewProfileActivity_ViewBinding implements Unbinder {
  private NewProfileActivity target;

  private View view7f0905b3;

  private View view7f090638;

  private View view7f090635;

  @UiThread
  public NewProfileActivity_ViewBinding(final NewProfileActivity target, View source) {
    this.target = target;

    View view;
    target.listView = Utils.findRequiredViewAsType(source, R.id.listview, "field 'listView'", RecyclerListView.class);
    view = Utils.findRequiredView(source, R.id.tv_add_friend, "field 'tvAddFriend' and method 'onClick'");
    target.tvAddFriend = Utils.castView(view, R.id.tv_add_friend, "field 'tvAddFriend'", TextView.class);
    view7f0905b3 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.tv_send_message, "field 'tvSendMessage' and method 'onClick'");
    target.tvSendMessage = Utils.castView(view, R.id.tv_send_message, "field 'tvSendMessage'", TextView.class);
    view7f090638 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    view = Utils.findRequiredView(source, R.id.tv_secret_chat, "field 'tvSecretChat' and method 'onClick'");
    target.tvSecretChat = Utils.castView(view, R.id.tv_secret_chat, "field 'tvSecretChat'", TextView.class);
    view7f090635 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onClick(p0);
      }
    });
    target.mLlBottomBtn = Utils.findRequiredViewAsType(source, R.id.ll_bottom_btn, "field 'mLlBottomBtn'", LinearLayout.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    NewProfileActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.listView = null;
    target.tvAddFriend = null;
    target.tvSendMessage = null;
    target.tvSecretChat = null;
    target.mLlBottomBtn = null;

    view7f0905b3.setOnClickListener(null);
    view7f0905b3 = null;
    view7f090638.setOnClickListener(null);
    view7f090638 = null;
    view7f090635.setOnClickListener(null);
    view7f090635 = null;
  }
}
