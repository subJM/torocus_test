package com.brsx.torocus.admin.interceptor;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;

/**
 * 语言拦截器
 * date：2018年10月15日下午4:47:36
 */
public class I18nInterceptor implements HandlerInterceptor {

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String language = request.getHeader(CommonConstants.GLOBAL_LANGUAGE);
        if (StringUtils.isEmpty(language)) {
        	language = request.getParameter(CommonConstants.GLOBAL_LANGUAGE);
        }


        Locale locale = Locale.getDefault();

        if (language == null || "".equals(language)) {
        	language = "zh_CN";
        }
        
        try {
        	String[] languageSp = language.split("_");
			locale = new Locale(languageSp[0], languageSp[1]);
		} catch (Exception e) {
			// TODO: handle exception
		}
        
        I18nMessageUtil.initCurrentEvn(locale);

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
