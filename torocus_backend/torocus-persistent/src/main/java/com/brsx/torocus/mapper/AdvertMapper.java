package com.brsx.torocus.mapper;

import java.util.List;
import java.util.Map;

import com.brsx.torocus.model.Advert;

/**
 * 广告表
 *
 * @author king
 * @email brsx@soft.com
 * @date 2019-12-20 17:18:40
 */
public interface AdvertMapper {

    /**
     * 创建
     */
    int create(Advert advert);

    /**
     * 更新
     */
    int update(Advert advert);

    /**
     * 根据主键查询
     */
    Advert get(Long id);

    /**
     * 删除
     */
    int remove(Long id);

    /**
     * 根据type获取
     *
     * @param map
     * @return
     */
    Advert getByType(Map<String, Object> map);

    /**
     * 根据条件查询集合
     *
     * @param map
     * @return
     */
    List<Advert> getList(Map<String, Object> map);

    /**
     * 逻辑删
     *
     * @param id
     * @return
     */
    int logicDelete(Long id);

}
