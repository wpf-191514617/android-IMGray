package im.rightkinghts.ui.wallet.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import im.rightkinghts.messenger.FileLog;


/**
 * 添加的银行卡或其它信息
 */
public class WalletPaymentBankCardBean implements Parcelable {


    /**
     * createTime : 2022-05-19 17:19:54
     * id : 1
     * supportId : 56
     * templateId : 1
     * userId : 10025556
     * info : {"address":"4","IBAN":"1_IBAN","city":"6","Europe":"0","SWIFT":"2","Bank address":"5","Valid driver's license/passport":["https://wealthextend.huanhuit.com/pub/download?ffid=f72fac0e-37e6-4dac-825d-6e0c141214c9.jpg","https://wealthextend.huanhuit.com/pub/download?ffid=39cbf54d-808d-4e20-9c32-53633055be44.jpg"],"post code":"7"}
     */

    private String createTime;
    public int id;
    public int supportId;
    public int templateId;
    //用户绑定的提现方式信息,字段不固定
    private String info;

    private JSONObject infoJson;
    private Map<String, Object> infoMap;


    public void setInfo(String info) {
        this.info = info;
    }

    public WalletPaymentBankCardBean() {
    }


    public static List<WalletPaymentBankCardBean> createByJson(JSONArray array) {
        List<WalletPaymentBankCardBean> list = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            JSONObject on = array.getJSONObject(i);
            WalletPaymentBankCardBean b = new WalletPaymentBankCardBean();
            b.createTime = on.getString("createTime");
            b.id = on.getInteger("id");
            b.supportId = on.getInteger("supportId");
            b.templateId = on.getInteger("templateId");
            b.info = on.getString("info");
            list.add(b);
        }
        return list;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }


    @NonNull
    public String getInfo() {
        return info == null ? "" : info;
    }

    @NonNull
    public JSONObject getInfoJson() {
        if (infoJson == null && !TextUtils.isEmpty(getInfo())) {
            try {
                infoJson = JSON.parseObject(getInfo());
            } catch (Exception e) {
                FileLog.e(e);
            }
        }
        return infoJson == null ? new JSONObject() : infoJson;
    }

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


    protected WalletPaymentBankCardBean(Parcel in) {
        createTime = in.readString();
        id = in.readInt();
        supportId = in.readInt();
        templateId = in.readInt();
        info = in.readString();
    }

    public static final Creator<WalletPaymentBankCardBean> CREATOR = new Creator<WalletPaymentBankCardBean>() {
        @Override
        public WalletPaymentBankCardBean createFromParcel(Parcel in) {
            return new WalletPaymentBankCardBean(in);
        }

        @Override
        public WalletPaymentBankCardBean[] newArray(int size) {
            return new WalletPaymentBankCardBean[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(createTime);
        dest.writeInt(id);
        dest.writeInt(supportId);
        dest.writeInt(templateId);
        dest.writeString(info);
    }
}
