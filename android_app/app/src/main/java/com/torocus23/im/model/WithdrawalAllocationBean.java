package com.torocus23.im.model;

public class WithdrawalAllocationBean {


    /**
     * BTC : {"bit_limt_tx_service_btc":"0.5","bit_limt_tx_service_mode_btc":"rate","bit_lmt_lowest_cz_btc":"1","bit_lmt_lowest_tx_btc":"1"}
     * TOROCUS_ERC20 : {"bit_limt_tx_service_torocus":"1000","bit_limt_tx_service_mode_torocus":"value","bit_lmt_lowest_tx_torocus":"1000","bit_lmt_lowest_cz_torocus":"1000"}
     * ETH : {"bit_limt_tx_service_eth":"0.005","bit_limt_tx_service_mode_eth":"value","bit_lmt_lowest_cz_eth":"1","bit_lmt_lowest_tx_eth":"0.5"}
     * USDT_ERC20 : {"bit_lmt_lowest_tx_usdt":"1000","bit_limt_tx_service_mode_usdt":"value","bit_lmt_lowest_cz_usdt":"1000","bit_limt_tx_service_usdt":"1000"}
     */

    private BTCBean BTC;
    private TOROCUSTRC20Bean TOROCUS_TRC20;
    private TOROCUSERC20Bean TOROCUS_ERC20;
    private ETHBean ETH;
    private USDTERC20Bean USDT_ERC20;
    private XRPBean XRP;

    public BTCBean getBTC() {
        return BTC;
    }

    public void setBTC(BTCBean BTC) {
        this.BTC = BTC;
    }

    public TOROCUSERC20Bean getTOROCUS_ERC20() {
        return TOROCUS_ERC20;
    }

    public void setTOROCUS_ERC20(TOROCUSERC20Bean TOROCUS_ERC20) {
        this.TOROCUS_ERC20 = TOROCUS_ERC20;
    }

    public TOROCUSTRC20Bean getTOROCUS_TRC20() {
        return TOROCUS_TRC20;
    }

    public void setTOROCUS_TRC20(TOROCUSTRC20Bean TOROCUS_TRC20) {
        this.TOROCUS_TRC20 = TOROCUS_TRC20;
    }

    public ETHBean getETH() {
        return ETH;
    }

    public void setETH(ETHBean ETH) {
        this.ETH = ETH;
    }

    public USDTERC20Bean getUSDT_ERC20() {
        return USDT_ERC20;
    }

    public void setUSDT_ERC20(USDTERC20Bean USDT_ERC20) {
        this.USDT_ERC20 = USDT_ERC20;
    }

    public XRPBean getXRP() {
        return XRP;
    }

    public void setXRP(XRPBean XRP) {
        this.XRP = XRP;
    }

    public static class BTCBean {
        /**
         * bit_limt_tx_service_btc : 0.5
         * bit_limt_tx_service_mode_btc : rate
         * bit_lmt_lowest_cz_btc : 1
         * bit_lmt_lowest_tx_btc : 1
         */

        private String bit_limt_tx_service_btc;
        private String bit_limt_tx_service_mode_btc;
        private String bit_lmt_lowest_cz_btc;
        private String bit_lmt_lowest_tx_btc;

        public String getBit_limt_tx_service_btc() {
            return bit_limt_tx_service_btc;
        }

        public void setBit_limt_tx_service_btc(String bit_limt_tx_service_btc) {
            this.bit_limt_tx_service_btc = bit_limt_tx_service_btc;
        }

        public String getBit_limt_tx_service_mode_btc() {
            return bit_limt_tx_service_mode_btc;
        }

        public void setBit_limt_tx_service_mode_btc(String bit_limt_tx_service_mode_btc) {
            this.bit_limt_tx_service_mode_btc = bit_limt_tx_service_mode_btc;
        }

        public String getBit_lmt_lowest_cz_btc() {
            return bit_lmt_lowest_cz_btc;
        }

        public void setBit_lmt_lowest_cz_btc(String bit_lmt_lowest_cz_btc) {
            this.bit_lmt_lowest_cz_btc = bit_lmt_lowest_cz_btc;
        }

        public String getBit_lmt_lowest_tx_btc() {
            return bit_lmt_lowest_tx_btc;
        }

        public void setBit_lmt_lowest_tx_btc(String bit_lmt_lowest_tx_btc) {
            this.bit_lmt_lowest_tx_btc = bit_lmt_lowest_tx_btc;
        }
    }

