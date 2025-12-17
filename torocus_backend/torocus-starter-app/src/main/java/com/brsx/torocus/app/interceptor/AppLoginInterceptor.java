package com.brsx.torocus.app.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.util.MsgUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录拦截器
 * date：2018年10月15日下午4:47:36
 */
public class AppLoginInterceptor implements HandlerInterceptor {

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String sessionId = request.getHeader(CommonConstants.GLOBAL_SESSION_ID);
        if (StringUtils.isEmpty(sessionId)) {
            sessionId = request.getParameter(CommonConstants.GLOBAL_SESSION_ID);
        }

        //logger.info("----拦截器---sessionid:" + sessionId);

        if (sessionId == null || "".equals(sessionId)) {
            responseMsg(request, response, MsgUtil.failure(ResponseCode.TIMEOUT));
            return false;
        }

        if (!AppSessionResource.isActiveSession(sessionId)) {
            responseMsg(request, response, MsgUtil.failure(ResponseCode.TIMEOUT));
            return false;
        }
        //续约超时时间
        AppSessionResource.activeSession(sessionId);
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
    }


    /**
     * 返回消息
     * 2018年12月3日 下午4:29:27
     *
     * @param request
     * @param response
     * @param object
     * @throws IOException
     */
    private void responseMsg(HttpServletRequest request, HttpServletResponse response, Object object) throws IOException {
        response.setContentType("application/json;charset=utf-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET,POST");
        response.getWriter().write(JSONObject.toJSONString(object));
    }
}
