package com.brsx.torocus.common.util;

public class CheckPasswordUtil {


    private CheckPasswordUtil() {
        throw new RuntimeException("禁止实例化!");
    }

    public static boolean check(String password){

        //判断密码是否包含数字
        int one = password.matches(".*\\d+.*") ? 1 : 0;
        //判断密码是否包含字母
        int two = password.matches(".*[a-zA-Z]+.*") ? 1 : 0;
        //判断密码是否包含特殊符号(~!@#$%^&*()_+|<>,.?/:;'[]{}\)
        int three = password.matches(".*[~!@#$%^&*()_+|<>,.?/:;'\\[\\]{}\"]+.*") ? 1 : 0;
        int total = one + two + three;
        //判断密码长度是否在8-16位
        int length = password.length();
        if(total >= 2 && length >= 8 && length <= 16){
            return true;
        }else {
            return false;
        }
    }
}
