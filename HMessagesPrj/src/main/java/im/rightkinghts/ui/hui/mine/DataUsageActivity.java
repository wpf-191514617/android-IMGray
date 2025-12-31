package im.rightkinghts.ui.hui.mine;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.CheckBoxCell;
import im.rightkinghts.ui.cells.HeaderCell;
import im.rightkinghts.ui.cells.ShadowSectionCell;
import im.rightkinghts.ui.cells.TextInfoPrivacyCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hcells.MryTextCheckCell;
import im.rightkinghts.ui.hcells.TextSettingCell;
import im.rightkinghts.ui.hviews.dialogs.XDialog;
import im.rightkinghts.ui.hviews.dialogs.XDialogStyle;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/30 18:57
 * ModuleName:
 * Description:
 */
public class DataUsageActivity extends BaseFragment {

    private Context mContext;

    private int rowCount;
    private int emptyRow;
    private int contacstSectionRow;
    private int sycnContactsRow;
    private int syncContactsDetailRow;
    private int recommendBusyContactRow;
    private int recommenBusyContactsDetailRow;

    private int dialogSectionRow;
    private int deleteDraftRow;
    private int dialogSectionEmptyRow;

    private int paySectionRow;
    private int deletePayInfoRow;
    private int deletePayInfoDetailRow;
    private int secureSectionRow;
    private int linkReviewRow;
    private int likReviewDetailRow;

    private void updateRows() {
        rowCount = 0;
        emptyRow = rowCount++;
        contacstSectionRow = rowCount++;
        sycnContactsRow = rowCount++;
        syncContactsDetailRow = rowCount++;
        recommendBusyContactRow = rowCount++;
        recommenBusyContactsDetailRow = rowCount++;

        dialogSectionRow = rowCount++;
        deleteDraftRow = rowCount++;
        dialogSectionEmptyRow = rowCount++;

        paySectionRow = -1;
        deletePayInfoRow = -1;
        deletePayInfoDetailRow = -1;

        secureSectionRow = rowCount++;
        linkReviewRow = rowCount++;
        likReviewDetailRow = rowCount++;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("DataUsageSetting", R.string.DataUsageSetting));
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

    private boolean currentSync;
    private boolean newSync;
    private boolean currentSuggest;
    private boolean newSuggest;

    @Override
    public boolean onFragmentCreate() {
        currentSync = newSync = getUserConfig().syncContacts;
        currentSuggest = newSuggest = getUserConfig().suggestContacts;
        updateRows();
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();

        if (currentSync != newSync) {
            getUserConfig().syncContacts = newSync;
            getUserConfig().saveConfig(false);
            if (newSync) {
                getContactsController().forceImportContacts();
                if (getParentActivity() != null) {
                    ToastUtils.show(R.string.SyncContactsAdded);
                }
            }
        }

        if (newSuggest != currentSuggest) {
            if (!newSuggest) {
                getMediaDataController().clearTopPeers();
            }
            getUserConfig().suggestContacts = newSuggest;
            getUserConfig().saveConfig(false);
            TLRPC.TL_contacts_toggleTopPeers req = new TLRPC.TL_contacts_toggleTopPeers();
            req.enabled = newSuggest;
            getConnectionsManager().sendRequest(req, (response, error) -> {

            });
        }
    }

