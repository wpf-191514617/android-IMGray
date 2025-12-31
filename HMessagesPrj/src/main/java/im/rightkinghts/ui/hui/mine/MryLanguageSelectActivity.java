package im.rightkinghts.ui.hui.mine;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Timer;
import java.util.TimerTask;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.AlertDialog;
import im.rightkinghts.ui.actionbar.BaseSearchViewFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.ThemeDescription;
import im.rightkinghts.ui.cells.LanguageCell;
import im.rightkinghts.ui.cells.ShadowSectionCell;
import im.rightkinghts.ui.components.EmptyTextProgressView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.sliding.SlidingLayout;


/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * @version: 1.0
 * @create-date: 2019/10/14 17:42
 * @description: 语言切换界面
 */
public class MryLanguageSelectActivity extends BaseSearchViewFragment implements NotificationCenter.NotificationCenterDelegate {

    private ListAdapter listAdapter;
    private RecyclerListView listView;
    private ListAdapter searchListViewAdapter;
    private EmptyTextProgressView emptyView;
    private SlidingLayout root;


    private Context mContext;

    private boolean searchWas;
    private boolean searching;

    private Timer searchTimer;
    private ArrayList<LocaleController.LocaleInfo> searchResult;
    private ArrayList<LocaleController.LocaleInfo> sortedLanguages;
    private ArrayList<LocaleController.LocaleInfo> unofficialLanguages;
    private int item_done = 1;
    private LocaleController.LocaleInfo selectedLanguage;

