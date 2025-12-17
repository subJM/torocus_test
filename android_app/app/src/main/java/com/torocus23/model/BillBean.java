package com.torocus23.model;

import java.util.List;

public class BillBean {


    /**
     * total : 74
     * totalPage : 8
     * pageSize : 10
     * list : [{"id":168,"type":null,"uid":3,"amount":100,"balance":null,"created":1598797028000},{"id":167,"type":null,"uid":3,"amount":100,"balance":null,"created":1598793867000},{"id":166,"type":null,"uid":3,"amount":100,"balance":null,"created":1598792863000},{"id":139,"type":"rcredpackets","uid":3,"amount":12,"balance":5646453.55,"created":1598343750000},{"id":137,"type":"rcredpackets","uid":3,"amount":5,"balance":5646441.55,"created":1598338935000},{"id":133,"type":"rcredpackets","uid":3,"amount":4,"balance":5646436.55,"created":1598337178000},{"id":131,"type":"rcredpackets","uid":3,"amount":3,"balance":5646432.55,"created":1598337008000},{"id":128,"type":"sendredpackets","uid":3,"amount":22,"balance":5646429.55,"created":1598329542000},{"id":127,"type":"rcredpackets","uid":3,"amount":1,"balance":5646451.55,"created":1598327995000},{"id":125,"type":"redpacket_return","uid":3,"amount":3,"balance":5646450.55,"created":1598327726000}]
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

    public static class ListBean {
        /**
         * id : 168
         * type : null
         * uid : 3
         * amount : 100.0
         * balance : null
         * created : 1598797028000
         */

        private int id;
        private String type;
        private int uid;
        private String amount;
        private String balance;
        private long created;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public int getUid() {
            return uid;
        }

        public void setUid(int uid) {
            this.uid = uid;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getBalance() {
            return balance;
        }

        public void setBalance(String balance) {
            this.balance = balance;
        }

        public long getCreated() {
            return created;
        }

        public void setCreated(long created) {
            this.created = created;
        }
    }
}
