package com.brsx.torocus.common.util;

import org.springframework.util.StringUtils;

import java.util.Random;

public class IRandomUtil {

    /**
     * 生成一个10位的兑换码，大写字母数字组合
     * @param prefix 前缀 没有就写空
     * @return
     */
    public static String generateGiftCode(String prefix,int length){
        StringBuffer sb = new StringBuffer();

        if(length == 0){
            return null;
        }

        int prefixNum = 0;
        if(!StringUtils.isEmpty(prefix)){
            sb.append(prefix);
            prefixNum = prefix.length();
        }

        if(length <= prefixNum){
            return null;
        }

        for(int i = 0;i < length-prefixNum; i++){
            Random random = new Random();
            String charOrNum = random.nextInt(2) % 2 == 0 ? "char" : "num";
            if("char".equalsIgnoreCase(charOrNum)){
                int choice = random.nextInt(2) % 2 == 0 ? 65 : 97;
                //如果是小写就是转换为大写
                if(choice>='a' && choice<='z'){
                    choice -= 32;
                }
                char val = (char)(choice + random.nextInt(26));

                sb.append(val);
            }else if("num".equalsIgnoreCase(charOrNum)){
                int num = random.nextInt(9);
                sb.append(num);
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println(IRandomUtil.generateGiftCode(null,100));
    }
}
