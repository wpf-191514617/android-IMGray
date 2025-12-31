package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.content.Context;
import android.graphics.PorterDuff;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bjz.comm.net.bean.RespTopicBean;
import com.bjz.comm.net.bean.TopicBean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageSelectionAdapter;
import im.rightkinghts.ui.hui.decoration.DefaultItemDecoration;
import im.rightkinghts.ui.hui.friendscircle_v1.ui.FcPublishActivity;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2021/1/6 16:16
 * @last-modify-date: 2021/1/6 16:16
 * @description: 发布页面中的menu菜单 {@link FcPublishActivity}
 */
public class PublishMenuAdapter<M extends PublishMenuAdapter.Menu> extends PageSelectionAdapter<M, PageHolder> {

    private MenuMentionUserAdapter mentionUserAdapter;
    private RecyclerListView.OnItemClickListener onItemClickListener;
    private RecyclerListView.OnItemClickListener menuUserItemClickListener;

    public PublishMenuAdapter(Context context, int... openMenuRows) {
        super(context);
        setShowLoadMoreViewEnable(false);
        setData(createMenuData(openMenuRows));
    }

    @NonNull
    @Override
    public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
        return new PageHolder(LayoutInflater.from(getContext()).inflate(R.layout.fc_item_publish_menu, parent, false));
    }

    @Override
    public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull M item) {
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(v, item.type);
            }
        });
        holder.setGone(R.id.bottomDivider, position != getDataCount() - 1);
        holder.setTextColor(R.id.tvTitleLeft, item.hasValue() ? 0xff2ECEFD : Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        holder.setTextColor(R.id.tvTitleRight, Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        holder.setImageResId(R.id.ivLeftIcon, item.icon);
        holder.setImageColorFilter(R.id.ivLeftIcon, item.hasValue() ? 0xff2ECEFD : Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6), PorterDuff.Mode.SRC_IN);
        final RecyclerListView rv = (RecyclerListView) holder.getView(R.id.mentionUserRv);
        holder.setText(R.id.tvTitleLeft, item.type == 1 && item.hasValue() ? item.getRightValue() : item.leftTitle);
        if (item.type == 0) {
            holder.setGone(R.id.tvTitleRight, true);
            holder.setGone(rv, false);
            if (mentionUserAdapter == null) {
                mentionUserAdapter = new MenuMentionUserAdapter(getContext());
            }
            rv.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, true));
            if (rv.getItemDecorationCount() == 0) {
                rv.addItemDecoration(
                        new DefaultItemDecoration()
                                .setDividerWidth(AndroidUtilities.dp(5))
                );
            }
            rv.setOnItemClickListener((view, position1) -> {
                if (menuUserItemClickListener != null) {
                    menuUserItemClickListener.onItemClick(view, item.type);
                }
            });
            rv.setAdapter(mentionUserAdapter);
            mentionUserAdapter.setData(((MenuMentionUser) item).users);
        } else {
            holder.setGone(rv, true);
            if (item.type == 1) {
                holder.setGone(R.id.tvTitleRight, true);
            } else {
                holder.setGone(R.id.tvTitleRight, false);
                holder.getView(R.id.tvTitleRight).setLayoutParams(LayoutHelper.createLinear(
                        LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 2f, 5, 0, 0, 0));
            }
            holder.setText(R.id.tvTitleRight, item.hasValue() ? item.getRightValue() : "");
        }
    }

    /**
     * 获取提醒谁看menu
     */
    public MenuMentionUser getMenuMentionUser() {
        PublishMenuAdapter.Menu menu = getMenu(0);
        if (menu != null) {
            return ((MenuMentionUser) menu);
        }
        return null;
    }

    /**
     * 获取位置信息menu
     */
    public MenuLocation getMenuLocation() {
        PublishMenuAdapter.Menu menu = getMenu(1);
        if (menu != null) {
            return ((MenuLocation) menu);
        }
        return null;
    }

    /**
     * 获取话题menu
     */
    public MenuTopic getMenuTopic() {
        PublishMenuAdapter.Menu menu = getMenu(2);
        if (menu != null) {
            return ((MenuTopic) menu);
        }
        return null;
    }

    /**
     * 获取谁可以看menu
     */
    public MenuWhoCanWatch getMenuWhoCanWatch() {
        PublishMenuAdapter.Menu menu = getMenu(3);
        if (menu != null) {
            return ((MenuWhoCanWatch) menu);
        }
        return null;
    }

    /**
     * 更新提醒谁看row中的用户列表
     */
    public void updateMentionUserRow(List<TLRPC.User> users) {
        MenuMentionUser menu = getMenuMentionUser();
        if (menu == null) return;
        menu.users = users;
        notifyDataSetChanged();
    }

    /**
     * 获取提醒谁看row中的用户列表
     */
    @NonNull
    public List<TLRPC.User> getMentionRowUsers() {
        MenuMentionUser menu = getMenuMentionUser();
        return menu != null ? menu.users : new ArrayList<>();
    }

    /**
     * 更新话题row
     *
     * @param topicMap
     */
    public void updateTopicRow(HashMap<String, RespTopicBean.Item> topicMap) {
        MenuTopic menu = getMenuTopic();
        if (menu == null) return;
        menu.topicMap = topicMap;
        notifyDataSetChanged();
    }

    /**
     * 获取话题row中的所有添加的话题
     */
    @NonNull
    public List<RespTopicBean.Item> getTopicRowRespTopicsList() {
        MenuTopic menu = getMenuTopic();
        if (menu == null) return new ArrayList<>();;
        return menu.getRespTopics();
    }

    /**
     * 获取话题row中的所有添加的话题
     */
    @NonNull
    public ArrayList<TopicBean> getTopicRowTopicsBeanList() {
        MenuTopic menu = getMenuTopic();
        if (menu == null) return new ArrayList<>();
        return menu.getTopicBeans();
    }

    /**
     * 更新谁可以看row中的用户列表
     */
    public void updateWhoCanWatchRow(List<TLRPC.User> users, int privicyType) {
        MenuWhoCanWatch menu = getMenuWhoCanWatch();
        if (menu == null) return;
        menu.users = users;
        menu.privicyType = privicyType;
        notifyDataSetChanged();
    }

    /**
     * 获取谁可以看row中的用户列表
     */
    @NonNull
    public List<TLRPC.User> getWhoCanWatchRowUsers() {
        MenuWhoCanWatch menu = getMenuWhoCanWatch();
        return menu != null ? menu.users : new ArrayList<>();
    }

    /**
     * 获取谁可以看row中的隐私类型
     */
    public int getWhoCanWatchRowPrivicyType() {
        MenuWhoCanWatch menu = getMenuWhoCanWatch();
        return menu != null ? menu.privicyType : 0;
    }

    @Nullable
    public M getMenu(int type) {
        return getItem(type);
    }

    @Nullable
    @Override
    public M getItem(int type) {
        for (M m : getData()) {
            if (m.type == type) {
                return m;
            }
        }
        return null;
    }

    public PublishMenuAdapter setOnItemClickListener(RecyclerListView.OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
        return this;
    }

    public PublishMenuAdapter setMenuUserItemClickListener(RecyclerListView.OnItemClickListener menuUserItemClickListener) {
        this.menuUserItemClickListener = menuUserItemClickListener;
        return this;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (mentionUserAdapter != null) {
            mentionUserAdapter.destroy();
            mentionUserAdapter = null;
        }
        menuUserItemClickListener = null;
    }


    /**
     * 创建menu菜单
     *
     * @param openMenuRows 0：提醒谁看   1：地址    2：话题    3：谁可以看
     */
    public static <M extends Menu> List<M> createMenuData(int... openMenuRows) {
        List<M> list = new ArrayList<>(openMenuRows.length);
        for (int i = 0; i < openMenuRows.length; i++) {
            M menu = null;
            switch (openMenuRows[i]) {
                case 0: {
                    menu = (M) new MenuMentionUser();
                    menu.icon = R.drawable.fc_icon_location_default;
                    menu.leftTitle = LocaleController.getString(R.string.WhoToRemindToLook);
                    break;
                }
                case 1: {
                    menu = (M) new MenuLocation();
                    menu.icon = R.drawable.fc_icon_location_default;
                    menu.leftTitle = LocaleController.getString(R.string.friendscircle_publish_choose_location);
                    break;
                }
                case 2: {
                    menu = (M) new MenuTopic();
                    menu.icon = R.drawable.fc_icon_topics_default;
                    menu.leftTitle = LocaleController.getString(R.string.friendscircle_publish_choose_topics);
                    break;
                }
                case 3: {
                    menu = (M) new MenuWhoCanWatch();
                    menu.icon = R.drawable.fc_icon_location_default;
                    menu.leftTitle = LocaleController.getString(R.string.WhoCanWatchIt);
                    break;
                }
            }
            if (menu != null) {
                menu.type = openMenuRows[i];
                list.add(menu);
            }
        }
        return list;
    }


    /**
     * Copyright (C), 2020,
     *
     *
     * @
     * @version: 1.0
     * @create-date: 2021/1/6 16:16
     * @last-modify-date: 2021/1/6 16:16
     * @description: 发布页面中的menu菜单中“提醒谁看”的用户头像横向列表
     */
    public static class MenuMentionUserAdapter extends PageSelectionAdapter<TLRPC.User, PageHolder> {

        public MenuMentionUserAdapter(Context context) {
            super(context);
            setShowLoadMoreViewEnable(false);
        }

        @Override
        protected boolean isEnableForChild(@NonNull PageHolder holder) {
            return false;
        }

        @NonNull
        @Override
        public PageHolder onCreateViewHolderForChild(@NonNull ViewGroup parent, int viewType) {
            BackupImageView ivAvatar = new BackupImageView(getContext());
            ivAvatar.setRoundRadius(AndroidUtilities.dp(5));
            ivAvatar.setLayoutParams(new RecyclerView.LayoutParams(AndroidUtilities.dp(30), AndroidUtilities.dp(30)));
            return new PageHolder(ivAvatar, 0);
        }

        @Override
        public void onBindViewHolderForChild(@NonNull PageHolder holder, int position, @NonNull TLRPC.User user) {
            final BackupImageView ivAvatar = (BackupImageView) holder.itemView;
            AvatarDrawable drawable = new AvatarDrawable();
            drawable.setInfo(user);
            ivAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", drawable, user);
        }
    }


    public abstract static class Menu {
        //0：提醒谁看   1：地址    2：话题    3：谁可以看
        public int type;
        public String leftTitle;
        public String rightTitle;
        protected String rightValue;
        public int icon;

        public boolean hasValue() {
            return !TextUtils.isEmpty(rightValue);
        }

        public abstract String getRightValue();
    }


    /**
     * 提醒谁看的menu
     */
    public static class MenuMentionUser extends Menu {
        //提醒谁看，谁可以看，不给谁看的用户列表
        public List<TLRPC.User> users = new ArrayList<>();

        @Override
        public boolean hasValue() {
            return users.size() > 0;
        }

        @Override
        public String getRightValue() {
            return null;
        }
    }


    /**
     * 位置menu
     */
    public static class MenuLocation extends Menu {
        //位置的定位信息
        @Override
        public boolean hasValue() {
            return false;
        }

        @Override
        public String getRightValue() {
            return null;
        }

        public boolean hasAddress() {
            return false;
        }
    }


    /**
     * 话题menu
     */
    public static class MenuTopic extends Menu {
        //提醒谁看，谁可以看，不给谁看的用户列表
        public HashMap<String, RespTopicBean.Item> topicMap = new HashMap<>();
        private List<RespTopicBean.Item> topics = new ArrayList<>();
        private ArrayList<TopicBean> topicBeans = new ArrayList<>();

        @Override
        public boolean hasValue() {
            return topicMap.size() > 0;
        }

        @Override
        public String getRightValue() {
            if (hasValue()) {
                rightValue = LocaleController.formatString("hasselectedtopics", R.string.hasselectedtopics, topicMap.size());
            } else if (!hasValue()) {
                rightValue = null;
            }
            return rightValue;
        }

        public List<RespTopicBean.Item> getRespTopics() {
            if (hasValue()) {
                topics.clear();
                for (Map.Entry<String, RespTopicBean.Item> entry : topicMap.entrySet()) {
                    topics.add(entry.getValue());
                }
            } else if (!hasValue()) {
                rightValue = null;
                topics.clear();
                topicMap.clear();
                topicBeans.clear();
            }
            return topics;
        }

        public ArrayList<TopicBean> getTopicBeans() {
            if (hasValue()) {
                topicBeans.clear();
                for (Map.Entry<String, RespTopicBean.Item> entry : topicMap.entrySet()) {
                    TopicBean topic = new TopicBean(entry.getValue().TopicName, entry.getValue().TopicID);
                    topicBeans.add(topic);
                }
            } else if (!hasValue()) {
                rightValue = null;
                topics.clear();
                topicMap.clear();
                topicBeans.clear();
            }
            return topicBeans;
        }
    }


    /**
     * 谁可以看
     */
    public static class MenuWhoCanWatch extends MenuMentionUser {
        //只针对谁可以看的隐私type
        public int privicyType;

        @Override
        public String getRightValue() {
            if (hasValue()) {
                StringBuilder builder = new StringBuilder();
                for (TLRPC.User user : users) {
                    builder.append(UserObject.getName(user));
                }
                rightValue = builder.toString();
            } else if (!hasValue()) {
                rightValue = null;
                users.clear();
            }
            return rightValue;
        }
    }
}
