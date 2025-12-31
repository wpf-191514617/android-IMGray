package im.rightkinghts.ui.hui.friendscircle_v1.player.view;

/**
 * Created by Kince
 * 播放器视图控制
 */
public interface IVideoPlayerState {

    /**
     * 当视频播放完成时回调
     */
    void onVideoComplete();

    void onVideoStop();

    void onVideoClick();

}
