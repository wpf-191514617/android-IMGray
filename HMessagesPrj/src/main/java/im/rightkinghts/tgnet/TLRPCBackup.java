package im.rightkinghts.tgnet;

import java.util.ArrayList;

/**
 * Copyright (C), 2020
 * <p>
 *
 *
 * @date: 2020/1/6 15:14
 * @description:
 */

public class TLRPCBackup {

    public static class CL_java_simpleConfig extends TLObject {
        public static final int constructor = 0x5a592a6c;
        public int date;
        public int expires;
        public ArrayList<CL_java_ipPortRule> rules = new ArrayList();


        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(date);
            stream.writeInt32(expires);
            int count = rules.size();
            stream.writeInt32(count);
            for (CL_java_ipPortRule rule : rules) {
                rule.serializeToStream(stream);
            }
        }

    }

    public static final class CL_java_ipPortRule extends TLObject {
        public static final int constructor = 0x4679b65f;
        public String phone_prefix_rules;
        public int dc_id;
        public ArrayList<CL_java_ipPort> ips = new ArrayList();

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(phone_prefix_rules);
            stream.writeInt32(dc_id);
            int count = ips.size();
            stream.writeInt32(count);
            for (CL_java_ipPort ip : ips) {
                ip.serializeToStream(stream);
            }

        }
    }


    public static final class CL_java_ipPort extends TLObject {
        public static final int constructor = 0xd433ad73;
        public int ipv4;
        public int port;

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(ipv4);
            stream.writeInt32(port);
        }
    }



}
