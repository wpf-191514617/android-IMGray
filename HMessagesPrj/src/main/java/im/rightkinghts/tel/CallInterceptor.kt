package im.rightkinghts.tel

import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Parcelable
import android.telecom.Call
import android.telecom.Call.Details
import android.telecom.CallScreeningService
import android.telecom.InCallService
import android.telecom.TelecomManager
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import com.android.internal.telephony.ITelephonyManager
import com.google.android.exoplayer2.util.Log



/**
 * 删除通话记录
 */
private fun deleteIncomingCallLog(context: Context, incomingNumber: String) {
//    Log.e("delIncCaLog", msg = "RIGNING")
    if (ActivityCompat.checkSelfPermission(
            context,
            android.Manifest.permission.WRITE_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        val uri = Uri.parse("content://call_log/calls")
        context.contentResolver.registerContentObserver(
            uri,
            true,
            object : ContentObserver(Handler()) {
                override fun onChange(selfChange: Boolean) {
                    super.onChange(selfChange)
                    val deletedCallLogSuccess =
                        context.contentResolver.delete(
                            uri,
                            "number=?",
                            arrayOf(incomingNumber)
                        ) > 0
//                    logd(
//                        this.javaClass, "onChange",
//                        "delCalLogSucc=$deletedCallLogSuccess"
//                    )
                    // 注销内容观察者
                    context.contentResolver.unregisterContentObserver(this)
                }
            }
        )
    } else {
//        logd("delIncCaLog", msg = "Not have WRITE_CALL_LOG permission.")
    }
}


/**
 * If not have permission, will throw java.lang.SecurityException: Not allowed to change Do Not Disturb state
 */
@RequiresPermission(android.Manifest.permission.ACCESS_NOTIFICATION_POLICY)
private fun turnSilent(context: Context) {
//    logd("turnSilent", msg = "context: $context")
    try {
        val audioManager = context.getSystemService(Service.AUDIO_SERVICE) as AudioManager
        val index = audioManager.getStreamVolume(AudioManager.STREAM_RING)
//        logd("turnSlience", msg = "index: $index")
        audioManager.setStreamVolume(
            AudioManager.STREAM_RING,
            0,
            AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE
        )
        val notiManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        //If want set the RingerMode is silent, need this permission
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !notiManager.isNotificationPolicyAccessGranted) {
//            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
//            return
//        }
//        audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
    } catch (e: Exception) {
//        loge("turnSlience", "error", e.toString())
    }
}


@RequiresApi(Build.VERSION_CODES.M)
private fun getIncomingNumberByDetails(details: Details): String? {
    var incomingNumber: String? = details.handle.schemeSpecificPart
    if (incomingNumber == null) {
        try {
            val par: Parcelable? =
                details.intentExtras.getParcelable(TelecomManager.EXTRA_INCOMING_CALL_ADDRESS)
            par?.let {
                val uri = par as Uri
                incomingNumber = Uri.decode(uri.schemeSpecificPart)
            }
        } catch (e: Exception) {
//            loge("getIncomingNumberByDetails", "error", "$e")
        }
    }
    return incomingNumber
}


/**
 * This class to keep the ApiBelow29CallService is alive
 * @since api=28(9.0)，如何app被杀掉，很有可能收不到
 */
open class IncomingCallReceiver : BroadcastReceiver() {
    @SuppressLint("UnsafeProtectedBroadcastReceiver")
    override fun onReceive(context: Context?, intent: Intent?) {
        intent?.let {
            context?.let { c ->
                val state = it.getStringExtra("state")
                var incomingNumber: String? = null
                if (TelephonyManager.EXTRA_STATE_RINGING == state) {
                    incomingNumber =
                        intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
                }
//                logd(javaClass, "onReceive", "state=$state, incomingNumber=$incomingNumber")
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
                    incomingNumber?.let {
                        val service = Intent(c, CallApiBelow26And28Service::class.java)
                        service.putExtra("callState", state)
                        service.putExtra("incomingNumber", it)
                        c.startService(service)
                    }
                }
            }
        }
    }
}


/******************************************************************************************************
 ****************************************** API = 26,27 or API >= 29 **********************************
 ******************************************************************************************************/
