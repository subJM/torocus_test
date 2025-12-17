package com.brsx.torocus.common.util;

import javax.servlet.http.HttpServletRequest;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

public class IPAddUtil {

    private IPAddUtil() {
    }

    public static String getIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        
        String ip = null;
        
        // X-Forwarded-For: 프록시/로드밸런서를 거친 실제 클라이언트 IP (최우선)
        ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("x-forwarded-for");
        }
        
        // X-Real-IP: Nginx에서 설정한 실제 IP
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        
        // Proxy-Client-IP: Apache 프록시
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        
        // WL-Proxy-Client-IP: WebLogic 프록시
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        
        // 최후의 수단: RemoteAddr (Docker 내부 IP가 될 수 있음)
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // X-Forwarded-For는 "client, proxy1, proxy2" 형식
        // 첫 번째 IP가 실제 클라이언트 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        // IPv6 로컬 주소를 IPv4로 변환
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        
        return ip != null ? ip : "unknown";
    }
    
    
    public static String getLocalIpAddress(){
	       String hostIP = "127.0.0.1";
	       try {
	            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
	            while (networkInterfaces.hasMoreElements()) {
	                NetworkInterface ni = networkInterfaces.nextElement();
	                
	                if (!ni.getName().startsWith("eth")) {
						continue;
					}
	                
	                Enumeration<InetAddress> nias = ni.getInetAddresses();
	                while (nias.hasMoreElements()) {
	                    InetAddress ia = nias.nextElement();
	                    
	                    if (!ia.isLinkLocalAddress() && !ia.isLoopbackAddress() && ia instanceof Inet4Address) {
	                        hostIP=ia.getHostAddress();
	                        break;
	                    }
	                }
	                
	                if (!hostIP.equals("127.0.0.1")) {
						break;
					}
	            }
	        } catch (SocketException e) {
	        	e.printStackTrace();
	        }
	       
	       return hostIP;
	}
    
    public static void main(String[] args) {
		System.out.println(getLocalIpAddress());
	}
}
