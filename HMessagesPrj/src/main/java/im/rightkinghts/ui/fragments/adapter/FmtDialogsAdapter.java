package im.rightkinghts.ui.fragments.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;

import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.DialogObject;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.SharedConfig;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cell.FmtDialogCell;
import im.rightkinghts.ui.cells.DialogMeUrlCell;
import im.rightkinghts.ui.cells.DialogsEmptyCell;
import im.rightkinghts.ui.cells.EmptyCell;
import im.rightkinghts.ui.cells.HeaderCell;
import im.rightkinghts.ui.cells.LoadingCell;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.fragments.DialogsFragment;
import im.rightkinghts.ui.hviews.slidemenu.SwipeLayout;

public class FmtDialogsAdapter extends RecyclerListView.SelectionAdapter {

    private Context mContext;
    private long openedDialogId;
    private int currentCount;
    private ArrayList<Long> selectedDialogs;
    private ArrayList<Long> allDialogIdsList;

    private boolean hasHints;
    private int currentAccount = UserConfig.selectedAccount;
    private boolean dialogsListFrozen;
    private boolean isReordering;
    private int folderId;

    private boolean isEdit;
    private int dialogsType;

    public void setEdit(boolean edit) {
        isEdit = edit;
    }

    public interface FmtDialogDelegate {
        void onItemMenuClick(boolean left, int index, long dialog_id, int position);
    }

    private FmtDialogDelegate delegate;

    public void setDelegate(FmtDialogDelegate delegate) {
        this.delegate = delegate;
    }

    public FmtDialogsAdapter(Context context, int dialogsType, int folder) {
        mContext = context;
        folderId = folder;
        this.dialogsType = dialogsType;
        selectedDialogs = new ArrayList<>();
    }

    public void setDialogsType(int type){
        dialogsType = type;
    }

    public void setOpenedDialogId(long id) {
        openedDialogId = id;
    }

    public boolean addOrRemoveSelectedDialog(long did, View cell) {
        if (selectedDialogs.contains(did)) {
            selectedDialogs.remove(did);
            if (cell instanceof FmtDialogCell) {
                ((FmtDialogCell) cell).setChecked(false, true);
            }
            return false;
        } else {
            selectedDialogs.add(did);
            if (cell instanceof FmtDialogCell) {
                ((FmtDialogCell) cell).setChecked(true, true);
            }
            return true;
        }
    }

    public ArrayList<Long> getSelectedDialogs() {
        return selectedDialogs;
    }

    /**
     * 获取全部的对话列表id
     */
    public ArrayList<Long> getAllDialogIdsList() {
        if (allDialogIdsList == null) {
            allDialogIdsList = new ArrayList<>();
        } else {
            allDialogIdsList.clear();
        }
        ArrayList<TLRPC.Dialog> arrayList = DialogsFragment.getDialogsArray(currentAccount, dialogsType, 0, dialogsListFrozen);
        for (int i = 0; i < getItemCount(); i++) {
            boolean loopNetIndex = false;
            if (hasHints) {
                int count = MessagesController.getInstance(currentAccount).hintDialogs.size();
                if (i < 2 + count) {
                    allDialogIdsList.add((long) MessagesController.getInstance(currentAccount).hintDialogs.get(i - 1).chat_id);
                    loopNetIndex = true;
                } else {
                    i -= count + 2;
                }
            }
            if (loopNetIndex) {
                continue;
            }
            if (i >= 0 && i < arrayList.size()) {
                allDialogIdsList.add(arrayList.get(i).id);
            }
        }
        return allDialogIdsList;
    }

    public void onReorderStateChanged(boolean reordering) {
        isReordering = reordering;
    }

    public int fixPosition(int position) {
        if (hasHints) {
            position -= 2 + MessagesController.getInstance(currentAccount).hintDialogs.size();
        }
        return position;
    }

    public boolean isDataSetChanged() {
        int current = currentCount;
        int currentDialogsCount = dCount;
        return current != getItemCount() || currentDialogsCount != dCount ||current == 1;
    }

    private int dCount;

    @Override
    public int getItemCount() {
        ArrayList<TLRPC.Dialog> array = DialogsFragment.getDialogsArray(currentAccount, dialogsType, 0, dialogsListFrozen);
        int dialogsCount = array.size();
        dCount = dialogsCount;
        if (dialogsCount == 0 && (MessagesController.getInstance(currentAccount).isLoadingDialogs(0))) {
            return (currentCount = 0);
        }
        int count = dialogsCount;
        if (!MessagesController.getInstance(currentAccount).isDialogsEndReached(0) || dialogsCount == 0) {
            count++;
        }
        if (hasHints) {
            count += 2 + MessagesController.getInstance(currentAccount).hintDialogs.size();
        } else if (dialogsCount == 0) {
            if (ContactsController.getInstance(currentAccount).contacts.isEmpty() && ContactsController.getInstance(currentAccount).isLoadingContacts()) {
                return (currentCount = 0);
            }
        }

        /*if (dialogsCount != 0) {
            count++;
        }*/
        //        count++;
        currentCount = count;
        return count;
    }

