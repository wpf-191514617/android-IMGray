package im.rightkinghts.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextPaint;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import androidx.recyclerview.widget.LinearLayoutManager;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.DownloadController;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.actionbar.ActionBar;
import im.rightkinghts.ui.actionbar.BaseFragment;
import im.rightkinghts.ui.actionbar.Theme;
import im.rightkinghts.ui.components.LayoutHelper;
import im.rightkinghts.ui.hviews.MrySwitch;

/**
 * Copyright (C), 2019,
 *
 *
 * @last-modifier: J
 * @version: 1.0
 * @create-date: 2019/10/9 10:48
 * @last-modify-date: 2020/05/9 11:38
 * @description: 自动下载媒体设置
 */
public class AutoDownloadSettingActivity extends BaseFragment {
    FrameLayout frameLayout;
    @SuppressWarnings("FieldCanBeLocal")
    private LinearLayoutManager layoutManager;

    private ArrayList<DownloadController.Preset> presets = new ArrayList<>();
    private int selectedPreset = 1;
    private int currentPresetNum;

    private int currentType;

    private boolean animateChecked;

    private int autoDownloadRow;
    private int autoDownloadSectionRow;
    private int usageHeaderRow;
    private int usageProgressRow;
    private int usageSectionRow;
    private int typeHeaderRow;
    private int photosRow;
    private int videosRow;
    private int filesRow;
    private int typeSectionRow;

    private int rowCount;

    private DownloadController.Preset lowPreset;
    private DownloadController.Preset mediumPreset;
    private DownloadController.Preset highPreset;
    private DownloadController.Preset typePreset;
    private DownloadController.Preset defaultPreset;

    private boolean wereAnyChanges;

    private String key;
    private String key2;

    private class PresetChooseView extends View {

        private Paint paint;
        private TextPaint textPaint;

        private int circleSize;
        private int gapSize;
        private int sideSide;
        private int lineSize;

        private boolean moving;
        private boolean startMoving;
        private float startX;

        private int startMovingPreset;

        private String low;
        private int lowSize;
        private String medium;
        private int mediumSize;
        private String high;
        private int highSize;
        private String custom;
        private int customSize;

