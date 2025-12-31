package im.rightkinghts.tgnet;

/**
 * Copyright (C), 2020,
 *
 *
 * @
 * @version: 1.0
 * @create-date: 2020/4/10 18:30
 * @last-modify-date: 2020/4/10 18:30
 * @description:
 */
public class TLRPCBasic {


    /**
     * 获取token
     * help.getTokens#5b61d2c8 flags:# moment:flags.0?true game:flags.1?true others:flags.2?true= AllTokens;
     */
    public static class TL_GetToken extends TLObject {

        public static int constructor = 0x5b61d2c8;

        public int flags;
        //是否获取朋友圈的token
        public boolean friendCircle;
        //是否获取游戏的token
        public boolean game;
        //是否获取其它token
        public boolean other;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_AllToken.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = friendCircle ? (flags | 1) : (flags &~ 1);
            flags = game ? (flags | 2) : (flags &~ 2);
            flags = other ? (flags | 4) : (flags &~ 4);
            stream.writeInt32(flags);
        }
    }

    /**
     * 返回的全部token
     */
    public static class TL_AllToken extends TLObject {

        public static int constructor = 0xad3e0861;

        public TLRPC.TL_dataJSON tokens;

        public static TL_AllToken TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_AllToken.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_AllToken", constructor));
                } else {
                    return null;
                }
            }
            TL_AllToken result = new TL_AllToken();
            if (result != null) {
                result.readParams(stream, exception);
            }
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            tokens = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

}
