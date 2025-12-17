package com.brsx.torocus.service;

import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.model.Advert;
import com.brsx.torocus.model.AdvertMedia;

/**
 * @auth tangxiyao
 * @date 2020/2/24 0024 10:33
 * @desc 广告位
 */
public interface IAdvertService {

    /**
     * app获取广告位
     *
     * @param map
     * @return
     */
    List<JSONObject> getAdvertMediaForApp(Map<String, Object> map);

    /**
     * admin获取广告位
     *
     * @return
     */
    List<Advert> getAdvertForAdmin(Map<String, Object> map);

    /**
     * 获取广告位
     *
     * @return
     */
    Advert getAdvert(Long id);

    /**
     * 新增广告位
     *
     * @param advert
     * @return
     */
    int addAdvert(Advert advert);

    /**
     * 更新广告位
     *
     * @param advert
     * @return
     */
    int updateAdvert(Advert advert);

    /**
     * 新增广告位媒体
     *
     * @param advertMedia
     * @return
     */
    int addAdvertMedia(AdvertMedia advertMedia);

    /**
     * 获取广告位媒体
     *
     * @param id
     * @return
     */
    AdvertMedia getAdvertMedia(Long id);

    /**
     * 获取广告位媒体
     *
     * @param advertId
     * @return
     */
    List<AdvertMedia> getAdvertMediaListByAdvertId(Long advertId);

    /**
     * 新增广告位媒体
     *
     * @param advertMedias
     * @return
     */
    int addAdvertMediaList(List<AdvertMedia> advertMedias);

    /**
     * 更新广告位媒体
     *
     * @param advertMedia
     * @return
     */
    int updateAdvertMedia(AdvertMedia advertMedia);

    /**
     * 更新广告位媒体
     *
     * @param advertMedias
     * @return
     */
    int updateAdvertMediaList(List<AdvertMedia> advertMedias);

    /**
     * 根据type获取
     *
     * @param type
     * @param id
     * @return
     */
    Advert getAdvertByType(String type, Long id);

    /**
     * 检查类型是否存在
     *
     * @param type
     * @param id
     * @return
     */
    boolean checkTypeIsHave(String type, Long id);

    /**
     * 分页查询广告位
     *
     * @return
     */
    JSONObject getPageAdvertWeb(Map<String, Object> map);

    /**
     * 分页查询广告媒体
     *
     * @return
     */
    JSONObject getPageAdvertMediaWeb(Map<String, Object> map);

    /**
     * 删除广告位
     *
     * @param id
     * @return
     */
    int removeAdvert(Long id);

    /**
     * 删除广告媒体
     *
     * @param id
     * @return
     */
    int removeAdvertMedia(Long id);

    /**
     * 批量删除广告媒体
     *
     * @param ids
     * @return
     */
    int removeAdvertMedias(Long[] ids);

    /**
     * 修改点击数
     *
     * @param id
     * @return
     */
    int updateAdvertMediaCount(Long id);
}
