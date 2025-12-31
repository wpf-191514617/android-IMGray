package im.rightkinghts.ui.wallet.model;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import im.rightkinghts.messenger.FileLog;

public class BankCardListResBean implements Serializable {

    private int id;
    private String createTime;
    private int supportId;
    private int templateId;
    private int userId;
    private String reactType;
    private String info;

    public String getReactType() {
        return reactType;
    }

    public void setReactType(String reactType) {
        this.reactType = reactType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public int getSupportId() {
        return supportId;
    }

    public void setSupportId(int supportId) {
        this.supportId = supportId;
    }

    public int getTemplateId() {
        return templateId;
    }

    public void setTemplateId(int templateId) {
        this.templateId = templateId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }


    private Map<String, Object> infoMap;


    @NonNull
    public Map<String, Object> getInfoMap() {
        if (infoMap == null && !TextUtils.isEmpty(getInfo())) {
            try {
                infoMap = JSON.parseObject(getInfo(), LinkedHashMap.class);
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        return infoMap == null ? new HashMap<>() : infoMap;
    }

    @NonNull
    public Object getCardNumber() {
        Map<String, Object> map = getInfoMap();
        for (Map.Entry<String, Object> e : map.entrySet()) {
            Object va = e.getValue();
            return va != null ? va : "";
        }
        return "";
    }

    public String getShortCardNumber() {
        String card = getCardNumber() + "";
        if (TextUtils.isEmpty(card)) {
            return "";
        }
        if (card.length() > 4) {
            return card.substring(card.length() - 4);
        }
        return card;
    }

}
