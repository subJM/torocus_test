package com.torocus23.util;

import com.google.gson.Gson;

import java.lang.reflect.Type;

public class GsonUtils {
    /**
     * 返回一个对象
     * @param jsonStr
     * @param cls
     * @param <T>
     * @return
     */
    public static  < T > T getResultBeanFromJsonString(String jsonStr , Class< T > cls ){
        T obj = null;
        try {
            obj = new Gson().fromJson(jsonStr, cls);
        }catch ( Exception e ){
            e.printStackTrace( );
        }
        return obj;
    }

    /**
     * 返回一个数组数据
     * @param json
     * @param listType
     * @param <T>
     * @return  datas = fromToJson(s,new TypeToken<List<?>>(){}.getType());
     */
    public  <T> T fromToJson(String json, Type listType){
        Gson gson = new Gson();
        T t = null;
        t = gson.fromJson(json,listType);
        return t;
    }

}
