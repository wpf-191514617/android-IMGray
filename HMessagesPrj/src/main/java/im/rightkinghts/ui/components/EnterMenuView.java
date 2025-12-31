package im.rightkinghts.ui.components;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.constants.ChatEnterMenuType;
import im.rightkinghts.ui.hviews.MryAlphaImageView;
import im.rightkinghts.ui.hviews.MryTextView;
import im.rightkinghts.ui.hviews.page.PagerGridLayoutManager;
import im.rightkinghts.ui.hviews.page.PagerGridSnapHelper;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/4 13:49
 * @description: 聊天界面菜单面板
 */
public class EnterMenuView extends FrameLayout {

    public interface EnterMenuViewDelegate {
        void onItemClie(int position, ChatEnterMenuType menuType);
    }


    private RecyclerView mRv;
    private Adapter mAdapter;
    private PagerGridLayoutManager mLayoutManager;
    //当前页
    private int currentPage;
    //底部指示器
    private EnterMenuIndicator bottomPagesView;
    //当前高度，用于标志
    private int mCurrentHeight;
    //回调
    private EnterMenuViewDelegate delegate;

    private TLRPC.Chat chatInfo;

    @SuppressLint("ClickableViewAccessibility")
    public EnterMenuView(@NonNull Context context) {
        this(context, null);
    }

