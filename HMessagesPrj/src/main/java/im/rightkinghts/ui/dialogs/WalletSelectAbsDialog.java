package im.rightkinghts.ui.dialogs;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearScrollOffsetLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BottomSheet;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.recyclerview.OnItemClickListener;
import im.rightkinghts.ui.hui.adapter.pageAdapter.PageHolder;
import im.rightkinghts.ui.hviews.MryFrameLayout;
import im.rightkinghts.ui.hviews.MryLinearLayout;
import im.rightkinghts.ui.hviews.MryRoundButton;
import im.rightkinghts.ui.hviews.MryTextView;


public class WalletSelectAbsDialog<T, D extends WalletSelectAbsDialog, VH extends PageHolder> extends BottomSheet {

    protected MryRoundButton viewDrag;

    protected View titleContainer;
    protected ImageView ivClose;
    protected MryTextView tvTitle;

    protected MryFrameLayout containerRv;
    protected RecyclerListView rv;

    protected MryLinearLayout containerAddButton;
    protected MryTextView tvAdd;

    protected MryRoundButton btnConfirm;
    protected int selectPosition;

    protected boolean allowToOverlayActionBar;
    protected boolean showDragView;
    protected boolean showTitleView;
    protected boolean showCloseView;
    protected boolean showRv;
    protected boolean showSideBar;
    //是否在列表数据为空的情况下自动隐藏列表view
    protected boolean rvAutoHideWhenEmptyData;
    protected boolean showAddBtnView;
    protected boolean showConfirmBtnView;
    //列表是否显示选择的icon图标
    protected boolean showListSelectIcon;

    protected int recyclerViewMaxHeight;

    protected RecyclerListView.SelectionAdapter adapter;
    protected List<T> data;
    protected OnItemClickListener<T> onItemClickListener;
    protected OnConfirmClickListener<T, D> onConfrimClickListener;
    protected OnAddButtonClickListener<D> onAddButtonClickListener;


    public WalletSelectAbsDialog(@NonNull Context context) {
        this(context, 1);
    }

    public WalletSelectAbsDialog(@NonNull Context context, boolean useNestScrollViewAsParent) {
        this(context, 1, useNestScrollViewAsParent);
    }

    public WalletSelectAbsDialog(@NonNull Context context, int backgroundType) {
        this(context, false, backgroundType, false);
    }

    public WalletSelectAbsDialog(@NonNull Context context, int backgroundType, boolean useNestScrollViewAsParent) {
        this(context, false, backgroundType, useNestScrollViewAsParent);
    }

    public WalletSelectAbsDialog(Context context, boolean needFocus, int backgroundType, boolean useNestScrollViewAsParent) {
        super(context, needFocus, backgroundType);
        init(context, needFocus, backgroundType, useNestScrollViewAsParent);
    }

    @Override
    protected final void init(Context context, boolean needFocus, int backgroundType) {
    }

    @SuppressLint("InflateParams")
    protected void init(Context context, boolean needFocus, int backgroundType, boolean useNestScrollViewAsParent) {
        super.init(context, needFocus, backgroundType);
        setBackgroundColor(Theme.getColor(Theme.key_dialogBackgroundGray));
        setApplyTopPadding(false);
        setApplyBottomPadding(false);
        View view = LayoutInflater.from(context).inflate(R.layout.wallet_dialog_select_abs, null, false);
//        if (useNestScrollViewAsParent) {
//            NestedScrollView scrollView = new NestedScrollView(context);
//            scrollView.addView(view, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
//        }
        setCustomView(view);

        initView(view, context);
    }

    protected void initView(View rootView, Context context) {
        showDragView = false;
        showTitleView = true;
        showCloseView = true;
        showRv = true;
        showSideBar = false;
        rvAutoHideWhenEmptyData = true;
        showAddBtnView = false;
        showConfirmBtnView = true;
        showListSelectIcon = true;

        viewDrag = rootView.findViewById(R.id.viewDrag);

        titleContainer = rootView.findViewById(R.id.titleContainer);
        ivClose = rootView.findViewById(R.id.ivClose);
        tvTitle = rootView.findViewById(R.id.tvTitle);

        containerRv = rootView.findViewById(R.id.containerRv);

        containerAddButton = rootView.findViewById(R.id.containerAddButton);
        tvAdd = rootView.findViewById(R.id.tvAdd);

        btnConfirm = rootView.findViewById(R.id.btnConfirm);

        containerRv.setBackgroundColor(Theme.getColor(Theme.key_dialogBackground));
        initRv(context);

        ivClose.setOnClickListener((view1) -> {
            dismiss();
        });
        containerAddButton.setBackgroundColor(Theme.getColor(Theme.key_dialogBackground));
        containerAddButton.setOnClickListener(v -> {
            if (onAddButtonClickListener != null) {
                onAddButtonClickListener.onAddButtonClick((D) WalletSelectAbsDialog.this);
            }
        });
        btnConfirm.setPrimaryRadiusAdjustBoundsFillStyle();
        btnConfirm.setOnClickListener((view1) -> {
            if (onConfrimClickListener != null) {
                onConfrimClickListener.onConfirm((D) WalletSelectAbsDialog.this, selectPosition, getItem(selectPosition));
            }
        });
    }

