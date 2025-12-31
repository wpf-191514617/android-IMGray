package im.rightkinghts.ui.hui.friendscircle_v1.player.factory;


import im.rightkinghts.ui.hui.friendscircle_v1.player.player.AbsBaseVideoPlayer;

/**
 * Created by Kince
 */
public interface IVideoPlayerFactory {

    /**
     * 创建播放器实例
     * @return
     */
    AbsBaseVideoPlayer create();

    /**
     * 是否输出日志
     * @param enableLog
     */
    void logEnable(boolean enableLog);

}
