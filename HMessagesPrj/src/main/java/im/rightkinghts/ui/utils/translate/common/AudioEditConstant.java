package im.rightkinghts.ui.utils.translate.common;


import android.media.AudioFormat;


/**
 * 音频常量
 */
public class AudioEditConstant {
    public static final int ExportChannelNumber = AudioFormat.CHANNEL_IN_DEFAULT;  // 输出声道为单声道
    public static final int ExportByteNumber = AudioFormat.ENCODING_PCM_16BIT; //输出采样精度字节数
    public static final int ExportSampleRate = 16000; //输出采样率：16000
    public static final int OneSecond = 1000;
    public static final int NormalMaxProgress = 100;
    public static boolean isBigEnding = false;
    public static String SUFFIX_WAV = ".wav";
    public static String SUFFIX_PCM = ".pcm";
    public static String SUFFIX_AAC = ".aac";
}