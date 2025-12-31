package im.rightkinghts.ui.hui.friendscircle_v1.view.expandTextView.model;


import com.bjz.comm.net.bean.FCEntitysResponse;
import com.bjz.comm.net.expandViewModel.LinkType;

import java.util.List;


/**
 * 记录可以点击的内容 和 位置
 */
public class FormatData {
    private String formatedContent;
    private List<PositionData> positionDatas;

    public String getFormatedContent() {
        return formatedContent;
    }

    public void setFormatedContent(String formatedContent) {
        this.formatedContent = formatedContent;
    }

    public List<PositionData> getPositionDatas() {
        return positionDatas;
    }

    public void setPositionDatas(List<PositionData> positionDatas) {
        this.positionDatas = positionDatas;
    }

    public static class PositionData {
        private int start;
        private int end;
        private String url;
        private LinkType type;
        //自定义法规则的aim
        private String selfAim;
        //自定义规则的内容
        private String selfContent;
        //服务端实体类
        private FCEntitysResponse fcEntitysResponse;

        public PositionData(int start, int end, String url, LinkType type) {
            this.start = start;
            this.end = end;
            this.url = url;
            this.type = type;
        }

        public PositionData(int start, int end, String selfAim, String selfContent, LinkType type) {
            this.start = start;
            this.end = end;
            this.selfAim = selfAim;
            this.selfContent = selfContent;
            this.type = type;
        }

        public PositionData(int start, int end, String url, LinkType type, FCEntitysResponse fcEntitysResponse) {
            this.start = start;
            this.end = end;
            this.url = url;
            this.type = type;
            this.selfAim = selfAim;
            this.selfContent = selfContent;
            this.fcEntitysResponse = fcEntitysResponse;
        }

        public String getSelfAim() {
            return selfAim;
        }

        public void setSelfAim(String selfAim) {
            this.selfAim = selfAim;
        }

        public String getSelfContent() {
            return selfContent;
        }

        public void setSelfContent(String selfContent) {
            this.selfContent = selfContent;
        }

        public LinkType getType() {
            return type;
        }

        public void setType(LinkType type) {
            this.type = type;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public int getStart() {
            return start;
        }

        public void setStart(int start) {
            this.start = start;
        }

        public int getEnd() {
            return end;
        }

        public void setEnd(int end) {
            this.end = end;
        }

        public FCEntitysResponse getFcEntitysResponse() {
            return fcEntitysResponse;
        }

        public void setFcEntitysResponse(FCEntitysResponse fcEntitysResponse) {
            this.fcEntitysResponse = fcEntitysResponse;
        }

        @Override
        public String toString() {
            return "PositionData{" +
                    "start=" + start +
                    ", end=" + end +
                    ", url='" + url + '\'' +
                    ", type=" + type +
                    ", selfAim='" + selfAim + '\'' +
                    ", selfContent='" + selfContent + '\'' +
                    ", fcEntitysResponse=" + fcEntitysResponse +
                    '}';
        }
    }
}
