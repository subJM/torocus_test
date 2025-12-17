package com.brsx.torocus.admin.config;


import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.MsgUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = {"com.brsx.torocus.disabled"})
public class ControllerEorrorAdvice {

    private Logger logger = LoggerFactory.getLogger(ControllerEorrorAdvice.class);

    @ExceptionHandler(value = {Exception.class})
    public ResponseEntity<ResultMsg> eorr(final Exception ex) {
        logger.error("<====eorr====>", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MsgUtil.failure());
    }

}
