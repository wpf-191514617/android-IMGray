package im.rightkinghts.tgnet;

import com.blankj.utilcode.util.GsonUtils;

import java.util.ArrayList;
import java.util.List;

import im.rightkinghts.messenger.BuildVars;
import im.rightkinghts.messenger.UserConfig;

/**
 * Copyright (C), 2019
 * <p>
 *
 * @date: 2019/12/2 20:12
 * @description:
 */

public class TLRPCContacts {

    // 1、申请联系人请求 greet 为申请招呼信息  first_name ， last_name，为联系人的备注名 向对方发送 updates 协议通知对方（UpdateContactApplyRequested） from_type 爲添加方式  1代表二維碼， 2代表羣添加 3代表通過搜uso添加
    // contacts.requestApply#7c92fa4b flag:# phone:flag.0?string from_type:int id:InputUser first_name:string last_name:string greet:string groupId:int = ContactApplyResp;
    public static class ContactsRequestApply extends TLObject {
        public static int constructor = 0x99394219;
        public int flag;
        public String phone;
        public int from_type;
        public TLRPC.InputUser inputUser;
        public String first_name;
        public String last_name;
        public String greet;
        public int group_id;


        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(flag);
            if ((flag & 1) != 0) {
                stream.writeString(phone);
            }
            stream.writeInt32(from_type);
            inputUser.serializeToStream(stream);
            stream.writeString(first_name);
            stream.writeString(last_name);
            stream.writeString(greet);
            stream.writeInt32(group_id);
        }
    }

    // 2、针对申请相互回复的聊天的交互信息(相互打招呼交流)
    // contacts.greetApply#64ccea85 apply_id:int greet:string = Updates;
    public static class GreetApply extends TLObject {
        public static int constructor = 0x17f9d6a5;
        public int apply_id;
        public String greet;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(apply_id);
            stream.writeString(greet);
        }
    }

    // 向对方发送打招呼交互信息协议,客户端收到此消息后再触发获取回复详情协议进行拉取打招呼信息 updates
    // updateNewGreet#ad6cbb68 apply:contactApplyInfo = Update;
    public static class UpdateNewGreet extends TLRPC.Update {
        public static int constructor = 0x708890ea;
        public ContactApplyInfo apply_info;
        public int unread_count;

        public void readParams(AbstractSerializedData stream, boolean exception) {
            apply_info = ContactApplyInfo.TLdeserialize(stream, stream.readInt32(exception), exception);
            unread_count = stream.readInt32(exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            apply_info.serializeToStream(stream);
            stream.writeInt32(unread_count);
        }
    }

    // 3、获取当前申请的回复信息详情
    // contacts.getApplyGreeting#00a224bc apply_id:int = ApplyGreetDetail;
    public static class GetContactApplyGreeting extends TLObject {
        public static int constructor = 0x00a224bc;
        public int apply_id;

        public static ApplyGreetDetail TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            return ApplyGreetDetail.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(apply_id);
        }
    }

    // 4、同意联系人申请协议 groupId 爲聯系人分組
    // contacts.acceptApply#ba3fbd32 apply_id:int group_id:int first_name:string last_name:string = User;
    public static class AcceptContactApply extends TLObject {
        public static int constructor = 0x4485c919;
        public int apply_id;
        public int group_id;
        public String first_name;
        public String last_name;


        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Updates.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(apply_id);
            stream.writeInt32(group_id);
            stream.writeString(first_name);
            stream.writeString(last_name);

        }
    }

    // 5、将申请联系人列表未读清空
    // contacts.readApply#b15a6d42 max_apply_id:int = Bool;
    public static class ClearUnreadApply extends TLObject {
        public static int constructor = 0xb15a6d42;
        public int max_apply_id;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(max_apply_id);
        }
    }

    // 6、根据电话号码搜索用户
    // contacts.resolvePhone#f8a46ed4 phone:string = contacts.ResolvedPeer;
    public static class SearchUserByPhone extends TLObject {
        public static int constructor = 0xf8a46ed4;
        public String phone;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.TL_contacts_found.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(phone);
        }

    }

    // 7、删除联系人请求
    // contacts.deleteApply#d1c38630 action:DeleteAction = Bool;
    public static class DeleteContactApply extends TLObject {
        public static int constructor = 0xd1c38630;
        public DeleteAction action;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            action.serializeToStream(stream);
        }
    }

    // 获取联系人请求信息
    // updates.getContactsApplyDifference#ac2f5594 apply_id:int total_limit:int date:int = updates.ContactsApplyDifference;
    public static class GetContactApplyDifference extends TLObject {
        public static int constructor = 0xac2f5594;
        public int apply_id;
        public int total_limit;
        public int date;


        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return ContactsApplyDifference.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(apply_id);
            stream.writeInt32(total_limit);
            stream.writeInt32(date);
        }
    }

    //---------------types-----------------------
    // 申请联系人本端的回复
    // contactApplyResp#e71f3f52 applyInfo:ContactApplyInfo = ContactApplyResp;
    public static class ContactApplyResp extends TLRPC.Update {
        public static int constructor = 0x418b30a3;
        public ContactApplyInfo applyInfo;

        public static ContactApplyResp TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (ContactApplyResp.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in ContactApplyResp", constructor));
                } else {
                    return null;
                }
            }
            ContactApplyResp result = new ContactApplyResp();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            applyInfo.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            applyInfo = ContactApplyInfo.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    // 申请联系人向对方发送的请求信息
    // updateContactApplyRequested#efd4d77f apply:ContactApplyInfo date:int = Update;
    public static class UpdateContactApplyRequested extends TLRPC.Update {
        public static int constructor = 0x34568522;
        public ContactApplyInfo apply_info;
        public int date;
        public int unread_count;

        public void readParams(AbstractSerializedData stream, boolean exception) {
            apply_info = ContactApplyInfo.TLdeserialize(stream, stream.readInt32(exception), exception);
            date = stream.readInt32(exception);
            unread_count = stream.readInt32(exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            apply_info.serializeToStream(stream);
            stream.writeInt32(date);
            stream.writeInt32(unread_count);
        }
    }

    // 申请联系人的基础信息 greet 为申请的时候的打招呼信息 from_id 爲用戶信息 for_apply_id 爲這條打招呼信息爲哪條申請交互,id爲此消息的專屬id  state: 0 代表未接收， 1代表1接收，2代表已经过期
    // contactApplyInfo#3b9ae841 for_apply_id:int from_id:Peer id:int greet:string state:int = ContactApplyInfo;
    public static class ContactApplyInfo extends TLObject {
        public static int constructor = 0xbb6edb10;
        public int for_apply_id;
        public TLRPC.Peer from_peer;
        public int id;
        public String greet;
        public int state;
        public int date;
        public int expire;

        public static ContactApplyInfo TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (ContactApplyInfo.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_contacts_link", constructor));
                } else {
                    return null;
                }
            }
            ContactApplyInfo result = new ContactApplyInfo();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            super.serializeToStream(stream);
            stream.writeInt32(constructor);
            stream.writeInt32(for_apply_id);
            from_peer.serializeToStream(stream);
            stream.writeInt32(id);
            stream.writeString(greet);
            stream.writeInt32(state);
            stream.writeInt32(date);
            stream.writeInt32(expire);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            super.readParams(stream, exception);
            for_apply_id = stream.readInt32(exception);
            from_peer = TLRPC.Peer.TLdeserialize(stream, stream.readInt32(exception), exception);
            id = stream.readInt32(exception);
            greet = stream.readString(exception);
            state = stream.readInt32(exception);
            date = stream.readInt32(exception);
            expire = stream.readInt32(exception);
        }
    }

    // 申请的详细打招呼交互信息 date为消息的时间戳，单位 s,
    // greetInfo#fbddb42a from_id:Peer message:string date:int = GreetInfo;
    public static class GreetInfo extends TLObject {
        public static int constructor = 0xfbddb42a;
        public TLRPC.Peer from_peer;
        public String message;
        public int data;

        public static GreetInfo TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (GreetInfo.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in GreetInfo", constructor));
                } else {
                    return null;
                }
            }
            GreetInfo result = new GreetInfo();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            from_peer.serializeToStream(stream);
            stream.writeString(message);
            stream.writeInt32(data);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            from_peer = TLRPC.Peer.TLdeserialize(stream, stream.readInt32(exception), exception);
            message = stream.readString(exception);
            data = stream.readInt32(exception);
        }
    }

    // applyGreetDetail#e7a6499d greets:Vector<GreetInfo> = ApplyGreetDetail;
    public static class ApplyGreetDetail extends TLObject {
        public static int constructor = 0xe7a6499d;
        public ArrayList<GreetInfo> greets = new ArrayList<>();

        public static ApplyGreetDetail TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (ApplyGreetDetail.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in ApplyGreetDetail", constructor));
                } else {
                    return null;
                }
            }
            ApplyGreetDetail result = new ApplyGreetDetail();
            result.readParams(stream, exception);
            return result;
        }


        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(0x1cb5c415);
            int count = greets.size();
            for (int i = 0; i < count; i++) {
                greets.get(i).serializeToStream(stream);
            }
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
                GreetInfo greetInfo = GreetInfo.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (greetInfo == null) {
                    return;
                }
                greets.add(greetInfo);
            }
        }
    }

    public static class ContactsApplyDifference extends TLObject {

        public ArrayList<TLRPC.User> users = new ArrayList<>();
        public ArrayList<TLRPC.Update> otherUpdates = new ArrayList<>();
        public StateConactsApply state;
        public int date;

        public static ContactsApplyDifference TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            ContactsApplyDifference result = null;
            switch (constructor) {
                case 0x4bd1c61a:
                    result = new HC_contacts_apply_differenceEmpty();
                    break;
                case 0x3a2535cf:
                    result = new HC_contacts_apply_difference();
                    break;
                case 0x8689d2c5:
                    result = new HC_contacts_apply_differenceSlice();
                    break;
            }
            if (result == null && exception) {
                throw new RuntimeException(String.format("can't parse magic %x in ContactsApplyDifference", constructor));
            }
            if (result != null) {
                result.readParams(stream, exception);
            }
            return result;
        }
    }

    // updates.contactsApplyDifferenceEmpty#4bd1c61a date:int = updates.ContactsApplyDifference;
    public static class HC_contacts_apply_differenceEmpty extends ContactsApplyDifference {
        public static int constructor = 0x4bd1c61a;


        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            date = stream.readInt32(exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(date);
        }
    }

    // updates.contactsApplyDifference#3a2535cf users:Vector<User> other_updates:Vector<Update> state:updates.State = updates.ContactsApplyDifference;
    public static class HC_contacts_apply_difference extends ContactsApplyDifference {
        public static int constructor = 0x3a2535cf;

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
                TLRPC.User user = TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (user == null) {
                    return;
                }
                users.add(user);
            }
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.Update update = TLRPC.Update.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (update == null) {
                    return;
                }
                otherUpdates.add(update);
            }
            state = StateConactsApply.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    // updates.contactsApplyDifferenceSlice#8689d2c5 users:Vector<User> other_updates:Vector<Update> intermediate_state:updates.State = updates.ContactsApplyDifference;
    public static class HC_contacts_apply_differenceSlice extends ContactsApplyDifference {
        public static int constructor = 0x8689d2c5;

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
                TLRPC.User user = TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (user == null) {
                    return;
                }
                users.add(user);
            }
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.Update update = TLRPC.Update.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (update == null) {
                    return;
                }
                otherUpdates.add(update);
            }
            state = StateConactsApply.TLdeserialize(stream, stream.readInt32(exception), exception);

        }

    }

    // updates.stateContactsApply#17765890 apply_id:int date:int unread_count:int = updates.State;
    public static class StateConactsApply extends TLObject {
        public static final int constructor = 0x17765890;
        public int apply_id;
        public int date;
        public int unread_count;

        public static StateConactsApply TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (StateConactsApply.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in StateConactsApply", constructor));
                } else {
                    return null;
                }
            }
            StateConactsApply result = new StateConactsApply();
            result.readParams(stream, exception);
            return result;
        }


        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            apply_id = stream.readInt32(exception);
            date = stream.readInt32(exception);
            unread_count = stream.readInt32(exception);
        }
    }

    // 清楚所有的申请
    public static class DeleteAction extends TLObject {
        public static DeleteAction TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            DeleteAction result = null;
            switch (constructor) {
                case 0xaca1657b:
                    result = new DeleteActionClearHistory();
                    break;
                case 0x4c43da18:
                    result = new DeleteActionClearSome();
                    break;
            }
            if (result == null && exception) {
                throw new RuntimeException(String.format("can't parse magic %x in DeleteAction", constructor));
            }
            if (result != null) {
                result.readParams(stream, exception);
            }
            return result;
        }
    }

    // deleteActionClearHistory#85eb1fa8 max_id:int = DeleteAction;
    public static class DeleteActionClearHistory extends DeleteAction {
        public static int constructor = 0x85eb1fa8;
        public int max_id;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(max_id);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            max_id = stream.readInt32(exception);
        }
    }

    // deleteActionClearSome#8df385af id:Vector<int> = DeleteAction;
    public static class DeleteActionClearSome extends DeleteAction {
        public static int constructor = 0x8df385af;
        public ArrayList<Integer> ids = new ArrayList<>();

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(0x1cb5c415);
            int count = ids.size();
            stream.writeInt32(count);
            for (int i = 0; i < count; i++) {
                stream.writeInt32(ids.get(i));
            }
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
                Integer id = stream.readInt32(exception);
                if (id == null && id == 0) {
                    return;
                }
                ids.add(id);
            }
        }
    }

    //////////////////////////end///////////////////////////////
    //申请通过后 向接受方发送的消息(yuan)
    //    messageActionCustomAction#fae69f56 message:string = MessageAction;
    public static class AccessContactApplyMessageAction extends TLRPC.MessageAction {
        public static int constructor = 0x8df385af;
        public String message;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            message = stream.readString(exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(message);
        }
    }


    //users.getFullUserV1#f96241c4 id:InputUser = UserFull;

    //设置用户年龄，性别，爱好，地区，位置
    // sex: 0代表性别 ，1代表男，2 代表女;
    // age 代表年龄,
    // address 代表地区 比如 中国重庆，
    //


    //扩展Userfull extend 里面包括， 性别年龄 {Age: 15, Sex: 1, Address: "中国",Source: 1} //如果是联系人的话 联系人来源
    //userFullV1#75441798 flags:# blocked:flags.0?true phone_calls_available:flags.4?true phone_calls_private:flags.5?true can_pin_message:flags.7?true has_scheduled:flags.12?true user:User about:flags.1?string settings:PeerSettings profile_photo:flags.2?Photo notify_settings:PeerNotifySettings bot_info:flags.3?BotInfo pinned_msg_id:flags.6?int common_chats_count:int folder_id:flags.11?int extend:DataJSON = UserFull;
    public static class CL_user_getFulluser extends TLObject {
        public static int constructor = 0xf96241c4;
        public TLRPC.InputUser inputUser;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.UserFull.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            inputUser.serializeToStream(stream);
        }
    }

    // UserFull 为扩展类型的 userfull, extend 为后续扩展字段
    //account.updateUserFull#6a1ae982 flags:# sex:flags.0?int age:flags.1?int address:flags.2?string extend:flags.3?DataJSON= Bool;
    public static class CL_user_updateUserFull extends TLRPC.Update {
        public static int constructor = 0xd2240a8b;
        //        public static int constructor = 0x6a1ae982;
        public int flags;
        public int sex;
        public int age;
        public String address;
        public TLRPC.TL_dataJSON extend;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Update.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            if ((flags & 1) != 0) {
                stream.writeInt32(sex);
            }
            if ((flags & 2) != 0) {
                stream.writeInt32(age);
            }
            if ((flags & 4) != 0) {
                stream.writeString(address);
            }
            if ((flags & 8) != 0) {
                extend.serializeToStream(stream);
            }
        }
    }

    //扩展Userfull extend 里面包括， 性别年龄 {Age: 15, Sex: 1, Address: "中国",Source: 1} //如果是联系人的话 联系人来源
    //userFullV1#75441798
    // flags:#
    // blocked:flags.0?true
    // phone_calls_available:flags.4?true
    // phone_calls_private:flags.5?true
    // can_pin_message:flags.7?true
    // has_scheduled:flags.12?true
    // user:User
    // about:flags.1?string
    // settings:PeerSettings
    // profile_photo:flags.2?Photo
    // notify_settings:PeerNotifySettings
    // bot_info:flags.3?BotInfo
    // pinned_msg_id:flags.6?int
    // common_chats_count:int
    // folder_id:flags.11?int
    // extend:DataJSON = UserFull;
    public static class CL_userFull_v1 extends TLRPC.UserFull {
        public static int constructor = 0x75441798;
        public TLRPC.TL_dataJSON extend;
        private CL_userFull_v1_Bean extendBean;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            flags = blocked ? (flags | 1) : (flags & ~1);
            flags = phone_calls_available ? (flags | 16) : (flags & ~16);
            flags = phone_calls_private ? (flags | 32) : (flags & ~32);
            flags = can_pin_message ? (flags | 128) : (flags & ~128);
            flags = has_scheduled ? (flags | 4096) : (flags & ~4096);
            stream.writeInt32(flags);
            user.serializeToStream(stream);
            if ((flags & 2) != 0) {
                stream.writeString(about);
            }
            settings.serializeToStream(stream);
            if ((flags & 4) != 0) {
                profile_photo.serializeToStream(stream);
            }
            notify_settings.serializeToStream(stream);
            if ((flags & 8) != 0) {
                bot_info.serializeToStream(stream);
            }
            if ((flags & 64) != 0) {
                stream.writeInt32(pinned_msg_id);
            }
            stream.writeInt32(common_chats_count);
            if ((flags & 2048) != 0) {
                stream.writeInt32(folder_id);
            }
            extend.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            blocked = (flags & 1) != 0;
            phone_calls_available = (flags & 16) != 0;
            phone_calls_private = (flags & 32) != 0;
            can_pin_message = (flags & 128) != 0;
            has_scheduled = (flags & 4096) != 0;
            user = TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception);
            if ((flags & 2) != 0) {
                about = stream.readString(exception);
            }
            settings = TLRPC.TL_peerSettings.TLdeserialize(stream, stream.readInt32(exception), exception);
            if ((flags & 4) != 0) {
                profile_photo = TLRPC.Photo.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            notify_settings = TLRPC.PeerNotifySettings.TLdeserialize(stream, stream.readInt32(exception), exception);
            if ((flags & 8) != 0) {
                bot_info = TLRPC.BotInfo.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if ((flags & 64) != 0) {
                pinned_msg_id = stream.readInt32(exception);
            }
            common_chats_count = stream.readInt32(exception);
            if ((flags & 2048) != 0) {
                folder_id = stream.readInt32(exception);
            }
            extend = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }

        public CL_userFull_v1_Bean getExtendBean() {
            if (extend != null && extend.data != null && extendBean == null) {
                extendBean = GsonUtils.fromJson(extend.data, CL_userFull_v1_Bean.class);
            }
            return extendBean;
        }
    }

    /**
     * 额外用户数据
     */
    public static class CL_userFull_v1_Bean {
        public String address;
        public int age;
        public int birthday;
        public int sex;
        public int source;
        public int user_type;
        public int group_id;
        public String group_name;
        //用户详情页中展示的前4张朋友圈的图片
        public UserAlbumsBean userAlbumsReq;
        //用户是否展示的朋友圈权限
        public boolean moment;
        //cdn vip等级
        public int viplevel;
        //是否已经购买了cdn的vip服务
        public boolean vip;
        //cdn vip的过期时间
        private int vipexpire;

        public boolean needCompletedUserInfor() {
            if (BuildVars.ENABLE_SIGN_UP_USER_GENDER) {
                if (BuildVars.ENABLE_SIGN_UP_USER_DATE_BIRTHDAY) {
                    return birthday == 0 || sex == 0;
                } else {
                    return sex == 0;
                }
            }
            return false;
        }

        public static class UserAlbumsBean {
            /**
             * albums : []
             * code : 0
             * msg : 获取用户相册成功
             */
            public int code;
            public String msg;
            public ArrayList<Albums> albums;
        }

        public static class Albums {
            public String Name;
            public String Thum;
            public int Ext;
        }

        /**
         * 判断cdn vip服务是否可用
         *
         * @return true：可用   false：不可用，需要购买or续费
         */
        public boolean cdnVipIsAvailable() {
            if (vip && vipexpire != 0) {
                return vipexpire >= ConnectionsManager.getInstance(UserConfig.selectedAccount).getCurrentTime();
            }
            return false;
        }
    }

    //清空多端未数目
    //多端同步清空未读书
    //updateResetContactApplyUnread#95780acc max_id:int = Update;
    public static class UpdateResetContactsApplyUnread extends TLRPC.Update {
        public static int constructor = 0x95780acc;
        public int max_id;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            max_id = stream.readInt32(exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(max_id);
        }
    }

    //updateContactApply#f4f6c52b = Update;
    public static class UpdateRegetContactsApplies extends TLRPC.Update {
        public static int constructor = 0xf4f6c52b;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    //fromType#f13481f5 user_id:int from_type:int = FromType;
    public static class FromType extends TLObject {
        public static int constructor = 0xf13481f5;
        public int user_id;
        public int from_type;

        public static FromType TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (FromType.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse constructor %x in FromType", constructor));
                } else {
                    return null;
                }
            }
            FromType result = new FromType();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(user_id);
            stream.writeInt32(from_type);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            user_id = stream.readInt32(exception);
            from_type = stream.readInt32(exception);
        }
    }

    //updates.getContactsApplyDifferenceV2#6dcae3fe apply_id:int total_limit:int date:int hash:long = updates.ContactsApplyDifference;
    public static class GetContactAppliesDifferenceV2 extends TLObject {
        public static int constructor = 0x6dcae3fe;
        public int apply_id;
        public int total_limit;
        public int date;
        public long hash;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return ContactsAppiesDifferenceV2.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(apply_id);
            stream.writeInt32(total_limit);
            stream.writeInt32(date);
            stream.writeInt64(hash);
        }
    }

    //updates.contactsApplyDifferenceV2#601f8430  peerTypes:vector<FromType> users:Vector<User> other_updates:Vector<Update> state:updates.State  hash:long= updates.ContactsApplyDifference;
    public static class ContactsAppiesDifferenceV2 extends TLObject {

        public ArrayList<TLRPC.User> users = new ArrayList<>();
        public ArrayList<TLRPC.Update> otherUpdates = new ArrayList<>();
        public ArrayList<FromType> peerTypes = new ArrayList<>();
        public StateConactsApply state;
        public long hash;

        public static ContactsAppiesDifferenceV2 TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            ContactsAppiesDifferenceV2 result = null;
            switch (constructor) {
                case 0xea056573:
                    result = new HC_contacts_apply_notModified();
                    break;
                case 0x3b48e498:
                    result = new HC_contacts_apply_difference_v2();
                    break;
                case 0xb13fce74:
                    result = new HC_contacts_apply_differenceSlice_v2();
                    break;
            }
            if (result == null && exception) {
                throw new RuntimeException(String.format("can't parse magic %x in ContactsApplyDifference", constructor));
            }
            if (result != null) {
                result.readParams(stream, exception);
            }
            return result;
        }
    }

    //updates.contactsApplyDifferenceV2#3b48e498  peerTypes:vector<FromType> users:Vector<User> other_updates:Vector<Update> state:updates.State  hash:long= updates.ContactsApplyDifference;
    public static class HC_contacts_apply_difference_v2 extends ContactsAppiesDifferenceV2 {
        public static int constructor = 0x3b48e498;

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
                FromType fromType = FromType.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (fromType == null) {
                    return;
                }
                peerTypes.add(fromType);
            }

            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.User user = TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (user == null) {
                    return;
                }
                users.add(user);
            }
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.Update update = TLRPC.Update.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (update == null) {
                    return;
                }
                otherUpdates.add(update);
            }
            state = StateConactsApply.TLdeserialize(stream, stream.readInt32(exception), exception);
            hash = stream.readInt64(exception);
        }

    }

    //updates.contactsApplyDifferenceSliceV2#0xb13fce74 peerTypes:vector<FromType> users:Vector<User> other_updates:Vector<Update> intermediate_state:updates.State hash:long= updates.ContactsApplyDifference;
    public static class HC_contacts_apply_differenceSlice_v2 extends ContactsAppiesDifferenceV2 {
        public static int constructor = 0xb13fce74;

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
                TLRPC.User user = TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (user == null) {
                    return;
                }
                users.add(user);
            }
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TLRPC.Update update = TLRPC.Update.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (update == null) {
                    return;
                }
                otherUpdates.add(update);
            }
            state = StateConactsApply.TLdeserialize(stream, stream.readInt32(exception), exception);

        }

    }

    //updates.contactsApplyDifferenceNotModify#ea056573 date:int = updates.ContactsApplyDifference;
    public static class HC_contacts_apply_notModified extends ContactsAppiesDifferenceV2 {
        public static int constructor = 0xea056573;
        public int date;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            date = stream.readInt32(exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(date);
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/3/26 16:55
     * Description: 获取客服标识头像列表
     */
    public static class TL_getCustomerLables extends TLObject {
        public static int constructor = 0xe72d74aa;

        public long hash;

        @Override
        public TL_CustomerLables deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_CustomerLables.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt64(hash);
        }
    }

    public static class TL_CustomerLable extends TLObject {
        public static int constructor = 0x7f2f04a2;

        public int userType;
        public TLRPC.PhotoSize lableInfo;

        public static TL_CustomerLable TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_CustomerLable.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_CustomerLable", constructor));
                } else {
                    return null;
                }
            }
            TL_CustomerLable result = new TL_CustomerLable();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            userType = stream.readInt32(exception);
            lableInfo = TLRPC.PhotoSize.TLdeserialize(stream, stream.readInt32(exception), exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(userType);
            lableInfo.serializeToStream(stream);
        }
    }


    public static class TL_CustomerLables extends TLObject {

        public static TL_CustomerLables TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            TL_CustomerLables result = null;
            switch (constructor) {
                case 0xc55ed98c:
                    result = new TL_customerLablesNotModified();
                    break;
                case 0xa2694c6d:
                    result = new TL_customerLablesModified();
                    break;
            }
            if (result == null && exception) {
                throw new RuntimeException(String.format("can't parse magic %x in TL_CustomerLables", constructor));
            }
            if (result != null) {
                result.readParams(stream, exception);
            }
            return result;
        }
    }

    public static class TL_customerLablesNotModified extends TL_CustomerLables {
        public static int constructor = 0xc55ed98c;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            super.readParams(stream, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    public static class TL_customerLablesModified extends TL_CustomerLables {
        public static int constructor = 0xa2694c6d;

        public long hash;
        public ArrayList<TL_CustomerLable> lables = new ArrayList<>();

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            super.readParams(stream, exception);
            hash = stream.readInt64(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int size = stream.readInt32(exception);
            for (int i = 0; i < size; i++) {
                TL_CustomerLable lable = TL_CustomerLable.TLdeserialize(stream, stream.readInt32(exception), exception);
                lables.add(lable);
            }
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt64(hash);
            stream.writeInt32(lables.size());
            for (TL_CustomerLable lable : lables) {
                lable.serializeToStream(stream);
            }
        }
    }

    /**********************************************************************************************************************************************************
     /****************************************************************  好友分组  ******************************************************************
     /**********************************************************************************************************************************************************/

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/23 15:44
     * Description: 获取联系人协议
     */
    public static class TL_getContactsV1 extends TLObject {
        public static int constructor = 0x560e4aaa;
        public int hash;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.contacts_Contacts.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(hash);
        }
    }

    public static class TL_contactV1 extends TLRPC.Contact {
        public static int constructor = 0xdf852201;
        public int group_id;
        public String about;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            user_id = stream.readInt32(exception);
            mutual = stream.readBool(exception);
            group_id = stream.readInt32(exception);
            about = stream.readString(exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(user_id);
            stream.writeBool(mutual);
            stream.writeInt32(group_id);
            stream.writeString(about);
        }
    }

    public static class TL_contactsV1 extends TLRPC.contacts_Contacts {
        public static int constructor = 0xf2d42f30;
        public int hash;
        public List<TL_contactsGroupInfo> group_infos = new ArrayList<>();

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            hash = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int i = 0; i < count; i++) {
                contacts.add(TLRPC.Contact.TLdeserialize(stream, stream.readInt32(exception), exception));
            }
            saved_count = stream.readInt32(exception);
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int i = 0; i < count; i++) {
                users.add(TLRPC.User.TLdeserialize(stream, stream.readInt32(exception), exception));
            }
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int i = 0; i < count; i++) {
                group_infos.add(TL_contactsGroupInfo.TLdeserialize(stream, stream.readInt32(exception), exception));
            }
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(hash);
            stream.writeInt32(0x1cb5c415);
            int count = contacts.size();
            stream.writeInt32(count);
            for (int a = 0; a < count; a++) {
                contacts.get(a).serializeToStream(stream);
            }
            stream.writeInt32(saved_count);
            stream.writeInt32(0x1cb5c415);
            count = users.size();
            stream.writeInt32(count);
            for (int a = 0; a < count; a++) {
                users.get(a).serializeToStream(stream);
            }
            stream.writeInt32(0x1cb5c415);
            count = group_infos.size();
            stream.writeInt32(count);
            for (int a = 0; a < count; a++) {
                group_infos.get(a).serializeToStream(stream);
            }
        }
    }

    public static class TL_contactsGroupInfo extends TLObject {
        public static int constructor = 0x14eca2b2;
        public int group_id;
        public String title;
        public int date;
        public int order_id;

        public static TL_contactsGroupInfo TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_contactsGroupInfo.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_contactsGroupInfo", constructor));
                } else {
                    return null;
                }
            }
            TL_contactsGroupInfo result = new TL_contactsGroupInfo();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            group_id = stream.readInt32(exception);
            title = stream.readString(exception);
            date = stream.readInt32(exception);
            order_id = stream.readInt32(exception);
        }
    }

    public static class TL_contactGroupOrderInfo extends TLObject {
        public static int constructor = 0xeb8a574d;
        public int group_id;
        public int order_id;

        public static TL_contactGroupOrderInfo TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_contactGroupOrderInfo.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_contactGroupOrderInfo", constructor));
                } else {
                    return null;
                }
            }
            TL_contactGroupOrderInfo result = new TL_contactGroupOrderInfo();
            result.readParams(stream, exception);
            return result;
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(group_id);
            stream.writeInt32(order_id);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            group_id = stream.readInt32(exception);
            order_id = stream.readInt32(exception);
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/23 15:07
     * Description: 创建联系人分组
     */
    public static class TL_createGroup extends TLObject {
        public static int constructor = 0x6c93098c;
        public long random_id;
        public String title;
        public List<TLRPC.InputUser> users = new ArrayList<>();

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_contactsGroupInfo.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt64(random_id);
            stream.writeString(title);
            stream.writeInt32(0x1cb5c415);
            stream.writeInt32(users.size());
            for (TLRPC.InputUser inputUser : users) {
                inputUser.serializeToStream(stream);
            }
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/23 15:32
     * Description: 设置或者修改用的分组
     */
    public static class TL_setUserGroup extends TLObject {
        public static int constructor = 0xcc76d979;
        public int group_id;
        public List<TLRPC.InputPeer> users = new ArrayList<>();

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(group_id);
            stream.writeInt32(0x1cb5c415);
            stream.writeInt32(users.size());
            for (TLRPC.InputPeer inputPeer : users) {
                inputPeer.serializeToStream(stream);
            }
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/23 15:36
     * Description: 扩展 InputPeer类型,first_name 为修改的昵称
     */
    public static class TL_inputPeerUserChange extends TLRPC.InputPeer {
        public static int constructor = 0xf6835834;

        public String fist_name;

        public void readParams(AbstractSerializedData stream, boolean exception) {
            user_id = stream.readInt32(exception);
            access_hash = stream.readInt64(exception);
            fist_name = stream.readString(exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(user_id);
            stream.writeInt64(access_hash);
            stream.writeString(fist_name);
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/23 15:39
     * Description: 更改分组名字
     */
    public static class TL_changeGroupName extends TLObject {
        public static int constructor = 0x2dfcd198;
        public int group_id;
        public String title;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(group_id);
            stream.writeString(title);
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/23 15:41
     * Description: 修改分组序列
     */
    public static class TL_changeGroupOrder extends TLObject {
        public static int constructor = 0xbf5d33c2;
        public List<TL_contactGroupOrderInfo> group_orders = new ArrayList<>();

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(0x1cb5c415);
            stream.writeInt32(group_orders.size());
            for (TL_contactGroupOrderInfo info : group_orders) {
                info.serializeToStream(stream);
            }
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/23 15:43
     * Description: 删除联系人分组
     */
    public static class TL_deleteGroup extends TLObject {
        public static int constructor = 0x780ef6c6;
        public int group_id;

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(group_id);
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/7/1 15:54
     * Description: 批量删除联系人分组
     */
    public static class TL_deleteGroups extends TLObject {
        public static int constructor = 0xaa6c0e2b;
        public List<Integer> group_ids = new ArrayList<>();

        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TLRPC.Bool.TLdeserialize(stream, constructor, exception);
        }

        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(0x1cb5c415);
            stream.writeInt32(group_ids.size());
            for (Integer i : group_ids) {
                stream.writeInt32(i);
            }
        }
    }

    /**
     * Copyright (C), 2020,
     * <p>
     * Author : X
     * CreateDate: 2020/6/24 17:25
     * Description: 好友分组变动 多端同步协议
     */
    public static class TL_updateContactGroups extends TLRPC.Update {
        public static int constructor = 0x1324abe2;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
        }
    }

    /**********************************************************************************************************************************************************
     /****************************************************************  互攻富文本通知  ******************************************************************
     /**********************************************************************************************************************************************************/

    public static class NotifyMsg extends TLObject {

        public int seq;

        public static NotifyMsg TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            NotifyMsg result = null;
            switch (constructor) {
                case 0x71b2a33f:
                    result = new NotifyMsgText();
                    break;
                case 0x3799cbf2:
                    result = new NotifyMsgInputMedia();
                    break;
                case 0x65a80941:
                    result = new NotifyMsgMedia();
                    break;
            }
            if (result == null && exception) {
                throw new RuntimeException(String.format("can't parse magic %x in InputMedia", constructor));
            }
            if (result != null) {
                result.readParams(stream, exception);
            }
            return result;
        }

    }


    public static class NotifyMsgText extends NotifyMsg {
        public int constructor = 0x71b2a33f;
        public String msg;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(seq);
            stream.writeString(msg);
        }


        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            seq = stream.readInt32(exception);
            msg = stream.readString(exception);
        }
    }


    public static class NotifyMsgInputMedia extends NotifyMsg {
        public int constructor = 0x3799cbf2;
        public TLRPC.InputMedia media;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(seq);
            if (media != null) {
                media.serializeToStream(stream);
            }
        }


        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            seq = stream.readInt32(exception);
            media = TLRPC.InputMedia.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }


    public static class NotifyMsgMedia extends NotifyMsg {
        public int constructor = 0x65a80941;
        public TLRPC.MessageMedia media;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(seq);
            if (media != null) {
                media.serializeToStream(stream);
            }
        }


        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            seq = stream.readInt32(exception);
            media = TLRPC.MessageMedia.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    //messages.editMessageMedia#515aa80b peer:InputPeer id:int media:InputMedia = Updates;
    public static class TL_EditMessageMedia extends TLRPC.Updates {
        public int constructor = 0x515aa80b;
        public TLRPC.InputPeer peer;
        public int id;                      // 消息id
        public TLRPC.InputMedia media;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            peer.serializeToStream(stream);
            stream.writeInt32(id);
            media.serializeToStream(stream);
        }


        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            peer = TLRPC.InputPeer.TLdeserialize(stream, stream.readInt32(exception), exception);
            id = stream.readInt32(exception);
            media = TLRPC.InputMedia.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }

    //inputMediaSysNotify#4f7a71ab source_code:int business_code:int texts:Vector<NotifyMsg> medias:Vector<NotifyMsg> users:Vector<int> data:DataJSON = InputMedia;
    public static class InputMediaSysNotify extends TLRPC.InputMedia {
        public int constructor = 0x4f7a71ab;
        public int source_code;
        public int business_code;
        public ArrayList<NotifyMsg> texts = new ArrayList<>();
        public ArrayList<NotifyMsg> medias = new ArrayList<>();
        public ArrayList<Integer> users = new ArrayList<>();
        public TLRPC.TL_dataJSON data;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(source_code);
            stream.writeInt32(business_code);
            if (texts != null) {
                stream.writeInt32(0x1cb5c415);
                int size = texts.size();
                stream.writeInt32(size);
                for (NotifyMsg notifyMsg : texts) {
                    notifyMsg.serializeToStream(stream);
                }
            }
            if (medias != null) {
                stream.writeInt32(0x1cb5c415);
                int size = medias.size();
                stream.writeInt32(size);
                for (NotifyMsg notifyMsg : medias) {
                    notifyMsg.serializeToStream(stream);
                }
            }
            if (users != null) {
                stream.writeInt32(0x1cb5c415);
                int count = users.size();
                stream.writeInt32(count);
                for (int i = 0; i < count; i++) {
                    stream.writeInt32(users.get(i));
                }
            }
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            source_code = stream.readInt32(exception);
            business_code = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                NotifyMsg object = NotifyMsg.TLdeserialize(stream, stream.readInt32(exception), exception);
//                Integer id = stream.readInt32(exception);
//                if (id == null && id == 0) {
//                    return;
//                }
                texts.add(object);
            }
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                NotifyMsg object = NotifyMsg.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    return;
                }
                medias.add(object);
            }

            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                Integer id = stream.readInt32(exception);
                if (id == null && id == 0) {
                    return;
                }
                users.add(id);
            }
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }


    //messageMediaSysNotify#5098eac1 source_code:int business_code:int texts:Vector<NotifyMsg> medias:Vector<NotifyMsg> users:Vector<int> data:DataJSON = MessageMedia;
    public static class TL_messageMediaSysNotify extends TLRPC.MessageMedia {
        public static int constructor = 0x5098eac1;
        public int source_code;
        public int business_code;
        public ArrayList<NotifyMsg> texts = new ArrayList<>();
        public ArrayList<NotifyMsg> medias = new ArrayList<>();
        public ArrayList<Integer> users = new ArrayList<>();
        public TLRPC.TL_dataJSON data;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(source_code);
            stream.writeInt32(business_code);
            if (texts != null) {
                stream.writeInt32(0x1cb5c415);
                int size = texts.size();
                stream.writeInt32(size);
                for (NotifyMsg notifyMsg : texts) {
                    notifyMsg.serializeToStream(stream);
                }
            }
            if (medias != null) {
                stream.writeInt32(0x1cb5c415);
                int size = medias.size();
                stream.writeInt32(size);
                for (NotifyMsg notifyMsg : medias) {
                    notifyMsg.serializeToStream(stream);
                }
            }
            if (users != null) {
                stream.writeInt32(0x1cb5c415);
                int count = users.size();
                stream.writeInt32(count);
                for (int i = 0; i < count; i++) {
                    stream.writeInt32(users.get(i));
                }
            }
            data.serializeToStream(stream);
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            source_code = stream.readInt32(exception);
            business_code = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                NotifyMsg object = NotifyMsg.TLdeserialize(stream, stream.readInt32(exception), exception);
/*                Integer id = stream.readInt32(exception);
                if (id == null && id == 0) {
                    return;
                }*/
                texts.add(object);
            }
            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                NotifyMsg object = NotifyMsg.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    return;
                }
                medias.add(object);
            }

            magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                Integer id = stream.readInt32(exception);
                if (id == null && id == 0) {
                    return;
                }
                users.add(id);
            }
            data = TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
        }
    }
}
