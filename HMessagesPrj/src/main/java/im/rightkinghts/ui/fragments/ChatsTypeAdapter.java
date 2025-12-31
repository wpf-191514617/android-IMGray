package im.rightkinghts.ui.fragments;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.cells.PopMenuCell;
import im.rightkinghts.ui.components.RecyclerListView;

public class ChatsTypeAdapter extends RecyclerListView.SelectionAdapter {

    private Context mContext;
    private ArrayList<Integer> iconsList = new ArrayList<>();
    private ArrayList<String> namesList = new ArrayList<>();

    public ChatsTypeAdapter(Context context) {
        mContext = context;
        init();
    }


    private void init() {
        if (iconsList.isEmpty()) {
            iconsList.add(R.mipmap.ic_pop_user_selected);
            iconsList.add(R.mipmap.ic_pop_groups_selected);
            iconsList.add(R.mipmap.ic_pop_channels_selected);
            iconsList.add(R.mipmap.ic_pop_unread_selected);
            iconsList.add(R.mipmap.ic_pop_chats_selected);
        }

        if (namesList.isEmpty()) {
            namesList.add(LocaleController.getString(R.string.Users));
            namesList.add(LocaleController.getString(R.string.MyGroups));
            namesList.add(LocaleController.getString(R.string.MyChannels));
            namesList.add(LocaleController.getString(R.string.UnreadMsg));
            namesList.add(LocaleController.getString(R.string.Chats));
        }

    }


    @Override
    public int getItemCount() {
        return iconsList.size();
    }


    @Override
    public void notifyDataSetChanged() {
        super.notifyDataSetChanged();
    }

    @Override
    public boolean isEnabled(RecyclerView.ViewHolder holder) {
        return true;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = new PopMenuCell(mContext);
        view.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new RecyclerListView.Holder(view);
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        PopMenuCell cell = (PopMenuCell) holder.itemView;
        cell.setTextAndIcon(namesList.get(position), iconsList.get(position));
    }

    @Override
    public int getItemViewType(int i) {
        return 0;
    }


}
