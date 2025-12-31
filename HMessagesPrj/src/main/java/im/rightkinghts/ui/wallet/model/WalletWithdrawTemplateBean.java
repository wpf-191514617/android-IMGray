package im.rightkinghts.ui.wallet.model;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import im.rightkinghts.messenger.FileLog;
import im.rightkinghts.ui.utils.number.NumberUtil;


public class WalletWithdrawTemplateBean implements Comparable<WalletWithdrawTemplateBean> {

    private static final String TAG = "WalletWithdrawTemplateBean";

    public static final String TYPE_INPUT = "input";
    public static final String TYPE_TEXTARE = "textare";
    public static final String TYPE_PICTURE = "img";
    public static final String TYPE_SELECT = "select";


    @NonNull
    public static List<WalletWithdrawTemplateBean> recreateData(List<WalletWithdrawTemplateBean> data, WalletPaymentBankCardBean orginCardData) {
        List<WalletWithdrawTemplateBean> newData = new ArrayList<>();
        if (data != null) {
            for (WalletWithdrawTemplateBean b : data) {
                if (b != null && b.isEnable()) {
                    if (orginCardData != null) {
                        Object orginValue = orginCardData.getInfoMap().get(b.getParamName());
                        if (orginValue != null) {
                            if (b.isTypeInputText()) {
                                b.setTextInput(orginValue.toString());
                            } else if (b.isTypeSelect()) {
                                for (int i = 0; i < b.getDictList().size(); i++) {
                                    DictItemBean dib = b.getDictList().get(i);
                                    if (dib.getDictValue().equals(orginValue.toString())) {
                                        b.setSelectIndex(i);
                                        break;
                                    }
                                }
                            } else if (b.isTypePicture()) {
                                try {
                                    if (orginValue instanceof JSONArray && ((JSONArray) orginValue).size() == b.getPictureCount()) {
                                        b.pictureArray = new PictureBean[((JSONArray) orginValue).size()];
                                        for (int i = 0; i < ((JSONArray) orginValue).size(); i++) {
                                            Object oj = ((JSONArray) orginValue).get(i);
                                            if (oj != null) {
                                                b.setPictureOriginUrl(i, oj.toString());
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    FileLog.e(TAG, "recreat error when picture", e);
                                }
                            }
                        }
                    }
                    newData.add(b);
                }
            }
        }
        Collections.sort(newData);
        return newData;
    }

    public static String createInfoJson(List<WalletWithdrawTemplateBean> templateData) {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        for (int i = 0; i < templateData.size(); i++) {
            WalletWithdrawTemplateBean t = templateData.get(i);
            if (t != null) {
                builder.append("\"").append(t.getParamName()).append("\":");
                if (t.isTypeInputText()) {
                    builder.append("\"").append(t.getTextInput()).append("\"");
                } else if (t.isTypeSelect()) {
                    DictItemBean di = t.getSelectDictItem();
                    if (di != null) {
                        builder.append("\"").append(di.getDictValue()).append("\"");
                    }
                } else if (t.isTypePicture()) {
                    String[] arr = t.getPictureUrlArray();
                    if (arr.length == t.getPictureCount()) {
                        builder.append("[");
                        for (int j = 0; j < arr.length; j++) {
                            builder.append("\"").append(arr[j]).append("\"");
                            if (j != arr.length - 1) {
                                builder.append(",");
                            }
                        }
                        builder.append("]");
                    }
                }
                if (i != templateData.size() - 1) {
                    builder.append(",");
                }
            }
        }
        builder.append("}");
        return builder.toString();
    }


    /**
     * explan : Europe
     * displayName : Europe
     * enable : 1
     * count : 1
     * id : 1
     * paramName : Europe
     * templateId : 1
     * type : input
     * dictType : 1_Europe
     */

    private int id;
    //排序order
    private String orderNum;
    //前端显示的名称
    private String displayName;
    //描述信息
    private String explan;
    //是否启用 1启用
    private String enable;
    //组件个数,这个字段是给 img用的,有时候 img可能要传很多个图片
    private String count;
    //参数key
    private String paramName;
    //模板id
    private String templateId;
    //类型 input：文本框  img：图片  select：下拉框  textare：文本域
    private String type;
    //类型为 select的时候 关心这个
    private String dictType;
    //类型为 //select的时候 会把这个list带回来
    private List<DictItemBean> dictList;
    //dictList是否已经过滤的标志
    private boolean dictListDataIsRecreated;


    //以下仅供app使用
    //当 type为input 或 textare ,用户输入的文本信息
    private String textInput;

    //当 type为select时,选择的dictList列表中的下标
    private int selectIndex = -1;
    //当 type为select时,选择的dictList列表中的item
    private DictItemBean selectDictItem;

    //当 type为img时,已经选择的图片路径
    private PictureBean[] pictureArray;


    public boolean isTypeInputText() {
        return TYPE_INPUT.equals(type) || TYPE_TEXTARE.equals(type);
    }

    public boolean isTypeSelect() {
        return TYPE_SELECT.equals(type);
    }

    public boolean isTypePicture() {
        return TYPE_PICTURE.equals(type);
    }

    @NonNull
    public String getDisplayName() {
        return displayName == null ? "" : displayName;
    }

    @NonNull
    public String getExplan() {
        if (TextUtils.isEmpty(explan)) {
            if (isTypeSelect()) {
                explan = "please select";
            } else if (isTypePicture()) {
                explan = "please upload picture";
            } else {
                explan = "please enter";
            }
        }
        return explan;
    }

    @NonNull
    public String getParamName() {
        return paramName == null ? "" : paramName;
    }

    public int getTemplateId() {
        if (NumberUtil.isNumber(templateId)) {
            return Integer.parseInt(templateId);
        }
        return 0;
    }

    @NonNull
    public String getOrderNum() {
        return orderNum == null ? "" : orderNum;
    }

    @NonNull
    public List<DictItemBean> getDictList() {
        if (dictList != null && !dictListDataIsRecreated) {
            List<DictItemBean> co = new ArrayList<>(dictList);
            dictList.clear();
            for (DictItemBean b : co) {
                if (b != null && b.isEnable()) {
                    dictList.add(b);
                }
            }
            dictListDataIsRecreated = true;
        }
        return dictList == null ? new ArrayList<>() : dictList;
    }

    public boolean isEnable() {
        return "1".endsWith(enable);
    }


    public void setTextInput(String textInput) {
        if (isTypeInputText()) {
            this.textInput = textInput;
        }
    }

    @Nullable
    public String getTextInput() {
        return textInput;
    }


    @Nullable
    public DictItemBean getSelectDictItem() {
        if (selectDictItem == null && selectIndex >= 0 && selectIndex < getDictList().size()) {
            selectDictItem = getDictList().get(selectIndex);
        }
        return selectDictItem;
    }

    public void setSelectIndex(int selectIndex) {
        if (!isTypeSelect()) return;
        this.selectIndex = selectIndex;
    }


    public int getPictureCount() {
        return isTypePicture() && NumberUtil.isNumber(count) ? Integer.parseInt(count) : 0;
    }

    @Nullable
    public PictureBean[] getPictureArray() {
        return pictureArray;
    }

    @Nullable
    public PictureBean getPictureBeanIndex(int index) {
        return pictureArray != null && index >= 0 && index < pictureArray.length ? pictureArray[index] : null;
    }

    public boolean checkNeedToUploadPictureByIndex(int index, boolean isAddNew) {
        PictureBean pb = getPictureBeanIndex(index);
        if (pb != null) {
            return pb.checkNeedToUploadPictureByIndex(isAddNew);
        }
        return false;
    }

    public void setPicturePath(int index, String path) {
        if (!isTypePicture()) return;
        if (pictureArray == null) {
            pictureArray = new PictureBean[getPictureCount()];
        }
        PictureBean pb = getPictureBeanIndex(index);
        if (pb == null) {
            pb = new PictureBean();
            pictureArray[index] = pb;
        }
        pb.setPath(path);
    }

    public void setPictureUrl(int index, String url) {
        if (!isTypePicture()) return;
        if (pictureArray == null) {
            pictureArray = new PictureBean[getPictureCount()];
        }
        PictureBean pb = getPictureBeanIndex(index);
        if (pb == null) {
            pb = new PictureBean();
            pictureArray[index] = pb;
        }
        pb.setUrl(url);
    }

    private void setPictureOriginUrl(int index, String originUrl) {
        if (!isTypePicture()) return;
        if (pictureArray == null) {
            pictureArray = new PictureBean[getPictureCount()];
        }
        PictureBean pb = getPictureBeanIndex(index);
        if (pb == null) {
            pb = new PictureBean();
            pictureArray[index] = pb;
        }
        pb.setOriginUrl(originUrl);
    }

    @NonNull
    public String getPicturePathByIndex(int index) {
        if (isTypePicture()) {
            PictureBean pb = getPictureBeanIndex(index);
            if (pb != null) {
                return pb.getPath();
            }
        }
        return "";
    }

    public boolean hasPicturePathInIndex(int index) {
        String path = getPicturePathByIndex(index);
        return !TextUtils.isEmpty(path);
    }

    @NonNull
    public String getPictureUrlByIndex(int index) {
        if (isTypePicture()) {
            PictureBean pb = getPictureBeanIndex(index);
            if (pb != null) {
                return pb.getUrl();
            }
        }
        return "";
    }

    public boolean hasPictureDataInIndex(int index, boolean isAddNewAccount) {
        PictureBean pb = getPictureBeanIndex(index);
        if (pb != null) {
            if (isAddNewAccount) {
                return !TextUtils.isEmpty(pb.getPath());
            } else {
                return !TextUtils.isEmpty(pb.getPath()) || (!TextUtils.isEmpty(pb.getOriginUrl()) && pb.getOriginUrl().startsWith("http"));
            }
        }
        return false;
    }

    @NonNull
    public String[] getPictureUrlArray() {
        String[] urlArray = new String[getPictureCount()];
        if (pictureArray != null) {
            for (int i = 0; i < pictureArray.length; i++) {
                PictureBean pb = pictureArray[i];
                if (pb != null) {
                    if (!TextUtils.isEmpty(pb.getUrl())) {
                        urlArray[i] = pb.getUrl();
                    } else {
                        urlArray[i] = pb.getOriginUrl();
                    }
                }
            }
        }
        return urlArray;
    }


    @Override
    public int compareTo(WalletWithdrawTemplateBean o) {
        if (o != null) {
            return getOrderNum().compareTo(o.getOrderNum());
        }
        return 0;
    }


    public static class DictItemBean implements Comparable<DictItemBean> {
        //显示数据
        private String dictLabel;
        //真实数据
        private String dictValue;
        //为1 默认选中
        public int isDefualt;
        //顺序
        public String dictSort;
        //这个可以不关心
        private String dictType;
        //为1 禁用
        private int status;

        @NonNull
        public String getDictLabel() {
            return dictLabel == null ? "" : dictLabel;
        }

        @NonNull
        public String getDictValue() {
            return dictValue == null ? "" : dictValue;
        }

        @NonNull
        public String getDictType() {
            return dictType == null ? "" : dictType;
        }

        @NonNull
        public String getDictSort() {
            return dictSort == null ? "" : dictSort;
        }

        public boolean isEnable() {
            return 0 == status;
        }

        @Override
        public int compareTo(DictItemBean o) {
            if (o != null) {
                return getDictSort().compareTo(o.getDictSort());
            }
            return 0;
        }
    }


    public static class PictureBean {
        private String path;
        private String originUrl;
        private String url;


        public void setPath(String path) {
            this.path = path;
        }

        @NonNull
        public String getPath() {
            return path == null ? "" : path;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        @NonNull
        public String getUrl() {
            return url == null ? "" : url;
        }

        public void setOriginUrl(String originUrl) {
            this.originUrl = originUrl;
        }

        @NonNull
        public String getOriginUrl() {
            return originUrl == null ? "" : originUrl;
        }

        public boolean checkNeedToUploadPictureByIndex(boolean isAddNew) {
            if (isAddNew) {
                return TextUtils.isEmpty(getUrl());
            } else {
                return TextUtils.isEmpty(getUrl()) && !TextUtils.isEmpty(getPath());
            }
        }
    }
}
