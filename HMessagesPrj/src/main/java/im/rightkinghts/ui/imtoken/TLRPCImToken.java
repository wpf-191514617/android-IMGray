package im.rightkinghts.ui.imtoken;


import androidx.annotation.Nullable;

import java.util.ArrayList;

import im.rightkinghts.tgnet.AbstractSerializedData;
import im.rightkinghts.tgnet.TLObject;


/**
 * Copyright (C), 2020,
 *
 *
 *
 * @version: 1.0
 * @create-date: 2020/7/30 9:53
 * @last-modify-date: 2020/7/30 9:53
 * @description: 数字钱包token im获取
 */
public class TLRPCImToken {

    /**
     * 请求token
     * help.getTokens#5b61d2c8 flags:# moment:flags.0?true game:flags.1?true others:flags.2?true= AllTokens;
     * 根据types获取对应的token，types转换为二进制 二进制第1位为1获取数字钱包token，二进制第2位为1获取钱包token；refresh为0表示获取token 1表示刷新token，刷新token是token在有效期内需要生成新token；当refresh为1的时候 old_tokens为旧的token
     */
    public static class TL_GetTokensV1 extends TLObject {

        public static int constructor = 0xc7a332ae;

        private int types;
        //        true 表示获取数字钱包的token
        public boolean digitalWallet;
        //        true 表示获取普通钱包的token
        public boolean ordinaryWallet;
        //        true 表示数字钱包和普通钱包的token都获取
        public boolean digitalAndordinaryWallet;
        //refresh为0表示获取token 1表示刷新token，刷新token是token在有效期内需要生成新token
        public int refresh;
        public ArrayList<String> old_tokens = new ArrayList<>();


        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_AllToken.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            types = digitalWallet ? (types | 1) : (types & ~1);
            types = ordinaryWallet ? (types | 2) : (types & ~2);
            types = digitalAndordinaryWallet ? (types | 4) : (types & ~4);
            stream.writeInt32(types);
            stream.writeInt32(refresh);
            stream.writeInt32(0x1cb5c415);
            int count = old_tokens.size();
            stream.writeInt32(count);
            for (int i = 0; i < count; i++) {
                stream.writeString(old_tokens.get(i));
            }

        }
    }

    /**
     * 返回的全部token
     */
    public static class TL_AllToken extends TLObject {

        public static int constructor = 0x2461bea0;

        public ArrayList<TL_Token> tokens = new ArrayList<>();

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
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TL_Token object = TL_Token.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    return;
                }
                tokens.add(object);
            }
        }

        @Nullable
        public ArrayList<TL_Token> getTokenBeans() {
            return tokens;
        }
    }

    /**
     * 返回对应的Token
     */
    public static class TL_Token extends TLObject {

        public static int constructor = 0x49265733;
        public int type;
        public String token;
        public int expire;

        public static TL_Token TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_Token.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_Token", constructor));
                } else {
                    return null;
                }
            }
            TLRPCImToken.TL_Token result = new TLRPCImToken.TL_Token();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {

            type = stream.readInt32(exception);
            token = stream.readString(exception);
            expire = stream.readInt32(exception);

        }

    }


//    /**
//     * 请求钱包token
//     * nonce为上传的随机字符串长度为16字节；refresh为0表示获取，refresh为1表示刷新；刷新时，需要上传old_token旧的token值
//     * help.digtalReqPq#b562485f nonce:string refresh:int old_token:string = DigtalRepPq;
//     */
//    public static class TL_DigtalReqPq extends TLObject {
//        public static int constructor = 0xca5eaab8;
//        public String nonce;
//
//
//        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
//            return TL_DigtalRepPq.TLdeserialize(stream, constructor, exception);
//        }
//
//        public void serializeToStream(AbstractSerializedData stream) {
//            stream.writeInt32(constructor);
//            stream.writeString(nonce);
//        }
//    }

    /**
     * 新协议添加返回数字钱包是否开通
     * //nonce为上传的随机字符串长度为16字节
     * help.digtalReqPqV1#79c612f0 nonce:string = DigtalRepPqV1;
     * 已弃用，请使用{@link TL_GetTokensV1}
     */
    @Deprecated
    public static class TL_DigtalReqPqV1 extends TLObject {
        public static int constructor = 0x79c612f0;
        public String nonce;


        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_DigtalRepPqV1.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(nonce);
        }
    }

//    /**
//     * 返回数字钱包的token
//     */
//    public static class TL_DigtalRepPq extends TLObject {
//        public static int constructor = 0x40d6a5ef;
//        public String token;
//        public String server_nonce;
//        public int expire;
//
//        public static TL_DigtalRepPq TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
//            if (TL_DigtalRepPq.constructor != constructor) {
//                if (exception) {
//                    throw new RuntimeException(String.format("can't parse magic %x in TL_Token", constructor));
//                } else {
//                    return null;
//                }
//            }
//            TLRPCImToken.TL_DigtalRepPq result = new TLRPCImToken.TL_DigtalRepPq();
//            result.readParams(stream, exception);
//            return result;
//        }
//
//        @Override
//        public void readParams(AbstractSerializedData stream, boolean exception) {
//            token = stream.readString(exception);
//            server_nonce = stream.readString(exception);
//            expire = stream.readInt32(exception);
//        }
//    }

    /**
     * //token、server_nonce为返回的token值和server_nonce字符串，server_nonce长度为16字节;expire为过期时间;digital_wallet为true表示已经开通数字钱包，false为未开通
     * digtalRepPqV1#bf2fd8b8 token:string server_nonce:string expire:int digital_wallet:Bool = DigtalRepPqV1;
     * 已弃用，请使用{@link TL_GetTokensV1}
     */
    @Deprecated
    public static class TL_DigtalRepPqV1 extends TLObject {
        public static int constructor = 0xbf2fd8b8;
        public String token;
        public String server_nonce;
        public int expire;
        public boolean digital_wallet;

        public static TL_DigtalRepPqV1 TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_DigtalRepPqV1.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_Token", constructor));
                } else {
                    return null;
                }
            }
            TLRPCImToken.TL_DigtalRepPqV1 result = new TLRPCImToken.TL_DigtalRepPqV1();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            token = stream.readString(exception);
            server_nonce = stream.readString(exception);
            expire = stream.readInt32(exception);
            digital_wallet = stream.readBool(exception);
        }
    }

}
