package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.SysConfig;
import com.brsx.torocus.service.ISysConfigService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 系统配置表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "系统配置表", tags = "系统配置表")
@Controller
@RequestMapping("sysConfig")
public class SysConfigController extends BaseController {

    @Autowired
    private ISysConfigService sysConfigService;



    /**
     * 列表查询
     */
    @ApiOperation(value="列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = SysConfig.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo",value = "页数 默认1") @RequestParam(required = false,defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize",value = "每页数量 默认10") @RequestParam(required = false,defaultValue = "10") int pageSize) {
        List<SysConfig> list = new ArrayList<SysConfig>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();

            PageHelper.startPage(pageNo, pageSize);
            list = sysConfigService.getByMap(pMap);
            PageInfo<SysConfig> page = new PageInfo<SysConfig>(list);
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
            @ApiResponse(code = 200,message = "请求成功",response = SysConfig.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page() {

        List<SysConfig> list = new ArrayList<SysConfig>();
        try {

            list = sysConfigService.getByMap(new HashMap<>());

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
            @ApiResponse(code = 200,message = "请求成功",response = SysConfig.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID",required = true) @RequestParam String id){

        try {
            SysConfig sysConfig = sysConfigService.getById(id);
            return MsgUtil.success(sysConfig);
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
    public Object store(@RequestBody SysConfig sysConfig){

        try {
            //TODO 具体业务自行补充
            if (null == sysConfig.getId()) {
                sysConfigService.create(sysConfig);
            } else {
                sysConfigService.update(sysConfig);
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
    public Object remove(@ApiParam(name = "id", value = "主键ID 多个用逗号分隔",required = true) @RequestParam String id) {

        try {
            if(StringUtil.isEmpty(id)){
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            String[] ids = id.split(",");
            for(String sid : ids){
                    sysConfigService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        }catch (Exception e){
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }

    /**
     * 版本更新数据
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/sys/config/run/info", method = RequestMethod.GET)
    public Object getRunStatus() {

        JSONObject returnData = new JSONObject();

        try {
            //更新数据
            Map<String, Object> map = new HashMap<>();
            map.put("key", SysConfigEnum.APPUPDATEDATA.code());
            List<SysConfig> sysConfigs = sysConfigService.getByMap(map);

            if (!CollectionUtils.isEmpty(sysConfigs)) {
                SysConfig appData = sysConfigs.get(0);
                returnData = JSONObject.parseObject(appData.getVal());
            }
            //运行环境
            map.put("key", SysConfigEnum.RUNTIMEENV.code());
            sysConfigs = sysConfigService.getByMap(map);
            if (!CollectionUtils.isEmpty(sysConfigs)) {
                returnData.put("runEnv", sysConfigs.get(0).getVal());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.success(returnData);
    }


    /**
     * 刷新系统缓存
     * @return
     */
    @ResponseBody
    @GetMapping("refresh")
    public Object refresh(){
    	try {
			SysConfigCache.refresh();
		} catch (Exception e) {
			e.printStackTrace();
		}
    	return MsgUtil.success();
    }

}
