package im.rightkinghts.ui.hui.chats;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Vibrator;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.blankj.utilcode.util.SpanUtils;

import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ChatObject;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.MessagesStorage;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.ConnectionsManager;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.ChatActivity;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.ActionBarMenu;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.cells.GroupCreateUserCell;
import im.rightkinghts.ui.cells.HeaderCell;
import im.rightkinghts.ui.cells.ShadowSectionCell;
import im.rightkinghts.ui.cells.TextSettingsCell;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.components.CombinedDrawable;
import im.rightkinghts.ui.components.ImageUpdater;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.components.RadialProgressView;
import im.rightkinghts.ui.components.RecyclerListView;
import im.rightkinghts.ui.components.SizeNotifierFrameLayout;
import im.rightkinghts.ui.components.toast.ToastUtils;
import im.rightkinghts.ui.hcells.AvatarDelCell;
import im.rightkinghts.ui.hcells.MryTextCheckCell;
import im.rightkinghts.ui.hviews.MryTextView;

/**
 * Copyright (C), 2019,
 * <p>
 * Author : J
 * CreateDate: 2019/10/24 16:35
 * ModuleName:
 * Description: 新建群组页面第2个页面，输入群组名称，选择群组头像进行创建
 */
public class CreateGroupFinalActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate, ImageUpdater.ImageUpdaterDelegate {


    private final int CREATE_CHAT = 1;
    private final int chatType;
    private final String currentGroupCreateAddress;
    private MryTextView nextTextView;
    private Context mContext;
    private ArrayList<Integer> selectedContacts;
    private Drawable shadowDrawable;
    private FrameLayout editTextContainer;
    private BackupImageView avatarImage;
    private EditText editText;
    private ImageView avatarEditor;
    private GridLayoutManager layoutManager;
    private GroupCreateAdapter adapter;
    private MryTextCheckCell forbitContacts;

    private int maxCount = MessagesController.getInstance(currentAccount).maxMegagroupCount;
    private MryTextView memberInfoCell;


    public CreateGroupFinalActivity(Bundle args) {
        super(args);
        chatType = args.getInt("chatType", ChatObject.CHAT_TYPE_MEGAGROUP);
        avatarDrawable = new AvatarDrawable();
        currentGroupCreateAddress = args.getString("address");
    }

    @Override
    public boolean onFragmentCreate() {

        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.chatDidCreated);
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.chatDidFailCreate);

        imageUpdater = new ImageUpdater();
        imageUpdater.parentFragment = this;
        imageUpdater.delegate = this;

        if (getArguments() != null) {
            selectedContacts = getArguments().getIntegerArrayList("result");
            final ArrayList<Integer> usersToLoad = new ArrayList<>();
            for (int a = 0; a < selectedContacts.size(); a++) {
                Integer uid = selectedContacts.get(a);
                if (MessagesController.getInstance(currentAccount).getUser(uid) == null) {
                    usersToLoad.add(uid);
                }
            }

            if (!usersToLoad.isEmpty()) {
                final CountDownLatch countDownLatch = new CountDownLatch(1);
                final ArrayList<TLRPC.User> users = new ArrayList<>();
                MessagesStorage.getInstance(currentAccount).getStorageQueue().postRunnable(() -> {
                    users.addAll(MessagesStorage.getInstance(currentAccount).getUsers(usersToLoad));
                    countDownLatch.countDown();
                });
                try {
                    countDownLatch.await();
                } catch (Exception e) {
                    FileLog.e(e);
                }
                if (usersToLoad.size() != users.size()) {
                    return false;
                }
                if (!users.isEmpty()) {
                    for (TLRPC.User user : users) {
                        MessagesController.getInstance(currentAccount).putUser(user, true);
                    }
                } else {
                    return false;
                }
            }

        }
        return super.onFragmentCreate();
    }

    @Override
    public void onResume() {
        super.onResume();
//        if (editText != null) {
//            editText.onResume();
//        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        AndroidUtilities.requestAdjustResize(getParentActivity(), classGuid);
    }

    @Override
    public void onPause() {
        super.onPause();
//        if (editText != null) {
//            editText.onPause();
//        }
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.chatDidCreated);
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.chatDidFailCreate);
        imageUpdater.clear();
        if (reqId != 0) {
            ConnectionsManager.getInstance(currentAccount).cancelRequest(reqId, true);
        }
