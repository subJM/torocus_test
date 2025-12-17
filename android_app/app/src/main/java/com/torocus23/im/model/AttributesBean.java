package com.torocus23.im.model;

import java.util.List;

public class AttributesBean {

    /**
     * allowRedPacketsRob : true
     * allowSpeak : true
     * allowThunder : true
     * commonPacketsAmountLimit : {"max":1000,"min":0}
     * jionAuth : true
     * maxMemberCount : 1000
     * memberProtect : false
     * oddsList : [{"desc":"雷红包设定","odds":1.6,"thunNum":7}]
     * thunderPacketsAmountLimit : {"max":1000,"min":0}
     * usePwd : false
     */

    private boolean allowRedPacketsRob;
    private boolean allowSpeak;
    private boolean allowThunder;
    private CommonPacketsAmountLimitBean commonPacketsAmountLimit;
    private boolean jionAuth;
    private int maxMemberCount;
    private boolean memberProtect;
    private ThunderPacketsAmountLimitBean thunderPacketsAmountLimit;
    private boolean usePwd;
    private List<OddsListBean> oddsList;
    private String groupId;

    public boolean isAllowRedPacketsRob() {
        return allowRedPacketsRob;
    }

    public void setAllowRedPacketsRob(boolean allowRedPacketsRob) {
        this.allowRedPacketsRob = allowRedPacketsRob;
    }

    public boolean isAllowSpeak() {
        return allowSpeak;
    }

    public void setAllowSpeak(boolean allowSpeak) {
        this.allowSpeak = allowSpeak;
    }

    public boolean isAllowThunder() {
        return allowThunder;
    }

    public void setAllowThunder(boolean allowThunder) {
        this.allowThunder = allowThunder;
    }

    public CommonPacketsAmountLimitBean getCommonPacketsAmountLimit() {
        return commonPacketsAmountLimit;
    }

    public void setCommonPacketsAmountLimit(CommonPacketsAmountLimitBean commonPacketsAmountLimit) {
        this.commonPacketsAmountLimit = commonPacketsAmountLimit;
    }

    public boolean isJionAuth() {
        return jionAuth;
    }

    public void setJionAuth(boolean jionAuth) {
        this.jionAuth = jionAuth;
    }

    public int getMaxMemberCount() {
        return maxMemberCount;
    }

    public void setMaxMemberCount(int maxMemberCount) {
        this.maxMemberCount = maxMemberCount;
    }

    public boolean isMemberProtect() {
        return memberProtect;
    }

    public void setMemberProtect(boolean memberProtect) {
        this.memberProtect = memberProtect;
    }

    public ThunderPacketsAmountLimitBean getThunderPacketsAmountLimit() {
        return thunderPacketsAmountLimit;
    }

    public void setThunderPacketsAmountLimit(ThunderPacketsAmountLimitBean thunderPacketsAmountLimit) {
        this.thunderPacketsAmountLimit = thunderPacketsAmountLimit;
    }

    public boolean isUsePwd() {
        return usePwd;
    }

    public void setUsePwd(boolean usePwd) {
        this.usePwd = usePwd;
    }

    public List<OddsListBean> getOddsList() {
        return oddsList;
    }

    public void setOddsList(List<OddsListBean> oddsList) {
        this.oddsList = oddsList;
    }

    public static class CommonPacketsAmountLimitBean {
        /**
         * max : 1000
         * min : 0
         */

        private int max;
        private int min;

        public int getMax() {
            return max;
        }

        public void setMax(int max) {
            this.max = max;
        }

        public int getMin() {
            return min;
        }

        public void setMin(int min) {
            this.min = min;
        }
    }

    public static class ThunderPacketsAmountLimitBean {
        /**
         * max : 1000
         * min : 0
         */

        private int max;
        private int min;

        public int getMax() {
            return max;
        }

        public void setMax(int max) {
            this.max = max;
        }

        public int getMin() {
            return min;
        }

        public void setMin(int min) {
            this.min = min;
        }
    }

    public static class OddsListBean {
        /**
         * desc : 雷红包设定
         * odds : 1.6
         * thunNum : 7
         */

        private String desc;
        private String odds;
        private int thunNum;

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        public String getOdds() {
            return odds;
        }

        public void setOdds(String odds) {
            this.odds = odds;
        }

        public int getThunNum() {
            return thunNum;
        }

        public void setThunNum(int thunNum) {
            this.thunNum = thunNum;
        }
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }
}
