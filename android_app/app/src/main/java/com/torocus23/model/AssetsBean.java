package com.torocus23.model;

import java.io.Serializable;

public class AssetsBean implements Serializable {


    /**
     * btc : {"amount":"0.000000","mayeqlrmb":"0.000000","name":"BTC","addr":"1JLWjGsVNC1Ainz5x1oDqn6h8BR49eUt45"}
     * total : 0.351428
     * eth : {"amount":"0.000000","mayeqlrmb":"0.000000","name":"ETH","addr":"0xd271a661cc0aa439ffb1cb803bc6718821fb7beb"}
     * usdt : {"amount":"0.000000","mayeqlrmb":"0.000000","name":"USDT_ERC20","addr":"0xd3a7b4f91dc2f04577f016592e113cd0aee9393c"}
     * torocusErc20 : {"amount":"123.000000","mayeqlrmb":"0.351428","name":"TOROCUS_ERC20","addr":"0x9a926f95f773f6ddb02030ccceae53ce22df8175"}
     */

    private String total;
    private UsdtBean usdt;
    private TrxBean trx;
    private EthBean eth;
    private BtcBean btc;
    private BnbBean bnb;
    private SolBean sol;
    private CnmBean cnm;
    private TorocusBean torocus;

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public UsdtBean getUsdt() {
        return usdt;
    }

    public void setUsdt(UsdtBean usdt) {
        this.usdt = usdt;
    }

    public TrxBean getTrx() {
        return trx;
    }

    public void setTrx(TrxBean trx) {
        this.trx = trx;
    }

    public EthBean getEth() {
        return eth;
    }

    public void setEth(EthBean eth) {
        this.eth = eth;
    }

    public BtcBean getBtc() {
        return btc;
    }

    public void setBtc(BtcBean btc) {
        this.btc = btc;
    }

    public BnbBean getBnb() {
        return bnb;
    }

    public void setBnb(BnbBean bnb) {
        this.bnb = bnb;
    }

    public SolBean getSol() {
        return sol;
    }

    public void setSol(SolBean sol) {
        this.sol = sol;
    }

    public CnmBean getCnm() {
        return cnm;
    }

    public void setCnm(CnmBean cnm) {
        this.cnm = cnm;
    }

    public TorocusBean getTorocus() {
        return torocus;
    }

    public void setTorocus(TorocusBean torocus) {
        this.torocus = torocus;
    }

    public static class BtcBean {
        /**
         * amount : 0.000000
         * mayeqlrmb : 0.000000
         * name : BTC
         * addr : 1JLWjGsVNC1Ainz5x1oDqn6h8BR49eUt45
         */

        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }

    public static class EthBean {
        /**
         * amount : 0.000000
         * mayeqlrmb : 0.000000
         * name : ETH
         * addr : 0xd271a661cc0aa439ffb1cb803bc6718821fb7beb
         */

        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }

    public static class UsdtBean {
        /**
         * amount : 0.000000
         * mayeqlrmb : 0.000000
         * name : USDT_ERC20
         * addr : 0xd3a7b4f91dc2f04577f016592e113cd0aee9393c
         */

        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }

    public static class TrxBean {
        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }

    public static class BnbBean {
        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }

    public static class SolBean {
        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }

    public static class CnmBean {
        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }

    public static class TorocusBean {
        private String amount;
        private String mayeqlrmb;
        private String name;
        private String addr;
        private String price;
        private String change24h;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMayeqlrmb() {
            return mayeqlrmb;
        }

        public void setMayeqlrmb(String mayeqlrmb) {
            this.mayeqlrmb = mayeqlrmb;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddr() {
            return addr;
        }

        public void setAddr(String addr) {
            this.addr = addr;
        }

        public String getPrice() {
            return price;
        }

        public void setPrice(String price) {
            this.price = price;
        }

        public String getChange24h() {
            return change24h;
        }

        public void setChange24h(String change24h) {
            this.change24h = change24h;
        }
    }
}
