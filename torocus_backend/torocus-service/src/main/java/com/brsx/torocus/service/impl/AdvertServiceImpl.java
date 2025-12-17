package com.brsx.torocus.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.mapper.AdvertMapper;
import com.brsx.torocus.mapper.AdvertMediaMapper;
import com.brsx.torocus.model.Advert;
import com.brsx.torocus.model.AdvertMedia;
import com.brsx.torocus.service.IAdvertService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

/**
 * @auth tangxiyao
 * @date 2020/2/24 0024 10:34
 * @desc 广告位实现
 */
@Service("advertService")
public class AdvertServiceImpl implements IAdvertService {

    @Resource
    private AdvertMediaMapper advertMediaMapper;

    @Resource
    private AdvertMapper advertMapper;

    @Override
    public List<JSONObject> getAdvertMediaForApp(Map<String, Object> map) {

        List<JSONObject> resultList = new ArrayList<>();

        List<AdvertMedia> advertMedias = advertMediaMapper.getByParams(map);

        for (AdvertMedia advertMedia : advertMedias) {
            if (null == advertMedia) {
                continue;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("title", advertMedia.getTitle());
            jsonObject.put("seq", advertMedia.getSeq());
            jsonObject.put("dataUrl", advertMedia.getDataUrl());
            jsonObject.put("linkUrl", advertMedia.getLinkUrl());
            jsonObject.put("jumpParams", advertMedia.getJumpParams());
            jsonObject.put("jumpType", advertMedia.getJumpType());
            jsonObject.put("id", advertMedia.getId());
            resultList.add(jsonObject);
        }
        return resultList;
    }

    @Override
    public List<Advert> getAdvertForAdmin(Map<String, Object> map) {
        return advertMapper.getList(map);
    }

    @Override
    public Advert getAdvert(Long id) {
        return advertMapper.get(id);
    }

    @Override
    public int addAdvert(Advert advert) {
        return advertMapper.create(advert);
    }

    @Override
    public int updateAdvert(Advert advert) {
        return advertMapper.update(advert);
    }

    @Override
    public int addAdvertMedia(AdvertMedia advertMedia) {
        return advertMediaMapper.create(advertMedia);
    }

    @Override
    public AdvertMedia getAdvertMedia(Long id) {
        return advertMediaMapper.get(id);
    }

    @Override
    public List<AdvertMedia> getAdvertMediaListByAdvertId(Long advertId) {
        Map<String, Object> map = new HashMap<>();
        map.put("advertId", advertId);
        map.put("isDelete", 0);
        map.put("isDeleteMedia", 0);
        return advertMediaMapper.getByParams(map);
    }

    @Override
    public int addAdvertMediaList(List<AdvertMedia> advertMedias) {
        int count = 0;
        for (AdvertMedia media : advertMedias) {
            int r = advertMediaMapper.create(media);
            if (r <= 0) {
                throw new RuntimeException("新增失败");
            }
            count++;
        }
        return count;
    }

    @Override
    public int updateAdvertMedia(AdvertMedia advertMedia) {
        return advertMediaMapper.update(advertMedia);
    }

    @Override
    @Transactional
    public int updateAdvertMediaList(List<AdvertMedia> advertMedias) {
        int count = 0;
        for (AdvertMedia media : advertMedias) {
            int r = advertMediaMapper.update(media);
            if (r <= 0) {
                throw new RuntimeException("更新失败");
            }
            count++;
        }
        return count;
    }

    @Override
    public Advert getAdvertByType(String type, Long id) {
        Map<String, Object> map = new HashMap<>();
        map.put("type", type);
        map.put("id", id);
        map.put("isDelete", 0);
        return advertMapper.getByType(map);
    }

    @Override
    public boolean checkTypeIsHave(String type, Long id) {
        Advert advert = getAdvertByType(type, id);

        if (null == advert) {
            return true;
        }
        return false;
    }

    @Override
    public JSONObject getPageAdvertWeb(Map<String, Object> param) {
//        Integer pageNo = (Integer) param.get("pageNo");
//        Integer pageSize = (Integer) param.get("pageSize");
//
//        if (pageNo <= 0) {
//            pageNo = 1;
//        }
//        if (pageSize <= 0) {
//            pageSize = 10;
//        }
//
//        PageHelper.startPage(pageNo, pageSize);
//        List<Advert> list = advertMapper.getList(param);
//        Object o = SysConfigCache.getVal(SysConfigEnum.ADVERT_TYPE_DATA.code());
//        if (null != o) {
//            JSONObject types = JSONObject.parseObject((String) o);
//            for (Advert advert : list) {
//                advert.setTypeName(types.getString(advert.getType()));
//                list.set(list.indexOf(advert), advert);
//            }
//        }
//
//
//        PageInfo<Advert> page = new PageInfo<Advert>(list);
//
//        JSONObject result = new JSONObject();
//        result.put("total", page.getTotal());
//        result.put("pageSize", page.getPageSize());
//        result.put("totalPage", page.getPages());
//        result.put("list", page.getList());

        //return result;
    	return null;
    }

    @Override
    public JSONObject getPageAdvertMediaWeb(Map<String, Object> param) {
        Integer pageNo = (Integer) param.get("pageNo");
        Integer pageSize = (Integer) param.get("pageSize");

        if (pageNo <= 0) {
            pageNo = 1;
        }
        if (pageSize <= 0) {
            pageSize = 10;
        }

        PageHelper.startPage(pageNo, pageSize);
        List<AdvertMedia> list = advertMediaMapper.getList(param);


        PageInfo<AdvertMedia> page = new PageInfo<AdvertMedia>(list);

        JSONObject result = new JSONObject();
        result.put("total", page.getTotal());
        result.put("pageSize", page.getPageSize());
        result.put("totalPage", page.getPages());
        result.put("list", page.getList());

        return result;
    }

    @Override
    public int removeAdvert(Long id) {
        return advertMapper.logicDelete(id);
    }

    @Override
    public int removeAdvertMedia(Long id) {
        return advertMediaMapper.logicDelete(id);
    }

    @Override
    public int removeAdvertMedias(Long[] ids) {
        int count = 0;

        for (Long id : ids) {
            int r = advertMediaMapper.logicDelete(id);
            if (r > 0) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int updateAdvertMediaCount(Long id) {
        return advertMediaMapper.updateAdvertMediaCount(id);
    }
}
