package im.rightkinghts.tgnet;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import im.rightkinghts.messenger.UserConfig;
import im.rightkinghts.ui.constants.Constants;

/**
 * Copyright (C), 2019
 * <p>
 *
 *
 * @date: 2019/11/30 10:25
 * @description:
 */

public class TLRPCWallet implements Constants {

    public static abstract class TL_paymentAccount extends TLObject {

        public static TL_paymentAccount TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            TL_paymentAccount result = null;
            switch (constructor) {
                case 0x97692b11:
                    result = new TL_paymentAccountInfo();
                    break;
                case 0x54f5246d:
                    result = new TL_paymentAccountInfoNotExist();
                    break;
            }
            if (result == null && exception) {
                throw new RuntimeException(String.format("can't parse magic %x in DraftMessage", constructor));
            }
            if (result != null) {
                result.readParams(stream, exception);
            }
            return result;
        }
    }


    public static class TL_paymentAccountInfo extends TL_paymentAccount {

        public static int constructor = 0x97692b11;

        public TLRPC.TL_dataJSON dataJSON;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            super.readParams(stream, exception);
            dataJSON = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            dataJSON.serializeToStream(stream);
        }
    }

    public static class TL_paymentAccountInfoNotExist extends TL_paymentAccount {

        public static int constructor = 0x54f5246d;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            super.readParams(stream, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    // 获取钱包账户信息
    public static class TL_getPaymentAccountInfo extends TLObject {
        public static int constructor = 0x160b1f45;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_paymentAccount.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    // 创建钱包账户
    public static class TL_createAccount extends TLObject {
        public static int constructor = 0xa21bdc2f;

        public TLRPC.TL_dataJSON data;

        public TL_createAccount() {
            data = new TLRPC.TL_dataJSON();
            data.data = "";
        }

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_paymentAccount.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            data.serializeToStream(stream);
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     *
     *
     * version: 1.0
     * create-date:  2019 11/30
     * last-modify-date:  2019 11/30
     * description: 钱包首页交易列表信息
     */
    public static class TL_PaymentOrderList extends TLObject {

        public static int constructor = 0x3254cd8d;
        public TLRPC.TL_dataJSON order_info;
        public ArrayList<TLRPC.User> users = new ArrayList<>();

        public static TL_PaymentOrderList TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_PaymentOrderList.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("------->can't parse magic %x in TL_PaymentOrderList", constructor));
                } else {
                    return null;
                }
            }

            TL_PaymentOrderList order = new TL_PaymentOrderList();
            order.readParams(stream, exception);
            return order;
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            order_info.serializeToStream(stream);
            int size = users.size();
            stream.writeInt32(size);
            for (TLRPC.User user : users) {
                user.serializeToStream(stream);
            }
        }

        public void readParams(AbstractSerializedData stream, boolean exception) {
            order_info = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }

            int size = stream.readInt32(exception);
            for (int i = 0; i < size; i++) {
                TLRPC.User user = TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception);
                users.add(user);
            }
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     *
     *
     * version: 1.0
     * create-date:  2019 11/30
     * last-modify-date:  2019 11/30
     * description: 买卖记录列表信息
     */
    public static class TL_GetOrderList<T> extends TLObject {

        public static int constructor = 0x7a5ca8ab;
        public TLRPC.TL_dataJSON param;
        public T requestModel;

        public TL_GetOrderList() {
            param = new TLRPC.TL_dataJSON();
        }

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_PaymentOrderList.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            if (requestModel != null && (param == null || param.data == null)) {
                if (param == null) {
                    param = new TLRPC.TL_dataJSON();
                }
                if (param.data == null) {
                    param.data = ParamsUtil.toJson(requestModel);
                }
            }
            param.serializeToStream(stream);
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/2 9:32
     * Description: 钱包其他请求的结果
     */
    public static class TL_paymentTransResult extends TLObject {
        //        public static int constructor = 0xcf09a9a0;
        public static int constructor = 0xd34c6def;

        public TLRPC.TL_dataJSON data;
        public ArrayList<TLRPC.User> users = new ArrayList<>();

        public static TL_paymentTransResult TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_paymentTransResult.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_paymentTransResult", constructor));
                } else {
                    return null;
                }
            }
            TL_paymentTransResult result = new TL_paymentTransResult();
            result.readParams(stream, exception);
            return result;
        }

        public void readParams(AbstractSerializedData stream, boolean exception) {
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }

            int size = stream.readInt32(exception);
            for (int i = 0; i < size; i++) {
                TLRPC.User user = TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception);
                users.add(user);
            }
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            data.serializeToStream(stream);
            int size = users.size();
            stream.writeInt32(size);
            for (TLRPC.User user : users) {
                user.serializeToStream(stream);
            }
        }

        public String getData() {
            return data != null ? data.data : "";
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/2 9:32
     * Description: 钱包其他的请求
     */
    public static class TL_paymentTrans<T> extends TLObject {
        public static int constructor = 0xf70bca77;

        public TLRPC.TL_dataJSON data;
        public T requestModel;

        public TL_paymentTrans() {
            data = new TLRPC.TL_dataJSON();
        }

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_paymentTransResult.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            if (requestModel != null) {
                data = new TLRPC.TL_dataJSON();
                data.data = ParamsUtil.toJson(requestModel);
            }
            data.serializeToStream(stream);
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2020/1/6 15:26
     * Description: 其他交易请求创建
     */
    public static class Builder {
        private static final String VERSION = Constants.API_VERSION;

        private Map<String, Object> mParams;
        private TL_paymentTrans req;

        public Builder() {
            mParams = new HashMap<>();
            req = new TL_paymentTrans();
        }

        public Builder setBusinessKey(String key) {
            mParams.put("businessKey", key);
            return this;
        }

        public Builder setBusinessKeyAndId(String key) {
            mParams.put("businessKey", key);
            mParams.put("userId", UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser().id);
            return this;
        }

        public Builder setVersion(String version) {
            mParams.put("version", version);
            return this;
        }

        public Builder addParam(String key, Object value) {
            mParams.put(key, value);
            return this;
        }

        public Builder addParams(Map<String, Object> params) {
            mParams.putAll(params);
            return this;
        }

        public Builder addParams(String[] keys, Object[] values) {
            if (keys != null && values != null && keys.length == values.length) {
                for (int i = 0; i < keys.length; i++) {
                    mParams.put(keys[i], values[i]);
                }
            }
            return this;
        }

        public TL_paymentTrans build() {
            if (!mParams.containsKey("version")) {
                mParams.put("version", VERSION);
            }
            JSONObject object = new JSONObject(mParams);
            req.data.data = object.toString();
            return req;
        }
    }

    public static class TL_IconDetail extends TLObject {
        public static int constructor = 0xc0d70dfb;

        public TLRPC.TL_dataJSON data;

        public static TL_IconDetail TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_IconDetail.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_IconDetail", constructor));
                } else {
                    return null;
                }
            }
            TL_IconDetail result = new TL_IconDetail();
            result.readParams(stream, exception);
            return result;
        }

        public void readParams(AbstractSerializedData stream, boolean exception) {
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            data.serializeToStream(stream);
        }
    }

    /**
     * Copyright (C), 2019,
     * <p>
     * Author : X
     * CreateDate: 2019/12/9 11:31
     * Description: 上传图片
     */
    public static class TL_saveIconInfo extends TLObject {
        public static int constructor = 0x1cc60be1;

        public TLRPC.InputFile file;
        public TLRPC.TL_dataJSON data;

        public TL_saveIconInfo() {
            this.data = new TLRPC.TL_dataJSON();
        }

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_IconDetail.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            file.serializeToStream(stream);
            data.serializeToStream(stream);
        }
    }

}
