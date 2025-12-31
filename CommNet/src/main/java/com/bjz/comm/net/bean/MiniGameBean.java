package com.bjz.comm.net.bean;

import com.litesuits.orm.db.annotation.PrimaryKey;
import com.litesuits.orm.db.annotation.Table;
import com.litesuits.orm.db.enums.AssignType;

import java.io.Serializable;

/**
 * @description: 小程序实体类
 */
@Table("game_list_all")
public class MiniGameBean implements Serializable {
    /**
     * UUID : ca76dfe1-5c82-40cb-8bf7-76f0b48f45ad
     * Name : TYT
     * Version : 1.0
     * Key : qwer
     * Url : http://qiye01-mini.oss-accelerate.aliyuncs.com/ca76dfe1-5c82-40cb-8bf7-76f0b48f45ad.zip
     * Remark : 小游戏跳一跳
     * MD5 : c3e8880117ea0569fac8b781500314e4
     */
    @PrimaryKey(AssignType.AUTO_INCREMENT)
    private long ID;
    private String UUID;//游戏UUID
    private String Name;//游戏名
    private String Version;//游戏版本号
    private String Key;//游戏解压秘钥
    private String Url;//游戏下载zip包地址
    private String Remark;//游戏描述
    private String MD5;//游戏zip文件的MD5
    private String CoverUrl;//游戏封面
    private int Direction;//1表示固定竖屏，2表示固定横屏
    private String filePath;//拓展字段--------------本地文件路径

    public long getID() {
        return ID;
    }

    public void setID(long ID) {
        this.ID = ID;
    }

    public String getUUID() {
        return UUID;
    }

    public void setUUID(String UUID) {
        this.UUID = UUID;
    }

    public String getName() {
        return Name;
    }

    public void setName(String Name) {
        this.Name = Name;
    }

    public String getVersion() {
        return Version;
    }

    public void setVersion(String Version) {
        this.Version = Version;
    }

    public String getKey() {
        return Key;
    }

    public void setKey(String Key) {
        this.Key = Key;
    }

    public String getUrl() {
        return Url;
    }

    public void setUrl(String Url) {
        this.Url = Url;
    }

    public String getRemark() {
        return Remark;
    }

    public void setRemark(String Remark) {
        this.Remark = Remark;
    }

    public String getMD5() {
        return MD5;
    }

    public void setMD5(String MD5) {
        this.MD5 = MD5;
    }

    public String getCoverUrl() {
        return CoverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        CoverUrl = coverUrl;
    }

    public int getDirection() {
        return Direction;
    }

    public void setDirection(int direction) {
        Direction = direction;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public String toString() {
        return "MiniGameBean{" +
                "ID=" + ID +
                ", UUID='" + UUID + '\'' +
                ", Name='" + Name + '\'' +
                ", Version='" + Version + '\'' +
                ", Key='" + Key + '\'' +
                ", Url='" + Url + '\'' +
                ", Remark='" + Remark + '\'' +
                ", MD5='" + MD5 + '\'' +
                ", CoverUrl='" + CoverUrl + '\'' +
                ", Direction='" + Direction + '\'' +
                ", filePath='" + filePath + '\'' +
                '}';
    }
}
