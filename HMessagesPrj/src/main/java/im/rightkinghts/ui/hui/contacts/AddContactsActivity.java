package im.rightkinghts.ui.hui.contacts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.blankj.utilcode.util.RegexUtils;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.ContactsController;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCContacts;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseSearchViewFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.dialogs.WalletDialog;
import im.rightkinghts.ui.fragments.ContactsFragment;
import im.rightkinghts.ui.hui.chats.NewProfileActivity;
import im.rightkinghts.ui.hui.discovery.QrScanActivity;
import im.rightkinghts.ui.hui.mine.QrCodeActivity;
import im.rightkinghts.ui.hui.wallet_public.utils.WalletErrorUtil;
import im.rightkinghts.ui.hviews.search.MrySearchView;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/23 11:00
 * Description: 添加联系人界面
 * 从{@link ContactsFragment}跳转，相关联系添加的功能
 */
public class AddContactsActivity extends BaseSearchViewFragment {

    //默认进入后显示的四个icon item
    private static final int VIEW_TYPE_LIST_ICON = 0;
    //搜索结果页面list 的 item
    private static final int VIEW_TYPE_LIST_SEARCH_RESULT = 1;
    //搜索结果页面没有搜索到用户时
    private static final int VIEW_TYPE_LIST_SEARCH_EMPTY = 2;
    //搜索中
    private static final int VIEW_TYPE_LIST_SEARCHING = 3;
    //搜索出错
    private static final int VIEW_TYPE_LIST_SEARCH_ERROR = 4;

    //空视图或错误视图的图片id
    private static final int ID_EMPTY_IMAGE_VIEW = 0x54656;
    //空视图或错误视图的文字id
    private static final int ID_EMPTY_TEXT_VIEW = 0x54657;


    @BindView(R.id.searchView)
    MrySearchView searchView;
    @BindView(R.id.rcvList)
    RecyclerListView rcvList;
    @BindView(R.id.tvSearchHeader)
    TextView tvSearchHeader;
    @BindView(R.id.tvSearchNumber)
    TextView tvSearchNumber;
    @BindView(R.id.llSearchLayout)
    LinearLayout llSearchLayout;
    @BindView(R.id.searchLayout)
    FrameLayout searchLayout;
    private Context mContext;

    private ListAdapter mAdapter;

    private List<TLRPC.User> mSearchResultList;

    private int rowCount;
    private int offset;
    private int myQRCode;
    private int codeScan;
    private int phoneBook;
    private int inviteMore;
    private int lastSectionRow;

    private boolean searching;

    private int reqId;
    private int from_type;


    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        offset = -1;
        if (BuildVars.ENABLE_QR_CODE){
            myQRCode = rowCount++;
        }else {
            myQRCode = -1;
        }

