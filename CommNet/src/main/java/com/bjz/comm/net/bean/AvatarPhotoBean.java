package com.bjz.comm.net.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;
import java.util.List;

/**
 * 用户头像
 */
public class AvatarPhotoBean implements Parcelable, Serializable {

    private static final long serialVersionUID = 50065690207094374L;
    /**
     * id : 9062842145064206
     * date : 1589003535
     * access_hash : 8687983302024989949
     * small : {"volume_id":-9214309190414744305,"secret":0,"local_id":89003535,"dc_id":0}
     * big : {"volume_id":-9214309177529842417,"secret":0,"local_id":89003535,"dc_id":0}
     * sizes : [{"w":160,"h":160,"type":"a","size":17435,"photoSize_type":"","location":{"volume_id":-9214309190414744305,"secret":0,"local_id":89003535,"dc_id":0}},{"w":320,"h":320,"type":"b","size":56751,"photoSize_type":"","location":{"volume_id":-9214309186119777009,"secret":0,"local_id":89003535,"dc_id":0}},{"w":640,"h":640,"type":"c","size":177008,"photoSize_type":"","location":{"volume_id":-9214309181824809713,"secret":0,"local_id":89003535,"dc_id":0}},{"w":820,"h":820,"type":"d","size":266979,"photoSize_type":"","location":{"volume_id":-9214309177529842417,"secret":0,"local_id":89003535,"dc_id":0}}]
     */
    private long id;
    private int date;
    private long access_hash;
    private SmallBean small;
    private BigBean big;
    private List<SizesBean> sizes;
    private int needSize;

    protected AvatarPhotoBean(Parcel in) {
        id = in.readLong();
        date = in.readInt();
        access_hash = in.readLong();
        needSize = in.readInt();
    }

    public static final Creator<AvatarPhotoBean> CREATOR = new Creator<AvatarPhotoBean>() {
        @Override
        public AvatarPhotoBean createFromParcel(Parcel in) {
            return new AvatarPhotoBean(in);
        }

        @Override
        public AvatarPhotoBean[] newArray(int size) {
            return new AvatarPhotoBean[size];
        }
    };

    public long getSmallVolumeId() {
        if (small != null) {
            return small.getVolume_id();
        }
        return 0;
    }

    public int getSmallLocalId() {
        if (small != null) {
            return small.getLocal_id();
        }
        return 0;
    }

    public int getSmallDcId() {
        if (small != null) {
            return small.getDc_id();
        }
        return 0;
    }