    public static class TOROCUSTRC20Bean {
        /**
         * bit_limt_tx_service_torocus : 1000
         * bit_limt_tx_service_mode_torocus : value
         * bit_lmt_lowest_tx_torocus : 1000
         * bit_lmt_lowest_cz_torocus : 1000
         */

        private String bit_limt_tx_service_torocus;
        private String bit_limt_tx_service_mode_torocus;
        private String bit_lmt_lowest_tx_torocus;
        private String bit_lmt_lowest_cz_torocus;

        public String getBit_limt_tx_service_torocus() {
            return bit_limt_tx_service_torocus;
        }

        public void setBit_limt_tx_service_torocus(String bit_limt_tx_service_torocus) {
            this.bit_limt_tx_service_torocus = bit_limt_tx_service_torocus;
        }

        public String getBit_limt_tx_service_mode_torocus() {
            return bit_limt_tx_service_mode_torocus;
        }

        public void setBit_limt_tx_service_mode_torocus(String bit_limt_tx_service_mode_torocus) {
            this.bit_limt_tx_service_mode_torocus = bit_limt_tx_service_mode_torocus;
        }

        public String getBit_lmt_lowest_tx_torocus() {
            return bit_lmt_lowest_tx_torocus;
        }

        public void setBit_lmt_lowest_tx_torocus(String bit_lmt_lowest_tx_torocus) {
            this.bit_lmt_lowest_tx_torocus = bit_lmt_lowest_tx_torocus;
        }

        public String getBit_lmt_lowest_cz_torocus() {
            return bit_lmt_lowest_cz_torocus;
        }

        public void setBit_lmt_lowest_cz_torocus(String bit_lmt_lowest_cz_torocus) {
            this.bit_lmt_lowest_cz_torocus = bit_lmt_lowest_cz_torocus;
        }
    }

    public static class TOROCUSERC20Bean {
        /**
         * bit_limt_tx_service_torocus : 1000
         * bit_limt_tx_service_mode_torocus : value
         * bit_lmt_lowest_tx_torocus : 1000
         * bit_lmt_lowest_cz_torocus : 1000
         */

        private String bit_limt_tx_service_torocus;
        private String bit_limt_tx_service_mode_torocus;
        private String bit_lmt_lowest_tx_torocus;
        private String bit_lmt_lowest_cz_torocus;

        public String getBit_limt_tx_service_torocus() {
            return bit_limt_tx_service_torocus;
        }

        public void setBit_limt_tx_service_torocus(String bit_limt_tx_service_torocus) {
            this.bit_limt_tx_service_torocus = bit_limt_tx_service_torocus;
        }

        public String getBit_limt_tx_service_mode_torocus() {
            return bit_limt_tx_service_mode_torocus;
        }

        public void setBit_limt_tx_service_mode_torocus(String bit_limt_tx_service_mode_torocus) {
            this.bit_limt_tx_service_mode_torocus = bit_limt_tx_service_mode_torocus;
        }

        public String getBit_lmt_lowest_tx_torocus() {
            return bit_lmt_lowest_tx_torocus;
        }

        public void setBit_lmt_lowest_tx_torocus(String bit_lmt_lowest_tx_torocus) {
            this.bit_lmt_lowest_tx_torocus = bit_lmt_lowest_tx_torocus;
        }

        public String getBit_lmt_lowest_cz_torocus() {
            return bit_lmt_lowest_cz_torocus;
        }

        public void setBit_lmt_lowest_cz_torocus(String bit_lmt_lowest_cz_torocus) {
            this.bit_lmt_lowest_cz_torocus = bit_lmt_lowest_cz_torocus;
        }
    }

    public static class ETHBean {
        /**
         * bit_limt_tx_service_eth : 0.005
         * bit_limt_tx_service_mode_eth : value
         * bit_lmt_lowest_cz_eth : 1
         * bit_lmt_lowest_tx_eth : 0.5
         */

        private String bit_limt_tx_service_eth;
        private String bit_limt_tx_service_mode_eth;
        private String bit_lmt_lowest_cz_eth;
        private String bit_lmt_lowest_tx_eth;

        public String getBit_limt_tx_service_eth() {
            return bit_limt_tx_service_eth;
        }

        public void setBit_limt_tx_service_eth(String bit_limt_tx_service_eth) {
            this.bit_limt_tx_service_eth = bit_limt_tx_service_eth;
        }

