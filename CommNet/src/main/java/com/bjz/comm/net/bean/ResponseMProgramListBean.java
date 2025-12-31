package com.bjz.comm.net.bean;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @description: 商城所有小程序列表
 */
public class ResponseMProgramListBean implements Serializable {
    /**
     * Page : {"TotalRows":2,"PageCount":0,"PageSize":0,"CurrentPage":0,"Offset":0,"Limit":12,"Order":"","Sort":""}
     * Rows : [{"ID":"3","Name":"电影","Classtify":1,"CreateAt":"2020-05-22T16:22:18+08:00","CreateBy":"1","Language":"1","Score":0,"State":0,"Version":1,"Size":444,"DownloadURL":"bfe0ee0e66234cc4efe35bc5b79f71208b726e86.wgt","DownloadCount":0,"Introduction":"一款看电影APP","Slogan":"急速畅影","Logo":"f1309fd2f97d4c8d8e6f72c0600f701628eb787b.jpg","VersionCreateAt":"2020-05-22T16:24:27+08:00"},{"ID":"4","Name":"电影1","Classtify":1,"CreateAt":"2020-05-22T16:22:18+08:00","CreateBy":"1","Language":"1","Score":0,"State":0,"Version":1,"Size":444,"DownloadURL":"bfe0ee0e66234cc4efe35bc5b79f71208b726e86.wgt","DownloadCount":0,"Introduction":"一款看电影APP1","Slogan":"急速畅影1","Logo":"f1309fd2f97d4c8d8e6f72c0600f701628eb787b.jpg","VersionCreateAt":"2020-05-22T16:24:27+08:00"}]
     */

    private PageBean Page;
    private ArrayList<MiniProgramBean> Rows;

    public PageBean getPage() {
        return Page;
    }

    public void setPage(PageBean Page) {
        this.Page = Page;
    }

    public ArrayList<MiniProgramBean> getRows() {
        return Rows;
    }

    public void setRows(ArrayList<MiniProgramBean> Rows) {
        this.Rows = Rows;
    }

    public static class PageBean {
        /**
         * TotalRows : 2
         * PageCount : 0
         * PageSize : 0
         * CurrentPage : 0
         * Offset : 0
         * Limit : 12
         * Order :
         * Sort :
         */

        private int TotalRows;
        private int PageCount;
        private int PageSize;
        private int CurrentPage;
        private int Offset;
        private int Limit;
        private String Order;
        private String Sort;

        public int getTotalRows() {
            return TotalRows;
        }

        public void setTotalRows(int TotalRows) {
            this.TotalRows = TotalRows;
        }

        public int getPageCount() {
            return PageCount;
        }

        public void setPageCount(int PageCount) {
            this.PageCount = PageCount;
        }

        public int getPageSize() {
            return PageSize;
        }

        public void setPageSize(int PageSize) {
            this.PageSize = PageSize;
        }

        public int getCurrentPage() {
            return CurrentPage;
        }

        public void setCurrentPage(int CurrentPage) {
            this.CurrentPage = CurrentPage;
        }

        public int getOffset() {
            return Offset;
        }

        public void setOffset(int Offset) {
            this.Offset = Offset;
        }

        public int getLimit() {
            return Limit;
        }

        public void setLimit(int Limit) {
            this.Limit = Limit;
        }

        public String getOrder() {
            return Order;
        }

        public void setOrder(String Order) {
            this.Order = Order;
        }

        public String getSort() {
            return Sort;
        }

        public void setSort(String Sort) {
            this.Sort = Sort;
        }
    }

}
