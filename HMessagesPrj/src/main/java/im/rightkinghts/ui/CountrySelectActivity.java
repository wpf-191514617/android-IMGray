package im.rightkinghts.ui;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;
import java.util.regex.Pattern;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.Utilities;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseSearchViewFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.actionbar.ThemeDescription;
import im.rightkinghts.ui.cells.LetterSectionCell;
import im.rightkinghts.ui.cells.TextSettingsCell;
import im.rightkinghts.ui.components.EmptyTextProgressView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.decoration.StickyDecoration;
import im.rightkinghts.ui.hui.CharacterParser;
import im.rightkinghts.ui.hui.decoration.TopBottomDecoration;
import im.rightkinghts.ui.hviews.search.MrySearchView;
import im.rightkinghts.ui.hviews.sidebar.SideBar;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019/11/27 13:51
 * last-modify-date:  2019/11/27 13:51
 * description: 选择国家页面
 */
public class CountrySelectActivity extends BaseSearchViewFragment {


    public interface CountrySelectActivityDelegate {
        void didSelectCountry(Country country);
    }

    private SideBar sideBar;
    private RecyclerListView listView;
    private EmptyTextProgressView emptyView;
    private CountryAdapter listViewAdapter;
    private CountrySearchAdapter searchListViewAdapter;

    private boolean searchWas;
    private boolean searching;
    private boolean needPhoneCode;
    private boolean needChangeChar;

    private CountrySelectActivityDelegate delegate;

    public CountrySelectActivity(boolean phoneCode) {
        super();
        needPhoneCode = phoneCode;
    }

    @Override
    public boolean onFragmentCreate() {
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        if (listView != null) {
            listView.setOnScrollListener(null);
        }
        super.onFragmentDestroy();
    }