    public int getSmallPhotoSize() {
        if (needSize != 0) {
            return needSize;
        }

        if (sizes == null || sizes.size() == 0) {
            return 0;
        }

        for (SizesBean size : sizes) {
            if (size.location.getVolume_id() == small.getVolume_id()) {
                needSize = size.getSize();
                return needSize;
            }
        }
        return 0;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getDate() {
        return date;
    }

    public void setDate(int date) {
        this.date = date;
    }

    public long getAccess_hash() {
        return access_hash;
    }

    public void setAccess_hash(long access_hash) {
        this.access_hash = access_hash;
    }

    public SmallBean getSmall() {
        return small;
    }

    public void setSmall(SmallBean small) {
        this.small = small;
    }

    public BigBean getBig() {
        return big;
    }

    public void setBig(BigBean big) {
        this.big = big;
    }

    public List<SizesBean> getSizes() {
        return sizes;
    }

    public void setSizes(List<SizesBean> sizes) {
        this.sizes = sizes;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeInt(date);
        dest.writeLong(access_hash);
        dest.writeInt(needSize);
    }


    public static class SmallBean implements Parcelable, Serializable {
        private static final long serialVersionUID = 2251692648208752379L;
        /**
         * volume_id : -9214309190414744305
         * secret : 0
         * local_id : 89003535
         * dc_id : 0
         */

        private long volume_id;
        private int secret;
        private int local_id;
        private int dc_id;

        protected SmallBean(Parcel in) {
            volume_id = in.readLong();
            secret = in.readInt();
            local_id = in.readInt();
            dc_id = in.readInt();
        }

        public static final Creator<SmallBean> CREATOR = new Creator<SmallBean>() {
            @Override
            public SmallBean createFromParcel(Parcel in) {
                return new SmallBean(in);
            }

            @Override
            public SmallBean[] newArray(int size) {
                return new SmallBean[size];
            }
        };

        public long getVolume_id() {
            return volume_id;
        }

        public void setVolume_id(long volume_id) {
            this.volume_id = volume_id;
        }

        public int getSecret() {
            return secret;
        }

        public void setSecret(int secret) {
            this.secret = secret;
        }

        public int getLocal_id() {
            return local_id;
        }

        public void setLocal_id(int local_id) {
            this.local_id = local_id;
        }

        public int getDc_id() {
            return dc_id;
        }

        public void setDc_id(int dc_id) {
            this.dc_id = dc_id;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeLong(volume_id);
            dest.writeInt(secret);
            dest.writeInt(local_id);
            dest.writeInt(dc_id);
        }
    }

    public static class BigBean implements Parcelable, Serializable {
        private static final long serialVersionUID = -316645208024667851L;
        /**
         * volume_id : -9214309177529842417
         * secret : 0
         * local_id : 89003535
         * dc_id : 0
         */

        private long volume_id;
        private int secret;
        private int local_id;
        private int dc_id;

        protected BigBean(Parcel in) {
            volume_id = in.readLong();
            secret = in.readInt();
            local_id = in.readInt();
            dc_id = in.readInt();
        }

        public static final Creator<BigBean> CREATOR = new Creator<BigBean>() {
            @Override
            public BigBean createFromParcel(Parcel in) {
                return new BigBean(in);
            }

            @Override
            public BigBean[] newArray(int size) {
                return new BigBean[size];
            }
        };

        public long getVolume_id() {
            return volume_id;
        }

        public void setVolume_id(long volume_id) {
            this.volume_id = volume_id;
        }

        public int getSecret() {
            return secret;
        }

        public void setSecret(int secret) {
            this.secret = secret;
        }

        public int getLocal_id() {
            return local_id;
        }

        public void setLocal_id(int local_id) {
            this.local_id = local_id;
        }

        public int getDc_id() {
            return dc_id;
        }

        public void setDc_id(int dc_id) {
            this.dc_id = dc_id;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeLong(volume_id);
            dest.writeInt(secret);
            dest.writeInt(local_id);
            dest.writeInt(dc_id);
        }
    }

    public static class SizesBean implements Parcelable, Serializable {
        private static final long serialVersionUID = 8183310654572381066L;
        /**
         * w : 160
         * h : 160
         * type : a
         * size : 17435
         * photoSize_type :
         * location : {"volume_id":-9214309190414744305,"secret":0,"local_id":89003535,"dc_id":0}
         */

        private int w;
        private int h;
        private String type;
        private int size;
        private String photoSize_type;
        private LocationBean location;

        protected SizesBean(Parcel in) {
            w = in.readInt();
            h = in.readInt();
            type = in.readString();
            size = in.readInt();
            photoSize_type = in.readString();
        }

        public static final Creator<SizesBean> CREATOR = new Creator<SizesBean>() {
            @Override
            public SizesBean createFromParcel(Parcel in) {
                return new SizesBean(in);
            }

            @Override
            public SizesBean[] newArray(int size) {
                return new SizesBean[size];
            }
        };

        public int getW() {
            return w;
        }

        public void setW(int w) {
            this.w = w;
        }

        public int getH() {
            return h;
        }

        public void setH(int h) {
            this.h = h;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public String getPhotoSize_type() {
            return photoSize_type;
        }

        public void setPhotoSize_type(String photoSize_type) {
            this.photoSize_type = photoSize_type;
        }

        public LocationBean getLocation() {
            return location;
        }

        public void setLocation(LocationBean location) {
            this.location = location;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(w);
            dest.writeInt(h);
            dest.writeString(type);
            dest.writeInt(size);
            dest.writeString(photoSize_type);
        }

        public static class LocationBean implements Parcelable, Serializable {
            private static final long serialVersionUID = -3354812303345372675L;
            /**
             * volume_id : -9214309190414744305
             * secret : 0
             * local_id : 89003535
             * dc_id : 0
             */

            private long volume_id;
            private int secret;
            private int local_id;
            private int dc_id;

            protected LocationBean(Parcel in) {
                volume_id = in.readLong();
                secret = in.readInt();
                local_id = in.readInt();
                dc_id = in.readInt();
            }

            public static final Creator<LocationBean> CREATOR = new Creator<LocationBean>() {
                @Override
                public LocationBean createFromParcel(Parcel in) {
                    return new LocationBean(in);
                }

                @Override
                public LocationBean[] newArray(int size) {
                    return new LocationBean[size];
                }
            };

            public long getVolume_id() {
                return volume_id;
            }

            public void setVolume_id(long volume_id) {
                this.volume_id = volume_id;
            }

            public int getSecret() {
                return secret;
            }

            public void setSecret(int secret) {
                this.secret = secret;
            }

            public int getLocal_id() {
                return local_id;
            }

            public void setLocal_id(int local_id) {
                this.local_id = local_id;
            }

            public int getDc_id() {
                return dc_id;
            }

            public void setDc_id(int dc_id) {
                this.dc_id = dc_id;
            }

            @Override
            public int describeContents() {
                return 0;
            }

            @Override
            public void writeToParcel(Parcel dest, int flags) {
                dest.writeLong(volume_id);
                dest.writeInt(secret);
                dest.writeInt(local_id);
                dest.writeInt(dc_id);
            }
        }
    }
}
