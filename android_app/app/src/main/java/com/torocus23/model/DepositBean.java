package com.torocus23.model;

import java.io.Serializable;
import java.util.List;

public class DepositBean implements Serializable {
    private double serviceRate;
    private List<ListCfgBean> listCfg;

    public double getServiceRate() {
        return serviceRate;
    }

    public void setServiceRate(double serviceRate) {
        this.serviceRate = serviceRate;
    }

    public List<ListCfgBean> getListCfg() {
        return listCfg;
    }

    public void setListCfg(List<ListCfgBean> listCfg) {
        this.listCfg = listCfg;
    }

    public static class ListCfgBean implements Serializable{
        private String ifWin;
        private String deposit;

        public String getIfWin() {
            return ifWin;
        }

        public void setIfWin(String ifWin) {
            this.ifWin = ifWin;
        }

        public String getDeposit() {
            return deposit;
        }

        public void setDeposit(String deposit) {
            this.deposit = deposit;
        }
    }
}
