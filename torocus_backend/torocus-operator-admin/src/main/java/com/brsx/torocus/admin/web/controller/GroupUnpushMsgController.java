package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.GroupUnpushMsg;
import com.brsx.torocus.service.IGroupUnpushMsgService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 群消息未推送成功记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "群消息未推送成功记录", tags = "群消息未推送成功记录")
@Controller
@RequestMapping("groupUnpushMsg")
public class GroupUnpushMsgController extends BaseController {

    @Autowired
    private IGroupUnpushMsgService groupUnpushMsgService;



    /**
     * 列表查询
     */
    @ApiOperation(value="列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = GroupUnpushMsg.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo",value = "页数 默认1") @RequestParam(required = false,defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize",value = "每页数量 默认10") @RequestParam(required = false,defaultValue = "10") int pageSize) {

        List<GroupUnpushMsg> list = new ArrayList<GroupUnpushMsg>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();

            PageHelper.startPage(pageNo, pageSize);
            list = groupUnpushMsgService.getByMap(pMap);
            PageInfo<GroupUnpushMsg> page = new PageInfo<GroupUnpushMsg>(list);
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
            @ApiResponse(code = 200,message = "请求成功",response = GroupUnpushMsg.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page() {

        List<GroupUnpushMsg> list = new ArrayList<GroupUnpushMsg>();
        try {

            list = groupUnpushMsgService.getByMap(new HashMap<>());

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
            @ApiResponse(code = 200,message = "请求成功",response = GroupUnpushMsg.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID",required = true) @RequestParam String id){

        try {
            GroupUnpushMsg groupUnpushMsg = groupUnpushMsgService.getById(id);
            return MsgUtil.success(groupUnpushMsg);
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
    public Object store(@RequestBody GroupUnpushMsg groupUnpushMsg){

        try {
            //TODO 具体业务自行补充
            if (null == groupUnpushMsg.getId()) {
                groupUnpushMsgService.create(groupUnpushMsg);
            } else {
                groupUnpushMsgService.update(groupUnpushMsg);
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
                    groupUnpushMsgService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        }catch (Exception e){
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


}
