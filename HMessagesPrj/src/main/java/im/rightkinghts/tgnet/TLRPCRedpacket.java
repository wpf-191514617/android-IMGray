package im.rightkinghts.tgnet;

import java.util.ArrayList;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/4 10:20
 * @description:
 */

public class TLRPCRedpacket {

    // setRDP#0xa0a47b4f flags:# type:flags.0?int trans:flags.1?int redpacket:DataJSON = UpdateRDP;
    // type:flags.0?int: 红包类型：0,普通红包；1，群红包中拼手气；2,群红包中等额；3,群红包中指定红包
    // trans:flags.1?int: 交易类型：1为转账，0为红包
    // redpacket:DataJson: 红包json详情。
    //payment.sendRDP#a0a47b4f flags:# type:flags.0?int trans:flags.1?int orients:flags.2?Vector<InputPeer> peer:InputPeer redpacket:DataJSON random_id:long = Updates;
    // type:flags.0?int: 红包类型：0,普通红包；1，群红包中拼手气；2,群红包中等额；3,群红包中指定红包
    // trans:flags.1?int: 交易类型：1为转账，0为红包
    // redpacket:DataJson: 红包json详情。
    public static class CL_messages_sendRptTransfer extends TLObject{
        public static int constructor = 0xa0a47b4f;
        public int flags;
        public int type;
        public int trans;
        public ArrayList<TLRPC.InputPeer> orients = new ArrayList<>();
        public TLRPC.InputPeer peer;
        public TLRPC.TL_dataJSON redPkg;
        public long random_id;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            if ((flags & 4) != 0) {
                stream.writeInt32(0x1cb5c415);
                int count = orients.size();
                for (int i = 0; i < count; i++) {
                    orients.get(i).serializeToStream(stream);
                }
            }
            peer.serializeToStream(stream);
            redPkg.serializeToStream(stream);
            stream.writeInt64(random_id);
        }
    }

    public static class CL_updateRpkTransfer extends TLRPC.Update {
        public static int constructor = 0xd70399c2;
        public TLRPC.TL_dataJSON data;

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

    //paymentMessageMediaRDP#3c587163 flags:# code:flags.0?int received:flags.1?true been_received:flags.2?true all_received:flags.3?true data:DataJSON caption:flags.4?string ttl_seconds:flags.5?int expired:flags.6?true type:flags.7?int trans:int = MessageMedia;
    public static class CL_messagesRpkTransferMedia extends TLRPC.MessageMedia {
        public static int constructor = 0x815fe633;
        public int flags;
        public int code;
        public boolean received;
        public boolean been_received;
        public boolean all_received;
        public TLRPC.TL_dataJSON data;
        public String caption;
        public int ttl_seconds;
        public boolean expired;
        public int type;
        public  int trans;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if ((flags & 1) != 0) {
                code = stream.readInt32(exception);
            }
            received = (flags & 2) != 0;
            been_received = (flags & 4) != 0;
            all_received = (flags & 8) != 0;
            expired = (flags & 64) != 0;
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
            if ((flags & 16) != 0) {
                caption = stream.readString(exception);
            }
            if ((flags & 32) != 0) {
                ttl_seconds = stream.readInt32(exception);
            }
            if ((flags & 128) != 0) {
                type = stream.readInt32(exception);
            }
            trans = stream.readInt32(exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(code);
            }
            data.serializeToStream(stream);
            if ((flags & 16) != 0) {
                stream.writeString(caption);
            }
            if ((flags & 32) != 0) {
                stream.writeInt32(ttl_seconds);
            }
            if ((flags & 128) != 0) {
                stream.writeInt32(type);
            }
            stream.writeInt32(trans);
        }
    }

    // 3. 查看红包
    //payment.checkRDP#2df7003f flags:# type:flags.0?int trans:flags.1?int peer:InputPeer id:int data:DataJSON = Updates;
    public static class CL_message_rpkTransferCheck extends TLObject {
        public static int constructor = 0x2df7003f;

        public int flags;
        public int type;
        public int trans;
        public TLRPC.InputPeer peer;
        public int id;
        public TLRPC.TL_dataJSON data;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            peer.serializeToStream(stream);
            stream.writeInt32(id);
            data.serializeToStream(stream);
        }

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }


    }

    // 4. 领取红包
    //payment.receiveRDP#49e62648 flags:# type:flags.0?int trans:flags.1?int peer:InputPeer id:int data:DataJSON = Updates;
    public static class CL_messages_rpkTransferReceive extends TLObject {
        public static int constructor = 0x49e62648;
        public int flags;
        public int type;
        public int trans;
        public TLRPC.InputPeer peer;
        public int id;
        public TLRPC.TL_dataJSON data;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            peer.serializeToStream(stream);
            stream.writeInt32(id);
            data.serializeToStream(stream);
        }

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }
    }

    // 7. 退款（转账交易，立即退还）
    // payment.refundRDP#f6afcf43 flags:# trans:flags.0?int peer:InputPeer id:int data:DataJSON = Updates;
    public static class CL_messages_rpkTransferRefuse extends TLObject {
        public static int constructor = 0xf6afcf43;
        public int flags;
        public int trans;
        public TLRPC.InputPeer peer;
        public int id;
        public TLRPC.TL_dataJSON data;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(trans);
            }
            peer.serializeToStream(stream);
            stream.writeInt32(id);
            data.serializeToStream(stream);
        }

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

    }

    // 5. 查看红包详情
    // payment.queryRDP#629ad6e9 flags:# type:flags.0?int trans:flags.1?int data:DataJSON = Updates;
    public static class CL_message_rpkTransferQuery extends TLObject {
        public static int constructor = 0x629ad6e9;
        public int flags;
        public int type;
        public int trans;
        public TLRPC.TL_dataJSON data;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            data.serializeToStream(stream);
        }

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

    }

    // 6. 查看红包历史记录
    // payment.queryRDPHistory#524a8e00 flags:# type:flags.0?int trans:flags.1?int data:DataJSON = Updates;
    public static class CL_message_rpkTransferHistory extends TLObject {
        public static int constructor = 0x524a8e00;
        public int flags;
        public int type;
        public int trans;
        public TLRPC.TL_dataJSON data;
        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            data.serializeToStream(stream);
        }

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

    }

    //paymentMessageActionReceivedRDP#c18c302c flags:# type:flags.0?int trans:flags.1?int receiver:Peer sender:Peer data:DataJSON = MessageAction;
    public static class CL_messagesActionReceivedRpkTransfer extends TLRPC.MessageAction {
        public static int constructor = 0xc18c302c;
        public int flags;
        public int type;
        public int trans;
        public TLRPC.Peer receiver;
        public TLRPC.Peer sender;
        public TLRPC.TL_dataJSON data;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            receiver.serializeToStream(stream);
            sender.serializeToStream(stream);
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if ((flags & 1) != 0) {
                type = stream.readInt32(exception);
            }
            if ((flags & 2) != 0) {
                trans = stream.readInt32(exception);
            }
            receiver = TLRPC.Peer.TLdeserialize(stream, stream.readInt32(exception), exception);
            sender = TLRPC.Peer.TLdeserialize(stream, stream.readInt32(exception), exception);
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    // messageMediaPayBill#99bdba6d wallet_type:int deal_code:int data:DataJSON = MessageMedia
    public static class CL_messagesPayBillOverMedia extends TLRPC.MessageMedia {
        public static int constructor = 0x99bdba6d;
        public int wallet_type;
        public int deal_code;
        public TLRPC.TL_dataJSON data;
        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(wallet_type);
            stream.writeInt32(deal_code);
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            wallet_type = stream.readInt32(exception);
            deal_code = stream.readInt32(exception);
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    // paymentMessageMediaPaymentExpire#cf2ce58d flags:# type:flags.0?int trans:flags.1?int data:DataJSON = MessageMedia;
    public static class CL_messagesRpkTransferPaymentExpireMedia extends TLRPC.MessageMedia {
        public static int constructor = 0xcf2ce58d;
        public int flags;
        public int type;
        public int trans;
        public TLRPC.TL_dataJSON data;
        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if ((flags & 1) != 0) {
                type = stream.readInt32(exception);
            }
            if ((flags & 2) != 0) {
                trans = stream.readInt32(exception);
            }
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    // paymentMessageMediaPaymentNotification#418309d0 flags:# type:flags.0?int trans:flags.1?int data:DataJSON = MessageMedia;
    public static class CL_messagesRpkTransferPaymentNotificationMedia extends TLRPC.MessageMedia {
        public static int constructor = 0x418309d0;
        public int flags;
        public int type;
        public int trans;
        public TLRPC.TL_dataJSON data;
        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flags);
            if ((flags & 1) != 0) {
                stream.writeInt32(type);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(trans);
            }
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if ((flags & 1) != 0) {
                type = stream.readInt32(exception);
            }
            if ((flags & 2) != 0) {
                trans = stream.readInt32(exception);
            }
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }
}
