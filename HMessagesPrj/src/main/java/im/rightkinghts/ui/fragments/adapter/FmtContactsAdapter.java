package im.rightkinghts.ui.fragments.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.EmptyCell;
import im.rightkinghts.ui.cells.LetterSectionCell;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hcells.ContactUserCell;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/5 14:52
 * Description:
 * 联系人界面数据适配器
 */
public class FmtContactsAdapter extends RecyclerListView.SectionsAdapter {

    private int currentAccount = UserConfig.selectedAccount;
    private Context mContext;

    private int onlyUsers;
    private boolean needPhonebook;
    private SparseArray<TLRPC.User> ignoreUsers;
    private SparseArray<?> checkedMap;
    private ArrayList<TLRPC.Contact> onlineContacts;     // 在线联系人

    private boolean scrolling;
    private boolean isAdmin;
    private int sortType;
    private boolean isChannel;
    private boolean disableSections;
    private boolean hasGps;
    private OnContactHeaderItemClickListener headerListener;
    private int classGuid;
    private HashMap<Integer, Integer> userPositionMap = new HashMap<>();


    public FmtContactsAdapter(Context mContext, int onlyUsersType, boolean needPhonebook, SparseArray<TLRPC.User> ignores, int flags, boolean hasGps) {
        this.mContext = mContext;
        this.onlyUsers = onlyUsersType;
        this.needPhonebook = needPhonebook;
        this.ignoreUsers = ignores;
        this.isAdmin = flags != 0;
        this.isChannel = flags == 2;
        this.hasGps = hasGps;
    }

    public void setDisableSections(boolean value) {
        this.disableSections = value;
    }

    /**
     * Author: J
     * CreateDate: 2019/10/5 15:12
     * <p>
     * Description:
     * 对联系人进行排序
     * param:
     */
    public void setSortType(int value) {
        this.sortType = value;
        if (sortType == 2) {
            if (onlineContacts == null) {
                onlineContacts = new ArrayList<>(ContactsController.getInstance(currentAccount).contacts);
                // 移除自己
                int selfId = UserConfig.getInstance(currentAccount).clientUserId;
                for (int i = 0, len = onlineContacts.size(); i < len; i++) {
                    if (onlineContacts.get(i).user_id == selfId) {
                        onlineContacts.remove(i);
                        break;
                    }
                }
            }
            sortOnlineContacts();
        } else {
            notifyDataSetChanged();
        }
    }


    public int getSectionForChar(char section) {
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        for (int i = 0; i < getSectionCount() - 1; i++) {
            String sortStr = sortedUsersSectionsArray.get(i);
            char firstChar = sortStr.toUpperCase().charAt(0);
            if (firstChar == section) {
                return i + 1;
            }
        }
        return -1;
    }

    public int getPositionForSection(int section) {
        if (section == -1) {
            return -1;
        }
        int positionStart = 0;
        for (int i = 0, N = getSectionCount(); i < N; i++) {
            if (i >= section) {
                return positionStart;
            }
            int count = getCountForSection(i);
            positionStart += count;
        }
        return -1;
    }


    /**
     * Author: J
     * CreateDate: 2019/10/5 15:21
     * <p>
     * Description:
     * 排序在线联系人
     */
    public void sortOnlineContacts() {
        if (onlineContacts == null) {
            return;
        }

        try {
            int currentTime = ConnectionsManager.getInstance(currentAccount).getCurrentTime();
            MessagesController messagesController = MessagesController.getInstance(currentAccount);

            Collections.sort(onlineContacts, (objPre, objNext) -> {
                TLRPC.User userPre = messagesController.getUser(objPre.user_id);
                TLRPC.User userNext = messagesController.getUser(objNext.user_id);

                // 过期时间[对应在线时间]
                int status1 = 0;
                int status2 = 0;

                if (userPre != null) {
                    if (userPre.self) {
                        status1 = currentTime + 50000;
                    } else if (userPre.status != null) {
                        status1 = userPre.status.expires;
                    }
                }

                if (userNext != null) {
                    if (userNext.self) {
                        status2 = currentTime + 50000;
                    } else if (userNext.status != null) {
                        status2 = userNext.status.expires;
                    }
                }

                if (status1 > 0 && status2 > 0) {
                    if (status1 > status2) {
                        return 1;
                    } else if (status1 < status2) {
                        return -1;
                    }
                    return 0;
                } else if (status1 < 0 && status2 < 0) {
                    if (status1 > status2) {
                        return 1;
                    } else if (status1 < status2) {
                        return -1;
                    }
                    return 0;
                } else if (status1 < 0 && status2 > 0 || status1 == 0 && status2 != 0) {
                    return -1;
                } else if (status2 < 0 && status1 > 0 || status2 == 0 && status1 != 0) {
                    return 1;
                }
                return 0;
            });

            notifyDataSetChanged();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }


    @Override
    public Object getItem(int section, int position) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).usersMutualSectionsDict : ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;

