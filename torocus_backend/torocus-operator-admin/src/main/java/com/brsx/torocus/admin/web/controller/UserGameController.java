package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.UserGameDto;
import com.brsx.torocus.service.IUserGameLogService;
import com.brsx.torocus.service.IUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @autor: yl
 * @date: 2020/9/28 002811:55
 * @Description //TODO
 */
@Api(value = "用户游戏记录", tags = "用户游戏记录")
@Controller
@RequestMapping("admin/userGame")
public class UserGameController {
    @Autowired
    private IUserService userService;
    @Autowired
    private IUserGameLogService userGameLogService;

    @ApiOperation(value = "用户列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserGameDto.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize,
                       @ApiParam(name = "phone", value = "手机号") @RequestParam(required = false) String phone,
                       @RequestParam String gameType) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }
            Map<String, Object> pMap = new HashMap<>();
            if (StringUtils.isNotBlank(phone)) {
                pMap.put("phone", phone.substring(1));
            }
            PageHelper.startPage(pageNo, pageSize);
            List<UserGameDto> list;
            if ("1".equals(gameType)) {
                list = userGameLogService.getInByUidList(pMap);
            } else {
                list = userGameLogService.getOutByUidList(pMap);
            }
            PageInfo<UserGameDto> page = new PageInfo<>(list);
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

}
