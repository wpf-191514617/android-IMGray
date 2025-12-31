package im.rightkinghts.ui.hui.friendscircle_v1.player.factory;


import im.rightkinghts.ui.hui.friendscircle_v1.player.player.AbsBaseVideoPlayer;
import im.rightkinghts.ui.hui.friendscircle_v1.player.player.MediaVideoPlayer;

/**
 * Created by Kince
 * 创建基于MediaPlayer实现的播放器
 */
public class MediaPlayerFactory implements IVideoPlayerFactory {

    private boolean mEnableLog;

    @Override
    public AbsBaseVideoPlayer create() {
        return new MediaVideoPlayer(mEnableLog);
    }

    /**
     * 是否输出日志
     *
     * @param enableLog
     */
    @Override
    public void logEnable(boolean enableLog) {
        mEnableLog = enableLog;
    }

}