    @Override
    public boolean onFragmentCreate() {
        fillLanguages();
        LocaleController.getInstance().loadRemoteLanguages(currentAccount);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.suggestedLangpack);
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.suggestedLangpack);
    }

    @Override
    protected MrySearchView getSearchView() {
        return fragmentView.findViewById(R.id.searchview);
    }

    @Override
    public View createView(Context context) {
        this.mContext = context;
        searching = false;
        searchWas = false;
        fragmentView = LayoutInflater.from(mContext).inflate(R.layout.activity_list_search_frame_layout, null, false);
        selectedLanguage = LocaleController.getInstance().getCurrentLocaleInfo();
        initActionBar();
        super.createView(context);
        root = (SlidingLayout) fragmentView;
        root.setFollowView(searchView);
        initList();
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("LanguageSetting", R.string.LanguageSetting));

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == item_done) {
                    if (selectedLanguage != null) {
                        LocaleController.getInstance().applyLanguage(selectedLanguage, true, false, false, true, currentAccount);
                        parentLayout.rebuildAllFragmentViews(false, false);
                    }
                    finishFragment();
                }
            }
        });
        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(item_done, LocaleController.getString("Done", R.string.Done));
    }

    @Override
    protected void initSearchView() {
        super.initSearchView();
        searchView.setHintText(LocaleController.getString("Search", R.string.Search));
    }

    private void initList() {
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView = fragmentView.findViewById(R.id.listview);
        emptyView = fragmentView.findViewById(R.id.emptyTextProgress);
        emptyView.setText(LocaleController.getString("NoResult", R.string.NoResult));
        emptyView.showTextView();
        emptyView.setShowAtCenter(true);

        listView.setEmptyView(emptyView);
        listView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false));
        listView.setVerticalScrollBarEnabled(false);

        listAdapter = new ListAdapter(mContext, false);
        searchListViewAdapter = new ListAdapter(mContext, true);

        listView.setAdapter(listAdapter);

        listView.setOnItemClickListener((view, position) -> {
            if (view instanceof LanguageCell) {
                LanguageCell cell = (LanguageCell) view;
                selectedLanguage = cell.getCurrentLocale();
                listAdapter.notifyDataSetChanged();
            }
        });

        listView.setOnItemLongClickListener((view, position) -> {
            if (getParentActivity() == null || parentLayout == null || !(view instanceof LanguageCell)) {
                return false;
            }
            LanguageCell cell = (LanguageCell) view;
            LocaleController.LocaleInfo localeInfo = cell.getCurrentLocale();
            if (localeInfo == null || localeInfo.pathToFile == null || localeInfo.isRemote() && localeInfo.serverIndex != Integer.MAX_VALUE) {
                return false;
            }
            final LocaleController.LocaleInfo finalLocaleInfo = localeInfo;
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setMessage(LocaleController.getString("DeleteLocalization", R.string.DeleteLocalization));
            builder.setTitle(LocaleController.getString("AppName", R.string.AppName));
            builder.setPositiveButton(LocaleController.getString("Delete", R.string.Delete), (dialogInterface, i) -> {
                if (LocaleController.getInstance().deleteLanguage(finalLocaleInfo, currentAccount)) {
                    fillLanguages();
                    if (searchResult != null) {
                        searchResult.remove(finalLocaleInfo);
                    }
                    if (listAdapter != null) {
                        listAdapter.notifyDataSetChanged();
                    }
                    if (searchListViewAdapter != null) {
                        searchListViewAdapter.notifyDataSetChanged();
                    }
                }
            });
            builder.setNegativeButton(LocaleController.getString("Cancel", R.string.Cancel), null);
            showDialog(builder.create());
            return true;
        });

        listView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING && searching && searchWas) {
                    AndroidUtilities.hideKeyboard(getParentActivity().getCurrentFocus());
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.suggestedLangpack) {
            if (listAdapter != null) {
                fillLanguages();
                listAdapter.notifyDataSetChanged();
            }
        }
    }

    private void fillLanguages() {
        final LocaleController.LocaleInfo currentLocale = LocaleController.getInstance().getCurrentLocaleInfo();
        Comparator<LocaleController.LocaleInfo> comparator = (o, o2) -> {
            if (o == currentLocale) {
                return -1;
            } else if (o2 == currentLocale) {
                return 1;
            } else if (o.serverIndex == o2.serverIndex) {
                return o.name.compareTo(o2.name);
            }
            if (o.serverIndex > o2.serverIndex) {
                return 1;
            } else if (o.serverIndex < o2.serverIndex) {
                return -1;
            }
            return 0;
        };

        sortedLanguages = new ArrayList<>();
        unofficialLanguages = new ArrayList<>(LocaleController.getInstance().unofficialLanguages);

        ArrayList<LocaleController.LocaleInfo> arrayList = LocaleController.getInstance().languages;
        for (int a = 0, size = arrayList.size(); a < size; a++) {
            LocaleController.LocaleInfo info = arrayList.get(a);
            if (info.serverIndex != Integer.MAX_VALUE) {
                sortedLanguages.add(info);
            } else {
                unofficialLanguages.add(info);
            }
        }
        Collections.sort(sortedLanguages, comparator);
        Collections.sort(unofficialLanguages, comparator);
    }

    public void search(final String query) {
        if (query == null) {
            searchResult = null;
        } else {
            try {
                if (searchTimer != null) {
                    searchTimer.cancel();
                }
            } catch (Exception e) {
                FileLog.e(e);
            }
            searchTimer = new Timer();
            searchTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    try {
                        searchTimer.cancel();
                        searchTimer = null;
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                    processSearch(query);
                }
            }, 100, 300);
        }
    }

    private void processSearch(final String query) {
        Utilities.searchQueue.postRunnable(() -> {

            String q = query.trim().toLowerCase();
            if (q.length() == 0) {
                updateSearchResults(new ArrayList<>());
                return;
            }
            long time = System.currentTimeMillis();
            ArrayList<LocaleController.LocaleInfo> resultArray = new ArrayList<>();

            for (int a = 0, N = unofficialLanguages.size(); a < N; a++) {
                LocaleController.LocaleInfo c = unofficialLanguages.get(a);
                if (c.name.toLowerCase().contains(query) || c.nameEnglish.toLowerCase().contains(query)) {
                    resultArray.add(c);
                }
            }

            for (int a = 0, N = sortedLanguages.size(); a < N; a++) {
                LocaleController.LocaleInfo c = sortedLanguages.get(a);
                if (c.name.toLowerCase().contains(query) || c.nameEnglish.toLowerCase().contains(query)) {
                    if (!resultArray.contains(c)) {
                        resultArray.add(c);
                    }
                }
            }

            updateSearchResults(resultArray);
        });
    }

    private void updateSearchResults(final ArrayList<LocaleController.LocaleInfo> arrCounties) {
        AndroidUtilities.runOnUIThread(() -> {
            searchResult = arrCounties;
            searchListViewAdapter.notifyDataSetChanged();
        });
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;
        private boolean search;

        public ListAdapter(Context context, boolean isSearch) {
            mContext = context;
            search = isSearch;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == 0;
        }

        @Override
        public int getItemCount() {
            if (search) {
                if (searchResult == null || searchResult.isEmpty()) {
                    return 0;
                }
                return searchResult.size();
            } else {
                int count = sortedLanguages.size();
                if (count != 0) {
                    count += 2;
                }
                if (!unofficialLanguages.isEmpty()) {
                    count += unofficialLanguages.size() + 1;
                }
                return count;
            }
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0: {
                    view = new LanguageCell(mContext, false);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                }
                case 1:
                default: {
                    view = new View(mContext);
                    RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT);
                    layoutParams.leftMargin = AndroidUtilities.dp(10);
                    layoutParams.rightMargin = AndroidUtilities.dp(10);
                    layoutParams.height = AndroidUtilities.dp(10);
                    view.setLayoutParams(layoutParams);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                    break;
                }
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case 0: {
                    LanguageCell textSettingsCell = (LanguageCell) holder.itemView;
                    LocaleController.LocaleInfo localeInfo;
                    boolean last;
                    if (search) {
                        localeInfo = searchResult.get(position);
                        last = position == searchResult.size() - 1;
                    } else if (!unofficialLanguages.isEmpty() && position >= 0 && position < unofficialLanguages.size()) {
                        localeInfo = unofficialLanguages.get(position);
                        last = position == unofficialLanguages.size() - 1;
                    } else {
                        if (!unofficialLanguages.isEmpty()) {
                            position -= unofficialLanguages.size() + 1;
                        }

                        localeInfo = sortedLanguages.get(position == 0 ? 0 : position - 1);
                        last = position == sortedLanguages.size();
                    }
                    if (localeInfo.isLocal()) {
                        textSettingsCell.setLanguage(localeInfo, String.format("%1$s (%2$s)", localeInfo.name, LocaleController.getString("LanguageCustom", R.string.LanguageCustom)), !last && position != 0);
                    } else {
                        textSettingsCell.setLanguage(localeInfo, null, (search || position != 0) && !last);
                    }
                    textSettingsCell.setLanguageSelected(localeInfo == selectedLanguage);
                    if ((search && getItemCount() == 1) || (!search && (localeInfo == LocaleController.getInstance().getCurrentLocaleInfo() || getItemCount() == 3))) {
                        textSettingsCell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if ((search && position == 0) || (!search && position == 2)) {
                        textSettingsCell.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                    } else if (last) {
                        textSettingsCell.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                    }

                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int i) {
            if (search) {
                return 0;
            } else {
                if (!unofficialLanguages.isEmpty() && (i == unofficialLanguages.size() || i == unofficialLanguages.size() + sortedLanguages.size() + 1) ||
                        unofficialLanguages.isEmpty() && (i == 1 || i == sortedLanguages.size() + 1)) {
                    return 1;
                }
                return 0;
            }
        }
    }

    @Override
    public ThemeDescription[] getThemeDescriptions() {
        return new ThemeDescription[]{
                new ThemeDescription(listView, ThemeDescription.FLAG_CELLBACKGROUNDCOLOR, new Class[]{LanguageCell.class}, null, null, null, Theme.key_windowBackgroundWhite),
                new ThemeDescription(fragmentView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundGray),

                new ThemeDescription(actionBar, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(listView, ThemeDescription.FLAG_LISTGLOWCOLOR, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_ITEMSCOLOR, null, null, null, null, Theme.key_actionBarDefaultIcon),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_TITLECOLOR, null, null, null, null, Theme.key_actionBarDefaultTitle),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SELECTORCOLOR, null, null, null, null, Theme.key_actionBarDefaultSelector),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SEARCH, null, null, null, null, Theme.key_actionBarDefaultSearch),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SEARCHPLACEHOLDER, null, null, null, null, Theme.key_actionBarDefaultSearchPlaceholder),

                new ThemeDescription(listView, ThemeDescription.FLAG_SELECTOR, null, null, null, null, Theme.key_listSelector),

                new ThemeDescription(emptyView, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_emptyListPlaceholder),

                new ThemeDescription(listView, 0, new Class[]{View.class}, Theme.dividerPaint, null, null, Theme.key_divider),

                new ThemeDescription(listView, ThemeDescription.FLAG_BACKGROUNDFILTER, new Class[]{ShadowSectionCell.class}, null, null, null, Theme.key_windowBackgroundGrayShadow),

                new ThemeDescription(listView, 0, new Class[]{LanguageCell.class}, new String[]{"textView"}, null, null, null, Theme.key_windowBackgroundWhiteBlackText),
                new ThemeDescription(listView, 0, new Class[]{LanguageCell.class}, new String[]{"textView2"}, null, null, null, Theme.key_windowBackgroundWhiteGrayText3),
                new ThemeDescription(listView, 0, new Class[]{LanguageCell.class}, new String[]{"checkImage"}, null, null, null, Theme.key_featuredStickers_addedIcon),
        };
    }

    @Override
    public void onStart(boolean focus) {
    }

    @Override
    public void onSearchExpand() {
        searching = true;
    }

    @Override
    public void onSearchCollapse() {
        search(null);
        searching = false;
        searchWas = false;
        if (listView != null) {
            listView.setAdapter(listAdapter);
        }
        if (emptyView != null) {
            emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onTextChange(String text) {
        search(text);
        if (text.length() != 0) {
            searchWas = true;
            if (listView != null) {
                listView.setAdapter(searchListViewAdapter);
            }
        } else {
            onSearchCollapse();
        }
    }
}
