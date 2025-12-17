package com.brsx.torocus.admin.config;


import com.brsx.torocus.common.util.MsgUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice(basePackages = {"com.brsx.torocus.disabled"})
public class ControllerEorrorAdvice {

    private Logger logger = LoggerFactory.getLogger(ControllerEorrorAdvice.class);

    @ResponseBody
    @ExceptionHandler(value = {Exception.class})
    public Object eorr(final Exception ex) {
        logger.error("<====eorr====>", ex);
        return MsgUtil.failure();
    }

}
