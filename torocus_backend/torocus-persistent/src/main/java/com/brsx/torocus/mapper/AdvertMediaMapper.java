package com.brsx.torocus.mapper;

import java.util.List;
import java.util.Map;

import com.brsx.torocus.model.AdvertMedia;

/**
 * 广告媒体表
 *
 * @author king
 * @email brsx@soft.com
 * @date 2019-12-20 17:14:06
 */
public interface AdvertMediaMapper {

    /**
     * 创建
     */
    int create(AdvertMedia advertMedia);

    /**
     * 更新
     */
    int update(AdvertMedia advertMedia);

    /**
     * 根据主键查询
     */
    AdvertMedia get(Long id);

    /**
     * 删除
     */
    int remove(Long id);

    /**
     * 获取数据
     *
     * @param map
     * @return
     */
    List<AdvertMedia> getByParams(Map<String, Object> map);

    /**
     * 根据条件查询集合
     *
     * @param map
     * @return
     */
    List<AdvertMedia> getList(Map<String, Object> map);

    /**
     * 逻辑删
     *
     * @param id
     * @return
     */
    int logicDelete(Long id);

    /**
     * 修改点击数
     *
     * @param id
     * @return
     */
    int updateAdvertMediaCount(Long id);
}
