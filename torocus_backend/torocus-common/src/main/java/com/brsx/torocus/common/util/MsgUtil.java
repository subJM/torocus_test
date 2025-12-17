package com.brsx.torocus.common.util;


import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;

public class MsgUtil {

    public static ResultMsg success() {
        ResultMsg msg = new ResultMsg();
        msg.setOk(true);
        msg.setCode(ResponseCode.SUCCESS.code());
        msg.setMsg(I18nMessageUtil.getI18nMsg(ResponseCode.SUCCESS.value()));
        return msg;
    }

    public static ResultMsg success(Object data) {
        ResultMsg msg = new ResultMsg();
        msg.setOk(true);
        msg.setCode(ResponseCode.SUCCESS.code());
        msg.setMsg(I18nMessageUtil.getI18nMsg(ResponseCode.SUCCESS.value()));
        msg.setData(data);
        return msg;
    }

    public static ResultMsg failure() {
        ResultMsg msg = new ResultMsg();
        msg.setOk(false);
        msg.setCode(ResponseCode.ERROR.code());
        msg.setMsg(I18nMessageUtil.getI18nMsg(ResponseCode.ERROR.value()));
        return msg;
    }

    public static ResultMsg failure(ResponseCode code) {
        ResultMsg msg = new ResultMsg();
        msg.setOk(false);
        msg.setCode(code.code());
        msg.setMsg(I18nMessageUtil.getI18nMsg(code.value()));
        return msg;
    }

    public static ResultMsg failure(ResponseCode code, String m) {
        ResultMsg msg = new ResultMsg();
        msg.setOk(false);
        msg.setCode(code.code());
        msg.setMsg(I18nMessageUtil.getI18nMsg(code.value()));
        if (m != null) {
            msg.setMsg(m);
        }

        return msg;
    }

    public static ResultMsg failure(String message) {
        ResultMsg msg = new ResultMsg();
        msg.setOk(false);
        msg.setCode(ResponseCode.ERROR.code());
        msg.setMsg(message);
        return msg;
    }

    public static ResultMsg failureFarmer(String message) {
        ResultMsg msg = new ResultMsg();
        msg.setOk(true);
        msg.setCode("300");
        msg.setMsg(message);
        return msg;
    }

}
