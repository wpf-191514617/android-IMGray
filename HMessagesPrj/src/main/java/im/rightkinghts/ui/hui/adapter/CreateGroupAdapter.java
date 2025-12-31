package im.rightkinghts.ui.hui.adapter;

import android.content.Context;
import android.graphics.Color;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

import androidx.recyclerview.widget.RecyclerView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.LetterSectionCell;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.ColorTextView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hcells.UserBoxCell;

public class CreateGroupAdapter extends RecyclerListView.SectionsAdapter {

    private int currentAccount = UserConfig.selectedAccount;
    private Context mContext;
    private boolean needPhonebook = true;
    private SparseArray<?> checkedMap;
    private ArrayList<TLRPC.Contact> onlineContacts;
    private boolean scrolling;
    private int sortType;
    private int miViewType = 0;
    private boolean disableSections;

    public CreateGroupAdapter(Context context) {
        mContext = context;
    }

    public void setDisableSections(boolean value) {
        disableSections = value;
    }

    public void setSortType(int value) {
        sortType = value;
        if (sortType == 2) {
            if (onlineContacts == null) {
                onlineContacts = new ArrayList<>(ContactsController.getInstance(currentAccount).contacts);
                int selfId = UserConfig.getInstance(currentAccount).clientUserId;
                for (int a = 0, N = onlineContacts.size(); a < N; a++) {
                    if (onlineContacts.get(a).user_id == selfId) {
                        onlineContacts.remove(a);
                        break;
                    }
                }
            }
            sortOnlineContacts();
        } else {
            notifyDataSetChanged();
        }
    }

    public void setMiViewType(int miViewType) {
        this.miViewType = miViewType;
    }

