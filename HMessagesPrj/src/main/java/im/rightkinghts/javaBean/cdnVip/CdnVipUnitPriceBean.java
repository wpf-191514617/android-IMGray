package im.rightkinghts.javaBean.cdnVip;

import androidx.annotation.NonNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 *
 *
 * @last-modifier: S
 * @version: 1.0
 * @create-date: 2021/3/8 2:56 PM
 * @last-modify-date: 2021/3/8 2:56 PM
 * @description: Cdn Vip中的用户单价信息
 */
public class CdnVipUnitPriceBean {

    /**
     * CdnPrice : [{"level":1,"price":1000}]
     */
    private List<UnitPriceBean> CdnPrice;

    @NonNull
    public List<UnitPriceBean> getCdnPrice() {
        return CdnPrice == null ? CdnPrice = new ArrayList<>() : CdnPrice;
    }

    public static class UnitPriceBean {
        /**
         * level : 1
         * price : 1000
         */
        //vip等级
        private int level;
        //单位：分
        private double price;

        public int getLevel() {
            return level;
        }

        public double getPrice() {
            return price;
        }

        /**
         * 获取标准金额，以 元 为单位
         *
         * @param scale 小数点后保留的位数
         */
        public String getPriceStandard(int scale) {
            return new BigDecimal(price + "").divide(new BigDecimal("100")).setScale(2, RoundingMode.HALF_DOWN).toString();
        }
    }
}