open class CallApiAbove29Dialer : Activity()

/**
 * If user granted permission, this class launch by system, no need launch it by yourself
 */
@RequiresApi(Build.VERSION_CODES.N)
open class CallApiAbove29ScreeningService : CallScreeningService() {

    private var details: Details? = null

    override fun onCreate() {
        super.onCreate()
//        logd(javaClass, "onCreate")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val callState = intent?.getStringExtra("callState")
        if (callState == TelephonyManager.EXTRA_STATE_RINGING) {
            val incomingNumber = intent?.getStringExtra("incomingNumber")
//            logd(javaClass, "onStartCommand", "incomingNumber= $incomingNumber")
            incomingNumber?.let {
                details?.let { a -> matchRule(a) }
                deleteIncomingCallLog(this@CallApiAbove29ScreeningService, it)
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun matchRule(details: Details) {
        val incomingNumber = getIncomingNumberByDetails(details)
//        logd(javaClass, "matchRule", "incomingNumber: $incomingNumber, details: $details")
        incomingNumber?.let {
            turnSilent(this)
            hangUpCall(details)
            deleteIncomingCallLog(this, it)
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    @SuppressLint("MissingPermission")
    private fun hangUpCall(details: Details) {
        try {
            val builder = CallResponse.Builder()
            builder.setDisallowCall(true)
            builder.setRejectCall(true)
            builder.setSkipCallLog(true)
            builder.setSkipNotification(true)
            respondToCall(details, builder.build())
        }catch (e:Exception){
            e.printStackTrace()
        }

    }

    @RequiresApi(Build.VERSION_CODES.N)
    @SuppressLint("MissingPermission")
    override fun onScreenCall(callDetails: Details) {
//        logd(
//            javaClass,
//            "onScreenCall",
//            "callPhoneNumber=${callDetails.handle}, callDetails=$callDetails"
//        )
        details = callDetails
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (callDetails.callDirection == Details.DIRECTION_INCOMING) {
                matchRule(callDetails)
            }
        } else {
            matchRule(callDetails)
        }
    }
}


/******************************************************************************************************
 ****************************************** API < 26 or API = 28 **************************************
 ******************************************************************************************************/

/**
 * This class need permissions of
 * {@link android.Manifest.permission.READ_CALL_LOG} and {@link android.Manifest.permission.WRITE_CALL_LOG}
 */
@Suppress("OVERRIDE_DEPRECATION")
open class CallApiBelow26And28Service : Service() {

    override fun onCreate() {
        super.onCreate()
//        logd(javaClass, "onCreate")
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val callState = intent?.getStringExtra("callState")
        if (callState == TelephonyManager.EXTRA_STATE_RINGING) {
            val incomingNumber = intent?.getStringExtra("incomingNumber")
//            logd(javaClass, "onStartCommand", "incomingNumber= $incomingNumber")
            incomingNumber?.let {
                matchRule(it)
                deleteIncomingCallLog(this@CallApiBelow26And28Service, it)
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun matchRule(incomingNumber: String) {
//         TODO: match rule incoming call number here, do your action, hangUp or others
//        logd(javaClass, "matchRule", "incomingNumber= $incomingNumber")
        hangUpCall()
    }

    /**
     * 挂断电话
     * SDK 26(8.0), 27(8.1) 调用 iTelephony.endCall() 系统会抛出：
     * error=java.lang.SecurityException: MODIFY_PHONE_STATE permission required.
     * 此为系统应用权限
     */
    @SuppressLint("DiscouragedPrivateApi", "PrivateApi", "MissingPermission")
    private fun hangUpCall() {
//        logd(javaClass, "hangUpCall")
        try {
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
                val telecomManager =
                    this.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
                telecomManager.endCall()
            } else {
                val loadClass = classLoader.loadClass("android.os.ServiceManager")
                val method = loadClass.getDeclaredMethod("getService", String::class.java)
                val invoke = method.invoke(null, TELEPHONY_SERVICE) as IBinder
                val iTelephony = ITelephonyManager.Stub.asInterface(invoke)
                iTelephony.endCall()
            }
        } catch (e: Exception) {
//            loge(javaClass, "hangUpCall", "error=$e")
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
//        logd(javaClass, "onDestroy")
    }


}