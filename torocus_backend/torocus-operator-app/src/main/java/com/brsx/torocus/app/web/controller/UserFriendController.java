package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserFriend;
import com.brsx.torocus.service.IUserFriendService;
import com.brsx.torocus.service.IUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;


/**
 * 用户好友表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "用户好友表", tags = "用户好友表")
@Controller
@RequestMapping("userFriend")
public class UserFriendController extends BaseController {

    @Autowired
    private IUserFriendService userFriendService;

    /**
     * 列表查询
     */
    @ApiOperation(value = "列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserFriend.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {

        List<UserFriend> list = new ArrayList<UserFriend>();
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();

            PageHelper.startPage(pageNo, pageSize);
            list = userFriendService.getByMap(pMap);
            PageInfo<UserFriend> page = new PageInfo<UserFriend>(list);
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
     * @Description: 修好好友备注
     * @Date: 2020/7/27 0027 17:06
     *
     */
    @ApiOperation(value = "修好好友备注 修改时主键ID必填", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object store(@ApiParam(name = "fid", value = "好友的ID") @RequestParam(required = true) Long fid,
                        @ApiParam(name = "note", value = "备注") @RequestParam(required = true) String note) {

        try {
            Long userId = this.getCurrentUserIdApp();
            UserFriend userFriend = new UserFriend();
            userFriend.setUid(userId);
            userFriend.setFid(fid);
            userFriend.setNote(note);
            userFriend.setModifyed(new Date());
            userFriendService.updateNoteByUidAndFid(userFriend);

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }

}
