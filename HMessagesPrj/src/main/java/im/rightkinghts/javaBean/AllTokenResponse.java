package im.rightkinghts.javaBean;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * 获取所有token
 */
public class AllTokenResponse implements Parcelable {
    private String momenttoken;
    private String gametoken;

    public AllTokenResponse(String momenttoken, String gametoken) {
        this.momenttoken = momenttoken;
        this.gametoken = gametoken;
    }

    protected AllTokenResponse(Parcel in) {
        momenttoken = in.readString();
        gametoken = in.readString();
    }

    public static final Creator<AllTokenResponse> CREATOR = new Creator<AllTokenResponse>() {
        @Override
        public AllTokenResponse createFromParcel(Parcel in) {
            return new AllTokenResponse(in);
        }

        @Override
        public AllTokenResponse[] newArray(int size) {
            return new AllTokenResponse[size];
        }
    };

    public String getMomenttoken() {
        return momenttoken;
    }

    public void setMomenttoken(String momenttoken) {
        this.momenttoken = momenttoken;
    }

    public String getGametoken() {
        return gametoken;
    }

    public void setGametoken(String gametoken) {
        this.gametoken = gametoken;
    }

    @Override
    public String toString() {
        return "AllTokenResponse{" +
                "momenttoken='" + momenttoken + '\'' +
                ", gametoken='" + gametoken + '\'' +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(momenttoken);
        dest.writeString(gametoken);
    }
}
