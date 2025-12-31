package im.rightkinghts.ui.hui.packet.pop;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import butterknife.ButterKnife;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ImageLocation;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.MessagesController;
import im.rightkinghts.messenger.R;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.messenger.UserObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.ui.components.AvatarDrawable;
import im.rightkinghts.ui.components.BackupImageView;
import im.rightkinghts.ui.hui.packet.bean.RedpacketBean;
import im.rightkinghts.ui.hui.packet.bean.RedpacketResponse;
import im.rightkinghts.ui.utils.number.TimeUtils;

/**
 * @author ChayChan
 * @description: 红包弹框
 * @date 2017/11/27  15:12
 */

public class RedPacketViewHolder implements View.OnClickListener {

    private BackupImageView mIvAvatar;
    private ImageView mIvClose;
    private TextView mTvName;
    private TextView mTvMsg;
    private ImageView mIvOpen;
    private TextView mTvDetail;

    private Context mContext;
    private OnRedPacketDialogClickListener mListener;

    private int[] mImgResIds = new int[]{
            R.mipmap.icon_open_red_packet1,
            R.mipmap.icon_open_red_packet2,
            R.mipmap.icon_open_red_packet3,
            R.mipmap.icon_open_red_packet4,
            R.mipmap.icon_open_red_packet5,
            R.mipmap.icon_open_red_packet6,
            R.mipmap.icon_open_red_packet7,
            R.mipmap.icon_open_red_packet7,
            R.mipmap.icon_open_red_packet8,
            R.mipmap.icon_open_red_packet9,
            R.mipmap.icon_open_red_packet4,
            R.mipmap.icon_open_red_packet10,
            R.mipmap.icon_open_red_packet11,
    };
    private FrameAnimation mFrameAnimation;

    public RedPacketViewHolder(Context context, View view) {
        mContext = context;
        ButterKnife.bind(this, view);
        mIvClose = view.findViewById(R.id.iv_close);
        mIvAvatar = view.findViewById(R.id.iv_avatar);
        mTvName = view.findViewById(R.id.tv_name);
        mTvMsg = view.findViewById(R.id.tv_msg);
        mIvOpen = view.findViewById(R.id.iv_open);
        mTvDetail = view.findViewById(R.id.tv_details);

        mTvMsg.setSelected(true);
        mIvOpen.setOnClickListener(this);
        mIvClose.setOnClickListener(this);
        mTvDetail.setOnClickListener(this);
    }

    public void setPromtText(String text, boolean showDetail) {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                mTvMsg.setText(text);
                stopAnim();
                mIvOpen.setVisibility(View.GONE);
                if (showDetail) {
                    mTvDetail.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    public void setPromtText(String text) {
        setPromtText(text, false);
    }

    private RedpacketResponse ret;

    public void setRet(RedpacketResponse ret) {
        this.ret = ret;
    }

    public void clear() {
        ret = null;
    }


    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_close:
                stopAnim();
                if (mListener != null) {
                    mListener.onCloseClick();
                }
                break;

            case R.id.iv_open:
                if (mFrameAnimation != null) {
                    //如果正在转动，则直接返回
                    return;
                }
                startAnim();
                if (mListener != null) {
                    mListener.onOpenClick();
                }
                break;
            case R.id.tv_details:
                if (mListener != null) {
                    mListener.toDetail(ret);
                }
                break;
            default:
                break;
        }
    }

