package com.brsx.torocus.common.util;

public class NumUtil {

    /**
     * 将数字转换为中文小写 不支持小数 最多万位
     *
     * @param i
     * @return
     */
    public static String changeChineseNum(int i) {
        String[] c = new String[]{"", "一", "二", "三", "四", "五", "六", "七", "八", "九"};
        String v = String.valueOf(i);
        char[] vs = v.toCharArray();
        StringBuffer sb = new StringBuffer();
        for (char cv : vs) {
            if (!"0".equals(cv)) {

            }
            sb.append(c[((int) cv - (int) '0')]);
        }
        //十位
        if (vs.length == 2) {
            sb.insert(1, "十");
        } else if (vs.length == 3) {
            sb.insert(1, "百");
            sb.insert(3, "十");
        } else if (vs.length == 4) {
            sb.insert(1, "千");
            sb.insert(3, "百");
            sb.insert(5, "十");
        } else if (vs.length == 5) {
            sb.insert(1, "万");
            sb.insert(3, "千");
            sb.insert(5, "百");
            sb.insert(7, "十");
        }
        return sb.toString();
    }
}