        codeScan = rowCount++;
//        phoneBook = rowCount++;
        phoneBook = -1;
        if (BuildVars.ENABLE_SHOW_INVITE_MORE) {
            inviteMore = rowCount++;
        }else {
            inviteMore = -1;
        }
        lastSectionRow = -1;
        return true;
    }

    @SuppressLint("InflateParams")
    @Override
    public View createView(Context context) {
        this.mContext = context;
        fragmentView = LayoutInflater.from(mContext).inflate(R.layout.activity_add_contacts, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        useButterKnife();
        //((MyScrollView) fragmentView).setFillViewport(true);
        initActionBar();
        initView();
        initList();
        super.createView(context);
        return fragmentView;
    }

    private void initActionBar() {
        actionBar.setTitle(LocaleController.getString("AddFriends", R.string.AddFriends));
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        actionBar.setCastShadows(false);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });
    }

    private void initView() {
        llSearchLayout.setVisibility(View.GONE);
        llSearchLayout.setOnClickListener(v -> searchUser(tvSearchNumber.getText().toString()));
        tvSearchHeader.setText(LocaleController.getString("SearchHint", R.string.SearchHint));
        tvSearchNumber.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
    }

    private void initList() {
        rcvList = fragmentView.findViewById(R.id.rcvList);
        rcvList.setHasFixedSize(true);
        rcvList.setNestedScrollingEnabled(false);
        rcvList.setVerticalScrollBarEnabled(false);
        rcvList.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false));
        mAdapter = new ListAdapter();
        rcvList.setAdapter(mAdapter);
        rcvList.setOnItemClickListener((view, position) -> {
            //默认的
            if (mAdapter.mType == VIEW_TYPE_LIST_ICON) {
                if (position == myQRCode) {
                    QrCodeActivity qrCodeActivity = new QrCodeActivity(getUserConfig().getClientUserId());
                    presentFragment(qrCodeActivity);
                } else if (position == codeScan) {
                    presentFragment(new QrScanActivity(), false, true);
                } else if (position == phoneBook) {
                    presentFragment(new PhonebookUsersActivity());
                } else if (position == inviteMore) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.setType("text/plain");
                        String text = ContactsController.getInstance(currentAccount).getInviteText(0);
                        intent.putExtra(Intent.EXTRA_TEXT, text);
                        getParentActivity().startActivityForResult(Intent.createChooser(intent, text), 500);
                    } catch (Exception e) {
                        FileLog.e(e);
                    }
                }
            }
            //搜索结果
            else if (mAdapter.mType == VIEW_TYPE_LIST_SEARCH_RESULT) {
                TLRPC.User user = mSearchResultList.get(position);
                if (user != null) {
                    if (searchView != null && searchView.isSearchFieldVisible()) {
                        searchView.closeSearchField(false);
                    }

                    if (user.self || user.contact) {
                        Bundle bundle = new Bundle();
                        bundle.putInt("user_id", user.id);
                        presentFragment(new NewProfileActivity(bundle), true);
                    } else {
                        Bundle bundle = new Bundle();
                        bundle.putInt("from_type", from_type);
                        presentFragment(new AddContactsInfoActivity(bundle, user), true);
                    }
                }
            }
        });
    }

    @Override
    protected MrySearchView getSearchView() {
        searchLayout.setBackgroundColor(Theme.getColor(Theme.key_searchview_solidColor));
        searchView.setEditTextBackground(getParentActivity().getDrawable(R.drawable.shape_edit_bg));
        searchView.setHintText(LocaleController.getString("UserNameOrPhoneNumberSearch", R.string.UserNameOrPhoneNumberSearch));
        return searchView;
    }

    @Override
    public void onSearchExpand() {
        searching = true;
//        rcvList.setVisibility(View.GONE);
        setAdapterViewType(VIEW_TYPE_LIST_SEARCH_RESULT);
    }

    @Override
    public boolean canCollapseSearch() {
        return true;
    }

    @Override
    public void onSearchCollapse() {
        searching = false;
        mSearchResultList = null;
//        llSearchLayout.setVisibility(View.GONE);
//        rcvList.setVisibility(View.VISIBLE);
        cancelRequest();
        setAdapterViewType(VIEW_TYPE_LIST_ICON);
    }

    @Override
    public void onTextChange(String text) {
        llSearchLayout.setVisibility(text.length() > 0 ? View.VISIBLE : View.GONE);

        if (text.length() > 0) {
            tvSearchNumber.setText(text);
            llSearchLayout.setEnabled(text.length() > 0);
            mSearchResultList = null;
            setAdapterViewType(VIEW_TYPE_LIST_SEARCH_RESULT);
            //searchUser(text);
        } else {
            mSearchResultList = null;
            setAdapterViewType(VIEW_TYPE_LIST_SEARCH_RESULT);
        }
    }

    @Override
    public void onActionSearch(String trim) {
        AndroidUtilities.hideKeyboard(fragmentView);
    }

    /**
     * 通过手机号码或者用户搜索用户
     */
    private void searchUser(final String inputText) {
        TLRPCContacts.SearchUserByPhone req = new TLRPCContacts.SearchUserByPhone();
        req.phone = inputText;
        cancelRequest();
        setAdapterViewType(VIEW_TYPE_LIST_SEARCHING);
        getConnectionsManager().bindRequestToGuid(reqId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            reqId = 0;
            llSearchLayout.setVisibility(View.GONE);
            if (error != null) {
                if (!TextUtils.isEmpty(error.text)) {
                    setAdapterViewType(VIEW_TYPE_LIST_SEARCH_ERROR, WalletErrorUtil.getErrorDescription(error.text));
                    WalletDialog dialog = new WalletDialog(getParentActivity());
                    dialog.setMessage(WalletErrorUtil.getErrorDescription(error.text));
                    dialog.setPositiveButton(LocaleController.getString("confirm", R.string.confirm), null);
                    showDialog(dialog);
                }
            } else if (response instanceof TLRPC.TL_contacts_found && !getParentActivity().isFinishing()) {
                TLRPC.TL_contacts_found contactsFound = (TLRPC.TL_contacts_found) response;
                mSearchResultList = contactsFound.users;
                if (mSearchResultList != null && mAdapter != null) {
                    if (mSearchResultList.size() == 0) {
                        setAdapterViewType(VIEW_TYPE_LIST_SEARCH_EMPTY);
                        WalletDialog dialog = new WalletDialog(getParentActivity());
                        dialog.setMessage(LocaleController.getString("UserNotExist", R.string.UserNotExist));
                        dialog.setPositiveButton(LocaleController.getString("confirm", R.string.confirm), null);
                        showDialog(dialog);
                    } else {
                        if (mSearchResultList.size() > 1) {
                            mSearchResultList = mSearchResultList.subList(0, 1);
                        }
                        setAdapterViewType(VIEW_TYPE_LIST_SEARCH_RESULT);
                        if (RegexUtils.isMobileSimple(inputText)) {
                            from_type = AddContactsInfoActivity.FROM_PHONE_SEARCH;
                        } else {
                            from_type = AddContactsInfoActivity.FROM_APP_CODE_SEARCH;
                        }
                    }
                }
            }
        })), classGuid);
    }

    private void cancelRequest() {
        if (reqId != 0) {
            getConnectionsManager().cancelRequest(reqId, true);
            reqId = 0;
        }
    }

    private void setAdapterViewType(int viewType) {
        setAdapterViewType(viewType, null);
    }

    private void setAdapterViewType(int viewType, String errorText) {
        if (mAdapter != null) {
            if (mAdapter.mType != viewType) {
                mAdapter.setType(viewType);
                mAdapter.setErrorText(errorText);
                mAdapter.notifyDataSetChanged();
            } else if (viewType == VIEW_TYPE_LIST_SEARCH_ERROR && errorText != null && !errorText.equals(mAdapter.mErrorText)) {
                mAdapter.setErrorText(errorText);
                mAdapter.notifyDataSetChanged();
            } else if (mAdapter.mType != VIEW_TYPE_LIST_SEARCHING) {
                mAdapter.notifyDataSetChanged();
            }
        }
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private int mType = VIEW_TYPE_LIST_ICON;

        private String mErrorText;

        public ListAdapter() {
        }

        public void setErrorText(String errorText) {
            this.mErrorText = errorText;
        }

        public void setType(int type) {
            this.mType = type;
            if (type != VIEW_TYPE_LIST_SEARCH_ERROR) {
                mErrorText = null;
            }
        }

        @Override
        public int getItemCount() {
            if (mType == VIEW_TYPE_LIST_SEARCH_RESULT) {
                return mSearchResultList != null ? mSearchResultList.size() : 0;
            } else if (mType == VIEW_TYPE_LIST_SEARCH_EMPTY || mType == VIEW_TYPE_LIST_SEARCHING) {
                return 1;
            } else {
                return rowCount;
            }
        }

        @Override
        public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
            final int viewType = holder.getItemViewType();
            return viewType != VIEW_TYPE_LIST_SEARCH_EMPTY && viewType != VIEW_TYPE_LIST_SEARCHING && viewType != VIEW_TYPE_LIST_SEARCH_ERROR;
        }

        @SuppressLint("SetTextI18n")
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            final int viewType = holder.getItemViewType();
            //默认的
            if (viewType == VIEW_TYPE_LIST_ICON) {
                ImageView itemImage = holder.itemView.findViewById(R.id.itemImage);
                TextView itemTitle = holder.itemView.findViewById(R.id.itemTitle);
                TextView itemSubTitle = holder.itemView.findViewById(R.id.itemSubTitle);
                View vDivider = holder.itemView.findViewById(R.id.vDivider);
                itemTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                itemSubTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
                vDivider.setBackgroundColor(Theme.getColor(Theme.key_divider));
                if (position == myQRCode) {
                    itemImage.setImageResource(R.mipmap.icon_my_qr_code);
                    itemTitle.setText(LocaleController.getString("MyQRCode", R.string.MyQRCode));
                    itemSubTitle.setText(LocaleController.getString("ShareToAdd", R.string.ShareToAdd));
                } else if (position == codeScan) {
                    itemImage.setImageResource(R.mipmap.icon_qr_scan);
                    itemTitle.setText(LocaleController.getString("Scan", R.string.Scan));
                    itemSubTitle.setText(LocaleController.getString("QRCodeScanToAdd", R.string.QRCodeScanToAdd));
                } else if (position == phoneBook) {
                    itemImage.setImageResource(R.mipmap.icon_mail_list);
                    itemTitle.setText(LocaleController.getString("AppContacts", R.string.AppContacts));
                    itemSubTitle.setText(LocaleController.getString("AddContactsFriend", R.string.AddContactsFriend));
                } else if (position == inviteMore) {
                    itemImage.setImageResource(R.mipmap.icon_invite_more);
                    itemTitle.setText(LocaleController.getString("InviteMore", R.string.InviteMore));
                    itemSubTitle.setText(LocaleController.getString("InviteApps", R.string.InviteApps));
                }
                if (position == getItemCount() - 1) {
                    vDivider.setVisibility(View.GONE);
                    holder.itemView.setBackground(Theme.createRoundRectDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
                } else if (position == 0) {
                    holder.itemView.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite)));
                }
            }
            //搜索结果
            else if (viewType == VIEW_TYPE_LIST_SEARCH_RESULT) {
                BackupImageView itemImage = holder.itemView.findViewById(R.id.itemImage);
                TextView itemTitle = holder.itemView.findViewById(R.id.itemTitle);
                TextView itemSubTitle = holder.itemView.findViewById(R.id.itemSubTitle);
                View vDivider = holder.itemView.findViewById(R.id.vDivider);
                itemTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                itemSubTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
                vDivider.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                if (mSearchResultList != null && position < mSearchResultList.size()) {
                    final TLRPC.User user = mSearchResultList.get(position);
                    if (user != null) {
                        AvatarDrawable avatarDrawable = new AvatarDrawable();
                        avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                        avatarDrawable.setInfo(user);
                        itemImage.setRoundRadius(AndroidUtilities.dp(7.5f));
                        itemImage.setImage(ImageLocation.getForUser(user, false), "34_34", avatarDrawable, user);

                        String userName;
                        if (user.first_name != null) {
                            userName = user.first_name;
                        } else if (user.last_name != null) {
                            userName = user.last_name;
                        } else {
                            userName = LocaleController.getString("NumberUnknown", R.string.NumberUnknown);
                        }
                        itemTitle.setText(userName);
                        itemSubTitle.setText(LocaleController.formatUserStatus(currentAccount, user));
                    }
                } else {
                    itemImage.setImageResource(R.drawable.round_grey);
                }
                if (position == getItemCount() - 1) {
                    vDivider.setVisibility(View.GONE);
                }
            }
            //没有搜索到内容
            else if (viewType == VIEW_TYPE_LIST_SEARCH_EMPTY || viewType == VIEW_TYPE_LIST_SEARCH_ERROR) {
                ImageView iv = holder.itemView.findViewById(ID_EMPTY_IMAGE_VIEW);
                TextView tv = holder.itemView.findViewById(ID_EMPTY_TEXT_VIEW);
                if (viewType == VIEW_TYPE_LIST_SEARCH_EMPTY) {
//                    iv.setImageResource(R.mipmap.img_empty_contacts);
//                    tv.setText(LocaleController.getString("UserNotExist", R.string.UserNotExist));
                } else {
//                    iv.setImageResource(R.mipmap.img_empty_channels);
//                    tv.setText(mErrorText + "");

                }
                iv.setImageResource(0);
                tv.setText(null);
            }
        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        @SuppressLint("InflateParams")
        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = null;
            if (viewType == VIEW_TYPE_LIST_ICON) {
                view = LayoutInflater.from(mContext).inflate(R.layout.item_add_contacts_layout, null, false);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(65)));
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            } else if (viewType == VIEW_TYPE_LIST_SEARCH_RESULT) {
                view = LayoutInflater.from(mContext).inflate(R.layout.item_add_contacts_search_result_layout, null, false);
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(65)));
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            } else if (viewType == VIEW_TYPE_LIST_SEARCH_EMPTY || viewType == VIEW_TYPE_LIST_SEARCH_ERROR) {
                view = new FrameLayout(mContext);
                LinearLayout ll = new LinearLayout(mContext);
                ll.setOrientation(LinearLayout.VERTICAL);
                ll.setGravity(Gravity.CENTER);
                ImageView iv = new ImageView(mContext);
                iv.setId(ID_EMPTY_IMAGE_VIEW);
                ll.addView(iv, LayoutHelper.createLinear(167, 104, Gravity.CENTER, 0, 0, 0, 8));
                TextView tv = new TextView(mContext);
                tv.setId(ID_EMPTY_TEXT_VIEW);
                tv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText4));
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                ll.addView(tv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER, 0, 8, 0, 0));
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.MATCH_PARENT));
                ((FrameLayout) view).addView(ll, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));
            } else if (viewType == VIEW_TYPE_LIST_SEARCHING) {
                view = new FrameLayout(mContext);
                ProgressBar progressBar = new ProgressBar(mContext);
                ColorStateList colorStateList = ColorStateList.valueOf(Theme.getColor(Theme.key_actionBarTabActiveText));
                if (Build.VERSION.SDK_INT >= 21) {
                    progressBar.setIndeterminateTintList(colorStateList);
                    progressBar.setIndeterminateTintMode(PorterDuff.Mode.MULTIPLY);
                } else {
                    progressBar.setIndeterminate(true);
                }
                ((FrameLayout) view).addView(progressBar, LayoutHelper.createFrame(40, 40, Gravity.CENTER));
                view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.MATCH_PARENT));
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public int getItemViewType(int position) {
            return mType;
        }
    }

    /**
     * 判断是否是用用户名进行的搜索用户
     *
     * @param inputText 输入的字符
     * @return true:是搜索的用户名  false:是搜索的手机号
     */
    private boolean checkSearchByAccountName(String inputText) {
        if (!inputText.matches("^\\w{5,32}$")) {
            return false;
        }
        if (inputText.matches("(^_|^\\d|_$|__)")) {
            return false;
        }
        if (inputText.contains("3549")) {
            return false;
        }
        return true;
    }

}
