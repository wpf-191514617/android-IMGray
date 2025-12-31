package im.rightkinghts.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Collections;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hui.login.LoginContronllerActivity;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2020/5/28 17:41
 * @description: 添加账号界面
 */

public class AddAccountActivity extends BaseFragment {

    private RecyclerListView listView;
    private ListAdapter listAdapter;

    @Override
    public View createView(Context context) {
        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_add_account, null);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initList();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString(R.string.AddAccount2));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    private void initList() {
        MryTextView tvTips = fragmentView.findViewById(R.id.tv_action_tips);
        tvTips.setText(LocaleController.getString("ActionTips", R.string.TouchTips));

        listView = fragmentView.findViewById(R.id.listView);
        listView.setLayoutManager(new LinearLayoutManager(getParentActivity()));
        DividerItemDecoration divider = new DividerItemDecoration(getParentActivity(), DividerItemDecoration.VERTICAL);
        divider.setDrawable(getParentActivity().getResources().getDrawable(R.drawable.shape_transaction_list_divider));
        listView.addItemDecoration(divider);
        listView.setAdapter(listAdapter = new ListAdapter());
        listView.setOnItemClickListener((view, position) -> {
            if (position == listAdapter.getItemCount() - 1) {
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                    int freeAccount = -1;
                    for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                        if (!UserConfig.getInstance(a).isClientActivated()) {
                            freeAccount = a;
                            break;
                        }
                    }
                    if (freeAccount >= 0) {
                        presentFragment(new LoginContronllerActivity(freeAccount), true);
                    }
                } else {
                    ToastUtils.show(LocaleController.getString(R.string.visual_call_stop_add_account));
                }
            } else {
                int accountNumber = listAdapter.getAccountNumber(position);
                if (accountNumber != -1) {
                    ((LaunchActivity) getParentActivity()).switchToAccount(accountNumber, true);
                }
            }
        });
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {
        private ArrayList<Integer> accountNumbers = new ArrayList<>();

        public ListAdapter() {
            resetItems();
        }

        private void resetItems() {
            accountNumbers.clear();
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (UserConfig.getInstance(a).isClientActivated()) {
                    accountNumbers.add(a);
                }
            }
            Collections.sort(accountNumbers, (o1, o2) -> {
                long l1 = UserConfig.getInstance(o1).loginTime;
                long l2 = UserConfig.getInstance(o2).loginTime;
                if (l1 > l2) {
                    return 1;
                } else if (l1 < l2) {
                    return -1;
                }
                return 0;
            });

        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            return true;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            switch (viewType) {
                case 0:
                    view = LayoutInflater.from(getParentActivity()).inflate(R.layout.item_login_account, parent, false);
                    break;
                case 1:
                    view = LayoutInflater.from(getParentActivity()).inflate(R.layout.item_add_account, parent, false);
                    break;
            }
            view.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            if (holder.getItemViewType() == 0) {
                BackupImageView ivAvatar = holder.itemView.findViewById(R.id.iv_avatar);
                MryTextView tvPhone = holder.itemView.findViewById(R.id.tv_phone);
                MryTextView tvCurrent = holder.itemView.findViewById(R.id.tv_current);
                tvCurrent.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(2), 0xFFEDF9FF));
                tvCurrent.setText(LocaleController.getString("Currently used", R.string.CurrentUsed));
                TLRPC.User user = UserConfig.getInstance(accountNumbers.get(position)).getCurrentUser();
                if (user != null) {
                    ivAvatar.setRoundRadius(AndroidUtilities.dp(7.5f));
                    AvatarDrawable drawable = new AvatarDrawable();
                    drawable.setInfo(user);
                    ivAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", drawable, user);
                    tvPhone.setText(UserObject.getName(user));
                    tvCurrent.setVisibility(user.id == getUserConfig().getClientUserId() ? View.VISIBLE : View.GONE);
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == getItemCount() - 1) {
                return 1;
            }
            return 0;
        }

        @Override
        public int getItemCount() {
            int count = 1;
            count += accountNumbers.size();
            return count;
        }

        public int getAccountNumber(int position) {
            if (position != getItemCount() - 1) {
                return accountNumbers.get(position);
            }
            return -1;
        }
    }
}