    protected void initRv(Context context) {
        rv = new RecyclerListView(context) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                super.onMeasure(widthSpec, heightSpec);
                int w = MeasureSpec.getSize(widthSpec);
//                final int height = LayoutManager.chooseSize(heightSpec, getPaddingTop() + getPaddingBottom(), ViewCompat.getMinimumHeight(this));
                final int height = getMeasuredHeight();
                int h = MeasureSpec.getSize(heightSpec);
                //int maxh = AndroidUtilities.statusBarHeight;
                int maxh = applyTopPadding ? AndroidUtilities.dp(8) : 0;
                maxh += applyBottomPadding ? AndroidUtilities.dp(8) : 0;
                if (!allowToOverlayActionBar) {
                    maxh += ActionBar.getCurrentActionBarHeight();
                }
                if (showDragView) {
                    maxh += AndroidUtilities.dp(4 + 16);
                }
                if (showTitleView) {
                    maxh += AndroidUtilities.dp(56);
                }
                if (showAddBtnView) {
                    maxh += AndroidUtilities.dp(56 + 32);
                }
                if (showConfirmBtnView) {
                    maxh += AndroidUtilities.dp(60 + 32 + 26);
                }
                if (AndroidUtilities.displaySize.y > AndroidUtilities.displaySize.x) {
                    h = Math.min(h, AndroidUtilities.displaySize.y - maxh);
                } else {
                    h = Math.min(h, AndroidUtilities.displaySize.x - maxh);
                }
                h = Math.min(h, height);
                if (h <= 0) {
                    h = AndroidUtilities.dp(250);
                }
                if (recyclerViewMaxHeight > 0) {
                    h = Math.min(recyclerViewMaxHeight, h);
                }
                setMeasuredDimension(w, h);
            }
        };
        containerRv.addView(rv, 0, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        rv.setLayoutManager(new LinearScrollOffsetLayoutManager(context));
        rv.setOnItemClickListener((view12, position) -> {
            selectPosition = position;
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            dismiss();
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(view12, position, getItem(position));
            }
        });
        adapter = new RecyclerListView.SelectionAdapter() {
            @Override
            public boolean isEnabled(@NonNull RecyclerView.ViewHolder holder) {
                return WalletSelectAbsDialog.this.isEnabled((VH) holder);
            }

            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                return WalletSelectAbsDialog.this.onCreateViewHolder(parent, viewType);
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                WalletSelectAbsDialog.this.onBindViewHolder(this, (VH) holder, position, getItem(position));
            }

            @Override
            public int getItemCount() {
                return WalletSelectAbsDialog.this.getItemCount();
            }

            @Override
            public int getItemViewType(int position) {
                return WalletSelectAbsDialog.this.getItemViewType(position);
            }
        };
        rv.setAdapter(adapter);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (containerView != null) {
            containerView.setClipToPadding(false);
        }
        if (viewDrag != null) {
            if (showDragView && viewDrag.getVisibility() != View.VISIBLE) {
                viewDrag.setVisibility(View.VISIBLE);
            } else if (!showDragView && viewDrag.getVisibility() != View.GONE) {
                viewDrag.setVisibility(View.GONE);
            }
        }
        if (titleContainer != null && tvTitle != null) {
            if (showTitleView && titleContainer.getVisibility() != View.VISIBLE) {
                titleContainer.setVisibility(View.VISIBLE);
            } else if (!showTitleView && titleContainer.getVisibility() != View.GONE) {
                titleContainer.setVisibility(View.GONE);
            }
        }
        if (titleContainer != null && ivClose != null) {
            if (showCloseView && titleContainer.getVisibility() != View.VISIBLE) {
                titleContainer.setVisibility(View.VISIBLE);
            } else if (!showCloseView && titleContainer.getVisibility() != View.GONE) {
                titleContainer.setVisibility(View.GONE);
            }
        }
        if (containerRv != null) {
            if (showRv) {
                if (rvAutoHideWhenEmptyData && (adapter == null || adapter.getItemCount() == 0) && containerRv.getVisibility() != View.GONE) {
                    containerRv.setVisibility(View.GONE);
                } else if (containerRv.getVisibility() != View.VISIBLE) {
                    containerRv.setVisibility(View.VISIBLE);
                }
            } else if (containerRv.getVisibility() != View.GONE) {
                containerRv.setVisibility(View.GONE);
            }
        }
        if (containerAddButton != null) {
            if (showAddBtnView && containerAddButton.getVisibility() != View.VISIBLE) {
                containerAddButton.setVisibility(View.VISIBLE);
            } else if (!showAddBtnView && containerAddButton.getVisibility() != View.GONE) {
                containerAddButton.setVisibility(View.GONE);
            }
        }
        if (btnConfirm != null) {
            if (showConfirmBtnView && btnConfirm.getVisibility() != View.VISIBLE) {
                btnConfirm.setVisibility(View.VISIBLE);
            } else if (!showConfirmBtnView && btnConfirm.getVisibility() != View.GONE) {
                btnConfirm.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void setTitle(CharSequence value) {
        //super.setTitle(value);
        showTitleView = !TextUtils.isEmpty(value);
        if (tvTitle != null && showTitleView) {
            tvTitle.setText(value);
        }
    }

    @Override
    protected boolean canDismissWithSwipe() {
        return false;
    }

    public boolean isEnabled(@NonNull VH holder) {
        return false;
    }

    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return null;
    }

    public void onBindViewHolder(@NonNull RecyclerListView.SelectionAdapter adapter, @NonNull VH holder, int position, T item) {
        holder.setGone(R.id.divider, position == getItemCount() - 1 && getItemCount() > 3);
        holder.setInVisible(R.id.ivSelect, position != selectPosition || showListSelectIcon);
        holder.setImageColorFilter(R.id.ivSelect, Theme.key_windowBackgroundWhiteBlueButton);
    }

    public int getItemViewType(int position) {
        return 0;
    }

    public int getItemCount() {
        return data != null ? data.size() : 0;
    }

    public int getSelectPosition() {
        return selectPosition;
    }

    public T getItem(int position) {
        return data != null && position >= 0 && position < data.size() ? data.get(position) : null;
    }

    public List<T> getData() {
        return data;
    }

    public D setTitles(CharSequence titles) {
        setTitle(titles);
        return (D) this;
    }

    public D setAdapter(RecyclerListView.SelectionAdapter adapter) {
        if (this.adapter != adapter) {
            this.adapter = adapter;
            if (rv != null) {
                rv.setAdapter(this.adapter);
            }
        }
        return (D) this;
    }

    public D setData(List<T> data) {
        this.data = data;
        return (D) this;
    }

    public D setSelectPosition(int selectPosition) {
        this.selectPosition = selectPosition;
        return (D) this;
    }

    public D setShowDragView(boolean showDragView) {
        this.showDragView = showDragView;
        if (this.showDragView) {
            setRecyclerViewContainerMargins(0, 20, 0, 0);
        }
        return (D) this;
    }

    public D setShowTitleView(boolean showTitleView) {
        this.showTitleView = showTitleView;
        return (D) this;
    }

    public D setShowCloseView(boolean showCloseView) {
        this.showCloseView = showCloseView;
        return (D) this;
    }

    public D setShowRecyclerView(boolean showRv) {
        this.showRv = showRv;
        return (D) this;
    }

    public D setShowSideBar(boolean showSideBar) {
        this.showSideBar = showSideBar;
        return (D) this;
    }

    public D setShowAddButtonView(boolean showAddBtnView) {
        this.showAddBtnView = showAddBtnView;
        return (D) this;
    }

    public D setShowConfirmButtonView(boolean showConfirmBtnView) {
        this.showConfirmBtnView = showConfirmBtnView;
        return (D) this;
    }

    public D setShowListSelectIcon(boolean showListSelectIcon) {
        this.showListSelectIcon = showListSelectIcon;
        return (D) this;
    }

    public D setRecyclerViewMinHeight(int recyclerViewMinHeight) {
        if (rv != null) {
            rv.setMinimumHeight(recyclerViewMinHeight);
        }
        return (D) this;
    }

    public D setRecyclerViewMaxHeight(int recyclerViewMaxHeight) {
        this.recyclerViewMaxHeight = recyclerViewMaxHeight;
        return (D) this;
    }

    public D setRecyclerViewMargins(int margin) {
        return setRecyclerViewMargins(margin, margin, margin, margin);
    }

    public D setRecyclerViewMargins(int leftMargin, int topMargin, int rightMargin, int bottomMargin) {
        return setRecyclerViewMargins(leftMargin, topMargin, rightMargin, bottomMargin, true);
    }

    public D setRecyclerViewMargins(int leftMargin, int topMargin, int rightMargin, int bottomMargin, boolean isDpValue) {
        if (rv != null) {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rv.getLayoutParams();
            lp.leftMargin = isDpValue ? AndroidUtilities.dp(leftMargin) : leftMargin;
            lp.topMargin = isDpValue ? AndroidUtilities.dp(topMargin) : topMargin;
            lp.rightMargin = isDpValue ? AndroidUtilities.dp(rightMargin) : rightMargin;
            lp.bottomMargin = isDpValue ? AndroidUtilities.dp(bottomMargin) : bottomMargin;
            rv.setLayoutParams(lp);
        }
        return (D) this;
    }

    public D setRecyclerViewContainerMargins(int margin) {
        return setRecyclerViewContainerMargins(margin, margin, margin, margin, true);
    }

    public D setRecyclerViewContainerMargins(int leftMargin, int topMargin, int rightMargin, int bottomMargin) {
        return setRecyclerViewContainerMargins(leftMargin, topMargin, rightMargin, bottomMargin, true);
    }

    public D setRecyclerViewContainerMargins(int leftMargin, int topMargin, int rightMargin, int bottomMargin, boolean isDpValue) {
        if (containerRv != null) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) containerRv.getLayoutParams();
            lp.leftMargin = isDpValue ? AndroidUtilities.dp(leftMargin) : leftMargin;
            lp.topMargin = isDpValue ? AndroidUtilities.dp(topMargin) : topMargin;
            lp.rightMargin = isDpValue ? AndroidUtilities.dp(rightMargin) : rightMargin;
            lp.bottomMargin = isDpValue ? AndroidUtilities.dp(bottomMargin) : bottomMargin;
            containerRv.setLayoutParams(lp);
        }
        return (D) this;
    }

    public D setRvAutoHideWhenEmptyData(boolean rvAutoHideWhenEmptyData) {
        this.rvAutoHideWhenEmptyData = rvAutoHideWhenEmptyData;
        return (D) this;
    }

    public D setOnItemClickListener(OnItemClickListener<T> onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
        return (D) this;
    }

    public D setOnConfrimClickListener(OnConfirmClickListener<T, D> onConfrimClickListener) {
        this.onConfrimClickListener = onConfrimClickListener;
        return (D) this;
    }

    public D setOnAddButtonClickListener(OnAddButtonClickListener<D> onAddButtonClickListener) {
        this.onAddButtonClickListener = onAddButtonClickListener;
        return (D) this;
    }


    @NonNull
    public MryRoundButton getDragView() {
        return viewDrag;
    }

    @NonNull
    public View getTitleContainerView() {
        return titleContainer;
    }

    @NonNull
    public ImageView getCloseView() {
        return ivClose;
    }

    @NonNull
    public MryTextView getTitleTextView() {
        return tvTitle;
    }

    @NonNull
    public MryFrameLayout getRecyclerViewContainerView() {
        return containerRv;
    }

    @NonNull
    public RecyclerListView getRecyclerView() {
        return rv;
    }

    @NonNull
    public MryLinearLayout getAddButtonContainerView() {
        return containerAddButton;
    }

    @NonNull
    public MryTextView getAddButtonTextView() {
        return tvAdd;
    }

    @NonNull
    public MryRoundButton getConfirmButton() {
        return btnConfirm;
    }

    public void destroy() {
        if (containerView != null) {
            containerView.removeAllViews();
        }
        if (container != null) {
            container.removeAllViews();
        }
        if (containerRv != null) {
            containerRv.removeAllViews();
        }
        if (rv != null) {
            rv.setLayoutManager(null);
            rv.setAdapter(null);
            rv.setOnScrollListener(null);
        }
        if (containerAddButton != null) {
            containerAddButton.removeAllViews();
        }
        titleContainer = null;
        ivClose = null;
        tvTitle = null;
        containerRv = null;
        rv = null;
        containerAddButton = null;
        tvAdd = null;
        btnConfirm = null;
        adapter = null;
        data = null;
        onItemClickListener = null;
        onConfrimClickListener = null;
        onAddButtonClickListener = null;
        selectPosition = 0;
        recyclerViewMaxHeight = 0;
    }


    public interface OnConfirmClickListener<T, D extends WalletSelectAbsDialog> {

        void onConfirm(D dialog, int selectPosition, T item);
    }


    public interface OnAddButtonClickListener<D extends WalletSelectAbsDialog> {
        void onAddButtonClick(D dialog);
    }
}
