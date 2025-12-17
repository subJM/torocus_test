package com.torocus23.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *created by lj on 2019/12/08
 * Describe:数据验证
 **/
public class ValidateUtils {
    /**
     * 验证手机号码
     * @param phone
     * @return
     */
    public static boolean checkPhone(String phone){
        String all = "1\\d{10}";
        Pattern pattern = Pattern.compile(all);
        return pattern.matches(all,phone);
    }
    /**
     * 验证用户名只包含字母，数字，中文
     * @param account
     * @return
     */
    public static boolean checkAccountMark(String account){
        String all = "^[a-zA-Z0-9\\u4e00-\\u9fa5]+$";
        Pattern pattern = Pattern.compile(all);
        return pattern.matches(all,account);
    }

    /**
     * 只能输入数字和字母
     * @param str
     * @return
     */
    public static boolean checkEdit(String str){
        String all = "^[a-zA-Z0-9]+$";
        Pattern pattern = Pattern.compile(all);
        return pattern.matches(all,str);
    }

    /**
     * 验证密码只能又字母和数字组合(8-16)
     * @param password
     * @return
     */
    public static boolean checkPassword(String password){
        String all = "^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{8,16}$";
        Pattern pattern = Pattern.compile(all);
        return pattern.matches(all,password);
    }

    /**
     * 邀请码只能又字母和数字组合
     * @param code
     * @return
     */
    public static boolean checkInvateCode(String code){
        String all = "[0-9A-Za-z]+";
        Pattern pattern = Pattern.compile(all);
        return pattern.matches(all,code);
    }

    /**
     * 身份证验证
     * @param idStr
     * @return
     */
    public static boolean IdentityCardVerification(String idStr){
        boolean verification = false;
        String[] wf = { "1", "0", "x", "9", "8", "7", "6", "5", "4", "3", "2" ,"X"};
        String iDCardNo = "";
        //判断号码的长度18位
        if (idStr.length() != 18) {
            return verification;
        }
        if (idStr.length() == 18) {
            iDCardNo = idStr.substring(0, 17);
        }
        if (isStrNum(iDCardNo) == false) {
            return verification;
        }
        for(int i=0;i< wf.length;i++){
            if(idStr.substring(17,18).equals(wf[i])){
                verification = true;
                return verification;
            }else{
                verification = false;
            }
        }
        return verification;
    }

    /**
     * 判断字符串是否为数字
     * @param str
     * @return
     */
    public static boolean isStrNum(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher(str);
        if (isNum.matches()) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 判断字符串是否为邮箱
     * @param str
     * @return
     */
    public static boolean isEmail(String str) {
        if (str == null)
            return false;
        String regEx1 = "^([a-z0-9A-Z]+[-|\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$";
        Pattern p;
        Matcher m;
        p = Pattern.compile(regEx1);
        m = p.matcher(str);
        if (m.matches())
            return true;
        else
            return false;
    }

}