    public TLObject getItem(int i) {
        ArrayList<TLRPC.Dialog> arrayList = DialogsFragment.getDialogsArray(currentAccount, dialogsType, 0, dialogsListFrozen);
        if (hasHints) {
            int count = MessagesController.getInstance(currentAccount).hintDialogs.size();
            if (i < 2 + count) {
                return MessagesController.getInstance(currentAccount).hintDialogs.get(i - 1);
            } else {
                i -= count + 2;
            }
        }
        if (i < 0 || i >= arrayList.size()) {
            return null;
        }
        return arrayList.get(i);
    }

    public void setDialogsListFrozen(boolean frozen) {
        dialogsListFrozen = frozen;
    }

    @Override
    public void notifyDataSetChanged() {
        hasHints = !MessagesController.getInstance(currentAccount).hintDialogs.isEmpty();
        super.notifyDataSetChanged();
    }

    @Override
    public void onViewAttachedToWindow(RecyclerView.ViewHolder holder) {
        if (holder.itemView instanceof SwipeLayout) {
            SwipeLayout swipeLayout = (SwipeLayout) holder.itemView;
            FmtDialogCell dialogCell = (FmtDialogCell) swipeLayout.getMainLayout();
            dialogCell.onReorderStateChanged(isReordering, false);
            int position = fixPosition(holder.getAdapterPosition());
            dialogCell.setDialogIndex(position);
            dialogCell.checkCurrentDialogIndex(dialogsListFrozen);
            dialogCell.setChecked(selectedDialogs.contains(dialogCell.getDialogId()), false);
        }
    }

    public boolean hasSelectedDialogs() {
        return selectedDialogs != null && !selectedDialogs.isEmpty();
    }

    @Override
    public boolean isEnabled(RecyclerView.ViewHolder holder) {
        int viewType = holder.getItemViewType();
        return viewType != 1 && viewType != 5 && viewType != 3 && viewType != 8 && viewType != 7 && viewType != 9 && viewType != 10;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        View view;
        switch (viewType) {
            case 0:
                view = new SwipeLayout(mContext) {
                    @SuppressLint("ClickableViewAccessibility")
                    @Override
                    public boolean onTouchEvent(MotionEvent event) {
                        // 拦截子菜单展开是的点击事件
                        if (isExpanded()) {
                            return true;
                        }
                        return super.onTouchEvent(event);
                    }
                };
                ((ViewGroup) view).setClipChildren(false);
                FmtDialogCell dialogCell = new FmtDialogCell(mContext, false);
                SwipeLayout swipeLayout = (SwipeLayout) view;

                swipeLayout.setUpView(dialogCell);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
                break;
            case 1:
                view = new LoadingCell(mContext);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, viewType == 5 ? RecyclerView.LayoutParams.MATCH_PARENT : RecyclerView.LayoutParams.WRAP_CONTENT));
                break;
            case 2: {
                HeaderCell headerCell = new HeaderCell(mContext);
                headerCell.setText(LocaleController.getString("RecentlyViewed", R.string.RecentlyViewed));

                TextView textView = new TextView(mContext);
                textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                textView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
                textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
                textView.setText(LocaleController.getString("RecentlyViewedHide", R.string.RecentlyViewedHide));
                textView.setGravity((LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT) | Gravity.CENTER_VERTICAL);
                headerCell.addView(textView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, (LocaleController.isRTL ? Gravity.LEFT : Gravity.RIGHT) | Gravity.TOP, 17, 15, 17, 0));
                textView.setOnClickListener(view1 -> {
                    MessagesController.getInstance(currentAccount).hintDialogs.clear();
                    SharedPreferences preferences = MessagesController.getGlobalMainSettings();
                    preferences.edit().remove("installReferer").commit();
                    notifyDataSetChanged();
                });

