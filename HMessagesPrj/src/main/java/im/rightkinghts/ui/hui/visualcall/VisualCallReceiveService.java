package im.rightkinghts.ui.hui.visualcall;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.socks.library.KLog;

import java.util.ArrayList;
import java.util.Random;

import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.ApplicationLoader;
import im.rightkinghts.messenger.LocaleController;
import im.rightkinghts.messenger.NotificationCenter;
import im.rightkinghts.messenger.R;
import im.rightkinghts.tgnet.TLRPCCall;
import im.rightkinghts.ui.LaunchActivity;
import im.rightkinghts.ui.hui.friendscircle_v1.helper.DatabaseInstance;

import static android.app.Notification.FLAG_NO_CLEAR;
import static android.app.Notification.FLAG_ONGOING_EVENT;

public class VisualCallReceiveService extends Service implements NotificationCenter.NotificationCenterDelegate{
    private String ID = "0x110066";
    private String strId;
    private Runnable runnable = RingUtils::stopSoundPoolRing;
    private Handler handler = new Handler();
    private long mlLastReqTime;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        //音视频通话接收端收到服务器推送过来的通话请求消息

        //查询是否是已经处理过的请求
        RingUtils.stopMediaPlayerRing();
        VisualCallRequestBean bean = DatabaseInstance.queryVisualCallById(intent.getStringExtra("id"));
        if(bean == null) {   //新的请求
            KLog.d("----------收到音视频请求 type = " + intent.getStringExtra("id") + " " + (System.currentTimeMillis() - mlLastReqTime));
            handler.removeCallbacks(runnable);
            if(System.currentTimeMillis() - mlLastReqTime > 2000) {
                mlLastReqTime = System.currentTimeMillis();
                if (ApplicationLoader.mbytAVideoCallBusy == 0) {  //非通话中状态
                    if (!AndroidUtilities.isAppOnForeground(this)) {
                        //如果应用在后台 响铃并提示
                        if(DatabaseInstance.getVisualCallCount() < 1) {   //如果数据库未处理数量为0则新增，只要有一条那么即通知对方忙碌中
                            RingUtils.playRingBySoundPool(this);
                            strId = intent.getStringExtra("id");

                            VisualCallRequestParaBean paraBean = new VisualCallRequestParaBean();
                            paraBean.setStrId(intent.getStringExtra("id"));
                            paraBean.setVideo(intent.getBooleanExtra("video", false));
                            paraBean.setAdmin_id(intent.getIntExtra("admin_id", 0));
                            paraBean.setApp_id(intent.getStringExtra("app_id"));
                            paraBean.setToken(intent.getStringExtra("token"));
                            String strGslb = "";
                            ArrayList<String> arrayList = intent.getStringArrayListExtra("gslb");
                            for (int i = 0; i < arrayList.size(); i++) {
                                if (strGslb.equals(""))
                                    strGslb = arrayList.get(i);
                                else
                                    strGslb = strGslb + "," + arrayList.get(i);
                            }
                            paraBean.setGslb(strGslb);
                            paraBean.setJson(intent.getStringExtra("json"));
                            DatabaseInstance.saveVisualCallPara(paraBean);
                            handler.postDelayed(runnable, 35000);
                        }else{
                            AVideoCallInterface.IsBusyingNow(intent.getStringExtra("id"));  //通知服务器正在通话中
                        }
                    } else {
                        //如果在前台，直接弹出界面
                        if(DatabaseInstance.getVisualCallCount() < 1) {
                            boolean blnVideo = intent.getBooleanExtra("video", false);
                            Intent actIntent = new Intent(this, VisualCallReceiveActivity.class);
                            actIntent.putExtra("video", blnVideo);
                            actIntent.putExtra("id", intent.getStringExtra("id"));
                            actIntent.putExtra("admin_id", intent.getIntExtra("admin_id", 0));
                            actIntent.putExtra("app_id", intent.getStringExtra("app_id"));
                            actIntent.putExtra("token", intent.getStringExtra("token"));
                            actIntent.putStringArrayListExtra("gslb", intent.getStringArrayListExtra("gslb"));
                            actIntent.putExtra("json", intent.getStringExtra("json"));
                            actIntent.putExtra("from", 0);
                            actIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(actIntent);
                            new Handler().postDelayed(() -> {
                                if (ApplicationLoader.mbytAVideoCallBusy == 0) {
                                    AVideoCallInterface.IsBusyingNow(intent.getStringExtra("id"));
                                }
                            }, 3000);
                        }else {
                            AVideoCallInterface.IsBusyingNow(intent.getStringExtra("id"));  //通知服务器正在通话中
                        }
                        //WaitForCallReceiveActivity(actIntent);
                    }
                    //保存已经处理过的请求
                    VisualCallRequestBean bean1 = new VisualCallRequestBean();
                    bean1.setStrId(intent.getStringExtra("id"));
                    bean1.setTimestamp(System.currentTimeMillis());
                    DatabaseInstance.saveVisualCallRequest(bean1);
                } else {
                    AVideoCallInterface.IsBusyingNow(intent.getStringExtra("id"));  //通知服务器正在通话中
                }
            }else {
                AVideoCallInterface.IsBusyingNow(intent.getStringExtra("id"));  //通知服务器正在通话中
            }
            //mlLastReqTime = System.currentTimeMillis();
        }

