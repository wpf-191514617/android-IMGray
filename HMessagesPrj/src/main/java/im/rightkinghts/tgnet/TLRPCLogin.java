package im.rightkinghts.tgnet;

import im.rightkinghts.messenger.BuildVars;

/**
 * Copyright (C), 2020,
 *
 * @author: S
 * @version: 1.0
 * @create-date: 2020/4/22 11:10
 * @last-modify-date: 2020/4/22 11:10
 * @description:
 */
public class TLRPCLogin {

    /************************************************************ ↓ 登录 完善用户个人信息 ↓ ****************************************************************/
    /**
     * 注册协议
     * 因为本次需要合并first_name last_name ， last_name 以后直接为空字符串， 昵称就用user 里面的 first_name (联系人备注也是一样)
     */
    public static class TL_auth_SignUpV1 extends TLObject {
        public static int constructor = 0xe6fcfc94;

        public String company_tag = BuildVars.COMPANY_TAG;
        public String user_name;
        public String password_hash;
        public String first_name;

        public TLRPC.InputFile photo;
        //0代表无性别 ，1代表男，2 代表女
        public int sex;
        //birthday 为1970年1月1日为标准的时间戳 秒级
        public int birthday;

        public TLRPC.TL_dataJSON extend;
        public String phone_uuid;

