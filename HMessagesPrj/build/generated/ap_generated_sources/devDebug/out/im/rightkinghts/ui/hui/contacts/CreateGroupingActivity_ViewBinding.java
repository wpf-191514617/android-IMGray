// Generated code from Butter Knife. Do not modify!
package im.rightkinghts.ui.hui.contacts;

import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.CallSuper;
import androidx.annotation.UiThread;
import butterknife.Unbinder;
import butterknife.internal.DebouncingOnClickListener;
import butterknife.internal.Utils;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.MryEditText;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;
import java.lang.IllegalStateException;
import java.lang.Override;

public class CreateGroupingActivity_ViewBinding implements Unbinder {
  private CreateGroupingActivity target;

  private View view7f090219;

  private View view7f0905b5;

  @UiThread
  public CreateGroupingActivity_ViewBinding(final CreateGroupingActivity target, View source) {
    this.target = target;

    View view;
    target.mEtGroupName = Utils.findRequiredViewAsType(source, R.id.et_group_name, "field 'mEtGroupName'", MryEditText.class);
    view = Utils.findRequiredView(source, R.id.iv_clear, "field 'mIvClear' and method 'onViewClicked'");
    target.mIvClear = Utils.castView(view, R.id.iv_clear, "field 'mIvClear'", ImageView.class);
    view7f090219 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.mFlGroupName = Utils.findRequiredViewAsType(source, R.id.fl_group_name, "field 'mFlGroupName'", FrameLayout.class);
    view = Utils.findRequiredView(source, R.id.tv_add_user, "field 'mTvAddUser' and method 'onViewClicked'");
    target.mTvAddUser = Utils.castView(view, R.id.tv_add_user, "field 'mTvAddUser'", TextView.class);
    view7f0905b5 = view;
    view.setOnClickListener(new DebouncingOnClickListener() {
      @Override
      public void doClick(View p0) {
        target.onViewClicked(p0);
      }
    });
    target.mRvUsers = Utils.findRequiredViewAsType(source, R.id.rv_users, "field 'mRvUsers'", RecyclerListView.class);
    target.mTvChar = Utils.findRequiredViewAsType(source, R.id.tv_char, "field 'mTvChar'", MryTextView.class);
    target.mSideBar = Utils.findRequiredViewAsType(source, R.id.sideBar, "field 'mSideBar'", SideBar.class);
    target.mLlNotSupportEmojiTips = Utils.findRequiredViewAsType(source, R.id.ll_not_support_emoji_tips, "field 'mLlNotSupportEmojiTips'", LinearLayout.class);
    target.mLlContainer = Utils.findRequiredViewAsType(source, R.id.ll_container, "field 'mLlContainer'", LinearLayout.class);
  }

  @Override
  @CallSuper
  public void unbind() {
    CreateGroupingActivity target = this.target;
    if (target == null) throw new IllegalStateException("Bindings already cleared.");
    this.target = null;

    target.mEtGroupName = null;
    target.mIvClear = null;
    target.mFlGroupName = null;
    target.mTvAddUser = null;
    target.mRvUsers = null;
    target.mTvChar = null;
    target.mSideBar = null;
    target.mLlNotSupportEmojiTips = null;
    target.mLlContainer = null;

    view7f090219.setOnClickListener(null);
    view7f090219 = null;
    view7f0905b5.setOnClickListener(null);
    view7f0905b5 = null;
  }
}