        public PresetChooseView(Context context) {
            super(context);

            paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setTextSize(AndroidUtilities.dp(13));

            low = LocaleController.getString("AutoDownloadLow", R.string.AutoDownloadLow);
            lowSize = (int) Math.ceil(textPaint.measureText(low));
            medium = LocaleController.getString("AutoDownloadMedium", R.string.AutoDownloadMedium);
            mediumSize = (int) Math.ceil(textPaint.measureText(medium));
            high = LocaleController.getString("AutoDownloadHigh", R.string.AutoDownloadHigh);
            highSize = (int) Math.ceil(textPaint.measureText(high));
            custom = LocaleController.getString("AutoDownloadCustom", R.string.AutoDownloadCustom);
            customSize = (int) Math.ceil(textPaint.measureText(custom));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                getParent().requestDisallowInterceptTouchEvent(true);
                for (int a = 0; a < presets.size(); a++) {
                    int cx = sideSide + (lineSize + gapSize * 2 + circleSize) * a + circleSize / 2;
                    if (x > cx - AndroidUtilities.dp(15) && x < cx + AndroidUtilities.dp(15)) {
                        startMoving = a == selectedPreset;
                        startX = x;
                        startMovingPreset = selectedPreset;
                        break;
                    }
                }
            } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                if (startMoving) {
                    if (Math.abs(startX - x) >= AndroidUtilities.getPixelsInCM(0.5f, true)) {
                        moving = true;
                        startMoving = false;
                    }
                } else if (moving) {
                    for (int a = 0; a < presets.size(); a++) {
                        int cx = sideSide + (lineSize + gapSize * 2 + circleSize) * a + circleSize / 2;
                        int diff = lineSize / 2 + circleSize / 2 + gapSize;
                        if (x > cx - diff && x < cx + diff) {
                            if (selectedPreset != a) {
                                setPreset(a);
                            }
                            break;
                        }
                    }
                }
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                if (!moving) {
                    for (int a = 0; a < 5; a++) {
                        int cx = sideSide + (lineSize + gapSize * 2 + circleSize) * a + circleSize / 2;
                        if (x > cx - AndroidUtilities.dp(15) && x < cx + AndroidUtilities.dp(15)) {
                            if (selectedPreset != a) {
                                setPreset(a);
                            }
                            break;
                        }
                    }
                } else {
                    if (selectedPreset != startMovingPreset) {
                        setPreset(selectedPreset);
                    }
                }
                startMoving = false;
                moving = false;
            }
            return true;
        }

        private void setPreset(int index) {
            selectedPreset = index;
            DownloadController.Preset preset = presets.get(selectedPreset);
            if (preset == lowPreset) {
                currentPresetNum = 0;
            } else if (preset == mediumPreset) {
                currentPresetNum = 1;
            } else if (preset == highPreset) {
                currentPresetNum = 2;
            } else {
                currentPresetNum = 3;
            }
            if (currentType == 0) {
                DownloadController.getInstance(currentAccount).currentMobilePreset = currentPresetNum;
            } else if (currentType == 1) {
                DownloadController.getInstance(currentAccount).currentWifiPreset = currentPresetNum;
            } else {
                DownloadController.getInstance(currentAccount).currentRoamingPreset = currentPresetNum;
            }
            SharedPreferences.Editor editor = MessagesController.getMainSettings(currentAccount).edit();
            editor.putInt(key2, currentPresetNum);
            editor.commit();
            DownloadController.getInstance(currentAccount).checkAutodownloadSettings();
//            for (int a = 0; a < 3; a++) {
//                RecyclerView.ViewHolder holder = listView.findViewHolderForAdapterPosition(photosRow + a);
//                if (holder != null) {
//                    listAdapter.onBindViewHolder(holder, photosRow + a);
//                }
//            }
            initState();
            wereAnyChanges = true;
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(AndroidUtilities.dp(74), MeasureSpec.EXACTLY));
            int width = MeasureSpec.getSize(widthMeasureSpec);
            circleSize = AndroidUtilities.dp(6);
            gapSize = AndroidUtilities.dp(2);
            sideSide = AndroidUtilities.dp(22);
            lineSize = (getMeasuredWidth() - circleSize * presets.size() - gapSize * 2 * (presets.size() - 1) - sideSide * 2) / (presets.size() - 1);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            textPaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            int cy = getMeasuredHeight() / 2 + AndroidUtilities.dp(11);

            for (int a = 0; a < presets.size(); a++) {
                int cx = sideSide + (lineSize + gapSize * 2 + circleSize) * a + circleSize / 2;
                if (a <= selectedPreset) {
                    paint.setColor(Theme.getColor(Theme.key_switchTrackChecked));
                } else {
                    paint.setColor(Theme.getColor(Theme.key_switchTrack));
                }
                canvas.drawCircle(cx, cy, a == selectedPreset ? AndroidUtilities.dp(6) : circleSize / 2, paint);
                if (a != 0) {
                    int x = cx - circleSize / 2 - gapSize - lineSize;
                    int width = lineSize;
                    if (a == selectedPreset || a == selectedPreset + 1) {
                        width -= AndroidUtilities.dp(3);
                    }
                    if (a == selectedPreset + 1) {
                        x += AndroidUtilities.dp(3);
                    }
                    canvas.drawRect(x, cy - AndroidUtilities.dp(1), x + width, cy + AndroidUtilities.dp(1), paint);
                }
                DownloadController.Preset preset = presets.get(a);
                int size;
                String text;
                if (preset == lowPreset) {
                    text = low;
                    size = lowSize;
                } else if (preset == mediumPreset) {
                    text = medium;
                    size = mediumSize;
                } else if (preset == highPreset) {
                    text = high;
                    size = highSize;
                } else {
                    text = custom;
                    size = customSize;
                }
                if (a == 0) {
                    canvas.drawText(text, AndroidUtilities.dp(22), AndroidUtilities.dp(28), textPaint);
                } else if (a == presets.size() - 1) {
                    canvas.drawText(text, getMeasuredWidth() - size - AndroidUtilities.dp(22), AndroidUtilities.dp(28), textPaint);
                } else {
                    canvas.drawText(text, cx - size / 2, AndroidUtilities.dp(28), textPaint);
                }
            }
        }
    }


    /**
     * Author: J
     * CreateDate: 2019/10/4 11:52
     * <p>
     * Description:
     * 根据type不同跳转到不同设置页面
     * param:
     * type：
     * 0：mobile
     * 1：wifi
     */
    public AutoDownloadSettingActivity(int type) {
        super();
        currentType = type;

        lowPreset = DownloadController.getInstance(currentAccount).lowPreset;
        mediumPreset = DownloadController.getInstance(currentAccount).mediumPreset;
        highPreset = DownloadController.getInstance(currentAccount).highPreset;

        if (currentType == 0) {
            currentPresetNum = DownloadController.getInstance(currentAccount).currentMobilePreset;
            typePreset = DownloadController.getInstance(currentAccount).mobilePreset;
            defaultPreset = mediumPreset;
            key = "mobilePreset";
            key2 = "currentMobilePreset";
        } else if (currentType == 1) {
            currentPresetNum = DownloadController.getInstance(currentAccount).currentWifiPreset;
            typePreset = DownloadController.getInstance(currentAccount).wifiPreset;
            defaultPreset = highPreset;
            key = "wifiPreset";
            key2 = "currentWifiPreset";
        } else {
            currentPresetNum = DownloadController.getInstance(currentAccount).currentRoamingPreset;
            typePreset = DownloadController.getInstance(currentAccount).roamingPreset;
            defaultPreset = lowPreset;
            key = "roamingPreset";
            key2 = "currentRoamingPreset";
        }
    }

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        fillPresets();
        updateRows();
        return true;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.mipmap.ic_back);
        if (currentType == 0) {
            actionBar.setTitle(LocaleController.getString("AutoDownloadOnMobileData", R.string.AutoDownloadOnMobileData));
        } else if (currentType == 1) {
            actionBar.setTitle(LocaleController.getString("AutoDownloadOnWiFiData", R.string.AutoDownloadOnWiFiData));
        } else if (currentType == 2) {
            actionBar.setTitle(LocaleController.getString("AutoDownloadOnRoamingData", R.string.AutoDownloadOnRoamingData));
        }
        if (AndroidUtilities.isTablet()) {
            actionBar.setOccupyStatusBar(false);
        }
        actionBar.setAllowOverlayTitle(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        fragmentView = LayoutInflater.from(context).inflate(R.layout.activity_setting_auto_download, null, false);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        frameLayout = fragmentView.findViewById(R.id.fl_container);
        PresetChooseView view1 = new PresetChooseView(context);
        //view1.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        view1.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite)));
        frameLayout.addView(view1, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP | Gravity.LEFT));

        initView(context);
        initListener();
        return fragmentView;
    }

    private void initView(Context context) {
//        fragmentView.findViewById(R.id.dividerTop).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_top, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvMobileDataUsePlanGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvMediaTypeGroupTitleDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
//        fragmentView.findViewById(R.id.tvMediaTypeGroupContentDesc).setBackground(Theme.getThemedDrawable(context, R.drawable.greydivider_bottom, Theme.key_windowBackgroundGrayShadow));

        fragmentView.findViewById(R.id.rl_auto_download).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_photo).setBackground(
                Theme.getRoundRectSelectorDrawable(AndroidUtilities.dp(5), AndroidUtilities.dp(5), 0, 0, Theme.getColor(Theme.key_windowBackgroundWhite))
        );
        fragmentView.findViewById(R.id.rl_video).setBackground(Theme.getSelectorDrawable(true));
        fragmentView.findViewById(R.id.rl_file).setBackground(
                Theme.getRoundRectSelectorDrawable(0, 0, AndroidUtilities.dp(5), AndroidUtilities.dp(5), Theme.getColor(Theme.key_windowBackgroundWhite))
        );
    }

    private void initListener() {
        fragmentView.findViewById(R.id.rl_auto_download).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (currentPresetNum != 3) {
                    if (currentPresetNum == 0) {
                        typePreset.set(lowPreset);
                    } else if (currentPresetNum == 1) {
                        typePreset.set(mediumPreset);
                    } else if (currentPresetNum == 2) {
                        typePreset.set(highPreset);
                    }
                }
                ((MrySwitch) fragmentView.findViewById(R.id.switch_auto_download)).setChecked(typePreset.enabled, true);
                boolean checked = ((MrySwitch) fragmentView.findViewById(R.id.switch_auto_download)).isChecked();

                if (!checked && typePreset.enabled) {
                    System.arraycopy(defaultPreset.mask, 0, typePreset.mask, 0, 4);
                } else {
                    typePreset.enabled = !typePreset.enabled;
                }
                view.setTag(typePreset.enabled ? Theme.key_windowBackgroundChecked : Theme.key_windowBackgroundUnchecked);

                updateRows();
                if (typePreset.enabled) {
                    fragmentView.findViewById(R.id.ll_sub).setVisibility(View.VISIBLE);
                } else {
                    fragmentView.findViewById(R.id.ll_sub).setVisibility(View.GONE);
                }
                //listAdapter.notifyItemChanged(autoDownloadSectionRow);
                SharedPreferences.Editor editor = MessagesController.getMainSettings(currentAccount).edit();
                editor.putString(key, typePreset.toString());
                editor.putInt(key2, currentPresetNum = 3);
                if (currentType == 0) {
                    DownloadController.getInstance(currentAccount).currentMobilePreset = currentPresetNum;
                } else if (currentType == 1) {
                    DownloadController.getInstance(currentAccount).currentWifiPreset = currentPresetNum;
                } else {
                    DownloadController.getInstance(currentAccount).currentRoamingPreset = currentPresetNum;
                }
                editor.commit();

                ((MrySwitch) fragmentView.findViewById(R.id.switch_auto_download)).setChecked(!checked, true);
                DownloadController.getInstance(currentAccount).checkAutodownloadSettings();
                wereAnyChanges = true;
            }
        });
        fragmentView.findViewById(R.id.rl_photo).setOnClickListener(clickListener);
        fragmentView.findViewById(R.id.rl_video).setOnClickListener(clickListener);
        fragmentView.findViewById(R.id.rl_file).setOnClickListener(clickListener);
    }

    private View.OnClickListener clickListener = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            if (!view.isEnabled()) {
                return;
            }
            int type;
            if (view.getId() == R.id.rl_photo) {
                type = DownloadController.AUTODOWNLOAD_TYPE_PHOTO;
            } else if (view.getId() == R.id.rl_video) {
                type = DownloadController.AUTODOWNLOAD_TYPE_VIDEO;
            } else {
                type = DownloadController.AUTODOWNLOAD_TYPE_DOCUMENT;
            }
            int index = DownloadController.typeToIndex(type);

            DownloadController.Preset currentPreset;
            String key;
            String key2;
            if (currentType == 0) {
                currentPreset = DownloadController.getInstance(currentAccount).getCurrentMobilePreset();
                key = "mobilePreset";
                key2 = "currentMobilePreset";
            } else if (currentType == 1) {
                currentPreset = DownloadController.getInstance(currentAccount).getCurrentWiFiPreset();
                key = "wifiPreset";
                key2 = "currentWifiPreset";
            } else {
                currentPreset = DownloadController.getInstance(currentAccount).getCurrentRoamingPreset();
                key = "roamingPreset";
                key2 = "currentRoamingPreset";
            }


            if (getParentActivity() == null) {
                return;
            }

            List<Boolean> arrListChecked = new ArrayList<>();
            for (int a = 0; a < 4; a++) {
                if (a == 0) {
                    arrListChecked.add((currentPreset.mask[DownloadController.PRESET_NUM_CONTACT] & type) != 0);
                } else if (a == 1) {
                    arrListChecked.add((currentPreset.mask[DownloadController.PRESET_NUM_PM] & type) != 0);
                } else if (a == 2) {
                    arrListChecked.add((currentPreset.mask[DownloadController.PRESET_NUM_GROUP] & type) != 0);
                } else if (a == 3) {
                    arrListChecked.add((currentPreset.mask[DownloadController.PRESET_NUM_CHANNEL] & type) != 0);
                }
            }

            if (type != DownloadController.AUTODOWNLOAD_TYPE_PHOTO) {

                /*sizeCell[0] = new MaxFileSizeCell(getParentActivity()) {
                    @Override
                    protected void didChangedSizeValue(int value) {
                        if (position == videosRow) {
                            infoCell.setText(LocaleController.formatString("AutoDownloadPreloadVideoInfo", R.string.AutoDownloadPreloadVideoInfo, AndroidUtilities.formatFileSize(value)));
                            boolean enabled = value > 2 * 1024 * 1024;
                            if (enabled != checkCell[0].isEnabled()) {
                                ArrayList<Animator> animators = new ArrayList<>();
                                checkCell[0].setEnabled(enabled, animators);

                                if (animatorSet[0] != null) {
                                    animatorSet[0].cancel();
                                    animatorSet[0] = null;
                                }
                                animatorSet[0] = new AnimatorSet();
                                animatorSet[0].playTogether(animators);
                                animatorSet[0].addListener(new AnimatorListenerAdapter() {
                                    @Override
                                    public void onAnimationEnd(Animator animator) {
                                        if (animator.equals(animatorSet[0])) {
                                            animatorSet[0] = null;
                                        }
                                    }
                                });
                                animatorSet[0].setDuration(150);
                                animatorSet[0].start();
                            }
                        }
                    }
                };
                sizeCell[0].setSize(currentPreset.sizes[index]);
                linearLayout.addView(sizeCell[0], LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 50));

                checkCell[0] = new TextCheckCell(getParentActivity(), 21, true);
                linearLayout.addView(checkCell[0], LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48));
                checkCell[0].setOnClickListener(v -> checkCell[0].setChecked(!checkCell[0].isChecked()));

                Drawable drawable = Theme.getThemedDrawable(getParentActivity(), R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow);
                CombinedDrawable combinedDrawable = new CombinedDrawable(new ColorDrawable(Theme.getColor(Theme.key_windowBackgroundGray)), drawable);
                combinedDrawable.setFullsize(true);
                infoCell.setBackgroundDrawable(combinedDrawable);
                linearLayout.addView(infoCell, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

                if (position == videosRow) {
                    sizeCell[0].setText(LocaleController.getString("AutoDownloadMaxVideoSize", R.string.AutoDownloadMaxVideoSize));
                    checkCell[0].setTextAndCheck(LocaleController.getString("AutoDownloadPreloadVideo", R.string.AutoDownloadPreloadVideo), currentPreset.preloadVideo, false);
                    infoCell.setText(LocaleController.formatString("AutoDownloadPreloadVideoInfo", R.string.AutoDownloadPreloadVideoInfo, AndroidUtilities.formatFileSize(currentPreset.sizes[index])));
                } else {
                    sizeCell[0].setText(LocaleController.getString("AutoDownloadMaxFileSize", R.string.AutoDownloadMaxFileSize));
                    checkCell[0].setTextAndCheck(LocaleController.getString("AutoDownloadPreloadMusic", R.string.AutoDownloadPreloadMusic), currentPreset.preloadMusic, false);
                    infoCell.setText(LocaleController.getString("AutoDownloadPreloadMusicInfo", R.string.AutoDownloadPreloadMusicInfo));
                }*/
            } else {
                //sizeCell[0] = null;
                //checkCell[0] = null;

                View divider = new View(getParentActivity());
                divider.setBackgroundColor(Theme.getColor(Theme.key_divider));
                //linearLayout.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }
            if (type == DownloadController.AUTODOWNLOAD_TYPE_VIDEO) {
//                boolean hasAny = false;
//                for (int b = 0; b < arrListChecked.size(); b++) {
//                    if (arrListChecked.get(b)) {
//                        hasAny = true;
//                        break;
//                    }
//                }
//                if (!hasAny) {
//                    sizeCell[0].setEnabled(hasAny, null);
//                    checkCell[0].setEnabled(hasAny, null);
//                }
//                if (currentPreset.sizes[index] <= 2 * 1024 * 1024) {
//                    checkCell[0].setEnabled(false, null);
//                }
            }

            if (type == DownloadController.AUTODOWNLOAD_TYPE_PHOTO) {
                presentFragment(new PhotoAutoDownloadSettingActivity(arrListChecked, new activityButtonClickListener() {
                    @Override
                    public void onSaveBtnClick(List<Boolean> arrList, long size, boolean checked) {
                        if (currentPresetNum != 3) {
                            if (currentPresetNum == 0) {
                                typePreset.set(lowPreset);
                            } else if (currentPresetNum == 1) {
                                typePreset.set(mediumPreset);
                            } else if (currentPresetNum == 2) {
                                typePreset.set(highPreset);
                            }
                        }

                        for (int a = 0; a < 4; a++) {
                            if (arrList.get(a)) {
                                typePreset.mask[a] |= type;
                            } else {
                                typePreset.mask[a] &= ~type;
                            }
                        }
                        SharedPreferences.Editor editor = MessagesController.getMainSettings(currentAccount).edit();
                        editor.putString(key, typePreset.toString());
                        editor.putInt(key2, currentPresetNum = 3);
                        if (currentType == 0) {
                            DownloadController.getInstance(currentAccount).currentMobilePreset = currentPresetNum;
                        } else if (currentType == 1) {
                            DownloadController.getInstance(currentAccount).currentWifiPreset = currentPresetNum;
                        } else {
                            DownloadController.getInstance(currentAccount).currentRoamingPreset = currentPresetNum;
                        }
                        editor.commit();

                        initState();
                        DownloadController.getInstance(currentAccount).checkAutodownloadSettings();
                        wereAnyChanges = true;
                        fillPresets();
                    }
                }));
            } else if (type == DownloadController.AUTODOWNLOAD_TYPE_VIDEO) {
                presentFragment(new VideoAutoDownloadSettingActivity(arrListChecked, currentPreset.sizes[index], currentPreset.preloadVideo, new activityButtonClickListener() {
                    @Override
                    public void onSaveBtnClick(List<Boolean> arrList, long size, boolean checked) {

                        if (currentPresetNum != 3) {
                            if (currentPresetNum == 0) {
                                typePreset.set(lowPreset);
                            } else if (currentPresetNum == 1) {
                                typePreset.set(mediumPreset);
                            } else if (currentPresetNum == 2) {
                                typePreset.set(highPreset);
                            }
                        }

                        for (int a = 0; a < 4; a++) {
                            if (arrList.get(a)) {
                                typePreset.mask[a] |= type;
                            } else {
                                typePreset.mask[a] &= ~type;
                            }
                        }
                        typePreset.sizes[index] = (int) size;
                        typePreset.preloadVideo = checked;

                        SharedPreferences.Editor editor = MessagesController.getMainSettings(currentAccount).edit();
                        editor.putString(key, typePreset.toString());
                        editor.putInt(key2, currentPresetNum = 3);
                        if (currentType == 0) {
                            DownloadController.getInstance(currentAccount).currentMobilePreset = currentPresetNum;
                        } else if (currentType == 1) {
                            DownloadController.getInstance(currentAccount).currentWifiPreset = currentPresetNum;
                        } else {
                            DownloadController.getInstance(currentAccount).currentRoamingPreset = currentPresetNum;
                        }
                        editor.commit();
                        initState();
                        DownloadController.getInstance(currentAccount).checkAutodownloadSettings();
                        wereAnyChanges = true;
                        fillPresets();
                    }
                }));
            } else {
                presentFragment(new FileAutoDownloadSettingActivity(arrListChecked, currentPreset.sizes[index], new activityButtonClickListener() {
                    @Override
                    public void onSaveBtnClick(List<Boolean> arrList, long size, boolean checked) {
                        if (currentPresetNum != 3) {
                            if (currentPresetNum == 0) {
                                typePreset.set(lowPreset);
                            } else if (currentPresetNum == 1) {
                                typePreset.set(mediumPreset);
                            } else if (currentPresetNum == 2) {
                                typePreset.set(highPreset);
                            }
                        }

                        for (int a = 0; a < 4; a++) {
                            if (arrList.get(a)) {
                                typePreset.mask[a] |= type;
                            } else {
                                typePreset.mask[a] &= ~type;
                            }
                        }
                        typePreset.sizes[index] = (int) size;

                        SharedPreferences.Editor editor = MessagesController.getMainSettings(currentAccount).edit();
                        editor.putString(key, typePreset.toString());
                        editor.putInt(key2, currentPresetNum = 3);
                        if (currentType == 0) {
                            DownloadController.getInstance(currentAccount).currentMobilePreset = currentPresetNum;
                        } else if (currentType == 1) {
                            DownloadController.getInstance(currentAccount).currentWifiPreset = currentPresetNum;
                        } else {
                            DownloadController.getInstance(currentAccount).currentRoamingPreset = currentPresetNum;
                        }
                        editor.commit();

                        initState();
                        DownloadController.getInstance(currentAccount).checkAutodownloadSettings();
                        wereAnyChanges = true;
                        fillPresets();
                    }
                }));
            }
        }
    };

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);

    }

    @Override
    public void onResume() {
        super.onResume();
        initState();
    }

    private void initState() {
        ((MrySwitch) fragmentView.findViewById(R.id.switch_auto_download)).setChecked(typePreset.enabled, true);
        if (!((MrySwitch) fragmentView.findViewById(R.id.switch_auto_download)).isChecked())
            fragmentView.findViewById(R.id.ll_sub).setVisibility(View.GONE);
        initMediaDownloadState(DownloadController.AUTODOWNLOAD_TYPE_PHOTO);
        initMediaDownloadState(DownloadController.AUTODOWNLOAD_TYPE_VIDEO);
        initMediaDownloadState(DownloadController.AUTODOWNLOAD_TYPE_DOCUMENT);
    }

    private void initMediaDownloadState(int iType) {
        DownloadController.Preset preset;
        int type = iType;
        if (currentType == 0) {
            preset = DownloadController.getInstance(currentAccount).getCurrentMobilePreset();
        } else if (currentType == 1) {
            preset = DownloadController.getInstance(currentAccount).getCurrentWiFiPreset();
        } else {
            preset = DownloadController.getInstance(currentAccount).getCurrentRoamingPreset();
        }
        int maxSize = preset.sizes[DownloadController.typeToIndex(type)];

        int count = 0;
        StringBuilder builder = new StringBuilder();
        for (int a = 0; a < preset.mask.length; a++) {
            if ((preset.mask[a] & type) != 0) {
                if (builder.length() != 0) {
                    builder.append(", ");
                }
                switch (a) {
                    case 0:
                        builder.append(LocaleController.getString("AutoDownloadContacts", R.string.AutoDownloadContacts));
                        break;
                    case 1:
                        builder.append(LocaleController.getString("AutoDownloadPm", R.string.AutoDownloadPm));
                        break;
                    case 2:
                        builder.append(LocaleController.getString("AutoDownloadGroups", R.string.AutoDownloadGroups));
                        break;
                    case 3:
                        builder.append(LocaleController.getString("AutoDownloadChannels", R.string.AutoDownloadChannels));
                        break;
                }
                count++;
            }
        }
        if (count == 4) {
            builder.setLength(0);
            if (type == DownloadController.AUTODOWNLOAD_TYPE_PHOTO) {
                builder.append(LocaleController.getString("AutoDownloadOnAllChats", R.string.AutoDownloadOnAllChats));
            } else {
                builder.append(LocaleController.formatString("AutoDownloadUpToOnAllChats", R.string.AutoDownloadUpToOnAllChats, AndroidUtilities.formatFileSize(maxSize)));
            }
        } else if (count == 0) {
            builder.append(LocaleController.getString("AutoDownloadOff", R.string.AutoDownloadOff));
        } else {
            if (type == DownloadController.AUTODOWNLOAD_TYPE_PHOTO) {
                builder = new StringBuilder(LocaleController.formatString("AutoDownloadOnFor", R.string.AutoDownloadOnFor, builder.toString()));
            } else {
                builder = new StringBuilder(LocaleController.formatString("AutoDownloadOnUpToFor", R.string.AutoDownloadOnUpToFor, AndroidUtilities.formatFileSize(maxSize), builder.toString()));
            }
        }
        if (type == DownloadController.AUTODOWNLOAD_TYPE_PHOTO)
            ((TextView) fragmentView.findViewById(R.id.tv_photo)).setText(builder);
        else if (type == DownloadController.AUTODOWNLOAD_TYPE_VIDEO)
            ((TextView) fragmentView.findViewById(R.id.tv_video)).setText(builder);
        else
            ((TextView) fragmentView.findViewById(R.id.tv_file)).setText(builder);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (wereAnyChanges) {
            DownloadController.getInstance(currentAccount).savePresetToServer(currentType);
            wereAnyChanges = false;
        }
    }

    private void fillPresets() {
        presets.clear();
        presets.add(lowPreset);
        presets.add(mediumPreset);
        presets.add(highPreset);
        if (!typePreset.equals(lowPreset) && !typePreset.equals(mediumPreset) && !typePreset.equals(highPreset)) {
            presets.add(typePreset);
        }
        Collections.sort(presets, (o1, o2) -> {
            int index1 = DownloadController.typeToIndex(DownloadController.AUTODOWNLOAD_TYPE_VIDEO);
            int index2 = DownloadController.typeToIndex(DownloadController.AUTODOWNLOAD_TYPE_DOCUMENT);
            boolean video1 = false;
            boolean doc1 = false;
            for (int a = 0; a < o1.mask.length; a++) {
                if ((o1.mask[a] & DownloadController.AUTODOWNLOAD_TYPE_VIDEO) != 0) {
                    video1 = true;
                }
                if ((o1.mask[a] & DownloadController.AUTODOWNLOAD_TYPE_DOCUMENT) != 0) {
                    doc1 = true;
                }
                if (video1 && doc1) {
                    break;
                }
            }
            boolean video2 = false;
            boolean doc2 = false;
            for (int a = 0; a < o2.mask.length; a++) {
                if ((o2.mask[a] & DownloadController.AUTODOWNLOAD_TYPE_VIDEO) != 0) {
                    video2 = true;
                }
                if ((o2.mask[a] & DownloadController.AUTODOWNLOAD_TYPE_DOCUMENT) != 0) {
                    doc2 = true;
                }
                if (video2 && doc2) {
                    break;
                }
            }
            int size1 = (video1 ? o1.sizes[index1] : 0) + (doc1 ? o1.sizes[index2] : 0);
            int size2 = (video2 ? o2.sizes[index1] : 0) + (doc2 ? o2.sizes[index2] : 0);
            if (size1 > size2) {
                return 1;
            } else if (size1 < size2) {
                return -1;
            }
            return 0;
        });
//        if (listView != null) {     cunyi
//            RecyclerView.ViewHolder holder = listView.findViewHolderForAdapterPosition(usageProgressRow);
//            if (holder != null) {
//                holder.itemView.requestLayout();
//            } else {
//                listAdapter.notifyItemChanged(usageProgressRow);
//            }
//        }
        if (currentPresetNum == 0 || currentPresetNum == 3 && typePreset.equals(lowPreset)) {
            selectedPreset = presets.indexOf(lowPreset);
        } else if (currentPresetNum == 1 || currentPresetNum == 3 && typePreset.equals(mediumPreset)) {
            selectedPreset = presets.indexOf(mediumPreset);
        } else if (currentPresetNum == 2 || currentPresetNum == 3 && typePreset.equals(highPreset)) {
            selectedPreset = presets.indexOf(highPreset);
        } else {
            selectedPreset = presets.indexOf(typePreset);
        }
    }

    private void updateRows() {
        rowCount = 0;
        autoDownloadRow = rowCount++;
        autoDownloadSectionRow = rowCount++;
        if (typePreset.enabled) {
            usageHeaderRow = rowCount++;
            usageProgressRow = rowCount++;
            usageSectionRow = rowCount++;
            typeHeaderRow = rowCount++;
            photosRow = rowCount++;
            videosRow = rowCount++;
            filesRow = rowCount++;
            typeSectionRow = rowCount++;
        } else {
            usageHeaderRow = -1;
            usageProgressRow = -1;
            usageSectionRow = -1;
            typeHeaderRow = -1;
            photosRow = -1;
            videosRow = -1;
            filesRow = -1;
            typeSectionRow = -1;
        }
    }


    public interface activityButtonClickListener {
        void onSaveBtnClick(List<Boolean> arrList, long size, boolean checked);

    }
}
