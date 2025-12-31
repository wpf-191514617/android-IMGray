package im.rightkinghts.ui.hui.visualcall;

import android.content.Context;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Handler;
import android.os.Vibrator;

import com.socks.library.KLog;

import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.R;

import static android.content.Context.VIBRATOR_SERVICE;
import static android.media.AudioManager.FLAG_PLAY_SOUND;

public class RingUtils {
    private static SoundPool soundPool;
    private static int spConnectingId;
    private static MediaPlayer ringtonePlayer;
    private static Vibrator vibrator;
    private static byte bytSoundPlaying = 0;

    /**
     * 开始响铃
     * @param context
     */
    public static void playRingBySoundPool(Context context){
        if(getSystemRingMode(context) == AudioManager.RINGER_MODE_NORMAL && soundPool == null) {
            //registerVolumeChangeReceiver(context);
            mbytLast = -1;
            bytSoundPlaying = 1;
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if(audioManager != null) {
                //媒体最大音量值
                int iMaxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                //当前媒体音量
                int iCurrVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                //如果当前媒体音量小于最大音量的一半加一则设置媒体音量值为最大音量的一半加一
                if(iCurrVolume < iMaxVolume / 2 + 1)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, iMaxVolume / 2 + 1, FLAG_PLAY_SOUND);
            }

            soundPool = new SoundPool(3, AudioManager.STREAM_MUSIC, 0);
            spConnectingId = soundPool.load(context, R.raw.visual_call_receive, 1);
            soundPool.setOnLoadCompleteListener((soundPool, sampleId, status) -> soundPool.play(spConnectingId, 1, 1, 1, -1, 1));
            //playVibrator(context);
        }
    }

    public static void playRingByMediaPlayer(Context context){
        if(getSystemRingMode(context) == AudioManager.RINGER_MODE_NORMAL && ringtonePlayer == null && bytSoundPlaying == 0) {
            ringtonePlayer = new MediaPlayer();
            ringtonePlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    ringtonePlayer.start();
                }
            });
            ringtonePlayer.setLooping(true);
            ringtonePlayer.setAudioStreamType(AudioManager.STREAM_RING);
            try {
                ringtonePlayer.setDataSource(context, Uri.parse("android.resource://" + context.getPackageName() + "/" + R.raw.visual_call_receive));
                ringtonePlayer.prepareAsync();
            } catch (Exception e) {
                FileLog.e(e);
                if (ringtonePlayer != null) {
                    ringtonePlayer.release();
                    ringtonePlayer = null;
                }
            }
            playVibrator(context);
        }
    }

    private static void playVibrator(Context context){
        if(vibrator == null)
            vibrator=(Vibrator) context.getSystemService(VIBRATOR_SERVICE);
        long duration=700;
        duration*=2;
        if (vibrator != null) {
            vibrator.vibrate(new long[]{0, duration, 1000}, 0);
        }
    }


    public static void stopPlayVibrator(){
        if (vibrator != null) {
            vibrator.cancel();
            vibrator = null;
        }
    }

    public static void stopMediaPlayerRing(){
        if (ringtonePlayer != null) {
            ringtonePlayer.stop();
            ringtonePlayer.release();
            ringtonePlayer = null;
        }
        if (vibrator != null) {
            vibrator.cancel();
            vibrator = null;
        }
    }

    /**
     * 停止响铃
     */
    public static void stopSoundPoolRing(){
        if (spConnectingId != 0 && soundPool != null) {
            soundPool.stop(spConnectingId);
            spConnectingId = 0;
            soundPool.release();
            soundPool = null;
            bytSoundPlaying = 0;
            //unregisterVolumeChangeReceiver();
        }
        if (vibrator != null) {
            vibrator.cancel();
            vibrator = null;
        }
    }

    private static int getSystemRingMode(Context context){
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if(audioManager != null)
            return audioManager.getRingerMode();
        else
            return AudioManager.RINGER_MODE_NORMAL;
    }

    private static SettingsContentObserver mSettingsContentObserver;
    private static byte mbytLast = -1;

    private static void registerVolumeChangeReceiver(Context context) {
        mSettingsContentObserver = new SettingsContentObserver(context, new Handler());
        ApplicationLoader.applicationContext.getContentResolver().registerContentObserver(android.provider.Settings.System.CONTENT_URI, true, mSettingsContentObserver);
    }
    private static void unregisterVolumeChangeReceiver(){
        ApplicationLoader.applicationContext.getContentResolver().unregisterContentObserver(mSettingsContentObserver);
    }
    public static class SettingsContentObserver extends ContentObserver {
        Context context;
        public SettingsContentObserver(Context c, Handler handler) {
            super(handler);
            context = c;
        }
        @Override
        public boolean deliverSelfNotifications() {
            return super.deliverSelfNotifications();
        }
        @Override
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if(audioManager != null) {
                int scale = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) / audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL);
                int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);
                if(mbytLast == currentVolume && currentVolume ==1 && mbytLast < audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL))
                    currentVolume = 0;
                int curentMusic = currentVolume * scale;

                if (curentMusic != audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)) {
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, curentMusic, FLAG_PLAY_SOUND);
                    KLog.d("currVolume:" + curentMusic );
                }
                mbytLast = (byte) audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);
            }
        }
    }

}