    public EnterMenuView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public EnterMenuView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setBackgroundColor(Theme.getColor(Theme.key_chat_emojiPanelBackground));
        mRv = new RecyclerView(getContext());
        addView(mRv, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.CENTER));
        mRv.setPadding(0, AndroidUtilities.dp(16), 0, AndroidUtilities.dp(16));
        mRv.setOverScrollMode(OVER_SCROLL_NEVER);
        // 设置滚动辅助工具
        PagerGridSnapHelper pageSnapHelper = new PagerGridSnapHelper();
        pageSnapHelper.attachToRecyclerView(mRv);
        mAdapter = new Adapter();
    }

    private void checkLayoutManager(boolean forceCreateNewLayoutManager) {
        if (forceCreateNewLayoutManager || mLayoutManager == null || mRv.getLayoutManager() == null) {
            mLayoutManager = new PagerGridLayoutManager(2, 4, PagerGridLayoutManager.HORIZONTAL);
            mLayoutManager.setPageListener(new PagerGridLayoutManager.PageListener() {
                @Override
                public void onPageSizeChanged(int pageSize) {
                }

                @Override
                public void onPageSelect(int pageIndex) {
                    currentPage = pageIndex;
                    if (bottomPagesView != null) {
                        bottomPagesView.setCurrentPage(pageIndex);
                    }
                }
            });
            mRv.setLayoutManager(mLayoutManager);
        }
    }

    private void checkPageBottomIndicator() {
        int total = mLayoutManager.getTotalPageCount();
        if (total > 1) {
            if (bottomPagesView == null) {
                bottomPagesView = new EnterMenuView.EnterMenuIndicator(getContext(), total);
                addView(bottomPagesView, LayoutHelper.createFrame(11 * total, 5, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 16));
            } else {
                bottomPagesView.setPagesCount(total);
            }
        }
    }

    private void update(boolean forceCreateNewAdapter) {
        checkLayoutManager(forceCreateNewAdapter);
        if (forceCreateNewAdapter) {
            Adapter oldAdapter = mAdapter;
            mAdapter = new Adapter();
            mAdapter.setData(oldAdapter.attachTexts, oldAdapter.attachIcons, oldAdapter.attachTypes);
            mAdapter.setCurrentChat(chatInfo);
            mAdapter.setDelegate(delegate);
            mRv.setAdapter(mAdapter);
        } else if (mRv.getAdapter() == null) {
            mRv.setAdapter(mAdapter);
        } else {
            mAdapter.notifyDataSetChanged();
        }
        checkPageBottomIndicator();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        //屏幕旋转会调用2次
        if (mCurrentHeight != h) {
            mCurrentHeight = h;
            mRv.setOnFlingListener(null);
            update(true);
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (currentPage != 0) {
            if (getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
//        ViewGroup.LayoutParams layoutParams = mRv.getLayoutParams();
//        layoutParams.width = getWidth() > AndroidUtilities.dp(400) ? AndroidUtilities.dp(400) : getWidth();
//        layoutParams.height = getHeight();
//        mRv.setLayoutParams(layoutParams);

//        mRv.setOnFlingListener(null);
//        update();
        super.onConfigurationChanged(newConfig);
    }

    public void setDelegate(EnterMenuViewDelegate delegate) {
        this.delegate = delegate;
        if (mAdapter != null) {
            mAdapter.setDelegate(delegate);
        }
    }

    public void setCurrentChat(TLRPC.Chat chatInfo) {
        this.chatInfo = chatInfo;
        if (mAdapter != null) {
            mAdapter.setCurrentChat(chatInfo);
            update(false);
        }
    }

    public void setDataAndNotify(ArrayList<String> attachTexts, ArrayList<Integer> attachIcons, ArrayList<ChatEnterMenuType> attachTypes) {
        mAdapter.setData(attachTexts, attachIcons, attachTypes);
        update(false);
    }


    private static class Adapter extends RecyclerView.Adapter<PageGridViewHolder> {

        //菜单文本
        ArrayList<String> attachTexts = new ArrayList<>();
        //菜单图标
        ArrayList<Integer> attachIcons = new ArrayList<>();
        //菜单类型
        ArrayList<ChatEnterMenuType> attachTypes = new ArrayList<>();

        private TLRPC.Chat chatInfo;
        //回调
        private EnterMenuViewDelegate delegate;

        void setData(ArrayList<String> attachTexts, ArrayList<Integer> attachIcons, ArrayList<ChatEnterMenuType> attachTypes) {
            this.attachTexts = attachTexts;
            this.attachIcons = attachIcons;
            this.attachTypes = attachTypes;
        }

        private void setCurrentChat(TLRPC.Chat chatInfo) {
            this.chatInfo = chatInfo;
        }

        public void setDelegate(EnterMenuViewDelegate delegate) {
            this.delegate = delegate;
        }

        @NonNull
        @Override
        public PageGridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            View view = inflater.inflate(R.layout.item_attach_menu, parent, false);
            RecyclerView.LayoutParams layoutParams = new RecyclerView.LayoutParams(parent.getMeasuredWidth() / 4, parent.getMeasuredHeight() / 2);
            view.setLayoutParams(layoutParams);
            return new PageGridViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PageGridViewHolder holder, int position) {
            final String title = attachTexts.get(position);
            holder.tvAttachText.setText(title);
            holder.ivAttachImage.setImageResource(attachIcons.get(position));
            if (Theme.getCurrentTheme() != null && Theme.getCurrentTheme().isDark()) {
                int color = Theme.getColor(Theme.key_windowBackgroundWhiteBlueButton);
                holder.ivAttachImage.setColorFilter(new PorterDuffColorFilter(AndroidUtilities.alphaColor(0.4f, color), PorterDuff.Mode.MULTIPLY));
                holder.tvAttachText.setTextColor(AndroidUtilities.alphaColor(0.6f, color));
            } else {
                holder.tvAttachText.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
            }
            final boolean enable = menuItemEnable(getItemMenuType(position));
            holder.itemView.setEnabled(enable);
            holder.ivAttachImage.setEnabled(enable);
            holder.tvAttachText.setEnabled(enable);
            holder.itemView.setOnClickListener(v -> {
                if (delegate != null) {
                    delegate.onItemClie(position, getItemMenuType(position));
                }
            });
        }

        @Override
        public int getItemCount() {
            return attachTexts == null ? 0 : attachTexts.size();
        }

        public ChatEnterMenuType getItemMenuType(int position) {
            return attachTypes != null && position >= 0 && position < attachTypes.size() ? attachTypes.get(position) : null;
        }

        public boolean menuItemEnable(ChatEnterMenuType menuType) {
            boolean enable = true;
            if (chatInfo != null && (ChatObject.isChannel(chatInfo) || chatInfo.megagroup)) {
                switch (menuType) {
                    case ALBUM:
                    case DOCUMENT:
                    case CAMERA:
                    case MUSIC:
                        if (!ChatObject.hasAdminRights(chatInfo) && chatInfo.default_banned_rights != null && chatInfo.default_banned_rights.send_media) {
                            enable = false;
                        } else if (!ChatObject.canSendMedia(chatInfo)) {
                            enable = false;
                        }
                        break;
                    case VOICECALL:
                        break;
                    case VIDEOCALL:
                        break;
                    case LOCATION:
                        break;
                    case CONTACTS:
                        break;
                    case TRANSFER:
                        break;
                    case REDPACKET:
                        break;
                    case FAVORITE:
                        break;
                    case POLL:
                        break;
                }
            }
            return enable;
        }
    }


    public static class PageGridViewHolder extends RecyclerView.ViewHolder {
        public MryTextView tvAttachText;
        public MryAlphaImageView ivAttachImage;

        public PageGridViewHolder(View itemView) {
            super(itemView);
            tvAttachText = itemView.findViewById(R.id.tvAttachText);
            ivAttachImage = itemView.findViewById(R.id.ivAttachImage);
        }
    }

    // 自定义菜单间隔
    public class SpaceItemDecoration extends RecyclerView.ItemDecoration {

        private int space;

        public SpaceItemDecoration(int space) {
            this.space = space;
        }

        @Override
        public void getItemOffsets(android.graphics.Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            //不是第一个的格子都设一个左边和底部的间距
            outRect.top = space;
            outRect.bottom = space;
            outRect.left = space;
            outRect.right = space;
            //由于每行都只有3个，所以第一个都是3的倍数，把左边距设为0
            //if (parent.getChildLayoutPosition(view) % 4 == 0) {
            //    outRect.left = AndroidUtilities.dp(20) + space;
            //    outRect.right = space;
            //} else if (parent.getChildLayoutPosition(view) % 4 == 3) {
            //    outRect.right = AndroidUtilities.dp(20 + space);
            //    outRect.left = space;
            //} else {
            //    outRect.left = space;
            //    outRect.right = space;
            //}
        }
    }

    // 底部指示器
    public static class EnterMenuIndicator extends View {

        private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int scrollPosition;
        private int currentPage;
        private RectF rect = new RectF();
        private int pagesCount;

        private int color;
        private int selectedColor;

        public EnterMenuIndicator(Context context, int count) {
            super(context);
            pagesCount = count;
        }

        public void setPagesCount(int pagesCount) {
            this.pagesCount = pagesCount;
            invalidate();
        }

        public void setPageOffset(int position, float offset) {
            scrollPosition = position;
            invalidate();
        }

        public void setCurrentPage(int page) {
            currentPage = page;
            invalidate();
        }

        public void setColor(String key, String selectedKey) {
            setColor(Theme.getColor(key), Theme.getColor(selectedKey));
        }

        public void setColor(int color, int selectedColor) {
            this.color = color;
            this.selectedColor = selectedColor;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (color != 0) {
                paint.setColor((color & 0x00ffffff) | 0xb4000000);
            } else {
                paint.setColor(Theme.getColor(Theme.key_actionBarDefaultSubmenuItemIcon));
            }
            int x;
            for (int a = 0; a < pagesCount; a++) {
                if (a == currentPage) {
                    continue;
                }
                x = a * AndroidUtilities.dp(11);
                rect.set(x, 0, x + AndroidUtilities.dp(5), AndroidUtilities.dp(5));
                canvas.drawRoundRect(rect, AndroidUtilities.dp(2.5f), AndroidUtilities.dp(2.5f), paint);
            }
            if (selectedColor != 0) {
                paint.setColor(selectedColor);
            } else {
                paint.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            }
            x = currentPage * AndroidUtilities.dp(11);
            rect.set(x, 0, x + AndroidUtilities.dp(5), AndroidUtilities.dp(5));
            canvas.drawRoundRect(rect, AndroidUtilities.dp(2.5f), AndroidUtilities.dp(2.5f), paint);
        }
    }

}
