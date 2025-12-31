package im.rightkinghts.ui.hui.friendscircle_v1.adapter;

import android.view.View;
import android.widget.AdapterView;

import im.rightkinghts.messenger.R;
import im.rightkinghts.ui.hui.adapter.SmartViewHolder;
import im.rightkinghts.ui.hui.friendscircle_v1.fcInterface.AutoPlayItemInterface;
import im.rightkinghts.ui.hui.friendscircle_v1.player.view.FcVideoPlayerView;


/**
 * 视频viewHolder
 */
public class FcVideoViewHold extends SmartViewHolder implements AutoPlayItemInterface {

    private final FcVideoPlayerView rlFcDetailVideo;
    private View itemView;

    public FcVideoViewHold(View itemView, AdapterView.OnItemClickListener mListener) {
        super(itemView, mListener);
        this.itemView = itemView;
        rlFcDetailVideo = itemView.findViewById(R.id.view_video);
    }

    @Override
    public void setActive() {
        if (rlFcDetailVideo != null) {
            if (!rlFcDetailVideo.isViewPlaying()) {
                rlFcDetailVideo.newStartplay(itemView);
            } else if (!rlFcDetailVideo.getVideoPlayerMgr().isPlaying()) {
                rlFcDetailVideo.getVideoPlayerMgr().play();
            }
        }
    }

    @Override
    public void deactivate() {
        if (rlFcDetailVideo != null && rlFcDetailVideo.isViewPlaying()) {
            rlFcDetailVideo.getVideoPlayerMgr().stop();
        }
    }

    @Override
    public View getAutoPlayView() {
        return rlFcDetailVideo;
    }
}
