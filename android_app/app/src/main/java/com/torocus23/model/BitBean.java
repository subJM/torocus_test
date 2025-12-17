package com.torocus23.model;

import java.util.List;

public class BitBean {

    /**
     * total : 0
     * totalPage : 0
     * pageSize : 20
     * list : []
     */

    private int total;
    private int totalPage;
    private int pageSize;
    private List<ListBean> list;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public List<ListBean> getList() {
        return list;
    }

    public void setList(List<ListBean> list) {
        this.list = list;
    }

    public static class ListBean{

        /**
         * id : 2
         * fromUid : null
         * toUid : 14
         * bitName : ETH
         * bitAmount : 0.0035
         * serviceAmount : null
         * fromAddr : 0x8432ef864d541eeec0f81170a07c69724753f513
         * toAddr : 0x9a926f95f773f6ddb02030ccceae53ce22df8175
         * serviceAddr : null
         * remark :
         * status : 99
         * inoutType : 1
         * hash : 0x50824bd91dfd543e7db154faf9f2434abaaf56fff5f7de5338cd3f2c4cbbdaa0
         * type : null
         * gjstatus : 0
         * created : 1598839023000
         * modifyed : null
         */

        private int id;
        private Object fromUid;
        private int toUid;
        private String bitName;
        private String bitAmount;
        private Object serviceAmount;
        private String fromAddr;
        private String toAddr;
        private Object serviceAddr;
        private String remark;
        private String status;
        private int inoutType;//1充值  2 提币
        private String hash;
        private Object type;
        private String gjstatus;
        private long created;
        private Object modifyed;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public Object getFromUid() {
            return fromUid;
        }

        public void setFromUid(Object fromUid) {
            this.fromUid = fromUid;
        }

        public int getToUid() {
            return toUid;
        }

        public void setToUid(int toUid) {
            this.toUid = toUid;
        }

        public String getBitName() {
            return bitName;
        }

        public void setBitName(String bitName) {
            this.bitName = bitName;
        }

        public String getBitAmount() {
            return bitAmount;
        }

        public void setBitAmount(String bitAmount) {
            this.bitAmount = bitAmount;
        }

        public Object getServiceAmount() {
            return serviceAmount;
        }

        public void setServiceAmount(Object serviceAmount) {
            this.serviceAmount = serviceAmount;
        }

        public String getFromAddr() {
            return fromAddr;
        }

        public void setFromAddr(String fromAddr) {
            this.fromAddr = fromAddr;
        }

        public String getToAddr() {
            return toAddr;
        }

        public void setToAddr(String toAddr) {
            this.toAddr = toAddr;
        }

        public Object getServiceAddr() {
            return serviceAddr;
        }

        public void setServiceAddr(Object serviceAddr) {
            this.serviceAddr = serviceAddr;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public int getInoutType() {
            return inoutType;
        }

        public void setInoutType(int inoutType) {
            this.inoutType = inoutType;
        }

        public String getHash() {
            return hash;
        }

        public void setHash(String hash) {
            this.hash = hash;
        }

        public Object getType() {
            return type;
        }

        public void setType(Object type) {
            this.type = type;
        }

        public String getGjstatus() {
            return gjstatus;
        }

        public void setGjstatus(String gjstatus) {
            this.gjstatus = gjstatus;
        }

        public long getCreated() {
            return created;
        }

        public void setCreated(long created) {
            this.created = created;
        }

        public Object getModifyed() {
            return modifyed;
        }

        public void setModifyed(Object modifyed) {
            this.modifyed = modifyed;
        }
    }
}
