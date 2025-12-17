package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.enums.AdvertEnum;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.Advert;
import com.brsx.torocus.service.IAdvertService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @auth tangxiyao
 * @date 2020/2/24 0024 10:25
 * @desc 广告
 */
@Controller
@RequestMapping("admin/advert")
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


    /**
     * 获取广告类型数据
     *
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "getAdvertList", method = RequestMethod.GET)
    public Object getAdvertList(@ApiParam(name = "pageNo",value = "页数 默认1") @RequestParam(required = false,defaultValue = "1") int pageNo,
                                @ApiParam(name = "pageSize",value = "每页数量 默认10") @RequestParam(required = false,defaultValue = "10") int pageSize,
                                @ApiParam(name = "title",value = "广告标题") @RequestParam(required = false) String title,
                                @ApiParam(name = "type",value = "类型") @RequestParam(required = false) String type,
                                @ApiParam(name = "status",value = "状态") @RequestParam(required = false) String status) {

        List<Advert> list = new ArrayList<Advert>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("name",title);
            pMap.put("isDelete",0); // 查询逻辑未删除的数据
            pMap.put("type",type);
            pMap.put("status",status);
            PageHelper.startPage(pageNo, pageSize);
            list = advertService.getAdvertForAdmin(pMap);
            String typeName = null;
            if (list != null && !list.isEmpty()) {
                for (Advert advert : list) {
                    typeName = AdvertEnum.getVal(advert.getType());
                    advert.setTypeName(typeName);
                    typeName = null;
                }
            }
            PageInfo<Advert> page = new PageInfo<Advert>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    /**
     * 保存或者修改
     */
    @ApiOperation(value="保存或者修改 修改时主键ID必填", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object store(@RequestBody Advert advert){

        try {
            if (null == advert.getId()) {
                advert.setGmtCreate(new Date());
                advert.setIsDelete(0); // 设为正常
                advertService.addAdvert(advert);
            } else {
                advert.setGmtModified(new Date());
                advertService.updateAdvert(advert);
            }

            return MsgUtil.success();
        }catch (Exception e){
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }


    /**
     * 删除 多个用逗号分隔
     */
    @ApiOperation(value="删除 多个用逗号分隔", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("remove")
    public Object remove(@ApiParam(name = "ids", value = "主键ID 多个用逗号分隔",required = true) @RequestParam Long[] ids) {

        try {
            if(ids == null){
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            for(Long sid : ids){
                advertService.removeAdvert(sid);
            }

            return MsgUtil.success();
        }catch (Exception e){
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }

    /**
     * 获取广告类型数据
     *
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "getAdvertType", method = RequestMethod.GET)
    public Object getAdvertType() {

        List<Map<String,String>> list = new ArrayList<Map<String,String>>();
        try {
            HashMap<String,String> advertType = null;
            for(AdvertEnum type : AdvertEnum.values()){
                advertType = new HashMap<String,String>();
                advertType.put("name",type.desc());
                advertType.put("key",type.code());
                list.add(advertType);
            }
            JSONObject result = new JSONObject();
            result.put("typeList",list);
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }
}