        if (onlyUsers != 0 && !isAdmin) {
            if (section < sortedUsersSectionsArray.size()) {
                ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
                if (position < arr.size()) {
                    return MessagesController.getInstance(currentAccount).getUser(arr.get(position).user_id);
                }
            }
            return null;
        } else {
            if (section == 0) {
                return null;
            } else {
                if (sortType == 2) {
                    if (section == 1) {
                        if (position < onlineContacts.size()) {
                            return MessagesController.getInstance(currentAccount).getUser(onlineContacts.get(position).user_id);
                        }
                        return null;
                    }
                } else {
                    if (section - 1 < sortedUsersSectionsArray.size()) {
                        ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section - 1));
                        if (position < arr.size()) {
                            return MessagesController.getInstance(currentAccount).getUser(arr.get(position).user_id);
                        }
                        return null;
                    }
                }
            }
        }
        if (needPhonebook) {
            return ContactsController.getInstance(currentAccount).phoneBookContacts.get(position);
        }
        return null;
    }

    @Override
    public String getLetter(int position) {
        if (sortType == 2) {
            return null;
        }
        ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        int section = getSectionForPosition(position);
        if (section == -1) {
            section = sortedUsersSectionsArray.size() - 1;
        }
        if (onlyUsers != 0 && !isAdmin) {
            if (section >= 0 && section < sortedUsersSectionsArray.size()) {
                return sortedUsersSectionsArray.get(section);
            }
        } else {
            if (section > 0 && section <= sortedUsersSectionsArray.size()) {
                return sortedUsersSectionsArray.get(section - 1);
            }
        }
        return null;
    }

    @Override
    public int getPositionForScrollProgress(float progress) {
        return (int) (getItemCount() * progress);
    }

    @Override
    public int getSectionCount() {
        int count;
        ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        count = sortedUsersSectionsArray.size();
        if (onlyUsers == 0) {
            count++;
        }
        if (isAdmin) {
            count++;
        }
        if (needPhonebook) {
            //count++;
        }
        return count;
    }

    @Override
    public int getCountForSection(int section) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).usersMutualSectionsDict : ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        if (section == 0) {
            return 2;
        } else {
            if (section - 1 < sortedUsersSectionsArray.size()) {
                ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section - 1));
                if (arr != null) {
                    int count = arr.size();
                    /**
                     * 新增显示联系人总数的item项，最后一个section多出一个count，用来显示联系人总数
                     * @
                     * @last-modify-date: 2020-03-12 11:09
                     */
//                    if (section - 1 != (sortedUsersSectionsArray.size() - 1) || needPhonebook) {
//                        count++;
//                    }
                    if (section - 1 == (sortedUsersSectionsArray.size() - 1)) {
                        count++;
                    }
                    return count;
                }
            }
        }
        if (needPhonebook) {
            return ContactsController.getInstance(currentAccount).phoneBookContacts.size();
        }
        return 0;
    }

    @Override
    public boolean isEnabled(int section, int row) {
        /**
         * 使能哪些item可以点击
         */
        // user分类
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).usersMutualSectionsDict : ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        if (onlyUsers != 0 && !isAdmin) {
            ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
            return row < arr.size();
        } else {
            if (section == 0) {
                return false;
            } else {
                if (sortType == 2) {
                    if (section == 1) {
                        return row < onlineContacts.size();
                    }
                } else {
                    if (section - 1 < sortedUsersSectionsArray.size()) {
                        ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section - 1));
                        return row < arr.size();
                    }
                }
            }
        }
        return true;
    }

    @Override
    public int getItemViewType(int section, int position) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).usersMutualSectionsDict : ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        if (section == 0) {
            if (position == 0) {
                return 1;
            }
            return 2;
        } else {
            if (section - 1 < sortedUsersSectionsArray.size()) {
                ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section - 1));
                //说明是最后一个section
                if (section - 1 == sortedUsersSectionsArray.size() - 1) {
                    //5为最后显示联系人数量viewType
                    return position < arr.size() ? 0 : 5;
                } else {
                    return position < arr.size() ? 0 : 4;
                }
            }
        }
        return 1;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case 0:
                //view = new ContactUserCell(mContext, 58, 1, false);
                view = LayoutInflater.from(mContext).inflate(R.layout.item_contacts_layout, null);
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                break;
            case 1:
                view = LayoutInflater.from(mContext).inflate(R.layout.item_contacts_header, parent, false);
                view.setMinimumHeight(AndroidUtilities.dp(105));
                view.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                break;
            case 2:
                view = new EmptyCell(mContext, AndroidUtilities.dp(10));
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                break;
            case 3:
                view = new EmptyCell(mContext, AndroidUtilities.dp(46));
                view.setBackgroundColor(0xffff00);
                break;
            case 5:
                view = new MryTextView(mContext);
                view.setBackgroundColor(0x00000000);
                view.setMinimumHeight(AndroidUtilities.dp(70));
                ((MryTextView) view).setGravity(Gravity.CENTER);
                ((MryTextView) view).setTextSize(13);
                break;
            default:
                view = new View(mContext);
                view.setBackgroundColor(0x00FFBD21);
                view.setMinimumHeight(AndroidUtilities.dp(48));
                view.setPadding(AndroidUtilities.dp(LocaleController.isRTL ? 28 : 72), AndroidUtilities.dp(8), AndroidUtilities.dp(LocaleController.isRTL ? 72 : 28), AndroidUtilities.dp(8));
                break;
        }
        view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new RecyclerListView.Holder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
        switch (holder.getItemViewType()) {
            case 0:
                //ContactUserCell userCell = (ContactUserCell) holder.itemView;
                ContactUserCell userCell = holder.itemView.findViewById(R.id.contactUserCell);
//                TextView tvContactNote = holder.itemView.findViewById(R.id.btnNote);
//                FrameLayout btnNoteLayout = holder.itemView.findViewById(R.id.btnNoteLayout);
//                btnNoteLayout.setBackgroundColor(Theme.getColor(Theme.key_contacts_userCellDeleteBackground));
//                tvContactNote.setTextColor(Theme.getColor(Theme.key_contacts_userCellDeleteText));
//                tvContactNote.setText(LocaleController.getString("ContactsNote", R.string.ContactsNote));
                userCell.setAvatarPadding(sortType == 2 || disableSections ? 6 : 58);
                ArrayList<TLRPC.Contact> arr;
                if (sortType == 2) {
                    arr = onlineContacts;
                } else {
                    HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).usersMutualSectionsDict : ContactsController.getInstance(currentAccount).usersSectionsDict;
                    ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
                    arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section - (onlyUsers != 0 && !isAdmin ? 0 : 1)));
                }
                TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(arr.get(position).user_id);
                if (MessagesController.getInstance(currentAccount).getUserFull(user.id) == null) {
                    MessagesController.getInstance(currentAccount).loadUserInfo(user, true, classGuid);
                } else {
                    userCell.setUserFull(MessagesController.getInstance(currentAccount).getUserFull(user.id));
                }
                if (section == getSectionCount() - 1 && position == arr.size() - 1) {
                    userCell.setData(user, null, null, 0);
                    holder.itemView.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else {
                    userCell.setData(user, null, null, 0, true);
                }
                if (checkedMap != null) {
                    userCell.setChecked(checkedMap.indexOfKey(user.id) >= 0, !scrolling);
                }
                if (ignoreUsers != null) {
                    if (ignoreUsers.indexOfKey(user.id) >= 0) {
                        userCell.setAlpha(0.5f);
                    } else {
                        userCell.setAlpha(1.0f);
                    }
                }
//                tvContactNote.setBackground(Theme.getSelectorDrawable(false));
//                tvContactNote.setOnClickListener(v -> {
//                    if (delegate != null) {
//                        delegate.onDeleteItem(user.id);
//                    }
//                });
                userPositionMap.put(user.id, getPositionForSection(section) + position);
                break;
            case 1:
                if (section == 0) {
                    if (needPhonebook) {
                        LinearLayout llNewFriend = holder.itemView.findViewById(R.id.ll_new_friend);
                        LinearLayout llMyGrouping = holder.itemView.findViewById(R.id.ll_my_grouping);
                        LinearLayout llMyGroup = holder.itemView.findViewById(R.id.ll_my_group);
                        LinearLayout llMyChannel = holder.itemView.findViewById(R.id.ll_my_channel);
                        ImageView ivUnread = holder.itemView.findViewById(R.id.iv_unread);
                        SharedPreferences sharedPreferences = MessagesController.getMainSettings(currentAccount);
                        int value = sharedPreferences.getInt("contacts_apply_count", 0);
                        ivUnread.setVisibility(value > 0 ? View.VISIBLE : View.GONE);
                        llNewFriend.setOnClickListener(v -> {
                            if (headerListener != null) {
                                headerListener.onItemClick(v);
                            }
                        });
                        llMyGrouping.setOnClickListener(v -> {
                            if (headerListener != null) {
                                headerListener.onItemClick(v);
                            }
                        });
                        llMyGroup.setOnClickListener(v -> {
                            if (headerListener != null) {
                                headerListener.onItemClick(v);
                            }
                        });
                        llMyChannel.setOnClickListener(v -> {
                            if (headerListener != null) {
                                headerListener.onItemClick(v);
                            }
                        });
                    }
                }
                break;
            case 5:
                final MryTextView tvAllContractCounts = (MryTextView) holder.itemView;
                tvAllContractCounts.setTextColor(Theme.key_windowBackgroundWhiteGrayText8);
                HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).usersMutualSectionsDict : ContactsController.getInstance(currentAccount).usersSectionsDict;
                int allCounts = 0;
                if (usersSectionsDict != null) {
                    for (Map.Entry<String, ArrayList<TLRPC.Contact>> e : usersSectionsDict.entrySet()) {
                        allCounts += e.getValue().size();
                    }
                }
                tvAllContractCounts.setText(allCounts + LocaleController.getString(R.string.CountOfContractsPeople));
                break;
        }
    }

    @Override
    public View getSectionHeaderView(int section, View view) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).usersMutualSectionsDict : ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = onlyUsers == 2 ? ContactsController.getInstance(currentAccount).sortedUsersMutualSectionsArray : ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;

        if (view == null) {
            view = new LetterSectionCell(mContext);
        }
        LetterSectionCell cell = (LetterSectionCell) view;
        if (sortType == 2 || disableSections) {
            cell.setLetter("");
        } else {
            if (onlyUsers != 0 && !isAdmin) {
                if (section < sortedUsersSectionsArray.size()) {
                    cell.setLetter(sortedUsersSectionsArray.get(section));
                } else {
                    cell.setLetter("");
                }
            } else {
                if (section == 0) {
                    cell.setLetter("");
                } else if (section - 1 < sortedUsersSectionsArray.size()) {
                    cell.setLetter(sortedUsersSectionsArray.get(section - 1));
                } else {
                    cell.setLetter("");
                }
            }
        }
        return view;
    }

    public interface FmtContactsAdapterDelegate {
        void onDeleteItem(int userId);
    }

    private FmtContactsAdapterDelegate delegate;

    public void setDelegate(FmtContactsAdapterDelegate delegate) {
        this.delegate = delegate;
    }

    public interface OnContactHeaderItemClickListener {
        void onItemClick(View view);
    }

    public void setOnContactHeaderItemClickListener(OnContactHeaderItemClickListener listener) {
        this.headerListener = listener;
    }

    public void setClassGuid(int classGuid) {
        this.classGuid = classGuid;
    }

    public int getItemPosition(int userId) {
        if (userPositionMap.get(userId) != null) {
            return userPositionMap.get(userId);
        }
        return -1;
    }
}
