package im.rightkinghts.javaBean.fc;

import java.io.Serializable;

/**
 * 位置相关信息
 */
public class FcLocationInfoBean implements Serializable {
    private double Longitude;//经度
    private double Latitude;//纬度
    private String LocationName;//位置名称
    private String LocationAddress;//具体位置
    private String LocationCity;//城市

    public FcLocationInfoBean(double longitude, double latitude, String locationName, String locationAddress,String locationCity) {
        Longitude = longitude;
        Latitude = latitude;
        LocationName = locationName;
        LocationAddress = locationAddress;
        this.LocationCity = locationCity;
    }

    public double getLongitude() {
        return Longitude;
    }

    public void setLongitude(double longitude) {
        Longitude = longitude;
    }

    public double getLatitude() {
        return Latitude;
    }

    public void setLatitude(double latitude) {
        Latitude = latitude;
    }

    public String getLocationName() {
        return LocationName;
    }

    public void setLocationName(String locationName) {
        LocationName = locationName;
    }

    public String getLocationAddress() {
        return LocationAddress;
    }

    public void setLocationAddress(String locationAddress) {
        LocationAddress = locationAddress;
    }

    public String getLocationCity() {
        return LocationCity;
    }

    public void setLocationCity(String locationCity) {
        LocationCity = locationCity;
    }

    @Override
    public String toString() {
        return "FcLocationInfoBean{" +
                "Longitude=" + Longitude +
                ", Latitude=" + Latitude +
                ", LocationName='" + LocationName + '\'' +
                ", LocationAddress='" + LocationAddress + '\'' +
                ", LocationCity='" + LocationCity + '\'' +
                '}';
    }
}
