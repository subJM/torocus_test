package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.GroupApplyLogDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.model.GroupMembers;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserApplyLog;
import com.brsx.torocus.service.IGroupMembersService;
import com.brsx.torocus.service.IUserApplyLogService;
import com.brsx.torocus.service.IUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.print.DocFlavor;
import java.util.*;


/**
 * 用户申请记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "用户申请记录", tags = "用户申请记录")
@Controller
@RequestMapping("userApplyLog")
public class UserApplyLogController extends BaseController {

    @Autowired
    private IUserApplyLogService userApplyLogService;

    @Autowired
    private IUserService userService;



    /**
     * 列表查询
     */
    @ApiOperation(value = "列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserApplyLog.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {

        List<UserApplyLog> list = new ArrayList<UserApplyLog>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();

            PageHelper.startPage(pageNo, pageSize);
            list = userApplyLogService.getByMap(pMap);
            PageInfo<UserApplyLog> page = new PageInfo<UserApplyLog>(list);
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
    @ApiOperation(value = "全部数据查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserApplyLog.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page() {

        List<UserApplyLog> list = new ArrayList<UserApplyLog>();
        try {

            list = userApplyLogService.getByMap(new HashMap<>());

        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.success(list);
    }

    /**
     * 详情
     */
    @ApiOperation(value = "详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserApplyLog.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID", required = true) @RequestParam String id) {

        try {
            UserApplyLog userApplyLog = userApplyLogService.getById(id);
            return MsgUtil.success(userApplyLog);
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
    public Object store(@RequestBody UserApplyLog userApplyLog) {

        try {
            //TODO 具体业务自行补充
            if (null == userApplyLog.getId()) {
                userApplyLogService.create(userApplyLog);
            } else {
                userApplyLogService.update(userApplyLog);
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
                userApplyLogService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


    /**
     * 群申请列表
     */
    @ApiOperation(value = "群申请列表", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserApplyLog.class)
    })
    @ResponseBody
    @GetMapping("group/apply/page")
    public Object groupApplyPage(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                                 @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                                 @ApiParam(name = "groupId", value = "群ID", required = true) @RequestParam Long groupId) {

        List<GroupApplyLogDto> list = new ArrayList<GroupApplyLogDto>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            PageHelper.startPage(pageNo, pageSize);
            list = userApplyLogService.getGroupApply(groupId, 1);
            PageInfo<GroupApplyLogDto> page = new PageInfo<GroupApplyLogDto>(list);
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
     * 处理群申请
     */
    @ApiOperation(value = "处理群申请", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("deal/with/group")
    public Object dealWithGroup(@ApiParam(name = "uid", value = "用户ID", required = true) @RequestParam Long uid,
                                @ApiParam(name = "status", value = "状态:0待处理 1 通过 2 拒绝", required = true) @RequestParam Integer status,
                                @ApiParam(name = "groupId", value = "群ID", required = true) @RequestParam Long groupId) {

        try {

            Date now = new Date();

            if (null != status && (status.intValue() <= 0 || status.intValue() > 2)) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            Long loginUserId = getCurrentUserIdApp();
            if (null == loginUserId) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }

            boolean isOwner = GroupUtil.isGroupOnwer(groupId, loginUserId);
            boolean isManager = GroupUtil.isGroupMember(groupId, loginUserId, true);

            if (isOwner || isManager) {
                List<UserApplyLog> applyList = userApplyLogService.getGroupApply(groupId, uid, 0);
                if (CollectionUtils.isEmpty(applyList)) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
                }

                User user = userService.getById(uid.toString());
                if (null == user) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
                }

                for (UserApplyLog userApplyLog : applyList) {
                    userApplyLogService.doGroupApply(userApplyLog.getId(), groupId, uid, status);
                }

                GroupUtil.synchGroupInfoCache(groupId);
            } else {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


}
