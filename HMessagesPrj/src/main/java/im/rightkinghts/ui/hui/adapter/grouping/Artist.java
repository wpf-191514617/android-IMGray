package im.rightkinghts.ui.hui.adapter.grouping;

import android.os.Parcel;
import android.os.Parcelable;

public class Artist implements Parcelable {

    private int userId;

    public Artist(int userId) {
        this.userId = userId;
    }

    protected Artist(Parcel in) {
        userId = in.readInt();
    }

    public int getUserId() {
        return userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Artist)) {
            return false;
        }
        Artist artist = (Artist) o;
        return userId == artist.getUserId();
    }

    @Override
    public int hashCode() {
        return userId;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(userId);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Artist> CREATOR = new Creator<Artist>() {
        @Override
        public Artist createFromParcel(Parcel in) {
            return new Artist(in);
        }

        @Override
        public Artist[] newArray(int size) {
            return new Artist[size];
        }
    };
}

