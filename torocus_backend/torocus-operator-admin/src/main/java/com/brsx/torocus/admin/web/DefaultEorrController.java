package com.brsx.torocus.admin.web;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brsx.torocus.common.response.ResultMsg;

//@RestController
public class DefaultEorrController implements ErrorController {

    private static final String EORR_PATH = "error";

    // getErrorPath() method is deprecated in Spring Boot 2.x and removed
    // The error path is now handled by Spring Boot automatically

    // @RequestMapping(value = "error")
    // public Object error(HttpServletRequest request, HttpServletResponse response) {
    //     ResultMsg msg = new ResultMsg();
    //     msg.setOk(false);
    //     msg.setCode(String.valueOf(response.getStatus()));
    //
    //     if (response.getStatus() == HttpStatus.NOT_FOUND.value()) {
    //         msg.setMsg("请求url资源不存在");
    //     } else {
    //         msg.setMsg(HttpStatus.valueOf(response.getStatus()).getReasonPhrase());
    //     }
    //
    //     return msg;
    // }


}