    public void sortOnlineContacts() {
        if (onlineContacts == null) {
            return;
        }
        try {
            int currentTime = ConnectionsManager.getInstance(currentAccount).getCurrentTime();
            MessagesController messagesController = MessagesController.getInstance(currentAccount);
            Collections.sort(onlineContacts, (o1, o2) -> {
                TLRPC.User user1 = messagesController.getUser(o2.user_id);
                TLRPC.User user2 = messagesController.getUser(o1.user_id);
                int status1 = 0;
                int status2 = 0;
                if (user1 != null) {
                    if (user1.self) {
                        status1 = currentTime + 50000;
                    } else if (user1.status != null) {
                        status1 = user1.status.expires;
                    }
                }
                if (user2 != null) {
                    if (user2.self) {
                        status2 = currentTime + 50000;
                    } else if (user2.status != null) {
                        status2 = user2.status.expires;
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

    public void setCheckedMap(SparseArray<?> map) {
        checkedMap = map;
    }

    public void setIsScrolling(boolean value) {
        scrolling = value;
    }

    public Object getItem(int section, int position) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;

        if (sortType == 2) {
            if (section == 1) {
                if (position < onlineContacts.size()) {
                    return MessagesController.getInstance(currentAccount).getUser(onlineContacts.get(position).user_id);
                }
                return null;
            }
        } else {
            if (section < sortedUsersSectionsArray.size()) {
                ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
                if (position < arr.size()) {
                    return MessagesController.getInstance(currentAccount).getUser(arr.get(position).user_id);
                }
                return null;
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
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        int section = getSectionForPosition(position);
        if (section == -1) {
            section = sortedUsersSectionsArray.size() - 1;
        }

        if (section >= 0 && section <= sortedUsersSectionsArray.size()) {
            return sortedUsersSectionsArray.get(section);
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
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        count = sortedUsersSectionsArray.size();
        return count;
    }

    @Override
    public int getCountForSection(int section) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;

        if (section < sortedUsersSectionsArray.size()) {
            ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
            if (arr != null) {
                int count = arr.size();
                if (section != (sortedUsersSectionsArray.size() - 1) || needPhonebook) {
                    count++;
                }
                return count;
            }
        }

        if (needPhonebook) {
            return ContactsController.getInstance(currentAccount).phoneBookContacts.size();
        }
        return 0;
    }

    @Override
    public boolean isEnabled(int section, int row) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        if (section < sortedUsersSectionsArray.size()) {
            ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
            return row < arr.size();
        }
        return true;
    }

    @Override
    public int getItemViewType(int section, int position) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;

        if (section < sortedUsersSectionsArray.size()) {
            ArrayList<TLRPC.Contact> arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));
            return position < arr.size() ? 0 : 3;
        }

        return 1;
    }

    @Override
    public View getSectionHeaderView(int section, View view) {
        HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = ContactsController.getInstance(currentAccount).usersSectionsDict;
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;

        if (view == null) {
            view = new LetterSectionCell(mContext);
        }
        LetterSectionCell cell = (LetterSectionCell) view;
        if (section < sortedUsersSectionsArray.size()) {
            cell.setLetter(sortedUsersSectionsArray.get(section));
            //            cell.setLetter("");
        } else {
            cell.setLetter("");
        }


        return view;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case 0:
                if(miViewType == 0) {
                    view = new UserBoxCell(mContext, AndroidUtilities.dp(18), 1, false);
                }else{
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recently_contacter, parent, false);
                }
                break;
            case 3:
            default:
                view = new View(mContext);
                //view.setPadding(AndroidUtilities.dp(LocaleController.isRTL ? 28 : 72), AndroidUtilities.dp(8), AndroidUtilities.dp(LocaleController.isRTL ? 72 : 28), AndroidUtilities.dp(8));
                break;
        }
        return new RecyclerListView.Holder(view);
    }


    public int getSectionForChar(char section) {
        ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
        for (int i = 0; i <= getSectionCount() - 1; i++) {
            String sortStr = sortedUsersSectionsArray.get(i);
            char firstChar = sortStr.toUpperCase().charAt(0);
            if (firstChar == section) {
                return i;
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


    @Override
    public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
        switch (holder.getItemViewType()) {
            case 0:
                if(miViewType == 0) {
                    UserBoxCell userCell = (UserBoxCell) holder.itemView;
                    userCell.setAvatarPadding(45);
                    ArrayList<TLRPC.Contact> arr;

                    HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = ContactsController.getInstance(currentAccount).usersSectionsDict;
                    ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
                    arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));

                    TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(arr.get(position).user_id);
                    if (section == getSectionCount() - 1 && position == arr.size() - 1) {
                        userCell.setData(user, null, null, 0);
                    } else {
                        userCell.setData(user, null, null, 0, true);
                    }

                    //userCell.setCheckBoxEnabled(true);
                    //userCell.setObject(user, user.first_name, user.first_name);
                    if (checkedMap != null) {
                        userCell.setChecked(checkedMap.indexOfKey(user.id) >= 0, true);
                    }
                }else{
                    AvatarDrawable avatarDrawable = new AvatarDrawable();
                    ColorTextView tvName = holder.itemView.findViewById(R.id.tv_name);
                    ColorTextView tvPersonName = holder.itemView.findViewById(R.id.tv_person_name);
                    ColorTextView tvstate = holder.itemView.findViewById(R.id.tv_state);
                    BackupImageView iv_Header = holder.itemView.findViewById(R.id.iv_head_img);
                    iv_Header.setRoundRadius(AndroidUtilities.dp(7.5f));
                    ArrayList<TLRPC.Contact> arr;

                    HashMap<String, ArrayList<TLRPC.Contact>> usersSectionsDict = ContactsController.getInstance(currentAccount).usersSectionsDict;
                    ArrayList<String> sortedUsersSectionsArray = ContactsController.getInstance(currentAccount).sortedUsersSectionsArray;
                    arr = usersSectionsDict.get(sortedUsersSectionsArray.get(section));

                    TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(arr.get(position).user_id);
                    tvPersonName.setText(user.first_name);
                    boolean[] booleans = {false};
                    tvstate.setText(LocaleController.formatUserStatusNew(currentAccount, user, booleans));
                    if(booleans[0])
                        tvstate.setTextColor(Color.parseColor("#42B71E"));
                    else
                        tvstate.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
                    avatarDrawable.setInfo(user);
                    iv_Header.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
                }
                break;


        }
    }

}