//        if (editText != null) {
//            editText.onDestroy();
//        }
        AndroidUtilities.removeAdjustResize(getParentActivity(), classGuid);
    }

    @Override
    public boolean onBackPressed() {
//        if (editText != null && editText.isPopupShowing()) {
//            editText.hidePopup(true);
//            return false;
//        }
        return true;
    }


    private ImageView avatarOverlay;
    private RecyclerListView listView;
    private AvatarDrawable avatarDrawable;
    private TLRPC.FileLocation avatar;
    private TLRPC.FileLocation avatarBig;
    private TLRPC.InputFile uploadedAvatar;

    @Override
    public View createView(Context context) {
        super.createView(context);
        this.mContext = context;

        initActionBar();

        SizeNotifierFrameLayout sizeNotifierFrameLayout = new SizeNotifierFrameLayout(context) {

            private boolean ignoreLayout;

            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int widthSize = MeasureSpec.getSize(widthMeasureSpec);
                int heightSize = MeasureSpec.getSize(heightMeasureSpec);

                setMeasuredDimension(widthSize, heightSize);
                heightSize -= getPaddingTop();

                measureChildWithMargins(actionBar, widthMeasureSpec, 0, heightMeasureSpec, 0);

                int keyboardSize = getKeyboardHeight();
                if (keyboardSize > AndroidUtilities.dp(20)) {
                    ignoreLayout = true;
//                    editText.hideEmojiView();
                    ignoreLayout = false;
                }

                int childCount = getChildCount();
                for (int i = 0; i < childCount; i++) {
                    View child = getChildAt(i);
                    if (child == null || child.getVisibility() == GONE || child == actionBar) {
                        continue;
                    }
//                    if (editText != null && editText.isPopupView(child)) {
//                        if (AndroidUtilities.isInMultiwindow || AndroidUtilities.isTablet()) {
//                            if (AndroidUtilities.isTablet()) {
//                                child.measure(MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(Math.min(AndroidUtilities.dp(AndroidUtilities.isTablet() ? 200 : 320), heightSize - AndroidUtilities.statusBarHeight + getPaddingTop()), MeasureSpec.EXACTLY));
//                            } else {
//                                child.measure(MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(heightSize - AndroidUtilities.statusBarHeight + getPaddingTop(), MeasureSpec.EXACTLY));
//                            }
//                        } else {
//                            child.measure(MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(child.getLayoutParams().height, MeasureSpec.EXACTLY));
//                        }
//                    } else {
//                        measureChildWithMargins(child, widthMeasureSpec, 0, heightMeasureSpec, 0);
//                    }
                    measureChildWithMargins(child, widthMeasureSpec, 0, heightMeasureSpec, 0);
                }
            }

            @Override
            protected void onLayout(boolean changed, int l, int t, int r, int b) {
                final int count = getChildCount();

//                int paddingBottom = getKeyboardHeight() <= AndroidUtilities.dp(20) && !AndroidUtilities.isInMultiwindow && !AndroidUtilities.isTablet() ? editText.getEmojiPadding() : 0;
                int paddingBottom = 0;
                setBottomClip(paddingBottom);

                for (int i = 0; i < count; i++) {
                    final View child = getChildAt(i);
                    if (child.getVisibility() == GONE) {
                        continue;
                    }
                    final LayoutParams lp = (LayoutParams) child.getLayoutParams();

                    final int width = child.getMeasuredWidth();
                    final int height = child.getMeasuredHeight();

                    int childLeft;
                    int childTop;

                    int gravity = lp.gravity;
                    if (gravity == -1) {
                        gravity = Gravity.TOP | Gravity.LEFT;
                    }

                    final int absoluteGravity = gravity & Gravity.HORIZONTAL_GRAVITY_MASK;
                    final int verticalGravity = gravity & Gravity.VERTICAL_GRAVITY_MASK;

                    switch (absoluteGravity & Gravity.HORIZONTAL_GRAVITY_MASK) {
                        case Gravity.CENTER_HORIZONTAL:
                            childLeft = (r - l - width) / 2 + lp.leftMargin - lp.rightMargin;
                            break;
                        case Gravity.RIGHT:
                            childLeft = r - width - lp.rightMargin;
                            break;
                        case Gravity.LEFT:
                        default:
                            childLeft = lp.leftMargin;
                    }

                    switch (verticalGravity) {
                        case Gravity.TOP:
                            childTop = lp.topMargin + getPaddingTop();
                            break;
                        case Gravity.CENTER_VERTICAL:
                            childTop = ((b - paddingBottom) - t - height) / 2 + lp.topMargin - lp.bottomMargin;
                            break;
                        case Gravity.BOTTOM:
                            childTop = ((b - paddingBottom) - t) - height - lp.bottomMargin;
                            break;
                        default:
                            childTop = lp.topMargin;
                    }

//                    if (editText != null && editText.isPopupView(child)) {
//                        if (AndroidUtilities.isTablet()) {
//                            childTop = getMeasuredHeight() - child.getMeasuredHeight();
//                        } else {
//                            childTop = getMeasuredHeight() + getKeyboardHeight() - child.getMeasuredHeight();
//                        }
//                    }
                    child.layout(childLeft, childTop, childLeft + width, childTop + height);
                }

                notifyHeightChanged();
            }

            @Override
            public void requestLayout() {
                if (ignoreLayout) {
                    return;
                }
                super.requestLayout();
            }
        };
        fragmentView = sizeNotifierFrameLayout;
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        fragmentView.setOnTouchListener((v, event) -> true);

        shadowDrawable = new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray));

        LinearLayout linearLayout = new LinearLayout(context) {
            @Override
            protected boolean drawChild(Canvas canvas, View child, long drawingTime) {
                boolean result = super.drawChild(canvas, child, drawingTime);
                if (child == listView && shadowDrawable != null) {
                    int y = editTextContainer.getMeasuredHeight();
                    shadowDrawable.setBounds(0, y, getMeasuredWidth(), y + shadowDrawable.getIntrinsicHeight());
                    shadowDrawable.draw(canvas);
                }
                return result;
            }
        };
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        linearLayout.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        sizeNotifierFrameLayout.addView(linearLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10), AndroidUtilities.dp(10)));


        editTextContainer = new FrameLayout(context);
        linearLayout.addView(editTextContainer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 65));

        avatarImage = new BackupImageView(context) {
            @Override
            public void invalidate() {
                if (avatarOverlay != null) {
                    avatarOverlay.invalidate();
                }
                super.invalidate();
            }

            @Override
            public void invalidate(int l, int t, int r, int b) {
                if (avatarOverlay != null) {
                    avatarOverlay.invalidate();
                }
                super.invalidate(l, t, r, b);
            }
        };
        avatarImage.setRoundRadius(AndroidUtilities.dp(7.5f));
        avatarImage.setImageDrawable(avatarDrawable);
        avatarImage.setContentDescription(LocaleController.getString("ChoosePhoto", R.string.ChoosePhoto));
        editTextContainer.addView(avatarImage, LayoutHelper.createFrame(49, 49, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), LocaleController.isRTL ? 0 : 16, 0, LocaleController.isRTL ? 16 : 0, 0));

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0x55000000);

        avatarOverlay = new ImageView(context);
        avatarOverlay.setImageResource(R.mipmap.ic_create_group_photo);
        editTextContainer.addView(avatarOverlay, LayoutHelper.createFrame(49, 49, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), LocaleController.isRTL ? 0 : 16, 0, LocaleController.isRTL ? 16 : 0, 0));
        avatarOverlay.setOnClickListener(view -> imageUpdater.openMenu(avatar != null, () -> {
            avatar = null;
            avatarBig = null;
            uploadedAvatar = null;
            showAvatarProgress(false, true);
            avatarImage.setImage(null, null, avatarDrawable, null);
        }));

        avatarEditor = new AppCompatImageView(context) {
            @Override
            public void invalidate(int l, int t, int r, int b) {
                super.invalidate(l, t, r, b);
                avatarOverlay.invalidate();
            }

            @Override
            public void invalidate() {
                super.invalidate();
                avatarOverlay.invalidate();
            }
        };
        avatarEditor.setScaleType(ImageView.ScaleType.CENTER);
        avatarEditor.setEnabled(false);
        avatarEditor.setClickable(false);
        avatarEditor.setPadding(AndroidUtilities.dp(2), 0, 0, 0);
        editTextContainer.addView(avatarEditor, LayoutHelper.createFrame(16, 16, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), LocaleController.isRTL ? 0 : 16, 0, LocaleController.isRTL ? 16 : 0, 0));

        avatarProgressView = new RadialProgressView(context) {
            @Override
            public void setAlpha(float alpha) {
                super.setAlpha(alpha);
                avatarOverlay.invalidate();
            }
        };
        avatarProgressView.setSize(AndroidUtilities.dp(30));
        avatarProgressView.setProgressColor(0xffffffff);
        editTextContainer.addView(avatarProgressView, LayoutHelper.createFrame(49, 49, Gravity.CENTER_VERTICAL | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT), LocaleController.isRTL ? 0 : 16, 0, LocaleController.isRTL ? 16 : 0, 0));

        showAvatarProgress(false, false);

        editText = new EditText(context);
        editText.setBackgroundColor(Color.TRANSPARENT);
