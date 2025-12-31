package im.rightkinghts.ui.hui.visualcall;


import android.text.TextUtils;

import com.socks.library.KLog;

import java.util.ArrayList;

import im.rightkinghts.messenger.AccountInstance;
import im.rightkinghts.messenger.AndroidUtilities;
import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.tgnet.TLObject;
import im.rightkinghts.tgnet.TLRPC;
import im.rightkinghts.tgnet.TLRPCCall;

public class AVideoCallInterface {

    /**
     * 发起音视频通话请求
     */
    public static void StartAVideoCall(boolean blnVideo, ArrayList<TLRPC.InputPeer> userId, TLRPC.InputPeer channelId, AVideoRequestCallBack callBack){
        TLRPCCall.TL_MeetRequestCall req = new TLRPCCall.TL_MeetRequestCall();
        if(channelId != null)
            req.flags = 7;
        else
            req.flags = 3;
        req.video = blnVideo;   //是否为视频通话
        req.channel_id = channelId;
        req.userIdList = userId;
        req.random_id = AccountInstance.getInstance(UserConfig.selectedAccount).getSendMessagesHelper().getNextRandomId();
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if(response != null) {
                TLRPC.Updates updates = (TLRPC.Updates) response;
                TLRPCCall.TL_UpdateMeetCallWaiting res = (TLRPCCall.TL_UpdateMeetCallWaiting) updates.updates.get(0);
                if (error != null) {
                    //返回有错误
                    if (callBack != null)
                        callBack.onError(error);
                } else {
                    //处理返回的json数据
                    String strJson = res.data.data;
                    if (callBack != null)
                        callBack.onSuccess(res);
                }
            }else{
                if (callBack != null)
                    callBack.onError(error);
            }
        }));
    }

    /**
     * 接受音视频通话请求
     */
    public static void AcceptAVideoCall(String strID, AVideoRequestCallBack callBack){
        if (TextUtils.isEmpty(strID)) {
            return;
        }
        FileLog.d("AcceptAVideoCall" + strID);
        TLRPCCall.TL_MeetAcceptCall req = new TLRPCCall.TL_MeetAcceptCall();
        req.peer = new TLRPCCall.TL_InputMeetCall();
        req.peer.id = strID;
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if(error != null){
                FileLog.d("AcceptAVideoCall res" + "111111");
                if(callBack != null){
                    callBack.onError(error);
                }
            }
        }));
    }

    /**
     * 拒绝接听音视频通话
     * @param strID
     * @param iDur
     * @param blnVideo
     */
    public static void DiscardAVideoCall(String strID, int iDur, boolean blnVideo){
        TLRPCCall.TL_MeetDiscardCall req = new TLRPCCall.TL_MeetDiscardCall();
        req.peer = new TLRPCCall.TL_InputMeetCall();
        req.peer.id = strID;
        req.duration = iDur;
        req.flags = 0;
        req.video = blnVideo;
        req.reason = new TLRPC.TL_phoneCallDiscardReasonHangup();
        KLog.d("aaaa 开始发挂断消息");
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> {
            if(error != null){
                KLog.d("aaaa 发挂断消息异常");
            }
        });
    }

    /**
     * 通话发起端A接到B回复结果后发出的确认请求
     * @param strID
     * @param lFinger
     */
    public static void ConfirmCall(String strID, long lFinger, AVideoRequestCallBack callBack){
        TLRPCCall.TL_MeetConfirmCall req = new TLRPCCall.TL_MeetConfirmCall();
        req.peer = new TLRPCCall.TL_InputMeetCall();
        req.peer.id = strID;
        req.key_fingerprint = lFinger;
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if(response != null) {
                TLRPC.Updates updates = (TLRPC.Updates) response;
                if (error != null) {
                    //返回有错误
                    if (callBack != null)
                        callBack.onError(error);
                } else {
                    if (callBack != null)
                        callBack.onSuccess(updates.updates.get(0));
                }
            }else{
                if (callBack != null)
                    callBack.onError(error);
            }
        }));
    }

    /**
     * 通知服务器通话接收端B正在视频中
     * @param strID
     */
    public static void IsBusyingNow(String strID){
        KLog.d("----------收到音视频2888");
        TLRPCCall.TL_MeetReceivedCall req = new TLRPCCall.TL_MeetReceivedCall();
        req.peer = new TLRPCCall.TL_InputMeetCall();
        req.peer.id = strID;
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if(error != null){
                FileLog.d("IsBusyingNow res" + "111111");
            }
        }));
    }

    /**
     * 每隔25秒发一个心跳包
     * @param strID
     */
    public static void sendJumpPacket(String strID, AVideoRequestCallBack callBack){
        KLog.d("+++++++ sendJumpPacket = " + strID);
        TLRPCCall.TL_MeetKeepCallV1 req = new TLRPCCall.TL_MeetKeepCallV1();
        req.peer = new TLRPCCall.TL_InputMeetCall();
        req.peer.id = strID;
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if(error != null){
                KLog.d("------keepcall error = " + error.text);
            }else{
                if(response != null) {
                    TLRPCCall.TL_MeetModel meetModel = (TLRPCCall.TL_MeetModel) response;
                    if (callBack != null)
                        callBack.onSuccess(meetModel);
                }
            }
        }));
    }

    /**
     * 获取音视频通话历史记录
     * @param uid
     * @param blnVideo
     * @param offset_id
     * @param offset_date
     * @param add_offset
     * @param limit
     * @param max_id
     * @param min_id
     * @param hash
     */
    public static void GetCallHistory(TLRPC.InputPeer uid, boolean blnVideo, int offset_id, int offset_date, int add_offset, int limit, int max_id, int min_id, int hash, AVideoRequestCallBack callBack){
        TLRPCCall.TL_MeetGetCallHistory req = new TLRPCCall.TL_MeetGetCallHistory();
        req.peer = uid;
        req.flags = 1;
        req.video = blnVideo;
        req.offset_id = offset_id;
        req.offset_date = offset_date;
        req.add_offset = add_offset;
        req.limit = limit;
        req.max_id = max_id;
        req.min_id = min_id;
        req.hash = hash;
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            TLRPCCall.TL_UpdateMeetCallHistory res = (TLRPCCall.TL_UpdateMeetCallHistory) response;
            if (error != null) {
                //返回有错误
                if(callBack != null)
                    callBack.onError(error);
            } else {
                //处理返回的json数据
                String strJson = res.data.data;
                if(callBack != null)
                    callBack.onSuccess(response);
            }
        }));
    }

    /**
     * 切换到语音通话
     * @param strID
     * @param blnVideo
     */
    public static void ChangeToVoiceCall(String strID, boolean blnVideo){
        TLRPCCall.TL_MeetChangeCall req = new TLRPCCall.TL_MeetChangeCall();
        req.peer = new TLRPCCall.TL_InputMeetCall();
        req.peer.id = strID;
        req.flags = 0;
        req.video = blnVideo;
        AccountInstance.getInstance(UserConfig.selectedAccount).getConnectionsManager().sendRequest(req, (response, error) -> {
            if(error != null){

            }
        });
    }

    public interface AVideoRequestCallBack{
        void onError(TLRPC.TL_error error);
        void onSuccess(TLObject object);
    }
}
