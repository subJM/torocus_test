package com.brsx.torocus.common.util;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Properties;

/**
 * @ClassName: PropertyUtil
 * @Description: TODO
 * @date 2019年9月24日 下午10:46:33
 */
public class PropertyUtil {

    private static final Properties INSTANCE = new Properties();

    private PropertyUtil() {
    }

    public static final Properties getInstance() {
        return PropertyUtil.INSTANCE;
    }

    /**
     * @param @return
     * @return Properties
     * @throws
     * @Title: getProperties
     * @Description: 读取配置文件
     */
    public static Properties getProperties(String filename) {
        try {
            Class clazz = PropertyUtil.class;
            InputStreamReader fileReader = new InputStreamReader(
                    clazz.getResourceAsStream("/" + filename));
            INSTANCE.load(fileReader);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return INSTANCE;
    }
}