    @SuppressLint("SetTextI18n")
    public void setData(TLRPC.User sender, RedpacketResponse bean, boolean isChat) {
        if (bean != null && bean.getRed() != null) {
            RedpacketBean red = bean.getRed();
            if ("2".equals(red.getRedType())) {
                String userId = red.getRecipientUserId();
                boolean exclusive = UserConfig.getInstance(UserConfig.selectedAccount).clientUserId == Integer.parseInt(userId);
                TLRPC.User user = MessagesController.getInstance(UserConfig.selectedAccount).getUser(Integer.parseInt(userId));
                AvatarDrawable avatarDrawable = new AvatarDrawable();
                avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                avatarDrawable.setInfo(user);
                mIvAvatar.setRoundRadius(AndroidUtilities.dp(7));
                mIvAvatar.setImage(ImageLocation.getForUser(user, false), "50_50", avatarDrawable, user);
                mTvName.setText(UserObject.getName(user, 6) + LocaleController.getString(R.string.redpacket_group_exclusive));
                mTvName.setTextColor(0xFFFAD59C);
                if (exclusive) {
                    int status = Integer.parseInt(red.getStatus());
                    mTvMsg.setTextColor(0xFFFFFFFF);
                    if (status == 2) {
                        // 过期
                        StringBuilder builder = new StringBuilder("");
                        builder
                                .append(LocaleController.getString(R.string.ThisRedPacketsAlreadyBy))
                                .append("%s")
                                .append(LocaleController.getString(R.string.Overdue));
//                        mTvMsg.setText(String.format("该红包已于%s过期", TimeUtils.getTimeString(Long.parseLong(red.getCreateTime()) + +86400 * 1000, "MM月dd日 HH:mm")));
                        mTvMsg.setText(String.format(builder.toString(), TimeUtils.getTimeString(Long.parseLong(red.getCreateTime()) + +86400 * 1000, LocaleController.getString(R.string.formatterMonthDayTime24H2))));
                        mIvOpen.setVisibility(View.GONE);
                    } else {
                        mIvOpen.setVisibility(View.VISIBLE);
                        // mTvMsg.setText(red.getRemarks());

                        if (bean.getRed().getRemarks() != null && !TextUtils.isEmpty(bean.getRed().getRemarks())) {
                            mTvMsg.setText(bean.getRed().getRemarks());
                            mTvMsg.setTextColor(0xFFFFFFFF);
                        } else {
                            mTvMsg.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
                            mTvMsg.setTextColor(0xFFFFFFFF);
                        }


                    }
                    mTvDetail.setVisibility(View.VISIBLE);
                    mTvDetail.setText(LocaleController.getString(R.string.From) + sender.first_name);
                    mTvDetail.setTextColor(0xFFFAD59C);
                    // mTvDetail.setEnabled(false);
                } else {
                    mIvOpen.setVisibility(View.GONE);
                    mTvMsg.setText(LocaleController.getString(R.string.ExclusiveRedBagCannotGetIt));
                    mTvMsg.setTextColor(0xFFFFFFFF);
                    mTvDetail.setVisibility(View.VISIBLE);
                    mTvDetail.setText(LocaleController.getString(R.string.CheckHotCoinCount));
                    mTvDetail.setTextColor(0xFFFAD59C);
                    // mTvDetail.setEnabled(false);
                }
            } else {
                if (sender != null) {
                    AvatarDrawable avatarDrawable = new AvatarDrawable();
                    avatarDrawable.setTextSize(AndroidUtilities.dp(16));
                    avatarDrawable.setInfo(sender);
                    mIvAvatar.setRoundRadius(AndroidUtilities.dp(7));
                    mIvAvatar.setImage(ImageLocation.getForUser(sender, false), "50_50", avatarDrawable, sender);
                    if (isChat) {
                        StringBuilder builder = new StringBuilder(sender.first_name);
                        int redType = bean.getRed().getRedTypeInt();
                        if (redType == 0) {
                        } else if (redType == 1) {
                            // builder.append(LocaleController.getString(R.string.SentALuckRedPackets));
                            int grantType = bean.getRed().getGrantTypeInt();
                            if (grantType == 0) {
                                builder.append(LocaleController.getString(R.string.SentANormalRedPackets));
                            } else {
                                builder.append(LocaleController.getString(R.string.SentALuckRedPackets));
                            }
                        } else if (redType == 2) {
                            builder.append(LocaleController.getString(R.string.SentALuckRExclusivePackets));
                        }



                        /*if ("0".equals(bean.getRed().getGrantType())) {
                            builder.append(LocaleController.getString(R.string.SentANormalRedPackets));
                        } else if ("1".equals(bean.getRed().getGrantType())) {
                            builder.append(LocaleController.getString(R.string.SentALuckRedPackets));
                        } else if ("2".equals(bean.getRed().getGrantType())) {
                            builder.append(LocaleController.getString(R.string.SentALuckRExclusivePackets));
                        }*/
                        mTvName.setText(builder.toString());
                        mTvName.setTextColor(0xFFFAD59C);
                    } else {
                        mTvName.setText(sender.first_name + LocaleController.getString(R.string.SentARedPacketsToYou));
                        mTvName.setTextColor(0xFFFAD59C);
                    }
                }
                int status = Integer.parseInt(red.getStatus());
                if (status == 2) {
                    // 过期
//                    mTvMsg.setText(String.format("该红包已于%s过期", TimeUtils.getTimeString(Long.parseLong(red.getCreateTime()) + +86400 * 1000, "MM月dd日 HH:mm")));
                    mTvMsg.setText(String.format(LocaleController.getString(R.string.ThisRedPacketsAlreadyBy) + "%s" + LocaleController.getString(R.string.Overdue),
                            TimeUtils.getTimeString(Long.parseLong(red.getCreateTime()) + +86400 * 1000, LocaleController.getString(R.string.formatterMonthDayTime24H2))));
                    mTvMsg.setTextColor(0xFFFFFFFF);
                    mIvOpen.setVisibility(View.GONE);
                    mTvDetail.setVisibility(isChat ? View.VISIBLE : View.GONE);
                    mTvDetail.setText(LocaleController.getString(R.string.LookReceivedDetails) + " >");
                    mTvDetail.setTextColor(0xFFFAD59C);
                    mTvDetail.setEnabled(true);
                } else if (status == 1) {
                    // 已领完
                    mTvMsg.setText(LocaleController.getString(R.string.ToLateRedPacketsIsAllHadBeenReceived));
                    mTvMsg.setTextColor(0xFFFFFFFF);
                    mIvOpen.setVisibility(View.GONE);
                    mTvDetail.setVisibility(View.VISIBLE);
                    mTvDetail.setText(LocaleController.getString(R.string.LookReceivedDetails) + " >");
                    mTvDetail.setTextColor(0xFFFAD59C);
                    mTvDetail.setEnabled(true);
                } else {
                    // 可以领取
                    mIvOpen.setVisibility(View.VISIBLE);
                    mTvDetail.setText(LocaleController.getString(R.string.LookReceivedDetails) + " >");
                    if (isChat) {
                        if (red.getIsReceived() == 0 && (sender != null && sender.id != UserConfig.getInstance(UserConfig.selectedAccount).clientUserId)) {
                            mTvDetail.setVisibility(View.GONE);
                        } else {
                            mTvDetail.setVisibility(View.VISIBLE);
                        }
                    } else {
                        mTvDetail.setVisibility(View.GONE);
                    }
                    mTvDetail.setEnabled(true);
                    mTvDetail.setTextColor(0xFFFAD59C);
                    if (bean.getRed().getRemarks() != null && !TextUtils.isEmpty(bean.getRed().getRemarks())) {
                        mTvMsg.setText(bean.getRed().getRemarks());
                        mTvMsg.setTextColor(0xFFFFFFFF);
                    } else {
                        mTvMsg.setText(LocaleController.getString(R.string.redpacket_greetings_tip));
                        mTvMsg.setTextColor(0xFFFFFFFF);
                    }
                }
            }
        }
    }

    public void startAnim() {
        mFrameAnimation = new FrameAnimation(mIvOpen, mImgResIds, 125, true);
        mFrameAnimation.setAnimationListener(new FrameAnimation.AnimationListener() {
            @Override
            public void onAnimationStart() {
                Log.i("", "start");
            }

            @Override
            public void onAnimationEnd() {
                Log.i("", "end");
            }

            @Override
            public void onAnimationRepeat() {
                Log.i("", "repeat");
            }

            @Override
            public void onAnimationPause() {
                mIvOpen.setBackgroundResource(R.mipmap.icon_open_red_packet1);
            }
        });
    }

    public void stopAnim() {
        if (mFrameAnimation != null) {
            mFrameAnimation.release();
            mFrameAnimation = null;
        }
    }

    public void setOnRedPacketDialogClickListener(OnRedPacketDialogClickListener listener) {
        mListener = listener;
    }
}
