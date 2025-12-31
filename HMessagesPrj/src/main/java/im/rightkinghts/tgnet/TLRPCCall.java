package im.rightkinghts.tgnet;

import java.util.ArrayList;

/**
 * Copyright (C), 2019,
 * <p>
 *
 *
 * version: 1.0
 * create-date:  2019 11/30
 * last-modify-date:  2019 11/30
 * description: 语音通话和视频通话协议
 */
public class TLRPCCall {


    public static class TL_UpdateMeetCallEmpty extends TLObject {
        public static int constructor = 0x4b305f0c;

        public String id;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(id);
        }
    }

    public static class TL_UpdateMeetCall extends TLRPC.Update {
        public static int constructor = 0xe89d7c18;

        public int flags;
        public boolean video;
        public boolean isPc;
        public String id;
        public int date;
        public int admin_id;
        public ArrayList<TLRPC.InputPeer> participant_id = new ArrayList<>();
        public long key_fingerPrint;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 1) : (flags & ~1);
            stream.writeInt32(flags);
            stream.writeString(id);
            stream.writeInt32(date);
            stream.writeInt32(admin_id);
            stream.writeInt32(0x1cb5c415);
            int count = participant_id.size();
            for (int i = 0; i < count; i++) {
                participant_id.get(i).serializeToStream(stream);
            }
            stream.writeInt64(key_fingerPrint);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            video = ((flags & 1) != 0);
            isPc = ((flags & 2) != 0);
            id = stream.readString(exception);
            date = stream.readInt32(exception);
            admin_id = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.InputPeer inputPeer = TLRPC.InputPeer.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (inputPeer == null) {
                    return;
                }
                participant_id.add(inputPeer);
            }
            key_fingerPrint = stream.readInt64(exception);
        }
    }

    //flags:# video:flags.5?true id:string  date:int admin_id:int participant_id:Vector<InputPeer>
    // receive_date:flags.0?int = Update
    public static class TL_UpdateMeetCallWaiting extends TLRPC.Update {
        public static int constructor = 0x96437d95;

        public int flags;
        public boolean video;
        public String id;
        public int date;
        public int admin_id;
        public ArrayList<TLRPC.InputPeer> participant_id = new ArrayList<>();
        public int receive_date;
        public String token;
        public String appid;
        public ArrayList<String> gslb = new ArrayList<>();
        public TLRPC.TL_dataJSON data;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 32) : (flags & ~32);
            stream.writeInt32(flags);
            stream.writeString(id);
            stream.writeInt32(date);
            stream.writeInt32(admin_id);
            stream.writeInt32(0x1cb5c415);
            int count = participant_id.size();
            for (int i = 0; i < count; i++) {
                participant_id.get(i).serializeToStream(stream);
            }
            if ((flags & 1) != 0) {
                stream.writeInt32(receive_date);
            }
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            video = ((flags & 32) != 0);
            id = stream.readString(exception);
            date = stream.readInt32(exception);
            admin_id = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.InputPeer inputPeer = TLRPC.InputPeer.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (inputPeer == null) {
                    return;
                }
                participant_id.add(inputPeer);
            }

            if((flags & 1) != 0)
                receive_date = stream.readInt32(exception);
            if((flags & 2) != 0)
                token = stream.readString(exception);
            if((flags & 4) != 0)
                appid = stream.readString(exception);
            if((flags & 8) != 0)
            {
                int imagic = stream.readInt32(exception);
                if (imagic != 0x1cb5c415) {
                    if (exception) {
                        throw new RuntimeException(String.format("wrong Vector magic, got %x", imagic));
                    }
                    return;
                }
                int icount = stream.readInt32(exception);
                for (int a = 0; a < icount; a++) {
                    String strTmp = stream.readString(exception);
                    if(strTmp == null) {
                        return;
                    }
                    gslb.add(strTmp);
                }
            }
            if((flags & 16) != 0)
                data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);

        }
    }

    //flags:# video:flags.5?true id:string  date:int admin_id:int participant_id:Vector<InputPeer> token:string
    //appid:string gslb:Vector<string> data:DataJSON  = Update
    public static class TL_UpdateMeetCallRequested extends TLRPC.Update {
        public static int constructor = 0x0e635cb4;

        public int flags;
        public boolean video;
        public String id;
        public int date;
        public int admin_id;
        public ArrayList<TLRPC.InputPeer> participant_id = new ArrayList<>();
        public String token;
        public String appid;
        public ArrayList<String> gslb = new ArrayList<>();
        public TLRPC.TL_dataJSON data;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 32) : (flags & ~32);
            stream.writeInt32(flags);
            stream.writeInt32(date);
            stream.writeInt32(admin_id);
            stream.writeInt32(0x1cb5c415);
            int count = participant_id.size();
            for (int i = 0; i < count; i++) {
                participant_id.get(i).serializeToStream(stream);
            }
            stream.writeString(token);
            stream.writeString(appid);
            stream.writeInt32(0x1cb5c415);
            int count2 = gslb.size();
            for (int i = 0; i < count2; i++) {
                stream.writeString(gslb.get(i));
            }
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            video = ((flags & 32) != 0);
            id = stream.readString(exception);
            date = stream.readInt32(exception);
            admin_id = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.InputPeer inputPeer = TLRPC.InputPeer.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (inputPeer == null) {
                    return;
                }
                participant_id.add(inputPeer);
            }

            token = stream.readString(exception);
            appid = stream.readString(exception);

            int imagic = stream.readInt32(exception);
            if (imagic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", imagic));
                }
                return;
            }
            int icount = stream.readInt32(exception);
            for (int a = 0; a < icount; a++) {
                String strTmp = stream.readString(exception);
                if(strTmp == null) {
                    return;
                }
                gslb.add(strTmp);
            }
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    //flags:# video:flags.5?true id:string  date:int admin_id:int participant_id:Vector<InputPeer>   = Update
    public static class TL_UpdateMeetCallAccepted extends TLRPC.Update {
        public static int constructor = 0x0704446c;

        public int flags;
        public boolean video;
        public String id;
        public int date;
        public int admin_id;
        public ArrayList<TLRPC.InputPeer> participant_id = new ArrayList<>();

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 32) : (flags & ~32);
            stream.writeInt32(flags);
            stream.writeString(id);
            stream.writeInt32(date);
            stream.writeInt32(admin_id);
            stream.writeInt32(0x1cb5c415);
            int count = participant_id.size();
            for (int i = 0; i < count; i++) {
                participant_id.get(i).serializeToStream(stream);
            }
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            video = ((flags & 32) != 0);
            id = stream.readString(exception);
            date = stream.readInt32(exception);
            admin_id = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.InputPeer inputPeer = TLRPC.InputPeer.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (inputPeer == null) {
                    return;
                }
                participant_id.add(inputPeer);
            }
        }
    }

    //flags:#  video:flags.5?true id:string  duration:flags.1?int = Update
    public static class TL_UpdateMeetCallDiscarded extends TLRPC.Update {
        public static int constructor = 0x75c4ffa2;

        public int flags;
        public boolean video;
        public String id;
        public int duration;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 32) : (flags & ~32);
            stream.writeInt32(flags);
            stream.writeString(id);
            if ((flags & 2) != 0) {
                stream.writeInt32(duration);
            }
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            video = ((flags & 32) != 0);
            id = stream.readString(exception);
            if((flags & 2) != 0)
                duration = stream.readInt32(exception);
        }
    }

    //data:DataJSON = Update
    public static class TL_UpdateMeetCallHistory extends TLRPC.TL_updates {
        public static int constructor = 0xbc024962;

        public int flags;
        public TLRPC.TL_dataJSON data;

        @Override
        public TLRPC.Update deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    // id:string  = InputmeetCall
    public static class TL_InputMeetCall extends TLObject {
        public static int constructor = 0xa842e58b;

        public String id;

        @Override
        public TL_InputMeetCall deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_InputMeetCall.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in InputmeetCall", constructor));
                } else {
                    return null;
                }
            }
            TL_InputMeetCall result = new TL_InputMeetCall();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(id);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            id = stream.readString(exception);
        }
    }

    /**
     * 获取视频通话设置参数
     */
    public static class TL_VideoConfig extends TLObject {
        public static int constructor = 0x55451fa9;

        @Override
        public TLRPC.TL_dataJSON deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.TL_dataJSON.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    /**
     * 发起语音或视频通话请求
     * <p>
     * flags:# video:flags.0?true user_id:flags.1?Vector<InputPeer> channel_id:flags.2?InputPeer  random_id:long   = Updates
     */
    public static class TL_MeetRequestCall extends TLObject {
        public static int constructor = 0x2d64ad28;

        public int flags;
        public boolean video;
        public ArrayList<TLRPC.InputPeer> userIdList = new ArrayList<>();
        public TLRPC.InputPeer channel_id;
        public long random_id;
//  - `video:flags.0?true`: 是否有视频 false仅为语音，true为音视频都有
//    - `user_id:flags.1?Vector<InputPeer>`: 可以为单聊，也可以为多个参与者；均为被接收方的user_id
//    - `channel_id:flags.2?InputPeer`: 当群id不为空，说明是群视频（多人参与，参与者在user_id列表里;channel_id为空意味着是单聊
//	- `version:string`: 客户端版本号
        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 1) : (flags & ~1);
            stream.writeInt32(flags);
            if ((flags & 2) != 0) {
                stream.writeInt32(0x1cb5c415);
                int count = userIdList.size();
                stream.writeInt32(count);
                for (int i = 0; i < count; i++) {
                    userIdList.get(i).serializeToStream(stream);
                }
            }
            if ((flags & 4) != 0) {
                channel_id.serializeToStream(stream);
            }
            stream.writeInt64(random_id);
        }
    }

    /**
     * 接受语音或视频通话请求
     * <p>
     * peer:InputmeetCall   = Updates
     */
    public static class TL_MeetAcceptCall extends TLObject {
        public static int constructor = 0x99fe5267;

        public TL_InputMeetCall peer;

        @Override
        public TLRPC.Updates deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            peer.serializeToStream(stream);
        }
    }

    /**
     * peer:InputmeetCall  key_fingerprint:long  = Updates
     */
    public static class TL_MeetConfirmCall extends TLObject {
        public static int constructor = 0x7970c636;

        public TL_InputMeetCall peer;
        public long key_fingerprint;

        @Override
        public TLRPC.Updates deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            peer.serializeToStream(stream);
            stream.writeInt64(key_fingerprint);
        }
    }

    /**
     * //keep alive
     * meet.keepCallV1#0a4ba257 peer:InputmeetCall = MeetModel;
     */

    public static class TL_MeetKeepCallV1 extends TLObject{
        public static int constructor = 0x0a4ba257;
        public TL_InputMeetCall peer;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            peer.serializeToStream(stream);
        }
    }

    public static class TL_MeetModel extends TLRPC.Updates {
        public static int constructor = 0xe024a68e;
        public int flags;
        public boolean video;
        public String id;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 1) : (flags & ~1);
            stream.writeInt32(flags);
            stream.writeString(id);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            id = stream.readString(exception);
            video = ((flags & 1) != 0);
        }
    }

    /**
     * peer:InputmeetCall = Bool
     */
    public static class TL_MeetReceivedCall extends TLObject {
        public static int constructor = 0x803dce11;

        public TL_InputMeetCall peer;

        @Override
        public TLRPC.Bool deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            peer.serializeToStream(stream);
        }
    }

    /**
     * 拒接或者通话结束
     * <p>
     * flags:# video:flags.0?true peer:InputmeetCall duration:int  = Updates
     * meet.discardCall#c845daa5 flags:# video:flags.0?true peer:InputmeetCall duration:int reason:PhoneCallDiscardReason = Updates;
     */
    public static class TL_MeetDiscardCall extends TLObject {
        public static int constructor = 0xc845daa5;

        public int flags;
        public boolean video;
        public TL_InputMeetCall peer;
        public int duration;
        public TLRPC.PhoneCallDiscardReason reason;

        @Override
        public TLRPC.Updates deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 1) : (flags & ~1);
            stream.writeInt32(flags);
            peer.serializeToStream(stream);
            stream.writeInt32(duration);
            reason.serializeToStream(stream);
        }
    }

    /**
     * 获取通话历史
     * <p>
     * flags:# video:flags.0?true peer:InputmeetCall duration:int  = Updates
     */
    public static class TL_MeetGetCallHistory extends TLObject {
        public static int constructor = 0xe0eb4975;

        public int flags;
        public boolean video;
        public TLRPC.InputPeer peer;
        public int offset_id;
        public int offset_date;
        public int add_offset;
        public int limit;
        public int max_id;
        public int min_id;
        public int hash;

        @Override
        public TLRPC.Updates deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 32) : (flags & ~32);
            stream.writeInt32(flags);
            peer.serializeToStream(stream);
            stream.writeInt32(offset_id);
            stream.writeInt32(offset_date);
            stream.writeInt32(add_offset);
            stream.writeInt32(limit);
            stream.writeInt32(max_id);
            stream.writeInt32(min_id);
            stream.writeInt32(hash);
        }
    }


    public static class TL_hub_getOtherConfig extends TLObject{
        public static int constructor = 0x124e1773;

        @Override
        public TL_OtherConfig deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_OtherConfig.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }


    public static class TL_OtherConfig extends TLObject{
        public static int constructor = 0x73093373;
        public ArrayList addrs = new ArrayList();
        public TLRPC.TL_dataJSON data;

        public static TL_OtherConfig TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_OtherConfig.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_OtherConfig", constructor));
                } else {
                    return null;
                }
            }
            TL_OtherConfig result = new TL_OtherConfig();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                String addr = stream.readString(exception);
                addrs.add(addr);
            }
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    //音视频切换
    //meet.changeCall#49d9b289 flags:#  video:flags.0?true peer:InputmeetCall = Bool;
    public static class TL_MeetChangeCall extends TLObject {
        public static int constructor = 0x49d9b289;

        public int flags;
        public boolean video;
        public TL_InputMeetCall peer;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 1) : (flags & ~1);
            stream.writeInt32(flags);
            peer.serializeToStream(stream);
        }
    }


    //updateMeetChangeCall#efffaeca flags:#  video:flags.0?true id:string = Update;
    public static class TL_UpdateMeetChangeCall extends TLRPC.Update {
        public static int constructor = 0xefffaeca;

        public int flags;
        public boolean video;
        public String id;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = video ? (flags | 1) : (flags & ~1);
            stream.writeInt32(flags);
            stream.writeString(id);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            video = ((flags & 1) != 0);
            id = stream.readString(exception);
        }
    }
}