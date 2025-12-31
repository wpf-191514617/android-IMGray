package im.rightkinghts.tgnet;

import androidx.annotation.NonNull;

import java.util.ArrayList;

import im.rightkinghts.ui.fragments.DiscoveryFragment;

/**
 * @author: S
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/7/21 14:39
 * @last-modified-date: 2021/7/21 14:39
 * @description: 协议
 */
public class TLRPC2 {

    /************************************************************ ↓ 发现页顶部Banner ↓ ****************************************************************/
    /**
     * 获取{@link DiscoveryFragment}中顶部的banner
     */
    public static class TL_GetCarouselMap extends TLObject {
        public static int constructor = 0xc67b9313;

        public int version;

        @Override
        public TL_CarouselMapAbs deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_CarouselMapAbs.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeInt32(version);
        }
    }

    /**
     * 具体的轮播图数据
     */
    public static class TL_AdPicture extends TLObject {
        public static int constructor = 0xde9c089d;
        //图片地址
        public String url;
        //外部跳转地址
        public String outer_url;
        //内部跳转地址，服务端已区分不同平台返回
        public String inner_url;

        public static TL_AdPicture TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_AdPicture.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("------->can't parse magic %x in TL_AdPicture", constructor));
                } else {
                    return null;
                }
            }
            TL_AdPicture ad = new TL_AdPicture();
            ad.readParams(stream, exception);
            return ad;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            url = stream.readString(exception);
            outer_url = stream.readString(exception);
            inner_url = stream.readString(exception);
        }
    }

    /**
     * 轮播图请求返回数据
     */
    public abstract static class TL_CarouselMapAbs extends TLObject {

        public static TL_CarouselMapAbs TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            TL_CarouselMapAbs result = null;
            switch (constructor) {
                case 0x492386c6:
                    result = new TL_CarouselMapEmpty();
                    break;
                case 0x990790ac:
                    result = new TL_CarouselMapNotModify();
                    break;
                case 0xcd43b92c:
                    result = new TL_CarouselMap();
                    break;
            }
            if (result == null && exception) {
                throw new RuntimeException(String.format("can't parse magic %x in TL_CarouselMapAbs", constructor));
            }
            result.readParams(stream, exception);
            return result;
        }
    }

    /**
     * 轮播图请求返回数据——空数据
     */
    public static class TL_CarouselMapEmpty extends TL_CarouselMapAbs {
        public static int constructor = 0x492386c6;
    }

    /**
     * 轮播图请求返回数据——数据未更改
     */
    public static class TL_CarouselMapNotModify extends TL_CarouselMapAbs {
        public static int constructor = 0x990790ac;

        public int version;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            version = stream.readInt32(exception);
        }
    }

    /**
     * 轮播图请求返回数据——有数据
     */
    public static class TL_CarouselMap extends TL_CarouselMapAbs {
        public static int constructor = 0xcd43b92c;

        public int version;
        public ArrayList<TL_AdPicture> sources;

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            version = stream.readInt32(exception);
            int magic = stream.readInt32(exception);
            if (magic != 0x1cb5c415) {
                if (exception) {
                    throw new RuntimeException(String.format("wrong Vector magic, got %x", magic));
                }
                return;
            }
            int count = stream.readInt32(exception);
            for (int a = 0; a < count; a++) {
                TL_AdPicture object = TL_AdPicture.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    break;
                }
                if (sources == null) {
                    sources = new ArrayList<>();
                }
                sources.add(object);
            }
        }
    }
    /************************************************************ ↑ 发现页顶部Banner ↑ ****************************************************************/


    /**
     * 轮播图请求返回数据——有数据
     */
    public static class TL_GetLoginUrl extends TLObject {
        public static int constructor = 0xd0085e70;

        public String app_code;

        @Override
        public TL_LoginUrlInfo deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_LoginUrlInfo.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(app_code);
        }
    }

    /**
     * 轮播图请求返回数据——有数据
     */
    public static class TL_LoginUrlInfo extends TLObject {
        public static int constructor = 0x658096c2;

        public String url;

        public static TL_LoginUrlInfo TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_LoginUrlInfo.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("------->can't parse magic %x in TL_LoginUrlInfo", constructor));
                } else {
                    return null;
                }
            }
            TL_LoginUrlInfo ad = new TL_LoginUrlInfo();
            ad.readParams(stream, exception);
            return ad;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            url = stream.readString(exception);
        }
    }

    /**
     * 发现页额外数据配置
     */
    public static class TL_GetDiscoveryPageSetting extends TLObject {
        public static int constructor = 0xcd41306a;

        public String tag;

        @Override
        public TLObject deserializeResponse(AbstractSerializedData stream, int constructor, boolean exception) {
            return TL_DiscoveryPageSetting.TLdeserialize(stream, constructor, exception);
        }

        @Override
        public void serializeToStream(AbstractSerializedData stream) {
            stream.writeInt32(constructor);
            stream.writeString(tag);
        }
    }

    public static class TL_DiscoveryPageSetting extends TLObject {
        public static int constructor = 0x246fa622;

        private ArrayList<TL_DiscoveryPageSetting_GM> g;
        private ArrayList<TL_DiscoveryPageSetting_SM> s;

        public static TL_DiscoveryPageSetting TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_DiscoveryPageSetting.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_DiscoveryPageSetting", constructor));
                } else {
                    return null;
                }
            }
            TL_DiscoveryPageSetting result = new TL_DiscoveryPageSetting();
            result.readParams(stream, exception);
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
                TL_DiscoveryPageSetting_GM object = TL_DiscoveryPageSetting_GM.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    break;
                }
                if (g == null) {
                    g = new ArrayList<>();
                }
                g.add(object);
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
                TL_DiscoveryPageSetting_SM object = TL_DiscoveryPageSetting_SM.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (object == null) {
                    break;
                }
                if (s == null) {
                    s = new ArrayList<>();
                }
                s.add(object);
            }
        }

        @NonNull
        public ArrayList<TL_DiscoveryPageSetting_GM> getG() {
            return g == null ? g = new ArrayList<>() : g;
        }

        @NonNull
        public ArrayList<TL_DiscoveryPageSetting_SM> getS() {
            return s == null ? s = new ArrayList<>() : s;
        }
    }

    public static class TL_DiscoveryPageSetting_GM extends TLObject {
        public static int constructor = 0x4643e564;

        public int no;
        private String pic;
        private String url;

        public static TL_DiscoveryPageSetting_GM TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_DiscoveryPageSetting_GM.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_DiscoveryPageSetting_GM", constructor));
                } else {
                    return null;
                }
            }
            TL_DiscoveryPageSetting_GM result = new TL_DiscoveryPageSetting_GM();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            no = stream.readInt32(exception);
            pic = stream.readString(exception);
            url = stream.readString(exception);
        }

        @NonNull
        public String getPic() {
            return pic == null ? pic = "" : pic;
        }

        @NonNull
        public String getUrl() {
            return url == null ? url = "" : url;
        }
    }

    public static class TL_DiscoveryPageSetting_SM extends TLObject {
        public static int constructor = 0xf087e8b7;

        public int no;
        private String title;
        private String logo;
        private String url;

        public static TL_DiscoveryPageSetting_SM TLdeserialize(AbstractSerializedData stream, int constructor, boolean exception) {
            if (TL_DiscoveryPageSetting_SM.constructor != constructor) {
                if (exception) {
                    throw new RuntimeException(String.format("can't parse magic %x in TL_DiscoveryPageSetting_SM", constructor));
                } else {
                    return null;
                }
            }
            TL_DiscoveryPageSetting_SM result = new TL_DiscoveryPageSetting_SM();
            result.readParams(stream, exception);
            return result;
        }

        @Override
        public void readParams(AbstractSerializedData stream, boolean exception) {
            no = stream.readInt32(exception);
            title = stream.readString(exception);
            logo = stream.readString(exception);
            url = stream.readString(exception);
        }

        @NonNull
        public String getTitle() {
            return title == null ? title = "" : title;
        }

        @NonNull
        public String getLogo() {
            return logo == null ? logo = "" : logo;
        }

        @NonNull
        public String getUrl() {
            return url == null ? url = "" : url;
        }
    }
}