    @Override
    public View createView(Context context) {
        this.mContext = context;
        fragmentView = LayoutInflater.from(mContext).inflate(R.layout.activity_listview_layout, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        initActionBar();
        initList();
        return fragmentView;
    }

    private RecyclerListView listView;
    private ListAdapter adapter;

    private AlertDialog progressDialog;
    private boolean[] clear = new boolean[2];

    private void initList() {
        listView = fragmentView.findViewById(R.id.listview);
        listView.setLayoutManager(new LinearLayoutManager(mContext));
        adapter = new ListAdapter();
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new RecyclerListView.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                if (position == sycnContactsRow) {
                    newSync = !newSync;
                    if (view instanceof MryTextCheckCell) {
                        ((MryTextCheckCell) view).setChecked(newSync);
                    }
                } else if (position == recommendBusyContactRow) {
                    final MryTextCheckCell cell = (MryTextCheckCell) view;
                    if (newSuggest) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
                        builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                        builder.setMessage(LocaleController.getString("SuggestContactsAlert", R.string.SuggestContactsAlert));
                        builder.setPositiveButton(LocaleController.getString("MuteDisable", R.string.MuteDisable), (dialogInterface, i) -> {
                            TLRPC.TL_payments_clearSavedInfo req = new TLRPC.TL_payments_clearSavedInfo();
                            req.credentials = clear[1];
                            req.info = clear[0];
                            getUserConfig().tmpPassword = null;
                            getUserConfig().saveConfig(false);
                            getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                                newSuggest = !newSuggest;
                                cell.setChecked(newSuggest);
                            }));
                        });
                        builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                        showDialog(builder.create());
                    } else {
                        newSuggest = !newSuggest;
                        cell.setChecked(newSuggest);
                    }
                } else if (position == deleteDraftRow) {
                    XDialog.Builder builder = new XDialog.Builder(getParentActivity());
                    builder.setStyle(XDialogStyle.IOS);
                    builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
                    builder.setMessage(LocaleController.getString("AreYouSureClearDrafts", R.string.AreYouSureClearDrafts));
                    builder.setPositiveButton(LocaleController.getString("Delete", R.string.Delete), (dialogInterface, i) -> {
                        TLRPC.TL_messages_clearAllDrafts req = new TLRPC.TL_messages_clearAllDrafts();
                        getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> getMediaDataController().clearAllDrafts()));
                    });
                    builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                    showDialog(builder.create());

                } else if (position == deletePayInfoRow) {
                    BottomSheet.Builder builder = new BottomSheet.Builder(getParentActivity());
                    builder.setApplyTopPadding(false);
                    builder.setApplyBottomPadding(false);
                    LinearLayout linearLayout = new LinearLayout(getParentActivity());
                    linearLayout.setOrientation(LinearLayout.VERTICAL);
                    for (int a = 0; a < 2; a++) {
                        String name = null;
                        if (a == 0) {
                            name = LocaleController.getString("PrivacyClearShipping", R.string.PrivacyClearShipping);
                        } else if (a == 1) {
                            name = LocaleController.getString("PrivacyClearPayment", R.string.PrivacyClearPayment);
                        }
                        clear[a] = true;
                        CheckBoxCell checkBoxCell = new CheckBoxCell(getParentActivity(), 1, 21);
                        checkBoxCell.setTag(a);
                        checkBoxCell.setBackgroundDrawable(Theme.getSelectorDrawable(false));
                        linearLayout.addView(checkBoxCell, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 50));
                        checkBoxCell.setText(name, null, true, true);
                        checkBoxCell.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
                        checkBoxCell.setOnClickListener(v -> {
                            CheckBoxCell cell = (CheckBoxCell) v;
                            int num = (Integer) cell.getTag();
                            clear[num] = !clear[num];
                            cell.setChecked(clear[num], true);
                        });
                    }
                    BottomSheet.BottomSheetCell cell = new BottomSheet.BottomSheetCell(getParentActivity(), 1);
                    cell.setBackgroundDrawable(Theme.getSelectorDrawable(false));
                    cell.setTextAndIcon(LocaleController.getString("ClearButton", R.string.ClearButton).toUpperCase(), 0);
                    cell.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteRedText));
                    cell.setOnClickListener(v -> {
                        try {
                            if (visibleDialog != null) {
                                visibleDialog.dismiss();
                            }
                        } catch (Exception e) {
                            FileLog.e(e);
                        }
                        AlertDialog.Builder builder1 = new AlertDialog.Builder(getParentActivity());
                        builder1.setTitle(LocaleController.getString("AppName", R.string.AppName));
                        builder1.setMessage(LocaleController.getString("PrivacyPaymentsClearAlert", R.string.PrivacyPaymentsClearAlert));
                        builder1.setPositiveButton(LocaleController.getString("OK", R.string.OK), (dialogInterface, i) -> {
                            TLRPC.TL_payments_clearSavedInfo req = new TLRPC.TL_payments_clearSavedInfo();
                            req.credentials = clear[1];
                            req.info = clear[0];
                            getUserConfig().tmpPassword = null;
                            getUserConfig().saveConfig(false);
                            getConnectionsManager().sendRequest(req, (response, error) -> {

                            });
                        });
                        builder1.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
                        showDialog(builder1.create());
                    });
                    linearLayout.addView(cell, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 50));
                    builder.setCustomView(linearLayout);
                    showDialog(builder.create());
                } else if (position == linkReviewRow) {
                    if (getMessagesController().secretWebpagePreview == 1) {
                        getMessagesController().secretWebpagePreview = 0;
                    } else {
                        getMessagesController().secretWebpagePreview = 1;
                    }
                    MessagesController.getGlobalMainSettings().edit().putInt("secretWebpage2", getMessagesController().secretWebpagePreview).commit();
                    if (view instanceof MryTextCheckCell) {
                        ((MryTextCheckCell) view).setChecked(getMessagesController().secretWebpagePreview == 1);
                    }
                }
            }
        });

    }

    class ListAdapter extends RecyclerListView.SelectionAdapter {

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int position = holder.getAdapterPosition();
            return position == sycnContactsRow || position == recommendBusyContactRow ||
                    position == deleteDraftRow || position == deletePayInfoRow || position == linkReviewRow;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == contacstSectionRow || position == dialogSectionRow || position == paySectionRow || position == secureSectionRow) {
                return 0;
            } else if (position == deleteDraftRow || position == deletePayInfoRow) {
                return 1;
            } else if (position == sycnContactsRow || position == recommendBusyContactRow || position == linkReviewRow) {
                return 2;
            } else if (position == dialogSectionEmptyRow || position == emptyRow) {
                return 4;
            }
            return 3;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0: {
                    view = new HeaderCell(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    layoutParams.height = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    break;
                }
                case 1: {
                    view = new TextSettingCell(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    layoutParams.height = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                }
                case 2: {
                    view = new MryTextCheckCell(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    layoutParams.height = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                }
                case 4: {

                    view = new ShadowSectionCell(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    layoutParams.height = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Color.TRANSPARENT);
                    break;
                }
                default: {
                    view = new TextInfoPrivacyCell(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    layoutParams.height = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    break;
                }
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case 0: {
                    HeaderCell headerCell = (HeaderCell) holder.itemView;
                    headerCell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    if (position == contacstSectionRow) {
                        headerCell.setText(LocaleController.getString("BlockUserContactsTitle", R.string.BlockUserContactsTitle));
                    } else if (position == dialogSectionRow) {
                        headerCell.setText(LocaleController.getString("BlockUserChatsTitle", R.string.BlockUserChatsTitle));
                    } else if (position == paySectionRow) {
                        headerCell.setText(LocaleController.getString("DataUsagePayment", R.string.DataUsagePayment));
                    } else if (position == secureSectionRow) {
                        headerCell.setText(LocaleController.getString("DataUsageSecretChat", R.string.DataUsageSecretChat));
                    }
                    break;
                }
                case 1: {
                    TextSettingCell textCell = (TextSettingCell) holder.itemView;
                    if (position == deleteDraftRow) {
                        textCell.setText(LocaleController.getString("PrivacyDeleteCloudDrafts", R.string.PrivacyDeleteCloudDrafts), false);
                        textCell.setBackground(Theme.createRoundRectDrawable(0, 0,AndroidUtilities.dp(5), AndroidUtilities.dp(5),  Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == deletePayInfoRow) {
                        textCell.setText(LocaleController.getString("PrivacyPaymentsClear", R.string.PrivacyPaymentsClear), false);
                    }
                    break;
                }
                case 2: {
                    MryTextCheckCell textCheckCell = (MryTextCheckCell) holder.itemView;
                    if (position == sycnContactsRow) {
                        textCheckCell.setTextAndCheck(LocaleController.getString("SyncContacts", R.string.SyncContacts), newSync, false);
                        textCheckCell.setBackground(Theme.createRoundRectDrawable(0, 0,AndroidUtilities.dp(5), AndroidUtilities.dp(5),  Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == recommendBusyContactRow) {
                        textCheckCell.setTextAndCheck(LocaleController.getString("SuggestContacts", R.string.SuggestContacts), newSuggest, false);
                        textCheckCell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5),  Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (position == linkReviewRow) {
                        textCheckCell.setTextAndCheck(LocaleController.getString("LinkPreview", R.string.LinkPreview), getMessagesController().secretWebpagePreview == 1, false);
                        textCheckCell.setBackground(Theme.createRoundRectDrawable(0, 0,AndroidUtilities.dp(5), AndroidUtilities.dp(5),  Theme.getColor(Theme.key_windowBackgroundWhite)));
                    }
                    break;
                }
                case 3: {
                    TextInfoPrivacyCell privacyCell = (TextInfoPrivacyCell) holder.itemView;
                    if (position == syncContactsDetailRow) {
                        privacyCell.setText(LocaleController.getString("SyncContactsInfo", R.string.SyncContactsInfoOff));
//                        privacyCell.setBackgroundDrawable(Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
                    } else if (position == recommenBusyContactsDetailRow) {
                        privacyCell.setText(LocaleController.getString("SuggestContactsInfo", R.string.SuggestContactsInfo));
//                        privacyCell.setBackgroundDrawable(Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
                    } else if (position == deletePayInfoDetailRow) {
                        privacyCell.setText(LocaleController.getString("PrivacyPaymentsClearInfo", R.string.PrivacyPaymentsClearInfo));
//                        privacyCell.setBackgroundDrawable(Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
                    } else if (position == likReviewDetailRow) {
                        privacyCell.setText(LocaleController.getString("SecretWebPageInfo", R.string.SecretWebPageInfo));
//                        privacyCell.setBackgroundDrawable(Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
                    }
                    break;
                }
            }
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }
    }
}
