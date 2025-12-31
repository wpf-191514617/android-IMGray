package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.components.CheckBox2;
import im.rightkinghts.ui.expand.ExpandableRecyclerViewAdapter;
import im.rightkinghts.ui.expand.models.ExpandableGroup;
import im.rightkinghts.ui.expand.viewholders.ChildViewHolder;
import im.rightkinghts.ui.expand.viewholders.GroupViewHolder;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2021/1/7 21:03
 * @last-modify-date: 2021/1/7 21:03
 * @description:
 */
public class WhoCanWatchAdapter extends ExpandableRecyclerViewAdapter<WhoCanWatchAdapter.GroupHoder, WhoCanWatchAdapter.ChildHolder> {

    private Context context;

    public WhoCanWatchAdapter(Context context, List list) {
        super(list);
        this.context = context;
    }

    @Override
    public WhoCanWatchAdapter.GroupHoder onCreateGroupViewHolder(ViewGroup parent, int viewType) {
        return new GroupHoder(LayoutInflater.from(context).inflate(R.layout.item_fc_who_can_watch_group, parent, false));
    }

    @Override
    public WhoCanWatchAdapter.ChildHolder onCreateChildViewHolder(ViewGroup parent, int viewType) {
        return new ChildHolder(LayoutInflater.from(context).inflate(R.layout.item_fc_who_can_watch_child, parent, false));
    }

    @Override
    public void onBindGroupViewHolder(WhoCanWatchAdapter.GroupHoder holder, int flatPosition, ExpandableGroup group) {
        Item item = (Item) group;
        holder.tvTitle.setText(item.getTitle());
        holder.tvSubTitle.setText(item.subTitle);
        holder.checkBox.setChecked(item.isSelected, true);
    }

    @Override
    public void onBindChildViewHolder(WhoCanWatchAdapter.ChildHolder holder, int flatPosition, ExpandableGroup group, int childIndex) {

    }


    public static List<Item> createData() {
        List<Item> list = new ArrayList<>();
        list.add(new Item(LocaleController.getString(R.string.TypePrivate2), null));
        list.add(new Item(LocaleController.getString(R.string.TypePrivate2), null));
        return list;
    }


    public static class Item extends ExpandableGroup<ItemChild> {

        public String subTitle;
        public boolean isSelected;

        public Item(String title, List<ItemChild> items) {
            super(title, items);
        }
    }


    public static class ItemChild implements Parcelable {
        public String title;
        public String content;

        public ItemChild(String title) {
            this.title = title;
        }

        protected ItemChild(Parcel in) {
            title = in.readString();
            content = in.readString();
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(title);
            dest.writeString(content);
        }

        @Override
        public int describeContents() {
            return 0;
        }

        public static final Creator<ItemChild> CREATOR = new Creator<ItemChild>() {
            @Override
            public ItemChild createFromParcel(Parcel in) {
                return new ItemChild(in);
            }

            @Override
            public ItemChild[] newArray(int size) {
                return new ItemChild[size];
            }
        };
    }


    public static class GroupHoder extends GroupViewHolder {

        public CheckBox2 checkBox;
        public MryTextView tvTitle, tvSubTitle;
        public ImageView ivArrow;

        public GroupHoder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBox);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubTitle = itemView.findViewById(R.id.tvSubTitle);
            ivArrow = itemView.findViewById(R.id.ivArrow);
        }
    }


    public static class ChildHolder extends ChildViewHolder {

        public MryTextView tvTitle, tvContent;

        public ChildHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvContent = itemView.findViewById(R.id.tvContent);
        }
    }
}