        public int flags;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.auth_Authorization.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
//            flags = extend != null ? (flags | 2) : (flags & ~2);
            flags = extend != null ? (flags |= 1 << 1) : (flags & ~2);
            stream.writeInt32(flags);
            stream.writeString(company_tag);
            stream.writeString(user_name);
            stream.writeString(password_hash);
            stream.writeString(first_name);
            if (photo != null) {
                photo.serializeToStream(stream);
            }
            stream.writeInt32(sex);
            stream.writeInt32(birthday);
            if (extend != null) {
                extend.serializeToStream(stream);
            }
            stream.writeString(phone_uuid);

        }
    }

    public static class TL_auth_SignAuto2 extends TLObject {
        public static int constructor = 0x23a32d64;

        public String company_tag = BuildVars.COMPANY_TAG;
        public String device_old;
        public String device_new;
        public String phone_uuid;
        public String ip;


        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.auth_Authorization.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(company_tag);
            stream.writeString(device_old);
            stream.writeString(device_new);
            stream.writeString(phone_uuid);
            stream.writeString(ip);
        }

        @Override
        public String toString() {
            return "TL_auth_SignAuto2{" +
                    "company_tag='" + company_tag + '\'' +
                    ", device_old='" + device_old + '\'' +
                    ", device_new='" + device_new + '\'' +
                    '}';
        }
    }

    /**
     * 绑定用户来源信息(渠道等)
     */
    public static class TL_auth_signUpBind extends TLObject {

        public static int constructor = 0xd4665092;
        public int flag;
        public int userId;
        public String device;
        public String company;
        public TLRPC.TL_dataJSON extend;

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flag = extend != null ? (flag | 2) : (flag & ~2);
            stream.writeInt32(flag);
            stream.writeInt32(userId);
            stream.writeString(device);
            stream.writeString(company);
            if (extend != null) {
                extend.serializeToStream(stream);
            }
        }

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }
    }

    /**
     * 登录密码设置
     */
    public static class TL_auth_LoginPasswordSet extends TLObject {
        public static int constructor = 0xbcad74d1;

        public String password;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(password);
        }
    }

    /**
     * 登录密码重置
     */
    public static class TL_auth_LoginPasswordReset extends TLObject {
        public static int constructor = 0x9f18c23c;

        public String phone_number;
        public String password_hash;
        public String sms_code;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(phone_number);
            stream.writeString(password_hash);
            stream.writeString(sms_code);
        }
    }

    /**
     * 登录密码重置第二版
     */
    public static class TL_auth_LoginPasswordReset_v2 extends TLObject {
        public static int constructor = 0x280507e7;

        public String current_pwd_hash;
        public String new_pwd_hash;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(current_pwd_hash);
            stream.writeString(new_pwd_hash);
        }
    }

    /**
     * 密码登录协议
     * 因为本次需要合并first_name last_name ， last_name 以后直接为空字符串， 昵称就用user 里面的 first_name (联系人备注也是一样)
     */
    public static class TL_auth_SignInByPassword extends TLObject {
        public static int constructor_old = 0x5290280b;
        public static int constructor = 0xd241f01d;

        public String company_tag = BuildVars.COMPANY_TAG;
        public String user_name;
        public String password_hash;
        public String phone_uuid;
        public String ip;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.auth_Authorization.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            if (BuildVars.ENABLE_USE_GOOGLE_VERIFICATION_CODE_NEW){
                stream.writeInt32(constructor);
            }else {
                stream.writeInt32(constructor_old);
            }
            stream.writeString(company_tag);
            stream.writeString(user_name);
            stream.writeString(password_hash);
            stream.writeString(phone_uuid);
            stream.writeString(ip);

        }
    }

    /**
     * 通用短信请求协议
     */
    public static class TL_auth_SendCode extends TLObject {
        public static int constructor = 0xe77d6fa8;

        public String phone_number;
        public int api_id;
        public String api_hash;
        public TLRPC.TL_codeSettings settings;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.TL_auth_sentCode.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(phone_number);
            stream.writeInt32(api_id);
            stream.writeString(api_hash);
            settings.serializeToStream(stream);
        }
    }

    /**
     * 通用授权请求(校验手机验证码)
     */
    public static class TL_authBySMS extends TLObject {
        public static int constructor = 0x77753c4d;

        public String phone_number;
        //输入的验证码
        public String phone_code;
        public String phone_code_hash;
        //授权操作类型 重置登录密码 : 1   设置手势验证 : 2
        public int auth_type;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_authBySMSResponse.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(phone_number);
            stream.writeString(phone_code);
            stream.writeString(phone_code_hash);
            stream.writeInt32(auth_type);
        }
    }

    /**
     * 通用授权请求返回数据(校验手机验证码返回数据)
     */
    public static class TL_authBySMSResponse extends TLObject {
        public static int constructor = 0x3e632e92;

        public String token;

        public static TL_authBySMSResponse TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_authBySMSResponse.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_auth_CheckVerifyCodeResponse", constructor));
                } else {
                    return null;
                }
            }
            TL_authBySMSResponse result = new TL_authBySMSResponse();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            token = stream.readString(exception);
        }
    }

    /**
     * 设置头像、昵称、性别、出生日期协议
     */
    public static class TL_account_setUserDetail extends TLObject {
        public static int constructor = 0x2f98007c;

        public int flags;
        public String first_name;
        public TLRPC.InputFile photo;
        //0代表无性别 ，1代表男，2 代表女
        public int sex;
        //birthday 为1970年1月1日为标准的时间戳 秒级
        public int birthday;
        public TLRPC.TL_dataJSON extend;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.UserFull.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = photo != null ? (flags | 1) : (flags & ~1);
            flags = extend != null ? (flags | 2) : (flags & ~2);
            stream.writeInt32(flags);
            stream.writeString(first_name);
            if (photo != null) {
                photo.serializeToStream(stream);
            }
            stream.writeInt32(sex);
            stream.writeInt32(birthday);
            if (extend != null) {
                extend.serializeToStream(stream);
            }
        }
    }

    /**
     * 更新用户信息
     * 出生日期  ，产品规定 性别不能再改 , 出生日期只能修改一次 （另外说明：更新用户昵称地方 沿用原来协议，但是 last_name 弃用传空; 单独更新头像也沿用原来协议 ）
     */
    public static class TL_account_updateUserDetail extends TLObject {
        public static int constructor = 0x7a8adc3d;

        public int flags;
        //birthday 为1970年1月1日为标准的时间戳 秒级
        public int birthday;
        public TLRPC.TL_dataJSON extend;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.UserFull.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = extend != null ? (flags | 1) : (flags & ~1);
            stream.writeInt32(flags);
            stream.writeInt32(birthday);
            if (extend != null) {
                extend.serializeToStream(stream);
            }
        }
    }
    /************************************************************ ↑ 登录 完善用户个人信息 ↑ ****************************************************************/


    /****************************************************************** ↓ 手势密码 ↓ **********************************************************************/
    /**
     * 设置手势code
     */
    public static class TL_GestureCodeSet extends TLObject {
        public static int constructor = 0x270bbf1a;

        //手势code
        public String gesture_code;
        //手机号码短信验证token
        public String auth_token;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(gesture_code);
            stream.writeString(auth_token);
        }
    }

    /**
     * 验证手势code
     */
    public static class TL_GestureCodeCheck extends TLObject {
        public static int constructor = 0xa4355486;

        //手势code
        public String gesture_code;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(gesture_code);
        }
    }
    /****************************************************************** ↑ 手势密码 ↑ **********************************************************************/
}
