package im.rightkinghts.tgnet;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/12/23 17:50
 * @description:
 */

public class TLRPCChats {

    // channels.setParticipantBanMode#afb93396 flags:# ban_add_contact:flags.0?true ban_send_message:flags.1?true  peer:InputPeer = Updates;

    public static class CL_channel_setParticipantBanMode extends TLObject {
        public static final int constructor = 0xafb93396;
        public int flags;
        public boolean ban_add_contact;
        public boolean ban_send_message;
        public TLRPC.InputPeer peer;


        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = ban_add_contact ? (flags | 1) : (flags &~ 1);
            flags = ban_send_message ? (flags | 2) : (flags &~ 2);
            stream.writeInt32(flags);
            peer.serializeToStream(stream);
        }

    }


    //channels.createChannelNew#3b20c1e0 flags:# broadcast:flags.0?true megagroup:flags.1?true title:string about:string geo_point:flags.2?InputGeoPoint address:flags.2?string ban_add_contact:flags.3?true ban_send_message:flags.4?true = Updates;


    public static class TL_channels_createChannel_v1 extends TLObject {
        public static int constructor = 0x3b20c1e0;

        public int flags;
        public boolean broadcast;
        public boolean megagroup;
        // 禁止添加好友
        public boolean ban_add_contact;
        public boolean ban_send_message;
        public String title;
        public String about;
        public TLRPC.InputGeoPoint geo_point;
        public String address;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = broadcast ? (flags | 1) : (flags &~ 1);
            flags = megagroup ? (flags | 2) : (flags &~ 2);
            flags = ban_add_contact ? (flags | 8) :(flags &~8);
            flags = ban_send_message ? (flags | 16) :(flags &~16);
            stream.writeInt32(flags);
            stream.writeString(title);
            stream.writeString(about);
            if ((flags & 4) != 0) {
                geo_point.serializeToStream(stream);
            }
            if ((flags & 4) != 0) {
                stream.writeString(address);
            }
        }
    }


}