        public String getBit_limt_tx_service_mode_eth() {
            return bit_limt_tx_service_mode_eth;
        }

        public void setBit_limt_tx_service_mode_eth(String bit_limt_tx_service_mode_eth) {
            this.bit_limt_tx_service_mode_eth = bit_limt_tx_service_mode_eth;
        }

        public String getBit_lmt_lowest_cz_eth() {
            return bit_lmt_lowest_cz_eth;
        }

        public void setBit_lmt_lowest_cz_eth(String bit_lmt_lowest_cz_eth) {
            this.bit_lmt_lowest_cz_eth = bit_lmt_lowest_cz_eth;
        }

        public String getBit_lmt_lowest_tx_eth() {
            return bit_lmt_lowest_tx_eth;
        }

        public void setBit_lmt_lowest_tx_eth(String bit_lmt_lowest_tx_eth) {
            this.bit_lmt_lowest_tx_eth = bit_lmt_lowest_tx_eth;
        }
    }

    public static class USDTERC20Bean {
        /**
         * bit_lmt_lowest_tx_usdt : 1000
         * bit_limt_tx_service_mode_usdt : value
         * bit_lmt_lowest_cz_usdt : 1000
         * bit_limt_tx_service_usdt : 1000
         */

        private String bit_lmt_lowest_tx_usdt;
        private String bit_limt_tx_service_mode_usdt;
        private String bit_lmt_lowest_cz_usdt;
        private String bit_limt_tx_service_usdt;

        public String getBit_lmt_lowest_tx_usdt() {
            return bit_lmt_lowest_tx_usdt;
        }

        public void setBit_lmt_lowest_tx_usdt(String bit_lmt_lowest_tx_usdt) {
            this.bit_lmt_lowest_tx_usdt = bit_lmt_lowest_tx_usdt;
        }

        public String getBit_limt_tx_service_mode_usdt() {
            return bit_limt_tx_service_mode_usdt;
        }

        public void setBit_limt_tx_service_mode_usdt(String bit_limt_tx_service_mode_usdt) {
            this.bit_limt_tx_service_mode_usdt = bit_limt_tx_service_mode_usdt;
        }

        public String getBit_lmt_lowest_cz_usdt() {
            return bit_lmt_lowest_cz_usdt;
        }

        public void setBit_lmt_lowest_cz_usdt(String bit_lmt_lowest_cz_usdt) {
            this.bit_lmt_lowest_cz_usdt = bit_lmt_lowest_cz_usdt;
        }

        public String getBit_limt_tx_service_usdt() {
            return bit_limt_tx_service_usdt;
        }

        public void setBit_limt_tx_service_usdt(String bit_limt_tx_service_usdt) {
            this.bit_limt_tx_service_usdt = bit_limt_tx_service_usdt;
        }
    }

    public static class XRPBean{
        private String bit_lmt_lowest_tx_xrp;
        private String bit_limt_tx_service_xrp;
        private String bit_lmt_lowest_cz_xrp;
        private String bit_limt_tx_service_mode_xrp;

        public String getBit_lmt_lowest_tx_xrp() {
            return bit_lmt_lowest_tx_xrp;
        }

        public void setBit_lmt_lowest_tx_xrp(String bit_lmt_lowest_tx_xrp) {
            this.bit_lmt_lowest_tx_xrp = bit_lmt_lowest_tx_xrp;
        }

        public String getBit_limt_tx_service_xrp() {
            return bit_limt_tx_service_xrp;
        }

        public void setBit_limt_tx_service_xrp(String bit_limt_tx_service_xrp) {
            this.bit_limt_tx_service_xrp = bit_limt_tx_service_xrp;
        }

        public String getBit_lmt_lowest_cz_xrp() {
            return bit_lmt_lowest_cz_xrp;
        }

        public void setBit_lmt_lowest_cz_xrp(String bit_lmt_lowest_cz_xrp) {
            this.bit_lmt_lowest_cz_xrp = bit_lmt_lowest_cz_xrp;
        }

        public String getBit_limt_tx_service_mode_xrp() {
            return bit_limt_tx_service_mode_xrp;
        }

        public void setBit_limt_tx_service_mode_xrp(String bit_limt_tx_service_mode_xrp) {
            this.bit_limt_tx_service_mode_xrp = bit_limt_tx_service_mode_xrp;
        }
    }
}
