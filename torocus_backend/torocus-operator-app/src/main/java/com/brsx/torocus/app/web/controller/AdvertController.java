package com.brsx.torocus.app.web.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.service.IAdvertService;

/**
 * @auth tangxiyao
 * @date 2020/2/24 0024 10:25
 * @desc 广告
 */
@Controller
@RequestMapping("app/advert")
public class AdvertController extends BaseController {

    @Resource
    private IAdvertService advertService;

    /**
     * 获取广告
     *
     * @param type
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "getAdvertMedia", method = RequestMethod.GET)
    public Object getAdvertMedia(@RequestParam String type) {

        Map<String, Object> map = new HashMap<>();
        map.put("advertType", type);
        //未删除
        map.put("isDelete", 0);
        map.put("isDeleteMedia", 0);
        //启用
        map.put("advertStatus", 1);
        List<JSONObject> advertMedia = advertService.getAdvertMediaForApp(map);
        return MsgUtil.success(advertMedia);
    }

    
}