//        editText = new EditTextEmoji(context, sizeNotifierFrameLayout, this, EditTextEmoji.STYLE_FRAGMENT);
//        editText.hideEmojiView();
//        editText.hideEditBackgroup();
        editText.setHint(LocaleController.getString("EnterGroupNamePlaceholder", R.string.EnterGroupNamePlaceholder));
        editText.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        editText.setHintTextColor(Theme.getColor(Theme.key_groupcreate_hintText));
        if (nameToSet != null) {
            editText.setText(nameToSet);
            nameToSet = null;
        }

        InputFilter[] inputFilters = new InputFilter[1];
        inputFilters[0] = new InputFilter.LengthFilter(100);
        editText.setFilters(inputFilters);
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateNextView();
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        editTextContainer.addView(editText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, LocaleController.isRTL ? 5 : 96, 0, LocaleController.isRTL ? 96 : 5, 0));

        ShadowSectionCell shadowSectionCell = new ShadowSectionCell(context);
        linearLayout.addView(shadowSectionCell);

        forbitContacts = new MryTextCheckCell(context);
        forbitContacts.setBackground(Theme.getSelectorDrawable(false));
        linearLayout.addView(forbitContacts, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, AndroidUtilities.dp(48)));
        forbitContacts.setTextAndCheck(LocaleController.getString("ForbidPrivateChat", R.string.ForbidPrivateChat), false, false);
        forbitContacts.setOnClickListener(v -> forbitContacts.setChecked(!forbitContacts.isChecked()));

        MryTextView forbitContactsTips = new MryTextView(context);
        forbitContactsTips.setText(LocaleController.getString(R.string.ForbidPrivateChatTips));
        forbitContactsTips.setTextSize(13);
        forbitContactsTips.setLineSpacing(AndroidUtilities.dp(5), 1f);
        forbitContactsTips.setTextColor(Theme.getColor(Theme.key_graySectionText));
        forbitContactsTips.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        forbitContactsTips.setPadding(0, AndroidUtilities.dp(10), 0, AndroidUtilities.dp(10));
        linearLayout.addView(forbitContactsTips, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        memberInfoCell = new MryTextView(mContext);
        memberInfoCell.setGravity(Gravity.CENTER_VERTICAL);
        memberInfoCell.setPadding(AndroidUtilities.dp(10), 0, 0, 0);
        memberInfoCell.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        memberInfoCell.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        memberInfoCell.setTextColor(Theme.getColor(Theme.key_graySectionText));
        memberInfoCell.setText(new SpanUtils().append(LocaleController.getString("GroupMembers", R.string.GroupMembers)).append("  ").append(String.valueOf(selectedContacts.size())).setForegroundColor(0xFF3BBCFF).append("/").append(String.valueOf(maxCount)).create());
        memberInfoCell.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        linearLayout.addView(memberInfoCell, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 36));

        listView = new RecyclerListView(context);
        listView.setPadding(0, AndroidUtilities.dp(10), 0, 0);
        listView.setAdapter(adapter = new GroupCreateAdapter(context));
        listView.setLayoutManager(layoutManager = new GridLayoutManager(context, 5) {
            @Override
            public boolean supportsPredictiveItemAnimations() {
                return false;
            }
        });
        listView.setVerticalScrollBarEnabled(false);
        listView.setVerticalScrollbarPosition(LocaleController.isRTL ? View.SCROLLBAR_POSITION_LEFT : View.SCROLLBAR_POSITION_RIGHT);
        //GroupCreateDividerItemDecoration decoration = new GroupCreateDividerItemDecoration();
        //decoration.setSkipRows(currentGroupCreateAddress != null ? 5 : 2);
        //listView.addItemDecoration(decoration);
        linearLayout.addView(listView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        listView.setOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    AndroidUtilities.hideKeyboard(editText);
                }
            }
        });

        updateNextView();
        return fragmentView;
    }

    private AnimatorSet avatarAnimation;

    private void showAvatarProgress(boolean show, boolean animated) {
        if (avatarEditor == null) {
            return;
        }
        if (avatarAnimation != null) {
            avatarAnimation.cancel();
            avatarAnimation = null;
        }
        if (animated) {
            avatarAnimation = new AnimatorSet();
            if (show) {
                avatarProgressView.setVisibility(View.VISIBLE);

                avatarAnimation.playTogether(ObjectAnimator.ofFloat(avatarEditor, View.ALPHA, 0.0f),
                        ObjectAnimator.ofFloat(avatarProgressView, View.ALPHA, 1.0f));
            } else {
                avatarEditor.setVisibility(View.VISIBLE);

                avatarAnimation.playTogether(ObjectAnimator.ofFloat(avatarEditor, View.ALPHA, 1.0f),
                        ObjectAnimator.ofFloat(avatarProgressView, View.ALPHA, 0.0f));
            }
            avatarAnimation.setDuration(180);
            avatarAnimation.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (avatarAnimation == null || avatarEditor == null) {
                        return;
                    }
                    if (show) {
                        avatarEditor.setVisibility(View.INVISIBLE);
                    } else {
                        avatarProgressView.setVisibility(View.INVISIBLE);
                    }
                    avatarAnimation = null;
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    avatarAnimation = null;
                }
            });
            avatarAnimation.start();
        } else {
            if (show) {
                avatarEditor.setAlpha(1.0f);
                avatarEditor.setVisibility(View.INVISIBLE);
                avatarProgressView.setAlpha(1.0f);
                avatarProgressView.setVisibility(View.VISIBLE);
            } else {
                avatarEditor.setAlpha(1.0f);
                avatarEditor.setVisibility(View.VISIBLE);
                avatarProgressView.setAlpha(0.0f);
                avatarProgressView.setVisibility(View.INVISIBLE);
            }
        }
    }

    private int reqId;
    private boolean createAfterUpload;
    private boolean donePressed;


    private ImageUpdater imageUpdater;


    private String nameToSet;

    private RadialProgressView avatarProgressView;

    public interface CreateGroupDelegate {
        void didStartChatCreation();

        void didFailChatCreation();

        void didFinishChatCreation(CreateGroupFinalActivity fragment, int chatId);
    }

    private CreateGroupDelegate delegate;

    public void setDelegate(CreateGroupDelegate delegate) {
        this.delegate = delegate;
    }

    private void initActionBar() {
        actionBar.setAllowOverlayTitle(false);
        actionBar.setCastShadows(true);
        actionBar.setTitle(LocaleController.getString("NewGroup", R.string.NewGroup));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == CREATE_CHAT) {
                    createChat();
                }
            }
        });
        actionBar.setBackTitle(LocaleController.getString("Cancel", R.string.Cancel));
        actionBar.getBackTitleTextView().setOnClickListener(v -> finishFragment());

        ActionBarMenu menu = actionBar.createMenu();

        nextTextView = new MryTextView(getParentActivity());
        nextTextView.setText(LocaleController.getString("Create", R.string.Create));
        nextTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        nextTextView.setTypeface(AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        //        nextTextView.setTextColor(getParentActivity().getResources().getColor(R.color.color_btm_text_selected));
        nextTextView.setTextColor(Theme.getColor(Theme.key_actionBarDefaultTitle));
        nextTextView.setGravity(Gravity.CENTER);
        menu.addItemView(CREATE_CHAT, nextTextView);


    }

    private void createChat() {
        if (donePressed) {
            return;
        }
        if (editText.length() == 0) {
            Vibrator v = (Vibrator) getParentActivity().getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) {
                v.vibrate(200);
            }
            AndroidUtilities.shakeView(editText, 2, 0);
            return;
        }

        if (selectedContacts.size() <= 0) {
            Vibrator v = (Vibrator) getParentActivity().getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null) {
                v.vibrate(200);
            }
            ToastUtils.show(R.string.AtLeastOneContact);
            return;
        }
        donePressed = true;
        AndroidUtilities.hideKeyboard(editText);
        editText.setEnabled(false);

        if (imageUpdater.uploadingImage != null) {
            createAfterUpload = true;
        } else {

            reqId = MessagesController.getInstance(currentAccount).createMegaGroup(
                    editText.getText().toString(),
                    selectedContacts,
                    null,
                    chatType,
                    CreateGroupFinalActivity.this,
                    forbitContacts.isChecked());
        }
    }


    @Override
    public void didUploadPhoto(TLRPC.InputFile file, TLRPC.PhotoSize bigSize, TLRPC.PhotoSize smallSize) {
        AndroidUtilities.runOnUIThread(() -> {
            if (file != null) {
                uploadedAvatar = file;
                if (createAfterUpload) {
                    if (delegate != null) {
                        delegate.didStartChatCreation();
                    }
                    MessagesController.getInstance(currentAccount).createChat(editText.getText().toString(), selectedContacts, null, chatType, CreateGroupFinalActivity.this);
                }
                showAvatarProgress(false, true);
                avatarEditor.setImageDrawable(null);
            } else {
                avatar = smallSize.location;
                avatarBig = bigSize.location;
                avatarImage.setImage(ImageLocation.getForLocal(avatar), "50_50", avatarDrawable, null);
                showAvatarProgress(true, false);
                avatarOverlay.setImageResource(0);
            }
        });
    }

    @Override
    public String getInitialSearchString() {
        return editText.getText().toString();
    }


    @Override
    public void saveSelfArgs(Bundle args) {
        if (imageUpdater != null && imageUpdater.currentPicturePath != null) {
            args.putString("path", imageUpdater.currentPicturePath);
        }
        if (editText != null) {
            String text = editText.getText().toString();
            if (text != null && text.length() != 0) {
                args.putString("nameTextView", text);
            }
        }
    }

    @Override
    public void restoreSelfArgs(Bundle args) {
        if (imageUpdater != null) {
            imageUpdater.currentPicturePath = args.getString("path");
        }
        String text = args.getString("nameTextView");
        if (text != null) {
            if (editText != null) {
                editText.setText(text);
            } else {
                nameToSet = text;
            }
        }
    }

    @Override
    public void onTransitionAnimationEnd(boolean isOpen, boolean backward) {
//        if (isOpen) {
//            editText.openKeyboard();
//        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.updateInterfaces) {
            if (listView == null) {
                return;
            }
            int mask = (Integer) args[0];
            if ((mask & MessagesController.UPDATE_MASK_AVATAR) != 0 || (mask & MessagesController.UPDATE_MASK_NAME) != 0 || (mask & MessagesController.UPDATE_MASK_STATUS) != 0) {
                int count = listView.getChildCount();
                for (int a = 0; a < count; a++) {
                    View child = listView.getChildAt(a);
                    if (child instanceof GroupCreateUserCell) {
                        ((GroupCreateUserCell) child).update(mask);
                    }
                }
            }
        } else if (id == NotificationCenter.chatDidFailCreate) {
            reqId = 0;
            donePressed = false;
            //showEditDoneProgress(false);
            if (editText != null) {
                editText.setEnabled(true);
            }
            if (delegate != null) {
                delegate.didFailChatCreation();
            }
        } else if (id == NotificationCenter.chatDidCreated) {
            reqId = 0;
            donePressed = false;
            int chat_id = (Integer) args[0];
            if (delegate != null) {
                delegate.didFinishChatCreation(this, chat_id);
            } else {
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.closeChats);
                Bundle args2 = new Bundle();
                args2.putInt("chat_id", chat_id);
                presentFragment(new ChatActivity(args2), true);
            }
            if (uploadedAvatar != null) {
                MessagesController.getInstance(currentAccount).changeChatAvatar(chat_id, uploadedAvatar, avatar, avatarBig);
            }
        }
    }


    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        imageUpdater.onActivityResult(requestCode, resultCode, data);
    }

    public class GroupCreateAdapter extends RecyclerListView.SelectionAdapter {

        private Context context;
        private int usersStartRow;

        public GroupCreateAdapter(Context ctx) {
            context = ctx;
        }

        @Override
        public int getItemCount() {
            int count = selectedContacts.size();
            return count;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == 3;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case 0: {
                    view = new ShadowSectionCell(context);
                    Drawable drawable = Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow);
                    CombinedDrawable combinedDrawable = new CombinedDrawable(new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray)), drawable);
                    combinedDrawable.setFullsize(true);
                    view.setBackgroundDrawable(combinedDrawable);
                    break;
                }
                case 1:
                    HeaderCell headerCell = new HeaderCell(context);
                    headerCell.setHeight(46);
                    view = headerCell;
                    break;
                case 2:
                    view = new AvatarDelCell(context);
                    break;
                case 3:
                default:
                    view = new TextSettingsCell(context);
                    break;
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case 1: {
                    HeaderCell cell = (HeaderCell) holder.itemView;
                    if (position == 1) {
                        cell.setText(LocaleController.getString("AttachLocation", R.string.AttachLocation));
                    } else {
                        cell.setText(LocaleController.formatPluralString("Members", selectedContacts.size()));
                    }
                    break;
                }
                case 2: {
                    AvatarDelCell cell = (AvatarDelCell) holder.itemView;
                    TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(selectedContacts.get(position - usersStartRow));
                    cell.setUser(user);
                    cell.setDelegate(() -> {
                        selectedContacts.remove(position);
                        notifyDataSetChanged();
                        memberInfoCell.setText(new SpanUtils().append(LocaleController.getString("GroupMembers", R.string.GroupMembers)).append("  ").append(String.valueOf(selectedContacts.size())).setForegroundColor(0xFF3BBCFF).append("/").append(String.valueOf(maxCount)).create());
                    });

                    break;
                }
                case 3: {
                    TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                    cell.setText("xxxxx", false);
                    break;
                }
            }
        }

        @Override
        public void notifyDataSetChanged() {
            updateNextView();
            super.notifyDataSetChanged();
        }

        @Override
        public int getItemViewType(int position) {
            return 2;
        }

        //        @Override
        //        public void onViewRecycled(RecyclerView.ViewHolder holder) {
        //            if (holder.getItemViewType() == 2) {
        //                ((GroupCreateUserCell) holder.itemView).recycle();
        //            }
        //        }
    }

    private void updateNextView() {
        nextTextView.setEnabled(!TextUtils.isEmpty(editText.getText().toString()) && adapter.getItemCount() > 0);
    }
}
