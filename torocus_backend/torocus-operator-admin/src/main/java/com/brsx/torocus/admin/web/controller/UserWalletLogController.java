package com.brsx.torocus.admin.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.UserWalletLogDto;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.IUserWalletLogService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 用户钱包表流水
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "用户钱包表流水", tags = "用户钱包表流水")
@Controller
@RequestMapping("userWalletLog")
public class UserWalletLogController extends BaseController {

    @Autowired
    private IUserWalletLogService userWalletLogService;


    /**
     * 列表查询
     */
    @ApiOperation(value = "列表查询", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserWalletLog.class)
    })
    @ResponseBody
    @GetMapping("page")
    public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
                       @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {

        List<UserWalletLog> list;
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> pMap = new HashMap<String, Object>();

            PageHelper.startPage(pageNo, pageSize);
            list = userWalletLogService.getByMap(pMap);
            PageInfo<UserWalletLog> page = new PageInfo<UserWalletLog>(list);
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
            @ApiResponse(code = 200, message = "请求成功", response = UserWalletLog.class)
    })
    @ResponseBody
    @GetMapping("all")
    public Object page() {

        List<UserWalletLog> list = new ArrayList<UserWalletLog>();
        try {

            list = userWalletLogService.getByMap(new HashMap<>());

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
            @ApiResponse(code = 200, message = "请求成功", response = UserWalletLog.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID", required = true) @RequestParam String id) {

        try {
            UserWalletLog userWalletLog = userWalletLogService.getById(id);
            return MsgUtil.success(userWalletLog);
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
    public Object store(@RequestBody UserWalletLog userWalletLog) {

        try {
            //TODO 具体业务自行补充
            if (null == userWalletLog.getId()) {
                userWalletLogService.create(userWalletLog);
            } else {
                userWalletLogService.update(userWalletLog);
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
                userWalletLogService.delete(sid);
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }

    /**
     * //TODO 资产划转记录
     *
     * @param pageNo
     * @param pageSize
     * @param phone    手机号
     * @param type     类型
     * @return java.lang.Object
     * @author yl
     * @date 2021/4/9 0009 14:15
     */
    @ResponseBody
    @GetMapping("swapWalletLog")
    public Object swapWalletLog(@RequestParam(required = false, defaultValue = "1") int pageNo,
                                @RequestParam(required = false, defaultValue = "10") int pageSize,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String type) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 10;
            }

            Map<String, Object> map = new HashMap<String, Object>();
            if (StringUtils.isNotBlank(phone)) {
                map.put("phone", phone.substring(1));
            }
            map.put("type", type);
            PageHelper.startPage(pageNo, pageSize);
            List<UserWalletLogDto> list = userWalletLogService.getSwapWalletLog(map);
            if (!CollectionUtils.isEmpty(list)) {
                for (UserWalletLogDto userWalletLogDto : list) {
                    String amount = userWalletLogDto.getAmount();
                    userWalletLogDto.setAmount(new DecimalFormat(",##0.000000").format(new BigDecimal(amount)));
                    String phone1 = userWalletLogDto.getPhone();
                    if (null != phone1) {
                        String format = new DecimalFormat("00000000000").format(Long.parseLong(phone1));
                        userWalletLogDto.setPhone(format);
                    }
                }
            }
            PageInfo<UserWalletLogDto> page = new PageInfo<>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }

}
