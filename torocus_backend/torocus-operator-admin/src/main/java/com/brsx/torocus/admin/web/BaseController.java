package com.brsx.torocus.admin.web;

import com.brsx.torocus.common.resource.PcSessionResource;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

public class BaseController {

    protected Map<String, Object> getCurrentUserPc() {
        RequestAttributes ra = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes sra = (ServletRequestAttributes) ra;
        HttpServletRequest request = sra.getRequest();

        String sessionId = request.getHeader("sessionId");
        if (sessionId == null || "".equals(sessionId)) {
            sessionId = request.getParameter("sessionId");
        }

        Map<String, Object> userInfo = PcSessionResource.getUserInfo(sessionId);

        //UserBasicVo currentSysUser = new UserBasicVo();
        //currentSysUser.setUsername(userInfo.get("username").toString());
        //currentSysUser.setUsersn(userInfo.get("username").toString());
        //currentSysUser.setRealname(userInfo.get("nickName").toString());

        //System.out.println(request.getHeader("sessionId") + "---------------");
        //System.out.println(request.getParameter("sessionId") + "--------------");
        //System.out.println(request.getRequestURI().toString() + "--------------");
        return userInfo;
    }

    protected Long getCurrentUserIdPc() {
        RequestAttributes ra = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes sra = (ServletRequestAttributes) ra;
        HttpServletRequest request = sra.getRequest();

        String sessionId = request.getHeader("sessionId");
        if (sessionId == null || "".equals(sessionId)) {
            sessionId = request.getParameter("sessionId");
        }

        Map<String, Object> userInfo = PcSessionResource.getUserInfo(sessionId);
        Long userId = Long.valueOf(userInfo.get("userId").toString());
        return userId;
    }
}
