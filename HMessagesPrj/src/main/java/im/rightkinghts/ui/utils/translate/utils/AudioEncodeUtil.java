package im.rightkinghts.ui.utils.translate.utils;


import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

import im.rightkinghts.ui.utils.translate.common.AudioEditConstant;

/**
 * 音频格式转换
 */
public class AudioEncodeUtil {

    /**
     * wav转pcm
     */
    public static void convertWav2Pcm(String inWaveFilePath, String outPcmFilePath) {

        FileInputStream in = null;
        FileOutputStream out = null;
        byte[] data = new byte[1024];

        try {

            in = new FileInputStream(inWaveFilePath);
            out = new FileOutputStream(outPcmFilePath);

            byte[] header = new byte[44];
            in.read(header);

            int length = 0;
            while ((length = in.read(data)) > 0) {
                out.write(data, 0, length);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * pcm转wav
     */
    public static void convertPcm2Wav(String inPcmFilePath, String outWavFilePath) {
        convertPcm2Wav(inPcmFilePath, outWavFilePath, AudioEditConstant.ExportSampleRate,
                AudioEditConstant.ExportChannelNumber, 16);
    }


    /**
     * PCM文件转WAV文件
     *
     * @param inPcmFilePath  输入PCM文件路径
     * @param outWavFilePath 输出WAV文件路径
     * @param sampleRate     采样率，例如44100
     * @param channels       声道数 单声道：1或双声道：2
     * @param bitNum         采样位数，8或16
     */
    public static void convertPcm2Wav(String inPcmFilePath, String outWavFilePath, int sampleRate,
                                      int channels, int bitNum) {

        FileInputStream in = null;
        FileOutputStream out = null;
        byte[] data = new byte[1024];

        try {

            in = new FileInputStream(inPcmFilePath);
            out = new FileOutputStream(outWavFilePath);

            //PCM文件大小
            long totalAudioLen = in.getChannel().size();

            writeWaveFileHeader(out, totalAudioLen, sampleRate, channels, bitNum);

            int length = 0;
            while ((length = in.read(data)) > 0) {
                out.write(data, 0, length);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 输出WAV文件
     *
     * @param out           WAV输出文件流
     * @param totalAudioLen 整个音频PCM数据大小
     * @param sampleRate    采样率
     * @param channels      声道数
     * @param bitNum        采样位数
     * @throws IOException
     */
    private static void writeWaveFileHeader(FileOutputStream out, long totalAudioLen,
                                            int sampleRate, int channels, int bitNum) throws IOException {
        byte[] header = getWaveHeader(totalAudioLen, sampleRate, channels, bitNum);
        out.write(header, 0, 44);
    }

    /**
     * 获取Wav header 字节数据
     *
     * @param totalAudioLen 整个音频PCM数据大小
     * @param sampleRate    采样率
     * @param channels      声道数
     * @param bitNum        采样位数
     * @throws IOException
     */
    public static byte[] getWaveHeader(long totalAudioLen, int sampleRate, int channels, int bitNum) throws IOException {

        //总大小，由于不包括RIFF和WAV，所以是44 - 8 = 36，在加上PCM文件大小
        long totalDataLen = totalAudioLen + 36;
        //采样字节byte率
        long byteRate = sampleRate * channels * bitNum / 8;

        byte[] header = new byte[44];
        header[0] = 'R'; // RIFF
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';
        header[4] = (byte) (totalDataLen & 0xff);//数据大小
        header[5] = (byte) ((totalDataLen >> 8) & 0xff);
        header[6] = (byte) ((totalDataLen >> 16) & 0xff);
        header[7] = (byte) ((totalDataLen >> 24) & 0xff);
        header[8] = 'W';//WAVE
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';
        //FMT Chunk
        header[12] = 'f'; // 'fmt '
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' ';//过渡字节
        //数据大小
        header[16] = 16; // 4 bytes: size of 'fmt ' chunk
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;
        //编码方式 10H为PCM编码格式
        header[20] = 1; // format = 1
        header[21] = 0;
        //通道数
        header[22] = (byte) channels;
        header[23] = 0;
        //采样率，每个通道的播放速度
        header[24] = (byte) (sampleRate & 0xff);
        header[25] = (byte) ((sampleRate >> 8) & 0xff);
        header[26] = (byte) ((sampleRate >> 16) & 0xff);
        header[27] = (byte) ((sampleRate >> 24) & 0xff);
        //音频数据传送速率,采样率*通道数*采样深度/8
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);
        // 确定系统一次要处理多少个这样字节的数据，确定缓冲区，通道数*采样位数
        header[32] = (byte) (channels * 16 / 8);
        header[33] = 0;
        //每个样本的数据位数
        header[34] = 16;
        header[35] = 0;
        //Data chunk
        header[36] = 'd';//data
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';
        header[40] = (byte) (totalAudioLen & 0xff);
        header[41] = (byte) ((totalAudioLen >> 8) & 0xff);
        header[42] = (byte) ((totalAudioLen >> 16) & 0xff);
        header[43] = (byte) ((totalAudioLen >> 24) & 0xff);

        return header;
    }


    /**
     * PCM文件转ACC文件
     *
     * @param inPcmFilePath  输入PCM文件路径
     * @param outWavFilePath 输出Acc文件路径
     * @param sampleRate     采样率，例如44100
     * @param channels       声道数 单声道：1或双声道：2
     * @param bitNum         采样位数，8或16
     */
    public static void convertPcm2Acc(String inPcmFilePath, String outWavFilePath, int sampleRate,
                                      int channels, int bitNum) {
        MediaCodec mediaCodec = null;
        //解码后保存文件
        ByteBuffer[] inputBuffers = null;
        ByteBuffer[] outputBuffers = null;
        MediaCodec.BufferInfo bufferInfo = null;
        //pts时间基数
        long presentationTimeUs = 0;
        FileOutputStream encFi = null;
        //创建一个输出流用来输出转换的数据
        ByteArrayOutputStream outputStream = null;
        try {
            mediaCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
            // 设置音频采样率，44100是目前的标准，但是某些设备仍然支持22050，16000，11025
            final int kSampleRates[] = {8000, 11025, 16000, 22050, 44100, 48000};
            //比特率 声音中的比特率是指将模拟声音信号转换成数字声音信号后，单位时间内的二进制数据量，是间接衡量音频质量的一个指标
            final int kBitRates[] = {64000, 96000, 128000};
            //初始化   此格式使用的音频编码技术、音频采样率、使用此格式的音频信道数（单声道为 1，立体声为 2）
            MediaFormat mediaFormat = MediaFormat.createAudioFormat(
                    MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, channels);
            mediaFormat.setString(MediaFormat.KEY_MIME, MediaFormat.MIMETYPE_AUDIO_AAC);
            mediaFormat.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
            //比特率 声音中的比特率是指将模拟声音信号转换成数字声音信号后，单位时间内的二进制数据量，是间接衡量音频质量的一个指标
            mediaFormat.setInteger(MediaFormat.KEY_BIT_RATE, kBitRates[1]);
            //传入的数据大小
            mediaFormat.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 4096);// It will
            //设置相关参数
            mediaCodec.configure(mediaFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            //开始
            mediaCodec.start();
            inputBuffers = mediaCodec.getInputBuffers();
            outputBuffers = mediaCodec.getOutputBuffers();
            bufferInfo = new MediaCodec.BufferInfo();
            //设置输出路径
            File file = new File(outWavFilePath);
            encFi = new FileOutputStream(file);
            outputStream = new ByteArrayOutputStream();
        } catch (IOException e) {
            e.printStackTrace();
        }

        int size = 4096;
        byte[] inBuffer = new byte[size];
        File inFile = new File(inPcmFilePath);
        FileInputStream in = null;
        int len = 0;
        try {
            in = new FileInputStream(inFile);
            // 开始编码 offset 偏移量 len 数据大小
            while ((len = in.read(inBuffer, 0, 2048)) > 0) {
                int inputBufferIndex = mediaCodec.dequeueInputBuffer(-1);//其中需要注意的有dequeueInputBuffer（-1），参数表示需要得到的毫秒数，-1表示一直等，0表示不需要等，传0的话程序不会等待，但是有可能会丢帧。
                if (inputBufferIndex >= 0) {
                    ByteBuffer inputBuffer = inputBuffers[inputBufferIndex];
                    inputBuffer.clear();
                    inputBuffer.put(inBuffer);
                    inputBuffer.limit(inBuffer.length);
                    //计算pts
                    long pts = computePresentationTime(presentationTimeUs);
                    mediaCodec.queueInputBuffer(inputBufferIndex, 1024, len, pts, 0);
                    presentationTimeUs += 1;
                }
                int outputBufferIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0);
                while (outputBufferIndex >= 0) {
                    int outBitsSize = bufferInfo.size;
                    int outPacketSize = outBitsSize + 7; // 7 is ADTS size
                    ByteBuffer outputBuffer = outputBuffers[outputBufferIndex];
                    outputBuffer.position(bufferInfo.offset);
                    outputBuffer.limit(bufferInfo.offset + outBitsSize);
                    //添加ADTS头
                    byte[] outData = new byte[outPacketSize];
                    addADTStoPacket(outData, outPacketSize);
                    outputBuffer.get(outData, 7, outBitsSize);
                    outputBuffer.position(bufferInfo.offset);
                    //写到输出流里
                    outputStream.write(outData);
                    // Log.e("AudioEncoder", outData.length + " bytes written");
                    mediaCodec.releaseOutputBuffer(outputBufferIndex, false);
                    outputBufferIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0);
                }
                //输出流的数据转成byte[]
                byte[] out = outputStream.toByteArray();
                encFi.write(out);
                //写完以后重置输出流，否则数据会重复
                outputStream.flush();
                outputStream.reset();
            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        //关闭释放资源
        try {
            mediaCodec.stop();
            mediaCodec.release();
            outputStream.flush();
            outputStream.close();
            encFi.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    /**
     * 给编码出的aac裸流添加adts头字段
     *
     * @param packet    要空出前7个字节，否则会搞乱数据
     * @param packetLen
     */
    private static void addADTStoPacket(byte[] packet, int packetLen) {
        int profile = 2;  //AAC LC
        int freqIdx = 4;  //44.1KHz
        int chanCfg = 2;  //CPE
        packet[0] = (byte) 0xFF;
        packet[1] = (byte) 0xF9;
        packet[2] = (byte) (((profile - 1) << 6) + (freqIdx << 2) + (chanCfg >> 2));
        packet[3] = (byte) (((chanCfg & 3) << 6) + (packetLen >> 11));
        packet[4] = (byte) ((packetLen & 0x7FF) >> 3);
        packet[5] = (byte) (((packetLen & 7) << 5) + 0x1F);
        packet[6] = (byte) 0xFC;
    }


    //计算PTS，实际上这个pts对应音频来说作用并不大，设置成0也是没有问题的
    private static long computePresentationTime(long frameIndex) {
        return frameIndex * 90000 * 1024 / 44100;
    }

}
