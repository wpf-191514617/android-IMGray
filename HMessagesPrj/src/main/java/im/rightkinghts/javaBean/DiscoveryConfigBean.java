package im.rightkinghts.javaBean;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: supre
 * @last-modifier: supre
 * @version: 1.0
 * @create-date: 9/4/21 11:17 AM
 * @last-modified-date: 9/4/21 11:17 AM
 * @description:
 */
@Deprecated
public class DiscoveryConfigBean {


    private List<DataBean> Data;
    private DataBean companyData;

    @Nullable
    public DataBean getCompanyData(String compay) {
        if (companyData == null && !TextUtils.isEmpty(compay)) {
            if (Data != null && !Data.isEmpty()) {
                for (int i = 0;  i < Data.size(); i++) {
                    DataBean d = Data.get(i);
                    if (d != null && compay.equals(d.Compay)) {
                        companyData = Data.get(i);
                        break;
                    }
                }

            }
        }
        return companyData;
    }

    public List<DataBean> getData() {
        return Data;
    }

    public void setData(List<DataBean> Data) {
        this.Data = Data;
    }


    public static class DataBean {
        /**
         * CompanyNo : 1
         * Compay : rightkinghts
         * CompanyName : 咔哇
         * G : [{"No":1,"Pic":"https://mchatbaowang.oss-cn-hongkong.aliyuncs.com/%E5%A5%B9.png","Url":"https://www.baidu.com"},{"No":2,"Pic":"https://mchatbaowang.oss-cn-hongkong.aliyuncs.com/%E7%A7%81%E5%AF%86%E6%88%BF%E9%97%B4.png","Url":"https://www.baidu.com"}]
         * S : [{"No":1,"Title":"体育","Url":"http://165.154.20.209/#/home/sport?Token=amuDotesPrO1fIi3XFA+g6Zg+oJ7Nw5jyKfEyc4q5sztbm0IcnsxNElZbt7/jklvFZcucWwDwa9zOqIruKxc1zaN88amg7UR+dBF2vfzfxK1He1StHsChW+qnlZsOTwOsE/kuNqO20V3L1quaa/k7ZDXlS29OBo8QzLihlnZgZEpiedhTFfistZwbVgJjF1yluZ0RZbQJu6JqIWVwtz/OSZylpiKIdSYwKthZSPnjXFYyXS5RADwnP+bMIThN4ygc/iYDL0fqWYs5bf7Iwo2sr29T/6QtIf0Ha1qXFDBgwh4U8QlkV7RpxsI3lkGFp9uEFMKVla4hYCGFuF9vmOdnrlO3CskLIAkQh2QkZmXVWuiiY+UiJ3f7TXJB4siHyQqyS20TD4GZn9mecuWpLpCwG5woZnHsYymXT61FGsI"}]
         */

        private int CompanyNo;
        private String Compay;
        private String CompanyName;
        private List<GBean> G;
        private List<SBean> S;

        public int getCompanyNo() {
            return CompanyNo;
        }

        public void setCompanyNo(int CompanyNo) {
            this.CompanyNo = CompanyNo;
        }

        public String getCompay() {
            return Compay;
        }

        public void setCompay(String Compay) {
            this.Compay = Compay;
        }

        public String getCompanyName() {
            return CompanyName;
        }

        public void setCompanyName(String CompanyName) {
            this.CompanyName = CompanyName;
        }

        public List<GBean> getG() {
            return G == null ? G = new ArrayList<>() : G;
        }

        public void setG(List<GBean> G) {
            this.G = G;
        }

        public List<SBean> getS() {
            return S == null ? S = new ArrayList<>() : S;
        }

        public void setS(List<SBean> S) {
            this.S = S;
        }

        public static class GBean {
            /**
             * No : 1
             * Pic : https://mchatbaowang.oss-cn-hongkong.aliyuncs.com/%E5%A5%B9.png
             * Url : https://www.baidu.com
             */

            private int No;
            private String Pic;
            private String Url;

            public int getNo() {
                return No;
            }

            public void setNo(int No) {
                this.No = No;
            }

            public String getPic() {
                return Pic;
            }

            public void setPic(String Pic) {
                this.Pic = Pic;
            }

            public String getUrl() {
                return Url;
            }

            public void setUrl(String Url) {
                this.Url = Url;
            }
        }

        public static class SBean {
            /**
             * No : 1
             * Title : 体育
             * Url : http://165.154.20.209/#/home/sport?Token=amuDotesPrO1fIi3XFA+g6Zg+oJ7Nw5jyKfEyc4q5sztbm0IcnsxNElZbt7/jklvFZcucWwDwa9zOqIruKxc1zaN88amg7UR+dBF2vfzfxK1He1StHsChW+qnlZsOTwOsE/kuNqO20V3L1quaa/k7ZDXlS29OBo8QzLihlnZgZEpiedhTFfistZwbVgJjF1yluZ0RZbQJu6JqIWVwtz/OSZylpiKIdSYwKthZSPnjXFYyXS5RADwnP+bMIThN4ygc/iYDL0fqWYs5bf7Iwo2sr29T/6QtIf0Ha1qXFDBgwh4U8QlkV7RpxsI3lkGFp9uEFMKVla4hYCGFuF9vmOdnrlO3CskLIAkQh2QkZmXVWuiiY+UiJ3f7TXJB4siHyQqyS20TD4GZn9mecuWpLpCwG5woZnHsYymXT61FGsI
             */

            private int No;
            private String Title;
            private String Url;
            private String Logo;

            public int getNo() {
                return No;
            }

            public void setNo(int No) {
                this.No = No;
            }

            public String getTitle() {
                return Title;
            }

            public void setTitle(String Title) {
                this.Title = Title;
            }

            public String getUrl() {
                return Url;
            }

            public void setUrl(String Url) {
                this.Url = Url;
            }

            public String getLogo() {
                return Logo;
            }

            public void setLogo(String logo) {
                Logo = logo;
            }
        }
    }
}
