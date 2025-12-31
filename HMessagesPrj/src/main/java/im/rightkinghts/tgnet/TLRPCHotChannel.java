package im.rightkinghts.tgnet;

import java.util.ArrayList;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/3/29 9:48 AM
 * @last-modify-date: 2021/3/29 9:48 AM
 * @description: 发现页面中的热群推荐
 */
public class TLRPCHotChannel {


    public static class TL_GetHotGroups extends TLObject {
        public static int constructor = 0x7fe08376;
        public int hash;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_HotGroups.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(hash);
        }
    }

    public static class TL_HotGroups extends TLObject {
        public static int constructor = 0x36ea47b9;
        private ArrayList<TLRPC.Chat> chats;
        private ArrayList<TL_HotGroupAbout> peers;
        public int hash;

        public static TL_HotGroups TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_HotGroups.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("------->can't parse magic %x in TL_HotGroups", constructor));
                } else {
                    return null;
                }
            }
            TL_HotGroups order = new TL_HotGroups();
            order.readParams(stream, exception);
            return order;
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
                TLRPC.Chat object = TLRPC.Chat.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    break;
                }
                if (chats == null) {
                    chats = new ArrayList<>();
                }
                chats.add(object);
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
                TL_HotGroupAbout object = TL_HotGroupAbout.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    break;
                }
                if (peers == null) {
                    peers = new ArrayList<>();
                }
                peers.add(object);
            }
            hash = stream.readInt32(exception);
        }

        public ArrayList<TLRPC.Chat> getChats() {
            return chats == null ? chats = new ArrayList<>() : chats;
        }

        public ArrayList<TL_HotGroupAbout> getPeers() {
            return peers == null ? peers = new ArrayList<>() : peers;
        }
    }

    public static class TL_HotGroupAbout extends TLObject {
        public static int constructor = 0x7122fed1;

        public int channelId;
        public String about;
        public String groupType;

        public static TL_HotGroupAbout TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_HotGroupAbout.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("------->can't parse magic %x in TL_HotGroupAbout", constructor));
                } else {
                    return null;
                }
            }
            TL_HotGroupAbout order = new TL_HotGroupAbout();
            order.readParams(stream, exception);
            return order;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            channelId = stream.readInt32(exception);
            about = stream.readString(exception);
            groupType = stream.readString(exception);
        }
    }

    public static class TL_HotGroupsNotModify extends TLObject {
        public static int constructor = 0x1e2d4be0;
    }
}