                view = headerCell;
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, viewType == 5 ? RecyclerView.LayoutParams.MATCH_PARENT : RecyclerView.LayoutParams.WRAP_CONTENT));
                break;
            }
            case 3:
                FrameLayout frameLayout = new FrameLayout(mContext) {
                    @Override
                    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                        super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(12), MeasureSpec.EXACTLY));
                    }
                };
                frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                View v = new View(mContext);
                v.setBackgroundDrawable(Theme.getThemedDrawable(mContext, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
                frameLayout.addView(v, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
                view = frameLayout;
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, viewType == 5 ? RecyclerView.LayoutParams.MATCH_PARENT : RecyclerView.LayoutParams.WRAP_CONTENT));
                break;
            case 4:
                view = new DialogMeUrlCell(mContext);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, viewType == 5 ? RecyclerView.LayoutParams.MATCH_PARENT : RecyclerView.LayoutParams.WRAP_CONTENT));
                break;
            case 5:
                view = new DialogsEmptyCell(mContext);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, viewType == 5 ? RecyclerView.LayoutParams.MATCH_PARENT : RecyclerView.LayoutParams.WRAP_CONTENT));
                break;
            case 11:
                view = new EmptyCell(mContext, AndroidUtilities.dp(46));
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, viewType == 5 ? RecyclerView.LayoutParams.MATCH_PARENT : RecyclerView.LayoutParams.WRAP_CONTENT));
                break;
            case 10:
            default: {
                view = new View(mContext) {
                    @Override
                    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                        int size = DialogsFragment.getDialogsArray(currentAccount, dialogsType, 0, dialogsListFrozen).size();
                        boolean hasArchive = MessagesController.getInstance(currentAccount).dialogs_dict.get(DialogObject.makeFolderDialogId(1)) != null;
                        int height;
                        if (size == 0 || !hasArchive) {
                            height = 0;
                        } else {
                            height = MeasureSpec.getSize(heightMeasureSpec);
                            if (height == 0) {
                                View parent = (View) getParent();
                                if (parent != null) {
                                    height = parent.getMeasuredHeight();
                                }
                            }
                            if (height == 0) {
                                height = AndroidUtilities.displaySize.y - ActionBar.getCurrentActionBarHeight() - (Build.VERSION.SDK_INT >= 21 ? AndroidUtilities.statusBarHeight : 0);
                            }
                            int cellHeight = AndroidUtilities.dp(SharedConfig.useThreeLinesLayout ? 68 : 62);
                            int dialogsHeight = size * cellHeight + (size - 1);
                            if (dialogsHeight < height) {
                                height = height - dialogsHeight + cellHeight + 1;
                            } else if (dialogsHeight - height < cellHeight + 1) {
                                height = cellHeight + 1 - (dialogsHeight - height);
                            } else {
                                height = 0;
                            }
                        }
                        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), height);
                    }
                };
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, viewType == 5 ? RecyclerView.LayoutParams.MATCH_PARENT : RecyclerView.LayoutParams.WRAP_CONTENT));
            }
        }

        return new RecyclerListView.Holder(view);
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int i) {
        switch (holder.getItemViewType()) {
            // Dialog样式
            case 0: {
                SwipeLayout swipeLayout = (SwipeLayout) holder.itemView;
                swipeLayout.setItemWidth(AndroidUtilities.dp(65));
                FmtDialogCell cell = (FmtDialogCell) swipeLayout.getMainLayout();
                cell.setCheckBoxVisible(isEdit, true, i);
                int radius = AndroidUtilities.dp(5);
                Drawable bg;
                if (getItemCount() == 1) {
                    bg = Theme.createRoundRectDrawable(radius, Theme.getColor(Theme.key_windowBackgroundWhite));
                } else {
                    if (i == 0 || i == getItemCount() - 1) {
                        if (i == 0) {
                            bg = Theme.createRoundRectDrawable(radius, radius, 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite));
                        } else {
                            bg = Theme.createRoundRectDrawable(0, 0, radius, radius, Theme.getColor(Theme.key_windowBackgroundWhite));
                        }
                    } else {
                        bg = new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundWhite));
                    }
                }
                swipeLayout.setBackground(isEdit ? bg : null);
                cell.setBackground(bg);

                TLRPC.Dialog dialog = (TLRPC.Dialog) getItem(i);
                int lower_id = (int) dialog.id;
                int high_id = (int) (dialog.id >> 32);
                final boolean isChat = lower_id < 0 && high_id != 1;

                int[] leftColors = new int[]{
                        Theme.getColor(Theme.key_neutralWeak),
                        Theme.getColor(Theme.key_accentSuccess),
                };
                int[] leftIcons = new int[]{
                        dialog.unread_count != 0 ? R.drawable.msg_markread : R.drawable.msg_markunread,
                        dialog.pinned ? R.drawable.msg_unpin : R.drawable.msg_pin
                };
                int[] leftIconColors = new int[]{
                        0xffffffff, 0xffffffff
                };
                String[] leftTexts = new String[]{
                        dialog.unread_count != 0 ? LocaleController.getString(R.string.MarkAsRead) : LocaleController.getString(R.string.MarkAsUnread),
                        dialog.pinned ? LocaleController.getString(R.string.UnpinFromTop) : LocaleController.getString(R.string.PinToTop)
                };
                int[] leftTextColors = new int[]{
                        0xffffffff, 0xffffffff
                };
                int[] rightColors = new int[]{
                        Theme.getColor(Theme.key_accentOrange),
                        Theme.getColor(Theme.key_accentError),
                };
                int[] rightIcons = new int[]{
                        MessagesController.getInstance(UserConfig.selectedAccount).isDialogMuted(dialog.id) ? R.drawable.msg_unmute : R.drawable.msg_mute,
                        R.drawable.msg_delete
                };
                int[] rightIconColors = new int[]{
                        0xffffffff, 0xffffffff
                };
                String[] rightTexts = new String[]{
                        MessagesController.getInstance(UserConfig.selectedAccount).isDialogMuted(dialog.id) ? LocaleController.getString(R.string.ChatsUnmute) : LocaleController.getString(R.string.ChatsMute),
                        LocaleController.getString(R.string.Delete)
                };
                int[] rightTextColors = new int[]{
                        0xffffffff, 0xffffffff
                };

                swipeLayout.setLeftIcons(leftIcons);
                swipeLayout.setLeftIconColors(leftIconColors);
                swipeLayout.setLeftTexts(leftTexts);
                swipeLayout.setLeftTextColors(leftTextColors);
                swipeLayout.setLeftColors(leftColors);

                swipeLayout.setRightIcons(rightIcons);
                swipeLayout.setRightIconColors(rightIconColors);
                swipeLayout.setRightTexts(rightTexts);
                swipeLayout.setRightTextColors(rightTextColors);
                swipeLayout.setRightColors(rightColors);

                swipeLayout.setCanFullSwipeFromRight(true);
                swipeLayout.setCanFullSwipeFromLeft(true);

                swipeLayout.setIconSize(AndroidUtilities.dp(24));
                swipeLayout.setTextSize(AndroidUtilities.sp2px(12));
                swipeLayout.setAutoHideSwipe(true);
                swipeLayout.setOnlyOneSwipe(true);

                swipeLayout.rebuildLayout();

                swipeLayout.setOnSwipeItemClickListener((left, index) -> {
                    if (delegate != null) {
                        TLRPC.Dialog item = (TLRPC.Dialog) getItem(i);
                        delegate.onItemMenuClick(left, index, item.id, i);
                    }
                });

                TLRPC.Dialog nextDialog = (TLRPC.Dialog) getItem(i + 1);
                cell.useSeparator = (i != getItemCount() - 1);
                cell.fullSeparator = dialog.pinned && nextDialog != null && !nextDialog.pinned;
                if (AndroidUtilities.isTablet()) {
                    cell.setDialogSelected(dialog.id == openedDialogId);
                }
                cell.setChecked(selectedDialogs.contains(dialog.id), false);
                cell.setDialog(dialog, dialogsType, 0);
                break;
            }
            case 4: {
                DialogMeUrlCell cell = (DialogMeUrlCell) holder.itemView;
                cell.setRecentMeUrl((TLRPC.RecentMeUrl) getItem(i));
                break;
            }

        }
    }

    @Override
    public int getItemViewType(int i) {
        if (hasHints) {
            int count = MessagesController.getInstance(currentAccount).hintDialogs.size();
            if (i < 2 + count) {
                if (i == 0) {
                    return 2;
                } else if (i == 1 + count) {
                    return 3;
                }
                return 4;
            } else {
                i -= 2 + count;
            }
        }
        int size = DialogsFragment.getDialogsArray(currentAccount, dialogsType, 0, dialogsListFrozen).size();
        if (i == size) {
            if (!MessagesController.getInstance(currentAccount).isDialogsEndReached(0)) {
                return 1;
            } else if (size == 0) {
                return 5;
            } else {
                return 10;
            }
        } else if (i > size) {
            return 10;
        }
        return 0;
    }

    @Override
    public void notifyItemMoved(int fromPosition, int toPosition) {
        ArrayList<TLRPC.Dialog> dialogs = DialogsFragment.getDialogsArray(currentAccount, dialogsType, 0, false);
        int fromIndex = fixPosition(fromPosition);
        int toIndex = fixPosition(toPosition);
        TLRPC.Dialog fromDialog = dialogs.get(fromIndex);
        TLRPC.Dialog toDialog = dialogs.get(toIndex);
        int oldNum = fromDialog.pinnedNum;
        fromDialog.pinnedNum = toDialog.pinnedNum;
        toDialog.pinnedNum = oldNum;
        Collections.swap(dialogs, fromIndex, toIndex);
        super.notifyItemMoved(fromPosition, toPosition);
    }
}
