package com.brsx.torocus.common.util;

import org.apache.commons.codec.digest.DigestUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class SignUtil {
	
	/**
	 * 返回参数的 按照 ascii码顺序 从大到小的  url风格字符串.
	 * 例如 key1=value1&key2=value2…
	 * @param data
	 * @return
	 */
	public static String sortAsciiUrlFormat(final Map<String, String> data){
		Set<String> keySet = data.keySet();
        String[] keyArray = keySet.toArray(new String[keySet.size()]);
        Arrays.sort(keyArray);
        StringBuffer sb = new StringBuffer();
        
        for (String k : keyArray) {
        	// 参数值为空，则不参与签名
            if (data.get(k) != null && !"".equals(data.get(k))){
            	
                if (sb.length() == 0) {
                	sb.append(k).append("=").append(data.get(k).trim());
				}else {
					sb.append("&").append(k).append("=").append(data.get(k).trim());
				}
                
            } 
        }
        
        return sb.toString();
	}
	
	/**
	 * 验证签名信息
	 * @param data
	 * @param key
	 * @return
	 */
	public static boolean vilaidSign(Map<String, String> data,String key){
		String sign = data.get("sign");
		if (sign == null || "".equals(sign)) {
			return false;
		}
		
		data.remove("sign");

		String okSign = generateSign(data, key);		
		return sign.equals(okSign);
	}
	
	/**
	 * 生成签名
	 * @param data
	 * @param key
	 * @return
	 */
	public static String generateSign(Map<String, String> data,String key){
        String source = sortAsciiUrlFormat(data) + "&key=" + key;
        //System.out.println(source);
		return DigestUtils.md5Hex(source).toUpperCase();
	}
	
	/**
	 * 获取当前时间戳(毫秒)
	 * @return
	 */
	public static long getCurrentTimestamp(){
		return System.currentTimeMillis();
	}
	
	
	public static void main(String[] args) {
		Map<String, String> paramMap = new HashMap<String, String>(32);
        paramMap.put("gsn", "2022011812301458");
        System.out.println(generateSign(paramMap, "13F2710BE2C76045D90A595E213AD826"));
	}

}
