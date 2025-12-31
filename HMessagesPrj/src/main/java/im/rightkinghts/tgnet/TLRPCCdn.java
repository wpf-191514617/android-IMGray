package im.rightkinghts.tgnet;

import org.jetbrains.annotations.Nullable;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/2/20 10:47 AM
 * @last-modify-date: 2021/2/20 10:47 AM
 * @description: 1、客户端通过协议从服务器获取官方收款抖音号列表
 * 2、用户进行抖音转账后，发起充值详情订单， 支付后台确定收账后 给用户上账
 * 3、用户 发起cdn VIP后 （目前暂时支持按月付费）
 * <p>
 * rpc_err   400
 * ALREADY_VIP    // 已经是VIP
 * PAYSERVERERR   // 支付服务出错
 * INSUFFICIENT  // 余额不足
 */
public class TLRPCCdn {

    /**
     * 用户的cdn vip设置自动续费 request
     */
    public static class TL_setCdnVipAutoPay extends TLObject {
        public static final int constructor = 0x7d621050;
        public boolean is_open;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_userCdnVipInfo.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeBool(is_open);
        }
    }

    /**
     * 获取用户cdn VIP 状态 request
     */
    public static class TL_getUserCdnVipInfo extends TLObject {
        public static final int constructor = 0x9f857f22;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_userCdnVipInfo.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    /**
     * 获取用户cdn VIP 支付记录 request
     */
    public static class TL_getUserCdnVipPayRecords extends TLObject {
        public static final int constructor = 0x1e63888d;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_userCdnPayList.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    /**
     * 用户购买cdn vip request
     */
    public static class TL_payCdnVip extends TLObject {
        public static final int constructor = 0xca37bfdd;
        /* 购买 cdn 请求信息
        req_info {
            payformonth: int   //支付月  1個月， 2個月， 3個月 ....
            paypassword: string // 支付密码
        }*/
        //每個月的單間獲取 從 getotherconfig 獲取，  datajson 擴展 字段    cdnPrice: 5.0
        public TLRPC.TL_dataJSON req_info;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_userCdnVipInfo.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            if (req_info != null) {
                req_info.serializeToStream(stream);
            }
        }
    }

    /**
     * 用户购买 cdn vip返回的response
     */
    public static class TL_payCdnResult extends TLObject {
        public static final int constructor = 0x2d5e256e;
        public TLRPC.TL_dataJSON pay_res;
        public TL_userCdnVipInfo vip_info;

        public static TLObject TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_payCdnResult.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TLRPCCdn_TL_payCdnResult", constructor));
                } else {
                    return null;
                }
            }
            TL_payCdnResult result = new TL_payCdnResult();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            pay_res = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
            vip_info = TL_userCdnVipInfo.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    /**
     * 用户的cdn vip信息response
     */
    public static class TL_userCdnVipInfo extends TLObject {
        public static final int constructor = 0xf1fc2d53;
        /* 用户当前 vip 信息
        vip_info {
            level:int    // 等级
            state:int     // 当前状态
            auto_pay:bool   // 自动续费
            bgn_time:int  // 开始时间
            end_time:int  // 结束时间
        }*/
        public TLRPC.TL_dataJSON vip_info;

        @Nullable
        public static TL_userCdnVipInfo TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_userCdnVipInfo.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TLRPCCdn_TL_userCdnVipInfo", constructor));
                } else {
                    return null;
                }
            }
            TL_userCdnVipInfo result = new TL_userCdnVipInfo();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            vip_info = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    /**
     * 用户的cdn VIP历史记录response
     */
    public static class TL_userCdnPayList extends TLObject {
        public static final int constructor = 0x1df07b3a;
        /* 用户支付 cdn 信息
        pay_info {
          bgn_time:int  // 开始时间
          end_time:int  // 结束时间
          pay_amt:int    // 支付金额
        }*/
        public TLRPC.TL_dataJSON pay_list;

        public static TL_userCdnPayList TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_userCdnPayList.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TLRPCCdn_TL_userCdnPayList", constructor));
                } else {
                    return null;
                }
            }
            TL_userCdnPayList result = new TL_userCdnPayList();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            pay_list = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }
}
