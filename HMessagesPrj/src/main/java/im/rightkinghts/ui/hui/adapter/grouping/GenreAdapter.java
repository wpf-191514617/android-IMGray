package im.rightkinghts.ui.hui.adapter.grouping;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.expand.ExpandableRecyclerViewAdapter;
import im.rightkinghts.ui.expand.models.ExpandableGroup;
import im.rightkinghts.ui.hui.contacts.MyGroupingActivity;
import im.rightkinghts.ui.hviews.slidemenu.SwipeLayout;

/**
 * Copyright (C), 2019
 *
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2019/12/10 16:45
 * @last-modified-date: 2021/07/24 18:09
 * @description: 我的分组adapter {@link MyGroupingActivity}
 */
public class GenreAdapter extends ExpandableRecyclerViewAdapter<GenreViewHolder, ArtistViewHolder> {
    private MyGroupingActivity activity;
    private Map<Integer, Boolean> expandStateMap = new HashMap<>();

    public GenreAdapter(List<Genre> groups, MyGroupingActivity activity) {
        super(groups);
        this.activity = activity;
    }

    public MyGroupingActivity getActivity() {
        return activity;
    }

    @Override
    public GenreViewHolder onCreateGroupViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contacts_grouping_layout, parent, false);
        view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        return new GenreViewHolder(view);
    }

    @Override
    public ArtistViewHolder onCreateChildViewHolder(ViewGroup parent, int viewType) {
        SwipeLayout swipeLayout = new SwipeLayout(parent.getContext()) {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouchEvent(MotionEvent event) {
                // 拦截子菜单展开时的点击事件
                if (isExpanded()) {
                    return true;
                }
                return super.onTouchEvent(event);
            }
        };
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contacts_grouping_child_layout, parent, false);
        swipeLayout.setUpView(view);
        swipeLayout.setNeedDivderBetweenMainAndMenu(false);
        swipeLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        return new ArtistViewHolder(swipeLayout);
    }

    @Override
    public void onBindChildViewHolder(ArtistViewHolder holder, int flatPosition, ExpandableGroup group, int childIndex) {
        Genre genre = (Genre) group;
        Artist artist = genre.getItems().get(childIndex);
        holder.setUserData(artist, genre, this);
    }

    @Override
    public void onBindGroupViewHolder(GenreViewHolder holder, int flatPosition, ExpandableGroup group) {
        holder.setGenreData(group, flatPosition, getGroups());
    }

    /**
     * 保存分组展开状态
     */
    public void storeExpandState() {
        expandStateMap.clear();
        if (expandableList.groups != null && expandableList.expandedGroupIndexes != null && expandableList.groups.size() == expandableList.expandedGroupIndexes.length) {
            for (int i = 0; i < expandableList.groups.size(); i++) {
                expandStateMap.put(((Genre) expandableList.groups.get(i)).getGroupId(), expandableList.expandedGroupIndexes[i]);
            }
        }
    }

    /**
     * 还原分组展开状态
     */
    public void restoreExpandState() {
        if (expandableList.groups != null) {
            expandableList.expandedGroupIndexes = new boolean[expandableList.groups.size()];
            for (int i = 0; i < expandableList.groups.size(); i++) {
                Genre genre = (Genre) expandableList.groups.get(i);
                expandableList.expandedGroupIndexes[i] = expandStateMap.get(genre.getGroupId()) != null ? expandStateMap.get(genre.getGroupId()) : false;
            }
        }
    }
}
