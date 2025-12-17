package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.enums.AdvertJumpTypeEnum;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.AdvertMedia;
import com.brsx.torocus.service.IAdvertMediaService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



/**
 * 广告媒体表
 *
 * @author A porter
 * @email A porter
 * @date 2020-09-28 16:25:38
 */
@Api(value = "广告媒体表", tags = "广告媒体表")
@Controller("adminAdvertMedia")
@RequestMapping("admin/advertMedia")
public class AdvertMediaController extends BaseController {

    @Autowired
    private IAdvertMediaService advertMediaService;



    /**
     * 列表查询
     */
    @ApiOperation(value="列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = AdvertMedia.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo",value = "页数 默认1") @RequestParam(required = false,defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize",value = "每页数量 默认10") @RequestParam(required = false,defaultValue = "10") int pageSize,
                       @ApiParam(name = "advertId",value = "广告类型ID") @RequestParam(required = false) Long advertId) {

        List<AdvertMedia> list = new ArrayList<AdvertMedia>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("advertId",advertId);
            pMap.put("mediaDelete",0);
            PageHelper.startPage(pageNo, pageSize);
            list = advertMediaService.getByMap(pMap);
            String typeName = null;
            if (list != null && !list.isEmpty()) {
                for (AdvertMedia advert : list) {
                    typeName = AdvertJumpTypeEnum.getVal(advert.getJumpType());
                    advert.setJumpTypeName(typeName);
                    typeName = null;
                }
            }
            PageInfo<AdvertMedia> page = new PageInfo<AdvertMedia>(list);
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
     * 全部数据查询
     */
    @ApiOperation(value="全部数据查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = AdvertMedia.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page() {

        List<AdvertMedia> list = new ArrayList<AdvertMedia>();
        try {

            list = advertMediaService.getByMap(new HashMap<>());

        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.success(list);
    }

    /**
     * 详情
     */
    @ApiOperation(value="详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = AdvertMedia.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID",required = true) @RequestParam Long id){

        try {
            AdvertMedia advertMedia = advertMediaService.getById(id);
            return MsgUtil.success(advertMedia);
        }catch (Exception e){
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
    public Object store(@RequestBody AdvertMedia advertMedia){

        try {
            if (null == advertMedia.getId()) {
                advertMedia.setGmtCreate(new Date());
                advertMedia.setIsDelete(0);
                advertMediaService.create(advertMedia);
            } else {
                advertMediaService.update(advertMedia);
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
                    advertMediaService.logicDelete(sid);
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
    @RequestMapping(value = "getAdvertJumpType", method = RequestMethod.GET)
    public Object getAdvertJumpType() {

        List<Map<String,String>> list = new ArrayList<Map<String,String>>();
        try {
            HashMap<String,String> advertType = null;
            for(AdvertJumpTypeEnum type : AdvertJumpTypeEnum.values()){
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