        //return super.onStartCommand(intent, flags, startId);
        return START_NOT_STICKY;
    }

    private void WaitForCallReceiveActivity(Intent intent){
        new Thread(() -> {
            int iCount = 0;
            while (ApplicationLoader.mbytAVideoCallBusy == 0) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                iCount++;
                if(iCount > 8 || ApplicationLoader.mbytAVideoCallBusy == 1)
                    break;
            }
            AndroidUtilities.runOnUIThread(() -> {
                RingUtils.playRingBySoundPool(VisualCallReceiveService.this);
                if(ApplicationLoader.mbytAVideoCallBusy == 0){
                    startActivity(intent);
                }
            });
        }).start();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForeground(101, createCompatibleNotification(this));
        }else {
            //startForeground(101, createMainNotification(this));
        }
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.reecivedAVideoDiscarded);

    }

    /**
     * @param context
     * @return
     * 兼容高版本o以上
     */
    @RequiresApi(api = Build.VERSION_CODES.O)
    public Notification createCompatibleNotification(Context context) {
        Random ra =new Random();
        int iRand = ra.nextInt(100000)+100;
        ID = "0x" + iRand;
        NotificationChannel chan = new NotificationChannel("to-do-it", context.getResources().getString(R.string.app_name), NotificationManager.IMPORTANCE_DEFAULT);
        chan.enableLights(false);
        chan.enableVibration(false);
        chan.setVibrationPattern(new long[]{0});
        chan.setSound(null, null);

        NotificationManager service = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if(service != null)
            service.createNotificationChannel(chan);
        Intent intentChart = new Intent(this, LaunchActivity.class);

        //intentChart.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 1, intentChart, PendingIntent.FLAG_UPDATE_CURRENT);
        return new NotificationCompat.Builder(context, ID)
                .setContentTitle(LocaleController.getString("visual_call_doing", R.string.visual_call_doing))
                .setContentText(LocaleController.getString("visual_call_doing_now", R.string.visual_call_doing_now))
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent)
                .setOngoing(false)
                .setWhen(System.currentTimeMillis())
                .setSound(null)
                .setChannelId("to-do-it")
                .setPriority(Notification.PRIORITY_MIN).build();
    }

    /**
     * @param context
     * @return
     * 兼容低版本
     */
    public Notification createMainNotification(Context context) {
        Intent intentChart = new Intent(this, VisualCallReceiveActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intentChart, 0);
        Notification.Builder builder = new Notification.Builder(this.getApplicationContext());
        builder.setContentIntent(pendingIntent)
                .setLargeIcon(BitmapFactory.decodeResource(this.getResources(), R.mipmap.ic_launcher))
                .setContentTitle(LocaleController.getString("visual_call_doing", R.string.visual_call_doing))
                .setContentText(LocaleController.getString("visual_call_doing_now", R.string.visual_call_doing_now))
                .setSmallIcon(R.mipmap.ic_launcher)
                .setWhen(System.currentTimeMillis())
                .setDefaults(Notification.DEFAULT_VIBRATE)
                .setPriority(Notification.PRIORITY_HIGH);
        Notification notification = builder.build();
        notification.defaults = Notification.DEFAULT_SOUND;
        notification.flags |= Notification.FLAG_AUTO_CANCEL;
        notification.flags |= FLAG_ONGOING_EVENT;
        notification.flags |= FLAG_NO_CLEAR;
        return notification;
    }

    @Override
    public void onDestroy() {
        stopForeground(true);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.reecivedAVideoDiscarded);
        super.onDestroy();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if(!AndroidUtilities.isAppOnForeground(this)){
            if(id == NotificationCenter.reecivedAVideoDiscarded){
                TLRPCCall.TL_UpdateMeetCallDiscarded discarded = (TLRPCCall.TL_UpdateMeetCallDiscarded)args[0];
                if(discarded != null && discarded.id.equals(strId)){
                    Toast.makeText(this, LocaleController.getString("visual_call_other_side_cancel", R.string.visual_call_other_side_cancel), Toast.LENGTH_LONG).show();
                    DatabaseInstance.deleteVisualCallRequest();
                    RingUtils.stopSoundPoolRing();
                }
            }
        }
    }
}