    @Override
    protected MrySearchView getSearchView() {
        searchView = new MrySearchView(getParentActivity());
//        ((FrameLayout) fragmentView).addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 55));
        int margin = AndroidUtilities.dp(10);
        ((FrameLayout) fragmentView).addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 35, margin, margin, margin, margin));
        return searchView;
    }

    @Override
    public View createView(Context context) {
        searching = false;
        searchWas = false;
        fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        FrameLayout frameLayout = (FrameLayout) fragmentView;
        initActionBar();
        super.createView(context);
        initList(frameLayout, context);
        initSideBar(frameLayout, context);
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setCastShadows(false);
        actionBar.setTitle(LocaleController.getString("ChooseCountry", R.string.ChooseCountry));

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

//    private void initSearchView(FrameLayout frameLayout, Context context) {
//        searchView = new MrySearchView(context);
//        frameLayout.addView(searchView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 46));
//
//        searchView.setBackgroundColor(Theme.getColor(Theme.key_actionBarDefault));
//        searchView.setHintText(LocaleController.getString("Search", R.string.Search));
//        searchView.setFieldBackground(R.drawable.shape_search_gray);
//        searchView.setiSearchViewDelegate(new MrySearchView.ISearchViewDelegate() {
//            @Override
//            public void onStart(boolean focus) {
//                if (focus) {
//                } else {
//                }
//            }
//
//            @Override
//            public void onSearchExpand() {
//                searching = true;
//            }
//
//            @Override
//            public boolean canCollapseSearch() {
//                return true;
//            }
//
//            @Override
//            public void onSearchCollapse() {
//                searchListViewAdapter.search(null);
//                searching = false;
//                searchWas = false;
//                listView.setAdapter(listViewAdapter);
//                listView.setFastScrollVisible(false);
//                emptyView.setText(LocaleController.getString("ChooseCountry", R.string.ChooseCountry));
//
//            }
//
//            @Override
//            public void onTextChange(String text) {
//                searchListViewAdapter.search(text);
//                if (text.length() != 0) {
//                    searchWas = true;
//                    if (listView != null) {
//                        listView.setAdapter(searchListViewAdapter);
//                        listView.setFastScrollVisible(false);
//                    }
//                    if (emptyView != null) {
//
//                    }
//                }
//            }
//        });
//    }

    @Override
    protected void initSearchView() {
        super.initSearchView();
        searchView.setHintText(LocaleController.getString("Search", R.string.Search));
//        searchView.setFieldBackground(R.drawable.shape_search_gray);
    }

    private void initList(FrameLayout frameLayout, Context context) {
        listViewAdapter = new CountryAdapter(context);
        searchListViewAdapter = new CountrySearchAdapter(context, listViewAdapter.getCountries());


        emptyView = new EmptyTextProgressView(context);
        emptyView.showTextView();
        emptyView.setShowAtCenter(true);
        emptyView.setText(LocaleController.getString("NoResult", R.string.NoResult));
        frameLayout.addView(emptyView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, 0, AndroidUtilities.dp(55), 0, 0));

        listView = new RecyclerListView(context);
        listView.setOverScrollMode(View.OVER_SCROLL_NEVER);
//        listView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(7.5f), Theme.getColor(Theme.key_windowBackgroundWhite)));
        listView.setEmptyView(emptyView);
        listView.setVerticalScrollBarEnabled(false);

        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        StickyDecoration.Builder decorationBuilder = StickyDecoration.Builder
                .init(position -> {
                    if (searchWas) {
                        if (searchListViewAdapter != null && searchListViewAdapter.getItemCount() > 0) {
                            String name = searchListViewAdapter.getItem(0).name;
                            if (!TextUtils.isEmpty(name)) {
                                if (needChangeChar) {
                                    name = CharacterParser.getInstance().getSelling(name).substring(0, 1).toUpperCase();
                                } else {
                                    name = name.substring(0, 1).toUpperCase();
                                }
                                return name;
                            }
                        }
                    } else {
                        //组名回调
                        if (listViewAdapter.getItemCount() > position && position > -1) {
                            //获取组名，用于判断是否是同一组
                            String letter = listViewAdapter.getLetter(position);
                            return letter;
                        }
                    }
                    return null;
                })
                .setGroupBackground(Theme.getColor(Theme.key_windowBackgroundGray))
                .setGroupTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText))
                .setGroupTextTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"))
                .setGroupHeight(AndroidUtilities.dp(24))
                .setDivideColor(Color.parseColor("#EE96BC"))
                .setGroupTextSize(AndroidUtilities.dp(14))
                .setTextSideMargin(AndroidUtilities.dp(15));

        StickyDecoration decoration = decorationBuilder.build();

        listView.addItemDecoration(decoration);
        listView.addItemDecoration(TopBottomDecoration.getDefaultTopBottomCornerBg(0, 10, 7.5f));
        listView.setAdapter(listViewAdapter);
        listView.setVerticalScrollbarPosition(LocaleController.isRTL ? RecyclerListView.SCROLLBAR_POSITION_LEFT : RecyclerListView.SCROLLBAR_POSITION_RIGHT);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(10), AndroidUtilities.dp(55), AndroidUtilities.dp(10), 0));

        listView.setOnItemClickListener((view, position) -> {
            Country country;
            if (searching && searchWas) {
                country = searchListViewAdapter.getItem(position);
            } else {
                int section = listViewAdapter.getSectionForPosition(position);
                int row = listViewAdapter.getPositionInSectionForPosition(position);
                if (row < 0 || section < 0) {
                    return;
                }
                country = listViewAdapter.getItem(section, row);
            }
            if (position < 0) {
                return;
            }
            finishFragment();
            if (country != null && delegate != null) {
                delegate.didSelectCountry(country);
            }
        });

        listView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING && searching && searchWas) {
                    AndroidUtilities.hideKeyboard(getParentActivity().getCurrentFocus());
                }
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int firstPosition = layoutManager.findFirstVisibleItemPosition();
                String s = listViewAdapter.getLetter(firstPosition);
                if (TextUtils.isEmpty(s) && listViewAdapter.getSectionForPosition(firstPosition) == 0) {
                    s = listViewAdapter.getLetter(listViewAdapter.getPositionForSection(1));
                }
                sideBar.setChooseChar(s);
            }
        });
    }

    private void initSideBar(FrameLayout frameLayout, Context context) {
        TextView textView = new TextView(context);
        textView.setTextSize(50);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        frameLayout.addView(textView, LayoutHelper.createFrame(100, 100, Gravity.CENTER));

        sideBar = new SideBar(context);
        sideBar.setCharsOnly();
        sideBar.setTextView(textView);
        frameLayout.addView(sideBar, LayoutHelper.createFrame(35, 420, Gravity.RIGHT | Gravity.CENTER_VERTICAL, 0, 56, 0, 56));

        sideBar.setOnTouchingLetterChangedListener(s -> {
            int section = 0;
            if (!"#".equals(s)) {
                section = listViewAdapter.getSectionForChar(s.charAt(0));
            }
            int position = listViewAdapter.getPositionForSection(section);
            if (position != -1) {
                listView.getLayoutManager().scrollToPosition(position);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listViewAdapter != null) {
            listViewAdapter.notifyDataSetChanged();
        }
    }

    public void setCountrySelectActivityDelegate(CountrySelectActivityDelegate delegate) {
        this.delegate = delegate;
    }

    public class CountryAdapter extends RecyclerListView.SectionsAdapter {

        private Context mContext;
        private HashMap<String, ArrayList<Country>> countries = new HashMap<>();
        private ArrayList<String> sortedCountries = new ArrayList<>();

        public CountryAdapter(Context context) {
            mContext = context;

            try {
                String countryFileName = null;
                LocaleController.LocaleInfo localeInfo = LocaleController.getInstance().getCurrentLocaleInfo();
                if (localeInfo != null) {
                    if (localeInfo.nameEnglish != null) {
                        switch (localeInfo.nameEnglish) {
                            case "English":
                                countryFileName = "countries.txt";
                                break;
                            case "Simplified Chinese":
                                countryFileName = "countries_cn.txt";
                                needChangeChar = true;
                                break;
                            case "Traditional Chinese":
                                countryFileName = "countries_tw.txt";
                                needChangeChar = true;
                                break;
                        }
                    }
                }
                if (countryFileName == null) {
                    countryFileName = "countries.txt";
                }

                ArrayList<Country> hotCountries = new ArrayList<>();
                Country c1 = new Country();
                c1.name = LocaleController.getString(R.string.China);
                c1.code = "86";
                c1.shortname = "CN";
                c1.phoneFormat = "XXX XXXX XXXX";
                hotCountries.add(c1);
                Country c2 = new Country();
                c2.name = LocaleController.getString(R.string.USA);
                c2.code = "1";
                c2.shortname = "US";
                c2.phoneFormat = "XXX XXX XXXX";
                hotCountries.add(c2);
                countries.put(LocaleController.getString(R.string.Hot), hotCountries);


                InputStream stream = ApplicationLoader.applicationContext.getResources().getAssets().open(countryFileName);
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] args = line.split(";");
                    Country c = new Country();
                    c.code = args[0];
                    c.shortname = args[1];
                    c.name = args[2];
                    if (args.length > 3) {
                        c.phoneFormat = args[3];
                    }
                    String n;
                    if (needChangeChar) {
                        n = CharacterParser.getInstance().getSelling(c.name.substring(0, 1)).toUpperCase();
                        if (n.length() > 1) {
                            n = n.substring(0, 1);
                        }
                    } else {
                        n = c.name.substring(0, 1).toUpperCase();
                    }
                    ArrayList<Country> arr = countries.get(n);
                    if (arr == null) {
                        arr = new ArrayList<>();
                        countries.put(n, arr);
                        sortedCountries.add(n);
                    }
                    arr.add(c);
                }
                reader.close();
                stream.close();
            } catch (Exception e) {
                FileLog.e(e);
            }

            Collections.sort(sortedCountries, String::compareTo);

            sortedCountries.add(0, LocaleController.getString(R.string.Hot));

            for (ArrayList<Country> arr : countries.values()) {
                Collections.sort(arr, (country, country2) -> country.name.compareTo(country2.name));
            }
        }

        public HashMap<String, ArrayList<Country>> getCountries() {
            return countries;
        }

        @Override
        public Country getItem(int section, int position) {
            if (section < 0 || section >= sortedCountries.size()) {
                return null;
            }
            ArrayList<Country> arr = countries.get(sortedCountries.get(section));
            if (position < 0 || position >= arr.size()) {
                return null;
            }
            return arr.get(position);
        }

        @Override
        public boolean isEnabled(int section, int row) {
            ArrayList<Country> arr = countries.get(sortedCountries.get(section));
            return row < arr.size();
        }

        public int getSectionForChar(char section) {
            for (int i = 0; i < getSectionCount() - 1; i++) {
                String sortStr = sortedCountries.get(i);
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
        public int getSectionCount() {
            return sortedCountries.size();
        }

        @Override
        public int getCountForSection(int section) {
            int count = countries.get(sortedCountries.get(section)).size();
            if (section != sortedCountries.size() - 1) {
                count++;
            }
            return count;
        }

        @Override
        public View getSectionHeaderView(int section, View view) {
            if (view == null) {
                view = new LetterSectionCell(mContext);
                ((LetterSectionCell) view).setCellHeight(AndroidUtilities.dp(48));
            }
            ((LetterSectionCell) view).setLetter(sortedCountries.get(section).toUpperCase());
            return view;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0:
                    view = new TextSettingsCell(mContext);
                    view.setPadding(16, 0, 16, 0);
                    break;
                case 1:
                default:
                    view = new View(mContext);
                    //view.setPadding(AndroidUtilities.dp(LocaleController.isRTL ? 24 : 72), AndroidUtilities.dp(8), AndroidUtilities.dp(LocaleController.isRTL ? 72 : 24), AndroidUtilities.dp(8));
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {
            if (holder.getItemViewType() == 0) {
                ArrayList<Country> arr = countries.get(sortedCountries.get(section));
                Country c = arr.get(position);
                ((TextSettingsCell) holder.itemView).setTextAndValue(c.name, needPhoneCode ? "+" + c.code : null, false);
            }
        }

        @Override
        public int getItemViewType(int section, int position) {
            ArrayList<Country> arr = countries.get(sortedCountries.get(section));
            return position < arr.size() ? 0 : 1;
        }

        @Override
        public String getLetter(int position) {
            int section = getSectionForPosition(position);
            if (section == -1) {
                section = sortedCountries.size() - 1;
            }
            return sortedCountries.get(section);
        }

        @Override
        public int getPositionForScrollProgress(float progress) {
            return (int) (getItemCount() * progress);
        }
    }

    public class CountrySearchAdapter extends RecyclerListView.SelectionAdapter {

        private Context mContext;
        private Timer searchTimer;
        private ArrayList<Country> searchResult;
        private HashMap<String, ArrayList<Country>> countries;

        public CountrySearchAdapter(Context context, HashMap<String, ArrayList<Country>> countries) {
            mContext = context;
            this.countries = countries;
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
                        processSearch(query.toLowerCase());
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
                ArrayList<Country> resultArray = new ArrayList<>();

                //是否是输入的英文
                boolean isInputEn = Pattern.compile("([a-zA-Z])").matcher(query).matches();
                String n = query.substring(0, 1).toUpperCase();
                if (!isInputEn) {
                    n = CharacterParser.getInstance().getSelling(n).toUpperCase();
                    if (n.length() > 1) {
                        n = n.substring(0, 1);
                    }
                }
                ArrayList<Country> arr = countries.get(n);
                if (arr != null) {
                    for (Country c : arr) {
                        if (needChangeChar) {
                            if (!isInputEn) {
                                if (c.name.toLowerCase().startsWith(query)) {
                                    resultArray.add(c);
                                }
                            } else {
                                if (CharacterParser.getInstance().getSelling(c.name).toLowerCase().startsWith(query)) {
                                    resultArray.add(c);
                                }
                            }
                        } else {
                            if (c.name.toLowerCase().startsWith(query)) {
                                resultArray.add(c);
                            }
                        }
                    }
                }

                updateSearchResults(resultArray);
            });
        }

        private void updateSearchResults(final ArrayList<Country> arrCounties) {
            AndroidUtilities.runOnUIThread(() -> {
                searchResult = arrCounties;
                notifyDataSetChanged();
            });
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @Override
        public int getItemCount() {
            if (searchResult == null) {
                return 0;
            }
            return searchResult.size();
        }

        public Country getItem(int i) {
            if (i < 0 || i >= searchResult.size()) {
                return null;
            }
            return searchResult.get(i);
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            return new RecyclerListView.Holder(new TextSettingsCell(mContext));
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            Country c = searchResult.get(position);
            ((TextSettingsCell) holder.itemView).setTextAndValue(c.name, needPhoneCode ? "+" + c.code : null, position != searchResult.size() - 1);
        }

        @Override
        public int getItemViewType(int i) {
            return 0;
        }
    }

    @Override
    public ThemeDescription[] getThemeDescriptions() {
        return new ThemeDescription[]{
                new ThemeDescription(fragmentView, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_windowBackgroundWhite),

                new ThemeDescription(actionBar, ThemeDescription.FLAG_BACKGROUND, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(listView, ThemeDescription.FLAG_LISTGLOWCOLOR, null, null, null, null, Theme.key_actionBarDefault),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_ITEMSCOLOR, null, null, null, null, Theme.key_actionBarDefaultIcon),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_TITLECOLOR, null, null, null, null, Theme.key_actionBarDefaultTitle),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SELECTORCOLOR, null, null, null, null, Theme.key_actionBarDefaultSelector),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SEARCH, null, null, null, null, Theme.key_actionBarDefaultSearch),
                new ThemeDescription(actionBar, ThemeDescription.FLAG_AB_SEARCHPLACEHOLDER, null, null, null, null, Theme.key_actionBarDefaultSearchPlaceholder),

                new ThemeDescription(listView, ThemeDescription.FLAG_SELECTOR, null, null, null, null, Theme.key_listSelector),

                new ThemeDescription(listView, 0, new Class[]{View.class}, Theme.dividerPaint, null, null, Theme.key_divider),

                new ThemeDescription(listView, ThemeDescription.FLAG_FASTSCROLL, null, null, null, null, Theme.key_fastScrollActive),
                new ThemeDescription(listView, ThemeDescription.FLAG_FASTSCROLL, null, null, null, null, Theme.key_fastScrollInactive),
                new ThemeDescription(listView, ThemeDescription.FLAG_FASTSCROLL, null, null, null, null, Theme.key_fastScrollText),

                new ThemeDescription(emptyView, ThemeDescription.FLAG_TEXTCOLOR, null, null, null, null, Theme.key_emptyListPlaceholder),

                new ThemeDescription(listView, 0, new Class[]{TextSettingsCell.class}, new String[]{"textView"}, null, null, null, Theme.key_windowBackgroundWhiteBlackText),
                new ThemeDescription(listView, 0, new Class[]{TextSettingsCell.class}, new String[]{"valueTextView"}, null, null, null, Theme.key_windowBackgroundWhiteValueText),

                new ThemeDescription(listView, ThemeDescription.FLAG_SECTIONS, new Class[]{LetterSectionCell.class}, new String[]{"textView"}, null, null, null, Theme.key_windowBackgroundWhiteGrayText4),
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
        if (searchListViewAdapter != null) {
            searchListViewAdapter.search(null);
        }
        searching = false;
        searchWas = false;
        if (listView != null) {
            listView.setAdapter(listViewAdapter);
            listView.setFastScrollVisible(false);
        }
        if (emptyView != null) {
            emptyView.setText(LocaleController.getString("ChooseCountry", R.string.ChooseCountry));
        }
    }

    @Override
    public void onTextChange(String text) {
        searchListViewAdapter.search(text);
        if (text.length() != 0) {
            searchWas = true;
            if (listView != null) {
                listView.setAdapter(searchListViewAdapter);
                listView.setFastScrollVisible(false);
            }
            if (emptyView != null) {

            }
        } else {
            onSearchCollapse();
        }
    }

    @Override
    public void onActionSearch(String trim) {

    }


    public static class Country {
        public String name;
        public String code;
        public String shortname;
        public String phoneFormat;
    }
}
