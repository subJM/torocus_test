package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.UserComplaintDto;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserComplaint;
import com.brsx.torocus.model.UserComplaintData;
import com.brsx.torocus.service.IGroupComplainService;
import com.brsx.torocus.service.IUserComplaintService;
import com.brsx.torocus.service.IUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 用户投诉管理
 *
 * @author yl
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "投诉管理", tags = "投诉管理")
@Controller
@RequestMapping("admin/userComplaint")
public class UserComplaintController extends BaseController {

    @Autowired
    private IUserService userService;
    @Autowired
    private IUserComplaintService userComplaintService;


    /**
     * @author: yl
     * @Description: 投诉列表查询
     * @Date: 2020/8/4 0004 15:50
     */
    @ApiOperation(value = "投诉列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserComplaint.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "nickName", value = "投诉人") @RequestParam(required = false) String nickName) {

        List<UserComplaintDto> list = new ArrayList<UserComplaintDto>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Map<String, Object> pMap = new HashMap<String, Object>();
            User user = null;
            if (StringUtils.isNoneBlank(nickName)) {
                user = userService.getByNickName(nickName);
                pMap.put("uid", user.getId());
            }
            PageHelper.startPage(pageNo, pageSize);
            list = userComplaintService.getByUId(pMap);
            PageInfo<UserComplaintDto> page = new PageInfo<UserComplaintDto>(list);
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
     * @author: yl
     * @Description: 查看图片
     * @Date: 2020/8/4 0004 15:50
     */
    @ApiOperation(value = "查看图片", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserComplaint.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID", required = true) @RequestParam String id) {

        try {
            UserComplaintData userComplaintData = userComplaintService.getUrlByUid(id);
            return MsgUtil.success(userComplaintData);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    /**
     * 保存或者修改
     */
    @ApiOperation(value = "保存或者修改 修改时主键ID必填", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object store(@RequestBody UserComplaint userComplaint) {

        try {
            //TODO 具体业务自行补充
            if (null == userComplaint.getId()) {
                userComplaintService.create(userComplaint);
            } else {
                userComplaintService.update(userComplaint);
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }


    /**
     * 删除 多个用逗号分隔
     */
    @ApiOperation(value = "删除 多个用逗号分隔", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("remove")
    public Object remove(@ApiParam(name = "id", value = "主键ID 多个用逗号分隔", required = true) @RequestParam String id) {

        try {
            if (StringUtil.isEmpty(id)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            String[] ids = id.split(",");
            for (String sid : ids) {
                userComplaintService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


}
